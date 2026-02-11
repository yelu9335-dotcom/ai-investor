// 交易相关 API
import request from './request'

// 买入股票
// POST /api/trades/buy
export const buyStock = (data) => {
    return request.post('/trades/buy', data)
}

// 卖出股票
// POST /api/trades/sell
export const sellStock = (data) => {
    return request.post('/trades/sell', data)
}
