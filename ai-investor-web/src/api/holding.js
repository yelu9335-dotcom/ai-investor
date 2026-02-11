// 持仓相关 API
import request from './request'

// 获取持仓列表
// GET /api/holdings
export const getHoldingList = () => {
    return request.get('/holdings')
}
