# 工业热力脱碳数智化控制软件 V1.0

面向工厂蒸汽/高温热水供热系统的运行监视、优化调度、节能收益结算与设备运维一体化平台。本项目为软件著作权登记配套工程，需求基线来自 `docs/requirements/软件设计文档.md`，界面基线来自 `docs/requirements/screenshots/` 下的 14 张原型图。

## 目录结构

```
.
├── backend/                 # Spring Boot 后端服务
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/lvbosen/thermal/
│       │   ├── common/      # 统一响应、异常、安全、配置、工具
│       │   └── module/      # 按业务模块组织的 controller/service/mapper/entity
│       └── resources/application.yml
├── frontend/                # Vue 3 + TypeScript 前端工程
│   ├── package.json
│   ├── vite.config.ts
│   └── src/
│       ├── api/             # 接口封装与 Axios 拦截器
│       ├── components/      # 公共组件（品牌、分页条、表单弹窗、错误面板等）
│       ├── composables/     # 组合式函数（分页取数、退出登录等）
│       ├── config/          # 应用常量
│       ├── layouts/         # 顶部导航壳与页头组件
│       ├── router/          # 路由定义（导航来源）与守卫
│       ├── stores/          # Pinia 状态（用户、应用、告警）
│       ├── styles/          # 设计令牌与全局样式
│       ├── types/           # 接口与领域类型
│       ├── utils/           # 令牌存取、实时通道客户端等工具
│       └── views/           # 页面
├── db/
│   ├── schema.sql           # 39 张表 DDL
│   └── data.sql             # 角色、权限、演示账号、通用参数与电价种子
├── docs/
│   ├── adr/                 # 架构决策记录
│   ├── agents/              # 工程技能配置
│   ├── requirements/        # 甲方设计文档与原型图
│   └── specs/               # 实施规格
├── GLOSSARY.md              # 领域术语与文档冲突裁决
└── README.md
```

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 前端 | Vue 3.4、TypeScript 5.6、Vite 5、Element Plus 2.8、Pinia、Vue Router、Axios、ECharts、Three.js、dayjs |
| 后端 | JDK 17、Spring Boot 3.2.5、Spring Security 6、MyBatis-Plus 3.5.7、JJWT 0.12.5、springdoc 2.5.0、EasyExcel 3.3.4、JavaMail |
| 数据库 | MySQL 8.0（单库 `thermal_decarbon`，utf8mb4） |

## 快速启动

### 1. 初始化数据库

```bash
mysql -uroot -p < db/schema.sql
mysql -uroot -p < db/data.sql
```

数据库连接与端口集中在 `backend/src/main/resources/application.yml`，默认 `localhost:3306/thermal_decarbon`，账号 `root/root`。可通过环境变量 `DB_USERNAME`、`DB_PASSWORD` 覆盖。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认端口 `8080`，接口前缀 `/api/v1`，OpenAPI 文档位于 `http://localhost:8080/swagger-ui.html`。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认端口 `5173`，`/api` 与 `/ws` 由 Vite 代理至 `http://localhost:8080`。

## 演示账号

| 账号 | 口令 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `123456` | 系统管理员 | 全部菜单与操作权限 |
| `zhizhang` | `123456` | 运行值长 | 运行、调度、告警与工单处置 |
| `yunwei` | `123456` | 运维工程师 | 告警、工单与设备健康 |
| `guest` | `123456` | 访客 | 只读查看运行与能效数据 |

口令在库内以 BCrypt（cost=10）散列保存。演示账号仅用于软著审查与本地演示，生产部署必须删除或修改口令。

## 已实现接口（第一至四批）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/v1/auth/login` | 登录，返回令牌、有效期、用户信息与权限码 |
| POST | `/api/v1/auth/logout` | 注销令牌，加入 jti 黑名单 |
| GET | `/api/v1/auth/info` | 获取当前用户信息与权限码 |
| GET | `/api/v1/alarm/unprocessed-count` | 顶部铃铛的未处理告警数，无数据返回 `0` |
| GET | `/api/v1/config/electricity-price` | 按月分页查询电价版本，含生效日期、五段电价与更新时间 |
| POST | `/api/v1/config/electricity-price` | 新增电价版本，同月可多版本，生效日期唯一 |
| PUT | `/api/v1/config/electricity-price/{id}` | 编辑电价版本，月份与生效日期不可变更，被引用时拒绝 |
| DELETE | `/api/v1/config/electricity-price/{id}` | 删除电价版本，被结算或调度引用时拒绝 |
| GET | `/api/v1/config/boiler-period` | 查询电锅炉运行时段，按配置顺序返回 |
| POST | `/api/v1/config/boiler-period` | 整份替换保存电锅炉运行时段，校验起止时间与重叠 |
| GET | `/api/v1/health` | 健康检查，无需认证 |
| WS | `/ws/realtime?token=...` | 实时通道，每 5 秒推送运行模式状态 |

统一响应结构为 `{ code, message, data }`，`code = 0` 表示成功，`data` 始终输出（无数据时为 `null`）；分页体为 `{ pageNum, pageSize, total, records }`。认证失败、账号停用、令牌过期分别返回 `40104`、`40105`、`40103`。

`/api/v1/health` 为部署探活补充接口，不在设计文档 §6 的认证分组内；`/api/v1/alarm/unprocessed-count` 是铃铛展示的补充接口，不在 §6 报警分组内，且仅持有 `ops:alarm` 权限的账号可访问。实时通道消息形如：

```json
{
  "type": "MODE_STATE",
  "timestamp": "2026-11-30 10:00:00",
  "data": {
    "runMode": "AUTO",
    "runModeLabel": "自动模式",
    "adjustMode": "ECONOMY",
    "adjustModeLabel": "经济模式"
  }
}
```

## 实现说明与偏差

1. **持久化单库化**：设计文档写明 MySQL + 时序数据库 + Redis + MinIO，本项目按 ADR-0001 收敛为 MySQL 单库；实时值缓存后续用进程内缓存替代，附件与报表使用本地目录。
2. **3D 组态简化**：按 ADR-0002 使用 Three.js 正交等距场景 + 基础几何体，不做原型图级建模，视觉保真度低于原型图。
3. **登出黑名单为进程内存储**：重启后黑名单清空，仍在有效期内的旧令牌会重新可用；且仅适用于单实例部署，多实例需改为共享存储。这是无状态 JWT 的单机简化取舍。客户端注销请求失败时只清理本地令牌，服务端旧令牌在有效期内仍可用。
4. **未做运行验证**：按项目规则，本仓库不安装依赖、不建库、不启动、不做联调；依赖版本组合未经过构建验证。
5. **设计文档冻结**：不修改甲方《软件设计文档》，实现与文档的偏差记录在本节与 ADR 中；文档与原型图的冲突裁决见 `GLOSSARY.md`。
6. **表结构先行**：39 张表在本批一次性落地，但非认证表尚无实体、Mapper 与接口，由后续功能票逐张接线。这样可以避免每票重复改 DDL。
7. **Swagger/OpenAPI 公开**：开发环境放行 `/v3/api-docs/**` 与 `/swagger-ui/**`，方便静态审查；生产部署应通过网关或配置关闭。
8. **JWT 默认密钥**：`application.yml` 中的默认值仅供本地演示，生产必须通过 `JWT_SECRET` 覆盖为随机强密钥。
9. **导航壳与页面骨架**：`/` 重定向至运行总览 `/overview`；14 个业务页面已接入路由、菜单与权限校验，尚未实现业务内容的页面以统一占位卡呈现，由后续功能票逐页替换。
10. **业务种子分批**：`db/data.sql` 当前覆盖角色、权限、演示账号、通用参数、2026-08 至 2026-11 的分时电价（2026-10 含两个版本，对应原型图同月两行）与电锅炉运行时段（13:50-22:00 停运、22:00-13:50 运行，与原型一致）；设备、测点、告警、工单、健康、订阅等种子由对应功能票追加。
11. **实时通道令牌经查询参数传递**：浏览器无法为 WebSocket 设置 `Authorization` 头，握手时通过 `?token=` 传递 JWT，由握手拦截器校验签名、有效期与登出黑名单；过滤器链放行 `/ws/**`。登出后服务端在下一次广播（不超过 5 秒）按 jti 黑名单断开该令牌建立的连接。该方式会把令牌写入代理访问日志，握手来源默认放开，生产应收紧来源白名单并考虑改用短期握手票据。
12. **运行模式与调节模式为进程内状态**：控制权属于实时状态而非业务单据，单机部署下保存在内存中；模式切换接口在运行总览票实现，本批只提供只读快照推送。顶部只显示实时连接状态，模式详情放在悬停提示中，避免与运行总览的状态与模式切换区重复。
13. **告警计数为窄接口**：本批只实现 `ops_alarm` 的未处理计数，供铃铛展示；未处理指状态为 `UNHANDLED` 且未被抑制，处理中（`PROCESSING`）不计入。该接口不在设计文档 §6 的报警分组内，仅 `ops:alarm` 权限可读，铃铛按 60 秒轮询，0 条时隐藏数字徽标并提示暂无告警；告警记录票接入实时推送后替换轮询。
14. **菜单由路由定义派生**：`router/pages.ts` 同时登记 14 页路由与导航模块元数据，`AppNav` 按权限码过滤生成菜单，不再单独维护菜单清单。规格原文写 `meta.roles` 控制可达性，本实现改用 `meta.permission` 并与 `sys_permission` 的菜单权限点一一对应，粒度更细。
15. **实时通道未实现轮询兜底**：规格提到断线后回退轮询；本批仅实现指数退避重连与 20 秒假死检测，断线期间保留最后一次模式状态并显示"实时已断开"，重连后自动恢复。令牌失效时通道会持续按上限间隔重连，直至任一 HTTP 请求触发重新登录。模式状态的 HTTP 轮询接口是否补充，由运行总览票按模式切换需要评估。
16. **电价档案按版本管理**：同一月份允许多个版本，以 `effective_date` 区分，`(price_month, effective_date)` 唯一；列表按生效日期倒序展示并增加“生效日期”列（原型图未单列，但同月多版本必须可区分）。新增不覆盖旧版本，编辑只允许改五段电价，所属月份与生效日期不可变更；计算侧取生效日期不晚于当日的最近一版。删除采用物理删除：若用逻辑删除，唯一键会占用该月份与生效日期组合，导致无法重新建档；仅未被结算或调度引用时允许删除。
17. **电价维护留痕**：新增、编辑、删除均写入 `sys_operation_log`（操作人、IP、HTTP 方法、请求路径与参数摘要，删除时记录被删版本的完整价格）；日志写入失败只记录错误日志，不阻断业务。查询权限 `strategy:price` 与维护权限 `strategy:price:edit` 分离，运行值长可查看但不可维护。列表按原型只展示更新时间，更新人保留在 `update_by` 与操作日志中。
18. **电价引用校验为保守口径**：删除与编辑前查询 `biz_settlement`（含试算单与草稿单）与 `biz_dispatch_strategy`（含未下发与已取消策略），只要该月份存在记录即视为引用并拒绝。这两张表分别在结算票与调度票落地后才有数据，当前尚未产生引用记录。
19. **电锅炉运行时段按整份快照保存**：页面以“时段行 + 是否运行”表达电锅炉可用约束，保存时整份替换 `cfg_boiler_period`——事务内先把旧快照逻辑删除，再按展示顺序写入新行（`sort_no` 从 1 递增），查询按 `sort_no` 回显，因此重新进入页面与保存内容一致；历史快照保留在库内，每次保存的新内容写入 `sys_operation_log`。时段按半开区间 `[开始, 结束)` 校验：开始晚于结束视为跨零点（原型即 22:00-13:50），首尾相接不算重叠，开始与结束相同视为非法，且至少保留一条时段；冲突时错误信息指出具体行号。查询权限 `strategy:boiler` 与维护权限 `strategy:boiler:edit` 分离。`BoilerPeriodService.listEffective()` 不设缓存，优化调度每次生成策略时直接读取，保存事务提交后即可拿到最新生效版本。本票不强制时段覆盖全天，未覆盖时刻按禁运处理（保守口径），具体在优化调度票落地。

## 静态自检清单

- 页面字段 ↔ 接口字段 ↔ 表字段三方对齐；
- 领域枚举与 `GLOSSARY.md` 的裁决一致（工单状态与来源、告警用词、GH 区口径）；角色码、告警状态、时段档位以 `db/data.sql` 与代码枚举为准；
- 路由可达性与角色过滤；
- 后端分层依赖方向（Controller → Service → Mapper，Entity 不出现在接口出入参）；
- 前端 `vue-tsc --noEmit`、后端 `mvn -q -DskipTests compile`（需在具备依赖的环境中执行）。

## 交付进度

- [x] 01 全栈骨架与登录鉴权（issue #2）
- [x] 02 导航壳、角色菜单与实时通道（issue #3）
- [x] 03 电价配置（issue #4）
- [x] 04 电锅炉运行时段配置（issue #5）
- [ ] 05 分时能耗
- [ ] 06 能耗数据
- [ ] 07 运行数据
- [ ] 08 运行总览
- [ ] 09 3D 组态场景
- [ ] 10 优化调度
- [ ] 11 调度策略下发与 T+1 回看
- [ ] 12 对账查询
- [ ] 13 对账结算
- [ ] 14 告警记录
- [ ] 15 维保工单
- [ ] 16 工单流转与附件
- [ ] 17 设备健康
- [ ] 18 能效碳排
- [ ] 19 报表订阅
- [ ] 20 软著材料
