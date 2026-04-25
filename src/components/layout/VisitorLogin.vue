<script setup>
import { ref, computed, watch } from 'vue'
import { useAuthStore } from '../../stores/authStore'
import { ElMessage } from 'element-plus'
import { User, Lock, Message, Link } from '@element-plus/icons-vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:visible', 'close'])

const authStore = useAuthStore()

const dialogVisible = ref(props.visible)
const isRegister = ref(false)
const loginForm = ref({
  nickname: '',
  password: ''
})
const registerForm = ref({
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
  website: ''
})

const isLoading = computed(() => authStore.isLoading)

const watchVisible = (val) => {
  dialogVisible.value = val
  if (val) {
    resetForms()
  }
}

watch(() => props.visible, watchVisible, { immediate: true })

watch(dialogVisible, (val) => {
  emit('update:visible', val)
  if (!val) {
    emit('close')
  }
})

const resetForms = () => {
  isRegister.value = false
  loginForm.value = { nickname: '', password: '' }
  registerForm.value = { nickname: '', email: '', password: '', confirmPassword: '', website: '' }
  authStore.clearError()
}

const closeDialog = () => {
  dialogVisible.value = false
}

const handleLogin = async () => {
  if (!loginForm.value.nickname.trim()) {
    ElMessage.warning('请输入昵称')
    return
  }
  if (!loginForm.value.password) {
    ElMessage.warning('请输入密码')
    return
  }
  
  const success = await authStore.visitorLogin(loginForm.value.nickname, loginForm.value.password)
  if (success) {
    ElMessage.success('登录成功')
    closeDialog()
  } else {
    ElMessage.error(authStore.error || '登录失败')
  }
}

const handleRegister = async () => {
  if (!registerForm.value.nickname.trim()) {
    ElMessage.warning('请输入昵称')
    return
  }
  if (!registerForm.value.password) {
    ElMessage.warning('请输入密码')
    return
  }
  if (registerForm.value.password.length < 6) {
    ElMessage.warning('密码长度至少6位')
    return
  }
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  const success = await authStore.visitorRegister({
    nickname: registerForm.value.nickname,
    email: registerForm.value.email,
    password: registerForm.value.password,
    website: registerForm.value.website
  })
  
  if (success) {
    ElMessage.success('注册成功并自动登录')
    closeDialog()
  } else {
    ElMessage.error(authStore.error || '注册失败')
  }
}

const toggleMode = () => {
  isRegister.value = !isRegister.value
  authStore.clearError()
}
</script>

<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isRegister ? '注册账号' : '游客登录'"
    width="400px"
    :close-on-click-modal="false"
    @closed="resetForms"
  >
    <div class="visitor-login">
      <div class="login-header">
        <h3>{{ isRegister ? '创建您的账号' : '欢迎回来' }}</h3>
        <p>
          {{ isRegister 
            ? '注册后可以更好地管理您的评论和个人信息' 
            : '登录后发表评论' 
          }}
        </p>
      </div>

      <el-form v-if="!isRegister" :model="loginForm" @submit.prevent="handleLogin">
        <el-form-item label="昵称">
          <el-input
            v-model="loginForm.nickname"
            placeholder="请输入昵称"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="isLoading" class="submit-btn" @click="handleLogin">
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <el-form v-else :model="registerForm" @submit.prevent="handleRegister">
        <el-form-item label="昵称">
          <el-input
            v-model="registerForm.nickname"
            placeholder="请输入昵称"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input
            v-model="registerForm.email"
            type="email"
            placeholder="请输入邮箱（选填）"
            :prefix-icon="Message"
          />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（至少6位）"
            :prefix-icon="Lock"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>
        <el-form-item label="个人网站">
          <el-input
            v-model="registerForm.website"
            placeholder="请输入个人网站（选填）"
            :prefix-icon="Link"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="isLoading" class="submit-btn" @click="handleRegister">
            注册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>{{ isRegister ? '已有账号？' : '还没有账号？' }}</span>
        <el-button type="text" @click="toggleMode">
          {{ isRegister ? '立即登录' : '立即注册' }}
        </el-button>
      </div>

      <div class="divider">
        <span>或</span>
      </div>

      <div class="guest-option">
        <p>您也可以直接以游客身份发表评论</p>
        <p class="hint">只需要填写昵称即可</p>
      </div>
    </div>
  </el-dialog>
</template>

<style scoped>
.visitor-login {
  padding: 20px 0;
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}

.login-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-color);
}

.login-header p {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

.submit-btn {
  width: 100%;
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
  font-size: 14px;
  color: var(--text-secondary);
}

.login-footer span {
  margin-right: 4px;
}

.divider {
  display: flex;
  align-items: center;
  margin: 24px 0;
  color: var(--text-secondary);
  font-size: 14px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.divider span {
  padding: 0 16px;
}

.guest-option {
  text-align: center;
  padding: 16px;
  background: var(--bg-hover);
  border-radius: 8px;
}

.guest-option p {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: var(--text-color);
}

.guest-option .hint {
  font-size: 12px;
  color: var(--text-secondary);
  margin: 0;
}
</style>
