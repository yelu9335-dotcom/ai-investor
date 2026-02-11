package com.investor.service.impl;

import com.investor.common.Result;
import com.investor.entity.po.Stock;
import com.investor.mapper.StockMapper;
import com.investor.service.IStockService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 股票表 服务实现类
 * </p>
 *
 * @author yjx
 * @since 2026-01-18
 */
@RequiredArgsConstructor
@Service
public class StockServiceImpl extends ServiceImpl<StockMapper, Stock> implements IStockService {

}
