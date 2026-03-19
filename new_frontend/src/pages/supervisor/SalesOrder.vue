<template>
  <div class="sales-order-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>跟单端销售订单</span>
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
            <el-form-item label="客户">
              <el-select v-model="searchForm.customerId" placeholder="请选择客户" clearable>
                <el-option
                  v-for="customer in customerList"
                  :key="customer.customerId"
                  :label="customer.customerName"
                  :value="customer.customerId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="跟单员">
              <el-select v-model="searchForm.followerUserId" placeholder="请选择跟单员" clearable>
                <el-option
                  v-for="user in userList"
                  :key="user.id"
                  :label="user.account"
                  :value="user.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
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
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.salesOrderId)">
              查看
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
import service from '@/utils/request'
import { ElMessage } from 'element-plus'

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
const detailDialogVisible = ref(false)

// 订单详情
const orderDetail = reactive({})

// 参考数据列表
const customerList = ref([])
const styleList = ref([])
const userList = ref([])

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
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.orderNo) {
      params.orderNo = searchForm.orderNo
    }
    if (searchForm.customerId) {
      params.customerId = searchForm.customerId
    }
    if (searchForm.followerUserId) {
      params.followerUserId = searchForm.followerUserId
    }
    if (searchForm.styleId) {
      params.styleId = searchForm.styleId
    }
    if (searchForm.status) {
      params.status = searchForm.status
    }
    
    const response = await service.post('/order/sales/list', params)
    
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

.text-right {
  text-align: right;
}
</style>