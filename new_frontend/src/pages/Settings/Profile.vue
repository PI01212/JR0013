<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAuthStore } from '@/utils/auth'
import { Edit, Check, Close, User, UserFilled, Message, Phone, Location, Upload } from '@element-plus/icons-vue'
import { getUserInfo, updateUserInfo } from '@/api/user'

const authStore = useAuthStore()
const isEditing = ref(false)
const loading = ref(false)

const userForm = reactive({
  id: '',
  username: '',
  account: '',
  email: '',
  phone: '',
  address: '',
  avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
})

const uploadLoading = ref(false)

const handleAvatarUpload = async (file) => {
  uploadLoading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file.raw)
    
    const response = await fetch('/api/common/file/upload', {
      method: 'POST',
      body: formData
    })
    
    const result = await response.json()
    if (result.code === 200) {
      userForm.avatar = result.data
      ElMessage.success('头像上传成功')
    } else {
      ElMessage.error(result.msg || '上传失败')
    }
  } catch (error) {
    ElMessage.error('上传失败')
    console.error('Upload error:', error)
  } finally {
    uploadLoading.value = false
  }
  return false // 阻止默认上传行为
}

const rules = {
  account: [
    { max: 50, message: '昵称长度不能超过50', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  address: [
    { max: 255, message: '地址长度不能超过255', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const loadUserInfo = async () => {
  try {
    loading.value = true
    const response = await getUserInfo()
    if (response.code === 200) {
      Object.assign(userForm, response.data)
      if (authStore.userInfo) {
        authStore.updateUserInfo(response.data)
      }
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

const handleEdit = () => {
  isEditing.value = true
}

const handleCancel = () => {
  isEditing.value = false
  loadUserInfo()
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    const updateData = {
      account: userForm.account,
      email: userForm.email,
      phone: userForm.phone,
      address: userForm.address,
      avatar: userForm.avatar
    }

    const response = await updateUserInfo(updateData)
    if (response.code === 200) {
      ElMessage.success('更新成功')
      authStore.updateUserInfo(updateData)
      isEditing.value = false
    } else {
      ElMessage.error(response.msg || '更新失败')
    }
  } catch (error) {
    if (error !== false) {
      ElMessage.error('更新失败')
    }
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<template>
  <div class="profile-container">
    <el-card class="profile-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>个人信息</span>
          <div class="header-actions">
            <el-button 
              v-if="!isEditing" 
              type="primary" 
              @click="handleEdit" 
              :icon="Edit"
            >
              编辑
            </el-button>
            <template v-else>
              <el-button @click="handleCancel" :icon="Close">
                取消
              </el-button>
              <el-button type="primary" @click="handleSubmit" :icon="Check">
                保存
              </el-button>
            </template>
          </div>
        </div>
      </template>

      <el-form 
        ref="formRef"
        :model="userForm" 
        :rules="rules"
        label-width="100px"
        :disabled="!isEditing"
      >
        <el-row :gutter="20">
          <el-col :span="24" class="avatar-section">
            <el-avatar :size="100" :src="userForm.avatar" />
            <el-upload
              v-if="isEditing"
              class="avatar-uploader"
              :show-file-list="false"
              :on-change="handleAvatarUpload"
              :auto-upload="true"
              :disabled="uploadLoading"
            >
              <el-button type="primary" :icon="Upload" size="small" :loading="uploadLoading">
                更换头像
              </el-button>
            </el-upload>
            <div class="user-info">
              <h3>{{ userForm.username }}</h3>
              <p>角色: {{ userForm.role }}</p>
            </div>
          </el-col>
        </el-row>

        <el-divider />

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" :prefix-icon="User" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账号" prop="account">
              <el-input v-model="userForm.account" :prefix-icon="UserFilled" disabled />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" :prefix-icon="Message" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" :prefix-icon="Phone" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="地址" prop="address">
              <el-input v-model="userForm.address" :prefix-icon="Location" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="创建时间">
              <el-input v-model="userForm.createdAt" disabled />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.profile-container {
  padding: 20px;
}

.profile-card {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.avatar-uploader {
  margin-left: 10px;
}

.user-info h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #303133;
}

.user-info p {
  margin: 0;
  color: #909399;
}
</style>
