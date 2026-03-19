<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Edit, Delete, Check, Close, More } from '@element-plus/icons-vue'
import request from '@/utils/request'
import service from '@/utils/request'

// 分页参数
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索表单
const searchForm = reactive({
  prodOrderNo: '',
  salesOrderId: '',
  producerUserId: '',
  styleId: '',
  status: ''
})

// 生产订单列表
const productionOrders = ref([])
const loading = ref(false)

// 对话框状态
const dialogVisible = ref(false)
const dialogType = ref('') // create, convert, progress, deliver
const currentOrder = ref(null)
const detailDialogVisible = ref(false)
const orderDetail = ref({})

// 表单数据
const formData = reactive({
  // 销售转生产
  salesOrderId: '',
  producerUserId: '',
  planStartDate: '',
  planEndDate: '',
  
  // 独立创建
  styleId: '',
  quantity: 1,
  
  // 进度操作
  prodOrderId: '',
  action: 'START',
  
  // 发货
  logisticsNo: '',
  deliveryMethod: ''
})

// 状态选项
const statusOptions = [
  { label: '全部', value: '' },
  { label: '待生产', value: 'PENDING' },
  { label: '生产中', value: 'IN_PROGRESS' },
  { label: '已完工', value: 'FINISHED' },
  { label: '已发货', value: 'DELIVERED' }
]

// 动作选项
const actionOptions = [
  { label: '开工', value: 'START' },
  { label: '完工', value: 'FINISH' }
]

// 参考数据列表
const salesOrderList = ref([])
const styleList = ref([])
const userList = ref([])

// 获取生产订单列表
const getProductionOrderList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/order/production/list',
      method: 'post',
      data: {
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        ...searchForm
      }
    })
    if (res.code === 200) {
      productionOrders.value = res.data.rows
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('获取生产订单列表失败')
    console.error('获取生产订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getProductionOrderList()
}

// 重置搜索
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  currentPage.value = 1
  getProductionOrderList()
}

// 打开创建对话框
const openCreateDialog = (type) => {
  dialogType.value = type
  dialogVisible.value = true
  // 重置表单
  Object.keys(formData).forEach(key => {
    formData[key] = key === 'quantity' ? 1 : ''
  })
  if (type === 'progress') {
    formData.action = 'START'
  }
}

// 打开进度操作对话框
const openProgressDialog = (order) => {
  currentOrder.value = order
  formData.prodOrderId = order.prodOrderId
  dialogType.value = 'progress'
  dialogVisible.value = true
}

// 打开发货对话框
const openDeliverDialog = (order) => {
  currentOrder.value = order
  formData.prodOrderId = order.prodOrderId
  dialogType.value = 'deliver'
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  try {
    let url = ''
    let data = {}
    
    switch (dialogType.value) {
      case 'convert':
        url = '/order/production/convert'
        data = {
          salesOrderId: formData.salesOrderId,
          producerUserId: formData.producerUserId,
          planStartDate: formData.planStartDate,
          planEndDate: formData.planEndDate
        }
        break
      case 'create':
        url = '/order/production/create'
        data = {
          salesOrderId: formData.salesOrderId,
          producerUserId: formData.producerUserId,
          styleId: formData.styleId,
          quantity: formData.quantity,
          planStartDate: formData.planStartDate,
          planEndDate: formData.planEndDate
        }
        break
      case 'progress':
        url = '/order/production/progress'
        data = {
          prodOrderId: formData.prodOrderId,
          action: formData.action
        }
        break
      case 'deliver':
        url = '/order/production/deliver'
        data = {
          prodOrderId: formData.prodOrderId,
          logisticsNo: formData.logisticsNo,
          deliveryMethod: formData.deliveryMethod
        }
        break
    }
    
    const res = await request({
      url,
      method: 'post',
      data
    })
    
    if (res.code === 200) {
      ElMessage.success('操作成功')
      dialogVisible.value = false
      getProductionOrderList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
    console.error('操作失败:', error)
  }
}

// 取消订单
const cancelOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消这个生产订单吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await request({
      url: `/order/production/cancel/${order.prodOrderId}`,
      method: 'delete'
    })
    
    if (res.code === 200) {
      ElMessage.success('取消成功')
      getProductionOrderList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
      console.error('取消失败:', error)
    }
  }
}

// 获取订单详情
const getOrderDetail = async (order) => {
  try {
    const res = await request({
      url: `/order/production/detail/${order.prodOrderId}`,
      method: 'get'
    })
    if (res.code === 200) {
      orderDetail.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
    console.error('获取详情失败:', error)
  }
}

// 格式化状态
const formatStatus = (status) => {
  const statusMap = {
    'PENDING': '待生产',
    'IN_PROGRESS': '生产中',
    'FINISHED': '已完工',
    'DELIVERED': '已发货'
  }
  return statusMap[status] || status
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

// 获取参考数据
const getReferenceData = async () => {
  try {
    // 获取销售订单列表
    const salesOrderResponse = await service.get('/order/sales/list-simple')
    if (salesOrderResponse.code === 200) {
      salesOrderList.value = salesOrderResponse.data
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
    console.error('获取参考数据失败:', error)
  }
}

// 根据ID获取销售订单号
const getSalesOrderNo = (salesOrderId) => {
  if (!salesOrderId) return ''
  const salesOrder = salesOrderList.value.find(item => item.salesOrderId === salesOrderId)
  return salesOrder ? salesOrder.orderNo : ''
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

// 页面加载时获取数据
onMounted(async () => {
  await getReferenceData()
  getProductionOrderList()
})
</script>

<template>
  <div class="order-tracking">
    <div class="page-header">
      <h2>订单生产跟踪</h2>
      <div class="action-buttons">
        <el-button type="primary" @click="openCreateDialog('convert')">
          <el-icon><Plus /></el-icon>从销售订单转生产
        </el-button>
        <el-button type="success" @click="openCreateDialog('create')">
          <el-icon><Plus /></el-icon>独立创建生产订单
        </el-button>
      </div>
    </div>
    
    <!-- 搜索表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="生产订单号">
          <el-input v-model="searchForm.prodOrderNo" placeholder="请输入生产订单号" style="width: 180px" />
        </el-form-item>
        <el-form-item label="销售订单">
          <el-select v-model="searchForm.salesOrderId" placeholder="请选择销售订单" style="width: 180px">
            <el-option label="全部" value="" />
            <el-option
              v-for="order in salesOrderList"
              :key="order.salesOrderId"
              :label="order.orderNo"
              :value="order.salesOrderId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" style="width: 120px">
            <el-option
              v-for="option in statusOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 数据表格 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="productionOrders"
        style="width: 100%"
        border
      >
        <el-table-column prop="prodOrderNo" label="生产订单号" width="180" />
        <el-table-column label="销售订单" width="150">
          <template #default="scope">
            {{ getSalesOrderNo(scope.row.salesOrderId) || scope.row.salesOrderId }}
          </template>
        </el-table-column>
        <el-table-column label="款式" width="150">
          <template #default="scope">
            {{ getStyleName(scope.row.styleId) || scope.row.styleId }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column label="生产负责人" width="120">
          <template #default="scope">
            {{ getUserName(scope.row.producerUserId) || scope.row.producerUserId }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'FINISHED' || scope.row.status === 'DELIVERED' ? 'success' : scope.row.status === 'IN_PROGRESS' ? 'warning' : 'info'">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="planStartDate" label="计划开始日期" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.planStartDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="planEndDate" label="计划结束日期" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.planEndDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="getOrderDetail(scope.row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="openProgressDialog(scope.row)" v-if="scope.row.status === 'PENDING' || scope.row.status === 'IN_PROGRESS'">
              {{ scope.row.status === 'PENDING' ? '开工' : '完工' }}
            </el-button>
            <el-button size="small" type="success" @click="openDeliverDialog(scope.row)" v-if="scope.row.status === 'FINISHED'">
              发货
            </el-button>
            <el-button size="small" type="danger" @click="cancelOrder(scope.row)" v-if="scope.row.status === 'PENDING'">
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="getProductionOrderList"
          @current-change="getProductionOrderList"
        />
      </div>
    </div>
    
    <!-- 对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="{
        'convert': '从销售订单转生产',
        'create': '独立创建生产订单',
        'progress': '生产进度操作',
        'deliver': '发货录入'
      }[dialogType]"
      width="500px"
    >
      <el-form :model="formData" label-width="100px">
        <!-- 销售转生产 -->
        <template v-if="dialogType === 'convert'">
          <el-form-item label="销售订单" required>
            <el-select v-model="formData.salesOrderId" placeholder="请选择销售订单" style="width: 100%">
              <el-option
                v-for="order in salesOrderList"
                :key="order.salesOrderId"
                :label="order.orderNo"
                :value="order.salesOrderId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="生产负责人" required>
            <el-select v-model="formData.producerUserId" placeholder="请选择生产负责人" style="width: 100%">
              <el-option
                v-for="user in userList"
                :key="user.id"
                :label="user.account"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="计划开始日期">
            <el-date-picker
              v-model="formData.planStartDate"
              type="date"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="计划结束日期">
            <el-date-picker
              v-model="formData.planEndDate"
              type="date"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
        </template>
        
        <!-- 独立创建 -->
        <template v-if="dialogType === 'create'">
          <el-form-item label="销售订单">
            <el-select v-model="formData.salesOrderId" placeholder="可选，从销售订单转生产时填写" style="width: 100%">
              <el-option label="无" value="" />
              <el-option
                v-for="order in salesOrderList"
                :key="order.salesOrderId"
                :label="order.orderNo"
                :value="order.salesOrderId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="生产负责人" required>
            <el-select v-model="formData.producerUserId" placeholder="请选择生产负责人" style="width: 100%">
              <el-option
                v-for="user in userList"
                :key="user.id"
                :label="user.account"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="款式" required>
            <el-select v-model="formData.styleId" placeholder="请选择款式" style="width: 100%">
              <el-option
                v-for="style in styleList"
                :key="style.styleId"
                :label="style.styleName"
                :value="style.styleId"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="数量" required>
            <el-input v-model.number="formData.quantity" type="number" min="1" placeholder="请输入数量" />
          </el-form-item>
          <el-form-item label="计划开始日期">
            <el-date-picker
              v-model="formData.planStartDate"
              type="date"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="计划结束日期">
            <el-date-picker
              v-model="formData.planEndDate"
              type="date"
              placeholder="选择日期"
              style="width: 100%"
            />
          </el-form-item>
        </template>
        
        <!-- 进度操作 -->
        <template v-if="dialogType === 'progress'">
          <el-form-item label="生产订单ID" required>
            <el-input v-model="formData.prodOrderId" disabled />
          </el-form-item>
          <el-form-item label="操作类型" required>
            <el-radio-group v-model="formData.action">
              <el-radio-button label="START">开工</el-radio-button>
              <el-radio-button label="FINISH">完工</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </template>
        
        <!-- 发货录入 -->
        <template v-if="dialogType === 'deliver'">
          <el-form-item label="生产订单ID" required>
            <el-input v-model="formData.prodOrderId" disabled />
          </el-form-item>
          <el-form-item label="物流单号" required>
            <el-input v-model="formData.logisticsNo" placeholder="请输入物流单号" />
          </el-form-item>
          <el-form-item label="物流方式" required>
            <el-input v-model="formData.deliveryMethod" placeholder="请输入物流方式" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="生产订单ID">{{ orderDetail.prodOrderId }}</el-descriptions-item>
        <el-descriptions-item label="生产订单号">{{ orderDetail.prodOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="销售订单">{{ getSalesOrderNo(orderDetail.salesOrderId) || orderDetail.salesOrderId }}</el-descriptions-item>
        <el-descriptions-item label="生产负责人">{{ getUserName(orderDetail.producerUserId) || orderDetail.producerUserId }}</el-descriptions-item>
        <el-descriptions-item label="款式">{{ getStyleName(orderDetail.styleId) || orderDetail.styleId }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ orderDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="计划开始日期">{{ formatDate(orderDetail.planStartDate) }}</el-descriptions-item>
        <el-descriptions-item label="计划结束日期">{{ formatDate(orderDetail.planEndDate) }}</el-descriptions-item>
        <el-descriptions-item label="实际开始日期">{{ formatDate(orderDetail.actualStartDate) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际结束日期">{{ formatDate(orderDetail.actualEndDate) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="orderDetail.status === 'FINISHED' || orderDetail.status === 'DELIVERED' ? 'success' : orderDetail.status === 'IN_PROGRESS' ? 'warning' : 'info'">
            {{ formatStatus(orderDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="物流单号">{{ orderDetail.deliveryLogisticsNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物流方式">{{ orderDetail.deliveryMethod || '-' }}</el-descriptions-item>
        <el-descriptions-item label="是否签收">{{ orderDetail.isSigned === 1 ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ orderDetail.createdAt ? new Date(orderDetail.createdAt).toLocaleString('zh-CN') : '-' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.order-tracking {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #303133;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.search-form {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.table-container {
  margin-top: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  text-align: right;
}
</style>