<template>
  <div class="register-container">
    <div class="register-card">
      <h1 class="title">创建新账户</h1>
      <p class="subtitle">注册后即可享受订餐服务</p>

      <!-- 错误提示 -->
      <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          show-icon
          @close="errorMessage = ''"
          class="error-message"
      />

      <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          label-width="100px"
          class="register-form"
          @submit.prevent
      >
        <!-- 用户名 -->
        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="registerForm.username"
              placeholder="3-20个字符"
              :prefix-icon="User"
              clearable
              @blur="checkUsername"
              @input="clearUsernameMessage"
          />
          <div v-if="usernameMessage" class="custom-hint" :class="usernameStatus">
            {{ usernameMessage }}
          </div>
        </el-form-item>

        <!-- 邮箱 -->
        <el-form-item label="邮箱" prop="email">
          <el-input
              v-model="registerForm.email"
              placeholder="example@email.com"
              :prefix-icon="Message"
              clearable
              @blur="checkEmail"
              @input="clearEmailMessage"
          />
          <div v-if="emailMessage" class="custom-hint" :class="emailStatus">
            {{ emailMessage }}
          </div>
        </el-form-item>

        <!-- 密码 -->
        <el-form-item label="密码" prop="password">
          <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="至少6位字符"
              :prefix-icon="Lock"
              show-password
              clearable
              @input="checkPasswordStrength"
          />
          <div class="password-strength">
            强度：<span :style="{ color: passwordColor }">{{ passwordStrength }}</span>
          </div>
        </el-form-item>

        <!-- 确认密码 -->
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="再次输入密码"
              :prefix-icon="Lock"
              show-password
              clearable
              @blur="checkPasswordMatch"
          />
          <div v-if="passwordMatchMessage" class="custom-hint" :class="passwordMatchStatus">
            {{ passwordMatchMessage }}
          </div>
        </el-form-item>

        <!-- 手机号 -->
        <el-form-item label="手机号" prop="phone">
          <el-input
              v-model="registerForm.phone"
              placeholder="可选填"
              :prefix-icon="Phone"
              clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              :loading="loading"
              @click="submitRegister"
              class="register-btn"
          >
            注册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="footer">
        <p>已有账户？<a @click="goToLogin" class="login-link">立即登录</a></p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { register, checkUsername, checkEmail } from '../api/user'
import { ElMessage } from 'element-plus'
import { User, Message, Lock, Phone } from '@element-plus/icons-vue'

export default {
  name: 'Register',
  setup() {
    const router = useRouter()
    const registerFormRef = ref(null)

    const registerForm = reactive({
      username: '',
      email: '',
      password: '',
      confirmPassword: '',
      phone: ''
    })

    // 验证两次密码是否一致的自定义规则
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== registerForm.password) {
        callback(new Error('两次输入密码不一致!'))
      } else {
        callback()
      }
    }

    const registerRules = reactive({
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱地址', trigger: 'blur' },
        {
          type: 'email',
          message: '请输入正确的邮箱地址',
          trigger: 'blur'
        }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        {
          min: 6,
          message: '密码长度不能少于6位',
          trigger: 'blur'
        }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
        { validator: validateConfirmPassword, trigger: 'blur' }
      ],
      phone: [
        {
          pattern: /^1[3-9]\d{9}$/,
          message: '请输入正确的手机号码',
          trigger: 'blur'
        }
      ]
    })

    const loading = ref(false)
    const errorMessage = ref('')
    const usernameMessage = ref('')
    const emailMessage = ref('')
    const passwordMatchMessage = ref('')
    const passwordStrength = ref('')
    const passwordColor = ref('#e74c3c')

    const usernameStatus = computed(() => {
      if (!usernameMessage.value) return ''
      return usernameMessage.value.includes('可用') ? 'success' : 'error'
    })

    const emailStatus = computed(() => {
      if (!emailMessage.value) return ''
      return emailMessage.value.includes('可用') ? 'success' : 'error'
    })

    const passwordMatchStatus = computed(() => {
      if (!passwordMatchMessage.value) return ''
      return passwordMatchMessage.value.includes('一致') ? 'success' : 'error'
    })

    // 检查用户名是否可用
    const checkUsername = async () => {
      if (!registerForm.username || registerForm.username.length < 3) return

      try {
        const response = await checkUsername(registerForm.username)
        usernameMessage.value = response.exists ? '用户名已存在' : '用户名可用'
      } catch (error) {
        console.error('检查用户名失败:', error)
      }
    }

    // 检查邮箱是否可用
    const checkEmail = async () => {
      if (!registerForm.email) return

      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (!emailRegex.test(registerForm.email)) {
        emailMessage.value = '邮箱格式不正确'
        return
      }

      try {
        const response = await checkEmail(registerForm.email)
        emailMessage.value = response.exists ? '邮箱已被注册' : '邮箱可用'
      } catch (error) {
        console.error('检查邮箱失败:', error)
      }
    }

    // 清空用户名消息
    const clearUsernameMessage = () => {
      usernameMessage.value = ''
    }

    // 清空邮箱消息
    const clearEmailMessage = () => {
      emailMessage.value = ''
    }

    // 检查密码强度
    const checkPasswordStrength = () => {
      const password = registerForm.password

      if (!password) {
        passwordStrength.value = ''
        return
      }

      let score = 0
      if (password.length >= 6) score++
      if (password.length >= 8) score++
      if (/[a-z]/.test(password)) score++
      if (/[A-Z]/.test(password)) score++
      if (/\d/.test(password)) score++
      if (/[^a-zA-Z0-9]/.test(password)) score++

      if (score >= 5) {
        passwordStrength.value = '强'
        passwordColor.value = '#27ae60'
      } else if (score >= 3) {
        passwordStrength.value = '中'
        passwordColor.value = '#f39c12'
      } else {
        passwordStrength.value = '弱'
        passwordColor.value = '#e74c3c'
      }
    }

    // 检查两次密码是否一致
    const checkPasswordMatch = () => {
      if (!registerForm.confirmPassword) return

      if (registerForm.password === registerForm.confirmPassword) {
        passwordMatchMessage.value = '密码一致'
      } else {
        passwordMatchMessage.value = '两次输入的密码不一致'
      }
    }

    // 提交注册
    const submitRegister = () => {
      if (!registerFormRef.value) return

      registerFormRef.value.validate(async (valid) => {
        if (!valid) {
          ElMessage.error('请正确填写表单信息')
          return
        }

        // 再次检查密码一致性
        if (registerForm.password !== registerForm.confirmPassword) {
          ElMessage.error('两次输入的密码不一致')
          return
        }

        await handleRegister()
      })
    }

    // 处理注册
    const handleRegister = async () => {
      loading.value = true
      errorMessage.value = ''

      try {
        // 移除确认密码字段，因为后端不需要
        const { confirmPassword, ...submitData } = registerForm

        const response = await register(submitData)

        if (response.success) {
          ElMessage.success(response.message)
          localStorage.setItem('registered', 'true')
          router.push('/login')
        } else {
          errorMessage.value = response.message
        }
      } catch (error) {
        errorMessage.value = '注册失败，请检查网络连接'
        console.error('注册错误:', error)
      } finally {
        loading.value = false
      }
    }

    // 跳转到登录页面
    const goToLogin = () => {
      router.push('/login')
    }

    return {
      User,
      Message,
      Lock,
      Phone,
      registerFormRef,
      registerForm,
      registerRules,
      loading,
      errorMessage,
      usernameMessage,
      emailMessage,
      passwordMatchMessage,
      passwordStrength,
      passwordColor,
      usernameStatus,
      emailStatus,
      passwordMatchStatus,
      checkUsername,
      checkEmail,
      clearUsernameMessage,
      clearEmailMessage,
      checkPasswordStrength,
      checkPasswordMatch,
      submitRegister,
      goToLogin
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-card {
  width: 450px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
}

.title {
  text-align: center;
  color: #333;
  font-size: 24px;
  margin-bottom: 10px;
}

.subtitle {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-bottom: 30px;
}

.register-form {
  margin-top: 20px;
}

/* 自定义提示样式 */
.custom-hint {
  font-size: 12px;
  margin-top: 5px;
  padding: 3px 8px;
  border-radius: 4px;
  display: inline-block;
  max-width: fit-content;
}

.custom-hint.success {
  color: #67c23a;
  background-color: #f0f9eb;
  border: 1px solid #e1f3d8;
}

.custom-hint.error {
  color: #f56c6c;
  background-color: #fef0f0;
  border: 1px solid #fde2e2;
}

.password-strength {
  font-size: 12px;
  margin-top: 5px;
  color: #606266;
  font-weight: 500;
}

.error-message {
  margin-bottom: 15px;
}

.register-btn {
  width: 100%;
}

.footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.login-link {
  color: #667eea;
  text-decoration: none;
  cursor: pointer;
  font-weight: 500;
}

.login-link:hover {
  text-decoration: underline;
}

/* 调整 Element Plus 表单样式 */
:deep(.el-form-item) {
  margin-bottom: 22px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

:deep(.el-form-item__error) {
  padding-top: 2px;
}

:deep(.el-input__inner) {
  border-radius: 4px;
}
</style>