-- TodoApp 数据库建表脚本
-- 数据库: todoapp

CREATE TABLE IF NOT EXISTS `todos` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(255) NOT NULL COMMENT '待办事项标题',
    `description` TEXT COMMENT '待办事项描述',
    `completed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '完成状态: 0-未完成, 1-已完成',
    `priority` INT NOT NULL DEFAULT 0 COMMENT '优先级: 0-普通, 1-低, 2-中, 3-高',
    `due_date` DATETIME NULL COMMENT '截止日期',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_completed` (`completed`),
    INDEX `idx_priority` (`priority`),
    INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='待办事项表';
