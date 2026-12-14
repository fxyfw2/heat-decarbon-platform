-- =====================================================================
-- 工业热力脱碳数智化控制软件 V1.0
-- 初始化数据：角色、权限点、演示账号与通用参数
--
-- 说明：
--   1. 依赖 schema.sql 已执行，且仅在空库初始化时使用。
--   2. 演示账号统一口令为 123456，库内保存 BCrypt 散列。
--   3. 菜单与按钮权限码是前端路由过滤与服务端接口鉴权的共同依据。
--   4. 本文件当前覆盖认证、通用参数（含结算单邮件收件人与报表重试策略）、分时电价、
--      电锅炉运行时段，以及设备、测点、测点历史值、分时能耗聚合、负荷预测、调度策略、
--      T+1 回看、告警与抑制记录、维保工单与流转、设备健康、能效碳排与报表订阅。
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
       ('settlement', 'settlement.mail.receivers', 'finance@lvbosen.com,ops@lvbosen.com', '结算单邮件收件人', NULL, 'STRING', '多个邮箱以逗号、分号或空白分隔；演示环境无 SMTP 时发送会记录失败原因', 0, NOW(), 0, NOW(), 0),
       ('carbon', 'carbon.factor.gas', '2.16', '天然气排放因子', 'kgCO2/m3', 'NUMBER', '基准排放计算', 0, NOW(), 0, NOW(), 0),
       ('carbon', 'carbon.factor.grid', '0.5703', '电网排放因子', 'kgCO2/kWh', 'NUMBER', '实际排放计算', 0, NOW(), 0, NOW(), 0),
       ('carbon', 'waste.heat.ratio', '0.30', '余热回收贡献占比', NULL, 'NUMBER', '余热回收贡献 = 月度供热量 × 该比例；暂无余热热量表', 0, NOW(), 0, NOW(), 0),
       ('coal', 'coal.factor.electricity', '0.1229', '电力折标煤系数', 'kgce/kWh', 'NUMBER', '标煤折算', 0, NOW(), 0, NOW(), 0),
       ('coal', 'coal.factor.gas', '1.33', '天然气折标煤系数', 'kgce/m3', 'NUMBER', '标煤折算', 0, NOW(), 0, NOW(), 0),
       ('efficiency', 'efficiency.scop.baseline', '0.78', '改造前系统能效基准', NULL, 'NUMBER', '运行总览 SCOP 未改进对照值', 0, NOW(), 0, NOW(), 0),
       ('gas', 'gas.heat.value', '0.03898', '天然气低位热值', 'GJ/m3', 'NUMBER', '热泵基准燃气折算，按 1.33 kgce/m3 × 29.3076 MJ/kgce 取整', 0, NOW(), 0, NOW(), 0),
       ('boiler', 'boiler.gas.coefficient.winter', '78.00', '冬季电锅炉折算天然气系数', 'm3/t', 'NUMBER', '电锅炉节费计算', 0, NOW(), 0, NOW(), 0),
       ('boiler', 'boiler.gas.coefficient.nonwinter', '72.00', '非冬季电锅炉折算天然气系数', 'm3/t', 'NUMBER', '电锅炉节费计算', 0, NOW(), 0, NOW(), 0),
       ('price', 'price.gas', '3.45', '燃气单价', '元/m3', 'NUMBER', '电锅炉节费计算', 0, NOW(), 0, NOW(), 0),
       ('price', 'price.steam', '260.00', '蒸汽单价', '元/t', 'NUMBER', '管网节费计算', 0, NOW(), 0, NOW(), 0),
       ('price', 'price.heat', '68.00', '改造前热量单价', '元/GJ', 'NUMBER', '热泵节费计算', 0, NOW(), 0, NOW(), 0),
       ('pipe', 'pipe.loss.before', '0.12', '改造前管网损耗比例', NULL, 'NUMBER', '管网节费计算', 0, NOW(), 0, NOW(), 0),
       ('pipe', 'pipe.loss.after', '0.07', '改造后管网损耗比例', NULL, 'NUMBER', '管网节费计算', 0, NOW(), 0, NOW(), 0),
       ('dispatch', 'dispatch.storage.capacity', '1200.00', '蓄热水罐容量', 'GJ', 'NUMBER', '调度约束', 0, NOW(), 0, NOW(), 0),
       ('dispatch', 'dispatch.storage.efficiency', '0.95', '蓄热罐蓄放热效率', NULL, 'NUMBER', '优化调度节费测算', 0, NOW(), 0, NOW(), 0),
       ('dispatch', 'dispatch.heatpump.cop', '4.20', '热泵估算能效比', NULL, 'NUMBER', '优化调度节费测算', 0, NOW(), 0, NOW(), 0),
       ('dispatch', 'dispatch.boiler.efficiency', '0.95', '电锅炉电热效率', NULL, 'NUMBER', '热泵优先策略的替代电量差测算', 0, NOW(), 0, NOW(), 0),
       ('dispatch', 'dispatch.steam.enthalpy', '2.80', '蒸汽焓值折算', 'GJ/t', 'NUMBER', '负荷预测与实测负荷口径', 0, NOW(), 0, NOW(), 0),
       ('forecast', 'forecast.deviation.threshold', '0.10', '回看偏差率阈值', NULL, 'NUMBER', '低于阈值判定模型可信', 0, NOW(), 0, NOW(), 0),
       ('health', 'health.low.score.threshold', '70.00', '健康低分阈值', '分', 'NUMBER', '低于阈值生成预警', 0, NOW(), 0, NOW(), 0),
       ('report', 'report.retry.times', '2', '报表发送重试次数', '次', 'NUMBER', '发送失败自动重试', 0, NOW(), 0, NOW(), 0),
       ('report', 'report.retry.interval.seconds', '1', '报表发送重试间隔', '秒', 'NUMBER', '同步重试的等待秒数，代码内上限 10 秒', 0, NOW(), 0, NOW(), 0),
       ('report', 'report.schedule.grace.minutes', '10', '订阅扫描补发宽限', '分钟', 'NUMBER', '超过该窗口的应发时点不再补发，避免重启后集中推送', 0, NOW(), 0, NOW(), 0),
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

-- ---------------------------------------------------------------------
-- 设备与测点：热泵、电锅炉、循环泵、余热回收、蓄热罐、换热器与计量仪表，以及 9 块电表、1 个热量测点、4 个流量测点与 20 个组态瞬时测点
-- ---------------------------------------------------------------------
INSERT INTO dev_device_type (id, type_code, type_name, icon, sort_no, status, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 'HEAT_PUMP', '高温热泵', 'heat-pump', 1, 1, 0, NOW(), 0, NOW(), 0),
       (2, 'BOILER', '电极蒸汽锅炉', 'boiler', 2, 1, 0, NOW(), 0, NOW(), 0),
       (3, 'CIRCULATOR', '循环泵机组', 'pump', 3, 1, 0, NOW(), 0, NOW(), 0),
       (4, 'WASTE_HEAT', '余热回收机组', 'waste-heat', 4, 1, 0, NOW(), 0, NOW(), 0),
       (5, 'TANK', '蓄热水罐', 'tank', 5, 1, 0, NOW(), 0, NOW(), 0),
       (6, 'METER', '计量仪表', 'meter', 6, 1, 0, NOW(), 0, NOW(), 0),
       (7, 'HEAT_EXCHANGER', '换热器', 'heat-exchanger', 7, 1, 0, NOW(), 0, NOW(), 0);

-- 设备 ID 1-11 按原型图能耗宽表的列顺序编排：6 台循环泵在前，其后为电极蒸汽锅炉、高温热泵与锅炉辅机；12-14 为运行数据的蒸汽流量计；15-17 为 3D 组态的换热器与备用热泵。
INSERT INTO dev_device (id, device_code, device_name, type_id, model, install_date, commission_date, rated_power, rated_capacity, area_code, location, run_status, design_life_years, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 'CP-6-1', '循环泵机组 6#-1', 3, 'KQSN-350', '2024-05-20', '2024-09-01', 110.00, NULL, 'G', 'G 区循环泵房', 'RUNNING', 12, '一次网循环泵', 0, NOW(), 0, NOW(), 0),
       (2, 'CP-6-2', '循环泵机组 6#-2', 3, 'KQSN-350', '2024-05-20', '2024-09-01', 110.00, NULL, 'G', 'G 区循环泵房', 'RUNNING', 12, '一次网循环泵', 0, NOW(), 0, NOW(), 0),
       (3, 'CP-3-1', '循环泵机组 3#-1', 3, 'KQSN-250', '2024-05-20', '2024-09-01', 55.00, NULL, 'G', 'G 区循环泵房', 'RUNNING', 12, '二次网循环泵', 0, NOW(), 0, NOW(), 0),
       (4, 'CP-3-2', '循环泵机组 3#-2', 3, 'KQSN-250', '2024-05-20', '2024-09-01', 55.00, NULL, 'G', 'G 区循环泵房', 'RUNNING', 12, '二次网循环泵', 0, NOW(), 0, NOW(), 0),
       (5, 'CP-4-1', '循环泵机组 4#-1', 3, 'KQSN-200', '2024-05-20', '2024-09-01', 37.00, NULL, 'H', 'H 区循环泵房', 'RUNNING', 12, '末端循环泵', 0, NOW(), 0, NOW(), 0),
       (6, 'CP-4-2', '循环泵机组 4#-2', 3, 'KQSN-200', '2024-05-20', '2024-09-01', 37.00, NULL, 'H', 'H 区循环泵房', 'RUNNING', 12, '末端循环泵', 0, NOW(), 0, NOW(), 0),
       (7, 'EB-001', '电极蒸汽锅炉', 2, 'EVB-2000', '2024-07-10', '2024-10-01', 2000.00, 8.00, 'H', 'H 区锅炉房', 'RUNNING', 15, '额定产汽 8 t/h', 0, NOW(), 0, NOW(), 0),
       (8, 'HP-001', '高温热泵机组', 1, 'HTHP-1200', '2024-06-15', '2024-09-01', 1200.00, 3200.00, 'G', 'G 区热泵机房', 'RUNNING', 15, '高温热泵主机', 0, NOW(), 0, NOW(), 0),
       (9, 'EB-001-AUX', '电极蒸汽锅炉辅机', 2, 'EVB-AUX', '2024-07-10', '2024-10-01', 160.00, NULL, 'H', 'H 区锅炉房', 'RUNNING', 15, '给水泵、风机与控制柜等辅机总表', 0, NOW(), 0, NOW(), 0),
       (10, 'WH-001', '余热回收机组', 4, 'WHR-800', '2024-06-01', '2024-09-15', 800.00, NULL, 'G', 'G 区余热回收间', 'MAINTENANCE', 15, '烟气与凝结水余热回收，当前检修', 0, NOW(), 0, NOW(), 0),
       (11, 'TANK-001', '蓄热水罐', 5, 'TANK-1200', '2024-06-01', '2024-09-15', NULL, 1200.00, 'COMMON', 'G 区与 H 区之间', 'RUNNING', 20, '蓄热容量 1200 GJ', 0, NOW(), 0, NOW(), 0),
       (12, 'FT-G-001', 'G 区蒸汽流量计', 6, 'VFM-G', '2024-06-01', '2024-09-15', NULL, NULL, 'G', 'G 区蒸汽入口', 'RUNNING', 15, 'G 区工艺用汽计量', 0, NOW(), 0, NOW(), 0),
       (13, 'FT-H-001', 'H 区蒸汽流量计', 6, 'VFM-H', '2024-06-01', '2024-09-15', NULL, NULL, 'H', 'H 区蒸汽入口', 'RUNNING', 15, 'H 区工艺用汽计量', 0, NOW(), 0, NOW(), 0),
       (14, 'FT-TERM-001', '末端蒸汽流量计', 6, 'VFM-T', '2024-06-01', '2024-09-15', NULL, NULL, 'H', 'H 区末端用户入口', 'RUNNING', 15, '末端用户用汽计量', 0, NOW(), 0, NOW(), 0),
       (15, 'HX-001', 'G 区板式换热器', 7, 'BR-0.6', '2024-06-01', '2024-09-15', NULL, 12.00, 'G', 'G 区换热站', 'RUNNING', 15, '一次网与 G 区二次网换热', 0, NOW(), 0, NOW(), 0),
       (16, 'HX-002', 'H 区板式换热器', 7, 'BR-0.8', '2024-06-01', '2024-09-15', NULL, 16.00, 'H', 'H 区换热站', 'RUNNING', 15, '一次网与 H 区二次网换热', 0, NOW(), 0, NOW(), 0),
       (17, 'HP-002', '高温热泵机组（备用）', 1, 'HTHP-1200', '2024-06-15', '2024-09-01', 1200.00, 3200.00, 'G', 'G 区热泵机房', 'STOPPED', 15, '备用机组，当前停机', 0, NOW(), 0, NOW(), 0);

INSERT INTO dev_point (id, point_code, point_name, device_id, point_type, unit, collect_cycle_sec, tag_address, min_value, max_value, sort_no, status, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 'METER.HP001.KWH', '高温热泵电表电量', 8, 'ENERGY', 'kWh', 60, 'Modbus.HP001.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (2, 'METER.EB001.KWH', '电极蒸汽锅炉电表电量', 7, 'ENERGY', 'kWh', 60, 'Modbus.EB001.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (3, 'METER.EB001AUX.KWH', '电极蒸汽锅炉辅机电表电量', 9, 'ENERGY', 'kWh', 60, 'Modbus.EB001AUX.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (4, 'METER.CP61.KWH', '循环泵机组 6#-1 电表电量', 1, 'ENERGY', 'kWh', 60, 'Modbus.CP61.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (5, 'METER.CP62.KWH', '循环泵机组 6#-2 电表电量', 2, 'ENERGY', 'kWh', 60, 'Modbus.CP62.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (6, 'METER.CP31.KWH', '循环泵机组 3#-1 电表电量', 3, 'ENERGY', 'kWh', 60, 'Modbus.CP31.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (7, 'METER.CP32.KWH', '循环泵机组 3#-2 电表电量', 4, 'ENERGY', 'kWh', 60, 'Modbus.CP32.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (8, 'METER.CP41.KWH', '循环泵机组 4#-1 电表电量', 5, 'ENERGY', 'kWh', 60, 'Modbus.CP41.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (9, 'METER.CP42.KWH', '循环泵机组 4#-2 电表电量', 6, 'ENERGY', 'kWh', 60, 'Modbus.CP42.40001', 0, 9999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (10, 'HEAT.HP001.GJ', '高温热泵供应热量', 8, 'HEAT', 'GJ', 60, 'Modbus.HP001.40010', 0, 999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (11, 'FLOW.G.001', 'G 区蒸汽流量', 12, 'FLOW', 'kg', 60, 'Modbus.FTG.40001', 0, 999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (12, 'FLOW.H.001', 'H 区蒸汽流量', 13, 'FLOW', 'kg', 60, 'Modbus.FTH.40001', 0, 999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (13, 'FLOW.EB001.001', '电极蒸汽锅炉蒸汽流量', 7, 'FLOW', 'kg', 60, 'Modbus.EB001.40010', 0, 999999, 1, 1, 0, NOW(), 0, NOW(), 0),
       (14, 'FLOW.TERM.001', '末端蒸汽流量', 14, 'FLOW', 'kg', 60, 'Modbus.FTT.40001', 0, 999999, 1, 1, 0, NOW(), 0, NOW(), 0);

-- 3D 组态瞬时测点：温度、压力、功率、液位与换热器二次侧流量，供场景标注与设备详情展示。
-- 这些测点只回填最新值，不参与小时聚合；生产环境由采集服务按采集周期写入 ts_point_latest。
INSERT INTO dev_point (id, point_code, point_name, device_id, point_type, unit, collect_cycle_sec, tag_address, min_value, max_value, sort_no, status, create_by, create_time, update_by, update_time, deleted)
VALUES (15, 'TEMP.HP001.SUPPLY', '高温热泵供水温度', 8, 'TEMP', '°C', 60, 'Modbus.HP001.40011', 0, 150, 2, 1, 0, NOW(), 0, NOW(), 0),
       (16, 'POWER.HP001.KW', '高温热泵运行功率', 8, 'POWER', 'kW', 60, 'Modbus.HP001.40012', 0, 5000, 3, 1, 0, NOW(), 0, NOW(), 0),
       (17, 'PRESS.EB001.STEAM', '电极蒸汽锅炉蒸汽压力', 7, 'PRESSURE', 'MPa', 60, 'Modbus.EB001.40011', 0, 2.5, 2, 1, 0, NOW(), 0, NOW(), 0),
       (18, 'POWER.EB001.KW', '电极蒸汽锅炉运行功率', 7, 'POWER', 'kW', 60, 'Modbus.EB001.40012', 0, 5000, 3, 1, 0, NOW(), 0, NOW(), 0),
       (19, 'POWER.EB001AUX.KW', '锅炉辅机运行功率', 9, 'POWER', 'kW', 60, 'Modbus.EB001AUX.40011', 0, 1000, 2, 1, 0, NOW(), 0, NOW(), 0),
       (20, 'LEVEL.TANK001.PCT', '蓄热水罐液位', 11, 'LEVEL', '%', 60, 'Modbus.TANK001.40001', 0, 100, 2, 1, 0, NOW(), 0, NOW(), 0),
       (21, 'TEMP.TANK001.C', '蓄热水罐温度', 11, 'TEMP', '°C', 60, 'Modbus.TANK001.40002', 0, 150, 3, 1, 0, NOW(), 0, NOW(), 0),
       (22, 'TEMP.WH001.OUT', '余热回收出水温度', 10, 'TEMP', '°C', 60, 'Modbus.WH001.40001', 0, 150, 2, 1, 0, NOW(), 0, NOW(), 0),
       (23, 'TEMP.HX001.OUT', 'G 区换热器二次侧供水温度', 15, 'TEMP', '°C', 60, 'Modbus.HX001.40001', 0, 150, 1, 1, 0, NOW(), 0, NOW(), 0),
       (24, 'PRESS.HX001.OUT', 'G 区换热器二次侧供水压力', 15, 'PRESSURE', 'MPa', 60, 'Modbus.HX001.40002', 0, 2.5, 2, 1, 0, NOW(), 0, NOW(), 0),
       (25, 'FLOW.HX001.M3H', 'G 区换热器二次侧流量', 15, 'FLOW', 'm³/h', 60, 'Modbus.HX001.40003', 0, 500, 3, 1, 0, NOW(), 0, NOW(), 0),
       (26, 'TEMP.HX002.OUT', 'H 区换热器二次侧供水温度', 16, 'TEMP', '°C', 60, 'Modbus.HX002.40001', 0, 150, 1, 1, 0, NOW(), 0, NOW(), 0),
       (27, 'PRESS.HX002.OUT', 'H 区换热器二次侧供水压力', 16, 'PRESSURE', 'MPa', 60, 'Modbus.HX002.40002', 0, 2.5, 2, 1, 0, NOW(), 0, NOW(), 0),
       (28, 'FLOW.HX002.M3H', 'H 区换热器二次侧流量', 16, 'FLOW', 'm³/h', 60, 'Modbus.HX002.40003', 0, 500, 3, 1, 0, NOW(), 0, NOW(), 0),
       (29, 'POWER.CP61.KW', '循环泵机组 6#-1 运行功率', 1, 'POWER', 'kW', 60, 'Modbus.CP61.40002', 0, 200, 2, 1, 0, NOW(), 0, NOW(), 0),
       (30, 'POWER.CP62.KW', '循环泵机组 6#-2 运行功率', 2, 'POWER', 'kW', 60, 'Modbus.CP62.40002', 0, 200, 2, 1, 0, NOW(), 0, NOW(), 0),
       (31, 'POWER.CP31.KW', '循环泵机组 3#-1 运行功率', 3, 'POWER', 'kW', 60, 'Modbus.CP31.40002', 0, 100, 2, 1, 0, NOW(), 0, NOW(), 0),
       (32, 'POWER.CP32.KW', '循环泵机组 3#-2 运行功率', 4, 'POWER', 'kW', 60, 'Modbus.CP32.40002', 0, 100, 2, 1, 0, NOW(), 0, NOW(), 0),
       (33, 'POWER.CP41.KW', '循环泵机组 4#-1 运行功率', 5, 'POWER', 'kW', 60, 'Modbus.CP41.40002', 0, 100, 2, 1, 0, NOW(), 0, NOW(), 0),
       (34, 'POWER.CP42.KW', '循环泵机组 4#-2 运行功率', 6, 'POWER', 'kW', 60, 'Modbus.CP42.40002', 0, 100, 2, 1, 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 测点历史值：2026-08-01 至 2026-11-30 逐小时区间电量（kWh）
-- 用递归 CTE 生成 122 天 × 24 小时 × 9 个电表，避免逐行罗列两万余条记录。
-- 演示种子按小时归档以控制数据量，生产采集周期以 dev_point.collect_cycle_sec 为准。
-- 数值随分时时段起伏：尖峰高负荷、夜间低谷，便于分时能耗页展示差异。
-- ---------------------------------------------------------------------
INSERT INTO ts_point_value (point_id, ts, point_value, quality, create_by, create_time, update_by, update_time, deleted)
WITH RECURSIVE day_seq (n) AS (
    SELECT 0
    UNION ALL
    SELECT n + 1 FROM day_seq WHERE n < 121
),
hour_seq (h) AS (
    SELECT 0
    UNION ALL
    SELECT h + 1 FROM hour_seq WHERE h < 23
)
SELECT p.id,
       DATE_ADD(DATE_ADD('2026-08-01 00:00:00', INTERVAL d.n DAY), INTERVAL h.h HOUR),
       ROUND(
           (CASE p.point_code
                WHEN 'METER.HP001.KWH' THEN 92.00
                WHEN 'METER.EB001.KWH' THEN 118.00
                WHEN 'METER.EB001AUX.KWH' THEN 16.00
                WHEN 'METER.CP61.KWH' THEN 4.00
                WHEN 'METER.CP62.KWH' THEN 4.00
                WHEN 'METER.CP31.KWH' THEN 2.50
                WHEN 'METER.CP32.KWH' THEN 2.50
                WHEN 'METER.CP41.KWH' THEN 2.00
                WHEN 'METER.CP42.KWH' THEN 2.00
                ELSE 0
            END)
           * (CASE
                  WHEN h.h IN (19, 20) THEN 1.55
                  WHEN h.h BETWEEN 11 AND 14 OR h.h BETWEEN 17 AND 18 THEN 1.25
                  WHEN h.h BETWEEN 8 AND 10 OR h.h BETWEEN 15 AND 16 OR h.h BETWEEN 21 AND 22 THEN 1.00
                  WHEN h.h IN (6, 7, 23) THEN 0.55
                  ELSE 0.32
              END)
           * (0.90 + 0.20 * (DAYOFMONTH(DATE_ADD('2026-08-01', INTERVAL d.n DAY)) % 5) / 4),
           4),
       1, 0, NOW(), 0, NOW(), 0
FROM day_seq d
CROSS JOIN hour_seq h
CROSS JOIN dev_point p
WHERE p.point_type = 'ENERGY'
  AND p.deleted = 0;

-- ---------------------------------------------------------------------
-- 测点历史值：运行数据的热量与四路蒸汽流量，与电量同区间逐小时归档
-- 热泵热量按电表电量 × 4.2 的能效比折算为 GJ；流量按小时负荷曲线生成 kg
-- ---------------------------------------------------------------------
INSERT INTO ts_point_value (point_id, ts, point_value, quality, create_by, create_time, update_by, update_time, deleted)
WITH RECURSIVE day_seq (n) AS (
    SELECT 0
    UNION ALL
    SELECT n + 1 FROM day_seq WHERE n < 121
),
hour_seq (h) AS (
    SELECT 0
    UNION ALL
    SELECT h + 1 FROM hour_seq WHERE h < 23
)
SELECT p.id,
       DATE_ADD(DATE_ADD('2026-08-01 00:00:00', INTERVAL d.n DAY), INTERVAL h.h HOUR),
       ROUND(
           (CASE p.point_code
                WHEN 'HEAT.HP001.GJ' THEN 92.00 * 4.20 * 0.0036
                WHEN 'FLOW.G.001' THEN 2950.00
                WHEN 'FLOW.H.001' THEN 3575.00
                WHEN 'FLOW.EB001.001' THEN 950.00
                WHEN 'FLOW.TERM.001' THEN 3400.00
                ELSE 0
            END)
           * (CASE
                  WHEN h.h IN (19, 20) THEN 1.55
                  WHEN h.h BETWEEN 11 AND 14 OR h.h BETWEEN 17 AND 18 THEN 1.25
                  WHEN h.h BETWEEN 8 AND 10 OR h.h BETWEEN 15 AND 16 OR h.h BETWEEN 21 AND 22 THEN 1.00
                  WHEN h.h IN (6, 7, 23) THEN 0.55
                  ELSE 0.32
              END)
           * (0.90 + 0.20 * (DAYOFMONTH(DATE_ADD('2026-08-01', INTERVAL d.n DAY)) % 5) / 4),
           4),
       1, 0, NOW(), 0, NOW(), 0
FROM day_seq d
CROSS JOIN hour_seq h
CROSS JOIN dev_point p
WHERE p.point_code IN ('HEAT.HP001.GJ', 'FLOW.G.001', 'FLOW.H.001',
                       'FLOW.EB001.001', 'FLOW.TERM.001')
  AND p.deleted = 0;

-- 每个测点回填一行最新值，取历史值中的最大时间
INSERT INTO ts_point_latest (point_id, point_value, ts, quality, create_by, create_time, update_by, update_time, deleted)
SELECT v.point_id, v.point_value, v.ts, v.quality, 0, NOW(), 0, NOW(), 0
FROM ts_point_value v
INNER JOIN (
    SELECT point_id, MAX(ts) AS max_ts
    FROM ts_point_value
    WHERE deleted = 0
    GROUP BY point_id
) latest ON latest.point_id = v.point_id AND latest.max_ts = v.ts
WHERE v.deleted = 0;

-- 3D 组态瞬时测点的最新值，与历史数据截止时刻对齐，保证首屏标注有值。
INSERT INTO ts_point_latest (point_id, point_value, ts, quality, create_by, create_time, update_by, update_time, deleted)
VALUES (15, 85.2000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (16, 658.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (17, 0.7100, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (18, 1335.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (19, 64.9000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (20, 79.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (21, 86.7000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (22, 55.6000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (23, 68.3000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (24, 0.4800, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (25, 92.1000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (26, 74.2000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (27, 0.5200, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (28, 118.6000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (29, 4.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (30, 4.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (31, 2.5000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (32, 2.5000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (33, 2.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0),
       (34, 2.0000, '2026-11-30 23:00:00', 1, 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 分时能耗日聚合：由历史值直接汇总，保证总能耗等于五个分项之和
-- 时段口径（ADR-0003）：深谷 0-3 点；谷 3-8 点与 23 点；平 8-11、15-17、21-23 点；
-- 峰 11-15、17-19 点；尖 19-21 点。以下 CASE 与 TimeSharingEnergyMapper 保持一致。
-- ---------------------------------------------------------------------
INSERT INTO stat_energy_sharing_daily (stat_date, device_id, device_name, total_energy, sharp_energy, peak_energy, flat_energy, valley_energy, deep_valley_energy, unit, create_by, create_time, update_by, update_time, deleted)
SELECT DATE(v.ts),
       p.device_id,
       MAX(d.device_name),
       SUM(v.point_value),
       SUM(CASE WHEN HOUR(v.ts) IN (19, 20) THEN v.point_value ELSE 0 END),
       SUM(CASE WHEN HOUR(v.ts) BETWEEN 11 AND 14 OR HOUR(v.ts) BETWEEN 17 AND 18 THEN v.point_value ELSE 0 END),
       SUM(CASE WHEN HOUR(v.ts) BETWEEN 8 AND 10 OR HOUR(v.ts) BETWEEN 15 AND 16 OR HOUR(v.ts) BETWEEN 21 AND 22 THEN v.point_value ELSE 0 END),
       SUM(CASE WHEN HOUR(v.ts) BETWEEN 3 AND 7 OR HOUR(v.ts) = 23 THEN v.point_value ELSE 0 END),
       SUM(CASE WHEN HOUR(v.ts) BETWEEN 0 AND 2 THEN v.point_value ELSE 0 END),
       'kWh', 0, NOW(), 0, NOW(), 0
FROM ts_point_value v
INNER JOIN dev_point p ON p.id = v.point_id AND p.point_type = 'ENERGY' AND p.deleted = 0
INNER JOIN dev_device d ON d.id = p.device_id AND d.deleted = 0
WHERE v.deleted = 0
GROUP BY DATE(v.ts), p.device_id;

-- 系统总表（device_id = 0）：对设备行求和
INSERT INTO stat_energy_sharing_daily (stat_date, device_id, device_name, total_energy, sharp_energy, peak_energy, flat_energy, valley_energy, deep_valley_energy, unit, create_by, create_time, update_by, update_time, deleted)
SELECT d.stat_date,
       0,
       '系统总表',
       SUM(d.total_energy),
       SUM(d.sharp_energy),
       SUM(d.peak_energy),
       SUM(d.flat_energy),
       SUM(d.valley_energy),
       SUM(d.deep_valley_energy),
       'kWh', 0, NOW(), 0, NOW(), 0
FROM stat_energy_sharing_daily d
WHERE d.device_id > 0
  AND d.deleted = 0
GROUP BY d.stat_date;

-- 分时能耗月聚合：由日聚合汇总，包含系统总表
INSERT INTO stat_energy_sharing_monthly (stat_month, device_id, device_name, total_energy, sharp_energy, peak_energy, flat_energy, valley_energy, deep_valley_energy, unit, create_by, create_time, update_by, update_time, deleted)
SELECT DATE_FORMAT(stat_date, '%Y-%m'),
       device_id,
       MAX(device_name),
       SUM(total_energy),
       SUM(sharp_energy),
       SUM(peak_energy),
       SUM(flat_energy),
       SUM(valley_energy),
       SUM(deep_valley_energy),
       'kWh', 0, NOW(), 0, NOW(), 0
FROM stat_energy_sharing_daily
WHERE deleted = 0
GROUP BY DATE_FORMAT(stat_date, '%Y-%m'), device_id;

-- ---------------------------------------------------------------------
-- 设备能耗宽表数据源：时/日/月三种粒度
-- 时粒度由测点历史值汇总，日/月粒度由分时能耗聚合表抄写；系统总表不落库，
-- 由查询服务对设备行实时求和，保证总表等于各分表之和。
-- ---------------------------------------------------------------------
INSERT INTO stat_device_energy (granularity, stat_time, device_id, device_code, device_name, energy_value, unit, create_by, create_time, update_by, update_time, deleted)
SELECT 'HOUR',
       DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR),
       p.device_id,
       MAX(d.device_code),
       MAX(d.device_name),
       SUM(v.point_value),
       'kWh', 0, NOW(), 0, NOW(), 0
FROM ts_point_value v
INNER JOIN dev_point p ON p.id = v.point_id AND p.deleted = 0 AND p.point_type = 'ENERGY'
INNER JOIN dev_device d ON d.id = p.device_id AND d.deleted = 0
WHERE v.deleted = 0
GROUP BY DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR), p.device_id;

INSERT INTO stat_device_energy (granularity, stat_time, device_id, device_code, device_name, energy_value, unit, create_by, create_time, update_by, update_time, deleted)
SELECT 'DAY',
       d.stat_date,
       d.device_id,
       dev.device_code,
       d.device_name,
       d.total_energy,
       d.unit,
       0, NOW(), 0, NOW(), 0
FROM stat_energy_sharing_daily d
INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
WHERE d.deleted = 0
  AND d.device_id > 0;

INSERT INTO stat_device_energy (granularity, stat_time, device_id, device_code, device_name, energy_value, unit, create_by, create_time, update_by, update_time, deleted)
SELECT 'MONTH',
       STR_TO_DATE(CONCAT(d.stat_month, '-01'), '%Y-%m-%d'),
       d.device_id,
       dev.device_code,
       d.device_name,
       d.total_energy,
       d.unit,
       0, NOW(), 0, NOW(), 0
FROM stat_energy_sharing_monthly d
INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
WHERE d.deleted = 0
  AND d.device_id > 0;

-- ---------------------------------------------------------------------
-- 运行数据聚合：热泵供热量与四路蒸汽流量，时/日/月三种粒度
-- 时粒度由测点历史值汇总，日粒度由小时行累加，月粒度由日行累加。
-- 生产汽量取 H 区入口流量（t），使用汽量取末端流量（t），供管网损耗计算取数。
-- ---------------------------------------------------------------------
INSERT INTO stat_run_data (granularity, stat_time, heat_supply_gj, g_area_flow_kg, h_area_flow_kg, boiler_flow_kg, terminal_flow_kg, produced_steam_t, used_steam_t, create_by, create_time, update_by, update_time, deleted)
SELECT 'HOUR',
       t.stat_time,
       t.heat_supply_gj,
       t.g_area_flow_kg,
       t.h_area_flow_kg,
       t.boiler_flow_kg,
       t.terminal_flow_kg,
       ROUND(t.h_area_flow_kg / 1000, 4),
       ROUND(t.terminal_flow_kg / 1000, 4),
       0, NOW(), 0, NOW(), 0
FROM (
    SELECT DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR) AS stat_time,
           SUM(CASE WHEN p.point_code = 'HEAT.HP001.GJ' THEN v.point_value ELSE 0 END) AS heat_supply_gj,
           SUM(CASE WHEN p.point_code = 'FLOW.G.001' THEN v.point_value ELSE 0 END) AS g_area_flow_kg,
           SUM(CASE WHEN p.point_code = 'FLOW.H.001' THEN v.point_value ELSE 0 END) AS h_area_flow_kg,
           SUM(CASE WHEN p.point_code = 'FLOW.EB001.001' THEN v.point_value ELSE 0 END) AS boiler_flow_kg,
           SUM(CASE WHEN p.point_code = 'FLOW.TERM.001' THEN v.point_value ELSE 0 END) AS terminal_flow_kg
    FROM ts_point_value v
    INNER JOIN dev_point p ON p.id = v.point_id AND p.deleted = 0
    WHERE v.deleted = 0
      AND p.point_code IN ('HEAT.HP001.GJ', 'FLOW.G.001', 'FLOW.H.001',
                           'FLOW.EB001.001', 'FLOW.TERM.001')
    GROUP BY DATE_ADD(DATE(v.ts), INTERVAL HOUR(v.ts) HOUR)
) t;

INSERT INTO stat_run_data (granularity, stat_time, heat_supply_gj, g_area_flow_kg, h_area_flow_kg, boiler_flow_kg, terminal_flow_kg, produced_steam_t, used_steam_t, create_by, create_time, update_by, update_time, deleted)
SELECT 'DAY',
       DATE(t.stat_time),
       SUM(t.heat_supply_gj),
       SUM(t.g_area_flow_kg),
       SUM(t.h_area_flow_kg),
       SUM(t.boiler_flow_kg),
       SUM(t.terminal_flow_kg),
       ROUND(SUM(t.h_area_flow_kg) / 1000, 4),
       ROUND(SUM(t.terminal_flow_kg) / 1000, 4),
       0, NOW(), 0, NOW(), 0
FROM stat_run_data t
WHERE t.deleted = 0
  AND t.granularity = 'HOUR'
GROUP BY DATE(t.stat_time);

INSERT INTO stat_run_data (granularity, stat_time, heat_supply_gj, g_area_flow_kg, h_area_flow_kg, boiler_flow_kg, terminal_flow_kg, produced_steam_t, used_steam_t, create_by, create_time, update_by, update_time, deleted)
SELECT 'MONTH',
       STR_TO_DATE(CONCAT(DATE_FORMAT(t.stat_time, '%Y-%m'), '-01'), '%Y-%m-%d'),
       SUM(t.heat_supply_gj),
       SUM(t.g_area_flow_kg),
       SUM(t.h_area_flow_kg),
       SUM(t.boiler_flow_kg),
       SUM(t.terminal_flow_kg),
       ROUND(SUM(t.h_area_flow_kg) / 1000, 4),
       ROUND(SUM(t.terminal_flow_kg) / 1000, 4),
       0, NOW(), 0, NOW(), 0
FROM stat_run_data t
WHERE t.deleted = 0
  AND t.granularity = 'DAY'
GROUP BY DATE_FORMAT(t.stat_time, '%Y-%m');

-- ---------------------------------------------------------------------
-- 负荷预测：按“最近 28 天同星期小时均值 + 季节系数 + 生产日历系数”生成 96 点曲线
-- 负荷口径与运行侧一致：热泵供热量 +（G 区 + H 区蒸汽流量）× 2.8 GJ/t，再按 3.6 GJ/MWh 折算 MW。
-- 种子回填 2026-11-29、2026-11-30 与 2026-12-01 三天：11-29 供次日 T+1 回看，
-- 11-30 是演示锚点日，12-01 供次日策略生成；定时任务每日 06:00 生成次日预测并按日期整份替换。
-- ---------------------------------------------------------------------
INSERT INTO biz_load_forecast (forecast_date, forecast_time, load_mw, temperature, source, model_version, create_by, create_time, update_by, update_time, deleted)
WITH RECURSIVE slot_seq (n) AS (
    SELECT 0
    UNION ALL
    SELECT n + 1 FROM slot_seq WHERE n < 95
),
target_date (forecast_date, temp_factor, calendar_factor) AS (
    SELECT CAST('2026-11-29' AS DATE), 1.05, 1.00
    UNION ALL
    SELECT CAST('2026-11-30' AS DATE), 1.05, 1.00
    UNION ALL
    SELECT CAST('2026-12-01' AS DATE), 1.05, 1.00
),
history AS (
    SELECT DATE(stat_time) AS stat_date,
           HOUR(stat_time) AS stat_hour,
           (heat_supply_gj + (g_area_flow_kg + h_area_flow_kg) / 1000 * 2.8) / 3.6 AS load_mw
    FROM stat_run_data
    WHERE deleted = 0
      AND granularity = 'HOUR'
      AND stat_time >= '2026-11-02 00:00:00'
      AND stat_time < '2026-12-01 00:00:00'
)
SELECT t.forecast_date,
       DATE_ADD(t.forecast_date, INTERVAL (s.n * 15) MINUTE),
       ROUND(AVG(h.load_mw) * t.temp_factor * t.calendar_factor, 3),
       NULL,
       'MODEL',
       'RULE-28D-V1',
       0, NOW(), 0, NOW(), 0
FROM target_date t
CROSS JOIN slot_seq s
INNER JOIN history h
        ON h.stat_hour = FLOOR(s.n / 4)
       AND WEEKDAY(h.stat_date) = WEEKDAY(t.forecast_date)
       AND h.stat_date >= DATE_SUB(t.forecast_date, INTERVAL 28 DAY)
       AND h.stat_date < t.forecast_date
GROUP BY t.forecast_date, t.temp_factor, t.calendar_factor, s.n
ORDER BY t.forecast_date, s.n;

-- ---------------------------------------------------------------------
-- 调度策略：2026-11-30 的六条规则策略，全部为待确认状态
-- 时段口径：谷段蓄热 23:00-08:00、峰段放热 17:00-21:00、热泵优先 11:00-15:00、
-- 电锅炉停运 11:00-13:50（高价 ∩ 允许运行 22:00-13:50）、余热回收 06:00-08:00、
-- 联合运行 22:00-23:00（平价预蓄热，按峰段价差计收益）。预计收益为按 ADR-0007
-- 规则估算的演示值，实际运行时由 StrategyGenerator 重新计算，二者口径一致、数值随预测与电价变化。
-- ---------------------------------------------------------------------
INSERT INTO biz_dispatch_strategy (strategy_date, period_start, period_end, strategy_type, strategy_name, device_tags, expected_benefit, status, sort_no, remark, create_by, create_time, update_by, update_time, deleted)
VALUES ('2026-11-30', '23:00:00', '08:00:00', 'VALLEY_STORAGE', '谷段蓄热',
        '高温热泵机组,电极蒸汽锅炉,蓄热水罐', 2080.00, 'PENDING', 1,
        '谷/深谷时段蓄热，蓄热量取容量 1200 GJ 与谷段热量的较小值；电锅炉标签位于允许运行时段内',
        0, NOW(), 0, NOW(), 0),
       ('2026-11-30', '17:00:00', '21:00:00', 'PEAK_RELEASE', '峰段放热',
        '蓄热水罐,H 区板式换热器', 3230.00, 'PENDING', 2,
        '尖/峰时段放热，放热量取容量 1200 GJ、谷段蓄热量 92.50 GJ 与高价时段热量的较小值',
        0, NOW(), 0, NOW(), 0),
       ('2026-11-30', '11:00:00', '15:00:00', 'HEAT_PUMP_FIRST', '热泵优先',
        '高温热泵机组', 7420.00, 'PENDING', 3,
        '峰段热泵按额定容量 3200 kW 优先承担负荷；收益仅统计与电锅炉允许运行时段重叠的部分',
        0, NOW(), 0, NOW(), 0),
       ('2026-11-30', '11:00:00', '13:50:00', 'BOILER_STOP', '电锅炉停运',
        '电极蒸汽锅炉', 460.00, 'PENDING', 4,
        '位于电锅炉允许运行时段内的高价窗口，停运辅机 160 kW',
        0, NOW(), 0, NOW(), 0),
       ('2026-11-30', '06:00:00', '08:00:00', 'WASTE_HEAT_MAX', '余热回收最大化',
        '余热回收机组,H 区板式换热器', 91.00, 'PENDING', 5,
        '余热回收最大化，回收热量受机组额定功率 800 kW 约束',
        0, NOW(), 0, NOW(), 0),
       ('2026-11-30', '22:00:00', '23:00:00', 'JOINT_OPERATION', '联合运行',
        '蓄热水罐,电极蒸汽锅炉,高温热泵机组', 1600.00, 'PENDING', 6,
        '平价时段联合预蓄热，替代峰段锅炉产热，产汽量受额定 8 t/h 约束',
        0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- T+1 回看：2026-11-29 的预测热量与实际热量按同一口径汇总后落库
-- 预测热量 = Σ(15 分钟 MW × 0.9 GJ)，实际热量 = Σ(热泵供热量 + (G+H 区流量)/1000 × 2.8)
-- 偏差率 = (实际 − 预测) ÷ 预测；绝对偏差 ≤ 10% 可信，≤ 20% 存疑，其余不可信
-- ---------------------------------------------------------------------
INSERT INTO biz_forecast_review (review_date, predicted_heat_gj, actual_heat_gj, deviation_rate, conclusion, threshold, remark, create_by, create_time, update_by, update_time, deleted)
SELECT r.review_date,
       r.predicted_heat_gj,
       r.actual_heat_gj,
       ROUND((r.actual_heat_gj - r.predicted_heat_gj) / r.predicted_heat_gj, 4),
       CASE
           WHEN ABS((r.actual_heat_gj - r.predicted_heat_gj) / r.predicted_heat_gj) <= 0.10 THEN 'TRUSTED'
           WHEN ABS((r.actual_heat_gj - r.predicted_heat_gj) / r.predicted_heat_gj) <= 0.20 THEN 'DOUBTFUL'
           ELSE 'UNTRUSTED'
       END,
       0.1000,
       '预测 96 点 vs stat_run_data 小时行',
       0, NOW(), 0, NOW(), 0
FROM (
    SELECT CAST('2026-11-29' AS DATE) AS review_date,
           (SELECT ROUND(SUM(f.load_mw * 0.25 * 3.6), 2)
            FROM biz_load_forecast f
            WHERE f.deleted = 0
              AND f.source = 'MODEL'
              AND f.forecast_date = '2026-11-29') AS predicted_heat_gj,
           (SELECT ROUND(SUM(s.heat_supply_gj + (s.g_area_flow_kg + s.h_area_flow_kg) / 1000 * 2.8), 2)
            FROM stat_run_data s
            WHERE s.deleted = 0
              AND s.granularity = 'HOUR'
              AND s.stat_time >= '2026-11-29 00:00:00'
              AND s.stat_time < '2026-11-30 00:00:00') AS actual_heat_gj
) r
WHERE r.predicted_heat_gj > 0
  AND r.actual_heat_gj > 0;

-- ---------------------------------------------------------------------
-- 行业能效基准：运行总览与能效碳排共用的对照值，2026 年口径
-- 前三项为能效比值，供总览与碳排页对标；REDUCTION 为年度减碳目标（tCO2），
-- 供年度完成率与雷达图月度目标（年度目标 ÷ 12）使用，目标值可在本表调整。
-- ---------------------------------------------------------------------
INSERT INTO cfg_industry_benchmark (benchmark_year, metric_code, metric_name, unit, industry_avg, industry_advanced, target_value, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (2026, 'SYSTEM_COP', '系统综合能效', NULL, 3.1000, 4.2000, 3.6600, '运行总览 SCOP 对照', 0, NOW(), 0, NOW(), 0),
       (2026, 'HEAT_PUMP_COP', '热泵机组 COP', NULL, 3.6000, 4.6000, 4.2000, '运行总览热泵 COP 对照', 0, NOW(), 0, NOW(), 0),
       (2026, 'BOILER_EFFICIENCY', '电锅炉效率', NULL, 0.6500, 0.7500, 0.6930, '运行总览电锅炉效率对照', 0, NOW(), 0, NOW(), 0),
       (2026, 'REDUCTION', '年度减碳量', 'tCO2', NULL, NULL, 900.0000, '年度减碳目标，雷达图按 1/12 折算为月度目标', 0, NOW(), 0, NOW(), 0);

-- ---------------------------------------------------------------------
-- 能效碳排：月度能效与碳排放聚合种子
-- 由分时能耗日聚合与运行数据小时行按月汇总，保证年度指标可由月度数据求和或重算；
-- 系统电量只计热泵机组与循环泵，与 ADR-0005 的 SCOP 口径一致；
-- 余热回收贡献 = 月度供热量 × waste.heat.ratio（默认 0.30，暂无余热热量表）；
-- 基准排放 =（供热量 ÷ 天然气热值 + 电锅炉产汽量 × 冬/非冬系数 + 节约汽量 × 系数）× 2.16 ÷ 1000，
-- 实际排放 =（热泵 + 循环泵 + 电锅炉）电量 × 0.5703 ÷ 1000，减碳量等于两者之差；
-- 11 月至次年 3 月取冬季系数 78，其余取 72；月份仅覆盖种子数据所在的 2026-08 至 2026-11。
-- 生产环境由 CarbonMonthlyAggregateJob 按同一公式重算，本段只为空库演示提供初值。
-- ---------------------------------------------------------------------
INSERT INTO stat_monthly_efficiency (stat_month, heat_supply_gj, total_power_kwh, system_cop, waste_heat_gj, industry_avg_cop, industry_advanced_cop, create_by, create_time, update_by, update_time, deleted)
SELECT m.stat_month,
       m.heat_gj,
       m.system_kwh,
       ROUND(m.heat_gj / (m.system_kwh * 0.0036), 4),
       ROUND(m.heat_gj * w.ratio, 4),
       b.industry_avg,
       b.industry_advanced,
       0, NOW(), 0, NOW(), 0
FROM (
    SELECT e.stat_month,
           r.heat_gj,
           e.hp_kwh + e.cp_kwh AS system_kwh
    FROM (
        SELECT DATE_FORMAT(d.stat_date, '%Y-%m') AS stat_month,
               SUM(CASE WHEN t.type_code = 'HEAT_PUMP' THEN d.total_energy ELSE 0 END) AS hp_kwh,
               SUM(CASE WHEN t.type_code = 'CIRCULATOR' THEN d.total_energy ELSE 0 END) AS cp_kwh
        FROM stat_energy_sharing_daily d
        INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
        INNER JOIN dev_device_type t ON t.id = dev.type_id AND t.deleted = 0
        WHERE d.deleted = 0
          AND d.device_id > 0
        GROUP BY DATE_FORMAT(d.stat_date, '%Y-%m')
    ) e
    INNER JOIN (
        SELECT DATE_FORMAT(t.stat_time, '%Y-%m') AS stat_month,
               SUM(t.heat_supply_gj) AS heat_gj
        FROM stat_run_data t
        WHERE t.deleted = 0
          AND t.granularity = 'HOUR'
        GROUP BY DATE_FORMAT(t.stat_time, '%Y-%m')
    ) r ON r.stat_month = e.stat_month
) m
CROSS JOIN (
    SELECT CAST(param_value AS DECIMAL(10,4)) AS ratio
    FROM sys_param
    WHERE deleted = 0
      AND param_key = 'waste.heat.ratio'
) w
LEFT JOIN cfg_industry_benchmark b ON b.benchmark_year = 2026
    AND b.metric_code = 'SYSTEM_COP'
    AND b.deleted = 0;

INSERT INTO stat_carbon_accounting (stat_month, base_emission, actual_emission, reduction, gas_consumption, power_consumption, gas_factor, grid_factor, remark, create_by, create_time, update_by, update_time, deleted)
SELECT x.stat_month,
       x.base_emission,
       x.actual_emission,
       ROUND(x.base_emission - x.actual_emission, 4),
       x.gas_m3,
       x.power_kwh,
       2.1600,
       0.5703,
       '按月自动聚合：基准燃气量 × 天然气因子 − 外购电量 × 电网因子',
       0, NOW(), 0, NOW(), 0
FROM (
    SELECT y.stat_month,
           y.gas_m3,
           y.power_kwh,
           ROUND(y.gas_m3 * 2.16 / 1000, 4) AS base_emission,
           ROUND(y.power_kwh * 0.5703 / 1000, 4) AS actual_emission
    FROM (
        SELECT e.stat_month,
               ROUND(e.heat_supply_gj / 0.03898
                   + (r.boiler_steam_t + r.h_steam_t * (0.12 - 0.07))
                     * (CASE WHEN RIGHT(e.stat_month, 2) IN ('01', '02', '03', '11', '12')
                             THEN 78.00 ELSE 72.00 END), 4) AS gas_m3,
               e.total_power_kwh + b.boiler_kwh AS power_kwh
        FROM stat_monthly_efficiency e
        INNER JOIN (
            SELECT DATE_FORMAT(t.stat_time, '%Y-%m') AS stat_month,
                   SUM(t.boiler_flow_kg) / 1000 AS boiler_steam_t,
                   SUM(t.h_area_flow_kg) / 1000 AS h_steam_t
            FROM stat_run_data t
            WHERE t.deleted = 0
              AND t.granularity = 'HOUR'
            GROUP BY DATE_FORMAT(t.stat_time, '%Y-%m')
        ) r ON r.stat_month = e.stat_month
        INNER JOIN (
            SELECT DATE_FORMAT(d.stat_date, '%Y-%m') AS stat_month,
                   SUM(d.total_energy) AS boiler_kwh
            FROM stat_energy_sharing_daily d
            INNER JOIN dev_device dev ON dev.id = d.device_id AND dev.deleted = 0
            INNER JOIN dev_device_type t ON t.id = dev.type_id AND t.deleted = 0
            WHERE d.deleted = 0
              AND d.device_id > 0
              AND t.type_code = 'BOILER'
            GROUP BY DATE_FORMAT(d.stat_date, '%Y-%m')
        ) b ON b.stat_month = e.stat_month
        WHERE e.deleted = 0
    ) y
) x;

-- ---------------------------------------------------------------------
-- 设备健康：评分规则与评估种子
-- 权重与低分阈值按设备类型写入 ops_health_rule（参数配置），全局低分阈值
-- health.low.score.threshold 已在通用参数中写入 70。
-- 评估覆盖健康页四个类型共 11 台设备：热泵 2、锅炉 2（含辅机）、循环泵 6、余热回收 1。
-- 数值与 HealthScoreCalculator 的公式一致：运行时长 25/20、启停 25、效率 30/25、
-- 振动电流 20/30 加权；循环泵振动权重更高，故启停与电流偏高的 3#-1 落入低分。
-- 低于 70 的 3#-1 与电极蒸汽锅炉用于演示置顶预警卡与一键转工单。
-- 另按前 6 天生成历史行，供详情页趋势图展示；历史行只复制特征与分数，不写评分明细。
-- current_value 按额定电流百分比记录，便于不同功率设备共用一套劣化判定。
-- ---------------------------------------------------------------------
INSERT INTO ops_health_rule (device_type_id, rule_name, runtime_weight, startstop_weight, efficiency_weight, vibration_weight, low_score_threshold, remaining_life_base_years, enabled, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '热泵机组健康评分规则', 25.00, 25.00, 30.00, 20.00, 70.00, 15.00, 1, '效率劣化权重最高，其次为运行时长与启停', 0, NOW(), 0, NOW(), 0),
       (2, '锅炉健康评分规则', 25.00, 25.00, 30.00, 20.00, 70.00, 15.00, 1, '电极蒸汽锅炉与辅机共用，重点看效率与振动', 0, NOW(), 0, NOW(), 0),
       (3, '循环泵健康评分规则', 20.00, 25.00, 25.00, 30.00, 70.00, 12.00, 1, '振动电流权重最高，启停频繁的泵组更敏感', 0, NOW(), 0, NOW(), 0),
       (4, '余热回收健康评分规则', 25.00, 25.00, 30.00, 20.00, 70.00, 15.00, 1, '换热面结垢与流量不足优先反映在效率与振动', 0, NOW(), 0, NOW(), 0);

INSERT INTO ops_device_health (device_id, assess_date, health_score, efficiency_current, efficiency_rated, running_hours, start_stop_count, vibration, current_value, remaining_life_years, suggestion, low_score_warning, assess_detail, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '2026-11-30', 85.20, 0.8000, 0.8500, 19680.00, 18400, 3.2000, 78.0000, 8.3, '运行状态正常，建议按季度巡检，重点检查轴承、机械密封与叶轮。', 0,
        JSON_OBJECT('runtimeScore', 81.28, 'startStopScore', 61.67, 'efficiencyScore', 94.12, 'vibrationScore', 100.00, 'runtimeWeight', 20.00, 'startStopWeight', 25.00, 'efficiencyWeight', 25.00, 'vibrationWeight', 30.00, 'degradation', '运行时长、启停次数、效率与振动电流均在正常区间，无明显劣化'),
        0, NOW(), 0, NOW(), 0),
       (2, '2026-11-30', 85.76, 0.8100, 0.8500, 19680.00, 17900, 3.3000, 79.0000, 8.4, '运行状态正常，建议与 6#-1 轮换运行以均衡磨损。', 0,
        JSON_OBJECT('runtimeScore', 81.28, 'startStopScore', 62.71, 'efficiencyScore', 95.29, 'vibrationScore', 100.00, 'runtimeWeight', 20.00, 'startStopWeight', 25.00, 'efficiencyWeight', 25.00, 'vibrationWeight', 30.00, 'degradation', '运行时长、启停次数、效率与振动电流均在正常区间，无明显劣化'),
        0, NOW(), 0, NOW(), 0),
       (3, '2026-11-30', 67.89, 0.6800, 0.7800, 19680.00, 21000, 5.8000, 128.0000, 6.6, '健康分低于预警阈值，建议立即安排检修并复测关键特征，重点检查轴承、机械密封与叶轮。', 1,
        JSON_OBJECT('runtimeScore', 81.28, 'startStopScore', 56.25, 'efficiencyScore', 87.18, 'vibrationScore', 52.59, 'runtimeWeight', 20.00, 'startStopWeight', 25.00, 'efficiencyWeight', 25.00, 'vibrationWeight', 30.00, 'degradation', '效率低于额定值 12.82%；振动 5.80 mm/s、电流负载 128.00% 偏离参考值，建议重点关注轴承、机械密封与叶轮。'),
        0, NOW(), 0, NOW(), 0),
       (4, '2026-11-30', 84.33, 0.7500, 0.8000, 19680.00, 19900, 3.8000, 88.0000, 8.2, '存在劣化趋势，建议列入本季检修计划，重点检查轴承、机械密封与叶轮。', 0,
        JSON_OBJECT('runtimeScore', 81.28, 'startStopScore', 58.54, 'efficiencyScore', 93.75, 'vibrationScore', 100.00, 'runtimeWeight', 20.00, 'startStopWeight', 25.00, 'efficiencyWeight', 25.00, 'vibrationWeight', 30.00, 'degradation', '累计启停 19900 次，超出设计基线，建议重点关注轴承、机械密封与叶轮。'),
        0, NOW(), 0, NOW(), 0),
       (5, '2026-11-30', 86.07, 0.7400, 0.7800, 19680.00, 17100, 4.2000, 82.0000, 8.4, '运行状态正常，建议按季度巡检，重点检查轴承、机械密封与叶轮。', 0,
        JSON_OBJECT('runtimeScore', 81.28, 'startStopScore', 64.38, 'efficiencyScore', 94.87, 'vibrationScore', 100.00, 'runtimeWeight', 20.00, 'startStopWeight', 25.00, 'efficiencyWeight', 25.00, 'vibrationWeight', 30.00, 'degradation', '运行时长、启停次数、效率与振动电流均在正常区间，无明显劣化'),
        0, NOW(), 0, NOW(), 0),
       (6, '2026-11-30', 85.90, 0.7300, 0.7800, 19680.00, 16800, 4.4000, 84.0000, 8.4, '运行状态正常，建议关注振动趋势并按计划保养。', 0,
        JSON_OBJECT('runtimeScore', 81.28, 'startStopScore', 65.00, 'efficiencyScore', 93.59, 'vibrationScore', 100.00, 'runtimeWeight', 20.00, 'startStopWeight', 25.00, 'efficiencyWeight', 25.00, 'vibrationWeight', 30.00, 'degradation', '运行时长、启停次数、效率与振动电流均在正常区间，无明显劣化'),
        0, NOW(), 0, NOW(), 0),
       (7, '2026-11-30', 59.11, 0.6930, 0.7500, 18960.00, 11870, 8.5000, 77.0000, 7.6, '健康分低于预警阈值，建议立即安排检修并复测关键特征，重点检查电极、给水系统与振动。', 1,
        JSON_OBJECT('runtimeScore', 85.57, 'startStopScore', 0.00, 'efficiencyScore', 92.40, 'vibrationScore', 50.00, 'runtimeWeight', 25.00, 'startStopWeight', 25.00, 'efficiencyWeight', 30.00, 'vibrationWeight', 20.00, 'degradation', '累计启停 11870 次，超出设计基线；效率低于额定值 7.60%；振动 8.50 mm/s、电流负载 77.00% 偏离参考值，建议重点关注电极、给水系统与振动。'),
        0, NOW(), 0, NOW(), 0),
       (8, '2026-11-30', 92.24, 4.4000, 4.6000, 19480.00, 198, 1.8000, 82.5000, 11.8, '运行状态正常，建议按季度巡检，重点检查换热器、冷媒量与压缩机。', 0,
        JSON_OBJECT('runtimeScore', 85.18, 'startStopScore', 89.00, 'efficiencyScore', 95.65, 'vibrationScore', 100.00, 'runtimeWeight', 25.00, 'startStopWeight', 25.00, 'efficiencyWeight', 30.00, 'vibrationWeight', 20.00, 'degradation', '运行时长、启停次数、效率与振动电流均在正常区间，无明显劣化'),
        0, NOW(), 0, NOW(), 0),
       (9, '2026-11-30', 77.18, 0.7200, 0.8200, 18960.00, 3200, 4.2000, 86.7000, 9.9, '存在劣化趋势，建议列入本季检修计划，重点检查电极、给水系统与振动。', 0,
        JSON_OBJECT('runtimeScore', 85.57, 'startStopScore', 64.44, 'efficiencyScore', 87.80, 'vibrationScore', 66.67, 'runtimeWeight', 25.00, 'startStopWeight', 25.00, 'efficiencyWeight', 30.00, 'vibrationWeight', 20.00, 'degradation', '效率低于额定值 12.20%；振动 4.20 mm/s、电流负载 86.70% 偏离参考值，建议重点关注电极、给水系统与振动。'),
        0, NOW(), 0, NOW(), 0),
       (10, '2026-11-30', 74.96, 0.6800, 0.7800, 19440.00, 3600, 4.6000, 94.0000, 9.6, '存在劣化趋势，建议列入本季检修计划，重点检查换热面积灰与水流量。', 0,
        JSON_OBJECT('runtimeScore', 85.21, 'startStopScore', 40.00, 'efficiencyScore', 87.18, 'vibrationScore', 87.50, 'runtimeWeight', 25.00, 'startStopWeight', 25.00, 'efficiencyWeight', 30.00, 'vibrationWeight', 20.00, 'degradation', '累计启停 3600 次，超出设计基线；效率低于额定值 12.82%，建议重点关注换热面积灰与水流量。'),
        0, NOW(), 0, NOW(), 0),
       (17, '2026-11-30', 80.53, 4.1000, 4.6000, 19480.00, 900, 3.0000, 0.0000, 10.3, '存在劣化趋势，建议列入本季检修计划，重点检查换热器、冷媒量与压缩机。', 0,
        JSON_OBJECT('runtimeScore', 85.18, 'startStopScore', 50.00, 'efficiencyScore', 89.13, 'vibrationScore', 100.00, 'runtimeWeight', 25.00, 'startStopWeight', 25.00, 'efficiencyWeight', 30.00, 'vibrationWeight', 20.00, 'degradation', '累计启停 900 次，超出设计基线；效率低于额定值 10.87%，建议重点关注换热器、冷媒量与压缩机。'),
        0, NOW(), 0, NOW(), 0);

-- 前 6 天历史评估：分数随日期回退略高，运行时长与启停次数略低，
-- 用于详情页趋势；评分明细留空，详情页按最新行明细或特征快照展示。
INSERT INTO ops_device_health (device_id, assess_date, health_score, efficiency_current, efficiency_rated, running_hours, start_stop_count, vibration, current_value, remaining_life_years, suggestion, low_score_warning, assess_detail, create_by, create_time, update_by, update_time, deleted)
SELECT h.device_id,
       DATE_SUB(h.assess_date, INTERVAL d.n DAY),
       LEAST(99.00, h.health_score + d.n * 0.50),
       h.efficiency_current,
       h.efficiency_rated,
       GREATEST(0, h.running_hours - d.n * 24),
       GREATEST(0, h.start_stop_count - d.n * 8),
       h.vibration,
       h.current_value,
       GREATEST(0, h.remaining_life_years + d.n * 0.05),
       h.suggestion,
       CASE WHEN LEAST(99.00, h.health_score + d.n * 0.50) < 70 THEN 1 ELSE 0 END,
       NULL,
       0, NOW(), 0, NOW(), 0
FROM (SELECT device_id, assess_date, health_score, efficiency_current, efficiency_rated,
             running_hours, start_stop_count, vibration, current_value, remaining_life_years, suggestion
      FROM ops_device_health
      WHERE assess_date = '2026-11-30' AND deleted = 0) h
CROSS JOIN (SELECT 1 AS n
            UNION ALL SELECT 2
            UNION ALL SELECT 3
            UNION ALL SELECT 4
            UNION ALL SELECT 5
            UNION ALL SELECT 6) d;

-- ---------------------------------------------------------------------
-- 设备运维：告警与抑制种子
-- 统计口径：设备告警 12 = 已处理 8 + 处理中 3 + 未处理 1；今日三项按运行当天
-- （2026-11-30）计为 0，与原型图一致。未处理的备用热泵绝缘告警用于演示铃铛与确认动作；
-- 3 号告警被设备级抑制覆盖，实时列表不展示、历史列表仍可追溯。
-- 抑制状态只落 ACTIVE，列表按生效期推导“生效中/待生效/已过期”。
-- ---------------------------------------------------------------------
INSERT INTO ops_alarm (id, alarm_no, device_id, device_name, point_id, alarm_content, alarm_type, alarm_level, status, trigger_value, threshold_value, alarm_time, confirm_by, confirm_time, handle_by, handle_time, handle_remark, suppressed, create_by, create_time, update_by, update_time, deleted)
VALUES (1, 'ALM20260920001', 11, '蓄热水罐', NULL, '水箱高液位报警，请关闭热泵系统并启动排水', 'THRESHOLD', 'CRITICAL', 'PROCESSING', 5.2000, 5.0000, '2026-09-20 10:28:31', 3, '2026-09-20 10:30:12', NULL, NULL, NULL, 0, 0, '2026-09-20 10:28:31', 3, '2026-09-20 10:30:12', 0),
       (2, 'ALM20260921001', 11, '蓄热水罐', NULL, '水箱低液位预警，请检查补水阀与液位计', 'THRESHOLD', 'MAJOR', 'PROCESSING', 0.8500, 1.0000, '2026-09-21 08:12:45', 3, '2026-09-21 08:15:20', NULL, NULL, NULL, 0, 0, '2026-09-21 08:12:45', 3, '2026-09-21 08:15:20', 0),
       (3, 'ALM20261008001', 8, '高温热泵机组', NULL, '压缩机排气温度接近上限，请检查冷媒量', 'THRESHOLD', 'MAJOR', 'PROCESSING', 78.6000, 80.0000, '2026-10-08 14:05:12', 3, '2026-10-08 14:10:05', NULL, NULL, NULL, 1, 0, '2026-10-08 14:05:12', 3, '2026-10-08 14:10:05', 0),
       (4, 'ALM20260812001', 7, '电极蒸汽锅炉', NULL, '电极电流不平衡度超限，请检查电极与供电回路', 'THRESHOLD', 'MAJOR', 'HANDLED', 8.4000, 5.0000, '2026-08-12 09:31:20', 3, '2026-08-12 09:35:10', 3, '2026-08-12 10:20:44', '已调整电极接线并复测，不平衡度恢复正常', 0, 0, '2026-08-12 09:31:20', 3, '2026-08-12 10:20:44', 0),
       (5, 'ALM20260819001', 10, '余热回收机组', NULL, '烟气出口温度偏低，余热回收效率下降', 'THRESHOLD', 'MINOR', 'HANDLED', 92.0000, 110.0000, '2026-08-19 15:02:11', 3, '2026-08-19 15:05:36', 3, '2026-08-19 16:20:18', '清理换热面积灰后恢复', 0, 0, '2026-08-19 15:02:11', 3, '2026-08-19 16:20:18', 0),
       (6, 'ALM20260903001', 1, '循环泵机组 6#-1', NULL, '电机振动值超限，请检查联轴器与轴承', 'THRESHOLD', 'MAJOR', 'HANDLED', 6.8000, 4.5000, '2026-09-03 11:18:44', 3, '2026-09-03 11:22:09', 3, '2026-09-03 13:40:27', '更换联轴器弹性垫', 0, 0, '2026-09-03 11:18:44', 3, '2026-09-03 13:40:27', 0),
       (7, 'ALM20260911001', 3, '循环泵机组 3#-1', NULL, '变频器通讯中断', 'COMMUNICATION', 'CRITICAL', 'HANDLED', NULL, NULL, '2026-09-11 07:45:09', 3, '2026-09-11 07:48:31', 3, '2026-09-11 08:30:52', '重启通讯模块并紧固网线', 0, 0, '2026-09-11 07:45:09', 3, '2026-09-11 08:30:52', 0),
       (8, 'ALM20260927001', 15, 'G 区板式换热器', NULL, '二次侧供回水温差偏小，请检查换热面结垢', 'STATE', 'MINOR', 'HANDLED', 6.2000, 8.0000, '2026-09-27 13:26:35', 3, '2026-09-27 13:30:12', 3, '2026-09-27 15:10:40', '安排化学清洗，观察一周', 0, 0, '2026-09-27 13:26:35', 3, '2026-09-27 15:10:40', 0),
       (9, 'ALM20261015001', 16, 'H 区板式换热器', NULL, '二次侧压力波动异常', 'STATE', 'MINOR', 'HANDLED', 0.3200, 0.2500, '2026-10-15 16:40:52', 3, '2026-10-15 16:45:18', 3, '2026-10-15 17:30:06', '排气后压力稳定', 0, 0, '2026-10-15 16:40:52', 3, '2026-10-15 17:30:06', 0),
       (10, 'ALM20261105001', 9, '电极蒸汽锅炉辅机', NULL, '给水泵出口压力低', 'THRESHOLD', 'MAJOR', 'HANDLED', 0.6800, 0.8000, '2026-11-05 05:58:17', 3, '2026-11-05 06:02:44', 3, '2026-11-05 06:50:21', '清理入口滤网', 0, 0, '2026-11-05 05:58:17', 3, '2026-11-05 06:50:21', 0),
       (11, 'ALM20261118001', 11, '蓄热水罐', NULL, '液位计信号跳变', 'COMMUNICATION', 'MINOR', 'HANDLED', NULL, NULL, '2026-11-18 21:10:03', 3, '2026-11-18 21:12:35', 3, '2026-11-18 22:05:48', '更换液位计信号线', 0, 0, '2026-11-18 21:10:03', 3, '2026-11-18 22:05:48', 0),
       (12, 'ALM20261129001', 17, '高温热泵机组（备用）', NULL, '备用机组绝缘电阻偏低，请安排检查', 'SYSTEM', 'MAJOR', 'UNHANDLED', 0.8000, 1.0000, '2026-11-29 19:42:26', NULL, NULL, NULL, NULL, NULL, 0, 0, '2026-11-29 19:42:26', 0, '2026-11-29 19:42:26', 0);

INSERT INTO ops_alarm_suppress (id, rule_id, device_id, alarm_id, suppress_reason, effective_start, effective_end, status, operator_id, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, NULL, 8, NULL, '压缩机排温传感器偶发跳变，待备件更换', '2026-10-01 00:00:00', '2026-12-31 23:59:59', 'ACTIVE', 3, '设备级抑制，覆盖高温热泵机组全部活跃告警', 3, '2026-10-01 09:15:00', 3, '2026-10-01 09:15:00', 0),
       (2, NULL, 17, NULL, '备用热泵调试期间暂停提醒', '2026-11-01 00:00:00', '2026-11-15 23:59:59', 'ACTIVE', 3, '演示窗口已过期的抑制：同一设备 11-29 的新告警仍进入实时列表', 3, '2026-11-01 09:10:00', 3, '2026-11-01 09:10:00', 0);

-- ---------------------------------------------------------------------
-- 设备运维：维保工单种子
-- 26 条工单全部落在 2026-11，对应“本月工单数 26”；已闭环 22 条，闭环率
-- 22/26 = 84%（向下取整）；22 条闭环成本合计 127.6h，平均 5.8h；
-- 未闭环超时 2 条（11-25、11-26 创建），其余未闭环工单时限在未来。
-- 看板分布：待接单 1 / 处理中 2 / 待验收 1 / 已闭环 22；
-- 来源分布：手动 14 / 健康预警 6 / 告警转工单 6。
-- 工单流转记录：26 条创建 + 25 条接单 + 24 条提交验收 + 22 条闭环 +
-- 4 条开始处理 + 1 条验收退回 = 102 条。其中 26 号工单演示一次“提交验收 →
-- 退回 → 重新处理 → 再次提交”，其余已闭环工单按 创建→接单→提交→闭环 留痕。
-- 附件不灌种子：附件目录为运行时本地文件，由上传接口生成，避免元数据指向不存在的文件。
-- ---------------------------------------------------------------------
INSERT INTO ops_work_order (id, order_no, device_id, device_name, order_source, title, description, status, priority, assignee, creator_id, creator_name, deadline, accept_time, finish_time, close_time, cost_hours, overdue_flag, remark, create_by, create_time, update_by, update_time, deleted)
VALUES
       (1, 'GD-20261101-001', 8, '高温热泵机组', 'HEALTH_WARNING', '高温热泵机组 COP 衰减处理', 'COP 衰减超限，清洗换热器并复测换热效率', 'CLOSED', 'HIGH', '张伟', 3, '李运维', '2026-11-04 18:00:00', '2026-11-01 10:05:00', '2026-11-01 17:05:00', '2026-11-01 18:05:00', 8.00, 0, NULL, 3, '2026-11-01 09:05:00', 3, '2026-11-01 18:05:00', 0),
       (2, 'GD-20261102-001', 11, '蓄热水罐', 'MANUAL', '蓄热水罐 液位计校准', '液位显示偏差约 3%，执行传感器校准并复核', 'CLOSED', 'NORMAL', '王芳', 3, '李运维', '2026-11-05 18:00:00', '2026-11-02 10:40:00', '2026-11-02 14:40:00', '2026-11-02 15:40:00', 5.00, 0, NULL, 3, '2026-11-02 09:40:00', 3, '2026-11-02 15:40:00', 0),
       (3, 'GD-20261103-001', 17, '高温热泵机组（备用）', 'HEALTH_WARNING', '备用热泵 绝缘电阻检查', '备用机组绝缘电阻偏低，检查电缆与接线端子', 'CLOSED', 'HIGH', '李强', 3, '李运维', '2026-11-06 18:00:00', '2026-11-03 11:15:00', '2026-11-03 18:15:00', '2026-11-03 19:15:00', 8.00, 0, NULL, 3, '2026-11-03 10:15:00', 3, '2026-11-03 19:15:00', 0),
       (4, 'GD-20261104-001', 3, '循环泵机组 3#-1', 'ALARM_CONVERT', '循环泵3#-1 振动超标处理', '变频运行振动持续偏高，更换轴承并检查机械密封', 'CLOSED', 'HIGH', '张伟', 3, '李运维', '2026-11-07 18:00:00', '2026-11-04 11:50:00', '2026-11-04 16:50:00', '2026-11-04 17:50:00', 6.00, 0, NULL, 3, '2026-11-04 10:50:00', 3, '2026-11-04 17:50:00', 0),
       (5, 'GD-20261105-001', 7, '电极蒸汽锅炉', 'MANUAL', '电极蒸汽锅炉 电极检查', '谷电加热段出力偏低，检查电极与给水系统', 'CLOSED', 'NORMAL', '刘洋', 2, '张值长', '2026-11-08 18:00:00', '2026-11-05 12:25:00', '2026-11-05 16:25:00', '2026-11-05 17:25:00', 5.00, 0, NULL, 2, '2026-11-05 11:25:00', 2, '2026-11-05 17:25:00', 0),
       (6, 'GD-20261106-001', 1, '循环泵机组 6#-1', 'ALARM_CONVERT', '循环泵6#-1 联轴器更换', '电机振动值超限，更换联轴器弹性垫并复测', 'CLOSED', 'NORMAL', '陈静', 3, '李运维', '2026-11-09 18:00:00', '2026-11-06 13:00:00', '2026-11-06 17:18:00', '2026-11-06 18:18:00', 5.30, 0, NULL, 3, '2026-11-06 12:00:00', 3, '2026-11-06 18:18:00', 0),
       (7, 'GD-20261107-001', 10, '余热回收机组', 'MANUAL', '余热回收机组 换热面积灰清理', '烟气出口温度偏低，清理换热面积灰后恢复', 'CLOSED', 'NORMAL', '赵磊', 3, '李运维', '2026-11-10 18:00:00', '2026-11-07 13:35:00', '2026-11-07 20:35:00', '2026-11-07 21:35:00', 8.00, 0, NULL, 3, '2026-11-07 12:35:00', 3, '2026-11-07 21:35:00', 0),
       (8, 'GD-20261108-001', 9, '电极蒸汽锅炉辅机', 'MANUAL', '锅炉辅机 给水泵滤网清理', '给水泵出口压力低，清理入口滤网并试运', 'CLOSED', 'LOW', '孙涛', 3, '李运维', '2026-11-11 18:00:00', '2026-11-08 14:10:00', '2026-11-08 18:10:00', '2026-11-08 19:10:00', 5.00, 0, NULL, 3, '2026-11-08 13:10:00', 3, '2026-11-08 19:10:00', 0),
       (9, 'GD-20261109-001', 15, 'G 区板式换热器', 'MANUAL', 'G区换热器 化学清洗', '二次侧供回水温差偏小，安排化学清洗', 'CLOSED', 'NORMAL', '王芳', 3, '李运维', '2026-11-12 18:00:00', '2026-11-09 14:45:00', '2026-11-09 19:45:00', '2026-11-09 20:45:00', 6.00, 0, NULL, 3, '2026-11-09 13:45:00', 3, '2026-11-09 20:45:00', 0),
       (10, 'GD-20261110-001', 16, 'H 区板式换热器', 'ALARM_CONVERT', 'H区换热器 压力波动处理', '二次侧压力波动异常，排气后压力恢复稳定', 'CLOSED', 'NORMAL', '李强', 2, '张值长', '2026-11-13 18:00:00', '2026-11-10 15:20:00', '2026-11-10 19:20:00', '2026-11-10 20:20:00', 5.00, 0, NULL, 2, '2026-11-10 14:20:00', 2, '2026-11-10 20:20:00', 0),
       (11, 'GD-20261111-001', 8, '高温热泵机组', 'MANUAL', '高温热泵 冷媒补充', '排气温度接近上限，补充冷媒并完成检漏', 'CLOSED', 'NORMAL', '张伟', 3, '李运维', '2026-11-14 18:00:00', '2026-11-11 15:55:00', '2026-11-11 19:55:00', '2026-11-11 20:55:00', 5.00, 0, NULL, 3, '2026-11-11 14:55:00', 3, '2026-11-11 20:55:00', 0),
       (12, 'GD-20261112-001', 3, '循环泵机组 3#-1', 'HEALTH_WARNING', '循环泵3#-1 机械密封更换', '电流与振动持续偏高，更换机械密封', 'CLOSED', 'HIGH', '张伟', 3, '李运维', '2026-11-15 18:00:00', '2026-11-12 16:30:00', '2026-11-12 23:30:00', '2026-11-13 00:30:00', 8.00, 0, NULL, 3, '2026-11-12 15:30:00', 3, '2026-11-13 00:30:00', 0),
       (13, 'GD-20261113-001', 7, '电极蒸汽锅炉', 'MANUAL', '电极蒸汽锅炉 给水调节阀检修', '给水流量波动，检修调节阀执行机构', 'CLOSED', 'NORMAL', '刘洋', 3, '李运维', '2026-11-16 18:00:00', '2026-11-13 17:05:00', '2026-11-13 21:05:00', '2026-11-13 22:05:00', 5.00, 0, NULL, 3, '2026-11-13 16:05:00', 3, '2026-11-13 22:05:00', 0),
       (14, 'GD-20261114-001', 11, '蓄热水罐', 'MANUAL', '蓄热水罐 补水阀检查', '低液位预警，检查补水阀与液位计', 'CLOSED', 'LOW', '王芳', 3, '李运维', '2026-11-17 18:00:00', '2026-11-14 09:40:00', '2026-11-14 13:40:00', '2026-11-14 14:40:00', 5.00, 0, NULL, 3, '2026-11-14 08:40:00', 3, '2026-11-14 14:40:00', 0),
       (15, 'GD-20261115-001', 6, '循环泵机组 4#-2', 'ALARM_CONVERT', '循环泵4#-2 变频器散热处理', '变频器过热降频，清理风道并更换散热风扇', 'CLOSED', 'HIGH', '陈静', 2, '张值长', '2026-11-18 18:00:00', '2026-11-15 10:15:00', '2026-11-15 15:15:00', '2026-11-15 16:15:00', 6.00, 0, NULL, 2, '2026-11-15 09:15:00', 2, '2026-11-15 16:15:00', 0),
       (16, 'GD-20261116-001', 9, '电极蒸汽锅炉辅机', 'MANUAL', '锅炉辅机 风机轴承润滑', '风机振动偏高，补充润滑脂并复测', 'CLOSED', 'NORMAL', '孙涛', 3, '李运维', '2026-11-19 18:00:00', '2026-11-16 10:50:00', '2026-11-16 14:50:00', '2026-11-16 15:50:00', 5.00, 0, NULL, 3, '2026-11-16 09:50:00', 3, '2026-11-16 15:50:00', 0),
       (17, 'GD-20261117-001', 2, '循环泵机组 6#-2', 'MANUAL', '循环泵6#-2 电机绝缘测试', '季度保养，测量电机绝缘并记录归档', 'CLOSED', 'NORMAL', '赵磊', 3, '李运维', '2026-11-20 18:00:00', '2026-11-17 11:25:00', '2026-11-17 15:25:00', '2026-11-17 16:25:00', 5.00, 0, NULL, 3, '2026-11-17 10:25:00', 3, '2026-11-17 16:25:00', 0),
       (18, 'GD-20261118-001', 4, '循环泵机组 3#-2', 'MANUAL', '循环泵3#-2 轴承检查', '运行声音异常，检查轴承游隙并调整', 'CLOSED', 'LOW', '陈静', 3, '李运维', '2026-11-21 18:00:00', '2026-11-18 12:00:00', '2026-11-18 16:00:00', '2026-11-18 17:00:00', 5.00, 0, NULL, 3, '2026-11-18 11:00:00', 3, '2026-11-18 17:00:00', 0),
       (19, 'GD-20261119-001', 5, '循环泵机组 4#-1', 'ALARM_CONVERT', '循环泵4#-1 出口压力异常', '出口压力波动，检查止回阀与压力变送器', 'CLOSED', 'NORMAL', '赵磊', 3, '李运维', '2026-11-22 18:00:00', '2026-11-19 12:35:00', '2026-11-19 16:53:00', '2026-11-19 17:53:00', 5.30, 0, NULL, 3, '2026-11-19 11:35:00', 3, '2026-11-19 17:53:00', 0),
       (20, 'GD-20261120-001', 8, '高温热泵机组', 'HEALTH_WARNING', '高温热泵 压缩机振动处理', '压缩机振动上升，检查减振垫与管路应力', 'CLOSED', 'HIGH', '张伟', 2, '张值长', '2026-11-23 18:00:00', '2026-11-20 13:10:00', '2026-11-20 18:10:00', '2026-11-20 19:10:00', 6.00, 0, NULL, 2, '2026-11-20 12:10:00', 2, '2026-11-20 19:10:00', 0),
       (21, 'GD-20261121-001', 15, 'G 区板式换热器', 'MANUAL', 'G区换热器 密封垫更换', '法兰渗漏，更换密封垫并按对角紧固', 'CLOSED', 'NORMAL', '王芳', 3, '李运维', '2026-11-24 18:00:00', '2026-11-21 13:45:00', '2026-11-21 17:45:00', '2026-11-21 18:45:00', 5.00, 0, NULL, 3, '2026-11-21 12:45:00', 3, '2026-11-21 18:45:00', 0),
       (22, 'GD-20261122-001', 7, '电极蒸汽锅炉', 'HEALTH_WARNING', '电极蒸汽锅炉 效率恢复', '效率低于额定值，检查电极与烟道后复测', 'CLOSED', 'HIGH', '刘洋', 3, '李运维', '2026-11-25 18:00:00', '2026-11-22 14:20:00', '2026-11-22 19:20:00', '2026-11-22 20:20:00', 6.00, 0, NULL, 3, '2026-11-22 13:20:00', 3, '2026-11-22 20:20:00', 0),
       (23, 'GD-20261123-001', 11, '蓄热水罐', 'MANUAL', '蓄热水罐 保温层修补', '罐体局部散热偏高，安排保温层修补', 'PROCESSING', 'NORMAL', '孙涛', 3, '李运维', '2026-12-03 18:00:00', '2026-11-23 14:55:00', NULL, NULL, NULL, 0, NULL, 3, '2026-11-23 13:55:00', 3, '2026-11-23 14:55:00', 0),
       (24, 'GD-20261124-001', 1, '循环泵机组 6#-1', 'MANUAL', '循环泵6#-1 季度保养', '季度例行保养，检查润滑油与联轴器', 'PROCESSING', 'LOW', '赵磊', 3, '李运维', '2026-12-05 18:00:00', '2026-11-24 15:30:00', NULL, NULL, NULL, 0, NULL, 3, '2026-11-24 14:30:00', 3, '2026-11-24 15:30:00', 0),
       (25, 'GD-20261125-001', 8, '高温热泵机组', 'HEALTH_WARNING', '高温热泵 冷凝器清洗', 'COP 连续三日低于阈值，清洗冷凝器并复测', 'PENDING', 'HIGH', '张伟', 2, '张值长', '2026-11-28 18:00:00', NULL, NULL, NULL, NULL, 1, NULL, 2, '2026-11-25 15:05:00', 2, '2026-11-25 15:05:00', 0),
       (26, 'GD-20261126-001', 17, '高温热泵机组（备用）', 'ALARM_CONVERT', '备用热泵 绝缘故障处理', '绝缘电阻偏低，已完成电缆更换，等待验收', 'PENDING_ACCEPTANCE', 'HIGH', '李强', 3, '李运维', '2026-11-30 12:00:00', '2026-11-26 16:40:00', '2026-11-26 21:40:00', NULL, NULL, 1, NULL, 3, '2026-11-26 15:40:00', 3, '2026-11-26 21:40:00', 0);

INSERT INTO ops_work_order_flow (order_id, action, from_status, to_status, operator_id, operator_name, operate_time, remark, create_by, create_time, update_by, update_time, deleted)
SELECT id, 'CREATE', NULL, 'PENDING', creator_id, creator_name, create_time, NULL,
       creator_id, create_time, creator_id, create_time, 0
FROM ops_work_order
ORDER BY id;

INSERT INTO ops_work_order_flow (order_id, action, from_status, to_status, operator_id, operator_name, operate_time, remark, create_by, create_time, update_by, update_time, deleted)
SELECT id, 'ACCEPT', 'PENDING', 'PROCESSING', creator_id, creator_name, accept_time, NULL,
       creator_id, accept_time, creator_id, accept_time, 0
FROM ops_work_order
WHERE accept_time IS NOT NULL
ORDER BY id;

-- 处理中的 23/24 与待验收的 26 演示“开始处理”动作；26 号在退回后还会再开始一次。
INSERT INTO ops_work_order_flow (order_id, action, from_status, to_status, operator_id, operator_name, operate_time, remark, create_by, create_time, update_by, update_time, deleted)
SELECT id, 'PROCESS', 'PROCESSING', 'PROCESSING', 3, '李运维',
       DATE_ADD(accept_time, INTERVAL 30 MINUTE), '到场检查并开始处理',
       3, DATE_ADD(accept_time, INTERVAL 30 MINUTE), 3, DATE_ADD(accept_time, INTERVAL 30 MINUTE), 0
FROM ops_work_order
WHERE id IN (23, 24, 26)
  AND accept_time IS NOT NULL;

INSERT INTO ops_work_order_flow (order_id, action, from_status, to_status, operator_id, operator_name, operate_time, remark, create_by, create_time, update_by, update_time, deleted)
SELECT id, 'SUBMIT', 'PROCESSING', 'PENDING_ACCEPTANCE', creator_id, creator_name, finish_time, NULL,
       creator_id, finish_time, creator_id, finish_time, 0
FROM ops_work_order
WHERE finish_time IS NOT NULL
ORDER BY id;

INSERT INTO ops_work_order_flow (order_id, action, from_status, to_status, operator_id, operator_name, operate_time, remark, create_by, create_time, update_by, update_time, deleted)
SELECT id, 'CLOSE', 'PENDING_ACCEPTANCE', 'CLOSED', creator_id, creator_name, close_time,
       CONCAT('验收通过，处理耗时 ', cost_hours, ' 小时'),
       creator_id, close_time, creator_id, close_time, 0
FROM ops_work_order
WHERE status = 'CLOSED'
ORDER BY id;

INSERT INTO ops_work_order_flow (order_id, action, from_status, to_status, operator_id, operator_name, operate_time, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (26, 'SUBMIT', 'PROCESSING', 'PENDING_ACCEPTANCE', 3, '李运维', '2026-11-26 18:40:00',
        '绝缘电阻已复测，申请验收', 3, '2026-11-26 18:40:00', 3, '2026-11-26 18:40:00', 0),
       (26, 'REJECT', 'PENDING_ACCEPTANCE', 'PROCESSING', 3, '李运维', '2026-11-26 19:30:00',
        '绝缘电阻复测仍低于 1MΩ，退回补充干燥处理后重测', 3, '2026-11-26 19:30:00', 3, '2026-11-26 19:30:00', 0),
       (26, 'PROCESS', 'PROCESSING', 'PROCESSING', 3, '李运维', '2026-11-26 20:10:00',
        '完成补充干燥处理，重新复测', 3, '2026-11-26 20:10:00', 3, '2026-11-26 20:10:00', 0);

-- ---------------------------------------------------------------------
-- 报表订阅：订阅、接收人与发送日志种子
-- 六条订阅对应原型图：运行总览日报、用汽日报、系统能效周报、分时电费月报、
-- 能效碳排月报与设备健康月报（停用演示）。最近发送时间与发送日志一一对应：
-- 周报在 2026-11-30（周一）演示“重试 1 次后成功”，设备健康月报在 2026-11-01
-- 演示“重试 2 次仍失败”，该订阅已停用，不再参与定时扫描。
-- 日志详情与 MessageSendLogServiceImpl 的输出一致：以“收件人：…”开头，
-- 订阅发送追加“已推送至 N 位接收人/重试 N 次仍失败”，PDF 格式注明以 HTML 正文投递。
-- 演示环境无 SMTP，点击“立即发送”会写入一条连接失败的日志，用于验证失败与提醒链路。
-- ---------------------------------------------------------------------
INSERT INTO msg_subscription (id, subscription_name, template_code, period_type, cron_expr, send_time, format, enabled, last_send_time, last_send_status, remark, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '日报-运行总览', 'OVERVIEW', 'DAILY', NULL, '08:00:00', 'PDF', 1, '2026-11-30 08:00:12', 'SUCCESS', '推送三系统节能、减碳与收益指标', 1, '2026-09-01 09:00:00', 1, '2026-11-30 08:00:12', 0),
       (2, '日报-用汽报表', 'STEAM', 'DAILY', NULL, '08:10:00', 'EXCEL', 1, '2026-11-30 08:10:18', 'SUCCESS', '附件为逐日供热量与四路蒸汽量', 1, '2026-09-01 09:05:00', 1, '2026-11-30 08:10:18', 0),
       (3, '周报-系统能效', 'EFFICIENCY', 'WEEKLY', NULL, '08:00:00', 'PDF', 1, '2026-11-30 08:00:35', 'SUCCESS', '每周一推送年度能效对标', 1, '2026-09-01 09:10:00', 1, '2026-11-30 08:00:35', 0),
       (4, '月报-分时电费', 'ENERGY_SHARING', 'MONTHLY', NULL, '08:00:00', 'EXCEL', 1, '2026-11-01 08:00:22', 'SUCCESS', '每月 1 日推送分时电量与电费', 1, '2026-09-01 09:15:00', 1, '2026-11-01 08:00:22', 0),
       (5, '月报-能效碳排', 'CARBON', 'MONTHLY', NULL, '08:00:00', 'PDF', 1, '2026-11-01 08:00:41', 'SUCCESS', '年度碳排指标与月度趋势', 1, '2026-09-01 09:20:00', 1, '2026-11-01 08:00:41', 0),
       (6, '月报-设备健康（备用）', 'HEALTH', 'MONTHLY', NULL, '08:00:00', 'PDF', 0, '2026-11-01 08:01:03', 'FAIL', '低分设备清单，暂未启用', 1, '2026-09-01 09:25:00', 1, '2026-11-01 08:01:03', 0);

INSERT INTO msg_subscription_receiver (subscription_id, receiver_name, receiver_email, sort_no, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '运维值班', 'ops@likai.com', 1, 1, '2026-09-01 09:00:00', 1, '2026-09-01 09:00:00', 0),
       (1, '系统管理员', 'admin@lvbosen.com', 2, 1, '2026-09-01 09:00:00', 1, '2026-09-01 09:00:00', 0),
       (1, '财务', 'finance@lvbosen.com', 3, 1, '2026-09-01 09:00:00', 1, '2026-09-01 09:00:00', 0),
       (2, '运维值班', 'ops@likai.com', 1, 1, '2026-09-01 09:05:00', 1, '2026-09-01 09:05:00', 0),
       (2, '调度值班', 'dispatch@lvbosen.com', 2, 1, '2026-09-01 09:05:00', 1, '2026-09-01 09:05:00', 0),
       (3, '运维值班', 'ops@likai.com', 1, 1, '2026-09-01 09:10:00', 1, '2026-09-01 09:10:00', 0),
       (3, '系统管理员', 'admin@lvbosen.com', 2, 1, '2026-09-01 09:10:00', 1, '2026-09-01 09:10:00', 0),
       (3, '能效分析', 'energy@lvbosen.com', 3, 1, '2026-09-01 09:10:00', 1, '2026-09-01 09:10:00', 0),
       (4, '财务', 'finance@lvbosen.com', 1, 1, '2026-09-01 09:15:00', 1, '2026-09-01 09:15:00', 0),
       (4, '运维值班', 'ops@likai.com', 2, 1, '2026-09-01 09:15:00', 1, '2026-09-01 09:15:00', 0),
       (4, '系统管理员', 'admin@lvbosen.com', 3, 1, '2026-09-01 09:15:00', 1, '2026-09-01 09:15:00', 0),
       (4, '能效分析', 'energy@lvbosen.com', 4, 1, '2026-09-01 09:15:00', 1, '2026-09-01 09:15:00', 0),
       (5, '运维值班', 'ops@likai.com', 1, 1, '2026-09-01 09:20:00', 1, '2026-09-01 09:20:00', 0),
       (5, '系统管理员', 'admin@lvbosen.com', 2, 1, '2026-09-01 09:20:00', 1, '2026-09-01 09:20:00', 0),
       (5, '能效分析', 'energy@lvbosen.com', 3, 1, '2026-09-01 09:20:00', 1, '2026-09-01 09:20:00', 0),
       (6, '运维值班', 'ops@likai.com', 1, 1, '2026-09-01 09:25:00', 1, '2026-09-01 09:25:00', 0),
       (6, '系统管理员', 'admin@lvbosen.com', 2, 1, '2026-09-01 09:25:00', 1, '2026-09-01 09:25:00', 0);

INSERT INTO msg_send_log (subscription_id, subscription_name, channel, send_time, status, receiver_count, detail, retry_count, fail_reason, create_by, create_time, update_by, update_time, deleted)
VALUES (1, '日报-运行总览', 'EMAIL', '2026-11-30 08:00:12', 'SUCCESS', 3,
        '收件人：ops@likai.com，admin@lvbosen.com，finance@lvbosen.com；已推送至 3 位接收人；PDF 格式以 HTML 正文投递',
        0, NULL, 0, '2026-11-30 08:00:12', 0, '2026-11-30 08:00:12', 0),
       (2, '日报-用汽报表', 'EMAIL', '2026-11-30 08:10:18', 'SUCCESS', 2,
        '收件人：ops@likai.com，dispatch@lvbosen.com；已推送至 2 位接收人',
        0, NULL, 0, '2026-11-30 08:10:18', 0, '2026-11-30 08:10:18', 0),
       (3, '周报-系统能效', 'EMAIL', '2026-11-30 08:00:35', 'SUCCESS', 3,
        '收件人：ops@likai.com，admin@lvbosen.com，energy@lvbosen.com；已推送至 3 位接收人，重试 1 次后成功；PDF 格式以 HTML 正文投递',
        1, NULL, 0, '2026-11-30 08:00:35', 0, '2026-11-30 08:00:35', 0),
       (4, '月报-分时电费', 'EMAIL', '2026-11-01 08:00:22', 'SUCCESS', 4,
        '收件人：finance@lvbosen.com，ops@likai.com，admin@lvbosen.com，energy@lvbosen.com；已推送至 4 位接收人',
        0, NULL, 0, '2026-11-01 08:00:22', 0, '2026-11-01 08:00:22', 0),
       (5, '月报-能效碳排', 'EMAIL', '2026-11-01 08:00:41', 'SUCCESS', 3,
        '收件人：ops@likai.com，admin@lvbosen.com，energy@lvbosen.com；已推送至 3 位接收人；PDF 格式以 HTML 正文投递',
        0, NULL, 0, '2026-11-01 08:00:41', 0, '2026-11-01 08:00:41', 0),
       (6, '月报-设备健康（备用）', 'EMAIL', '2026-11-01 08:01:03', 'FAIL', 2,
        '收件人：ops@likai.com，admin@lvbosen.com；重试 2 次仍失败',
        2, 'MailConnectException：Connection refused: connect', 0, '2026-11-01 08:01:03', 0, '2026-11-01 08:01:03', 0);
