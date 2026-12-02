# 校园社团签到管理系统（CampusClubSign）

基于 **Servlet + JSP + MySQL** 的校园社团活动管理与签到系统，课程实验 / 小组作业项目。

## 功能

- 用户：注册、登录、找回密码、个人资料修改、个人中心
- 社团：社团浏览与管理（管理员新增 / 修改社团）
- 活动：活动列表、活动详情、活动管理（管理员新增 / 修改活动）
- 报名与签到：学生报名活动、现场签到；管理员查看报名列表 / 签到列表
- 角色：普通用户、社团管理员、超级管理员，登录后进入不同首页

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 后端 | Java 8、Servlet 3.1、JSP + JSTL |
| 数据库 | MySQL 8（Druid 连接池） |
| 构建 | Maven（`war` 打包） |
| 运行 | `tomcat7-maven-plugin` 内嵌 Tomcat |

## 目录结构

```
src/main/java/com/club/
├── dao/       数据访问层（UserDao、ClubDao、ActivityDao、SignUpDao、SignInDao）
├── entity/    实体类（User、Club、Activity、SignUp、SignIn）
├── filter/    EncodingFilter（统一 UTF-8 编码）
├── servlet/   控制器（登录、注册、活动、社团、报名、签到等）
└── util/      DBUtil（Druid 数据源）
src/main/webapp/
├── jsp/       页面
├── static/    样式文件
└── WEB-INF/   web.xml
schema.sql     数据库初始化脚本（建库、建表、示例数据）
```

## 本地运行

1. 准备环境：JDK 8、Maven 3.6+、MySQL 8。
2. 初始化数据库：导入根目录的 `schema.sql`（建库、5 张表、少量示例数据）：

   ```bash
   mysql -u root -p < schema.sql
   ```

   也可以在 Navicat / IDEA 的数据库工具里直接运行该脚本。涉及的数据表：`user`、`club`、`activity`、`sign_up`、`sign_in`。

3. 修改数据库连接：编辑 `src/main/java/com/club/util/DBUtil.java`，填写本机 MySQL 的账号密码。
4. 启动：

   ```bash
   mvn clean tomcat7:run
   ```

5. 浏览器访问 <http://localhost:8080/>。

## 默认账号（来自 schema.sql 示例数据）

| 账号 | 密码 | 角色 | 能力 |
| --- | --- | --- | --- |
| `admin` | `123456` | 超级管理员（superAdmin） | 管理社团、分配社团管理员 |
| `clubadmin` | `123456` | 社团管理员（clubAdmin） | 管理本社团活动、查看报名 / 签到名单 |
| `student` | `123456` | 学生（student） | 浏览活动、报名、签到、查看个人中心 |

## 数据库表

| 表 | 说明 |
| --- | --- |
| `user` | 用户，`role` 区分 student / clubAdmin / superAdmin |
| `club` | 社团，`admin_id` 指向负责的社团管理员 |
| `activity` | 活动，`status` 为 normal / end / cancel |
| `sign_up` | 报名记录，`(activity_id, user_id)` 唯一 |
| `sign_in` | 签到记录，`(activity_id, user_id)` 唯一 |

## 说明

- `DBUtil.java` 中的连接信息为本机开发用的 `root/root`，正式部署请改为自己的账号，或改用外部配置文件。
- 未提交 `target/`、`.idea/`、`*.log` 等构建产物与本机配置，见 `.gitignore`。

## 部署

从零部署（构建 WAR、初始化数据库、启动 Tomcat 9、健康检查、8 类故障分支）见 **[DEPLOY.md](DEPLOY.md)**；
也可用 `docker-compose.yml` 一键启动 Tomcat 9 + MySQL 8（需 Docker 环境）。

```bash
mvn clean package -DskipTests            # 构建 WAR
curl http://127.0.0.1:8080/campus-club/health   # 部署后探活
```

## 配对部署验证

本项目已由**郑红（kiyoyam）**于 2026-12-01 在 Windows 11 家庭中文版 + JDK 1.8.0_504 + MySQL 8.0.36 + tomcat7-maven-plugin（内嵌 Tomcat 7.0.47）环境中独立部署成功：`http://localhost:8080/jsp/login.jsp` 返回 200，学生 / 社团管理员 / 超级管理员三角色均可登录并完成报名与签到。

部署回执：`docs/partner/部署回执-CampusClubSign-郑红.pdf`（3 页，含步骤、结果、5 条改进建议）；逐项检查表与确认单见 `docs/PAIRING-DEPLOY.md`。
