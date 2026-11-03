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
```

## 本地运行

1. 准备环境：JDK 8、Maven 3.6+、MySQL 8。
2. 创建数据库（表由 DAO 中的 SQL 使用，需自行建表）：

   ```sql
   CREATE DATABASE campus_club DEFAULT CHARACTER SET utf8mb4;
   ```

   涉及的数据表：`user`、`club`、`activity`、`sign_up`、`sign_in`。
3. 修改数据库连接：编辑 `src/main/java/com/club/util/DBUtil.java`，填写本机 MySQL 的账号密码。
4. 启动：

   ```bash
   mvn clean tomcat7:run
   ```

5. 浏览器访问 <http://localhost:8080/>。

## 说明

- `DBUtil.java` 中的连接信息为本机开发用的 `root/root`，正式部署请改为自己的账号，或改用外部配置文件。
- 未提交 `target/`、`.idea/`、`*.log` 等构建产物与本机配置，见 `.gitignore`。
