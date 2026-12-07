-- =====================================================================
-- 工业热力脱碳数智化控制软件 V1.0
-- 数据库初始化脚本（MySQL 8.0，utf8mb4）
--
-- 说明：
--   1. 本脚本仅用于空库初始化，重复执行会删除并重建全部 39 张表。
--   2. 全表统一使用 BIGINT 自增主键与五个审计字段（创建人、创建时间、
--      更新人、更新时间、逻辑删除），业务编号单独建唯一索引。
--   3. 不建立外键约束，关联完整性由服务层保证，便于种子数据按任意顺序导入。
-- =====================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS thermal_decarbon
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE thermal_decarbon;

DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_login_log;
DROP TABLE IF EXISTS sys_operation_log;
DROP TABLE IF EXISTS sys_param;
DROP TABLE IF EXISTS dev_point;
DROP TABLE IF EXISTS dev_device;
DROP TABLE IF EXISTS dev_device_type;
DROP TABLE IF EXISTS ts_point_value;
DROP TABLE IF EXISTS ts_point_latest;
DROP TABLE IF EXISTS cfg_electricity_price;
DROP TABLE IF EXISTS cfg_boiler_period;
DROP TABLE IF EXISTS stat_energy_sharing_daily;
DROP TABLE IF EXISTS stat_energy_sharing_monthly;
DROP TABLE IF EXISTS stat_device_energy;
DROP TABLE IF EXISTS stat_run_data;
DROP TABLE IF EXISTS stat_monthly_efficiency;
DROP TABLE IF EXISTS stat_carbon_accounting;
DROP TABLE IF EXISTS cfg_industry_benchmark;
DROP TABLE IF EXISTS biz_load_forecast;
DROP TABLE IF EXISTS biz_dispatch_strategy;
DROP TABLE IF EXISTS biz_strategy_issue;
DROP TABLE IF EXISTS biz_forecast_review;
DROP TABLE IF EXISTS biz_settlement_detail;
DROP TABLE IF EXISTS biz_settlement;
DROP TABLE IF EXISTS ops_alarm_rule;
DROP TABLE IF EXISTS ops_alarm_suppress;
DROP TABLE IF EXISTS ops_alarm;
DROP TABLE IF EXISTS ops_work_order_flow;
DROP TABLE IF EXISTS ops_work_order_attachment;
DROP TABLE IF EXISTS ops_work_order;
DROP TABLE IF EXISTS ops_health_rule;
DROP TABLE IF EXISTS ops_device_health;
DROP TABLE IF EXISTS msg_subscription_receiver;
DROP TABLE IF EXISTS msg_send_log;
DROP TABLE IF EXISTS msg_subscription;

-- ---------------------------------------------------------------------
-- 一、用户权限（5 张）
-- ---------------------------------------------------------------------
CREATE TABLE sys_user (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username        VARCHAR(50)  NOT NULL COMMENT '登录用户名',
    password        VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码散列',
    real_name       VARCHAR(50)  NOT NULL COMMENT '姓名',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email           VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '账号状态：1 启用，0 停用',
    last_login_time DATETIME     DEFAULT NULL COMMENT '最近登录时间',
    last_login_ip   VARCHAR(64)  DEFAULT NULL COMMENT '最近登录 IP',
    remark          VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 正常，1 删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    KEY idx_sys_user_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户';

CREATE TABLE sys_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_code   VARCHAR(50)  NOT NULL COMMENT '角色编码',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色说明',
    sort_no     INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (role_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统角色';

CREATE TABLE sys_permission (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    parent_id       BIGINT       NOT NULL DEFAULT 0 COMMENT '父级权限 ID，0 为顶层',
    permission_code VARCHAR(64)  NOT NULL COMMENT '权限码',
    permission_name VARCHAR(50)  NOT NULL COMMENT '权限名称',
    permission_type VARCHAR(20)  NOT NULL DEFAULT 'MENU' COMMENT '类型：MENU / BUTTON / API',
    route_path      VARCHAR(100) DEFAULT NULL COMMENT '前端路由路径',
    component       VARCHAR(100) DEFAULT NULL COMMENT '前端组件标识',
    icon            VARCHAR(50)  DEFAULT NULL COMMENT '菜单图标',
    sort_no         INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_permission_code (permission_code),
    KEY idx_sys_permission_parent (parent_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '权限点';

CREATE TABLE sys_user_role (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '用户 ID',
    role_id     BIGINT   NOT NULL COMMENT '角色 ID',
    create_by   BIGINT   NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT   NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT  NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_role (user_id, role_id),
    KEY idx_sys_user_role_role (role_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户角色关联';

CREATE TABLE sys_role_permission (
    id            BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id       BIGINT   NOT NULL COMMENT '角色 ID',
    permission_id BIGINT   NOT NULL COMMENT '权限 ID',
    create_by     BIGINT   NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     BIGINT   NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT  NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_permission (role_id, permission_id),
    KEY idx_sys_role_permission_permission (permission_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色权限关联';

-- ---------------------------------------------------------------------
-- 二、设备与测点（5 张）
-- ---------------------------------------------------------------------
CREATE TABLE dev_device_type (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    type_code   VARCHAR(50)  NOT NULL COMMENT '类型编码：HEAT_PUMP / BOILER / CIRCULATOR / WASTE_HEAT 等',
    type_name   VARCHAR(50)  NOT NULL COMMENT '类型名称',
    icon        VARCHAR(50)  DEFAULT NULL COMMENT '图标标识',
    sort_no     INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dev_device_type_code (type_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备类型';

CREATE TABLE dev_device (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_code       VARCHAR(50)   NOT NULL COMMENT '设备编码',
    device_name       VARCHAR(100)  NOT NULL COMMENT '设备名称',
    type_id           BIGINT        NOT NULL COMMENT '设备类型 ID',
    model             VARCHAR(100)  DEFAULT NULL COMMENT '规格型号',
    install_date      DATE          DEFAULT NULL COMMENT '安装日期',
    commission_date   DATE          DEFAULT NULL COMMENT '投运日期',
    rated_power       DECIMAL(12,2) DEFAULT NULL COMMENT '额定功率（kW）',
    rated_capacity    DECIMAL(12,2) DEFAULT NULL COMMENT '额定容量',
    area_code         VARCHAR(10)   DEFAULT NULL COMMENT '归属分区：G / H / COMMON',
    location          VARCHAR(100)  DEFAULT NULL COMMENT '安装位置',
    run_status        VARCHAR(20)   NOT NULL DEFAULT 'STOPPED' COMMENT '运行状态：RUNNING / STOPPED / MAINTENANCE',
    design_life_years INT           DEFAULT NULL COMMENT '设计寿命（年）',
    remark            VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dev_device_code (device_code),
    KEY idx_dev_device_type (type_id),
    KEY idx_dev_device_area (area_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备台账';

CREATE TABLE dev_point (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    point_code        VARCHAR(64)   NOT NULL COMMENT '测点位号',
    point_name        VARCHAR(100)  NOT NULL COMMENT '测点名称',
    device_id         BIGINT        NOT NULL COMMENT '所属设备 ID',
    point_type        VARCHAR(30)   NOT NULL COMMENT '测点类型：TEMP / PRESSURE / FLOW / POWER / ENERGY / HEAT / LEVEL / STATUS',
    unit              VARCHAR(20)   DEFAULT NULL COMMENT '计量单位',
    collect_cycle_sec INT           NOT NULL DEFAULT 60 COMMENT '采集周期（秒）',
    tag_address       VARCHAR(100)  DEFAULT NULL COMMENT '采集地址（OPC UA / Modbus 点位）',
    min_value         DECIMAL(18,4) DEFAULT NULL COMMENT '量程下限',
    max_value         DECIMAL(18,4) DEFAULT NULL COMMENT '量程上限',
    sort_no           INT           NOT NULL DEFAULT 0 COMMENT '排序号',
    status            TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dev_point_code (point_code),
    KEY idx_dev_point_device (device_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测点定义';

CREATE TABLE ts_point_value (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    point_id    BIGINT        NOT NULL COMMENT '测点 ID',
    ts          DATETIME      NOT NULL COMMENT '采集时间',
    point_value DECIMAL(18,4) NOT NULL COMMENT '测点值',
    quality     TINYINT       NOT NULL DEFAULT 1 COMMENT '数据质量：1 正常，0 异常',
    create_by   BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_ts_point_value_point_ts (point_id, ts)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测点历史值';

CREATE TABLE ts_point_latest (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    point_id    BIGINT        NOT NULL COMMENT '测点 ID',
    point_value DECIMAL(18,4) NOT NULL COMMENT '最新值',
    ts          DATETIME      NOT NULL COMMENT '采集时间',
    quality     TINYINT       NOT NULL DEFAULT 1 COMMENT '数据质量：1 正常，0 异常',
    create_by   BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ts_point_latest_point (point_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '测点最新值';

-- ---------------------------------------------------------------------
-- 三、运行配置（2 张）
-- ---------------------------------------------------------------------
CREATE TABLE cfg_electricity_price (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    price_month       CHAR(7)      NOT NULL COMMENT '生效月份 yyyy-MM',
    sharp_price       DECIMAL(8,4) NOT NULL COMMENT '尖时电价（元/kWh）',
    peak_price        DECIMAL(8,4) NOT NULL COMMENT '峰时电价（元/kWh）',
    flat_price        DECIMAL(8,4) NOT NULL COMMENT '平时电价（元/kWh）',
    valley_price      DECIMAL(8,4) NOT NULL COMMENT '谷时电价（元/kWh）',
    deep_valley_price DECIMAL(8,4) NOT NULL COMMENT '深谷时电价（元/kWh）',
    effective_date    DATE         NOT NULL COMMENT '生效日期',
    status            TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用，0 停用',
    remark            VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by         BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_cfg_electricity_price_effective (price_month, effective_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分时电价档案';

CREATE TABLE cfg_boiler_period (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    start_time  TIME         NOT NULL COMMENT '开始时段',
    end_time    TIME         NOT NULL COMMENT '结束时段',
    running     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否运行：1 运行，0 停运',
    sort_no     INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 生效，0 停用',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '电锅炉允许运行时段';

-- ---------------------------------------------------------------------
-- 四、能耗与运行统计（7 张）
-- ---------------------------------------------------------------------
CREATE TABLE stat_energy_sharing_daily (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    stat_date         DATE          NOT NULL COMMENT '统计日期',
    device_id         BIGINT        NOT NULL DEFAULT 0 COMMENT '设备 ID，0 表示系统合计',
    device_name       VARCHAR(100)  NOT NULL COMMENT '设备名称快照',
    total_energy      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '总能耗',
    sharp_energy      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '尖时能耗',
    peak_energy       DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '峰时能耗',
    flat_energy       DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '平时能耗',
    valley_energy     DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '谷时能耗',
    deep_valley_energy DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '深谷时能耗',
    unit              VARCHAR(20)   NOT NULL DEFAULT 'kWh' COMMENT '单位',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_energy_daily (stat_date, device_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分时能耗日聚合';

CREATE TABLE stat_energy_sharing_monthly (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    stat_month        CHAR(7)       NOT NULL COMMENT '统计月份 yyyy-MM',
    device_id         BIGINT        NOT NULL DEFAULT 0 COMMENT '设备 ID，0 表示系统合计',
    device_name       VARCHAR(100)  NOT NULL COMMENT '设备名称快照',
    total_energy      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '总能耗',
    sharp_energy      DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '尖时能耗',
    peak_energy       DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '峰时能耗',
    flat_energy       DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '平时能耗',
    valley_energy     DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '谷时能耗',
    deep_valley_energy DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '深谷时能耗',
    unit              VARCHAR(20)   NOT NULL DEFAULT 'kWh' COMMENT '单位',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_energy_monthly (stat_month, device_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '分时能耗月聚合';

CREATE TABLE stat_device_energy (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    granularity VARCHAR(10)   NOT NULL COMMENT '粒度：HOUR / DAY / MONTH',
    stat_time   DATETIME      NOT NULL COMMENT '统计时点',
    device_id   BIGINT        NOT NULL COMMENT '设备 ID',
    device_code VARCHAR(50)   NOT NULL COMMENT '设备编码快照',
    device_name VARCHAR(100)  NOT NULL COMMENT '设备名称快照',
    energy_value DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '能耗值',
    unit        VARCHAR(20)   NOT NULL DEFAULT 'kWh' COMMENT '单位',
    create_by   BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_device_energy (granularity, stat_time, device_id),
    KEY idx_stat_device_energy_time (stat_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备能耗聚合（宽表数据源）';

CREATE TABLE stat_run_data (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    granularity     VARCHAR(10)   NOT NULL COMMENT '粒度：HOUR / DAY / MONTH',
    stat_time       DATETIME      NOT NULL COMMENT '统计时点',
    heat_supply_gj  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '热泵供应热量（GJ）',
    g_area_flow_kg  DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT 'G 区蒸汽流量（kg）',
    h_area_flow_kg  DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT 'H 区蒸汽流量（kg）',
    boiler_flow_kg  DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '电极蒸汽锅炉产汽流量（kg）',
    terminal_flow_kg DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '末端蒸汽流量计（kg）',
    produced_steam_t DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '生产蒸汽量（t）',
    used_steam_t    DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '使用蒸汽量（t）',
    create_by       BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_run_data (granularity, stat_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '运行数据聚合';

CREATE TABLE stat_monthly_efficiency (
    id                    BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    stat_month            CHAR(7)       NOT NULL COMMENT '统计月份 yyyy-MM',
    heat_supply_gj        DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '月度供热量（GJ）',
    total_power_kwh       DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '月度总耗电量（kWh）',
    system_cop            DECIMAL(8,4)  NOT NULL DEFAULT 0 COMMENT '系统综合能效',
    waste_heat_gj         DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '余热回收量（GJ）',
    industry_avg_cop      DECIMAL(8,4)  DEFAULT NULL COMMENT '行业均值能效',
    industry_advanced_cop DECIMAL(8,4)  DEFAULT NULL COMMENT '行业先进能效',
    create_by             BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by             BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted               TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_monthly_efficiency_month (stat_month)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '月度能效统计';

CREATE TABLE stat_carbon_accounting (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    stat_month       CHAR(7)       NOT NULL COMMENT '统计月份 yyyy-MM',
    base_emission    DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '基准排放（tCO2）',
    actual_emission  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '实际排放（tCO2）',
    reduction        DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '减碳量（tCO2）',
    gas_consumption  DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '天然气消耗量（m3）',
    power_consumption DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '外购电量（kWh）',
    gas_factor       DECIMAL(10,4) NOT NULL DEFAULT 2.1600 COMMENT '天然气排放因子（kgCO2/m3）',
    grid_factor      DECIMAL(10,4) NOT NULL DEFAULT 0.5703 COMMENT '电网排放因子（kgCO2/kWh）',
    remark           VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_by        BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by        BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_stat_carbon_month (stat_month)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '碳排放核算';

CREATE TABLE cfg_industry_benchmark (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    benchmark_year    INT           NOT NULL COMMENT '基准年份',
    metric_code       VARCHAR(50)   NOT NULL COMMENT '指标编码：SYSTEM_COP / REDUCTION 等',
    metric_name       VARCHAR(50)   NOT NULL COMMENT '指标名称',
    unit              VARCHAR(20)   DEFAULT NULL COMMENT '计量单位',
    industry_avg      DECIMAL(12,4) DEFAULT NULL COMMENT '行业均值',
    industry_advanced DECIMAL(12,4) DEFAULT NULL COMMENT '行业先进值',
    target_value      DECIMAL(12,4) DEFAULT NULL COMMENT '目标值',
    remark            VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_cfg_industry_benchmark (benchmark_year, metric_code)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '行业能效基准';

-- ---------------------------------------------------------------------
-- 五、调度策略（4 张）
-- ---------------------------------------------------------------------
CREATE TABLE biz_load_forecast (
    id              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    forecast_date   DATE          NOT NULL COMMENT '预测日期',
    forecast_time   DATETIME      NOT NULL COMMENT '预测时点（15 分钟粒度）',
    load_mw         DECIMAL(10,3) NOT NULL COMMENT '热负荷（MW）',
    temperature     DECIMAL(6,2)  DEFAULT NULL COMMENT '温度修正输入（℃）',
    source          VARCHAR(20)   NOT NULL DEFAULT 'MODEL' COMMENT '数据来源：MODEL / ACTUAL',
    model_version   VARCHAR(30)   DEFAULT NULL COMMENT '预测模型版本',
    create_by       BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_load_forecast (forecast_date, forecast_time, source),
    KEY idx_biz_load_forecast_date (forecast_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '负荷预测';

-- 唯一键不含 deleted：本表不做逻辑删除（无删除入口），重建当日策略须物理删除后重新生成
CREATE TABLE biz_dispatch_strategy (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    strategy_date    DATE          NOT NULL COMMENT '策略日期',
    period_start     TIME          NOT NULL COMMENT '执行开始时段',
    period_end       TIME          NOT NULL COMMENT '执行结束时段',
    strategy_type    VARCHAR(40)   NOT NULL COMMENT '策略类型：VALLEY_STORAGE / PEAK_RELEASE / HEAT_PUMP_FIRST / BOILER_STOP / WASTE_HEAT_MAX / JOINT_OPERATION',
    strategy_name    VARCHAR(100)  NOT NULL COMMENT '策略名称',
    device_tags      VARCHAR(255)  DEFAULT NULL COMMENT '涉及设备标签，逗号分隔',
    expected_benefit DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '预计收益（元）',
    status           VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING / ISSUED / EXECUTED / CANCELLED',
    sort_no          INT           NOT NULL DEFAULT 0 COMMENT '排序号',
    remark           VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_by        BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by        BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_dispatch_strategy (strategy_date, period_start, period_end, strategy_type)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '调度策略';

CREATE TABLE biz_strategy_issue (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    strategy_id BIGINT       NOT NULL COMMENT '策略 ID',
    issue_type  VARCHAR(20)  NOT NULL DEFAULT 'SINGLE' COMMENT '下发方式：SINGLE / ALL',
    issue_by    BIGINT       NOT NULL COMMENT '下发人',
    issue_time  DATETIME     NOT NULL COMMENT '下发时间',
    result      VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS' COMMENT '执行结果：SUCCESS / FAIL',
    message     VARCHAR(500) DEFAULT NULL COMMENT '结果说明',
    request_id  VARCHAR(64)  NOT NULL COMMENT '幂等请求号',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_strategy_issue_request (request_id),
    KEY idx_biz_strategy_issue_strategy (strategy_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '策略下发记录';

CREATE TABLE biz_forecast_review (
    id               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    review_date      DATE          NOT NULL COMMENT '回看日期（被回看的预测日）',
    predicted_heat_gj DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '预测热量（GJ）',
    actual_heat_gj   DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '实际热量（GJ）',
    deviation_rate   DECIMAL(8,4)  NOT NULL DEFAULT 0 COMMENT '回看偏差率',
    conclusion       VARCHAR(20)   NOT NULL COMMENT '模型结论：TRUSTED / DOUBTFUL / UNTRUSTED',
    threshold        DECIMAL(8,4)  NOT NULL COMMENT '结论阈值',
    remark           VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_by        BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by        BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted          TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_forecast_review_date (review_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = 'T+1 回看';

-- ---------------------------------------------------------------------
-- 六、结算单据（2 张）
-- ---------------------------------------------------------------------
CREATE TABLE biz_settlement (
    id                  BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    settlement_no       VARCHAR(64)   NOT NULL COMMENT '单据编号',
    settlement_type     VARCHAR(20)   NOT NULL DEFAULT 'MONTH' COMMENT '类型：RANGE 试算 / MONTH 月度正式',
    period_month        CHAR(7)       DEFAULT NULL COMMENT '正式单据所属月份 yyyy-MM，试算单为 NULL',
    period_start        DATE          NOT NULL COMMENT '周期开始',
    period_end          DATE          NOT NULL COMMENT '周期结束',
    project_name        VARCHAR(100)  NOT NULL COMMENT '项目名称快照',
    total_income        DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '项目总收益（元）',
    owner_share         DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '立民（业主方）分成（元）',
    investor_share      DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '绿执行（投资运营方）分成（元）',
    total_saving_tce    DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '总节约标煤（tce）',
    total_reduction_tco2 DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '总减排量（tCO2）',
    status              VARCHAR(20)   NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT / OFFICIAL / SENT',
    snapshot_json       JSON          DEFAULT NULL COMMENT '单据数据快照',
    generated_by        BIGINT        DEFAULT NULL COMMENT '生成人',
    generated_time      DATETIME      DEFAULT NULL COMMENT '生成时间',
    email_sent_time     DATETIME      DEFAULT NULL COMMENT '邮件发送时间',
    remark              VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    create_by           BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by           BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_settlement_no (settlement_no),
    UNIQUE KEY uk_biz_settlement_period (settlement_type, period_start, period_end),
    UNIQUE KEY uk_biz_settlement_month (settlement_type, period_month)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '结算单主表';

CREATE TABLE biz_settlement_detail (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    settlement_id     BIGINT        NOT NULL COMMENT '结算单 ID',
    system_type       VARCHAR(20)   NOT NULL COMMENT '系统：HEAT_PUMP / BOILER / PIPE',
    area_scope        VARCHAR(20)   DEFAULT NULL COMMENT '覆盖范围：GH / H',
    heat_supply_gj    DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '供热量（GJ）',
    steam_output_t    DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '产汽量（t）',
    pump_energy       DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '水泵用电量',
    pump_fee          DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '水泵电费（元）',
    sharp_energy      DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '尖时用电量（kWh）',
    peak_energy       DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '峰时用电量（kWh）',
    flat_energy       DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '平时用电量（kWh）',
    valley_energy     DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '谷时用电量（kWh）',
    deep_valley_energy DECIMAL(16,4) NOT NULL DEFAULT 0 COMMENT '深谷时用电量（kWh）',
    sharp_fee         DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '尖时电费（元）',
    peak_fee          DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '峰时电费（元）',
    flat_fee          DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '平时电费（元）',
    valley_fee        DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '谷时电费（元）',
    deep_valley_fee   DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '深谷时电费（元）',
    electricity_fee   DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '合计电费（元）',
    saving_income     DECIMAL(16,2) NOT NULL DEFAULT 0 COMMENT '节费收益（元）',
    formula_desc      VARCHAR(500)  DEFAULT NULL COMMENT '收益计算式快照',
    coefficient_desc  VARCHAR(500)  DEFAULT NULL COMMENT '系数说明快照',
    detail_json       JSON          DEFAULT NULL COMMENT '明细快照',
    sort_no           INT           NOT NULL DEFAULT 0 COMMENT '排序号',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_biz_settlement_detail_main (settlement_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '结算单明细';

-- ---------------------------------------------------------------------
-- 七、设备运维（8 张）
-- ---------------------------------------------------------------------
CREATE TABLE ops_alarm (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    alarm_no       VARCHAR(64)   NOT NULL COMMENT '告警编号',
    device_id      BIGINT        NOT NULL COMMENT '设备 ID',
    device_name    VARCHAR(100)  NOT NULL COMMENT '设备名称快照',
    point_id       BIGINT        DEFAULT NULL COMMENT '触发测点 ID',
    alarm_content  VARCHAR(500)  NOT NULL COMMENT '告警内容',
    alarm_type     VARCHAR(30)   NOT NULL COMMENT '告警类型：THRESHOLD / STATE / COMMUNICATION / SYSTEM',
    alarm_level    VARCHAR(20)   NOT NULL COMMENT '告警级别：CRITICAL / MAJOR / MINOR / INFO',
    status         VARCHAR(20)   NOT NULL DEFAULT 'UNHANDLED' COMMENT '状态：UNHANDLED / PROCESSING / HANDLED / IGNORED',
    trigger_value  DECIMAL(18,4) DEFAULT NULL COMMENT '触发值',
    threshold_value DECIMAL(18,4) DEFAULT NULL COMMENT '阈值',
    alarm_time     DATETIME      NOT NULL COMMENT '告警时间',
    confirm_by     BIGINT        DEFAULT NULL COMMENT '确认人',
    confirm_time   DATETIME      DEFAULT NULL COMMENT '确认时间',
    handle_by      BIGINT        DEFAULT NULL COMMENT '处理人',
    handle_time    DATETIME      DEFAULT NULL COMMENT '处理时间',
    handle_remark  VARCHAR(500)  DEFAULT NULL COMMENT '处理说明',
    suppressed     TINYINT       NOT NULL DEFAULT 0 COMMENT '是否被抑制：1 是，0 否',
    create_by      BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by      BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted        TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ops_alarm_no (alarm_no),
    KEY idx_ops_alarm_status (status),
    KEY idx_ops_alarm_time (alarm_time),
    KEY idx_ops_alarm_device (device_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '告警记录';

CREATE TABLE ops_alarm_rule (
    id             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    rule_name      VARCHAR(100)  NOT NULL COMMENT '规则名称',
    device_type_id BIGINT        DEFAULT NULL COMMENT '设备类型 ID',
    point_id       BIGINT        DEFAULT NULL COMMENT '测点 ID',
    rule_type      VARCHAR(30)   NOT NULL COMMENT '规则类型：THRESHOLD / RATE / STATE',
    operator       VARCHAR(10)   NOT NULL COMMENT '比较符：GT / GE / LT / LE / EQ',
    threshold_value DECIMAL(18,4) DEFAULT NULL COMMENT '阈值',
    duration_sec   INT           NOT NULL DEFAULT 0 COMMENT '持续时长（秒）',
    alarm_level    VARCHAR(20)   NOT NULL COMMENT '告警级别',
    alarm_type     VARCHAR(30)   NOT NULL COMMENT '告警类型',
    enabled        TINYINT       NOT NULL DEFAULT 1 COMMENT '是否启用',
    remark         VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_by      BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by      BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted        TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_ops_alarm_rule_point (point_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '告警规则';

CREATE TABLE ops_alarm_suppress (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    rule_id         BIGINT       DEFAULT NULL COMMENT '告警规则 ID',
    device_id       BIGINT       DEFAULT NULL COMMENT '设备 ID',
    alarm_id        BIGINT       DEFAULT NULL COMMENT '被抑制的告警 ID',
    suppress_reason VARCHAR(255) DEFAULT NULL COMMENT '抑制原因',
    effective_start DATETIME     NOT NULL COMMENT '生效开始',
    effective_end   DATETIME     NOT NULL COMMENT '生效结束',
    status          VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE / EXPIRED / CANCELLED',
    operator_id     BIGINT       DEFAULT NULL COMMENT '操作人',
    remark          VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_ops_alarm_suppress_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '告警抑制';

CREATE TABLE ops_work_order (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no     VARCHAR(64)   NOT NULL COMMENT '工单编号',
    device_id    BIGINT        DEFAULT NULL COMMENT '设备 ID',
    device_name  VARCHAR(100)  DEFAULT NULL COMMENT '设备名称快照',
    order_source VARCHAR(30)   NOT NULL COMMENT '来源：MANUAL / HEALTH_WARNING / ALARM_CONVERT',
    title        VARCHAR(100)  NOT NULL COMMENT '工单标题',
    description  VARCHAR(1000) DEFAULT NULL COMMENT '故障或维保描述',
    status       VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING / PROCESSING / PENDING_ACCEPTANCE / CLOSED',
    priority     VARCHAR(20)   NOT NULL DEFAULT 'NORMAL' COMMENT '优先级：HIGH / NORMAL / LOW',
    assignee     VARCHAR(50)   DEFAULT NULL COMMENT '负责人',
    creator_id   BIGINT        DEFAULT NULL COMMENT '创建人 ID',
    creator_name VARCHAR(50)   DEFAULT NULL COMMENT '创建人姓名',
    deadline     DATETIME      DEFAULT NULL COMMENT '要求完成时间',
    accept_time  DATETIME      DEFAULT NULL COMMENT '接单时间',
    finish_time  DATETIME      DEFAULT NULL COMMENT '处理完成时间',
    close_time   DATETIME      DEFAULT NULL COMMENT '闭环时间',
    cost_hours   DECIMAL(10,2) DEFAULT NULL COMMENT '处理耗时（小时）',
    overdue_flag TINYINT       NOT NULL DEFAULT 0 COMMENT '是否超时：1 是，0 否',
    remark       VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    create_by    BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by    BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ops_work_order_no (order_no),
    KEY idx_ops_work_order_status (status),
    KEY idx_ops_work_order_source (order_source)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '维保工单';

CREATE TABLE ops_work_order_flow (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id      BIGINT       NOT NULL COMMENT '工单 ID',
    action        VARCHAR(30)  NOT NULL COMMENT '动作：CREATE / ACCEPT / PROCESS / SUBMIT / CLOSE / REJECT',
    from_status   VARCHAR(20)  DEFAULT NULL COMMENT '原状态',
    to_status     VARCHAR(20)  DEFAULT NULL COMMENT '新状态',
    operator_id   BIGINT       DEFAULT NULL COMMENT '操作人 ID',
    operator_name VARCHAR(50)  DEFAULT NULL COMMENT '操作人姓名',
    operate_time  DATETIME     NOT NULL COMMENT '操作时间',
    remark        VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_by     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_ops_work_order_flow_order (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '工单流转记录';

CREATE TABLE ops_work_order_attachment (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id    BIGINT       NOT NULL COMMENT '工单 ID',
    file_name   VARCHAR(255) NOT NULL COMMENT '文件名',
    file_path   VARCHAR(500) NOT NULL COMMENT '存储路径',
    file_size   BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
    file_type   VARCHAR(50)  DEFAULT NULL COMMENT '文件类型',
    upload_by   BIGINT       DEFAULT NULL COMMENT '上传人',
    upload_time DATETIME     NOT NULL COMMENT '上传时间',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_ops_work_order_attachment_order (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '工单附件';

CREATE TABLE ops_device_health (
    id                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_id         BIGINT        NOT NULL COMMENT '设备 ID',
    assess_date       DATE          NOT NULL COMMENT '评估日期',
    health_score      DECIMAL(5,2)  NOT NULL COMMENT '健康分（百分制）',
    efficiency_current DECIMAL(8,4) DEFAULT NULL COMMENT '当前效率',
    efficiency_rated  DECIMAL(8,4)  DEFAULT NULL COMMENT '额定效率',
    running_hours     DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '累计运行时长（小时）',
    start_stop_count  INT           NOT NULL DEFAULT 0 COMMENT '启停次数',
    vibration         DECIMAL(10,4) DEFAULT NULL COMMENT '振动值（mm/s）',
    current_value     DECIMAL(10,4) DEFAULT NULL COMMENT '电流负载（额定电流百分比）',
    remaining_life_years DECIMAL(6,2) DEFAULT NULL COMMENT '剩余寿命（年）',
    suggestion        VARCHAR(500)  DEFAULT NULL COMMENT '运维建议',
    low_score_warning TINYINT       NOT NULL DEFAULT 0 COMMENT '是否低分预警：1 是，0 否',
    assess_detail     JSON          DEFAULT NULL COMMENT '评分构成明细（分项得分、权重与劣化描述）',
    create_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT        NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ops_device_health (device_id, assess_date),
    KEY idx_ops_device_health_score (health_score)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '设备健康评估结果';

CREATE TABLE ops_health_rule (
    id                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_type_id        BIGINT       NOT NULL COMMENT '设备类型 ID',
    rule_name             VARCHAR(100) NOT NULL COMMENT '规则名称',
    runtime_weight        DECIMAL(5,2) NOT NULL DEFAULT 25 COMMENT '运行时长权重（%）',
    startstop_weight      DECIMAL(5,2) NOT NULL DEFAULT 25 COMMENT '启停次数权重（%）',
    efficiency_weight     DECIMAL(5,2) NOT NULL DEFAULT 30 COMMENT '效率劣化权重（%）',
    vibration_weight      DECIMAL(5,2) NOT NULL DEFAULT 20 COMMENT '振动电流权重（%）',
    low_score_threshold   DECIMAL(5,2) NOT NULL DEFAULT 70 COMMENT '低分阈值',
    remaining_life_base_years DECIMAL(6,2) DEFAULT NULL COMMENT '剩余寿命基准年限',
    enabled               TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用',
    remark                VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by             BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by             BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted               TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_ops_health_rule_type (device_type_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '健康评分规则';

-- ---------------------------------------------------------------------
-- 八、报表订阅（3 张）
-- ---------------------------------------------------------------------
CREATE TABLE msg_subscription (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    subscription_name VARCHAR(100) NOT NULL COMMENT '订阅名称',
    template_code     VARCHAR(50)  NOT NULL COMMENT '报表模板：OVERVIEW / STEAM / EFFICIENCY / ENERGY_SHARING / CARBON / HEALTH',
    period_type       VARCHAR(20)  NOT NULL COMMENT '周期类型：DAILY / WEEKLY / MONTHLY / CRON',
    cron_expr         VARCHAR(64)  DEFAULT NULL COMMENT 'cron 表达式',
    send_time         TIME         DEFAULT NULL COMMENT '发送时间',
    format            VARCHAR(10)  NOT NULL DEFAULT 'PDF' COMMENT '格式：PDF / EXCEL',
    enabled           TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用',
    last_send_time    DATETIME     DEFAULT NULL COMMENT '最近发送时间',
    last_send_status  VARCHAR(20)  DEFAULT NULL COMMENT '最近发送状态：SUCCESS / FAIL',
    remark            VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by         BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报表订阅';

CREATE TABLE msg_subscription_receiver (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    subscription_id BIGINT       NOT NULL COMMENT '订阅 ID',
    receiver_name   VARCHAR(50)  DEFAULT NULL COMMENT '接收人姓名',
    receiver_email  VARCHAR(100) NOT NULL COMMENT '接收人邮箱',
    sort_no         INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    create_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_msg_subscription_receiver_sub (subscription_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订阅接收人';

CREATE TABLE msg_send_log (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    subscription_id   BIGINT       DEFAULT NULL COMMENT '订阅 ID',
    subscription_name VARCHAR(100) DEFAULT NULL COMMENT '订阅名称快照',
    channel           VARCHAR(20)  NOT NULL DEFAULT 'EMAIL' COMMENT '发送渠道',
    send_time         DATETIME     NOT NULL COMMENT '发送时间',
    status            VARCHAR(20)  NOT NULL COMMENT '状态：SUCCESS / FAIL',
    receiver_count    INT          NOT NULL DEFAULT 0 COMMENT '接收人数',
    detail            VARCHAR(500) DEFAULT NULL COMMENT '详情',
    retry_count       INT          NOT NULL DEFAULT 0 COMMENT '重试次数',
    fail_reason       VARCHAR(500) DEFAULT NULL COMMENT '失败原因',
    create_by         BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by         BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted           TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_msg_send_log_time (send_time),
    KEY idx_msg_send_log_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '报表发送日志';

-- ---------------------------------------------------------------------
-- 九、系统审计与参数（3 张）
-- ---------------------------------------------------------------------
CREATE TABLE sys_operation_log (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT       DEFAULT NULL COMMENT '操作人 ID',
    username      VARCHAR(50)  DEFAULT NULL COMMENT '操作人用户名',
    module        VARCHAR(50)  DEFAULT NULL COMMENT '模块',
    action        VARCHAR(50)  DEFAULT NULL COMMENT '动作',
    method        VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    request_uri   VARCHAR(200) DEFAULT NULL COMMENT '请求路径',
    request_param TEXT         DEFAULT NULL COMMENT '请求参数',
    ip            VARCHAR(64)  DEFAULT NULL COMMENT '来源 IP',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '结果：1 成功，0 失败',
    error_msg     VARCHAR(500) DEFAULT NULL COMMENT '失败原因',
    duration_ms   BIGINT       NOT NULL DEFAULT 0 COMMENT '耗时（毫秒）',
    operate_time  DATETIME     NOT NULL COMMENT '操作时间',
    create_by     BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_sys_operation_log_time (operate_time),
    KEY idx_sys_operation_log_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志';

CREATE TABLE sys_login_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       DEFAULT NULL COMMENT '用户 ID',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    ip          VARCHAR(64)  DEFAULT NULL COMMENT '来源 IP',
    user_agent  VARCHAR(255) DEFAULT NULL COMMENT '客户端标识',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '结果：1 成功，0 失败',
    message     VARCHAR(255) DEFAULT NULL COMMENT '结果说明',
    login_time  DATETIME     NOT NULL COMMENT '登录时间',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_sys_login_log_time (login_time),
    KEY idx_sys_login_log_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '登录日志';

CREATE TABLE sys_param (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    param_group VARCHAR(50)  NOT NULL COMMENT '参数分组',
    param_key   VARCHAR(100) NOT NULL COMMENT '参数键',
    param_value VARCHAR(500) NOT NULL COMMENT '参数值',
    param_name  VARCHAR(100) NOT NULL COMMENT '参数名称',
    unit        VARCHAR(20)  DEFAULT NULL COMMENT '单位',
    value_type  VARCHAR(20)  NOT NULL DEFAULT 'STRING' COMMENT '值类型：NUMBER / STRING / JSON',
    remark      VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '创建人',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   BIGINT       NOT NULL DEFAULT 0 COMMENT '更新人',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_param_key (param_key),
    KEY idx_sys_param_group (param_group)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '通用参数';

SET FOREIGN_KEY_CHECKS = 1;
