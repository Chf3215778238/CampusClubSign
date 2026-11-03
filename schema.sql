-- ---------------------------------------------------------------------------
-- 校园社团签到管理系统 数据库初始化脚本
-- MySQL 8.0+ / utf8mb4
-- 用法: mysql -u root -p < schema.sql
-- 说明: 表结构与 src/main/java/com/club/dao/*.java 中的 SQL 完全对应
-- ---------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS campus_club
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE campus_club;

DROP TABLE IF EXISTS `sign_in`;
DROP TABLE IF EXISTS `sign_up`;
DROP TABLE IF EXISTS `activity`;
DROP TABLE IF EXISTS `club`;
DROP TABLE IF EXISTS `user`;

-- 用户表: role = student(学生) / clubAdmin(社团管理员) / superAdmin(超级管理员)
CREATE TABLE `user` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    `password`    VARCHAR(100) NOT NULL COMMENT '登录密码(明文存储,仅课程实验用)',
    `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT '角色: student/clubAdmin/superAdmin',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 社团表: admin_id 指向负责该社团的 clubAdmin 用户
CREATE TABLE `club` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `club_name`   VARCHAR(100) NOT NULL COMMENT '社团名称',
    `intro`       VARCHAR(2000) DEFAULT NULL COMMENT '社团简介',
    `admin_id`    INT          DEFAULT NULL COMMENT '负责管理员(user.id)',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_club_admin` (`admin_id`),
    CONSTRAINT `fk_club_admin` FOREIGN KEY (`admin_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团表';

-- 活动表: status = normal(进行中) / end(已结束) / cancel(已取消)
CREATE TABLE `activity` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    `club_id`     INT          NOT NULL COMMENT '所属社团(club.id)',
    `title`       VARCHAR(200) NOT NULL COMMENT '活动标题',
    `content`     TEXT         COMMENT '活动详情',
    `tag`         VARCHAR(20)  DEFAULT '综合' COMMENT '活动标签',
    `points`      INT          NOT NULL DEFAULT 0 COMMENT '可获积分',
    `start_time`  DATETIME     NOT NULL COMMENT '活动开始时间',
    `end_time`    DATETIME     NOT NULL COMMENT '活动结束时间',
    `sign_start`  DATETIME     NOT NULL COMMENT '报名开始时间',
    `sign_end`    DATETIME     NOT NULL COMMENT '报名截止时间',
    `max_num`     INT          NOT NULL DEFAULT 0 COMMENT '人数上限,0 表示不限',
    `status`      VARCHAR(20)  NOT NULL DEFAULT 'normal' COMMENT '状态: normal/end/cancel',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_activity_club` (`club_id`),
    CONSTRAINT `fk_activity_club` FOREIGN KEY (`club_id`) REFERENCES `club` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '社团活动表';

-- 报名表: 同一用户对同一活动只能报名一次
CREATE TABLE `sign_up` (
    `id`          INT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `activity_id` INT      NOT NULL COMMENT '活动(activity.id)',
    `user_id`     INT      NOT NULL COMMENT '用户(user.id)',
    `sign_time`   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_signup_activity_user` (`activity_id`, `user_id`),
    KEY `idx_signup_user` (`user_id`),
    CONSTRAINT `fk_signup_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_signup_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动报名表';

-- 签到表: 同一用户对同一活动只能签到一次
CREATE TABLE `sign_in` (
    `id`           INT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `activity_id`  INT      NOT NULL COMMENT '活动(activity.id)',
    `user_id`      INT      NOT NULL COMMENT '用户(user.id)',
    `sign_in_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_signin_activity_user` (`activity_id`, `user_id`),
    KEY `idx_signin_user` (`user_id`),
    CONSTRAINT `fk_signin_activity` FOREIGN KEY (`activity_id`) REFERENCES `activity` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_signin_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '活动签到表';

-- ---------------------------------------------------------------------------
-- 示例数据(可直接删掉)
-- 默认密码统一为 123456
-- ---------------------------------------------------------------------------

INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `phone`) VALUES
('admin',     '123456', '超级管理员', 'superAdmin', '13800000000'),
('clubadmin', '123456', '张社长',     'clubAdmin',  '13800000001'),
('student',   '123456', '李同学',     'student',    '13800000002');

INSERT INTO `club` (`club_name`, `intro`, `admin_id`) VALUES
('摄影协会', '校园摄影爱好者聚集地,定期组织外拍与人像讲座。', 2),
('篮球社',   '每周训练与联赛,欢迎热爱篮球的同学加入。', NULL);

INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`, `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`) VALUES
(1, '秋季校园外拍', '集合地点:图书馆门口,自带相机或手机,活动结束后提交 3 张作品。', '文体', 5,
 '2026-11-10 09:00:00', '2026-11-10 12:00:00', '2026-11-01 08:00:00', '2026-11-09 20:00:00', 30, 'normal'),
(2, '新生篮球友谊赛', '以院系为单位组队,报名后请在活动详情页按时签到。', '体育', 8,
 '2026-11-15 15:00:00', '2026-11-15 18:00:00', '2026-11-01 08:00:00', '2026-11-14 18:00:00', 40, 'normal');

INSERT INTO `sign_up` (`activity_id`, `user_id`) VALUES (1, 3);
INSERT INTO `sign_in` (`activity_id`, `user_id`) VALUES (1, 3);
