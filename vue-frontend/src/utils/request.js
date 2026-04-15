// utils/request.js
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
    baseURL: '/api',
    timeout: 5000,
    withCredentials: true
})

// 请求拦截器 - 新增
request.interceptors.request.use(
    config => {
        console.log('📤 发送请求:', config.method?.toUpperCase(), config.url)

        // 对 POST、PUT、PATCH 请求处理 Content-Type
        if (config.data && ['post', 'put', 'patch'].includes(config.method?.toLowerCase())) {
            console.log('📦 请求数据:', config.data)

            // 确保 Content-Type 是 application/json
            config.headers['Content-Type'] = 'application/json;charset=UTF-8'

            // 将数据转换为 JSON 字符串（如果不是字符串）
            if (typeof config.data !== 'string') {
                config.data = JSON.stringify(config.data)
            }
        }

        // 对于 GET 请求，不要修改 headers
        return config
    },
    error => {
        console.error('❌ 请求拦截器错误:', error)
        return Promise.reject(error)
    }
)

// 响应拦截器 - 原有代码保留
request.interceptors.response.use(
    response => {
        console.log('✅ 收到响应:', response.status, response.config.url)
        const res = response.data

        // 如果是标准Result格式
        if (res && typeof res === 'object' && 'code' in res && 'data' in res && 'msg' in res) {
            if (res.code === 200) {
                return res.data  // 返回data
            } else {
                ElMessage.error(res.msg)
                return Promise.reject(new Error(res.msg))
            }
        }

        // 其他格式直接返回
        return res
    },
    error => {
        console.error('❌ 响应错误:', error)
        const msg = error.response?.data?.message || error.message || '请求失败'
        ElMessage.error(msg)
        return Promise.reject(error)
    }
)

export default request