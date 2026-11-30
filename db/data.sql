-- =====================================================================
-- 工业热力脱碳数智化控制软件 V1.0
-- 初始化数据：角色、权限点、演示账号与通用参数
--
-- 说明：
--   1. 依赖 schema.sql 已执行，且仅在空库初始化时使用。
--   2. 演示账号统一口令为 123456，库内保存 BCrypt 散列。
--   3. 菜单与按钮权限码是前端路由过滤与服务端接口鉴权的共同依据。
--   4. 本文件当前覆盖认证、通用参数、分时电价与电锅炉运行时段；设备、测点、
--      告警、工单、健康、订阅等业务种子由对应功能票追加。
-- =====================================================================

SET NAMES utf8mb4;
USE thermal_decarbon;

-- ---------------------------------------------------------------------
-- 角色
-- ---------------------------------------------------------------------
INSERT INTO sys_role (id, role_code, role_name, description, sort_no, status, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 'ADMIN', '系统管理员', '拥有全部菜单与操作权限', 1, 1, 0, NOW(), 0, NOW(), 0),
       (2, 'DUTY_LEADER', '运行值长', '负责运行监视、调度下发与告警工单处置', 2, 1, 0, NOW(), 0, NOW(), 0),
       (3, 'OPS_ENGINEER', '运维工程师', '负责告警处置、维保工单与设备健康管理', 3, 1, 0, NOW(), 0, NOW(), 0),
       (4, 'GUEST', '访客', '只读查看运行与能效数据', 4, 1, 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 权限点：18 个菜单 + 13 个按钮
-- ---------------------------------------------------------------------
INSERT INTO sys_permission (id, parent_id, permission_code, permission_name, permission_type, route_path, component, icon, sort_no, status, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 0, 'monitor:view', '运行总览', 'MENU', '/overview', NULL, 'Odometer', 1, 1, 0, NOW(), 0, NOW(), 0),
       (2, 0, 'settlement:view', '账单结算', 'MENU', '/settlement', NULL, 'Tickets', 2, 1, 0, NOW(), 0, NOW(), 0),
       (3, 2, 'settlement:query', '对账查询', 'MENU', '/settlement/query', NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (4, 2, 'settlement:settle', '对账结算', 'MENU', '/settlement/settle', NULL, NULL, 2, 1, 0, NOW(), 0, NOW(), 0),
       (5, 0, 'analysis:view', '数据分析', 'MENU', '/analysis', NULL, 'DataLine', 3, 1, 0, NOW(), 0, NOW(), 0),
       (6, 5, 'analysis:sharing', '分时能耗', 'MENU', '/analysis/sharing', NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (7, 5, 'analysis:energy', '能耗数据', 'MENU', '/analysis/energy', NULL, NULL, 2, 1, 0, NOW(), 0, NOW(), 0),
       (8, 5, 'analysis:run', '运行数据', 'MENU', '/analysis/run', NULL, NULL, 3, 1, 0, NOW(), 0, NOW(), 0),
       (9, 0, 'strategy:view', '运行策略配置', 'MENU', '/strategy', NULL, 'SetUp', 4, 1, 0, NOW(), 0, NOW(), 0),
       (10, 9, 'strategy:dispatch', '优化调度', 'MENU', '/strategy/dispatch', NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (11, 9, 'strategy:price', '电价配置', 'MENU', '/strategy/price', NULL, NULL, 2, 1, 0, NOW(), 0, NOW(), 0),
       (12, 9, 'strategy:boiler', '电锅炉运行配置', 'MENU', '/strategy/boiler', NULL, NULL, 3, 1, 0, NOW(), 0, NOW(), 0),
       (13, 0, 'ops:view', '设备运维', 'MENU', '/ops', NULL, 'Tools', 5, 1, 0, NOW(), 0, NOW(), 0),
       (14, 13, 'ops:alarm', '告警记录', 'MENU', '/ops/alarm', NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (15, 13, 'ops:workorder', '维保工单', 'MENU', '/ops/workorder', NULL, NULL, 2, 1, 0, NOW(), 0, NOW(), 0),
       (16, 13, 'ops:health', '设备健康', 'MENU', '/ops/health', NULL, NULL, 3, 1, 0, NOW(), 0, NOW(), 0),
       (17, 0, 'carbon:view', '能效碳排', 'MENU', '/carbon', NULL, 'TrendCharts', 6, 1, 0, NOW(), 0, NOW(), 0),
       (18, 0, 'subscription:view', '报表订阅', 'MENU', '/subscription', NULL, 'Message', 7, 1, 0, NOW(), 0, NOW(), 0),
       (19, 1, 'monitor:mode', '模式切换', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (20, 5, 'analysis:export', '数据导出', 'BUTTON', NULL, NULL, NULL, 2, 1, 0, NOW(), 0, NOW(), 0),
       (21, 2, 'settlement:print', '单据打印', 'BUTTON', NULL, NULL, NULL, 3, 1, 0, NOW(), 0, NOW(), 0),
       (22, 4, 'settlement:send', '结算邮件发送', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (23, 9, 'strategy:edit', '策略配置编辑', 'BUTTON', NULL, NULL, NULL, 4, 1, 0, NOW(), 0, NOW(), 0),
       (24, 10, 'strategy:issue', '策略下发', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (25, 11, 'strategy:price:edit', '电价维护', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (26, 12, 'strategy:boiler:edit', '时段维护', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (27, 14, 'ops:alarm:handle', '告警处置', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (28, 15, 'ops:workorder:manage', '工单处理', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (29, 16, 'ops:health:convert', '健康转工单', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (30, 17, 'carbon:export', '减碳报告导出', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0),
       (31, 18, 'subscription:manage', '订阅管理', 'BUTTON', NULL, NULL, NULL, 1, 1, 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 角色权限：管理员全量，其余角色按职责与最小权限裁剪
-- ---------------------------------------------------------------------
-- 系统管理员：全部菜单与操作
INSERT INTO sys_role_permission (role_id, permission_id, create_by, create_time, update_by, update_time, deleted)
SELECT 1, id, 0, NOW(), 0, NOW(), 0 FROM sys_permission;

-- 运行值长：可查看全部业务模块（报表订阅除外），可下发策略、配置电锅炉时段、
-- 处置告警与工单；电价维护仍归管理员。
INSERT INTO sys_role_permission (role_id, permission_id, create_by, create_time, update_by, update_time, deleted)
SELECT 2, id, 0, NOW(), 0, NOW(), 0
FROM sys_permission
WHERE id IN (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17,
             19, 20, 21, 22, 24, 26, 27, 28, 29, 30);

-- 运维工程师：运行、分析、运维与能效的只读及处置权限
INSERT INTO sys_role_permission (role_id, permission_id, create_by, create_time, update_by, update_time, deleted)
SELECT 3, id, 0, NOW(), 0, NOW(), 0
FROM sys_permission
WHERE id IN (1, 5, 6, 7, 8, 13, 14, 15, 16, 17, 20, 27, 28, 29);

-- 访客：按最小权限仅开放运行、分析与能效只读；结算与运维数据不开放
INSERT INTO sys_role_permission (role_id, permission_id, create_by, create_time, update_by, update_time, deleted)
SELECT 4, id, 0, NOW(), 0, NOW(), 0
FROM sys_permission
WHERE id IN (1, 5, 6, 7, 8, 17);

-- ---------------------------------------------------------------------
-- 演示账号：统一口令 123456（BCrypt，cost=10）
-- ---------------------------------------------------------------------
INSERT INTO sys_user (id, username, password, real_name, phone, email, status, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 'admin', '$2a$10$VXLi634aCxBtYONbKR00lOJZc0RessdlG5nG3HJnfwoJz3rVPUTbC', '系统管理员', '13800000001', 'admin@lvbosen.com', 1, '内置管理员账号', 0, NOW(), 0, NOW(), 0),
       (2, 'zhizhang', '$2a$10$VXLi634aCxBtYONbKR00lOJZc0RessdlG5nG3HJnfwoJz3rVPUTbC', '张值长', '13800000002', 'zhizhang@lvbosen.com', 1, '运行值长演示账号', 0, NOW(), 0, NOW(), 0),
       (3, 'yunwei', '$2a$10$VXLi634aCxBtYONbKR00lOJZc0RessdlG5nG3HJnfwoJz3rVPUTbC', '李运维', '13800000003', 'yunwei@lvbosen.com', 1, '运维工程师演示账号', 0, NOW(), 0, NOW(), 0),
       (4, 'guest', '$2a$10$VXLi634aCxBtYONbKR00lOJZc0RessdlG5nG3HJnfwoJz3rVPUTbC', '访客', '13800000004', 'guest@lvbosen.com', 1, '只读演示账号', 0, NOW(), 0, NOW(), 0);

INSERT INTO sys_user_role (user_id, role_id, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 1, 0, NOW(), 0, NOW(), 0),
       (2, 2, 0, NOW(), 0, NOW(), 0),
       (3, 3, 0, NOW(), 0, NOW(), 0),
       (4, 4, 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 通用参数：分成、折算、排放因子、算法阈值
-- ---------------------------------------------------------------------
INSERT INTO sys_param (param_group, param_key, param_value, param_name, unit, value_type, remark, create_by, create_time, update_by, update_time, deleted)
VALUES ('emc', 'emc.share.limin', '0.30', '立民分成比例', NULL, 'NUMBER', 'EMC 合同约定，可按合同调整', 0, NOW(), 0, NOW(), 0),
       ('emc', 'emc.share.lvzhixing', '0.70', '绿执行分成比例', NULL, 'NUMBER', '与立民分成比例之和为 1', 0, NOW(), 0, NOW(), 0),
       ('emc', 'emc.project.name', '立柏森（盐城工厂 H 区）热力能源项目', '项目名称', NULL, 'STRING', '结算单抬头', 0, NOW(), 0, NOW(), 0),
       ('carbon', 'carbon.factor.gas', '2.16', '天然气排放因子', 'kgCO2/m3', 'NUMBER', '基准排放计算', 0, NOW(), 0, NOW(), 0),
       ('carbon', 'carbon.factor.grid', '0.5703', '电网排放因子', 'kgCO2/kWh', 'NUMBER', '实际排放计算', 0, NOW(), 0, NOW(), 0),
       ('coal', 'coal.factor.electricity', '0.1229', '电力折标煤系数', 'kgce/kWh', 'NUMBER', '标煤折算', 0, NOW(), 0, NOW(), 0),
       ('coal', 'coal.factor.gas', '1.33', '天然气折标煤系数', 'kgce/m3', 'NUMBER', '标煤折算', 0, NOW(), 0, NOW(), 0),
       ('boiler', 'boiler.gas.coefficient.winter', '78.00', '冬季电锅炉折算天然气系数', 'm3/t', 'NUMBER', '电锅炉节费计算', 0, NOW(), 0, NOW(), 0),
       ('boiler', 'boiler.gas.coefficient.nonwinter', '72.00', '非冬季电锅炉折算天然气系数', 'm3/t', 'NUMBER', '电锅炉节费计算', 0, NOW(), 0, NOW(), 0),
       ('price', 'price.gas', '3.45', '燃气单价', '元/m3', 'NUMBER', '电锅炉节费计算', 0, NOW(), 0, NOW(), 0),
       ('price', 'price.steam', '260.00', '蒸汽单价', '元/t', 'NUMBER', '管网节费计算', 0, NOW(), 0, NOW(), 0),
       ('price', 'price.heat', '68.00', '改造前热量单价', '元/GJ', 'NUMBER', '热泵节费计算', 0, NOW(), 0, NOW(), 0),
       ('pipe', 'pipe.loss.before', '0.12', '改造前管网损耗比例', NULL, 'NUMBER', '管网节费计算', 0, NOW(), 0, NOW(), 0),
       ('pipe', 'pipe.loss.after', '0.07', '改造后管网损耗比例', NULL, 'NUMBER', '管网节费计算', 0, NOW(), 0, NOW(), 0),
       ('dispatch', 'dispatch.storage.capacity', '1200.00', '蓄热水罐容量', 'GJ', 'NUMBER', '调度约束', 0, NOW(), 0, NOW(), 0),
       ('forecast', 'forecast.deviation.threshold', '0.10', '回看偏差率阈值', NULL, 'NUMBER', '低于阈值判定模型可信', 0, NOW(), 0, NOW(), 0),
       ('health', 'health.low.score.threshold', '70.00', '健康低分阈值', '分', 'NUMBER', '低于阈值生成预警', 0, NOW(), 0, NOW(), 0),
       ('report', 'report.retry.times', '2', '报表发送重试次数', '次', 'NUMBER', '发送失败自动重试', 0, NOW(), 0, NOW(), 0),
       ('report', 'report.retry.interval.seconds', '300', '报表发送重试间隔', '秒', 'NUMBER', '重试间隔', 0, NOW(), 0, NOW(), 0),
       ('workorder', 'workorder.overdue.hours', '24', '工单超时判定时长', '小时', 'NUMBER', '超过该时长未闭环标记超时', 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 分时电价：覆盖种子数据所属月份；2026-10 保留两个版本，对应原型图同月两行
-- ---------------------------------------------------------------------
INSERT INTO cfg_electricity_price (id, price_month, sharp_price, peak_price, flat_price, valley_price, deep_valley_price, effective_date, status, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '2026-08', 1.1898, 0.9915, 0.5766, 0.2413, 0.1802, '2026-08-01', 1, '迎峰度夏电价', 0, NOW(), 0, NOW(), 0),
       (2, '2026-09', 1.1898, 0.9915, 0.5766, 0.2413, 0.1802, '2026-09-01', 1, NULL, 0, NOW(), 0, NOW(), 0),
       (3, '2026-10', 1.1898, 0.9915, 0.5766, 0.2413, 0.1802, '2026-10-01', 1, '秋季电价首版', 0, NOW(), 0, NOW(), 0),
       (4, '2026-10', 1.1898, 0.9913, 0.5766, 0.2411, 0.1799, '2026-10-16', 1, '按电网新政调整', 0, NOW(), 0, NOW(), 0),
       (5, '2026-11', 1.2100, 1.0050, 0.5800, 0.2400, 0.1780, '2026-11-01', 1, '采暖季电价', 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 电锅炉运行时段：与原型图一致，白天高峰停运、夜间谷段跨零点运行
-- ---------------------------------------------------------------------
INSERT INTO cfg_boiler_period (id, start_time, end_time, running, sort_no, status, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '13:50:00', '22:00:00', 0, 1, 1, '白天高峰停运', 0, NOW(), 0, NOW(), 0),
       (2, '22:00:00', '13:50:00', 1, 2, 1, '夜间谷段运行，跨零点', 0, NOW(), 0, NOW(), 0);
