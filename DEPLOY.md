# DEPLOY.md — 校园社团活动系统（CampusClubSign）部署手册

> 目标读者：**没有参与本项目开发**的同学或老师。按本文从上到下执行，即可在一台全新的
> Windows 机器上把系统跑起来并验证核心功能。
> 技术栈固定为 **Java EE 8（`javax.*`）+ Tomcat 9 + JDK 8/11 + MySQL 8**，**不使用 Tomcat 10+，
> 不使用 `jakarta.*` 包**。

---

## 1. 环境前提

| 组件 | 版本要求 | 本机验证版本 | 检查命令 |
| --- | --- | --- | --- |
| 操作系统 | Windows 10/11 x64 | Windows 11 | `ver` |
| JDK | 8 或 11 | Temurin **11.0.33.1** | `java -version` |
| Maven（可选） | 3.6+ | **3.9.16** | `mvn -v` |
| Tomcat | **9.0.x**（禁止 10+） | **9.0.124** | `catalina.bat version` |
| MySQL | **8.0.x** | **8.0.28** | `mysql -uroot -p -e "select version()"` |

环境变量：

```bat
set JAVA_HOME=D:\java\jdk-11
set CATALINA_HOME=D:\java\apache-tomcat-9.0.124
set PATH=%JAVA_HOME%\bin;%PATH%
```

> 注意：Tomcat 10 起 Servlet API 包名从 `javax.servlet` 改为 `jakarta.servlet`，
> 本项目所有 `import javax.servlet.*` 会全部编译失败，因此**必须使用 Tomcat 9**。

## 2. 获取代码

```bat
git clone https://github.com/Chf3215778238/CampusClubSign.git
cd CampusClubSign
```

## 3. 数据库初始化

1）创建库、表与示例数据（脚本会先 `DROP TABLE`，全新环境可放心执行）：

```bat
mysql -u root -p --default-character-set=utf8mb4 < schema.sql
```

2）确认结果（应有 5 张表）：

```bat
mysql -u root -p -e "use campus_club; show tables;"
```

期望输出：

```
+-----------------------+
| Tables_in_campus_club |
+-----------------------+
| activity              |
| club                  |
| sign_in               |
| sign_up               |
| user                  |
+-----------------------+
```

3）演示数据（可选，用于验证报名/签到规则）：

```bat
mysql -u root -p --default-character-set=utf8mb4 < sql/demo-data.sql
```

## 4. 数据库连接配置

**方式 A：配置文件（推荐）**
编辑 `src/main/webapp/WEB-INF/classes/db.properties`：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://127.0.0.1:3306/campus_club?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的密码
```

**方式 B：环境变量（优先级最高，适合多环境部署）**

```bat
set CAMPUS_DB_URL=jdbc:mysql://127.0.0.1:3306/campus_club?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8
set CAMPUS_DB_USER=root
set CAMPUS_DB_PASSWORD=你的密码
```

> 如果 MySQL 装在非 3306 端口（例如本机 3307），只需改 URL 里的端口，代码不用动。

## 5. 构建

```bat
mvn clean package -DskipTests
```

产物：`target/campus-sign-1.0-SNAPSHOT.war`（约 6.4 MB，含 JSTL 与 Druid）。

若没有 Maven，也可用 JDK 直接编译打包（本课程实验环境使用的方式）：

```bat
javac -encoding UTF-8 -source 11 -target 11 -cp "servlet-api.jar;jsp-api.jar;druid-1.2.20.jar;mysql-connector-java-8.0.28.jar;jstl-1.2.jar" -d build\classes src\main\java\com\club\**\*.java
```

## 6. 启动

**方式 A：Tomcat 9 手动部署（脱离 IDE，推荐）**

```bat
copy target\campus-sign-1.0-SNAPSHOT.war %CATALINA_HOME%\webapps\campus-club.war
%CATALINA_HOME%\bin\startup.bat
```

**方式 B：Maven 插件（IDEA 社区版常用）**

```bat
mvn tomcat7:run
```

默认端口 8080、上下文路径 `/`。

## 7. 验证

1）健康检查（返回 `status:UP` 且 `database` 为版本号，则容器与数据库都正常）：

```bat
curl http://127.0.0.1:8080/campus-club/health
```

期望：

```json
{"status":"UP","app":"campus-club","javaVersion":"11.0.33.1","servletApi":"4.0","database":"8.0.28","time":"..."}
```

2）打开登录页：<http://127.0.0.1:8080/campus-club/jsp/login.jsp>

3）用示例账号登录并走一遍主流程：

| 账号 | 密码 | 角色 | 验证点 |
| --- | --- | --- | --- |
| `student` | `123456` | 学生 | 浏览活动 → 报名 → 查看个人中心 → 签到 |
| `clubadmin` | `123456` | 社团管理员 | 查看本社团活动、报名名单 |
| `admin` | `123456` | 超级管理员 | 社团与活动管理、查看报名/签到名单 |

4）局域网访问（验证“脱离本机”）：把 `127.0.0.1` 换成部署机内网 IP，例如
<http://192.168.150.162:8080/campus-club/jsp/login.jsp>，并在 Windows 防火墙放行 8080：

```bat
netsh advfirewall firewall add rule name="Tomcat8080" dir=in action=allow protocol=TCP localport=8080
```

## 8. 常见问题（故障分支）

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 启动日志 `Address already in use: bind` | 8080 被占用（如另一个 Tomcat、IDEA 插件） | `netstat -ano \| findstr :8080` 找到 PID 后结束进程，或改 `conf/server.xml` 的 Connector 端口 |
| 页面 404 `/campus-club/jsp/login.jsp` | WAR 名与上下文路径不一致，或 Tomcat 尚未解压完 | 等 10~20 秒；确认 `webapps\campus-club\jsp\login.jsp` 存在；访问路径必须带上下文 `/campus-club` |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | 驱动未打进 `WEB-INF/lib` | 确认 `mvn package` 含 mysql-connector 依赖，或手工把 jar 放进 `WEB-INF\lib` |
| `Access denied for user 'root'@'localhost'` | 口令错或未授权 | 核对 `db.properties`；`ALTER USER 'root'@'localhost' IDENTIFIED BY '...';` |
| 页面中文乱码 | 连接串缺 `characterEncoding=UTF-8`，或表/库不是 utf8mb4 | 连接串补参数；`ALTER DATABASE campus_club CHARACTER SET utf8mb4;` |
| 登录后 500 / 空白页 | 数据库连不上导致 DAO 抛异常 | 先访问 `/health` 确认 `database` 字段，再查 `logs\catalina.*.log` |
| 编译报 `package javax.servlet does not exist` | 用了 Tomcat 10 或 JDK 17+ 未配 servlet-api | 换 Tomcat 9；确认 `javax.servlet-api` 为 `provided` |
| 报名提示“名额已满”但实际有空位 | `max_num` 统计的是有效报名数，取消后释放 | 刷新页面；`select count(*) from sign_up where activity_id=?` 核对 |

## 9. 停止与清理

```bat
%CATALINA_HOME%\bin\shutdown.bat
```

清空业务数据（保留表结构）：`TRUNCATE TABLE sign_in; TRUNCATE TABLE sign_up;`
