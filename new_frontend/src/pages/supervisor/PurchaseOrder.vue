<template>
  <div class="purchase-order-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>采购端采购订单</span>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="采购订单号">
              <el-input v-model="searchForm.purchaseOrderNo" placeholder="请输入订单号" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="原料">
              <el-select v-model="searchForm.materialId" placeholder="请选择原料" clearable>
                <el-option
                  v-for="material in materialList"
                  :key="material.materialId"
                  :label="material.materialName"
                  :value="material.materialId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
                <el-option label="待匹配" value="PENDING_MATCH" />
                <el-option label="已匹配" value="MATCHED" />
                <el-option label="已完成" value="COMPLETED" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="日期范围">
              <el-date-picker
                v-model="dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
              />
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
        <el-table-column prop="purchaseOrderId" label="订单ID" width="100" />
        <el-table-column prop="purchaseOrderNo" label="订单号" min-width="150" />
        <el-table-column label="原料" min-width="150">
          <template #default="scope">
            {{ getMaterialName(scope.row.materialId) || scope.row.materialId }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="unitPrice" label="单价" width="100" />
        <el-table-column prop="totalAmount" label="总金额" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expectedArrivalDate" label="期望到货日期" width="150" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.purchaseOrderId)">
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
        <el-descriptions-item label="订单ID">{{ orderDetail.purchaseOrderId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ orderDetail.purchaseOrderNo }}</el-descriptions-item>
        <el-descriptions-item label="原料">{{ getMaterialName(orderDetail.materialId) || orderDetail.materialId }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ orderDetail.quantity }}</el-descriptions-item>
        <el-descriptions-item label="单价">{{ orderDetail.unitPrice }}</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ orderDetail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(orderDetail.status) }}</el-descriptions-item>
        <el-descriptions-item label="期望到货日期">{{ orderDetail.expectedArrivalDate }}</el-descriptions-item>
        <el-descriptions-item label="供应商备注">{{ orderDetail.supplierRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="交付要求">{{ orderDetail.deliveryRequirement || '-' }}</el-descriptions-item>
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
import { ref, reactive, onMounted } from 'vue'
import service from '@/utils/request'
import { ElMessage } from 'element-plus'

const searchForm = reactive({
  purchaseOrderNo: '',
  materialId: '',
  status: '',
  startDate: '',
  endDate: ''
})

const dateRange = ref([])

const orderList = ref([])

const materialList = ref([])
const userList = ref([])

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const detailDialogVisible = ref(false)

const orderDetail = reactive({})

const getReferenceData = async () => {
  try {
    const materialResponse = await service.get('/raw/list-simple')
    if (materialResponse.code === 200) {
      materialList.value = materialResponse.data
    }
    
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
  }
}

const getMaterialName = (materialId) => {
  if (!materialId) return ''
  const material = materialList.value.find(item => item.materialId === materialId)
  return material ? material.materialName : ''
}

const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

const getStatusType = (status) => {
  switch (status) {
    case 'PENDING_MATCH':
      return 'info'
    case 'MATCHED':
      return 'warning'
    case 'COMPLETED':
      return 'success'
    default:
      return ''
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'PENDING_MATCH':
      return '待匹配'
    case 'MATCHED':
      return '已匹配'
    case 'COMPLETED':
      return '已完成'
    default:
      return status
  }
}

const resetForm = () => {
  searchForm.purchaseOrderNo = ''
  searchForm.materialId = ''
  searchForm.status = ''
  dateRange.value = []
  searchForm.startDate = ''
  searchForm.endDate = ''
}

const handleSearch = () => {
  if (dateRange.value && dateRange.value.length === 2) {
    searchForm.startDate = dateRange.value[0]
    searchForm.endDate = dateRange.value[1]
  } else {
    searchForm.startDate = ''
    searchForm.endDate = ''
  }
  pagination.currentPage = 1
  getOrderList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  getOrderList()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getOrderList()
}

const getOrderList = async () => {
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.purchaseOrderNo) {
      params.purchaseOrderNo = searchForm.purchaseOrderNo
    }
    if (searchForm.materialId) {
      params.materialId = searchForm.materialId
    }
    if (searchForm.status) {
      params.status = searchForm.status
    }
    if (searchForm.startDate) {
      params.startDate = searchForm.startDate
    }
    if (searchForm.endDate) {
      params.endDate = searchForm.endDate
    }
    
    const response = await service.post('/order/purchase/list', params)
    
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

const handleViewDetail = async (purchaseOrderId) => {
  try {
    const response = await service.get(`/order/purchase/detail/${purchaseOrderId}`)
    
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

onMounted(async () => {
  await getReferenceData()
  getOrderList()
})
</script>

<style scoped>
.purchase-order-container {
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
