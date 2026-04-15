<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="title">网上订餐系统</h1>
      <p class="subtitle">欢迎登录，请填写您的账户信息</p>

      <!-- 错误提示 -->
      <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          show-icon
          @close="errorMessage = ''"
          class="error-message"
      />

      <!-- 成功提示 -->
      <el-alert
          v-if="successMessage"
          :title="successMessage"
          type="success"
          show-icon
          @close="successMessage = ''"
      />

      <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          label-width="80px"
          class="login-form"
          @submit.prevent
      >
        <el-form-item label="用户名" prop="username">
          <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
          />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              clearable
              @keyup.enter="submitLogin"
          />
        </el-form-item>

        <el-form-item label="验证码" prop="captcha">
          <div class="captcha-container">
            <el-input
                v-model="loginForm.captcha"
                placeholder="请输入验证码"
                class="captcha-input"
                :prefix-icon="Picture"
                clearable
                @keyup.enter="submitLogin"
            />
            <div class="captcha-image" @click="refreshCaptcha">
              <span v-if="captcha" class="captcha-text">{{ captcha }}</span>
              <span v-else class="loading-text">加载中...</span>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              :loading="loading"
              @click="submitLogin"
              class="login-btn"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="footer">
        <p>还没有账户？<a @click="goToRegister" class="register-link">立即注册</a></p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { login, getCaptcha } from '../api/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Picture } from '@element-plus/icons-vue'


export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    const loginFormRef = ref(null)

    const loginForm = reactive({
      username: '',
      password: '',
      captcha: ''
    })

    const loginRules = reactive({
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ],
      captcha: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { min: 4, max: 4, message: '验证码长度为4位', trigger: 'blur' }
      ]
    })

    const captcha = ref('')
    const loading = ref(false)
    const errorMessage = ref('')
    const successMessage = ref('')

    // 加载验证码
    const loadCaptcha = async () => {
      try {
        const response = await getCaptcha()
        captcha.value = response.captcha
      } catch (error) {
        console.error('加载验证码失败:', error)
        captcha.value = 'ERROR'
      }
    }

    // 刷新验证码
    const refreshCaptcha = () => {
      loadCaptcha()
      loginForm.captcha = ''
    }

    // 提交登录
    const submitLogin = () => {
      if (!loginFormRef.value) return

      loginFormRef.value.validate(async (valid) => {
        if (!valid) {
          ElMessage.error('请正确填写表单信息')
          return
        }

        await handleLogin()
      })
    }

    // 处理登录
    const handleLogin = async () => {
      loading.value = true
      errorMessage.value = ''

      try {
        const response = await login({
          username: loginForm.username,
          password: loginForm.password
        })

        if (response.success) {
          // 保存用户信息到localStorage
          localStorage.setItem('userInfo', JSON.stringify(response.user))
          localStorage.setItem('userEmail', response.user.email)

          const { useCartStore } = await import('@/stores/cartStore')
          const cartStore = useCartStore()
          cartStore.initUserName(response.user.username)


          ElMessage.success(response.message)
          router.push('/home')
        } else {
          errorMessage.value = response.message
          refreshCaptcha()
        }
      } catch (error) {
        errorMessage.value = '登录失败，请检查网络连接'
        console.error('登录错误:', error)
        refreshCaptcha()
      } finally {
        loading.value = false
      }
    }

    // 跳转到注册页面
    const goToRegister = () => {
      router.push('/register')
    }

    // 页面加载时获取验证码
    onMounted(() => {
      loadCaptcha()

      // 检查是否有注册成功的消息
      const registered = localStorage.getItem('registered')
      if (registered) {
        successMessage.value = '注册成功，请登录！'
        localStorage.removeItem('registered')
      }
    })

    return {
      User,
      Lock,
      Picture,
      loginFormRef,
      loginForm,
      loginRules,
      captcha,
      loading,
      errorMessage,
      successMessage,
      loadCaptcha,
      refreshCaptcha,
      submitLogin,
      goToRegister
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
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

.login-form {
  margin-top: 20px;
}

.captcha-container {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-input {
  flex: 1;
}

.captcha-image {
  width: 100px;
  height: 40px;
  line-height: 40px;
  text-align: center;
  background: linear-gradient(45deg, #f5f5f5, #e8e8e8);
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  user-select: none;
  transition: all 0.3s;
}

.captcha-image:hover {
  background: linear-gradient(45deg, #e8e8e8, #ddd);
  transform: translateY(-1px);
}

.captcha-text {
  font-size: 20px;
  font-weight: bold;
  letter-spacing: 5px;
  color: #333;
}

.loading-text {
  font-size: 14px;
  color: #999;
}

.login-btn {
  width: 100%;
}

.error-message {
  margin-bottom: 15px;
}

.footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.register-link {
  color: #667eea;
  text-decoration: none;
  cursor: pointer;
  font-weight: 500;
}

.register-link:hover {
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