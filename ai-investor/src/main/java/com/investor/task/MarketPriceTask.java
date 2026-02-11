package com.investor.task;

import cn.hutool.json.JSONUtil;
import com.investor.entity.po.Stock;
import com.investor.service.IStockService;
import com.investor.websocket.MarketWebSocketHandler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MarketPriceTask {
    private final MarketWebSocketHandler marketWebSocketHandler;
    private final IStockService stockService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Scheduled(fixedRate = 20000)
    public void updatePrices() {
        List<Stock> stockList = getStocksFromcaches();
        if (stockList == null) {
            return;
        }
        for (Stock stock : stockList) {
            double rate = (Math.random() - 0.5) * 0.04;
            BigDecimal newPrice = stock.getCurrentPrice().multiply(new BigDecimal(1 + rate)).setScale(2,
                    RoundingMode.HALF_UP);
            stock.setCurrentPrice(newPrice);
            if (stock.getHighPrice() == null || newPrice.compareTo(stock.getHighPrice()) > 0) {
                stock.setHighPrice(newPrice);
            }
            if (stock.getLowPrice() == null || newPrice.compareTo(stock.getLowPrice()) < 0) {
                stock.setLowPrice(newPrice);
            }
            if (stock.getClosePrice() == null) {
                stock.setClosePrice(newPrice);
            }
            if (stock.getOpenPrice()==null) {
                stock.setOpenPrice(newPrice);
            }
            redisTemplate.opsForValue().set("stocks:" + stock.getCode(), stock);
        }
        if (!stockList.isEmpty()) {
            redisTemplate.opsForValue().set("stocks:list", stockList);
        }
        marketWebSocketHandler.broadcast(JSONUtil.toJsonStr(stockList));
        stockService.updateBatchById(stockList);
    }

    @Scheduled(cron = "0 30 9 ? * MON-FRI")
    public void setOpenPrice() {
        List<Stock> stockList = stockService.list();
        for (Stock stock : stockList) {
            stock.setOpenPrice(stock.getCurrentPrice());
            stock.setClosePrice(stock.getCurrentPrice());
            stock.setHighPrice(stock.getCurrentPrice());
            stock.setLowPrice(stock.getCurrentPrice());
        }
        stockService.updateBatchById(stockList);
        redisTemplate.opsForValue().set("stocks:list", stockList);
    }

    public List<Stock> getStocksFromcaches() {
        try {
            Object cached = redisTemplate.opsForValue().get("stocks:list");
            if (cached instanceof List) {
                return (List<Stock>) cached;
            }
        } catch (Exception e) {
            log.warn("从 Redis 获取股票列表失败: {}", e.getMessage());
        }

        List<Stock> stockList = stockService.list();
        if (stockList != null && !stockList.isEmpty()) {
            redisTemplate.opsForValue().set("stocks:list", stockList);
        }
        return stockList;
    }
}
