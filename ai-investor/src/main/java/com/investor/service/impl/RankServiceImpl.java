package com.investor.service.impl;

import com.investor.entity.po.Holding;
import com.investor.entity.po.Stock;
import com.investor.entity.po.User;
import com.investor.service.IHoldingService;
import com.investor.service.IStockService;
import com.investor.service.IUserService;
import com.investor.service.RankService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Service
public class RankServiceImpl implements RankService {
    private final IStockService stockService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final IUserService userService;
    private final IHoldingService holdingService;
    private static final BigDecimal INIT_BALANCE = new BigDecimal("100000");

    @Override
    public List<Stock> rankStocks() {
        List<Stock> allStocks = (List<Stock>) redisTemplate.opsForValue().get("stocks:list");

        if (allStocks == null || allStocks.isEmpty()) {
            allStocks = stockService.list();
        }
        return allStocks.stream()
                .filter(s -> s.getOpenPrice() != null && s.getOpenPrice().compareTo(BigDecimal.ZERO) > 0)
                .sorted((a, b) -> b.getChangePercent().compareTo(a.getChangePercent()))
                .limit(10)
                .toList();
    }

    @Scheduled(fixedRate = 50000, initialDelay = 1000)
    public void updateUserRanks() {
        List<User> list = userService.list();
        for (User user : list) {
            BigDecimal profitRate = getProfitRate(user);
            redisTemplate.opsForZSet().add("rank:user:profit", user.getId().toString(), profitRate.doubleValue());
        }
    }

    private BigDecimal getProfitRate(User user) {
        BigDecimal balance = user.getBalance();
        List<Holding> holdings = holdingService.lambdaQuery()
                .eq(Holding::getUserId, user.getId())
                .list();

        BigDecimal holdingValue = BigDecimal.ZERO;
        for (Holding holding : holdings) {
            Stock stock = (Stock) redisTemplate.opsForValue().get("stocks:" + holding.getStockCode());
            if (stock == null) {
                // Fallback to DB
                stock = stockService.lambdaQuery().eq(Stock::getCode, holding.getStockCode()).one();
            }
            if (stock != null) {
                BigDecimal value = stock.getCurrentPrice()
                        .multiply(new BigDecimal(holding.getQuantity()));
                holdingValue = holdingValue.add(value);
            }
        }

        BigDecimal totalAsset = balance.add(holdingValue);
        BigDecimal profitRate = totalAsset.subtract(INIT_BALANCE)
                .divide(INIT_BALANCE, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return profitRate;
    }

    @Override
    public List<User> rankUsers() {
        Set<Object> set = redisTemplate.opsForZSet().reverseRange("rank:user:profit", 0, 9);
        if (set == null || set.isEmpty())
            return new ArrayList<>();
        List<Long> ids = set.stream().map(obj -> Long.valueOf(obj.toString())).toList();
        List<User> list = userService.listByIds(ids);
        Map<Long, User> map = list.stream()
                .collect(java.util.stream.Collectors.toMap(User::getId, user -> user));
        List<User> result = new ArrayList<>();
        for (Long id : ids) {
            User user = map.get(id);
            if (user != null) {
                Double score = redisTemplate.opsForZSet().score("rank:user:profit", id.toString());
                user.setProfitRate(score != null ? String.format("%.2f", score) : "0.00");
                result.add(user);
            }
        }
        return result;
    }
}
