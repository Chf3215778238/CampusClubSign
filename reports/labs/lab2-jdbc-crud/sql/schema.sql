-- 实验二：学生成绩查询与录入（Java EE 8 + MySQL 8.0）
-- 数据库：jee_lab 字符集 utf8mb4
DROP DATABASE IF EXISTS jee_lab;
CREATE DATABASE jee_lab DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE jee_lab;

-- 成绩表：主键 + 4 个业务字段 + 创建时间
CREATE TABLE t_score (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    student_no   VARCHAR(20)  NOT NULL COMMENT '学号',
    student_name VARCHAR(30)  NOT NULL COMMENT '姓名',
    course_name  VARCHAR(60)  NOT NULL COMMENT '课程名称',
    score        DECIMAL(5,1) NOT NULL COMMENT '成绩（0-100，一位小数）',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_course (student_no, course_name),
    CONSTRAINT ck_score_range CHECK (score >= 0 AND score <= 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '学生成绩表';

-- 至少 2 组测试数据（实际给出 5 组）
INSERT INTO t_score (student_no, student_name, course_name, score) VALUES
('24110741001', '张伟',   'Java EE 程序设计', 92.5),
('24110741002', '李娜',   'Java EE 程序设计', 86.0),
('24110741003', '王强',   'Java EE 程序设计', 78.5),
('24110741001', '张伟',   '数据库原理',       88.0),
('24110741004', '赵敏',   '数据库原理',       95.5);

-- 应用账号（实验三起用于登录，避免应用直接使用 root）
CREATE USER IF NOT EXISTS 'jee'@'%' IDENTIFIED WITH mysql_native_password BY 'Jee@2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON jee_lab.* TO 'jee'@'%';
FLUSH PRIVILEGES;
