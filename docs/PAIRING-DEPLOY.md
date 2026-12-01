# 配对部署记录（CampusClubSign ⇄ 校园跑腿任务系统）

## 一、配对双方

| 角色 | 姓名 | GitHub | 仓库 | 技术栈 |
| --- | --- | --- | --- | --- |
| 本人 | 陈寒峰（24110741098） | Chf3215778238 | <https://github.com/Chf3215778238/CampusClubSign> | Java EE 8（`javax.servlet.*`）+ Tomcat 9 + MySQL 8 |
| 搭档 | 郑红 | kiyoyam | <https://github.com/kiyoyam/IdeaProjects> | Spring Boot 2.7.18 + MyBatis-Plus + MySQL 8 + Vue 3 |

协作权限：本人已在 GitHub 仓库 `Settings → Collaborators and teams` 中添加搭档 `kiyoyam` 为协作者（Write），用于其部署与提交改动。

## 二、方向一：本人部署搭档项目（校园跑腿任务系统）

按对方 `README.md` 的"五、快速启动"执行，实测记录见 `docs/partner-deploy-log.md`。

## 三、方向二：搭档部署本人项目（CampusClubSign）

请搭档按下表逐项确认，任一项失败请记录现象与报错：

| 步骤 | 命令 | 预期 | 结果 |
| --- | --- | --- | --- |
| 1 取得代码 | `git clone https://github.com/Chf3215778238/CampusClubSign.git` | 得到 3 个顶层目录（`src`、`schema.sql`、`pom.xml`、`DEPLOY.md`） | 待填 |
| 2 初始化数据库 | `mysql -uroot -p --default-character-set=utf8mb4 < schema.sql` | `campus_club` 库中 5 张表 | 待填 |
| 3 配置连接 | 编辑 `src/main/webapp/WEB-INF/classes/db.properties` | 端口/口令与本机一致 | 待填 |
| 4 构建 | `mvn clean package -DskipTests` | `target/campus-sign-1.0-SNAPSHOT.war` | 待填 |
| 5 部署 | 复制 WAR 到 `%CATALINA_HOME%\webapps\campus-club.war`，启动 Tomcat 9 | 日志出现部署成功 | 待填 |
| 6 探活 | `curl http://127.0.0.1:8080/campus-club/health` | `{"status":"UP","database":"8.0.28"}` | 待填 |
| 7 登录 | `student / 123456` | 进入活动列表 | 待填 |

## 四、部署确认单（搭档填写）

```
部署人：郑红（kiyoyam）
部署环境：Windows __ / JDK ____ / Tomcat ____ / MySQL ____
部署结果：成功 / 部分成功 / 未成功
遇到的卡点：
证据（/health 返回或登录页截图）：
日期：
```
