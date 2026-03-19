<template>
  <div class="production-tracking-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>生产跟踪</span>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="生产订单号">
              <el-input v-model="searchForm.prodOrderNo" placeholder="请输入生产订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="销售订单ID">
              <el-input v-model="searchForm.salesOrderId" type="number" placeholder="请输入销售订单ID" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="生产负责人ID">
              <el-input v-model="searchForm.producerUserId" type="number" placeholder="请输入生产负责人ID" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="款式ID">
              <el-input v-model="searchForm.styleId" type="number" placeholder="请输入款式ID" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态">
                <el-option label="待生产" value="PENDING" />
                <el-option label="待生产" value="PENDING_PROD" />
                <el-option label="生产中" value="IN_PROGRESS" />
                <el-option label="生产中" value="IN_PROD" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="18">
            <el-form-item label="操作">
              <el-button @click="resetForm">重置</el-button>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 生产订单列表 -->
    <el-card class="list-card">
      <el-table :data="orderList" style="width: 100%">
        <el-table-column prop="prodOrderId" label="生产订单ID" width="120" />
        <el-table-column prop="prodOrderNo" label="生产订单号" min-width="180" />
        <el-table-column label="销售订单" min-width="180">
          <template #default="scope">
            {{ getSalesOrderNo(scope.row.salesOrderId) || scope.row.salesOrderId }}
          </template>
        </el-table-column>
        <el-table-column label="生产负责人" min-width="140">
          <template #default="scope">
            {{ getUserName(scope.row.producerUserId) || scope.row.producerUserId }}
          </template>
        </el-table-column>
        <el-table-column label="款式" min-width="150">
          <template #default="scope">
            {{ getStyleName(scope.row.styleId) || scope.row.styleId }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="planStartDate" label="计划开始时间" width="180" />
        <el-table-column prop="planEndDate" label="计划结束时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.prodOrderId)">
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

    <!-- 生产订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="生产订单详情"
      width="70%"
    >
      <el-descriptions :column="3" border>
        <el-descriptions-item label="生产订单ID">{{ orderDetail.prodOrderId }}</el-descriptions-item>
        <el-descriptions-item label="生产订单号">{{ orderDetail.prodOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="销售订单">{{ getSalesOrderNo(orderDetail.salesOrderId) || orderDetail.salesOrderId }}</el-descriptions-item>
        <el-descriptions-item label="生产负责人">{{ getUserName(orderDetail.producerUserId) || orderDetail.producerUserId }}</el-descriptions-item>
        <el-descriptions-item label="款式">{{ getStyleName(orderDetail.styleId) || orderDetail.styleId }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(orderDetail.status) }}</el-descriptions-item>
        <el-descriptions-item label="计划开始时间">{{ orderDetail.planStartDate }}</el-descriptions-item>
        <el-descriptions-item label="计划结束时间">{{ orderDetail.planEndDate }}</el-descriptions-item>
        <el-descriptions-item label="实际开始时间">{{ orderDetail.actualStartDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="实际结束时间">{{ orderDetail.actualEndDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ orderDetail.createdAt ? new Date(orderDetail.createdAt).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ orderDetail.updatedAt ? new Date(orderDetail.updatedAt).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <!-- 生产详情 -->
      <div class="detail-section" v-if="orderDetail.productionDetails && orderDetail.productionDetails.length > 0">
        <h4 style="margin-top: 20px; margin-bottom: 10px;">生产详情</h4>
        <el-table :data="orderDetail.productionDetails" style="width: 100%">
          <el-table-column prop="detailId" label="详情ID" width="100" />
          <el-table-column prop="sizeSpec" label="尺码" width="100" />
          <el-table-column prop="colorSpec" label="颜色" width="100" />
          <el-table-column prop="plannedQuantity" label="计划数量" width="120" />
          <el-table-column prop="actualQuantity" label="实际数量" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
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
  prodOrderNo: '',
  salesOrderId: '',
  producerUserId: '',
  styleId: '',
  status: ''
})

// 生产订单列表
const orderList = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 详情对话框状态
const detailDialogVisible = ref(false)

// 生产订单详情
const orderDetail = reactive({})

// 参考数据列表
const styleList = ref([])
const userList = ref([])
const salesOrderList = ref([])

// 获取参考数据
const getReferenceData = async () => {
  try {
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
    
    // 获取销售订单列表
    const salesOrderResponse = await service.get('/order/sales/list-simple')
    if (salesOrderResponse.code === 200) {
      salesOrderList.value = salesOrderResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
  }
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

// 根据ID获取销售订单号
const getSalesOrderNo = (salesOrderId) => {
  if (!salesOrderId) return ''
  const salesOrder = salesOrderList.value.find(item => item.salesOrderId === salesOrderId)
  return salesOrder ? salesOrder.orderNo : ''
}

// 状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'PENDING':
    case 'PENDING_PROD':
      return 'info'
    case 'IN_PROGRESS':
    case 'IN_PROD':
      return 'warning'
    case 'COMPLETED':
      return 'success'
    case 'CANCELLED':
      return 'danger'
    default:
      return 'info'
  }
}

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'PENDING':
    case 'PENDING_PROD':
      return '待生产'
    case 'IN_PROGRESS':
    case 'IN_PROD':
      return '生产中'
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
  searchForm.prodOrderNo = ''
  searchForm.salesOrderId = ''
  searchForm.producerUserId = ''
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

// 获取生产订单列表
const getOrderList = async () => {
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.prodOrderNo) {
      params.prodOrderNo = searchForm.prodOrderNo
    }
    if (searchForm.salesOrderId) {
      params.salesOrderId = searchForm.salesOrderId
    }
    if (searchForm.producerUserId) {
      params.producerUserId = searchForm.producerUserId
    }
    if (searchForm.styleId) {
      params.styleId = searchForm.styleId
    }
    if (searchForm.status) {
      params.status = searchForm.status
    }
    
    const response = await service.post('/order/production/list', params)
    
    if (response.code === 200) {
      orderList.value = response.data.rows
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取生产订单列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 查看详情
const handleViewDetail = async (prodOrderId) => {
  try {
    const response = await service.get(`/order/production/detail/${prodOrderId}`)
    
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
.production-tracking-container {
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

.detail-section {
  margin-top: 20px;
}
</style>