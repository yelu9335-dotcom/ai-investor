// 认证相关 API
import request from './request'

// 登录
// POST /api/login
export const login = (data) => {
    return request.post('/login', data)
}

// 注册
// POST /api/register
export const register = (data) => {
    return request.post('/register', data)
}
