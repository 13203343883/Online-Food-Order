import request from '@/utils/request'
// 用户注册
export function register(data) {
    return request({
        url: '/register',
        method: 'post',
        data
    })
}

// 用户登录
export function login(data) {
    return request({
        url: '/login',
        method: 'post',
        data,
        withCredentials: true
    })
}

// 检查用户名
export function checkUsername(username) {
    return request({
        url: '/check-username',
        method: 'get',
        params: { username }
    })
}

// 检查邮箱
export function checkEmail(email) {
    return request({
        url: '/check-email',
        method: 'get',
        params: { email }
    })
}

// 获取验证码
export function getCaptcha() {
    return request({
        url: '/captcha',
        method: 'get'
    })
}

// 退出登录
export function logout() {
    return request({
        url: '/logout',
        method: 'post'
    })
}

// 获取当前用户
export function getCurrentUser() {
    return request({
        url: '/current-user',
        method: 'get',
        withCredentials: true
    })
}