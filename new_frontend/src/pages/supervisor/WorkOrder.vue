<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { Document, Plus, Edit, Delete, View, Check, Close } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

// 工单列表数据
const workOrders = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const router = useRouter()

// 搜索条件
const searchForm = reactive({
  woNo: '',
  type: '',
  status: '',
  startDate: '',
  endDate: ''
})

// 工单类型选项
const workOrderTypes = [
  { label: '销售检查', value: 'SALES_CHECK' },
  { label: '生产检查', value: 'PROD_CHECK' },
  { label: '采购检查', value: 'PROCUREMENT_CHECK' },
  { label: '质量检查', value: 'QUALITY_CHECK' }
]

// 工单状态选项
const workOrderStatuses = [
  { label: '待接收', value: 'PENDING_RECEIVE' },
  { label: '处理中', value: 'PROCESSING' },
  { label: '待审核', value: 'PENDING_AUDIT' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已驳回', value: 'REJECTED' },
  { label: '已取消', value: 'CANCELLED' }
]

// 模态框状态
const dialogVisible = ref(false)
const dialogTitle = ref('')
const currentWorkOrder = ref(null)

// 凭证列表模态框
const evidenceDialogVisible = ref(false)
const evidenceList = ref([])
const evidenceLoading = ref(false)

// 表单数据
const form = reactive({
  title: '',
  type: '',
  targetUserId: '',
  contentDetail: '',
  deadline: ''
})

// 审核表单
const auditForm = reactive({
  workOrderId: '',
  passed: true,
  rejectReason: ''
})

// 初始化获取工单列表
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
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getWorkOrderList()
}

// 重置搜索
const handleReset = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = ''
  })
  currentPage.value = 1
  getWorkOrderList()
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  getWorkOrderList()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getWorkOrderList()
}

// 打开新建工单对话框
const openCreateDialog = () => {
  dialogTitle.value = '发起工单'
  currentWorkOrder.value = null
  Object.keys(form).forEach(key => {
    form[key] = ''
  })
  dialogVisible.value = true
}

// 打开编辑工单对话框
const openEditDialog = (order) => {
  dialogTitle.value = '编辑工单'
  currentWorkOrder.value = order
  Object.keys(form).forEach(key => {
    form[key] = order[key]
  })
  dialogVisible.value = true
}

// 保存工单
const saveWorkOrder = async () => {
  try {
    let url, data
    if (currentWorkOrder.value?.workOrderId) {
      // 更新工单
      url = '/supervision/work-order/update'
      data = {
        workOrderId: currentWorkOrder.value.workOrderId,
        ...form
      }
    } else {
      // 创建工单
      url = '/supervision/work-order/create'
      data = form
    }
    const res = await request({
      url,
      method: 'post',
      data
    })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      getWorkOrderList()
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 删除工单
const deleteWorkOrder = (orderId) => {
  ElMessageBox.confirm('确定要删除这个工单吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const res = await request({
        url: '/supervision/work-order/delete',
        method: 'post',
        data: { workOrderId: orderId }
      })
      if (res.code === 200) {
        ElMessage.success('删除成功')
        getWorkOrderList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 查看工单详情
const viewWorkOrderDetail = (order) => {
  // 可以跳转到详情页或显示详情对话框
  ElNotification({
    title: '工单详情',
    message: `标题: ${order.title}\n类型: ${order.type}\n状态: ${order.status}\n内容: ${order.contentDetail}`,
    duration: 0
  })
}

// 查看凭证列表
const viewEvidenceList = async (order) => {
  try {
    evidenceLoading.value = true
    // 清空之前的凭证数据
    evidenceList.value = []
    
    const res = await request({
      url: `/supervision/work-order/evidence/${order.workOrderId}`,
      method: 'get'
    })
    
    if (res.code === 200) {
      // 处理fileUrls字段，将字符串解析为数组
      evidenceList.value = res.data.map(item => ({
        ...item,
        fileUrls: Array.isArray(item.fileUrls) ? item.fileUrls : JSON.parse(item.fileUrls.replace(/`/g, ''))
      }))
      evidenceDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取凭证列表失败')
    console.error('获取凭证列表失败:', error)
  } finally {
    evidenceLoading.value = false
  }
}

// 审核工单
const openAuditDialog = (order) => {
  auditForm.workOrderId = order.workOrderId
  auditForm.passed = true
  auditForm.rejectReason = ''
  
  ElMessageBox.confirm('请选择审核结果', '审核工单', {
    confirmButtonText: '通过',
    cancelButtonText: '驳回',
    type: 'question'
  }).then(async () => {
    // 通过
    await submitAudit(true, '')
  }).catch(async (action) => {
    if (action !== 'cancel') {
      // 驳回，需要输入理由
      ElMessageBox.prompt('请输入驳回理由', '驳回工单', {
        confirmButtonText: '确定',
        cancelButtonText: '取消'
      }).then(async ({ value }) => {
        await submitAudit(false, value)
      })
    }
  })
}

// 提交审核
const submitAudit = async (passed, rejectReason) => {
  try {
    const res = await request({
      url: '/supervision/work-order/audit',
      method: 'post',
      data: {
        workOrderId: auditForm.workOrderId,
        passed,
        rejectReason
      }
    })
    if (res.code === 200) {
      ElMessage.success('审核成功')
      getWorkOrderList()
    }
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

// 获取工单凭证列表
const getEvidenceList = async (workOrderId) => {
  evidenceLoading.value = true
  try {
    const res = await request({
      url: `/supervision/work-order/evidence/${workOrderId}`,
      method: 'get'
    })
    if (res.code === 200) {
      evidenceList.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取凭证列表失败')
  } finally {
    evidenceLoading.value = false
  }
}

// 打开凭证列表对话框
const openEvidenceDialog = (order) => {
  evidenceDialogVisible.value = true
  getEvidenceList(order.workOrderId)
}



// 初始化
onMounted(() => {
  getWorkOrderList()
})
</script>

<template>
  <div class="work-order-container">
    <div class="header">
      <h2>工单管理</h2>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        发起工单
      </el-button>
    </div>
    
    <!-- 搜索表单 -->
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
    
    <!-- 工单列表 -->
    <el-card class="list-card">
      <el-table :data="workOrders" style="width: 100%" v-loading="loading">
        <el-table-column prop="woNo" label="工单编号" width="180" />
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="scope">
            {{ workOrderTypes.find(t => t.value === scope.row.type)?.label || scope.row.type }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            {{ workOrderStatuses.find(s => s.value === scope.row.status)?.label || scope.row.status }}
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止时间" width="180" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="viewWorkOrderDetail(scope.row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button size="small" type="primary" @click="openEditDialog(scope.row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteWorkOrder(scope.row.workOrderId)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
            <el-button size="small" type="info" v-if="scope.row.status === 'PENDING_AUDIT'" @click="viewEvidenceList(scope.row)">
              <el-icon><Document /></el-icon>
              查看凭证
            </el-button>
            <el-button size="small" type="success" v-if="scope.row.status === 'PENDING_AUDIT'" @click="openAuditDialog(scope.row)">
              <el-icon><Check /></el-icon>
              审核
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
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 工单编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form :model="form" label-width="120px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入工单标题" />
        </el-form-item>
        <el-form-item label="工单类型" required>
          <el-select v-model="form.type" placeholder="请选择工单类型">
            <el-option v-for="type in workOrderTypes" :key="type.value" :label="type.label" :value="type.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标负责人ID" required>
          <el-input v-model="form.targetUserId" placeholder="请输入目标负责人ID" />
        </el-form-item>
        <el-form-item label="详细内容" required>
          <el-input
            v-model="form.contentDetail"
            type="textarea"
            placeholder="请输入工单详细内容"
            :rows="4"
          />
        </el-form-item>
        <el-form-item label="截止时间" required>
          <el-date-picker
            v-model="form.deadline"
            type="datetime"
            placeholder="选择截止时间"
            style="width: 100%"
          />
        </el-form-item>

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveWorkOrder">保存</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 凭证列表对话框 -->
    <el-dialog
      v-model="evidenceDialogVisible"
      title="工单凭证列表"
      width="800px"
    >
      <el-table :data="evidenceList" style="width: 100%" v-loading="evidenceLoading">
        <el-table-column prop="evidenceId" label="凭证ID" width="120" />
        <el-table-column prop="evidenceName" label="凭证名称" />
        <el-table-column prop="evidenceType" label="凭证类型" width="120" />
        <el-table-column prop="evidenceUrl" label="凭证链接" show-overflow-tooltip>
          <template #default="scope">
            <el-link type="primary" :href="scope.row.evidenceUrl" target="_blank">查看凭证</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="uploadTime" label="上传时间" width="180" />
      </el-table>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="evidenceDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 凭证查看对话框 -->
    <el-dialog
      v-model="evidenceDialogVisible"
      title="工单凭证"
      width="600px"
    >
      <div v-loading="evidenceLoading">
        <div v-if="evidenceList.length === 0">
          <el-empty description="暂无凭证" />
        </div>
        <div v-else>
          <el-list>
            <el-list-item v-for="(evidence, index) in evidenceList" :key="evidence.evidenceId || index">
              <template #prefix>
                <el-icon class="el-icon--left"><Document /></el-icon>
              </template>
              <div class="evidence-item">
                <div class="evidence-content">{{ evidence.evidenceContent }}</div>
                <div class="evidence-files">
                <div v-for="(fileUrl, fileIndex) in evidence.fileUrls" :key="fileIndex" class="file-item">
                  <!-- 图片文件显示预览 -->
                  <div v-if="fileUrl.match(/\.(jpg|jpeg|png|gif|webp)$/i)" class="image-file">
                    <el-image
                      :src="fileUrl"
                      :preview-src-list="[fileUrl]"
                      fit="cover"
                      style="width: 100px; height: 100px;"
                    />
                    <div class="file-name">{{ fileUrl.split('/').pop() }}</div>
                  </div>
                  <!-- 其他文件显示链接 -->
                  <el-tag v-else size="small" effect="plain">
                    <a :href="fileUrl" target="_blank">{{ fileUrl.split('/').pop() }}</a>
                  </el-tag>
                </div>
              </div>
                <div class="evidence-time">{{ evidence.submitTime ? new Date(evidence.submitTime).toLocaleString('zh-CN') : '-' }}</div>
              </div>
            </el-list-item>
          </el-list>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="evidenceDialogVisible = false">关闭</el-button>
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

.evidence-item {
  width: 100%;
}

.evidence-content {
  margin-bottom: 10px;
  line-height: 1.5;
}

.evidence-files {
  margin-bottom: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.file-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
}

.image-file {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.file-name {
  font-size: 12px;
  color: #606266;
  max-width: 100px;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.evidence-time {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>