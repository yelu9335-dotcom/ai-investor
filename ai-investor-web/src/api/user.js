// 用户相关 API
import request from './request'

// 获取当前用户信息
// GET /api/users/me
export const getUserInfo = () => {
    return request.get('/users/me')
}

// 修改密码
// POST /api/users/updatePassword
export const updatePassword = (data) => {
    return request.post('/users/updatePassword', data)
}

// 上传头像文件到 OSS
// POST /api/upload (已有的接口, 返回 OSS URL)
export const uploadAvatar = (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
    })
}

// 更新个人资料 (头像、邮箱等)
// PUT /api/users/profile
export const updateProfile = (data) => {
    return request.put('/users/profile', data)
}
