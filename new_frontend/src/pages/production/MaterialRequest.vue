<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, Close } from '@element-plus/icons-vue'
import request from '@/utils/request'
import service from '@/utils/request'

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  requestNo: '',
  prodOrderId: '',
  materialId: '',
  status: '',
  requesterUserId: ''
})

const materialRequests = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentRequest = ref(null)
const requestDetail = ref({})

const formData = reactive({
  prodOrderId: '',
  materialId: '',
  requiredQuantity: 1,
  requiredDate: '',
  remark: ''
})

const statusOptions = [
  { label: '全部', value: '' },
  { label: '待匹配', value: 'PENDING_MATCH' },
  { label: '已匹配', value: 'MATCHED' },
  { label: '已到货', value: 'ARRIVED' },
  { label: '已取消', value: 'CANCELLED' }
]

// 参考数据列表
const prodOrderList = ref([])
const materialList = ref([])
const userList = ref([])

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
    ElMessage.error('获取原料需求列表失败')
    console.error('获取原料需求列表失败:', error)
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
    searchForm[key] = ''
  })
  currentPage.value = 1
  getMaterialRequestList()
}

const openCreateDialog = () => {
  Object.keys(formData).forEach(key => {
    formData[key] = key === 'requiredQuantity' ? 1 : ''
  })
  dialogVisible.value = true
}

const submitRequest = async () => {
  try {
    const res = await request({
      url: '/order/material-request/create',
      method: 'post',
      data: {
        prodOrderId: formData.prodOrderId,
        materialId: formData.materialId,
        requiredQuantity: formData.requiredQuantity,
        requiredDate: formData.requiredDate,
        remark: formData.remark
      }
    })
    
    if (res.code === 200) {
      ElMessage.success('提报成功')
      dialogVisible.value = false
      getMaterialRequestList()
    }
  } catch (error) {
    ElMessage.error('提报失败')
    console.error('提报失败:', error)
  }
}

const cancelRequest = async (req) => {
  try {
    await ElMessageBox.confirm('确定要取消这个原料需求吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await request({
      url: `/order/material-request/cancel/${req.requestId}`,
      method: 'delete'
    })
    
    if (res.code === 200) {
      ElMessage.success('取消成功')
      getMaterialRequestList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
      console.error('取消失败:', error)
    }
  }
}

const getRequestDetail = async (req) => {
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
    ElMessage.error('获取详情失败')
    console.error('获取详情失败:', error)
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

onMounted(async () => {
  await getReferenceData()
  getMaterialRequestList()
})
</script>

<template>
  <div class="material-request">
    <div class="page-header">
      <h2>原料需求提报</h2>
      <div class="action-buttons">
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon>提报原料需求
        </el-button>
      </div>
    </div>
    
    <div class="search-form">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">
        <el-form-item label="需求单号">
          <el-input v-model="searchForm.requestNo" placeholder="请输入需求单号" style="width: 180px" />
        </el-form-item>
        <el-form-item label="生产订单">
          <el-select v-model="searchForm.prodOrderId" placeholder="请选择生产订单" style="width: 180px">
            <el-option label="全部" value="" />
            <el-option
              v-for="order in prodOrderList"
              :key="order.prodOrderId"
              :label="order.prodOrderNo"
              :value="order.prodOrderId"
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
    
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="materialRequests"
        style="width: 100%"
        border
      >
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
            <el-button size="small" @click="getRequestDetail(scope.row)">查看详情</el-button>
            <el-button size="small" type="danger" @click="cancelRequest(scope.row)" v-if="scope.row.status === 'PENDING_MATCH'">
              取消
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
    </div>
    
    <el-dialog
      v-model="dialogVisible"
      title="提报原料需求"
      width="500px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="生产订单">
          <el-select v-model="formData.prodOrderId" placeholder="可选，关联生产订单" style="width: 100%">
            <el-option label="无" value="" />
            <el-option
              v-for="order in prodOrderList"
              :key="order.prodOrderId"
              :label="order.prodOrderNo"
              :value="order.prodOrderId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="原料" required>
          <el-select v-model="formData.materialId" placeholder="请选择原料" style="width: 100%">
            <el-option
              v-for="material in materialList"
              :key="material.materialId"
              :label="material.materialName"
              :value="material.materialId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="需求数量" required>
          <el-input v-model.number="formData.requiredQuantity" type="number" min="0.01" step="0.01" placeholder="请输入需求数量" />
        </el-form-item>
        <el-form-item label="需求日期" required>
          <el-date-picker
            v-model="formData.requiredDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRequest">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="detailDialogVisible"
      title="原料需求详情"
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
        <el-descriptions-item label="匹配采购订单ID">{{ requestDetail.matchedPurchaseOrderId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="是否到货">{{ requestDetail.status === 'ARRIVED' ? '是' : '否' }}</el-descriptions-item>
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