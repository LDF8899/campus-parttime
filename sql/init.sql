-- ============================================================
-- 校园兼职管理系统 - 数据库初始化脚本
-- MySQL 8.0 | Docker 端口 3307
-- ============================================================

CREATE DATABASE IF NOT EXISTS campus_parttime
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_parttime;

-- -----------------------------------------------------------
-- 用户表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
  `id`                  bigint PRIMARY KEY AUTO_INCREMENT,
  `username`            varchar(50)  NOT NULL UNIQUE COMMENT '登录账号',
  `password`            varchar(255) NOT NULL COMMENT 'BCrypt 加密密码',
  `role`                enum('student','business','admin') NOT NULL DEFAULT 'student',
  `real_name`           varchar(50)  DEFAULT NULL COMMENT '真实姓名',
  `phone`               varchar(20)  DEFAULT NULL,
  `email`               varchar(100) DEFAULT NULL,
  `status`              tinyint      DEFAULT 1 COMMENT '1启用 0禁用',
  `approve_status`      tinyint      DEFAULT 1 COMMENT '商家专用: 1待审核 2通过 3拒绝',
  `break_count`         int          DEFAULT 0 COMMENT '违约次数',
  `blacklist_end_time`  datetime     DEFAULT NULL COMMENT '拉黑截止时间',
  `create_time`         datetime     DEFAULT CURRENT_TIMESTAMP,
  `update_time`         datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 兼职岗位表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `job` (
  `id`            bigint PRIMARY KEY AUTO_INCREMENT,
  `business_id`   bigint       NOT NULL COMMENT '商家用户id',
  `title`         varchar(100) NOT NULL COMMENT '岗位标题',
  `description`   text         NOT NULL COMMENT '岗位描述',
  `salary`        varchar(50)  DEFAULT NULL COMMENT '薪资说明',
  `location`      varchar(200) DEFAULT NULL COMMENT '工作地点',
  `latitude`      decimal(10,7) DEFAULT NULL COMMENT '纬度',
  `longitude`     decimal(10,7) DEFAULT NULL COMMENT '经度',
  `requirements`  text         DEFAULT NULL COMMENT '任职要求',
  `status`        tinyint      DEFAULT 1 COMMENT '1待审核 2已通过 3已拒绝 4已下架',
  `audit_remark`  varchar(255) DEFAULT NULL COMMENT '审核备注',
  `create_time`   datetime     DEFAULT CURRENT_TIMESTAMP,
  `update_time`   datetime     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`business_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 报名申请表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `application` (
  `id`          bigint PRIMARY KEY AUTO_INCREMENT,
  `job_id`      bigint   NOT NULL COMMENT '岗位id',
  `student_id`  bigint   NOT NULL COMMENT '学生用户id',
  `apply_time`  datetime DEFAULT CURRENT_TIMESTAMP,
  `status`      tinyint  DEFAULT 1 COMMENT '1待确认 2已录用 3已拒绝 4已完成 5违约',
  `remark`      varchar(255) DEFAULT NULL,
  FOREIGN KEY (`job_id`)     REFERENCES `job`(`id`),
  FOREIGN KEY (`student_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 评价表（学生对岗位/商家的评价）
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `evaluation` (
  `id`          bigint PRIMARY KEY AUTO_INCREMENT,
  `job_id`      bigint NOT NULL COMMENT '岗位id',
  `student_id`  bigint NOT NULL COMMENT '学生用户id',
  `rating`      int    NOT NULL COMMENT '评分 1-5',
  `comment`     text   DEFAULT NULL COMMENT '评价内容',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`job_id`)     REFERENCES `job`(`id`),
  FOREIGN KEY (`student_id`) REFERENCES `user`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- AI 企业安全核查日志表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ai_audit_log` (
  `id`            bigint PRIMARY KEY AUTO_INCREMENT,
  `company_name`  varchar(100) NOT NULL,
  `credit_code`   varchar(50)  DEFAULT NULL,
  `job_desc`      text         DEFAULT NULL,
  `result_json`   text         COMMENT 'AI返回原始JSON结果',
  `create_time`   datetime     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -----------------------------------------------------------
-- 初始管理员账号（密码: 123456 的 BCrypt 值）
-- -----------------------------------------------------------
INSERT INTO `user` (`username`, `password`, `role`, `real_name`, `phone`, `email`, `status`, `approve_status`)
VALUES (
  'admin',
  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi',
  'admin',
  '系统管理员',
  '13800000000',
  'admin@campus.com',
  1,
  1
) ON DUPLICATE KEY UPDATE `username` = `username`;
