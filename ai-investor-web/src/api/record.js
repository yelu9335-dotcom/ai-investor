// 交易记录相关 API
import request from './request'

// 获取交易记录
// GET /api/traderecords?page=1&size=10
export const getTradeRecords = (params = {}) => {
    return request.get('/traderecords', { params })
}
