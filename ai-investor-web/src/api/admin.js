// 管理员相关 API
import request from './request'

// 获取用户列表 (管理员)
// GET /api/admin?page=1&size=10
export const getUserList = (params = {}) => {
    return request.get('/admin', { params })
}

// 删除用户 (管理员)
// DELETE /api/admin/{userid}
export const deleteUsers = (userIds) => {
    return request.delete(`/admin/${userIds.join(',')}`)
}

// 封禁用户 (管理员)
// PUT /api/admin/ban
export const banUsers = (userIds) => {
    return request.put('/admin/ban', userIds)
}

// ======= 知识库管理 =======

// 获取知识库列表
// GET /api/knowledge
export const getKnowledgeList = () => {
    return request.get('/knowledge')
}

// 添加知识
// POST /api/knowledge
export const addKnowledge = (data) => {
    return request.post('/knowledge', data)
}

// 删除知识
// DELETE /api/knowledge/{id}
export const deleteKnowledge = (id) => {
    return request.delete(`/knowledge/${id}`)
}
