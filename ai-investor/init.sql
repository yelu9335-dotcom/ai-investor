-- AI 量化投资平台 - 初始化脚本
-- 生成时间: 2026-02-07
DROP DATABASE IF EXISTS ai_investor;
-- 1. 显式指定数据库的字符集，从源头上保证表结构也是 utf8mb4
CREATE DATABASE IF NOT EXISTS ai_investor CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
USE ai_investor;
-- 用户表
CREATE TABLE user (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像',
    balance DECIMAL(12, 2) DEFAULT 100000.00 COMMENT '账户余额',
    profit_rate VARCHAR(20) DEFAULT '0' COMMENT '收益率',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色',
    status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) COMMENT '用户表';
-- 股票表
CREATE TABLE stock (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL COMMENT '股票代码',
    name VARCHAR(50) NOT NULL COMMENT '股票名称',
    current_price DECIMAL(12, 2) NOT NULL COMMENT '当前价格',
    open_price DECIMAL(12, 2) COMMENT '开盘价',
    high_price DECIMAL(12, 2) COMMENT '最高价',
    low_price DECIMAL(12, 2) COMMENT '最低价',
    close_price DECIMAL(12, 2) COMMENT '昨收',
    volume BIGINT DEFAULT 0 COMMENT '成交量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) COMMENT '股票表';
-- 持仓表
CREATE TABLE holding (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    stock_code VARCHAR(20) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    avg_cost DECIMAL(10, 2) NOT NULL,
    frozen_quantity INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_stock (user_id, stock_code),
    KEY idx_user_id (user_id)
) COMMENT '持仓表';
-- 交易记录表
CREATE TABLE trade_record (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    stock_code VARCHAR(20) NOT NULL,
    type VARCHAR(10) NOT NULL COMMENT 'BUY/SELL',
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) DEFAULT 'SUCCESS',
    remark VARCHAR(200),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) COMMENT '交易记录表';
-- 知识库表
CREATE TABLE knowledge (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_category (category)
) COMMENT '知识库表';
-- 对话记录表
CREATE TABLE chat_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    session_id VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_session (user_id, session_id)
) COMMENT '对话记录表';
-- 通知表
CREATE TABLE notification (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    title VARCHAR(100) NOT NULL,
    content VARCHAR(500),
    is_read TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) COMMENT '消息通知表';
-- ========== 测试数据 ==========
-- 密码统一为: 123456 (BCrypt加密)
-- 用户数据 (22个)
INSERT INTO user (
        username,
        password,
        phone,
        email,
        balance,
        profit_rate,
        role,
        status
    )
VALUES (
        'admin',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000000',
        'admin@investor.com',
        1000000.00,
        '0',
        'ADMIN',
        'NORMAL'
    ),
    (
        'zhangsan',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000001',
        'zhangsan@qq.com',
        85000.00,
        '5.2',
        'USER',
        'NORMAL'
    ),
    (
        'lisi',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000002',
        'lisi@qq.com',
        120000.00,
        '12.8',
        'USER',
        'NORMAL'
    ),
    (
        'wangwu',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000003',
        'wangwu@163.com',
        75000.00,
        '-3.5',
        'USER',
        'NORMAL'
    ),
    (
        'zhaoliu',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000004',
        'zhaoliu@gmail.com',
        95000.00,
        '2.1',
        'USER',
        'NORMAL'
    ),
    (
        'xiaoming',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000005',
        'xiaoming@qq.com',
        100000.00,
        '0',
        'USER',
        'NORMAL'
    ),
    (
        'xiaohong',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13800000006',
        'xiaohong@qq.com',
        50000.00,
        '-8.2',
        'USER',
        'BANNED'
    ),
    (
        'chenqi',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13900000001',
        'chenqi@qq.com',
        200000.00,
        '15.5',
        'USER',
        'NORMAL'
    ),
    (
        'sunba',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13900000002',
        'sunba@163.com',
        50000.00,
        '-2.3',
        'USER',
        'NORMAL'
    ),
    (
        'zhoujiu',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13900000003',
        'zhoujiu@gmail.com',
        300000.00,
        '8.8',
        'USER',
        'NORMAL'
    ),
    (
        'wushi',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13900000004',
        'wushi@qq.com',
        120000.00,
        '4.5',
        'USER',
        'NORMAL'
    ),
    (
        'zhengyi',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13900000005',
        'zhengyi@outlook.com',
        150000.00,
        '0',
        'USER',
        'NORMAL'
    ),
    (
        'hanmei',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13700000001',
        'hanmei@qq.com',
        88000.00,
        '3.2',
        'USER',
        'NORMAL'
    ),
    (
        'lilei',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13700000002',
        'lilei@163.com',
        92000.00,
        '1.5',
        'USER',
        'NORMAL'
    ),
    (
        'liuwei',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13700000003',
        'liuwei@gmail.com',
        180000.00,
        '18.2',
        'USER',
        'NORMAL'
    ),
    (
        'yangfan',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13700000004',
        'yangfan@qq.com',
        65000.00,
        '-5.8',
        'USER',
        'NORMAL'
    ),
    (
        'hujie',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13700000005',
        'hujie@qq.com',
        110000.00,
        '6.7',
        'USER',
        'NORMAL'
    ),
    (
        'guofeng',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13600000001',
        'guofeng@163.com',
        250000.00,
        '22.5',
        'USER',
        'NORMAL'
    ),
    (
        'linxi',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13600000002',
        'linxi@outlook.com',
        78000.00,
        '-1.2',
        'USER',
        'NORMAL'
    ),
    (
        'caoyun',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13600000003',
        'caoyun@qq.com',
        135000.00,
        '9.8',
        'USER',
        'NORMAL'
    ),
    (
        'dingzhen',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13600000004',
        'dingzhen@gmail.com',
        45000.00,
        '-12.5',
        'USER',
        'NORMAL'
    ),
    (
        'fanbing',
        '$2a$10$vbol0PuUBwslFH66ZeEKM.aY0/mNDiNY3p/Qt04HxMGL2DFKBtI2m',
        '13600000005',
        'fanbing@qq.com',
        320000.00,
        '28.3',
        'USER',
        'NORMAL'
    );
-- 股票数据 (30条)
INSERT INTO stock (
        code,
        name,
        current_price,
        open_price,
        high_price,
        low_price,
        close_price,
        volume
    )
VALUES (
        '600519',
        '贵州茅台',
        1856.00,
        1830.00,
        1880.00,
        1820.00,
        1835.00,
        2500000
    ),
    (
        '000001',
        '平安银行',
        12.50,
        12.30,
        12.80,
        12.20,
        12.35,
        85000000
    ),
    (
        '601318',
        '中国平安',
        48.60,
        47.80,
        49.20,
        47.50,
        48.00,
        35000000
    ),
    (
        '000858',
        '五粮液',
        168.50,
        165.00,
        172.00,
        164.00,
        166.00,
        12000000
    ),
    (
        '600036',
        '招商银行',
        32.80,
        32.20,
        33.50,
        32.00,
        32.50,
        28000000
    ),
    (
        '601166',
        '兴业银行',
        16.20,
        15.90,
        16.50,
        15.80,
        16.00,
        45000000
    ),
    (
        '000651',
        '格力电器',
        38.50,
        37.80,
        39.20,
        37.50,
        38.00,
        22000000
    ),
    (
        '000333',
        '美的集团',
        55.80,
        54.50,
        56.50,
        54.00,
        55.00,
        18000000
    ),
    (
        '002594',
        '比亚迪',
        258.00,
        252.00,
        265.00,
        250.00,
        255.00,
        15000000
    ),
    (
        '300750',
        '宁德时代',
        188.50,
        185.00,
        192.00,
        183.00,
        186.00,
        8500000
    ),
    (
        '002415',
        '海康威视',
        32.50,
        31.80,
        33.20,
        31.50,
        32.00,
        35000000
    ),
    (
        '000725',
        '京东方A',
        4.25,
        4.15,
        4.35,
        4.10,
        4.20,
        120000000
    ),
    (
        '600887',
        '伊利股份',
        28.60,
        28.00,
        29.20,
        27.80,
        28.20,
        25000000
    ),
    (
        '601888',
        '中国中免',
        85.50,
        83.00,
        88.00,
        82.00,
        84.00,
        9500000
    ),
    (
        '600900',
        '长江电力',
        26.80,
        26.50,
        27.20,
        26.30,
        26.60,
        32000000
    ),
    (
        '300059',
        '东方财富',
        15.80,
        15.30,
        16.20,
        15.00,
        15.50,
        85000000
    ),
    (
        '300124',
        '汇川技术',
        62.50,
        61.00,
        64.00,
        60.50,
        61.50,
        12000000
    ),
    (
        '300274',
        '阳光电源',
        88.00,
        85.00,
        92.00,
        84.00,
        86.00,
        18000000
    ),
    (
        '601398',
        '工商银行',
        5.35,
        5.28,
        5.42,
        5.25,
        5.30,
        150000000
    ),
    (
        '601939',
        '建设银行',
        6.80,
        6.72,
        6.88,
        6.68,
        6.75,
        95000000
    ),
    (
        '688981',
        '中芯国际',
        52.30,
        51.50,
        53.80,
        51.00,
        51.80,
        15000000
    ),
    (
        '603501',
        '韦尔股份',
        105.60,
        103.00,
        108.00,
        102.50,
        104.00,
        8000000
    ),
    (
        '603259',
        '药明康德',
        72.80,
        71.20,
        74.50,
        71.00,
        72.00,
        12000000
    ),
    (
        '300760',
        '迈瑞医疗',
        295.00,
        290.00,
        302.00,
        288.00,
        292.00,
        5000000
    ),
    (
        '002230',
        '科大讯飞',
        45.60,
        44.50,
        47.00,
        44.20,
        45.00,
        18000000
    ),
    (
        '600570',
        '恒生电子',
        32.40,
        31.80,
        33.50,
        31.50,
        32.00,
        22000000
    ),
    (
        '601012',
        '隆基绿能',
        22.50,
        21.80,
        23.20,
        21.50,
        22.00,
        35000000
    ),
    (
        '601857',
        '中国石油',
        8.45,
        8.35,
        8.60,
        8.30,
        8.40,
        95000000
    ),
    (
        '000002',
        '万科A',
        9.80,
        9.65,
        10.05,
        9.60,
        9.70,
        55000000
    ),
    (
        '600276',
        '恒瑞医药',
        42.30,
        41.50,
        43.80,
        41.20,
        42.00,
        28000000
    );
-- 持仓数据
INSERT INTO holding (
        user_id,
        stock_code,
        quantity,
        avg_cost,
        frozen_quantity
    )
VALUES (2, '600519', 100, 1800.00, 0),
    (2, '000858', 500, 160.00, 0),
    (2, '002594', 200, 245.00, 0),
    (3, '601318', 1000, 45.00, 0),
    (3, '600036', 2000, 30.00, 0),
    (3, '300750', 300, 175.00, 0),
    (4, '000001', 5000, 13.00, 0),
    (4, '601398', 10000, 5.50, 0),
    (5, '000651', 800, 36.00, 0),
    (5, '000333', 600, 52.00, 0),
    (8, '600519', 50, 1750.00, 0),
    (10, '002594', 300, 240.00, 0),
    (15, '300750', 500, 180.00, 0),
    (18, '688981', 1000, 50.00, 0);
-- 交易记录
INSERT INTO trade_record (
        user_id,
        stock_code,
        type,
        quantity,
        price,
        amount,
        status,
        remark,
        create_time
    )
VALUES (
        2,
        '600519',
        'BUY',
        100,
        1800.00,
        180000.00,
        'SUCCESS',
        '首次买入茅台',
        '2026-01-15 09:30:00'
    ),
    (
        2,
        '000858',
        'BUY',
        500,
        160.00,
        80000.00,
        'SUCCESS',
        '买入五粮液',
        '2026-01-16 10:15:00'
    ),
    (
        2,
        '002594',
        'BUY',
        200,
        245.00,
        49000.00,
        'SUCCESS',
        '买入比亚迪',
        '2026-01-18 14:20:00'
    ),
    (
        3,
        '601318',
        'BUY',
        1000,
        45.00,
        45000.00,
        'SUCCESS',
        '买入平安',
        '2026-01-10 09:45:00'
    ),
    (
        3,
        '600036',
        'BUY',
        2000,
        30.00,
        60000.00,
        'SUCCESS',
        '买入招行',
        '2026-01-12 10:30:00'
    ),
    (
        3,
        '300750',
        'BUY',
        500,
        175.00,
        87500.00,
        'SUCCESS',
        '买入宁德',
        '2026-01-14 11:00:00'
    ),
    (
        3,
        '300750',
        'SELL',
        200,
        188.00,
        37600.00,
        'SUCCESS',
        '止盈卖出',
        '2026-01-20 14:30:00'
    ),
    (
        4,
        '000001',
        'BUY',
        5000,
        13.00,
        65000.00,
        'SUCCESS',
        '买入平安银行',
        '2026-01-08 09:35:00'
    ),
    (
        4,
        '601398',
        'BUY',
        10000,
        5.50,
        55000.00,
        'SUCCESS',
        '买入工行',
        '2026-01-09 10:00:00'
    ),
    (
        5,
        '000651',
        'BUY',
        1000,
        36.00,
        36000.00,
        'SUCCESS',
        '买入格力',
        '2026-01-11 09:50:00'
    ),
    (
        5,
        '000651',
        'SELL',
        200,
        38.00,
        7600.00,
        'SUCCESS',
        '卖出部分',
        '2026-01-19 15:00:00'
    ),
    (
        5,
        '000333',
        'BUY',
        600,
        52.00,
        31200.00,
        'SUCCESS',
        '买入美的',
        '2026-01-17 10:20:00'
    ),
    (
        8,
        '600519',
        'BUY',
        50,
        1750.00,
        87500.00,
        'SUCCESS',
        '抄底茅台',
        '2026-01-22 09:30:00'
    ),
    (
        10,
        '002594',
        'BUY',
        300,
        240.00,
        72000.00,
        'SUCCESS',
        '看好新能源',
        '2026-01-23 10:00:00'
    ),
    (
        15,
        '300750',
        'BUY',
        500,
        180.00,
        90000.00,
        'SUCCESS',
        '定投宁德',
        '2026-01-24 14:00:00'
    ),
    (
        18,
        '688981',
        'BUY',
        1000,
        50.00,
        50000.00,
        'SUCCESS',
        '半导体布局',
        '2026-01-25 09:30:00'
    );
-- 知识库数据
INSERT INTO knowledge (title, content, category)
VALUES -- 项目介绍类
    (
        '项目简介',
        'AI智投是一个基于Spring Boot 3和Vue 3构建的全栈智能投资模拟交易平台。项目核心亮点是集成了Spring AI框架，实现了AI对话式交易，用户可以通过自然语言与AI助手交互完成股票买卖操作。',
        '项目介绍'
    ),
    (
        '技术栈概览',
        '后端技术栈：Spring Boot 3 + Spring AI + MyBatis-Plus + Redis + RabbitMQ + WebSocket + Redisson分布式锁。前端技术栈：Vue 3 + Pinia + Naive UI + TailwindCSS。数据库：MySQL 8.0，向量数据库用于RAG检索。',
        '项目介绍'
    ),
    (
        'AI对话交易原理',
        '本项目使用Spring AI的Function Calling机制实现AI交易。当用户说"买100股茅台"时，AI会识别意图并自动调用StockTools.java中的buyStockByName方法执行交易，实现真正的对话即交易。',
        '技术亮点'
    ),
    (
        'RAG检索增强生成',
        'RAG是Retrieval-Augmented Generation的缩写。本项目将金融知识存入向量数据库，AI回答问题前会先检索相关知识，将其注入Prompt中，大幅降低了大模型幻觉问题，提高了回答的专业性。',
        '技术亮点'
    ),
    (
        'WebSocket实时推送',
        '系统通过WebSocket实现行情实时推送和交易通知。MarketPriceTask定时任务每20秒模拟行情波动，前端通过WebSocket接收数据实现秒级行情更新，提升用户体验。',
        '技术亮点'
    ),
    (
        'RabbitMQ异步解耦',
        '交易成功后的消息通知采用RabbitMQ异步处理。交易Service发送消息到队列，Consumer消费并存入数据库，实现了业务逻辑与消息推送的解耦，提高了系统的可扩展性。',
        '技术亮点'
    ),
    (
        '分布式锁防超卖',
        '为防止并发交易导致的超卖问题，系统使用Redisson实现分布式锁。每次交易前会对用户ID加锁，确保同一用户的交易请求串行执行，保证数据一致性。',
        '技术亮点'
    ),
    -- AI助手功能类
    (
        'AI助手功能清单',
        '智投AI助手具备以下能力：1.实时行情查询 2.智能选股推荐 3.自然语言交易(买入/卖出) 4.持仓盈亏分析 5.金融知识问答。只需对话即可完成所有操作，无需手动点击。',
        '功能介绍'
    ),
    -- 股票基础知识
    (
        '什么是股票',
        '股票是股份公司发行的所有权凭证，代表股东对公司的所有权。持有股票可以获得分红收益和股价上涨带来的资本增值。股票可以在证券交易所自由买卖。',
        '基础知识'
    ),
    (
        '什么是市盈率PE',
        '市盈率=股价÷每股收益，反映投资者愿意为每1元利润支付多少钱。PE越低通常代表估值越便宜，但过低可能意味着公司增长前景堪忧。一般15-25倍PE属于合理区间。',
        '基础知识'
    ),
    (
        '什么是市净率PB',
        '市净率=股价÷每股净资产，反映股价相对于账面价值的溢价程度。PB小于1称为"破净"，常见于银行股。成长股PB通常较高，价值股PB偏低。',
        '基础知识'
    ),
    (
        '什么是K线图',
        'K线又称蜡烛图，由开盘价、收盘价、最高价、最低价组成。收盘价高于开盘价为阳线(红色)表示上涨，反之为阴线(绿色)表示下跌。K线是技术分析的基础。',
        '基础知识'
    ),
    (
        '什么是涨跌停',
        'A股主板股票单日涨跌幅限制为10%，ST股票为5%，科创板和创业板为20%。涨停表示股价达到当日最高限制，跌停表示达到最低限制。涨跌停反映了市场情绪。',
        '基础知识'
    ),
    (
        '什么是分红派息',
        '上市公司将利润分配给股东称为分红。分红方式包括现金分红(派息)和送股。分红除权后股价会相应下调，但股东总资产不变。高股息股票适合长期投资。',
        '基础知识'
    ),
    (
        '什么是ETF',
        'ETF是交易型开放式指数基金，可以像股票一样在交易所买卖。ETF跟踪特定指数，如沪深300ETF。优点是分散风险、费率低、交易灵活，适合指数投资者。',
        '基础知识'
    ),
    (
        '什么是打新股',
        '申购新发行的股票叫打新股。A股新股上市通常有较高涨幅，但需要持有一定市值才能获得申购资格。打新中签率较低，但收益相对稳定。',
        '基础知识'
    ),
    -- 交易策略类
    (
        '均线交叉策略',
        '短期均线上穿长期均线形成"金叉"是买入信号，下穿形成"死叉"是卖出信号。常用组合有5日/20日均线、10日/60日均线。该策略简单但在震荡市易产生假信号。',
        '交易策略'
    ),
    (
        'MACD指标策略',
        'MACD由DIF线、DEA线和红绿柱组成。DIF上穿DEA为金叉买入，下穿为死叉卖出。零轴上方金叉信号更强，零轴下方死叉信号更强。MACD适合判断中期趋势。',
        '交易策略'
    ),
    (
        'RSI超买超卖策略',
        'RSI相对强弱指标，取值0-100。RSI大于70为超买区应考虑卖出，小于30为超卖区应考虑买入。RSI背离是重要的反转信号。该指标适合震荡市。',
        '交易策略'
    ),
    (
        '布林带策略',
        '布林带由中轨(20日均线)和上下轨(中轨±2倍标准差)组成。股价触及下轨可考虑买入，触及上轨可考虑卖出。布林带收窄预示即将突破，放宽表示波动加大。',
        '交易策略'
    ),
    -- 风险提示类
    (
        '投资风险提示',
        '股票投资有风险，入市需谨慎。本平台为模拟交易，使用虚拟资金，不涉及真实交易和真实资金。投资决策请咨询专业人士，切勿盲目跟风。',
        '风险提示'
    ),
    (
        '止损止盈的重要性',
        '止损是保护本金的关键，防止小亏变大亏。常见止损方法：固定比例止损(如亏损8%止损)、技术位止损(跌破支撑位止损)。止盈同样重要，锁定利润落袋为安。',
        '风险提示'
    ),
    (
        '分散投资原则',
        '不要把鸡蛋放在一个篮子里。建议分散投资于不同行业、不同风格的股票，降低单一股票波动对整体资产的影响。合理的仓位管理是长期盈利的基础。',
        '风险提示'
    ),
    -- 行业知识
    (
        'A股交易时间',
        '沪深A股交易时间：周一至周五9:30-11:30、13:00-15:00。9:15-9:25为集合竞价时段，9:25-9:30只能挂单不能撤单。法定节假日休市。',
        '基础知识'
    ),
    (
        '什么是北向资金',
        '北向资金指通过沪港通、深港通流入A股的境外资金，因资金从香港向北流入而得名。北向资金动向被视为"聪明钱"指标，其流入流出受市场高度关注。',
        '基础知识'
    );
INSERT INTO chat_history (user_id, session_id, role, content, create_time)
VALUES (
        2,
        'session_001',
        'user',
        '茅台现在多少钱？',
        '2026-01-25 10:00:00'
    ),
    (
        2,
        'session_001',
        'assistant',
        '贵州茅台(600519)当前价格为1856.00元，今日涨幅约1.14%。',
        '2026-01-25 10:00:05'
    ),
    (
        2,
        'session_001',
        'user',
        '帮我查一下我的持仓',
        '2026-01-25 10:01:00'
    ),
    (
        2,
        'session_001',
        'assistant',
        '您当前持有：贵州茅台100股、五粮液500股、比亚迪200股',
        '2026-01-25 10:01:08'
    ),
    (
        3,
        'session_002',
        'user',
        '什么是市盈率？',
        '2026-01-26 14:30:00'
    ),
    (
        3,
        'session_002',
        'assistant',
        '市盈率是股票价格除以每股盈利的比率，是最常用的估值指标。',
        '2026-01-26 14:30:10'
    ),
    (
        3,
        'session_002',
        'user',
        '推荐一些股票给我',
        '2026-01-26 14:32:00'
    ),
    (
        3,
        'session_002',
        'assistant',
        '推荐：贵州茅台、招商银行、宁德时代、比亚迪、中国平安，仅供参考。',
        '2026-01-26 14:32:15'
    ),
    (
        4,
        'session_003',
        'user',
        '帮我买1000股平安银行',
        '2026-01-27 09:35:00'
    ),
    (
        4,
        'session_003',
        'assistant',
        '已为您买入平安银行1000股，成交价格12.50元。',
        '2026-01-27 09:35:08'
    );
-- 通知数据
INSERT INTO notification (
        user_id,
        type,
        title,
        content,
        is_read,
        create_time
    )
VALUES (
        2,
        'TRADE',
        '买入成功',
        '您已成功买入贵州茅台100股，成交价格1800.00元',
        1,
        '2026-01-15 09:30:00'
    ),
    (
        2,
        'TRADE',
        '买入成功',
        '您已成功买入五粮液500股，成交价格160.00元',
        1,
        '2026-01-16 10:15:00'
    ),
    (
        3,
        'TRADE',
        '卖出成功',
        '您已成功卖出宁德时代200股，成交价格188.00元',
        1,
        '2026-01-20 14:30:00'
    ),
    (
        2,
        'SYSTEM',
        '欢迎加入',
        '欢迎使用AI量化投资平台，您的初始资金为100000元',
        1,
        '2026-01-10 08:00:00'
    ),
    (
        3,
        'SYSTEM',
        '欢迎加入',
        '欢迎使用AI量化投资平台，您的初始资金为100000元',
        1,
        '2026-01-10 08:00:00'
    ),
    (
        4,
        'SYSTEM',
        '欢迎加入',
        '欢迎使用AI量化投资平台，您的初始资金为100000元',
        1,
        '2026-01-08 08:00:00'
    ),
    (
        5,
        'SYSTEM',
        '欢迎加入',
        '欢迎使用AI量化投资平台，您的初始资金为100000元',
        0,
        '2026-01-11 08:00:00'
    ),
    (
        2,
        'PRICE',
        '股价提醒',
        '您关注的贵州茅台已突破1850元',
        0,
        '2026-01-28 10:30:00'
    ),
    (
        3,
        'PRICE',
        '股价提醒',
        '您关注的宁德时代已突破185元',
        0,
        '2026-01-28 14:00:00'
    ),
    (
        8,
        'TRADE',
        '买入成功',
        '您已成功买入贵州茅台50股',
        1,
        '2026-01-22 09:30:00'
    ),
    (
        10,
        'TRADE',
        '买入成功',
        '您已成功买入比亚迪300股',
        1,
        '2026-01-23 10:00:00'
    ),
    (
        15,
        'TRADE',
        '买入成功',
        '您已成功买入宁德时代500股',
        1,
        '2026-01-24 14:00:00'
    );