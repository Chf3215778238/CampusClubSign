-- 实验三：登录 / 会话 / 过滤器 / JSTL 改造所需的用户表
USE jee_lab;

CREATE TABLE IF NOT EXISTS sys_user (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(40) NOT NULL COMMENT '登录名',
    password   CHAR(64)    NOT NULL COMMENT 'SHA-256 十六进制摘要',
    real_name  VARCHAR(30) NOT NULL COMMENT '真实姓名',
    role       VARCHAR(20) NOT NULL DEFAULT 'TEACHER' COMMENT '角色：ADMIN/TEACHER',
    enabled    TINYINT(1)  NOT NULL DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '系统用户表';

-- 口令不明文入库：直接存 SHA-256 摘要，Java 侧用同样的算法校验
INSERT INTO sys_user (username, password, real_name, role) VALUES
('admin', SHA2('Admin@123', 256), '系统管理员', 'ADMIN'),
('teacher', SHA2('Teacher@123', 256), '张老师', 'TEACHER')
ON DUPLICATE KEY UPDATE password = VALUES(password);
