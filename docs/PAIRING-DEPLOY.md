# 配对部署记录（CampusClubSign ⇄ 校园跑腿任务系统）

## 一、配对双方

| 角色 | 姓名（学号） | GitHub | 仓库 | 技术栈 |
| --- | --- | --- | --- | --- |
| 本人 | 陈寒峰（24110741098） | Chf3215778238 | <https://github.com/Chf3215778238/CampusClubSign> | Java EE 8（`javax.servlet.*`）+ Tomcat 9 + MySQL 8 |
| 搭档 | 郑红（24110741104，24 软工 2 班） | kiyoyam | <https://github.com/kiyoyam/IdeaProjects> | Spring Boot 2.7.18 + MyBatis-Plus + MySQL 8 + Vue 3 |

协作权限：本人已在 GitHub 仓库 `Settings → Collaborators and teams` 中添加搭档 `kiyoyam` 为协作者（Write），用于其部署与提交改动。

## 二、方向一：本人部署搭档项目（校园跑腿任务系统）

按对方 `README.md` 的「五、快速启动」执行：`mvn -DskipTests package` 构建成功（`BUILD SUCCESS`，产物 `errand-server-1.0.0.jar`），服务启动后以 `stu001 / 123456` 登录，任务列表接口返回 3 条示例任务（PICKUP / BUY / DELIVERY），其余功能按 README 逐项走通。该过程的完整日志与截图随实验七报告提交，本仓库不重复收录。

## 三、方向二：搭档部署本人项目（CampusClubSign）

2026-12-01，郑红（kiyoyam）在自己机器上按 `README.md` 独立复现部署，全过程与运行截图见回执 `docs/partner/部署回执-CampusClubSign-郑红.pdf`（3 页）。部署时的代码提交为 `84aeeec`，逐项结果如下：

| 步骤 | 命令 / 操作 | 预期 | 结果 |
| --- | --- | --- | --- |
| 1 取得代码 | `git clone https://github.com/Chf3215778238/CampusClubSign.git` | 得到 `src`、`pom.xml`、`schema.sql`、`README.md` | ✅ 成功，拉取 42 个对象 |
| 2 初始化数据库 | `mysql --default-character-set=utf8mb4 -uroot -p < schema.sql` | `campus_club` 库中 5 张表 | ✅ 成功：建库 `campus_club`、5 张表、3 个示例账号（首次漏写字符集参数报 ERROR 1406，见下方卡点） |
| 3 配置连接 | 改 `src/main/java/com/club/util/DBUtil.java` 中数据库口令 | 与本机 MySQL 一致 | ✅ 成功（仅改本机副本，未提交、未推送） |
| 4 构建 | `mvn clean package -DskipTests` | 产出 `target/campus-sign-1.0-SNAPSHOT.war` | ✅ `BUILD SUCCESS` |
| 5 启动 | `mvn tomcat7:run` | 内嵌 Tomcat 监听 8080 | ✅ Tomcat 7.0.47 启动，监听 `http://localhost:8080/` |
| 6 访问 | 浏览器打开 `http://localhost:8080/jsp/login.jsp` | 登录页返回 200 | ✅ HTTP 200，登录页正常 |
| 7 登录与主流程 | `student` / `clubadmin` / `admin`（密码均 `123456`） | 三角色进入各自首页并完成报名、签到 | ✅ 全部通过 |

**功能验证（回执第三节，6 项全部通过）**：学生登录、活动列表、活动详情、报名 / 签到、社团管理员查看报名名单与签到名单、超级管理员进入社团与活动管理。

**一处环境偏差（如实记录）**：郑红用 `mvn tomcat7:run`（内嵌 Tomcat 7.0.47）启动，`javax.servlet` / Servlet 3.0 兼容、功能全通，但与课程「Tomcat 9」基线不完全一致。该偏差由我方在实验七的加固部署补齐：Tomcat 9.0.124 手工部署 WAR，`/health` 返回 `servletApi` 为 4.0、`database` 为 8.0.28，`DEPLOY.md` 第 1 节同时写明禁止 Tomcat 10+、要求 Tomcat 9.0.x。另需说明：`/health` 端点是本次部署之后（`712f386`）才加入的，所以上表第 6 步的验收依据是登录页，不是 `/health`。

**回执 5 条改进建议的落实位置**：① 导入命令补 `--default-character-set=utf8mb4` → `DEPLOY.md` 第 3 节；② 数据库口令外置 → `DBUtil` 改为「系统属性 > 环境变量 > `db.properties`」三级取值；③ 说明插件版本、端口占用与「打包 war 后部署到 Tomcat 9」 → `DEPLOY.md` 第 6、8 节；④ 抽出独立的部署手册 → `DEPLOY.md`（`ad33439`）；⑤ 减少部署者「猜地址、猜账号」的成本 → `README.md` 的默认账号表 + `DEPLOY.md` 第 7 节的访问地址清单 + `deploy/verify.bat` 一键验证（未改应用启动日志）。

## 四、部署确认单（已由双方确认）

状态：**部署成功**。2026-12-01 由郑红执行并出具回执，2026-12-02 由陈寒峰复核回执、归档至 `docs/partner/` 并在本仓库登记。

```
部署人：郑红（kiyoyam，24110741104）
部署环境：Windows 11 家庭中文版 / JDK 1.8.0_504 / Maven 3.9.16 / MySQL 8.0.36 /
          tomcat7-maven-plugin（内嵌 Tomcat 7.0.47）
部署结果：成功——学生、社团管理员、超级管理员三个账号均可登录并完成主流程
遇到的卡点：导入 schema.sql 时未指定字符集，MySQL 报 ERROR 1406
            （Data too long for column 'real_name'）；加 --default-character-set=utf8mb4 后导入成功
证据：登录页 http://localhost:8080/jsp/login.jsp 返回 HTTP 200；
      登录页、活动列表、活动详情、社团管理员报名名单 4 张运行截图见回执第 2、3 页
日期：2026-12-01
搭档确认：陈寒峰（24110741098）　确认日期：2026-12-02
```

本节的结论与 `README.md`「配对部署验证」一节、回执 PDF 三者一致：**部署成功**，唯一偏差是运行环境为内嵌 Tomcat 7.0.47，已由我方 Tomcat 9 加固部署补齐。
