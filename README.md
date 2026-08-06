# RuoYi-Feat

> 基于 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) v3.9.2（master 分支：`Spring Boot 4 + Vue 2`）的本地副本 [demo/ruoyi-vue](../ruoyi-vue) 平移改造，将后端从 Spring Boot 生态替换为 [smartboot/feat](https://gitee.com/smartboot/feat) 2.2.0，前端保持 RuoYi-Vue 官方 Vue 2 前端零改动。

- **前端**：完整复用 RuoYi-Vue v3.9.2 官方前端（Vue 2.6.12 + Element UI 2.15.14），**未做任何改动**，后端仅对齐 REST 契约。
- **后端**：使用 `smartboot/feat`（轻量 AOT、非 Servlet、零反射的国产 Java Web 框架）重写，对外暴露与 RuoYi-Vue 一致的接口行为。
- **数据库**：默认 MySQL 8.x（沿用 RuoYi 原版 `ry_*` 表 + Quartz 表），可选切换 H2 嵌入式（零外部依赖）。
- **目标**：在 **无 Spring 生态** 的 AOT 框架上平移落地 RuoYi-Vue 的 18 项内置功能与主要横切能力，验证功能与契约可对等。

---

## 1. 起源与改造说明

| 维度 | 起源 `demo/ruoyi-vue`（RuoYi-Vue v3.9.2 master） | 本工程 `demo/ruoyi-feat` |
| --- | --- | --- |
| 后端框架 | Spring Boot 4.0.6 + Spring MVC + Spring Security | **smartboot/feat 2.2.0**（AOT，非 Servlet） |
| 鉴权 | Spring Security + 自研 Token | Sa-Token Core（无 Spring 依赖） |
| 数据源 | Druid（动态数据源） | MyBatis `PooledDataSource`（AOT 编译期固化） |
| 横切 | Spring AOP 自动织入 | `@Interceptors` 注解逐方法声明 |
| 启动 | Spring Boot 打包 / Tomcat | Feat 内嵌 HTTP Server |
| 前端 | Vue 2.6.12 + Element UI 2.15.14 | **同左，不动** |
| 数据库 | MySQL 8.x（`ry_*` + `QRTZ_*`） | MySQL 8.x（默认，沿用 ry schema）/ H2 嵌入式（可选） |
| 版本号 | 3.9.2 | 3.9.2（保持与上游对齐） |

> 上游 RuoYi-Vue 同时维护 Spring Boot 2.x / 3.x / 4.x 三条分支；本工程改造的源是 master（4.x + JDK 17）。

---

## 2. 平移功能清单（与上游 18 项对齐）

> ✅ 已平移 / ⚠️ 部分平移 / ⛔ 已裁剪

| # | 上游功能 | 本工程 | 说明 |
| --- | --- | --- | --- |
| 1 | 用户管理 | ✅ | 用户 CRUD + 密码策略（BCrypt + 锁定）+ IP 黑名单 |
| 2 | 部门管理 | ✅ | 树结构 + 数据权限 |
| 3 | 岗位管理 | ✅ | 岗位 CRUD |
| 4 | 菜单管理 | ✅ | 菜单 / 路由 / 按钮权限标识 |
| 5 | 角色管理 | ✅ | 角色 + 菜单权限 + 数据范围划分 |
| 6 | 字典管理 | ✅ | 字典类型 / 字典数据 |
| 7 | 参数管理 | ✅ | 系统参数动态配置 |
| 8 | 通知公告 | ✅ | 公告发布 / 已读 |
| 9 | 操作日志 | ✅ | 正常 / 异常日志查询（`LogAspect` → `LogInterceptor`） |
| 10 | 登录日志 | ✅ | 登录 / 登录异常查询 |
| 11 | 在线用户 | ✅ | 活跃会话监控（基于 Sa-Token session） |
| 12 | 定时任务 | ✅ | Quartz 任务 + 执行日志（`ry_quartz` + `QRTZ_*`） |
| 13 | 代码生成 | ⛔ | 裁剪（不实现 Velocity 模板 / `gen_table` / `GenController`） |
| 14 | 系统接口 | ⛔ | 裁剪（不引入 OpenAPI / Swagger） |
| 15 | 服务监控 | ✅ | CPU / 内存 / 磁盘 / 堆栈（oshi-core） |
| 16 | 缓存监控 | ✅ | 字典 / 用户缓存查询与命中统计 |
| 17 | 在线构建器 | ⛔ | 裁剪（拖拽表单生成 HTML） |
| 18 | 连接池监视 | ⛔ | 裁剪（Druid 监控页不可用 — 数据源已切换为 `PooledDataSource`） |

**平移合计**：14 项 ✅ + 4 项 ⛔，对应 14/18 ≈ 78%。

### 2.1 补充的横切能力（上游以 AOP 形式提供）

| 上游切面 | 本工程平移方式 | 状态 |
| --- | --- | --- |
| `DataScopeAspect`（数据权限） | `@DataScope` + Feat 拦截器 | ✅ |
| `RateLimiterAspect`（限流） | `@RateLimiter` + Feat 拦截器 | ✅ |
| `LogAspect`（操作日志） | `@Log` + Feat 拦截器 | ✅ |
| `RepeatSubmitInterceptor`（防重复提交） | Feat 拦截器 | ✅ |
| XSS 过滤 | XSS 工具类 + Feat 全局过滤器 | ✅ |
| 演示模式 | 演示开关 + 拦截器 | ✅ |
| 注册 | 开放注册端点 | ✅ |
| 验证码 | easy-captcha（替代上游 kaptcha） | ✅ |

---

## 3. 技术栈

### 3.1 后端 `backend/`

| 类别 | 选型 | 版本 |
| --- | --- | --- |
| 语言 | Java | 17 |
| Web 框架 | `tech.smartboot.feat:feat-cloud` | 2.2.0 |
| AOT 处理器 | `feat-cloud-starter`（provided） | 2.2.0 |
| 持久化 | MyBatis + `PooledDataSource` | 3.5.16 |
| 分页 | PageHelper（无 Spring 启动器） | 6.1.0 |
| 鉴权 | Sa-Token Core | 1.39.0 |
| JSON | fastjson2 | 2.0.64 |
| 校验 | Hibernate Validator + Jakarta EL | 7.0.5 / 4.0.2 |
| 工具 | Hutool | 5.8.46 |
| 验证码 | easy-captcha（替代 kaptcha） | 1.6.2 |
| 监控 | oshi-core | 7.3.0 |
| 调度 | Quartz | 2.3.2 |
| Excel | Apache POI | 5.2.5 |
| MySQL 驱动 | mysql-connector-j | 8.4.0 |
| H2 嵌入式数据库 | h2（开箱即用默认） | 2.2.224 |
| Redis 客户端 | redisun（缓存 Redis 模式可选） | 1.4.0 |

### 3.2 前端 `frontend/`

与 RuoYi-Vue v3.9.2 完全一致，核心依赖：

- Vue 2.6.12 / Vue Router 3.4.9 / Vuex 3.6.0
- Element UI 2.15.14
- axios 0.30.3
- ECharts 5.4.0 / Quill 2.0.2 / vuedraggable 等

### 3.3 数据库 `sql/`

| 文件 | 用途 |
| --- | --- |
| `ry_20260417.sql` | RuoYi 主库 schema + 基础数据（用户、角色、菜单、字典、参数、岗位、部门等） |
| `quartz.sql` | Quartz 调度所需 11 张表（QRTZ_*） |

---

## 4. 目录结构

```
demo/ruoyi-feat/
├── README.md                      # 本文件
├── backend/                       # feat 后端工程
│   ├── pom.xml                    # Maven 配置（Java 17、feat 2.2.0）
│   └── src/                       # 业务代码（按 com.ruoyi.* 分包）
├── frontend/                      # RuoYi-Vue 前端（Vue 2 + Element UI，未改动）
│   ├── package.json
│   └── src/
├── sql/                           # 数据库脚本
│   ├── ry_20260417.sql
│   └── quartz.sql
└── docs/
    └── ruoyi-feat-backend-plan.md # 后端实现计划（详细任务拆分 + 阶段路线图）
```

> 与 `demo/ruoyi-vue`（多模块 Maven：`ruoyi-admin` / `ruoyi-common` / `ruoyi-framework` / `ruoyi-system` / `ruoyi-quartz` / `ruoyi-generator`）的对照：本工程为单模块聚合结构，Feat 不需要 Spring 的分包隔离。

---

## 5. 快速开始

### 5.0 快速开始（MySQL + 内存缓存）

默认配置使用 MySQL + 内存缓存。先初始化数据库：

```bash
mysql -u root -p
CREATE DATABASE ry DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE ry;
SOURCE sql/ry_20260417.sql;
SOURCE sql/quartz.sql;
```

然后编译启动：

```bash
cd backend
mvn clean package -DskipTests        # Maven 可跑在 JDK 8（Toolchains 自动用 JDK 17 编译）
java -jar target/ruoyi-feat-backend-3.9.2.jar   # 运行需 JDK 17+
```

- **数据库**：MySQL（`mybatis/mybatis-config.xml`），按其中的连接信息调整本机地址/密码。
- **缓存**：进程内 ConcurrentHashMap（`ruoyi.cache.mode: memory`，字典、配置、验证码、限流、Sa-Token 会话等全部内存）。
- 默认管理员：`admin / admin123`。

### 5.1 切换到 H2（可选，零外部依赖）

无需安装 MySQL，修改 `backend/src/main/resources/feat.yaml`：

```yaml
feat:
  mybatis:
    path: mybatis/mybatis-config-h2.xml   # 切换为 H2 数据源
```

- H2 文件模式，数据持久化到 `backend/data/ruoyi.mv.db`，重启不丢失。
- 首次启动自动执行 `sql/ry_20260417.sql` 建表 + 初始数据；后续启动检测到表已存在则跳过。

### 5.2 切换缓存到 Redis（可选）

修改 `backend/src/main/resources/feat.yaml`：
```yaml
ruoyi:
  cache:
    mode: redis        # 默认 memory，多实例共享时切 redis
feat:
  redis:
    address: 127.0.0.1:6379
    password: ""
    database: 0
```

> Redis 模式下对象经 fastjson2 序列化（WriteClassName/SupportAutoType 还原类型）。
> `keys()` 使用本地 key 注册表，单实例完整可用；多实例仅匹配本机写入的 key。
> Redisun 1.4.0 连接建立时不发送 AUTH，需连接无密码 Redis 或使用兼容版本。

### 5.3 JDK 版本说明（Maven Toolchains）

项目编译需要 JDK 17，但 Maven 本身可运行在 JDK 8 上：

1. 创建 `~/.m2/toolchains.xml`（一次性配置）：
   ```xml
   <toolchains>
     <toolchain>
       <type>jdk</type>
       <provides><version>17</version></provides>
       <configuration><jdkHome>/path/to/jdk-17</jdkHome></configuration>
     </toolchain>
   </toolchains>
   ```
2. 直接 `mvn compile` 即可，Toolchains 自动 fork 到 JDK 17 编译，无需手动切 `JAVA_HOME`。

### 5.4 启动前端

```bash
cd frontend
npm install
npm run dev    # 开发环境代理到后端 8080
```

访问前端提示端口，使用 `admin / admin123` 登录。

---

## 6. 与上游 RuoYi-Vue 的契约约定

为使前端零改动、后端可替换，REST 契约遵循：

1. **路径与动词一致**：维持 `/{module}/{business}` 形式与 HTTP Method 习惯。
2. **统一响应体**：`{ code: 200, msg: "操作成功", data: ... }`。
3. **分页响应**：`{ rows: [...], total: N }`（与 Element UI `el-pagination` 直接对接）。
4. **鉴权头**：`Authorization: Bearer <token>`（与 RuoYi-Vue 前端默认行为一致）。
5. **权限注解语义**：`@PreAuthorize` / `@RequiresPermissions` 在 Feat 侧以 Sa-Token 注解替代，但行为对齐 `@ss.hasPermi(...)` 之类。

---

## 7. 已知限制与差异

- **Druid 监控页不可用**：Feat AOT 场景下数据源锁定为 MyBatis `PooledDataSource`，未引入 Druid。
- **横切非全自动**：方法级横切需通过 `@Interceptors` 显式声明，不具备 Spring AOP 的隐式织入。
- **数据源不可热切换**：数据源在启动时由 `feat.yaml` 的 `mybatis.path` 固化（`mybatis-config-h2.xml` / `mybatis-config.xml` 二选一），不支持运行时覆盖。
- **AOT 启动期较慢**：首次构建注解索引会拉长启动；增量改动可显著缩短。
- **裁剪项**：代码生成、系统接口（Swagger）、在线构建器、连接池监视 — 这 4 项暂不实现，需要时可按原版对照补齐。

---

## 8. 参考资料

- 上游项目：[RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue)（v3.9.2 / master = Spring Boot 4）
- 本地源副本：[demo/ruoyi-vue](../ruoyi-vue)
- 目标框架：[smartboot/feat](https://gitee.com/smartboot/feat)（v2.2.0）
- 实现计划：[docs/ruoyi-feat-backend-plan.md](docs/ruoyi-feat-backend-plan.md)
- 关联仓库（feat 上游 fork）：<https://gitee.com/xcmrfc-thanos/feat>

---

## 9. 许可证

本 Demo 工程仅供学习与方案验证；前端代码版权归原 RuoYi-Vue 项目及其作者所有（MIT）。后端部分遵循本仓库约定。
