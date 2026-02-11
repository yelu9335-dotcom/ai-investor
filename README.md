# 🤖 AI Investor - 智能量化投资助手

> 🚀 **基于 Spring AI Alibaba + RAG + Agent 的智能量化交易平台**
>
> 一个集成了 **实时行情**、**高并发交易**、**AI 投资顾问** 的全栈金融模拟系统。
>
> **测试账号**：`admin` / `111111` （拥有最高管理权限）

---

## 🌟 项目亮点 (Highlights)

本项目不仅是一个 CRUD 系统，更是 **AI + 金融** 场景的深度实践。核心技术点包括：

### 1. 🧠 AI Agent 智能体与自定义记忆策略

- **Agent 工具调用 (Function Calling)**：AI 不再只会聊天，它能**反向调用后端接口**。
  - 用户说：“帮我买 100 股贵州茅台” → AI 自动解析并调用 `buyStock` 接口下单。
- **自定义 ChatMemory 持久化**：弃用框架默认的内存记忆模式，**手写 `ChatMemory` 接口实现**。
  - 将会话记忆持久化至 MySQL，并引入**滑动上下文窗口算法**（通过 `limit 20` 动态截取），解决了生产环境下服务重启导致记忆丢失及长对话 Token 溢出的痛点。
- **SSE 流式响应**：跨越 Nginx 反向代理层，实现了打字机效果的流式输出，极致的交互体验。

### 2. 📚 深度定制 RAG 检索增强架构

- **手写双写同步策略**：针对 Spring AI 向量库，实现了 **MySQL + Redis Vector** 的双写一致性架构。
  - 并非简单的 API 调用，而是在业务层控制文档切片、元数据（Metadata）注入与索引刷新，确保了检索结果的实时性。
- **自定义向量匹配**：基于 Redis 向量数据库，实现了针对金融领域知识的精确召回，有效降低了大模型的“幻觉”现象。

### 3. ⚡ 高并发交易架构

- **Redisson 分布式锁**：在扣减余额和库存时，精确控制并发冲突，**严防超卖**。
- **Sentinel 流量哨兵**：针对 `buy`/`sell` 核心交易接口配置限流熔断规则，防止瞬时流量压垮系统。
- **RabbitMQ 异步解耦**：交易成功后，通过 MQ 异步发送通知（短信/站内信），将核心链路响应时间压缩至极致。

### 4. 📈 实时行情系统

- **WebSocket 推送**：告别传统的轮询（Polling），服务端主动向前端推送毫秒级股价变动。
- **Redis 缓存加速**：热点股票行情走 Redis 缓存，大幅减轻 MySQL 压力。

---

## 🛠️ 技术栈 (Tech Stack)

### 后端 (Backend)

| 技术组件 | 说明 | 亮点/备注 |
| :--- | :--- | :--- |
| **Spring Boot 3.2.5** | 核心框架 | 拥抱 Java 17+ 新特性 |
| **Spring AI Alibaba** | AI 框架 | 接入通义千问大模型，实现 Agent 能力 |
| **MyBatis-Plus** | ORM 框架 | 高效数据访问，Lambda 链式调用 |
| **Redis + Redisson** | 缓存/分布式锁 | 解决高并发数据一致性问题 |
| **RabbitMQ** | 消息队列 | 交易削峰填谷，异步解耦 |
| **Sentinel** | 熔断限流 | 阿里开源的流量卫兵 |
| **WebSocket** | 实时通信 | 股价实时推送，低延迟 |
| **Knife4j** | 接口文档 | 增强版 Swagger，调试界面更友好 |

### 前端 (Frontend)

| 技术组件 | 说明 |
| :--- | :--- |
| **Vue 3** | 组合式 API (Composition API) |
| **Vite** | 极速构建工具 |
| **TailwindCSS** | 原子化 CSS 框架，极速构建 UI |
| **ECharts** | 专业的 K 线图与数据可视化 |

### 部署与运维 (DevOps)

- **Docker Compose**：一键编排 MySQL, Redis, RabbitMQ, Nginx 等 6 个容器。
- **Nginx**：反向代理，解决跨域问题，配置 SSE 流式响应穿透。

---

## 📸 系统截图

（此处建议贴几张图：不仅有 K 线图，还要有 AI 对话帮下单的截图，这才是最大的卖点！）

---

## 🚀 快速启动

1. **Clone 项目**

    ```bash
    git clone https://github.com/your-repo/ai-investor.git
    ```

2. **启动中间件 (Docker)**

    ```bash
    docker-compose up -d
    ```

    *等待 MySQL, Redis, RabbitMQ 启动完毕。*

3. **启动后端**
    - 修改 `application.yml` 中的数据库密码和阿里云 Key。
    - 运行 `AiInvestorApplication.java`。

4. **启动前端**

    ```bash
    cd ai-investor-web
    npm install
    npm run dev
    ```

---

## 💬 开发者说

这是一个适合 **金融科技 (FinTech)** 方向求职的实战项目。它抛弃了陈旧的 JSP/Servlet 技术栈，直接采用了当下最火的 **AI Agent** 和 **高并发微服务组件**。

希望这个项目能帮助你理解：

- 如何让 AI 真正“落地”到业务系统中（不仅仅是聊天）。
- 如何处理真实的资金交易并发问题。
- 如何设计一个现代化的前后端分离架构。
