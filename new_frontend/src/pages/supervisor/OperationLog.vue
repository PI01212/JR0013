<template>
  <div class="operation-log-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="业务类型">
              <el-select v-model="searchForm.businessType" placeholder="请选择业务类型" clearable>
                <el-option label="销售订单" value="SALES_ORDER" />
                <el-option label="生产订单" value="PROD_ORDER" />
                <el-option label="工单" value="WORK_ORDER" />
                <el-option label="采购订单" value="PURCHASE_ORDER" />
                <el-option label="原料需求" value="MATERIAL_REQUEST" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="业务ID">
              <el-input v-model="searchForm.businessId" type="number" placeholder="请输入业务ID" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="操作人">
              <el-select v-model="searchForm.operatorUserId" placeholder="请选择操作人" clearable>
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
            <el-form-item label="动作类型">
              <el-select v-model="searchForm.actionType" placeholder="请选择动作类型" clearable>
                <el-option label="创建" value="CREATE" />
                <el-option label="编辑" value="UPDATE" />
                <el-option label="更新状态" value="UPDATE_STATUS" />
                <el-option label="开始生产" value="START_PROD" />
                <el-option label="开始" value="START" />
                <el-option label="提交生产" value="SUBMIT_PROD" />
                <el-option label="提交凭证" value="SUBMIT_EVIDENCE" />
                <el-option label="审核" value="AUDIT" />
                <el-option label="删除" value="DELETE" />
                <el-option label="审核通过" value="AUDIT_PASS" />
                <el-option label="审核拒绝" value="AUDIT_REJECT" />
                <el-option label="提交" value="SUBMIT" />
                <el-option label="完成" value="COMPLETE" />
                <el-option label="取消" value="CANCEL" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="开始时间">
              <el-date-picker
                v-model="searchForm.startTime"
                type="datetime"
                placeholder="选择开始时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="结束时间">
              <el-date-picker
                v-model="searchForm.endTime"
                type="datetime"
                placeholder="选择结束时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="排序方式">
              <el-select v-model="searchForm.sortOrder" placeholder="请选择排序方式">
                <el-option label="正序" value="ASC" />
                <el-option label="倒序" value="DESC" />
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

    <!-- 日志列表 -->
    <el-card class="list-card">
      <el-table :data="logList" style="width: 100%" v-loading="loading">
        <el-table-column prop="logId" label="日志ID" width="100" />
        <el-table-column prop="businessType" label="业务类型" width="120">
          <template #default="scope">
            {{ getBusinessTypeText(scope.row.businessType) }}
          </template>
        </el-table-column>
        <el-table-column prop="businessId" label="业务ID" width="100" />
        <el-table-column label="操作人" width="120">
          <template #default="scope">
            {{ getUserName(scope.row.operatorUserId) || scope.row.operatorUserId }}
          </template>
        </el-table-column>
        <el-table-column prop="actionType" label="动作类型" width="120">
          <template #default="scope">
            <el-tag :type="getActionTypeTag(scope.row.actionType)">
              {{ getActionTypeText(scope.row.actionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="原状态" width="120">
          <template #default="scope">
            {{ getStatusText(scope.row.oldStatus) }}
          </template>
        </el-table-column>
        <el-table-column label="新状态" width="120">
          <template #default="scope">
            {{ getStatusText(scope.row.newStatus) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" />
        <el-table-column prop="operationTime" label="操作时间" width="180" />
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import service from '@/utils/request'
import { ElMessage } from 'element-plus'

const searchForm = reactive({
  businessType: '',
  businessId: '',
  operatorUserId: '',
  actionType: '',
  startTime: '',
  endTime: '',
  sortOrder: 'DESC'
})

const logList = ref([])
const loading = ref(false)
const userList = ref([])

const pagination = reactive({
  currentPage: 1,
  pageSize: 20,
  total: 0
})

const getReferenceData = async () => {
  try {
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
  }
}

const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

const getBusinessTypeText = (businessType) => {
  const map = {
    'SALES_ORDER': '销售订单',
    'PROD_ORDER': '生产订单',
    'WORK_ORDER': '工单',
    'PURCHASE_ORDER': '采购订单',
    'MATERIAL_REQUEST': '原料需求'
  }
  return map[businessType] || businessType
}

const getStatusText = (status) => {
  if (!status) return '-'
  const map = {
    'PENDING': '待生产',
    'IN_PROGRESS': '生产中',
    'FINISHED': '已完工',
    'DELIVERED': '已发货',
    'PENDING_PROD': '待生产',
    'IN_PROD': '生产中',
    'PENDING_AUDIT': '待审核',
    'COMPLETED': '已完成',
    'PROCESSING': '处理中',
    'PENDING_MATCH': '待匹配',
    'MATCHED': '已匹配',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const getActionTypeText = (actionType) => {
  const map = {
    'CREATE': '创建',
    'UPDATE': '编辑',
    'UPDATE_STATUS': '更新状态',
    'START': '开始',
    'START_PROD': '开始生产',
    'SUBMIT_PROD': '提交生产',
    'SUBMIT_EVIDENCE': '提交凭证',
    'AUDIT': '审核',
    'DELETE': '删除',
    'AUDIT_PASS': '审核通过',
    'AUDIT_REJECT': '审核拒绝',
    'SUBMIT': '提交',
    'COMPLETE': '完成',
    'CANCEL': '取消'
  }
  return map[actionType] || actionType
}

const getActionTypeTag = (actionType) => {
  const map = {
    'CREATE': 'success',
    'UPDATE': 'primary',
    'UPDATE_STATUS': 'warning',
    'START': 'primary',
    'START_PROD': 'primary',
    'SUBMIT_PROD': 'warning',
    'SUBMIT_EVIDENCE': 'info',
    'AUDIT': 'warning',
    'DELETE': 'danger',
    'AUDIT_PASS': 'success',
    'AUDIT_REJECT': 'danger',
    'SUBMIT': 'warning',
    'COMPLETE': 'success',
    'CANCEL': 'info'
  }
  return map[actionType] || 'info'
}

const resetForm = () => {
  searchForm.businessType = ''
  searchForm.businessId = ''
  searchForm.operatorUserId = ''
  searchForm.actionType = ''
  searchForm.startTime = ''
  searchForm.endTime = ''
  searchForm.sortOrder = 'DESC'
}

const handleSearch = () => {
  pagination.currentPage = 1
  getLogList()
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  getLogList()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getLogList()
}

const getLogList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.businessType) {
      params.businessType = searchForm.businessType
    }
    if (searchForm.businessId) {
      params.businessId = parseInt(searchForm.businessId)
    }
    if (searchForm.operatorUserId) {
      params.operatorUserId = searchForm.operatorUserId
    }
    if (searchForm.actionType) {
      params.actionType = searchForm.actionType
    }
    if (searchForm.startTime) {
      params.startTime = searchForm.startTime
    }
    if (searchForm.endTime) {
      params.endTime = searchForm.endTime
    }
    if (searchForm.sortOrder) {
      params.sortOrder = searchForm.sortOrder
    }
    
    const response = await service.post('/sys/log/list', params)
    
    if (response.code === 200) {
      logList.value = response.data.rows
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取日志列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await getReferenceData()
  getLogList()
})
</script>

<style scoped>
.operation-log-container {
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

.text-right {
  text-align: right;
}
</style>
