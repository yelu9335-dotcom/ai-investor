package com.investor.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TradeRecordVO {
    private Long id;
    private String stockCode;
    private String stockName; // 这里是关键，前端需要这个
    private String type;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal amount;
    private String status;
    private String remark;
    private LocalDateTime createTime;
}
