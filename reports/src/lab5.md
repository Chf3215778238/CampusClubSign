## 一、实验目的与要求

本实验完成个人项目的核心业务闭环（登录 → 浏览活动 → 报名 → 看到结果），加入真实业务规则；对 AI 生成代码做正确性、安全性、可维护性三层审查；把 Java EE 8 项目部署到脱离 IDE 的可访问环境，并写出可复现的 `DEPLOY.md`。

## 二、核心业务闭环与业务规则

闭环用例：**学生登录 → 活动列表 → 活动详情 → 报名 → 我的报名/个人中心 → 现场签到**。实验四的 MVP 只有 CRUD，本实验补齐五条真实规则，集中到 `SignUpService`：

| 编号 | 业务规则 | 违反时的提示（实测） |
| --- | --- | --- |
| R1 | 活动必须处于 `normal` 状态才能报名 | 该活动当前状态为"已结束/已取消"，无法报名 |
| R2 | 当前时间必须落在 `sign_start` ~ `sign_end` 报名时间窗内 | 报名已于 2026-11-30 14:34:40.0 截止 |
| R3 | 报名人数不得超过 `max_num`（0 表示不限） | 该活动名额已满（1/1） |
| R4 | 同一用户对同一活动只能报名一次 | 你已经报名该活动，无需重复报名 |
| R5 | 签到须已报名，且当前时间在活动开始~结束之间 | 未到签到时间或已过签到时间 / 已完成签到 |

规则代码：

[[CODE:campus-club/src/main/java/com/club/service/SignUpService.java|SignUpService.java：五条规则的集中实现（返回可展示的错误信息）]]

控制器只保留"取参数、调服务、回传消息"三件事，规则不再散落在 Servlet 中：

[[CODE:campus-club/src/main/java/com/club/servlet/SignUpServlet.java|SignUpServlet.java：改造后（规则下沉到 Service）]]

签到侧同样有校验（活动状态 + 时间窗 + 必须先报名），由 `SignInServlet` 实现：

[[CODE:campus-club/src/main/java/com/club/servlet/SignInServlet.java|SignInServlet.java：签到时间窗与报名前置校验]]

### 规则生效截图

| 场景 | 页面结果 |
| --- | --- |
| 重复报名 | 提示"你已经报名该活动，无需重复报名"，报名人数保持 1 |

![重复报名]([[SHOT:club_signup_duplicate.png|图 5-1 重复报名被拒绝：报名人数仍为 1，提示文字在"报名与签到"卡片顶部]])

| 场景 | 页面结果 |
| --- | --- |
| 名额已满 | 提示"该活动名额已满（1/1）"，报名入口仍显示但不产生新记录 |

![名额已满]([[SHOT:club_signup_full.png|图 5-2 名额上限规则生效：限额 1 人的活动在已有 1 人报名后拒绝新报名]])

| 场景 | 页面结果 |
| --- | --- |
| 报名已截止 | 提示"报名已于 2026-11-30 14:34:40.0 截止" |

![报名截止]([[SHOT:club_signup_expired.png|图 5-3 报名时间窗规则生效：报名截止时间已过的活动拒绝报名]])

| 场景 | 页面结果 |
| --- | --- |
| 签到成功 | 详情页显示"已完成签到"，个人中心积分与签到数同步增加 |

![签到成功]([[SHOT:club_signin_ok.png|图 5-4 现场签到成功：活动进行中、已报名用户签到后状态变为已完成签到]])

个人中心汇总了累计积分、已签到活动数、已报名活动数与积分明细，是闭环的"结果可见"环节：

![个人中心]([[SHOT:club_personal_center.png|图 5-5 个人中心：累计积分 13、已签到 2、已报名 3，含积分明细与签到明细]])

数据库侧的最终状态（节选真实查询结果）：

```
mysql> SELECT s.id,a.title,u.username,s.sign_time FROM sign_up s
    -> JOIN activity a ON a.id=s.activity_id JOIN user u ON u.id=s.user_id ORDER BY s.id;
+----+--------------------------------+----------+---------------------+
| id | title                          | username | sign_time           |
+----+--------------------------------+----------+---------------------+
|  1 | 秋季校园外拍                   | student  | 2026-12-01 14:33:52 |
|  2 | 校园摄影作品分享会             | student  | 2026-12-01 14:36:10 |
|  3 | 新生篮球友谊赛（现场签到演示） | student  | 2026-12-01 14:36:10 |
+----+--------------------------------+----------+---------------------+
```

## 三、AI 生成代码的三层审查

| 审查位置 | AI 原始输出 | 审查发现 | 处置 | 依据 |
| --- | --- | --- | --- | --- |
| `SignUpServlet` 报名逻辑 | "有则取消、无则插入"的两行分支，无任何校验 | **正确性**：活动已结束、名额已满、报名截止都能成功报名，与业务规则冲突 | 修改：抽出 `SignUpService`，补 R1~R5 五条规则 | 课程要求"至少包含一条真实业务规则，不能只有 CRUD"；实测已结束活动仍能报名 |
| `DBUtil` 连接配置 | `setUsername("root"); setPassword("root")` 硬编码 | **安全性**：口令明文入库且随仓库提交；换环境必须改代码重新打包 | 修改：读取 `db.properties`，并支持 `CAMPUS_DB_*` 环境变量覆盖 | 仓库为 public，硬编码口令等于公开凭据；容器化部署也需要外部注入配置 |
| `SignUpDao.countByActivity` | 每次报名都 `select count(*)` 后插入，无并发保护 | **可维护性/并发**：高并发下检查与插入之间存在竞态，可能超卖名额 | 保留现状但记录风险：`(activity_id,user_id)` 唯一键可防重复报名，名额超卖需在数据库层加锁或 `UPDATE ... WHERE count < max` | 课程规模下并发压力小，先记录再演进，避免过度设计 |

审查后修改的代码即第二节的 `SignUpService`；下面对比"改前/改后"的 Servlet 行数与职责：

| 指标 | 改造前 | 改造后 |
| --- | --- | --- |
| Servlet 行数 | 50 行，含分支与 DAO 调用 | 66 行，但**只做参数与服务调用**，无业务分支 |
| 业务规则数量 | 1（仅重复报名判断） | 5（状态、时间窗、名额、重复、取消限制） |
| 规则可测试性 | 必须启动容器 | 可直接对 `SignUpService` 写单元测试 |

## 四、部署方式选择与理由

**选择：Tomcat 9 手工部署 WAR（脱离 IDE）+ 局域网访问。**  理由是：本机没有 Docker 运行时，云服务器需要额外成本；而课程要求验证的是"脱离 IDE 的可访问环境"，把 WAR 复制进 `%CATALINA_HOME%\webapps` 后由容器自行解压部署，已经满足"非 IDE 部署"，再用局域网 IP 访问即可验证"非 localhost 访问"。后续实验七再补 Docker 工件作为可选方案。

外部访问地址（部署机内网 IP：192.168.150.162，端口 8080，上下文路径 `/campus-club`）：（注：报告中的页面截图为无头浏览器抓取，不含浏览器地址栏；访问地址已在图注与正文中给出，可用同一局域网内的其他设备在地址栏输入验证。）

![局域网访问]([[SHOT:club_lan_login.png|图 5-6 通过局域网地址 http://192.168.150.162:8080/campus-club/jsp/login.jsp 访问登录页]])

## 五、命令级部署步骤

```bat
:: 1) 环境变量
set JAVA_HOME=D:\deepseek工作区\_env\jdk\jdk-11.0.33.1+1
set CATALINA_HOME=D:\deepseek工作区\_env\tomcat\apache-tomcat-9.0.124

:: 2) 数据库初始化（建库、5 张表、示例数据）
python _env\mysql_run.py --file D:\deepseek工作区\campus-club\schema.sql
python _env\mysql_run.py --file D:\deepseek工作区\campus-club\sql\demo-data.sql

:: 3) 构建 WAR（javac 编译 + zip 打包，产物含 JSTL/mysql-connector/druid）
python _env\build.py D:\deepseek工作区\campus-club
:: 输出：WAR OK ...\campus-club\target\campus-club.war 6390957 bytes

:: 4) 部署
copy campus-club\target\campus-club.war %CATALINA_HOME%\webapps\campus-club.war
%CATALINA_HOME%\bin\startup.bat

:: 5) 验证
curl http://127.0.0.1:8080/campus-club/health
curl http://192.168.150.162:8080/campus-club/jsp/login.jsp
```

健康检查返回（真实输出）：

![健康检查]([[SHOT:club_health.png|图 5-7 /health 返回 status=UP、database=8.0.28，可用于部署后一键探活]])

`DEPLOY.md` 全文已放在仓库根目录，内容覆盖环境前提、构建、数据库初始化、启动、验证与 8 类故障分支：

[[CODE_EXCERPT:campus-club/DEPLOY.md|1|48|DEPLOY.md（节选：环境前提与构建、启动步骤；完整全文共 175 行，见文末附录）]]

## 六、一次部署非预期问题及排查

**现象**：WAR 部署后打开登录页正常，但提交登录后报"系统繁忙"，随后访问任何页面都无数据；Tomcat 日志大量重复输出：

```
com.alibaba.druid.pool.DruidDataSource.error create connection SQLException,
url: jdbc:mysql://127.0.0.1:3307/campus_club?..., errorCode 1045, state 28000
java.sql.SQLException: Access denied for user 'root'@'localhost' (using password: YES)
```

**定位过程**：① 先看 `/health` 返回 `"database":"DOWN"`，确认是数据库连接问题而非 Servlet；② 对比 `db.properties`（口令为空）与日志中的 `using password: YES`，发现程序"用了一个非空口令"；③ 检查 `DBUtil` 的取值逻辑，问题在于用 `firstNonBlank` 逐级回退，空字符串被当成"未配置"，最终回退成了默认值 `"root"`。

**修复措施**：把口令的解析改为"只有 `null` 才算未配置"，空字符串合法：

```java
String password = System.getProperty("campus.db.password");
if (password == null) password = System.getenv("CAMPUS_DB_PASSWORD");
if (password == null) password = props.getProperty("jdbc.password", "root");
```

**修复后验证**：`/health` 返回 `"database":"8.0.28"`，登录、报名、签到全流程恢复正常。

**另一处环境问题**：MySQL 8 在 Windows 上不支持含中文的数据目录，`mysqld --initialize-insecure` 会因为路径乱码失败（`Can't create/write to file ... is_writable`）。把数据目录换到纯英文路径后解决，该结论已写入 `DEPLOY.md` 故障分支。

## 七、AI 在部署环节的建议记录

| 类型 | AI 建议 | 我的判断 |
| --- | --- | --- |
| 有用 | "部署后先做一个 `/health` 端点，返回应用与数据库状态，避免只看首页判断成功" | 采纳。新增 `/health`，用 `DBUtil.databaseVersion()` 探测数据库；本次排错正是靠它一眼区分"应用问题/数据库问题" |
| 不适用 | "用 `docker compose up` 一键起 Tomcat 10 + MySQL 8，改 `web.xml` 为 6.0 版本" | 拒绝。Tomcat 10 使用 `jakarta.*`，本项目 60 处 `javax.servlet` 会全部编译失败，课程基线也不允许；改为提供 **Tomcat 9 镜像** 的 `docker-compose.yml` 作为可选工件 |
