<template>
  <div class="order-tracking-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>生产端订单跟踪</span>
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
            <el-form-item label="销售订单">
              <el-select v-model="searchForm.salesOrderId" placeholder="请选择销售订单" clearable>
                <el-option
                  v-for="order in salesOrderList"
                  :key="order.salesOrderId"
                  :label="order.orderNo"
                  :value="order.salesOrderId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="生产负责人">
              <el-select v-model="searchForm.producerUserId" placeholder="请选择生产负责人" clearable>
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
                <el-option label="待生产" value="PENDING" />
                <el-option label="生产中" value="IN_PROGRESS" />
                <el-option label="已完工" value="FINISHED" />
                <el-option label="已发货" value="DELIVERED" />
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
      <el-table :data="productionOrders" style="width: 100%">
        <el-table-column prop="prodOrderId" label="订单ID" width="100" />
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
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="getOrderDetail(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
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
    </el-card>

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

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import service from '@/utils/request'

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  prodOrderNo: '',
  salesOrderId: '',
  producerUserId: '',
  styleId: '',
  status: ''
})

const productionOrders = ref([])
const loading = ref(false)

const detailDialogVisible = ref(false)
const orderDetail = ref({})

const salesOrderList = ref([])
const styleList = ref([])
const userList = ref([])

const getProductionOrderList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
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
    
    const res = await service.post('/order/production/list', params)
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

const handleSearch = () => {
  currentPage.value = 1
  getProductionOrderList()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  currentPage.value = 1
  getProductionOrderList()
}

const getOrderDetail = async (order) => {
  try {
    const res = await service.get(`/order/production/detail/${order.prodOrderId}`)
    if (res.code === 200) {
      orderDetail.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取详情失败')
    console.error('获取详情失败:', error)
  }
}

const formatStatus = (status) => {
  const statusMap = {
    'PENDING': '待生产',
    'IN_PROGRESS': '生产中',
    'FINISHED': '已完工',
    'DELIVERED': '已发货'
  }
  return statusMap[status] || status
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

const getReferenceData = async () => {
  try {
    const salesOrderResponse = await service.get('/order/sales/list-simple')
    if (salesOrderResponse.code === 200) {
      salesOrderList.value = salesOrderResponse.data
    }
    
    const styleResponse = await service.get('/prod/list-simple')
    if (styleResponse.code === 200) {
      styleList.value = styleResponse.data
    }
    
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
    console.error('获取参考数据失败:', error)
  }
}

const getSalesOrderNo = (salesOrderId) => {
  if (!salesOrderId) return ''
  const salesOrder = salesOrderList.value.find(item => item.salesOrderId === salesOrderId)
  return salesOrder ? salesOrder.orderNo : ''
}

const getStyleName = (styleId) => {
  if (!styleId) return ''
  const style = styleList.value.find(item => item.styleId === styleId)
  return style ? style.styleName : ''
}

const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

const resetForm = () => {
  handleReset()
}

onMounted(async () => {
  await getReferenceData()
  getProductionOrderList()
})
</script>

<style scoped>
.order-tracking-container {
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
