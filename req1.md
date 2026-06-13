# 无人机信息管理系统需求说明（V1）

## 一、总体目标

构建一个基于 `Spring Boot 2.2.x` 的无人机信息管理系统，支持无人机信息的新增、查询、修改、删除（CRUD），并在录入时由 AI 自动生成无人机扩展属性。系统初期使用 `SQLite`，后续可无缝切换到 `MySQL`。

## 二、技术栈（按要求固化）

### 1. 系统环境

- Java EE 8
- Servlet 3.0
- Apache Maven 3

### 2. 主框架

- Spring Boot 2.2.x
- Spring Framework 5.2.x
- Apache Shiro 1.7

### 3. 持久层

- Apache MyBatis 3.5.x
- Hibernate Validation 6.0.x
- Alibaba Druid 1.2.x

### 4. 视图层

- Bootstrap 3.3.7
- Thymeleaf 3.0.x

### 5. 数据库

- SQLite（默认）
- MySQL（可切换）

## 三、核心业务需求

### 1. 无人机信息管理

- 新增无人机
- 条件查询/分页查询
- 编辑无人机
- 删除无人机（单条/批量可选）

### 2. AI 属性自动生成

- 在新增或编辑时，根据基础字段（型号、用途、载重、续航等）自动生成推荐属性
- 支持手动覆盖 AI 结果
- 保存 AI 生成来源、生成时间（用于审计）

## 四、数据库双引擎切换要求（重点）

采用 `Spring Profile` + 独立配置文件方案：

- `application-sqlite.yml`：SQLite 数据源配置（默认激活）
- `application-mysql.yml`：MySQL 数据源配置
- 启动参数切换：`--spring.profiles.active=sqlite/mysql`

补充要求：

- SQL 方言差异控制（建表、分页、时间函数）
- MyBatis XML 中避免写强方言 SQL，必要处做分库脚本
- 提供初始化脚本：
  - `schema-sqlite.sql` / `data-sqlite.sql`
  - `schema-mysql.sql` / `data-mysql.sql`

## 五、分层与包结构（接口/实现分包）

建议结构如下：

- `controller`：Web 控制层
- `service`：服务接口
- `service.impl`：服务实现
- `mapper`：MyBatis 接口
- `mapper.xml`：SQL 映射文件
- `entity`：实体对象
- `dto` / `vo`：请求与响应模型
- `interceptor`：拦截器专用包
- `config`：Shiro、MyBatis、数据源、拦截器配置
- `common`：统一返回、异常、工具类

## 六、拦截器要求

在 `interceptor` 包中至少提供：

- `RequestLogInterceptor`
  - 打印请求 URI、Method、IP、耗时、请求参数（敏感字段脱敏）

可扩展：

- `AuthInterceptor`（权限前置检查，可与 Shiro 配合）
- `IdempotentInterceptor`（可选，防重复提交）

并在 `WebMvcConfigurer` 中注册，设置拦截路径和排除路径（静态资源、登录页等）。

## 七、补充遗漏项（关键）

### 1. 权限与账号体系（Shiro）

- 至少包含：登录、退出、会话管理
- 角色建议：ADMIN（全权限）、OPERATOR（录入/编辑）、VIEWER（只读）
- URL 与按钮级权限控制（Thymeleaf + Shiro 标签）

### 2. 数据校验与异常处理

- 使用 Hibernate Validation 做字段校验（必填、长度、范围）
- 全局异常处理（`@ControllerAdvice`），统一错误码与错误信息

### 3. 日志与审计

- 操作日志：新增/修改/删除记录操作者、时间、变更内容摘要
- AI 生成日志：输入参数、返回结果、失败原因

### 4. 分页、排序、模糊查询

- 列表支持分页、按时间/型号排序、关键字搜索
- 防止全表扫描（后期 MySQL 索引设计）

### 5. 前端页面最小集合

- 登录页
- 无人机列表页（查询、分页、操作）
- 新增/编辑页（含 AI 生成按钮）
- 详情页（可选）

### 6. 安全基线

- 密码加密存储（BCrypt）
- 防 XSS/SQL 注入（参数校验 + MyBatis 预编译）
- CSRF 防护策略（按表单场景启用）

### 7. 测试与交付

- 单元测试：Service 层核心逻辑
- 集成测试：Controller + DB（至少 SQLite）
- 部署文档：环境变量、启动方式、数据库切换说明

## 八、建议的数据表（最小可用）

- `sys_user`：用户
- `sys_role`：角色
- `sys_user_role`：用户-角色关联
- `drone`：无人机主表（基础字段 + AI 属性 JSON + 状态）
- `operation_log`：操作日志
- `ai_generation_log`：AI 生成日志

## 九、里程碑建议（便于实施）

- M1：项目骨架、登录与权限、SQLite 跑通
- M2：无人机 CRUD + 校验 + 分页
- M3：AI 属性生成接入 + 日志审计
- M4：MySQL 切换验证 + 测试完善 + 文档交付