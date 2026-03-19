<script setup>
import { ref, reactive } from 'vue'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userLogin, userRegister } from '@/api/user'

// 是否处于注册模式
const isRegister = ref(false)
const router = useRouter()

// 统一表单
const form = reactive({
  id:'',
  username: '',
  account: 'huoshan',
  password: '123456',
  confirmPassword: '',
  role: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '用户名长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: /^\S{2,10}$/, message: '账号长度为2-10位，不能包含空格', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

const loginFormRef = ref(null)

// 处理注册
const handleRegister = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userRegister(form.username, form.account, form.password, form.role)
      if (res.code === 200) {
        ElMessage.success('注册成功')
        isRegister.value = false
      }
    }
  })
}

import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
// 处理登录
const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      const res = await userLogin(form.account, form.password)
      if (res.code === 200) {
        ElMessage.success('登录成功')
        console.log(res.data.token)
        // 存储 Token 和用户信息到 Pinia + LocalStorage
        authStore.login(res.data.token, res.data.userInfo)
        // 根据用户角色跳转到不同的主页
        const userRole = res.data.userInfo.role
        switch (userRole) {
          case 'SUPERVISOR':
            await router.push('/supervisor')
            break
          case 'PRODUCTION':
            await router.push('/production')
            break
          case 'PROCUREMENT':
            await router.push('/procurement')
            break
          case 'FOLLOW_UP':
            await router.push('/follow-up')
            break
          default:
            await router.push('/homepage/default')
        }
      }
    }
  })
}

// 处理找回密码
const handleForgotPassword = () => {
  ElMessage.info('请联系管理员或通过邮箱找回密码')
}

// 处理第三方登录
const handleThirdPartyLogin = (type) => {
  ElMessage.info(`使用 ${type.toUpperCase()} 登录`)
}
</script>

<template>
  <div class="login-container">
    <div class="animated-bg">
      <div class="wave"></div>
      <div class="wave"></div>
      <div class="wave"></div>
      <!-- 机械齿轮特效 -->
      <div class="gear"></div>
      <div class="gear"></div>
      <div class="gear"></div>
      <!-- 流水线效果 -->
      <div class="assembly-line"></div>
      <!-- 发光效果 -->
      <div class="light-glow"></div>
      <div class="light-glow"></div>
      <!-- 粒子效果 -->
      <div class="particle" style="left: 10%; animation-delay: 0s;"></div>
      <div class="particle" style="left: 25%; animation-delay: 1s;"></div>
      <div class="particle" style="left: 40%; animation-delay: 2s;"></div>
      <div class="particle" style="left: 55%; animation-delay: 3s;"></div>
      <div class="particle" style="left: 70%; animation-delay: 4s;"></div>
      <div class="particle" style="left: 85%; animation-delay: 5s;"></div>
    </div>
    <el-card class="login-card" shadow="hover">
      <div class="header-section">
        <h1 class="system-title">女鞋加工厂订单交流平台</h1>
        <h2 class="login-title">{{ isRegister ? '用户注册' : '欢迎登录' }}</h2>
      </div>

      <el-form ref="loginFormRef" :model="form" :rules="rules" class="login-form" label-width="0">
        <el-form-item  prop="account">
          <el-input 
            v-model="form.account" 
            placeholder="账号" 
            :prefix-icon="User" 
            clearable 
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="username" v-if="isRegister">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            clearable
            class="custom-input"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            :prefix-icon="Lock"
            show-password 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" class="custom-input" style="width: 100%">
            <el-option label="监管员" value="SUPERVISOR" />
            <el-option label="采购端" value="PROCUREMENT" />
            <el-option label="生产端" value="PRODUCTION" />
            <el-option label="跟单端" value="FOLLOW_UP" />
          </el-select>
        </el-form-item>

        <el-form-item class="button-container">
          <el-button 
            type="primary" 
            @click="isRegister ? handleRegister() : handleLogin()" 
            class="submit-button"
          >
            {{ isRegister ? '注册' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="operation-links">
          <el-link type="primary" @click="isRegister = !isRegister">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
          <el-link v-if="!isRegister" type="primary" @click="handleForgotPassword">
            忘记密码？
          </el-link>
        </div>

        <template v-if="!isRegister">
          <div class="divider">
            <span class="divider-text">其他登录方式</span>
          </div>

          <div class="third-party-login">
            <el-button @click="handleThirdPartyLogin('email')" class="third-party-button">
              <el-icon><Message /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('qq')" class="third-party-button">
              <el-icon><img src="@/assets/QQ.svg" alt="QQ" width="20" height="20" /></el-icon>
            </el-button>
            <el-button @click="handleThirdPartyLogin('wechat')" class="third-party-button">
              <el-icon><img src="@/assets/wechat-fill.svg" alt="WeChat" width="20" height="20" /></el-icon>
            </el-button>
          </div>
        </template>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  animation: bgGradient 15s ease infinite;
}

@keyframes bgGradient {
  0% {
    background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 50%, #fecfef 100%);
  }
  25% {
    background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  }
  50% {
    background: linear-gradient(135deg, #fbc2eb 0%, #a6c1ee 100%);
  }
  75% {
    background: linear-gradient(135deg, #d4fc79 0%, #96e6a1 100%);
  }
  100% {
    background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 50%, #fecfef 100%);
  }
}

.animated-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 154, 158, 0.3) 0%, rgba(254, 207, 239, 0.3) 50%, rgba(254, 207, 239, 0.3) 100%);
  overflow: hidden;
  z-index: -1;
  animation: bgFloat 20s ease-in-out infinite;
}

@keyframes bgFloat {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-20px) scale(1.05);
  }
}

.wave {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 100px;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 320"><path fill="rgba(255,255,255,0.3)" d="M0,192L48,197.3C96,203,192,213,288,229.3C384,245,480,267,576,250.7C672,235,768,181,864,181.3C960,181,1056,235,1152,234.7C1248,235,1344,181,1392,154.7L1440,128L1440,320L1392,320C1344,320,1248,320,1152,320C1056,320,960,320,864,320C768,320,672,320,576,320C480,320,384,320,288,320C192,320,96,320,48,320L0,320Z"></path></svg>') repeat-x;
  background-size: 1440px 100px;
  animation: wave 10s linear infinite;
}

.wave:nth-child(2) {
  bottom: 10px;
  opacity: 0.5;
  animation: wave 7s linear infinite;
}

.wave:nth-child(3) {
  bottom: 20px;
  opacity: 0.2;
  animation: wave 4s linear infinite;
}

@keyframes wave {
  0% {
    transform: translateX(0);
  }
  100% {
    transform: translateX(-1440px);
  }
}

/* 机械齿轮特效 */
.gear {
  position: absolute;
  width: 60px;
  height: 60px;
  border: 8px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  animation: rotate 10s linear infinite;
  box-shadow: 0 0 20px rgba(255, 255, 255, 0.5);
}

.gear::before {
  content: '';
  position: absolute;
  top: -16px;
  left: 20px;
  width: 8px;
  height: 32px;
  background: rgba(255, 255, 255, 0.3);
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.gear::after {
  content: '';
  position: absolute;
  top: 20px;
  left: -16px;
  width: 32px;
  height: 8px;
  background: rgba(255, 255, 255, 0.3);
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.gear:nth-child(4) {
  top: 20%;
  left: 10%;
  animation-duration: 12s;
}

.gear:nth-child(5) {
  top: 60%;
  right: 15%;
  width: 80px;
  height: 80px;
  animation-duration: 15s;
  animation-direction: reverse;
}

.gear:nth-child(6) {
  top: 40%;
  left: 80%;
  width: 40px;
  height: 40px;
  animation-duration: 8s;
}

@keyframes rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* 流水线效果 */
.assembly-line {
  position: absolute;
  top: 50%;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.5), transparent);
  transform: translateY(-50%);
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.assembly-line::before {
  content: '';
  position: absolute;
  top: 50%;
  left: -100px;
  width: 100px;
  height: 4px;
  background: linear-gradient(90deg, transparent, #ff6b6b, transparent);
  transform: translateY(-50%);
  animation: assemblyMove 15s linear infinite;
  box-shadow: 0 0 15px rgba(255, 107, 107, 0.7);
}

@keyframes assemblyMove {
  0% {
    left: -100px;
  }
  100% {
    left: 100%;
  }
}

/* 粒子效果 */
.particle {
  position: absolute;
  width: 2px;
  height: 2px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  animation: particleFloat 10s ease-in-out infinite;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.8);
}

@keyframes particleFloat {
  0% {
    transform: translateY(100vh) scale(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100px) scale(1);
    opacity: 0;
  }
}

/* 发光效果 */
.light-glow {
  position: absolute;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.3) 0%, rgba(255, 255, 255, 0) 70%);
  animation: glowPulse 4s ease-in-out infinite;
}

.light-glow:nth-child(7) {
  top: 10%;
  right: 10%;
  animation-delay: 0s;
}

.light-glow:nth-child(8) {
  bottom: 20%;
  left: 15%;
  animation-delay: 2s;
}

@keyframes glowPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.6;
  }
}

.login-card {
  width: 420px;
  padding: 40px;
  border-radius: 16px;
  backdrop-filter: blur(10px);
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  animation: cardFloat 6s ease-in-out infinite;
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.login-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #ff6b6b, #4ecdc4, #45b7d1);
  animation: borderFlow 3s linear infinite;
}

@keyframes borderFlow {
  0% {
    background-position: 0% 50%;
  }
  100% {
    background-position: 200% 50%;
  }
}

@keyframes cardFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.header-section {
  text-align: center;
  margin-bottom: 40px;
}

.system-title {
  font-size: 28px;
  color: #ff6b6b;
  font-weight: bold;
  margin-bottom: 16px;
  letter-spacing: 1px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  animation: titleGlow 2s ease-in-out infinite alternate;
}

@keyframes titleGlow {
  from {
    text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  }
  to {
    text-shadow: 0 0 10px rgba(255, 107, 107, 0.5);
  }
}

.login-title {
  font-size: 24px;
  color: #2c3e50;
  font-weight: 500;
  margin: 0;
}

.login-form {
  margin-top: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 8px;
  height: 44px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper):focus-within {
  box-shadow: 0 0 0 2px rgba(255, 107, 107, 0.3);
  border-color: #ff6b6b;
  animation: inputFocus 0.3s ease;
}

@keyframes inputFocus {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.02);
  }
  100% {
    transform: scale(1);
  }
}

.button-container {
  margin-top: 30px;
}

.submit-button {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 8px;
  background: linear-gradient(120deg, #ff6b6b, #ff8e53);
  border: none;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  animation: buttonPulse 2s ease-in-out infinite;
}

@keyframes buttonPulse {
  0%, 100% {
    box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
  }
  50% {
    box-shadow: 0 6px 20px rgba(255, 107, 107, 0.5);
  }
}

.submit-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s;
}

.submit-button:hover::before {
  left: 100%;
}

.submit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 107, 107, 0.5);
}

.operation-links {
  display: flex;
  justify-content: space-between;
  margin: 20px 0;
  padding: 0 10px;
}

.operation-links .el-link {
  color: #ff6b6b;
  transition: all 0.3s ease;
}

.operation-links .el-link:hover {
  color: #ff5252;
  text-shadow: 0 0 5px rgba(255, 107, 107, 0.5);
  transform: translateY(-2px);
}

.divider {
  position: relative;
  text-align: center;
  margin: 30px 0;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 35%;
  height: 1px;
  background-color: #e0e0e0;
  animation: dividerAnimate 3s ease-in-out infinite;
}

.divider::before {
  left: 0;
  animation-delay: 0s;
}

.divider::after {
  right: 0;
  animation-delay: 1.5s;
}

@keyframes dividerAnimate {
  0%, 100% {
    transform: scaleX(1);
    opacity: 0.5;
  }
  50% {
    transform: scaleX(1.2);
    opacity: 1;
  }
}

.divider-text {
  background-color: #fff;
  padding: 0 15px;
  color: #909399;
  font-size: 14px;
}

.third-party-login {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

.third-party-button {
  width: 44px;
  height: 44px;
  padding: 0;
  border-radius: 50%;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  animation: buttonFloat 3s ease-in-out infinite;
}

.third-party-button:nth-child(1) {
  animation-delay: 0s;
}

.third-party-button:nth-child(2) {
  animation-delay: 1s;
}

.third-party-button:nth-child(3) {
  animation-delay: 2s;
}

@keyframes buttonFloat {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

.third-party-button:hover {
  transform: translateY(-2px) rotate(10deg) scale(1.1);
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
}

.third-party-button i {
  font-size: 20px;
}

.icon-QQ {
  color: #12B7F5;
}

.icon-weixin {
  color: #07C160;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-card {
    width: 90%;
    padding: 30px;
  }
  
  .system-title {
    font-size: 24px;
  }
  
  .gear,
  .light-glow {
    display: none;
  }
}
</style>
