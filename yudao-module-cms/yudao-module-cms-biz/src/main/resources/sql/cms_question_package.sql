-- 题库套餐表
CREATE TABLE IF NOT EXISTS `cms_question_package` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
    `name` varchar(100) NOT NULL COMMENT '套餐名称',
    `column_id` bigint NOT NULL COMMENT '关联栏目ID（终极栏目）',
    `price` int NOT NULL DEFAULT 0 COMMENT '套餐价格（单位：分）',
    `original_price` int NOT NULL DEFAULT 0 COMMENT '原价（单位：分）',
    `valid_days` int NOT NULL DEFAULT 0 COMMENT '有效期（天），0表示永久有效',
    `question_limit` int NOT NULL DEFAULT 0 COMMENT '题目数量限制，0表示不限制',
    `practice_limit` int NOT NULL DEFAULT 0 COMMENT '允许做题次数，0表示不限制',
    `description` varchar(500) DEFAULT NULL COMMENT '套餐描述',
    `icon` varchar(255) DEFAULT NULL COMMENT '套餐图标',
    `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
    `status` int NOT NULL DEFAULT 0 COMMENT '状态 0-启用 1-禁用',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_column_id` (`column_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题库套餐';