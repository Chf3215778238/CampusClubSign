-- 演示数据：把活动时间调整到“当前时间”附近，便于验证报名与签到的完整闭环
USE campus_club;

-- 1) 一个正在报名中的活动（报名窗口覆盖当前时间）
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (1, '校园摄影作品分享会', '图书馆三楼报告厅，现场点评与器材体验，参与者可获得社团积分。', '文体', 5,
        DATE_ADD(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 3 HOUR),
        DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), 50, 'normal');

-- 2) 一个名额已满的活动（max_num = 1，已有人报名）
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (2, '篮球社战术训练（限额 1 人）', '限额演示数据，用于验证名额上限规则。', '体育', 3,
        DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY) + INTERVAL 2 HOUR,
        DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY), 1, 'normal');

-- 3) 一个报名已截止的活动
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (1, '摄影协会招新宣讲', '报名截止时间已过，用于验证报名时间窗规则。', '综合', 2,
        DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + INTERVAL 2 HOUR,
        DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 100, 'normal');

-- 4) 一个正在进行中的活动，用于验证现场签到（签到窗口 = 活动开始~结束）
INSERT INTO `activity` (`club_id`, `title`, `content`, `tag`, `points`,
                        `start_time`, `end_time`, `sign_start`, `sign_end`, `max_num`, `status`)
VALUES (2, '新生篮球友谊赛（现场签到演示）', '活动正在进行，已报名同学可在详情页签到。', '体育', 8,
        DATE_SUB(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 90 MINUTE),
        DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 1 HOUR), 40, 'normal');

-- 给限额活动预置 1 条报名，制造“名额已满”
INSERT INTO `sign_up` (`activity_id`, `user_id`)
SELECT a.id, 2 FROM `activity` a WHERE a.title = '篮球社战术训练（限额 1 人）' LIMIT 1;
