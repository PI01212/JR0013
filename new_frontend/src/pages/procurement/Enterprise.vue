<template>
  <div class="enterprise-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>企业管理</span>
          <el-button type="primary" @click="handleCreateEnterprise">
            <el-icon><Plus /></el-icon>
            新增企业
          </el-button>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="企业名称">
              <el-input v-model="searchForm.enterpriseName" placeholder="请输入企业名称" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="企业类型">
              <el-input v-model="searchForm.enterpriseType" placeholder="请输入企业类型" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态">
                <el-option label="正常" value="1" />
                <el-option label="待审核" value="3" />
                <el-option label="禁用" value="0" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="联系电话">
              <el-input v-model="searchForm.contactPhone" placeholder="请输入联系电话" />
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

    <!-- 企业列表 -->
    <el-card class="list-card">
      <el-table :data="enterpriseList" style="width: 100%">
        <el-table-column prop="enterpriseId" label="企业ID" width="100" />
        <el-table-column prop="enterpriseName" label="企业名称" min-width="150" />
        <el-table-column prop="unifiedSocialCreditCode" label="统一社会信用代码" min-width="180" />
        <el-table-column prop="enterpriseType" label="企业类型" width="120" />
        <el-table-column prop="address" label="地址" min-width="150" />
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="120" />
        <el-table-column prop="mainCategory" label="主营类别" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="qualityScore" label="质量评分" width="100" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.enterpriseId)">
              查看
            </el-button>
            <el-button size="small" type="primary" @click="handleUpdateEnterprise(scope.row)">
              编辑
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

    <!-- 新增/编辑企业对话框 -->
    <el-dialog
      v-model="enterpriseDialogVisible"
      :title="isEditing ? '编辑企业' : '新增企业'"
      width="50%"
    >
      <el-form :model="enterpriseForm" :rules="enterpriseRules" ref="enterpriseFormRef" label-width="120px">
        <el-form-item label="企业名称" prop="enterpriseName">
          <el-input v-model="enterpriseForm.enterpriseName" placeholder="请输入企业名称" />
        </el-form-item>
        <el-form-item label="统一社会信用代码" prop="unifiedSocialCreditCode">
          <el-input v-model="enterpriseForm.unifiedSocialCreditCode" placeholder="请输入统一社会信用代码" />
        </el-form-item>
        <el-form-item label="企业类型" prop="enterpriseType">
          <el-input v-model="enterpriseForm.enterpriseType" placeholder="请输入企业类型" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="enterpriseForm.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="enterpriseForm.contactPerson" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="enterpriseForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="主营类别">
          <el-input v-model="enterpriseForm.mainCategory" placeholder="请输入主营类别" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="enterpriseForm.status" placeholder="请选择状态">
            <el-option label="正常" value="1" />
            <el-option label="待审核" value="3" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="质量评分" v-if="isEditing">
          <el-input v-model="enterpriseForm.qualityScore" type="number" placeholder="请输入质量评分" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="enterpriseDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveEnterprise">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 企业详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="企业详情"
      width="60%"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="企业ID">{{ enterpriseDetail.enterpriseId }}</el-descriptions-item>
        <el-descriptions-item label="企业名称">{{ enterpriseDetail.enterpriseName }}</el-descriptions-item>
        <el-descriptions-item label="统一社会信用代码">{{ enterpriseDetail.unifiedSocialCreditCode }}</el-descriptions-item>
        <el-descriptions-item label="企业类型">{{ enterpriseDetail.enterpriseType }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ enterpriseDetail.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ enterpriseDetail.contactPerson || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ enterpriseDetail.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="主营类别">{{ enterpriseDetail.mainCategory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(enterpriseDetail.status)">
            {{ getStatusText(enterpriseDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="质量评分">{{ enterpriseDetail.qualityScore || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ enterpriseDetail.createdAt ? new Date(enterpriseDetail.createdAt).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ enterpriseDetail.updatedAt ? new Date(enterpriseDetail.updatedAt).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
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
import { Plus } from '@element-plus/icons-vue'
import service from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

// 搜索表单
const searchForm = reactive({
  enterpriseName: '',
  enterpriseType: '',
  status: '',
  contactPhone: ''
})

// 企业列表
const enterpriseList = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框状态
const enterpriseDialogVisible = ref(false)
const detailDialogVisible = ref(false)

// 编辑状态
const isEditing = ref(false)

// 表单数据
const enterpriseForm = reactive({
  enterpriseId: '',
  enterpriseName: '',
  unifiedSocialCreditCode: '',
  enterpriseType: '',
  address: '',
  contactPerson: '',
  contactPhone: '',
  mainCategory: '',
  status: 3,
  qualityScore: ''
})

// 企业详情
const enterpriseDetail = reactive({})

// 表单验证规则
const enterpriseRules = {
  enterpriseName: [{ required: true, message: '请输入企业名称', trigger: 'blur' }],
  unifiedSocialCreditCode: [{ required: true, message: '请输入统一社会信用代码', trigger: 'blur' }],
  enterpriseType: [{ required: true, message: '请输入企业类型', trigger: 'blur' }]
}

// 表单引用
const enterpriseFormRef = ref(null)

// 状态类型
const getStatusType = (status) => {
  switch (status) {
    case 1:
      return 'success'
    case 3:
      return 'warning'
    case 0:
      return 'danger'
    default:
      return ''
  }
}

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 1:
      return '正常'
    case 3:
      return '待审核'
    case 0:
      return '禁用'
    default:
      return status
  }
}

// 重置表单
const resetForm = () => {
  searchForm.enterpriseName = ''
  searchForm.enterpriseType = ''
  searchForm.status = ''
  searchForm.contactPhone = ''
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  getEnterpriseList()
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getEnterpriseList()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getEnterpriseList()
}

// 获取企业列表
const getEnterpriseList = async () => {
  try {
    const response = await service.post('/enterprise/list', {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize,
      enterpriseName: searchForm.enterpriseName,
      enterpriseType: searchForm.enterpriseType,
      status: searchForm.status,
      contactPhone: searchForm.contactPhone
    })
    
    if (response.code === 200) {
      enterpriseList.value = response.data.rows
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取企业列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 新建企业
const handleCreateEnterprise = () => {
  isEditing.value = false
  Object.assign(enterpriseForm, {
    enterpriseId: '',
    enterpriseName: '',
    unifiedSocialCreditCode: '',
    enterpriseType: '',
    address: '',
    contactPerson: '',
    contactPhone: '',
    mainCategory: '',
    status: 3,
    qualityScore: ''
  })
  enterpriseDialogVisible.value = true
}

// 编辑企业
const handleUpdateEnterprise = (row) => {
  isEditing.value = true
  Object.assign(enterpriseForm, row)
  enterpriseDialogVisible.value = true
}

// 保存企业
const handleSaveEnterprise = async () => {
  if (!enterpriseFormRef.value) return
  
  try {
    await enterpriseFormRef.value.validate()
    
    let response
    if (isEditing.value) {
      response = await service.put('/enterprise/update', enterpriseForm)
    } else {
      response = await service.post('/enterprise/add', enterpriseForm)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEditing.value ? '更新成功' : '创建成功')
      enterpriseDialogVisible.value = false
      getEnterpriseList()
    } else {
      ElMessage.error(response.msg || (isEditing.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}



// 查看详情
const handleViewDetail = async (enterpriseId) => {
  try {
    const response = await service.get(`/enterprise/detail/${enterpriseId}`)
    
    if (response.code === 200) {
      Object.assign(enterpriseDetail, response.data)
      detailDialogVisible.value = true
    } else {
      ElMessage.error(response.msg || '获取详情失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 初始化
onMounted(() => {
  getEnterpriseList()
})
</script>

<style scoped>
.enterprise-container {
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
</style>