-- ============================================================
-- Woodpecker 数据库表结构（新项目，删除重建，无需数据迁移）
-- 数据库: data_explorer    字符集: utf8mb4
-- 说明: 本脚本为唯一权威 DDL，直接 DROP + CREATE。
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

-- ------------------------------------------------------------
-- 1. 用户表（登录功能已禁用，保留结构以兼容 UserMapper）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增ID',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态:1-启用,2-停用',
    `user_id` VARCHAR(40) NOT NULL COMMENT '用户ID',
    `user_name` VARCHAR(100) NOT NULL COMMENT '用户名称',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `creator` VARCHAR(100) NOT NULL COMMENT '创建者',
    `modifier` VARCHAR(100) NOT NULL COMMENT '修改者',
    `gmt_create` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `gmt_modified` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户';

INSERT INTO `tb_user` (`user_id`, `user_name`, `password`, `creator`, `modifier`)
VALUES ('admin', '管理员', MD5('123456'), 'system', 'system');

-- ------------------------------------------------------------
-- 2. 数据源表（config-JSON 模型）
--    datasource_id 为业务ID(前缀05+雪花)，config 为连接参数 JSON，
--    直接作为 Connector 的 dataSourceParam 使用。
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_source`;
CREATE TABLE `data_source` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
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
    KEY `idx_datasource_name` (`datasource_name`),
    KEY `idx_datasource_type` (`datasource_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据源';

-- 示例数据源：本地 MySQL（指向 data_explorer，用于对比/探索联调）
INSERT INTO `data_source`
(`status`, `datasource_id`, `datasource_name`, `datasource_desc`, `datasource_type`, `config`, `source_type`, `owner`, `creator`, `modifier`)
VALUES
(1, '051000000000000001', '本地MySQL', '本地联调 MySQL 数据源', 'mysql',
 '{"host":"localhost","port":"3306","user":"root","password":"root","database":"data_explorer","properties":"useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&useInformationSchema=true&allowPublicKeyRetrieval=true"}',
 2, 'system', 'system', 'system');

-- ------------------------------------------------------------
-- 3. 探查任务表（data_source_id 改为字符串业务ID）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `explorer_task`;
CREATE TABLE `explorer_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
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
    KEY `idx_data_source_id` (`data_source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='探查任务';

-- ------------------------------------------------------------
-- 4. 大模型配置表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `llm_model`;
CREATE TABLE `llm_model` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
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
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='大模型配置';

INSERT INTO `llm_model` (`name`, `model_id`, `provider`, `description`, `is_default`, `status`) VALUES
('DeepSeek Chat', 'deepseek-chat', 'deepseek', 'DeepSeek V3 对话模型', TRUE, 1),
('GPT-3.5 Turbo', 'gpt-3.5-turbo', 'openai', 'OpenAI GPT-3.5 Turbo', FALSE, 1),
('GPT-4', 'gpt-4', 'openai', 'OpenAI GPT-4', FALSE, 1);

-- ------------------------------------------------------------
-- 5. 对话会话表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation` (
    `conversation_id` VARCHAR(64) NOT NULL COMMENT '会话唯一标识',
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `title` VARCHAR(200) DEFAULT NULL COMMENT '会话标题',
    `user_id` VARCHAR(40) DEFAULT NULL COMMENT '用户ID',
    `model_id` BIGINT DEFAULT NULL COMMENT '使用的模型ID',
    `status` INT DEFAULT 1 COMMENT '1:正常 0:已删除',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_conversation_id` (`conversation_id`),
    CONSTRAINT `fk_conversation_model` FOREIGN KEY (`model_id`) REFERENCES `llm_model` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话会话';

-- ------------------------------------------------------------
-- 6. 消息记录表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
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
    CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息记录';

-- ------------------------------------------------------------
-- 7. 数据对比任务表（config_json 内 datasource_id 为字符串业务ID）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_compare_task`;
CREATE TABLE `data_compare_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `name` VARCHAR(200) NOT NULL COMMENT '对比任务名称',
    `mode` VARCHAR(20) NOT NULL COMMENT '对比模式: TABLE-表模式 / SQL-SQL模式',
    `config_json` TEXT NOT NULL COMMENT '对比配置JSON(source/target/setting，即脚本模式内容)',
    `status` VARCHAR(20) NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/RUNNING/SUCCESS/FAILED',
    `creator` VARCHAR(100) DEFAULT NULL COMMENT '创建人',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据对比任务';

-- ------------------------------------------------------------
-- 8. 数据对比执行记录表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `data_compare_execution`;
CREATE TABLE `data_compare_execution` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `task_id` BIGINT NOT NULL COMMENT '对比任务ID',
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',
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
-- 9. 数据对比字段级结果表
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
-- 10. 对比联调示例表（A/B 两表，含差异数据，用于端到端验证）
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

SET FOREIGN_KEY_CHECKS = 1;
