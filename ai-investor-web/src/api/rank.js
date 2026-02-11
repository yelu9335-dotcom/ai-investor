// 排行榜相关 API
import request from './request'

// 获取股票涨幅排行
// GET /api/rank/stock
export const getStockRank = () => {
    return request.get('/rank/stock')
}

// 获取用户收益排行
// GET /api/rank/user
export const getUserRank = () => {
    return request.get('/rank/user')
}
