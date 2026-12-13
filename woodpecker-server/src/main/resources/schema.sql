-- ============================================================
-- Woodpecker 数据库表结构（新项目，删除重建，无需数据迁移）
-- 数据库: woodpecker    字符集: utf8mb4
-- 说明: 本脚本为唯一权威 DDL，直接 DROP + CREATE。
--       引入 workspace 多租户体系：
--         用户(tb_user) -- tb_user_workspace --> 工作空间(tb_workspace)
--         所有业务表增加 workspace_id 作为租户隔离边界。
--       数据源采用 config-JSON 模型；库/表/列由 Connector 实时查询，
--       数据源类型由插件动态提供，故不再需要 data_source_type /
--       database_info / table_info 三张表。
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 清理旧模型废弃表（类型改由插件提供、库表列改由 Connector 实时查询）
DROP TABLE IF EXISTS `data_source_type`;
DROP TABLE IF EXISTS `database_info`;
DROP TABLE IF EXISTS `table_info`;

-- ============================================================
-- 一、多租户与权限域（tb_ 前缀，对齐 tb_user）
-- ============================================================

-- ------------------------------------------------------------
-- 1. 用户表（升级：新增 email/phone/admin，密码由 MD5 改为 BCrypt）
--    user_id 为登录名（即 username），user_name 为展示名。
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,2-停用',
    `user_id` VARCHAR(40) NOT NULL COMMENT '登录名(用户名)',
    `user_name` VARCHAR(100) NOT NULL COMMENT '用户名称(展示名)',
    `password` VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(30) DEFAULT NULL COMMENT '手机号',
    `admin` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否超级管理员:1-是,0-否',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建者',
    `modifier` VARCHAR(100) DEFAULT NULL COMMENT '修改者',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

-- 初始管理员：user_id=admin，密码=123456（BCrypt），超级管理员
INSERT INTO `tb_user` (`id`, `status`, `user_id`, `user_name`, `password`, `email`, `phone`, `admin`, `creator`, `modifier`)
VALUES (1, 1, 'admin', '管理员', '$2a$10$9ZcicUYFl/.knBi9SE53U.Nml8bfNeArxr35HQshxXzimbA6Ipgqq', 'admin@gmail.com', NULL, 1, 'system', 'system');

-- ------------------------------------------------------------
-- 2. 工作空间表（多租户核心，资源隔离边界）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_workspace`;
CREATE TABLE `tb_workspace` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `name` VARCHAR(255) NOT NULL COMMENT '工作空间名称',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_workspace_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作空间';

INSERT INTO `tb_workspace` (`id`, `name`, `create_by`, `update_by`) VALUES (1, 'admin''s default', 1, 1);

-- ------------------------------------------------------------
-- 3. 用户-工作空间关联表（role_id: 1=管理员，其它=普通成员）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_user_workspace`;
CREATE TABLE `tb_user_workspace` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `user_id` BIGINT NOT NULL COMMENT '用户ID(tb_user.id)',
    `workspace_id` BIGINT NOT NULL COMMENT '工作空间ID(tb_workspace.id)',
    `role_id` BIGINT DEFAULT NULL COMMENT '角色:1-管理员',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_uw_user_id` (`user_id`),
    KEY `idx_uw_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户与工作空间关联';

INSERT INTO `tb_user_workspace` (`id`, `user_id`, `workspace_id`, `role_id`, `create_by`, `update_by`) VALUES (1, 1, 1, 1, 1, 1);

-- ------------------------------------------------------------
-- 4. 访问令牌表（长期令牌，@CheckTokenExist 校验）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_access_token`;
CREATE TABLE `tb_access_token` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT NOT NULL COMMENT '工作空间ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `token` VARCHAR(2048) DEFAULT NULL COMMENT '令牌',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_token_workspace_id` (`workspace_id`),
    KEY `idx_token_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='访问令牌';

-- ------------------------------------------------------------
-- 5. 租户表（Linux 运行用户，按 workspace 隔离）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_tenant`;
CREATE TABLE `tb_tenant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `tenant` VARCHAR(255) NOT NULL COMMENT '租户(Linux用户)名',
    `workspace_id` BIGINT NOT NULL COMMENT '工作空间ID',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_tenant_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户';

-- ------------------------------------------------------------
-- 6. 配置表（workspace_id=-1 表示全局配置）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_config`;
CREATE TABLE `tb_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT NOT NULL DEFAULT -1 COMMENT '工作空间ID(-1为全局)',
    `var_key` VARCHAR(255) NOT NULL COMMENT '配置键',
    `var_value` VARCHAR(255) DEFAULT NULL COMMENT '配置值',
    `is_default` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认配置:1-是,0-否',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_config_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配置';

-- ------------------------------------------------------------
-- 6.1 通知发送器表（渠道配置，按 workspace 隔离）
--     type: email/dingtalk/lark/wecombot；config 为渠道参数 JSON
--     (对应 notification 模块 SlaSenderMessage)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_notification_sender`;
CREATE TABLE `tb_notification_sender` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT NOT NULL COMMENT '工作空间ID',
    `type` VARCHAR(50) NOT NULL COMMENT '渠道类型(email/dingtalk/lark/wecombot)',
    `name` VARCHAR(255) NOT NULL COMMENT '发送器名称',
    `config` TEXT COMMENT '发送器配置JSON',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_ns_workspace_id` (`workspace_id`),
    KEY `idx_ns_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知发送器';

-- ------------------------------------------------------------
-- 6.2 通知接收器表（收件人配置，绑定到某个发送器，按 workspace 隔离）
--     sender_id 关联 tb_notification_sender.id；type 冗余自发送器；
--     config 为收件人参数 JSON(对应 notification 模块 SlaConfigMessage)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_notification_receiver`;
CREATE TABLE `tb_notification_receiver` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT NOT NULL COMMENT '工作空间ID',
    `sender_id` BIGINT NOT NULL COMMENT '关联发送器ID(tb_notification_sender.id)',
    `type` VARCHAR(50) NOT NULL COMMENT '渠道类型(冗余自发送器)',
    `config` TEXT COMMENT '接收人配置JSON',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` BIGINT DEFAULT NULL COMMENT '修改人用户ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_nr_workspace_id` (`workspace_id`),
    KEY `idx_nr_sender_id` (`sender_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知接收器';

-- ============================================================
-- 二、业务域（全部增加 workspace_id 实现租户隔离）
-- ============================================================

-- ------------------------------------------------------------
-- 7. 数据源表（config-JSON 模型）
--    datasource_id 为业务ID(前缀05+雪花)，config 为连接参数 JSON，
--    直接作为 Connector 的 dataSourceParam 使用。
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_source`;
CREATE TABLE `data_source` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,2-停用',
    `datasource_id` VARCHAR(64) NOT NULL COMMENT '数据源业务ID(05+雪花)',
    `datasource_name` VARCHAR(100) NOT NULL COMMENT '数据源名称',
    `datasource_desc` VARCHAR(255) DEFAULT NULL COMMENT '数据源描述',
    `datasource_type` VARCHAR(50) NOT NULL COMMENT '数据源类型(hive/mysql/clickhouse...)',
    `config` LONGTEXT COMMENT '连接配置JSON(即 connector dataSourceParam)',
    `source_type` INT NOT NULL DEFAULT 2 COMMENT '来源:1-系统内置,2-自定义',
    `owner` VARCHAR(100) DEFAULT NULL COMMENT '负责人',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `modifier` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_datasource_id` (`datasource_id`),
    KEY `idx_ds_workspace_id` (`workspace_id`),
    KEY `idx_datasource_name` (`datasource_name`),
    KEY `idx_datasource_type` (`datasource_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源';

-- 示例数据源：本地 MySQL（指向 woodpecker，用于对比/探索联调，归属默认工作空间1）
INSERT INTO `data_source`
(`workspace_id`, `status`, `datasource_id`, `datasource_name`, `datasource_desc`, `datasource_type`, `config`, `source_type`, `owner`, `creator`, `modifier`)
VALUES
(1, 1, '051000000000000001', '本地MySQL', '本地联调 MySQL 数据源', 'mysql',
 '{"host":"localhost","port":"3306","user":"root","password":"root","database":"woodpecker","properties":"useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&useInformationSchema=true&allowPublicKeyRetrieval=true"}',
 2, 'system', 'system', 'system');

-- ------------------------------------------------------------
-- 8. 探查任务表（data_source_id 改为字符串业务ID）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `explorer_task`;
CREATE TABLE `explorer_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `task_name` VARCHAR(200) NOT NULL COMMENT '任务名称',
    `data_source_id` VARCHAR(64) NOT NULL COMMENT '数据源业务ID',
    `database_name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '库名',
    `table_name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '表名',
    `field_explorer` BOOLEAN DEFAULT TRUE COMMENT '是否字段探查',
    `sample_rate` INT DEFAULT 100 COMMENT '采样率',
    `parallelism` INT DEFAULT 4 COMMENT '并行度',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',
    `message` TEXT COMMENT '执行信息',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_et_workspace_id` (`workspace_id`),
    KEY `idx_data_source_id` (`data_source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='探查任务';

-- ------------------------------------------------------------
-- 9. 大模型配置表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `llm_model`;
CREATE TABLE `llm_model` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `name` VARCHAR(100) NOT NULL COMMENT '模型名称',
    `model_id` VARCHAR(100) NOT NULL COMMENT '模型标识(如gpt-3.5-turbo)',
    `provider` VARCHAR(50) NOT NULL COMMENT '提供商(openai/deepseek等)',
    `base_url` VARCHAR(255) DEFAULT NULL COMMENT 'API基础URL',
    `api_key` VARCHAR(255) DEFAULT NULL COMMENT 'API密钥',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '模型描述',
    `is_default` BOOLEAN DEFAULT FALSE COMMENT '是否默认模型',
    `status` INT DEFAULT 1 COMMENT '1:启用 0:禁用',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_llm_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='大模型配置';

INSERT INTO `llm_model` (`workspace_id`, `name`, `model_id`, `provider`, `description`, `is_default`, `status`) VALUES
(1, 'DeepSeek Chat', 'deepseek-chat', 'deepseek', 'DeepSeek V3 对话模型', TRUE, 1),
(1, 'GPT-3.5 Turbo', 'gpt-3.5-turbo', 'openai', 'OpenAI GPT-3.5 Turbo', FALSE, 1),
(1, 'GPT-4', 'gpt-4', 'openai', 'OpenAI GPT-4', FALSE, 1);

-- ------------------------------------------------------------
-- 10. 对话会话表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation` (
    `conversation_id` VARCHAR(64) NOT NULL COMMENT '会话唯一标识',
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '会话标题',
    `user_id` VARCHAR(40) DEFAULT NULL COMMENT '用户ID',
    `model_id` BIGINT DEFAULT NULL COMMENT '使用的模型ID',
    `status` INT DEFAULT 1 COMMENT '1:正常 0:已删除',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_conversation_id` (`conversation_id`),
    KEY `idx_cc_workspace_id` (`workspace_id`),
    CONSTRAINT `fk_conversation_model` FOREIGN KEY (`model_id`) REFERENCES `llm_model` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话会话';

-- ------------------------------------------------------------
-- 11. 消息记录表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `conversation_id` VARCHAR(64) NOT NULL COMMENT '所属会话ID',
    `message_id` VARCHAR(64) NOT NULL COMMENT '消息唯一标识',
    `role` VARCHAR(20) NOT NULL COMMENT '角色: user/assistant/system',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `parent_message_id` VARCHAR(64) DEFAULT NULL COMMENT '父消息ID(用于分支对话)',
    `tokens_used` INT DEFAULT 0 COMMENT '使用的token数',
    `status` INT DEFAULT 1 COMMENT '1:正常 0:已删除',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_message_id` (`message_id`),
    KEY `idx_cm_workspace_id` (`workspace_id`),
    CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息记录';

-- ------------------------------------------------------------
-- 12. 数据对比任务表（config_json 内 datasource_id 为字符串业务ID）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_compare_task`;
CREATE TABLE `data_compare_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `name` VARCHAR(200) NOT NULL COMMENT '对比任务名称',
    `mode` VARCHAR(20) NOT NULL COMMENT '对比模式: TABLE-表模式 / SQL-SQL模式',
    `config_json` TEXT NOT NULL COMMENT '对比配置JSON(source/target/setting，即脚本模式内容)',
    `status` VARCHAR(20) NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/RUNNING/SUCCESS/FAILED',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dct_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据对比任务';

-- ------------------------------------------------------------
-- 13. 数据对比执行记录表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_compare_execution`;
CREATE TABLE `data_compare_execution` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `task_id` BIGINT NOT NULL COMMENT '对比任务ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED/KILL',
    `trigger_type` VARCHAR(20) NOT NULL DEFAULT 'MANUAL' COMMENT '触发方式: MANUAL-手动 / SCHEDULE-定时',
    `schedule_time` DATETIME DEFAULT NULL COMMENT '调度时间(定时触发的计划时间)',
    `log_path` VARCHAR(500) DEFAULT NULL COMMENT '执行日志文件路径',
    `execute_host` VARCHAR(100) DEFAULT NULL COMMENT '执行节点(host:port)',
    `retry_times` INT NOT NULL DEFAULT 0 COMMENT '剩余重试次数',
    `timeout` INT NOT NULL DEFAULT 3600 COMMENT '超时时间(秒)',
    `error_msg` TEXT COMMENT '失败原因',
    `summary_json` TEXT COMMENT '总体概况JSON(source_rows/target_rows/matched_rows/only_in_source/only_in_target/match_rate)',
    `detail_json` LONGTEXT COMMENT 'Diff明细JSON(最多1000行)',
    `compare_sql` TEXT COMMENT '实际执行的对比SQL',
    `started_at` DATETIME DEFAULT NULL COMMENT '开始时间',
    `finished_at` DATETIME DEFAULT NULL COMMENT '结束时间',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据对比执行记录';

-- ------------------------------------------------------------
-- 14. 数据对比字段级结果表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_compare_field_result`;
CREATE TABLE `data_compare_field_result` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `execution_id` BIGINT NOT NULL COMMENT '执行记录ID',
    `source_field` VARCHAR(200) NOT NULL COMMENT 'A侧字段名',
    `target_field` VARCHAR(200) NOT NULL COMMENT 'B侧字段名',
    `diff_type` VARCHAR(20) NOT NULL COMMENT 'EQUAL-等值匹配 / ABS-差值绝对值',
    `matched_rows` BIGINT DEFAULT NULL COMMENT '匹配行数',
    `mismatched_rows` BIGINT DEFAULT NULL COMMENT '不匹配行数',
    `diff_ratio` DOUBLE DEFAULT NULL COMMENT '差异率',
    `pass` BOOLEAN DEFAULT NULL COMMENT '是否通过阈值',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_execution_id` (`execution_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据对比字段级结果';

-- ------------------------------------------------------------
-- 15. 对比联调示例表（A/B 两表，含差异数据，用于端到端验证）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `compare_demo_a`;
CREATE TABLE `compare_demo_a` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `amount` DECIMAL(18,4) DEFAULT NULL COMMENT '金额',
    `cnt` INT DEFAULT NULL COMMENT '计数',
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对比示例表A';

DROP TABLE IF EXISTS `compare_demo_b`;
CREATE TABLE `compare_demo_b` (
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `amount` DECIMAL(18,4) DEFAULT NULL COMMENT '金额',
    `cnt` INT DEFAULT NULL COMMENT '计数',
    PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对比示例表B';

INSERT INTO `compare_demo_a` (`user_id`, `user_name`, `amount`, `cnt`) VALUES
(1, 'alice', 100.5, 10), (2, 'bob', 200.0, 20), (3, 'carol', 300.25, 30), (4, 'dave', 400.0, 40);
INSERT INTO `compare_demo_b` (`user_id`, `user_name`, `amount`, `cnt`) VALUES
(1, 'alice', 100.5, 10), (2, 'bob', 210.0, 20), (3, 'carol', 300.25, 31), (5, 'eve', 500.0, 50);

-- ------------------------------------------------------------
-- 16. 执行命令表（迁移自 DataVines dv_command：Command 驱动执行框架的协调介质，
--     调度线程按槽位拉取 START，按 execute_host 定向拉取 KILL）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `command`;
CREATE TABLE `command` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `type` VARCHAR(20) NOT NULL COMMENT '命令类型: START-启动执行 / KILL-终止 / ERROR-错误',
    `parameter` TEXT COMMENT '命令参数JSON(如 engine)',
    `execution_id` BIGINT NOT NULL COMMENT '执行记录ID(data_compare_execution.id)',
    `execute_host` VARCHAR(100) DEFAULT NULL COMMENT '执行节点(host:port)，KILL 命令定向投递依据',
    `priority` VARCHAR(20) DEFAULT 'MEDIUM' COMMENT '优先级: HIGH/MEDIUM/LOW(预留)',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_command_type` (`type`),
    KEY `idx_command_execution_id` (`execution_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='执行命令';

-- ------------------------------------------------------------
-- 17. 对比任务定时调度表（迁移自 DataVines dv_job_schedule）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_compare_schedule`;
CREATE TABLE `data_compare_schedule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `task_id` BIGINT NOT NULL COMMENT '对比任务ID',
    `cron_expression` VARCHAR(100) NOT NULL COMMENT 'cron 表达式',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-停用 / 1-启用',
    `start_time` DATETIME DEFAULT NULL COMMENT '生效开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '生效结束时间',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_dcs_task_id` (`task_id`),
    KEY `idx_dcs_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对比任务定时调度';

-- ============================================================
-- 三、数据质量域（画像平台分层风格，全部带 workspace_id 租户隔离）
--     本期只做管理（模板/规则/表配置/监控 CRUD + 运行记录只读 + 大盘聚合）；
--     规则「执行」后续接入，quality_run_record 预留由执行器写入。
-- ============================================================

-- ------------------------------------------------------------
-- 18. 质量规则模板库（系统内置 + 自定义）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `quality_template`;
CREATE TABLE `quality_template` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `name` VARCHAR(200) NOT NULL COMMENT '模板名称',
    `dimension` VARCHAR(20) NOT NULL COMMENT '质量维度:完整性/准确性/一致性/时效性/唯一性/有效性',
    `scope` VARCHAR(20) DEFAULT NULL COMMENT '作用范围:表级/字段级/自定义',
    `rule_count` INT NOT NULL DEFAULT 0 COMMENT '关联规则数量',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '模板描述',
    `category` VARCHAR(20) NOT NULL DEFAULT 'system' COMMENT '分类:system-系统/custom-自定义',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,2-停用',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `modifier` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_qt_workspace_id` (`workspace_id`),
    KEY `idx_qt_dimension` (`dimension`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量规则模板库';

-- ------------------------------------------------------------
-- 19. 质量规则
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `quality_rule`;
CREATE TABLE `quality_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `name` VARCHAR(200) NOT NULL COMMENT '规则名称',
    `level` VARCHAR(20) NOT NULL DEFAULT 'weak' COMMENT '重要程度:strong-强规则/weak-弱规则',
    `table_name` VARCHAR(200) DEFAULT NULL COMMENT '目标表名',
    `template_name` VARCHAR(200) DEFAULT NULL COMMENT '所属模板名称',
    `template_id` BIGINT DEFAULT NULL COMMENT '所属模板ID',
    `dimension` VARCHAR(20) DEFAULT NULL COMMENT '质量维度',
    `source` VARCHAR(20) DEFAULT NULL COMMENT '配置来源:按表配置/按模板配置',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签JSON数组',
    `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用:1-是,0-否',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `modifier` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_qr_workspace_id` (`workspace_id`),
    KEY `idx_qr_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量规则';

-- ------------------------------------------------------------
-- 20. 按表质量配置
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `quality_table_config`;
CREATE TABLE `quality_table_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `datasource_id` VARCHAR(64) DEFAULT NULL COMMENT '数据源业务ID',
    `database_name` VARCHAR(100) DEFAULT NULL COMMENT '库名',
    `table_name` VARCHAR(200) NOT NULL COMMENT '表名',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '表描述',
    `path` VARCHAR(200) DEFAULT NULL COMMENT '所属路径(project/库)',
    `owner` VARCHAR(100) DEFAULT NULL COMMENT '负责人',
    `enabled_rule_count` INT NOT NULL DEFAULT 0 COMMENT '启用规则数',
    `total_rule_count` INT NOT NULL DEFAULT 0 COMMENT '规则总数',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_qtc_workspace_id` (`workspace_id`),
    KEY `idx_qtc_table_name` (`table_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='按表质量配置';

-- ------------------------------------------------------------
-- 21. 质量监控任务（管理定义，触发执行后续接入）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `quality_monitor`;
CREATE TABLE `quality_monitor` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `name` VARCHAR(200) NOT NULL COMMENT '监控名称',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '监控描述',
    `table_name` VARCHAR(200) DEFAULT NULL COMMENT '目标表名',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签JSON数组',
    `trigger_type` VARCHAR(20) DEFAULT NULL COMMENT '触发方式:调度触发/定时触发/数据变更触发/手动触发',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,2-停用',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `modifier` VARCHAR(100) DEFAULT NULL COMMENT '修改人',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_qm_workspace_id` (`workspace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量监控任务';

-- ------------------------------------------------------------
-- 22. 质量运行记录（本期只读查询 + 大盘聚合；由后续执行器写入）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `quality_run_record`;
CREATE TABLE `quality_run_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `workspace_id` BIGINT DEFAULT NULL COMMENT '所属工作空间ID',
    `monitor_id` BIGINT DEFAULT NULL COMMENT '监控任务ID',
    `rule_id` BIGINT DEFAULT NULL COMMENT '规则ID',
    `rule_name` VARCHAR(200) DEFAULT NULL COMMENT '规则名称',
    `dimension` VARCHAR(20) DEFAULT NULL COMMENT '质量维度',
    `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签JSON数组',
    `check_status` VARCHAR(20) DEFAULT NULL COMMENT '校验状态:checking/pass/strong-red/strong-orange/weak-red/weak-orange/fail',
    `problem_handle` VARCHAR(100) DEFAULT NULL COMMENT '问题处置',
    `handle_status` VARCHAR(20) DEFAULT NULL COMMENT '处理状态:待处理/处理中/已完成/已关闭',
    `level` VARCHAR(20) DEFAULT NULL COMMENT '重要程度:strong/weak',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_qrr_workspace_id` (`workspace_id`),
    KEY `idx_qrr_check_status` (`check_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质量运行记录';

-- 质量模板种子数据（对齐前端模板库，归属默认工作空间1）
INSERT INTO `quality_template` (`workspace_id`, `name`, `dimension`, `scope`, `rule_count`, `description`, `category`, `creator`, `modifier`) VALUES
(1, '表行数大于0', '完整性', '表级', 12, '校验目标表数据量是否大于0', 'system', 'system', 'system'),
(1, '表行数波动率', '完整性', '表级', 8, '对比历史分区行数波动', 'system', 'system', 'system'),
(1, '字段空值率', '完整性', '字段级', 15, '校验指定字段空值占比', 'system', 'system', 'system'),
(1, '字段唯一性', '唯一性', '字段级', 10, '校验字段值是否唯一', 'system', 'system', 'system'),
(1, '重复值个数', '唯一性', '字段级', 6, '统计字段重复值数量', 'system', 'system', 'system'),
(1, '枚举值有效性', '有效性', '字段级', 18, '校验字段值是否在枚举范围内', 'system', 'system', 'system'),
(1, '正则格式校验', '有效性', '字段级', 9, '使用正则校验字段格式', 'system', 'system', 'system'),
(1, '数据及时性', '时效性', '表级', 7, '校验分区是否按时产出', 'system', 'system', 'system'),
(1, '两表一致性对比', '一致性', '表级', 5, '对比两表指标一致性', 'system', 'system', 'system'),
(1, '数值准确性校验', '准确性', '字段级', 8, '校验数值范围与逻辑', 'system', 'system', 'system'),
(1, '业务自定义SQL', '准确性', '自定义', 3, '用户自定义 SQL 模板', 'custom', 'system', 'system'),
(1, '核心资金校验', '有效性', '自定义', 2, '资金字段专项校验', 'custom', 'system', 'system');

-- ============================================================
-- 数据质量模块测试数据（对齐前端 mock，归属默认工作空间 workspace_id=1）
-- ============================================================

-- 按表质量配置
DELETE FROM `quality_table_config` WHERE `id` BETWEEN 1 AND 6;
INSERT INTO `quality_table_config` (`id`, `workspace_id`, `datasource_id`, `database_name`, `table_name`, `description`, `path`, `owner`, `enabled_rule_count`, `total_rule_count`) VALUES
(1, 1, '051000000000000001', 'prj_dw',  'dwd_user_active_di', '用户日活跃明细', 'prj_dw/default',  '张三', 8, 10),
(2, 1, '051000000000000001', 'prj_ods', 'ods_order_detail',   '订单明细贴源',   'prj_ods/default', '李四', 6, 6),
(3, 1, '051000000000000001', 'prj_ads', 'ads_gmv_report',     'GMV 应用报表',   'prj_ads/default', '王五', 4, 7),
(4, 1, '051000000000000001', 'prj_dw',  'dwd_trade_pay_di',   '交易支付明细',   'prj_dw/default',  '张三', 5, 5),
(5, 1, '051000000000000001', 'prj_dw',  'dim_product_info',   '商品维度表',     'prj_dw/default',  '赵六', 0, 3),
(6, 1, '051000000000000001', 'prj_ods', 'ods_user_profile',   '用户画像贴源',   'prj_ods/default', '孙七', 2, 4);

-- 质量规则（template_id 关联上方模板种子）
DELETE FROM `quality_rule` WHERE `id` BETWEEN 1001 AND 1007;
INSERT INTO `quality_rule` (`id`, `workspace_id`, `name`, `level`, `table_name`, `template_name`, `template_id`, `dimension`, `source`, `tags`, `enabled`, `creator`, `modifier`) VALUES
(1001, 1, '表行数大于0',       'weak',   'dwd_user_active_di', '表行数大于0',     1,  '完整性', '按表配置',   '["核心"]', 1, 'system', 'system'),
(1002, 1, '自定义SQL',         'weak',   'ods_order_detail',   '业务自定义SQL',   11, '准确性', '按模板配置', '[]',        1, 'system', 'system'),
(1003, 1, '主键唯一',          'strong', 'dim_product_info',   '字段唯一性',      4,  '唯一性', '按表配置',   '["核心"]', 1, 'system', 'system'),
(1004, 1, '空值率<1%',         'weak',   'ads_gmv_report',     '字段空值率',      3,  '完整性', '按表配置',   '[]',        1, 'system', 'system'),
(1005, 1, '枚举值校验',        'strong', 'dwd_trade_pay_di',   '枚举值有效性',    6,  '有效性', '按模板配置', '["资金"]', 1, 'system', 'system'),
(1006, 1, '数据及时性',        'weak',   'dwd_user_active_di', '数据及时性',      8,  '时效性', '按表配置',   '[]',        1, 'system', 'system'),
(1007, 1, '两表一致性对比',    'strong', 'ods_order_detail',   '两表一致性对比',  9,  '一致性', '按模板配置', '["核心"]', 1, 'system', 'system');

-- 质量监控任务
DELETE FROM `quality_monitor` WHERE `id` BETWEEN 2001 AND 2005;
INSERT INTO `quality_monitor` (`id`, `workspace_id`, `name`, `description`, `table_name`, `tags`, `trigger_type`, `status`, `creator`, `modifier`) VALUES
(2001, 1, '用户活跃日监控', 'dwd_user_active_di 每日质量校验', 'dwd_user_active_di', '["核心"]', '调度触发',     1, 'system', 'system'),
(2002, 1, '订单一致性监控', '订单贴源与明细一致性',           'ods_order_detail',   '["核心"]', '数据变更触发', 1, 'system', 'system'),
(2003, 1, 'GMV 报表监控',   '应用层报表质量校验',             'ads_gmv_report',     '[]',        '定时触发',     1, 'system', 'system'),
(2004, 1, '支付交易监控',   '资金字段专项监控',               'dwd_trade_pay_di',   '["资金"]', '调度触发',     1, 'system', 'system'),
(2005, 1, '商品维度监控',   '维度表唯一性校验',               'dim_product_info',   '[]',        '手动触发',     2, 'system', 'system');

-- 质量运行记录（本期只读展示 + 大盘聚合）
DELETE FROM `quality_run_record` WHERE `id` BETWEEN 90001 AND 90007;
INSERT INTO `quality_run_record` (`id`, `workspace_id`, `monitor_id`, `rule_id`, `rule_name`, `dimension`, `tags`, `check_status`, `problem_handle`, `handle_status`, `level`, `gmt_create`) VALUES
(90001, 1, 2001, 1001, '表行数大于0',    '完整性', '["核心"]', 'pass',          '无需处理', '已完成', 'weak',   DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(90002, 1, 2005, 1003, '主键唯一',       '唯一性', '["核心"]', 'strong-red',    '已去噪',   '处理中', 'strong', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(90003, 1, 2001, 1004, '空值率<1%',      '完整性', '[]',        'checking',      '-',        '待处理', 'weak',   DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(90004, 1, 2004, 1005, '枚举值校验',     '有效性', '["资金"]', 'strong-orange', '待确认',   '待处理', 'strong', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(90005, 1, 2003, 1002, '自定义SQL',      '准确性', '[]',        'fail',          '-',        '已完成', 'weak',   DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(90006, 1, 2002, 1007, '两表一致性对比', '一致性', '["核心"]', 'weak-red',      '已豁免',   '已关闭', 'weak',   DATE_SUB(NOW(), INTERVAL 6 HOUR)),
(90007, 1, 2001, 1006, '数据及时性',     '时效性', '[]',        'pass',          '无需处理', '已完成', 'weak',   DATE_SUB(NOW(), INTERVAL 7 HOUR));

SET FOREIGN_KEY_CHECKS = 1;
