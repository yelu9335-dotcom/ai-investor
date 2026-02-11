// 股票相关 API
import request from './request'

// 分页搜索股票
// GET /api/stocks?page=1&size=10&keyword=xxx
export const getStockList = (params = {}) => {
    return request.get('/stocks', { params })
}

// 根据 ID 获取股票
// GET /api/stocks/{id}
export const getStockById = (id) => {
    return request.get(`/stocks/${id}`)
}

// 根据代码获取股票
// GET /api/stocks/code/{code}
export const getStockByCode = (code) => {
    return request.get(`/stocks/code/${code}`)
}

// 添加股票 (管理员)
// POST /api/admin/stocks
export const addStock = (data) => {
    return request.post('/admin/stocks', data)
}

// 批量添加股票 (管理员)
// POST /api/admin/addbatchstocks
export const addBatchStocks = (data) => {
    return request.post('/admin/addbatchstocks', data)
}

// 删除股票 (管理员)
// DELETE /api/admin/stocks
export const deleteStocks = (ids) => {
    return request.delete('/admin/stocks', { data: ids })
}

// 更新股票 (管理员)
// PUT /api/admin/stocks
export const updateStock = (data) => {
    return request.put('/admin/stocks', data)
}
