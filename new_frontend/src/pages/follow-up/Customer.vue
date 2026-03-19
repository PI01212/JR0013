<template>
  <div class="customer-container">
    <el-card class="page-header">
      <template #header>
        <div class="card-header">
          <span>客户管理</span>
          <el-button type="primary" @click="handleAddCustomer">
            <el-icon><Plus /></el-icon>
            新增客户
          </el-button>
        </div>
      </template>
    </el-card>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-form-item label="客户名称">
              <el-input v-model="searchForm.customerName" placeholder="请输入客户名称" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="客户等级">
              <el-select v-model="searchForm.level" placeholder="请选择客户等级">
                <el-option label="普通" value="NORMAL" />
                <el-option label="高级" value="PREMIUM" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="联系方式">
              <el-input v-model="searchForm.contactInfo" placeholder="请输入联系方式" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="操作">
              <el-button @click="resetForm">重置</el-button>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 客户列表 -->
    <el-card class="list-card">
      <el-table :data="customerList" style="width: 100%">
        <el-table-column prop="customerId" label="客户ID" width="100" />
        <el-table-column prop="customerName" label="客户名称" min-width="150" />
        <el-table-column prop="contactInfo" label="联系方式" min-width="150" />
        <el-table-column prop="cooperationCategory" label="合作类别" min-width="150" />
        <el-table-column prop="preferenceTags" label="偏好标签" min-width="200" />
        <el-table-column prop="level" label="客户等级" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.level === 'PREMIUM' ? 'primary' : ''">
              {{ scope.row.level === 'PREMIUM' ? '高级' : '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="跟单员" min-width="120">
          <template #default="scope">
            {{ getUserName(scope.row.followerUserId) || scope.row.followerUserId }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleViewDetail(scope.row.customerId)">
              查看
            </el-button>
            <el-button size="small" type="primary" @click="handleUpdateCustomer(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="handleDeleteCustomer(scope.row.customerId)">
              删除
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

    <!-- 新增/编辑客户对话框 -->
    <el-dialog
      v-model="customerDialogVisible"
      :title="isEditing ? '编辑客户' : '新增客户'"
      width="50%"
    >
      <el-form :model="customerForm" :rules="customerRules" ref="customerFormRef" label-width="120px">
        <el-form-item label="客户名称" prop="customerName">
          <el-input v-model="customerForm.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="customerForm.contactInfo" placeholder="请输入联系方式" />
        </el-form-item>
        <el-form-item label="合作类别">
          <el-input v-model="customerForm.cooperationCategory" placeholder="请输入合作类别" />
        </el-form-item>
        <el-form-item label="偏好标签">
          <el-input v-model="customerForm.preferenceTags" placeholder="多个标签用逗号分隔" />
        </el-form-item>
        <el-form-item label="客户等级">
          <el-select v-model="customerForm.level" placeholder="请选择客户等级">
            <el-option label="普通" value="NORMAL" />
            <el-option label="高级" value="PREMIUM" />
          </el-select>
        </el-form-item>
        <el-form-item label="跟单员" prop="followerUserId">
          <el-select v-model="customerForm.followerUserId" placeholder="请选择跟单员">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.account"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="customerDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveCustomer">保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 客户详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="客户详情"
      width="60%"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="客户ID">{{ customerDetail.customerId }}</el-descriptions-item>
        <el-descriptions-item label="客户名称">{{ customerDetail.customerName }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ customerDetail.contactInfo }}</el-descriptions-item>
        <el-descriptions-item label="合作类别">{{ customerDetail.cooperationCategory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="偏好标签">{{ customerDetail.preferenceTags || '-' }}</el-descriptions-item>
        <el-descriptions-item label="客户等级">{{ customerDetail.level === 'PREMIUM' ? '高级' : '普通' }}</el-descriptions-item>
        <el-descriptions-item label="跟单员">{{ getUserName(customerDetail.followerUserId) || customerDetail.followerUserId }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ customerDetail.createTime ? new Date(customerDetail.createTime).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间" :span="2">{{ customerDetail.updateTime ? new Date(customerDetail.updateTime).toLocaleString('zh-CN') : '-' }}</el-descriptions-item>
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
  customerName: '',
  level: '',
  contactInfo: ''
})

// 客户列表
const customerList = ref([])

// 分页
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 对话框状态
const customerDialogVisible = ref(false)
const detailDialogVisible = ref(false)

// 编辑状态
const isEditing = ref(false)

// 表单数据
const customerForm = reactive({
  customerId: '',
  customerName: '',
  contactInfo: '',
  cooperationCategory: '',
  preferenceTags: '',
  level: 'NORMAL',
  followerUserId: ''
})

// 客户详情
const customerDetail = reactive({})

// 用户列表
const userList = ref([])

// 表单验证规则
const customerRules = {
  customerName: [{ required: true, message: '请输入客户名称', trigger: 'blur' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  followerUserId: [{ required: true, message: '请输入跟单员ID', trigger: 'blur' }]
}

// 表单引用
const customerFormRef = ref(null)

// 获取用户列表
const getReferenceData = async () => {
  try {
    // 获取用户列表
    const userResponse = await service.get('/user/list-simple')
    if (userResponse.code === 200) {
      userList.value = userResponse.data
    }
  } catch (error) {
    ElMessage.error('获取参考数据失败')
  }
}

// 根据ID获取用户名称
const getUserName = (userId) => {
  if (!userId) return ''
  const user = userList.value.find(item => item.id === userId)
  return user ? user.account : ''
}

// 重置表单
const resetForm = () => {
  searchForm.customerName = ''
  searchForm.level = ''
  searchForm.contactInfo = ''
}

// 搜索
const handleSearch = () => {
  pagination.currentPage = 1
  getCustomerList()
}

// 分页处理
const handleSizeChange = (size) => {
  pagination.pageSize = size
  getCustomerList()
}

const handleCurrentChange = (current) => {
  pagination.currentPage = current
  getCustomerList()
}

// 获取客户列表
const getCustomerList = async () => {
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    if (searchForm.customerName) {
      params.customerName = searchForm.customerName
    }
    if (searchForm.level) {
      params.level = searchForm.level
    }
    if (searchForm.contactInfo) {
      params.contactInfo = searchForm.contactInfo
    }
    
    const response = await service.post('/customer/list', params)
    
    if (response.code === 200) {
      customerList.value = response.data.rows
      pagination.total = response.data.total
    } else {
      ElMessage.error(response.msg || '获取客户列表失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

// 新增客户
const handleAddCustomer = () => {
  isEditing.value = false
  Object.assign(customerForm, {
    customerId: '',
    customerName: '',
    contactInfo: '',
    cooperationCategory: '',
    preferenceTags: '',
    level: 'NORMAL',
    followerUserId: ''
  })
  customerDialogVisible.value = true
}

// 编辑客户
const handleUpdateCustomer = (row) => {
  isEditing.value = true
  Object.assign(customerForm, row)
  customerDialogVisible.value = true
}

// 保存客户
const handleSaveCustomer = async () => {
  if (!customerFormRef.value) return
  
  try {
    await customerFormRef.value.validate()
    
    // 准备发送的参数
    const formData = { ...customerForm }
    
    // 移除空值
    Object.keys(formData).forEach(key => {
      if (formData[key] === '' || formData[key] === null || formData[key] === undefined) {
        delete formData[key]
      }
    })
    
    let response
    if (isEditing.value) {
      response = await service.put('/customer/update', formData)
    } else {
      response = await service.post('/customer/add', formData)
    }
    
    if (response.code === 200) {
      ElMessage.success(isEditing.value ? '更新成功' : '创建成功')
      customerDialogVisible.value = false
      getCustomerList()
    } else {
      ElMessage.error(response.msg || (isEditing.value ? '更新失败' : '创建失败'))
    }
  } catch (error) {
    if (error.name === 'Error') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 删除客户
const handleDeleteCustomer = async (customerId) => {
  if (!customerId || customerId === '' || customerId === 'undefined') {
    ElMessage.error('无效的客户ID')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除这个客户吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await service.delete(`/customer/delete/${customerId}`)
    
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getCustomerList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('网络错误，请稍后重试')
    }
  }
}

// 查看详情
const handleViewDetail = async (customerId) => {
  try {
    const response = await service.get(`/customer/detail/${customerId}`)
    
    if (response.code === 200) {
      Object.assign(customerDetail, response.data)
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
  getCustomerList()
})
</script>

<style scoped>
.customer-container {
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