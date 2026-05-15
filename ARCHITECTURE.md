# 多平台热榜推送系统 — 架构图

```mermaid
graph TB
    subgraph User["👤 用户"]
        Browser["浏览器<br/>管理页面"]
        WeChat["微信<br/>接收推送"]
    end

    subgraph Frontend["🖥️ 前端 — Vue 3 + Vite + Element Plus"]
        App["App.vue"]
        Header["AppHeader"]
        List["CollectorList"]
        Card["CollectorCard"]
        TokenCfg["TokenConfig"]
        Log["LogPanel"]
    end

    subgraph Backend["⚙️ 后端 — Spring Boot :8080"]
        subgraph Controller["Controller 层"]
            ApiCtrl["ApiController<br/>REST API"]
        end

        subgraph Scheduler["调度层"]
            TaskMgr["TaskSchedulerManager<br/>ThreadPoolTaskScheduler<br/>动态注册/取消/触发"]
        end

        subgraph Collector["采集层"]
            Zhihu["ZhihuCollector<br/>知乎热榜 + 高赞回答"]
            Weibo["WeiboCollector<br/>微博热搜"]
            HN["HackerNewsCollector<br/>HN 热榜"]
            Twitter["TwitterCollector<br/>Twitter 趋势"]
        end

        subgraph Service["服务层"]
            MsgBuilder["MessageBuilder<br/>HTML 拼接"]
            PushSender["PushPlusSender<br/>RestClient → PushPlus API"]
            CfgService["ConfigService<br/>配置 JSON 读写"]
            Opencli["OpencliRunner<br/>ProcessBuilder 调用 CLI"]
        end
    end

    subgraph External["🌐 外部依赖"]
        OpencliCLI["opencli CLI<br/>Node.js 进程"]
        Chrome["Chrome/Chromium<br/>浏览器登录态"]
        PushPlus["PushPlus API<br/>pushplus.plus/send"]
    end

    subgraph Platform["📡 数据源"]
        ZhihuSite["知乎"]
        WeiboSite["微博"]
        HNSite["Hacker News"]
        TwitterSite["Twitter/X"]
    end

    %% 前端内部
    Browser --> App
    App --> Header
    App --> List
    List --> Card
    App --> TokenCfg
    App --> Log

    %% 前端 → 后端
    Browser -->|"fetch /api/*"| ApiCtrl

    %% Controller → 各层
    ApiCtrl --> TaskMgr
    ApiCtrl --> CfgService
    ApiCtrl --> Collector

    %% 调度层 → 采集层
    TaskMgr -->|"定时触发"| Zhihu
    TaskMgr -->|"定时触发"| Weibo
    TaskMgr -->|"定时触发"| HN
    TaskMgr -->|"定时触发"| Twitter

    %% 采集层 → CLI
    Zhihu --> Opencli
    Weibo --> Opencli
    HN --> Opencli
    Twitter --> Opencli

    %% CLI → 外部
    Opencli -->|"ProcessBuilder"| OpencliCLI
    OpencliCLI -->|"复用登录态"| Chrome
    OpencliCLI --> ZhihuSite
    OpencliCLI --> WeiboSite
    OpencliCLI --> HNSite
    OpencliCLI --> TwitterSite

    %% 采集 → 组装 → 推送
    Collector --> MsgBuilder
    MsgBuilder --> PushSender
    PushSender -->|"POST /send"| PushPlus
    PushPlus -->|"微信服务号"| WeChat

    %% 配置持久化
    CfgService -->|"读写"| ConfigFile["config.json"]

    style User fill:#e1f5fe
    style Frontend fill:#e8f5e9
    style Backend fill:#fff3e0
    style External fill:#f3e5f5
    style Platform fill:#fce4ec
```

## 请求流

```mermaid
sequenceDiagram
    actor User as 👤 用户
    participant Vue as Vue 前端
    participant API as ApiController
    participant Sched as TaskSchedulerManager
    participant Col as Collector
    participant CLI as OpencliRunner
    participant Plus as PushPlus API
    participant WX as 微信

    Note over User,WX: 场景1：用户手动触发推送

    User->>Vue: 点击「立即推送」
    Vue->>API: POST /api/collectors/zhihu/trigger
    API->>Sched: triggerNow("zhihu")
    Sched->>Col: collect()
    Col->>CLI: ProcessBuilder → opencli zhihu hot
    CLI-->>Col: JSON 热榜数据
    Col-->>Sched: List<HotItem>
    Sched->>Sched: MessageBuilder → HTML
    Sched->>Plus: POST /send {html}
    Plus->>WX: 微信服务号推送
    Plus-->>Sched: {code:200}
    Sched-->>API: 推送结果
    API-->>Vue: 200 OK
    Vue-->>User: ✅ 推送成功

    Note over User,WX: 场景2：用户切换开关

    User->>Vue: 点击 Switch 开关
    Vue->>API: PUT /api/collectors/zhihu {enabled:true}
    API->>Sched: 注册/取消定时任务
    Sched-->>API: OK
    API->>API: ConfigService 持久化到 config.json
    API-->>Vue: 200 OK
    Vue-->>User: 开关状态更新
```

## 部署拓扑

```mermaid
graph LR
    subgraph Server["🖥️ 用户服务器"]
        Java["Java 17<br/>java -jar meg-push.jar"]
        Node["Node.js<br/>opencli CLI"]
        Chrome["Chromium<br/>headless 登录态"]
        subgraph App["meg-push 服务"]
            Spring["Spring Boot :8080"]
            VueDist["Vue dist 静态文件"]
        end
    end

    Internet((Internet))
    WeChat["微信"]
    PushPlus["PushPlus"]
    Zhihu["知乎"]
    Weibo["微博"]
    HN["Hacker News"]
    Twitter["Twitter/X"]

    Java --> Spring
    Spring --> VueDist
    Spring -->|"ProcessBuilder"| Node
    Node -->|"CDP 协议"| Chrome
    Node --> Internet
    Chrome --> Internet
    Spring --> Internet
    Internet --> Zhihu
    Internet --> Weibo
    Internet --> HN
    Internet --> Twitter
    Internet --> PushPlus
    PushPlus --> WeChat
```

## 数据模型

```mermaid
classDiagram
    class CollectorConfig {
        +String name
        +String cron
        +boolean enabled
        +int limit
        +String lastPushTime
        +String lastPushStatus
    }

    class HotItem {
        +int rank
        +String title
        +String url
        +String heat
        +String summary
    }

    class AppConfig {
        +String pushplusToken
        +List~CollectorConfig~ collectors
    }

    class HotCollector {
        <<interface>>
        +getSourceName() String
        +collect() List~HotItem~
    }

    class ZhihuCollector {
        +collect() List~HotItem~
    }

    class WeiboCollector {
        +collect() List~HotItem~
    }

    class HackerNewsCollector {
        +collect() List~HotItem~
    }

    class TwitterCollector {
        +collect() List~HotItem~
    }

    AppConfig "1" --> "*" CollectorConfig
    HotCollector <|.. ZhihuCollector
    HotCollector <|.. WeiboCollector
    HotCollector <|.. HackerNewsCollector
    HotCollector <|.. TwitterCollector
    HotCollector ..> HotItem : 返回
```

## 模块职责

| 模块 | 职责 | 关键依赖 |
|------|------|----------|
| **Vue 前端** | 管理页面 UI，调用 REST API | Element Plus, axios |
| **ApiController** | REST API 端点，请求分发 | Spring Web |
| **TaskSchedulerManager** | 运行时动态调度，线程池管理 | ThreadPoolTaskScheduler |
| **Collectors** | 调用 opencli 拉取各平台数据 | OpencliRunner |
| **OpencliRunner** | 封装 ProcessBuilder，超时/错误处理 | java.lang.Process |
| **MessageBuilder** | 多条 HotItem 组装为 HTML 消息 | — |
| **PushPlusSender** | HTTP POST 到 PushPlus | RestClient |
| **ConfigService** | 配置 JSON 文件读写 | Jackson |



# 总结



## 数据模型

CollectorConfig：表示不同平台的配置信息。包含平台名称、cron表达式、推送条数、推送时间、推送是否成功。

Collector：调用opencli拉取数据，返回HotItem。
