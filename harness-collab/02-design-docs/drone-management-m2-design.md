# 无人机管理 M2 设计说明

## 架构与边界
- Controller：`AuthController`、`DroneController`、`PageController`。
- Service：沿用现有 `DroneService` 及实现，不新增跨层依赖。
- View：Thymeleaf 模板 `login.html`、`drone-list.html`、`drone-form.html` 位于 `src/main/resources/templates/`，页面内通过 `fetch` 调用 REST API。

## 关键设计

### 1. 登录
- 登录页 `GET /login`，前端 `POST /api/auth/login`（`application/x-www-form-urlencoded`）。
- 当 `success=true` 时 `window.location.href='/drones'`。
- 登录失败时在页面内展示错误提示。

### 2. 无人机列表与表单页
- 列表页：`GET /drones`，加载 `GET /api/drones`（支持 `keyword`）；删除 `DELETE /api/drones/{id}`；「新增」跳转 `/drones/new`，「编辑」跳转 `/drones/{id}/edit`。
- 新增：`GET /drones/new` → `drone-form.html`（`droneId` 为空），提交 `POST /api/drones`，成功后回到 `/drones`。
- 编辑：`GET /drones/{id}/edit` → `drone-form.html`（服务端传入 `droneId`），加载 `GET /api/drones/{id}` 回填，提交 `PUT /api/drones/{id}`。
- 业务校验：`DroneCreateRequest` 载重 **≤ 500 kg**、续航 **≤ 720 分钟**；表单页脚本内常量与之一致。

### 3. 前端状态（表单页）
- `data-drone-id` 区分新增与编辑；编辑时编号只读；AI 策略、并发保存校验与后端 `AiAttributesEditMode` 对齐。

## 测试设计
- `@WebMvcTest(DroneController.class)` + `@Import(GlobalExceptionHandler.class)`，校验参数上限等业务约束。
- `@WebMvcTest(PageController.class)` 校验 `/login`、`/drones`、`/drones/new`、`/drones/{id}/edit` 返回的 Thymeleaf 视图名。
