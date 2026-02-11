package com.investor;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import jakarta.annotation.PostConstruct;
import java.util.TimeZone;

/**
 * AI 量化投资平台启动类
 */

@MapperScan("com.investor.mapper")
@SpringBootApplication
@EnableScheduling
public class AiInvestorApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiInvestorApplication.class, args);
    }

    @PostConstruct
    public void init() {
        // 强制全局使用上海时区，解决存入数据库时差 8 小时问题
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
    }
}
