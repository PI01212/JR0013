<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, View, Check, Upload } from '@element-plus/icons-vue'
import request from '@/utils/request'
import service from '@/utils/request'

const workOrders = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = reactive({
  woNo: '',
  type: '',
  status: ''
})

const workOrderTypes = [
  { label: '销售检查', value: 'SALES_CHECK' },
  { label: '生产检查', value: 'PROD_CHECK' },
  { label: '采购检查', value: 'PROCUREMENT_CHECK' },
  { label: '质量检查', value: 'QUALITY_CHECK' }
]

const workOrderStatuses = [
  { label: '全部', value: '' },
  { label: '待接收', value: 'PENDING_RECEIVE' },
  { label: '处理中', value: 'PROCESSING' },
  { label: '待审核', value: 'PENDING_AUDIT' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已驳回', value: 'REJECTED' },
  { label: '已取消', value: 'CANCELLED' }
]

const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentWorkOrder = ref(null)
const workOrderDetail = ref({})

const evidenceForm = reactive({
  workOrderId: '',
  evidenceContent: '',
  fileUrls: []
})

const fileList = ref([])

// 参考数据列表
const userList = ref([])

// 获取参考数据
const getReferenceData = async () => {
  try {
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

// 根据ID获取用户名称
const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

const getWorkOrderList = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/supervision/work-order/list',
      method: 'post',
      data: {
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        ...searchForm
      }
    })
    if (res.code === 200) {
      workOrders.value = res.data.rows
      total.value = res.data.total
    }
  } catch (error) {
    ElMessage.error('获取工单列表失败')
    console.error('获取工单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  getWorkOrderList()
}

const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  currentPage.value = 1
  getWorkOrderList()
}

const viewWorkOrderDetail = async (order) => {
  try {
    const res = await request({
      url: `/supervision/work-order/detail/${order.workOrderId}`,
      method: 'get'
    })
    if (res.code === 200) {
      workOrderDetail.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取工单详情失败')
    console.error('获取工单详情失败:', error)
  }
}

const receiveWorkOrder = async (order) => {
  try {
    await ElMessageBox.confirm('确定要接收这个工单吗？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await request({
      url: '/supervision/work-order/receive',
      method: 'post',
      data: {
        workOrderId: order.workOrderId
      }
    })
    
    if (res.code === 200) {
      ElMessage.success('接收成功')
      getWorkOrderList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('接收失败')
      console.error('接收失败:', error)
    }
  }
}

const openSubmitEvidenceDialog = (order) => {
  currentWorkOrder.value = order
  evidenceForm.workOrderId = order.workOrderId
  evidenceForm.evidenceContent = ''
  evidenceForm.fileUrls = []
  fileList.value = []
  dialogVisible.value = true
}

const handleUploadChange = (uploadFile, uploadFiles) => {
  fileList.value = uploadFiles
}

const handleUploadSuccess = (response, uploadFile) => {
  if (response.code === 200) {
    const fileUrl = response.data
    if (fileUrl && !evidenceForm.fileUrls.includes(fileUrl)) {
      evidenceForm.fileUrls.push(fileUrl)
    }
  }
}

const submitEvidence = async () => {
  if (!evidenceForm.evidenceContent.trim()) {
    ElMessage.warning('请输入反馈内容')
    return
  }
  
  if (evidenceForm.fileUrls.length === 0) {
    ElMessage.warning('请至少上传一个凭证文件')
    return
  }
  
  try {
    const res = await request({
      url: '/supervision/work-order/evidence',
      method: 'post',
      data: evidenceForm
    })
    
    if (res.code === 200) {
      ElMessage.success('提交成功')
      dialogVisible.value = false
      getWorkOrderList()
    }
  } catch (error) {
    ElMessage.error('提交失败')
    console.error('提交失败:', error)
  }
}

const formatStatus = (status) => {
  const statusMap = {
    'PENDING_RECEIVE': '待接收',
    'PROCESSING': '处理中',
    'PENDING_AUDIT': '待审核',
    'COMPLETED': '已完成',
    'REJECTED': '已驳回',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const formatType = (type) => {
  const typeMap = {
    'SALES_CHECK': '销售检查',
    'PROD_CHECK': '生产检查',
    'PROCUREMENT_CHECK': '采购检查',
    'QUALITY_CHECK': '质量检查'
  }
  return typeMap[type] || type
}

const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleString('zh-CN')
}

onMounted(async () => {
  await getReferenceData()
  getWorkOrderList()
})
</script>

<template>
  <div class="work-order-container">
    <div class="header">
      <h2>生产工单管理</h2>
    </div>
    
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" @submit.prevent="handleSearch">
        <el-form-item label="工单编号">
          <el-input v-model="searchForm.woNo" placeholder="请输入工单编号" />
        </el-form-item>
        <el-form-item label="工单类型">
          <el-select v-model="searchForm.type" placeholder="请选择工单类型">
            <el-option v-for="type in workOrderTypes" :key="type.value" :label="type.label" :value="type.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="工单状态">
          <el-select v-model="searchForm.status" placeholder="请选择工单状态">
            <el-option v-for="status in workOrderStatuses" :key="status.value" :label="status.label" :value="status.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card">
      <el-table :data="workOrders" style="width: 100%" v-loading="loading" border>
        <el-table-column prop="woNo" label="工单编号" width="180" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            {{ formatType(scope.row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'COMPLETED' ? 'success' : scope.row.status === 'REJECTED' || scope.row.status === 'CANCELLED' ? 'danger' : scope.row.status === 'PENDING_AUDIT' ? 'warning' : scope.row.status === 'PROCESSING' ? 'primary' : 'info'">
              {{ formatStatus(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.deadline) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewWorkOrderDetail(scope.row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button size="small" type="primary" v-if="scope.row.status === 'PENDING_RECEIVE'" @click="receiveWorkOrder(scope.row)">
              <el-icon><Check /></el-icon>
              接收
            </el-button>
            <el-button size="small" type="success" v-if="scope.row.status === 'PROCESSING'" @click="openSubmitEvidenceDialog(scope.row)">
              <el-icon><Upload /></el-icon>
              提交凭证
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
          @size-change="getWorkOrderList"
          @current-change="getWorkOrderList"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      title="提交凭证"
      width="600px"
    >
      <el-form :model="evidenceForm" label-width="120px">
        <el-form-item label="工单编号">
          <el-input :value="currentWorkOrder?.woNo" disabled />
        </el-form-item>
        <el-form-item label="反馈内容" required>
          <el-input
            v-model="evidenceForm.evidenceContent"
            type="textarea"
            :rows="4"
            placeholder="请输入反馈内容"
          />
        </el-form-item>
        <el-form-item label="凭证文件" required>
          <el-upload
            v-model:file-list="fileList"
            action="/api/common/file/upload"
            name="file"
            :on-success="handleUploadSuccess"
            :on-change="handleUploadChange"
            :auto-upload="true"
            multiple
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择文件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                请上传至少一个凭证文件
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitEvidence">提交</el-button>
        </span>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="detailDialogVisible"
      title="工单详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单编号">{{ workOrderDetail.woNo }}</el-descriptions-item>
        <el-descriptions-item label="工单类型">{{ formatType(workOrderDetail.type) }}</el-descriptions-item>
        <el-descriptions-item label="工单状态">
          <el-tag :type="workOrderDetail.status === 'COMPLETED' ? 'success' : workOrderDetail.status === 'REJECTED' || workOrderDetail.status === 'CANCELLED' ? 'danger' : workOrderDetail.status === 'PENDING_AUDIT' ? 'warning' : workOrderDetail.status === 'PROCESSING' ? 'primary' : 'info'">
            {{ formatStatus(workOrderDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ workOrderDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="详细内容" :span="2">
          {{ workOrderDetail.contentDetail }}
        </el-descriptions-item>
        <el-descriptions-item label="发起人">{{ getUserName(workOrderDetail.issuerUserId) || workOrderDetail.issuerUserId }}</el-descriptions-item>
        <el-descriptions-item label="目标用户">{{ getUserName(workOrderDetail.targetUserId) || workOrderDetail.targetUserId }}</el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDate(workOrderDetail.deadline) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(workOrderDetail.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="反馈内容" :span="2">
          {{ workOrderDetail.evidenceContent || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="驳回原因" :span="2">
          {{ workOrderDetail.rejectReason || '-' }}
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
.work-order-container {
  width: 100%;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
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