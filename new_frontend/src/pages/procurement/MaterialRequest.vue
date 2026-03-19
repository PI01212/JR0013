<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Edit, Check, View } from '@element-plus/icons-vue'
import request from '@/utils/request'
import service from '@/utils/request'

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  requestNo: '',
  prodOrderId: '',
  materialId: '',
  status: 'PENDING_MATCH'
})

const materialRequests = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentRequest = ref(null)
const requestDetail = ref({})

const matchForm = reactive({
  requestId: '',
  purchaseOrderId: ''
})

// 参考数据列表
const prodOrderList = ref([])
const materialList = ref([])
const userList = ref([])
const purchaseOrderList = ref([])

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待匹配', value: 'PENDING_MATCH' },
  { label: '已匹配', value: 'MATCHED' },
  { label: '已到货', value: 'ARRIVED' },
  { label: '已取消', value: 'CANCELLED' }
]

const getMaterialRequestList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/order/material-request/list',
      method: 'post',
      data: {
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        ...searchForm
      }
    })
    if (res.code === 200) {
      materialRequests.value = res.data.rows
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('获取需求单列表失败')
    console.error('获取需求单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  getMaterialRequestList()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = key === 'status' ? 'PENDING_MATCH' : ''
  })
  currentPage.value = 1
  getMaterialRequestList()
}

const viewRequestDetail = async (req) => {
  try {
    const res = await request({
      url: `/order/material-request/detail/${req.requestId}`,
      method: 'get'
    })
    if (res.code === 200) {
      requestDetail.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取需求单详情失败')
    console.error('获取需求单详情失败:', error)
  }
}

const openMatchDialog = (req) => {
  currentRequest.value = req
  matchForm.requestId = req.requestId
  matchForm.purchaseOrderId = ''
  dialogVisible.value = true
}

const submitMatch = async () => {
  if (!matchForm.purchaseOrderId) {
    ElMessage.warning('请输入采购订单ID')
    return
  }
  
  try {
    const res = await request({
      url: '/order/material-request/match',
      method: 'post',
      data: {
        requestId: matchForm.requestId,
        purchaseOrderId: matchForm.purchaseOrderId
      }
    })
    
    if (res.code === 200) {
      ElMessage.success('匹配成功')
      dialogVisible.value = false
      getMaterialRequestList()
    }
  } catch (error) {
    ElMessage.error('匹配失败')
    console.error('匹配失败:', error)
  }
}

const formatStatus = (status) => {
  const statusMap = {
    'PENDING_MATCH': '待匹配',
    'MATCHED': '已匹配',
    'ARRIVED': '已到货',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

// 获取参考数据
const getReferenceData = async () => {
  try {
    // 获取生产订单列表
    const prodOrderResponse = await service.get('/order/production/list-simple')
    if (prodOrderResponse.code === 200) {
      prodOrderList.value = prodOrderResponse.data
    }
    
    // 获取原料列表
    const materialResponse = await service.get('/raw/list-simple')
    if (materialResponse.code === 200) {
      materialList.value = materialResponse.data
    }
    
    // 获取用户列表
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
    
    // 获取采购订单列表
    const purchaseOrderResponse = await service.get('/order/purchase/list-simple')
    if (purchaseOrderResponse.code === 200) {
      purchaseOrderList.value = purchaseOrderResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
    console.error('获取参考数据失败:', error)
  }
}

// 根据ID获取生产订单编号
const getProdOrderNo = (prodOrderId) => {
  if (!prodOrderId) return ''
  const prodOrder = prodOrderList.value.find(item => item.prodOrderId === prodOrderId)
  return prodOrder ? prodOrder.prodOrderNo : ''
}

// 根据ID获取原料名称
const getMaterialName = (materialId) => {
  if (!materialId) return ''
  const material = materialList.value.find(item => item.materialId === materialId)
  return material ? material.materialName : ''
}

// 根据ID获取用户名称
const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

// 根据ID获取采购订单编号
const getPurchaseOrderNo = (purchaseOrderId) => {
  if (!purchaseOrderId) return ''
  const purchaseOrder = purchaseOrderList.value.find(item => item.purchaseOrderId === purchaseOrderId)
  return purchaseOrder ? purchaseOrder.purchaseOrderNo : ''
}

onMounted(async () => {
  await getReferenceData()
  getMaterialRequestList()
})
</script>

<template>
  <div class="material-request">
    <div class="page-header">
      <h2>需求单匹配</h2>
    </div>
    
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" @submit.prevent="handleSearch">
        <el-form-item label="需求单号">
          <el-input v-model="searchForm.requestNo" placeholder="请输入需求单号" />
        </el-form-item>
        <el-form-item label="生产订单ID">
          <el-input v-model="searchForm.prodOrderId" placeholder="请输入生产订单ID" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态">
            <el-option v-for="option in statusOptions" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card">
      <el-table :data="materialRequests" style="width: 100%" v-loading="loading" border>
        <el-table-column prop="requestNo" label="需求单号" width="180" />
        <el-table-column label="生产订单" width="150">
          <template #default="scope">
            {{ getProdOrderNo(scope.row.prodOrderId) || scope.row.prodOrderId }}
          </template>
        </el-table-column>
        <el-table-column label="原料" width="150">
          <template #default="scope">
            {{ getMaterialName(scope.row.materialId) || scope.row.materialId }}
          </template>
        </el-table-column>
        <el-table-column prop="requiredQuantity" label="需求数量" width="100" />
        <el-table-column prop="requiredDate" label="需求日期" width="150">
          <template #default="scope">
            {{ formatDate(scope.row.requiredDate) }}
          </template>
        </el-table-column>
        <el-table-column label="提报人" width="120">
          <template #default="scope">
            {{ getUserName(scope.row.requesterUserId) || scope.row.requesterUserId }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ARRIVED' ? 'success' : scope.row.status === 'CANCELLED' ? 'danger' : scope.row.status === 'MATCHED' ? 'warning' : 'info'">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewRequestDetail(scope.row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button size="small" type="primary" v-if="scope.row.status === 'PENDING_MATCH'" @click="openMatchDialog(scope.row)">
              <el-icon><Check /></el-icon>
              匹配
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="getMaterialRequestList"
          @current-change="getMaterialRequestList"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      title="匹配采购订单"
      width="500px"
    >
      <el-form :model="matchForm" label-width="120px">
        <el-form-item label="需求单号">
          <el-input :value="currentRequest?.requestNo" disabled />
        </el-form-item>
        <el-form-item label="原料">
          <el-input :value="getMaterialName(currentRequest?.materialId) || currentRequest?.materialId" disabled />
        </el-form-item>
        <el-form-item label="需求数量">
          <el-input :value="currentRequest?.requiredQuantity" disabled />
        </el-form-item>
        <el-form-item label="采购订单" required>
          <el-select v-model="matchForm.purchaseOrderId" placeholder="请选择采购订单" style="width: 100%">
            <el-option
              v-for="purchaseOrder in purchaseOrderList"
              :key="purchaseOrder.purchaseOrderId"
              :label="purchaseOrder.purchaseOrderNo"
              :value="purchaseOrder.purchaseOrderId"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitMatch">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="detailDialogVisible"
      title="需求单详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="需求ID">{{ requestDetail.requestId }}</el-descriptions-item>
        <el-descriptions-item label="需求单号">{{ requestDetail.requestNo }}</el-descriptions-item>
        <el-descriptions-item label="生产订单">{{ getProdOrderNo(requestDetail.prodOrderId) || requestDetail.prodOrderId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="原料">{{ getMaterialName(requestDetail.materialId) || requestDetail.materialId }}</el-descriptions-item>
        <el-descriptions-item label="需求数量">{{ requestDetail.requiredQuantity }}</el-descriptions-item>
        <el-descriptions-item label="需求日期">{{ formatDate(requestDetail.requiredDate) }}</el-descriptions-item>
        <el-descriptions-item label="提报人">{{ getUserName(requestDetail.requesterUserId) || requestDetail.requesterUserId }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="requestDetail.status === 'ARRIVED' ? 'success' : requestDetail.status === 'CANCELLED' ? 'danger' : requestDetail.status === 'MATCHED' ? 'warning' : 'info'">
            {{ formatStatus(requestDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="匹配采购订单">{{ getPurchaseOrderNo(requestDetail.purchaseOrderId) || requestDetail.purchaseOrderId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="是否到货">{{ requestDetail.isArrived ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ requestDetail.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ requestDetail.createdAt ? new Date(requestDetail.createdAt).toLocaleString('zh-CN') : '-' }}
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
.material-request {
  width: 100%;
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

.search-card {
  margin-bottom: 20px;
}

.list-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>