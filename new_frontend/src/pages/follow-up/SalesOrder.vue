<template>
  <div class="sales-order-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>销售订单管理</span>
          <el-button type="primary" @click="handleCreateOrder">
            <el-icon><Plus /></el-icon>
            新建销售订单
          </el-button>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="订单号">
              <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="客户ID">
              <el-input v-model="searchForm.customerId" type="number" placeholder="请输入客户ID" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="款式ID">
              <el-input v-model="searchForm.styleId" type="number" placeholder="请输入款式ID" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态">
                <el-option label="待生产" value="PENDING_PROD" />
                <el-option label="生产中" value="IN_PROD" />
                <el-option label="已发货" value="DELIVERED" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24" class="text-right">
            <el-button @click="resetForm">重置</el-button>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 订单列表 -->
    <el-card class="list-card">
      <el-table :data="orderList" style="width: 100%">
        <el-table-column prop="salesOrderId" label="订单ID" width="100" />
        <el-table-column prop="orderNo" label="订单号" min-width="150" />
        <el-table-column label="客户" min-width="150">
          <template #default="scope">
            {{ getCustomerName(scope.row.customerId) || scope.row.customerId }}
          </template>
        </el-table-column>
        <el-table-column label="跟单员" min-width="120">
          <template #default="scope">
            {{ getUserName(scope.row.followerUserId) || scope.row.followerUserId }}
          </template>
        </el-table-column>
        <el-table-column label="款式" min-width="150">
          <template #default="scope">
            {{ getStyleName(scope.row.styleId) || scope.row.styleId }}
          </template>
        </el-table-column>
        <el-table-column prop="sizeSpec" label="尺码" width="100" />
        <el-table-column prop="colorSpec" label="颜色" width="100" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="unitPrice" label="单价" width="100" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expectedDeliveryDate" label="期望交付日期" width="150" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.salesOrderId)">
              查看
            </el-button>
            <el-button size="small" type="primary" @click="handleUpdateOrder(scope.row)" v-if="scope.row.status === 'PENDING_PROD'">
              编辑
            </el-button>
            <el-button size="small" type="warning" @click="handleChangeStatus(scope.row.salesOrderId)">
              变更状态
            </el-button>
            <el-button size="small" type="danger" @click="handleCancelOrder(scope.row.salesOrderId)" v-if="scope.row.status === 'PENDING_PROD'">
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新建/编辑订单对话框 -->
    <el-dialog
      v-model="orderDialogVisible"
      :title="isEditing ? '编辑销售订单' : '新建销售订单'"
      width="50%"
    >
      <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" label-width="120px">
        <el-form-item label="客户" prop="customerId">
          <el-select v-model="orderForm.customerId" placeholder="请选择客户">
            <el-option
              v-for="customer in customerList"
              :key="customer.customerId"
              :label="customer.customerName"
              :value="customer.customerId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="跟单员" prop="followerUserId">
          <el-select v-model="orderForm.followerUserId" placeholder="请选择跟单员">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.account"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="款式" prop="styleId">
          <el-select v-model="orderForm.styleId" placeholder="请选择款式">
            <el-option
              v-for="style in styleList"
              :key="style.styleId"
              :label="style.styleName"
              :value="style.styleId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="尺码" prop="sizeSpec">
          <el-input v-model="orderForm.sizeSpec" placeholder="请输入尺码" />
        </el-form-item>
        <el-form-item label="颜色" prop="colorSpec">
          <el-input v-model="orderForm.colorSpec" placeholder="请输入颜色" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input v-model="orderForm.quantity" type="number" placeholder="请输入数量" />
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input v-model="orderForm.unitPrice" type="number" placeholder="请输入单价" />
        </el-form-item>
        <el-form-item label="交付要求">
          <el-input v-model="orderForm.deliveryRequirement" type="textarea" placeholder="请输入交付要求" />
        </el-form-item>
        <el-form-item label="期望交付日期" prop="expectedDeliveryDate">
          <el-date-picker
            v-model="orderForm.expectedDeliveryDate"
            type="date"
            placeholder="请选择期望交付日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="生产对接人ID">
          <el-input v-model="orderForm.producerUserId" type="number" placeholder="请输入生产对接人ID" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="orderDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveOrder">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 变更状态对话框 -->
    <el-dialog
      v-model="statusDialogVisible"
      title="变更订单状态"
      width="40%"
    >
      <el-form :model="statusForm" :rules="statusRules" ref="statusFormRef" label-width="120px">
        <el-form-item label="订单ID" prop="salesOrderId">
          <el-input v-model="statusForm.salesOrderId" type="number" disabled />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="statusForm.status" placeholder="请选择状态">
            <el-option label="待生产" value="PENDING_PROD" />
            <el-option label="生产中" value="IN_PROD" />
            <el-option label="已发货" value="DELIVERED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="statusForm.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="statusDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveStatus">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="60%"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单ID">{{ orderDetail.salesOrderId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ orderDetail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="客户">{{ getCustomerName(orderDetail.customerId) || orderDetail.customerId }}</el-descriptions-item>
        <el-descriptions-item label="跟单员">{{ getUserName(orderDetail.followerUserId) || orderDetail.followerUserId }}</el-descriptions-item>
        <el-descriptions-item label="款式">{{ getStyleName(orderDetail.styleId) || orderDetail.styleId }}</el-descriptions-item>
        <el-descriptions-item label="尺码">{{ orderDetail.sizeSpec }}</el-descriptions-item>
        <el-descriptions-item label="颜色">{{ orderDetail.colorSpec }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ orderDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="单价">{{ orderDetail.unitPrice }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ orderDetail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(orderDetail.status) }}</el-descriptions-item>
        <el-descriptions-item label="期望交付日期">{{ orderDetail.expectedDeliveryDate }}</el-descriptions-item>
        <el-descriptions-item label="交付要求">{{ orderDetail.deliveryRequirement || '-' }}</el-descriptions-item>
        <el-descriptions-item label="生产对接人">{{ getUserName(orderDetail.producerUserId) || orderDetail.producerUserId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ orderDetail.createTime ? new Date(orderDetail.createTime).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ orderDetail.updateTime ? new Date(orderDetail.updateTime).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import service from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索表单
const searchForm = reactive({
  orderNo: '',
  customerId: '',
  followerUserId: '',
  styleId: '',
  status: ''
})

// 订单列表
const orderList = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框状态
const orderDialogVisible = ref(false)
const statusDialogVisible = ref(false)
const detailDialogVisible = ref(false)

// 编辑状态
const isEditing = ref(false)

// 表单数据
const orderForm = reactive({
  salesOrderId: '',
  customerId: '',
  followerUserId: '',
  styleId: '',
  sizeSpec: '',
  colorSpec: '',
  quantity: '',
  unitPrice: '',
  deliveryRequirement: '',
  expectedDeliveryDate: '',
  producerUserId: ''
})

const statusForm = reactive({
  salesOrderId: '',
  status: '',
  remark: ''
})

// 订单详情
const orderDetail = reactive({})

// 参考数据列表
const customerList = ref([])
const styleList = ref([])
const userList = ref([])

// 表单验证规则
const orderRules = {
  customerId: [{ required: true, message: '请输入客户ID', trigger: 'blur' }],
  followerUserId: [{ required: true, message: '请输入跟单员ID', trigger: 'blur' }],
  styleId: [{ required: true, message: '请输入款式ID', trigger: 'blur' }],
  sizeSpec: [{ required: true, message: '请输入尺码', trigger: 'blur' }],
  colorSpec: [{ required: true, message: '请输入颜色', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  unitPrice: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  expectedDeliveryDate: [{ required: true, message: '请选择期望交付日期', trigger: 'blur' }]
}

const statusRules = {
  salesOrderId: [{ required: true, message: '请输入订单ID', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'blur' }]
}

// 表单引用
const orderFormRef = ref(null)
const statusFormRef = ref(null)

// 获取参考数据
const getReferenceData = async () => {
  try {
    // 获取客户列表
    const customerResponse = await service.get('/customer/list-simple')
    if (customerResponse.code === 200) {
      customerList.value = customerResponse.data
    }
    
    // 获取款式列表
    const styleResponse = await service.get('/prod/list-simple')
    if (styleResponse.code === 200) {
      styleList.value = styleResponse.data
    }
    
    // 获取用户列表
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
  }
}

// 根据ID获取客户名称
const getCustomerName = (customerId) => {
  if (!customerId) return ''
  const customer = customerList.value.find(item => item.customerId === customerId)
  return customer ? customer.customerName : ''
}

// 根据ID获取款式名称
const getStyleName = (styleId) => {
  if (!styleId) return ''
  const style = styleList.value.find(item => item.styleId === styleId)
  return style ? style.styleName : ''
}

// 根据ID获取用户名称
const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

// 状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'PENDING_PROD':
      return 'info'
    case 'IN_PROD':
      return 'warning'
    case 'DELIVERED':
      return 'primary'
    case 'COMPLETED':
      return 'success'
    case 'CANCELLED':
      return 'danger'
    default:
      return ''
  }
}

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'PENDING_PROD':
      return '待生产'
    case 'IN_PROD':
      return '生产中'
    case 'DELIVERED':
      return '已发货'
    case 'COMPLETED':
      return '已完成'
    case 'CANCELLED':
      return '已取消'
    default:
      return status
  }
}

// 重置表单
const resetForm = () => {
  searchForm.orderNo = ''
  searchForm.customerId = ''
  searchForm.followerUserId = ''
  searchForm.styleId = ''
  searchForm.status = ''
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  getOrderList()
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getOrderList()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getOrderList()
}

// 获取订单列表
const getOrderList = async () => {
  try {
    const response = await service.post('/order/sales/list', {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      orderNo: searchForm.orderNo,
      customerId: searchForm.customerId,
      followerUserId: searchForm.followerUserId,
      styleId: searchForm.styleId,
      status: searchForm.status
    })
    
    if (response.code === 200) {
      orderList.value = response.data.rows
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取订单列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 新建订单
const handleCreateOrder = () => {
  isEditing.value = false
  Object.assign(orderForm, {
    salesOrderId: '',
    customerId: '',
    followerUserId: '',
    styleId: '',
    sizeSpec: '',
    colorSpec: '',
    quantity: '',
    unitPrice: '',
    deliveryRequirement: '',
    expectedDeliveryDate: '',
    producerUserId: ''
  })
  orderDialogVisible.value = true
}

// 编辑订单
const handleUpdateOrder = (row) => {
  isEditing.value = true
  Object.assign(orderForm, row)
  orderDialogVisible.value = true
}

// 保存订单
const handleSaveOrder = async () => {
  if (!orderFormRef.value) return
  
  try {
    await orderFormRef.value.validate()
    
    let response
    if (isEditing.value) {
      response = await service.put('/order/sales/update', orderForm)
    } else {
      response = await service.post('/order/sales/create', orderForm)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEditing.value ? '更新成功' : '创建成功')
      orderDialogVisible.value = false
      getOrderList()
    } else {
      ElMessage.error(response.msg || (isEditing.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 变更状态
const handleChangeStatus = (salesOrderId) => {
  Object.assign(statusForm, {
    salesOrderId: salesOrderId,
    status: '',
    remark: ''
  })
  statusDialogVisible.value = true
}

// 保存状态
const handleSaveStatus = async () => {
  if (!statusFormRef.value) return
  
  try {
    await statusFormRef.value.validate()
    
    const response = await service.post('/order/sales/status', statusForm)
    
    if (response.code === 200) {
      ElMessage.success('状态变更成功')
      statusDialogVisible.value = false
      getOrderList()
    } else {
      ElMessage.error(response.msg || '状态变更失败')
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 取消订单
const handleCancelOrder = async (salesOrderId) => {
  try {
    await ElMessageBox.confirm('确定要取消这个订单吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await service.delete(`/order/sales/cancel/${salesOrderId}`)
    
    if (response.code === 200) {
      ElMessage.success('取消成功')
      getOrderList()
    } else {
      ElMessage.error(response.msg || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 查看详情
const handleViewDetail = async (salesOrderId) => {
  try {
    const response = await service.get(`/order/sales/detail/${salesOrderId}`)
    
    if (response.code === 200) {
      Object.assign(orderDetail, response.data)
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 初始化
onMounted(async () => {
  await getReferenceData()
  getOrderList()
})
</script>

<style scoped>
.sales-order-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-card {
  margin-bottom: 20px;
}

.list-card {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  text-align: right;
}
</style>