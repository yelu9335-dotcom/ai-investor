package com.investor.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.investor.common.Result;
import com.investor.common.UserContents;
import com.investor.entity.dto.PageQuery;
import com.investor.entity.po.Stock;
import com.investor.entity.po.TradeRecord;
import com.investor.entity.vo.TradeRecordVO;
import com.investor.service.IStockService;
import com.investor.service.ITradeRecordService;
import cn.hutool.core.bean.BeanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
public class TradeRecordController {
    private final ITradeRecordService tradeRecordService;
    private final IStockService stockService;

    @GetMapping("/traderecords")
    public Result<Page<TradeRecordVO>> getTradeRecords(PageQuery pageQuery) {
        Long userId = UserContents.getUserId();
        Page<TradeRecord> page = tradeRecordService.lambdaQuery()
                .eq(TradeRecord::getUserId, userId)
                .orderByDesc(TradeRecord::getCreateTime)
                .page(new Page<>(pageQuery.getPage(), pageQuery.getSize()));

        List<TradeRecordVO> voList = page.getRecords().stream().map(record -> {
            TradeRecordVO vo = BeanUtil.copyProperties(record, TradeRecordVO.class);
            Stock stock = stockService.lambdaQuery().eq(Stock::getCode, record.getStockCode()).one();
            if (stock != null) {
                vo.setStockName(stock.getName());
            }
            return vo;
        }).collect(Collectors.toList());

        Page<TradeRecordVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return Result.success(voPage);
    }
}
