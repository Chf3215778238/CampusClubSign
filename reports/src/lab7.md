## 一、实验目的与要求

本实验完成双向部署确认，基于实验五、六的经验对自己的项目做**部署加固**，补齐最终 GitHub 提交所需的部署工件，并撰写部署决策说明。

## 二、双向部署状态确认

| 方向 | 结果 | 证据 |
| --- | --- | --- |
| 我部署搭档项目（郑红 / kiyoyam/IdeaProjects） | **成功**：Spring Boot 2.7.18 后端构建 4 分 49 秒通过，8081 端口启动（内嵌 Tomcat 9.0.83），Swagger 200、登录拿到 JWT、任务接口返回 3 条示例数据 | 实验六第三节命令与日志、图 6-2 Swagger 页面 |
| 搭档部署我的项目（CampusClubSign） | **成功**：郑红在 JDK 1.8.0_504 + MySQL 8.0.36 + 内嵌 Tomcat 7.0.47 环境完成部署，`http://localhost:8080/jsp/login.jsp` 返回 200，学生/社团管理员/超级管理员三角色登录与报名签到全通；回执日期 2026-12-01 | 回执 PDF `docs/partner/部署回执-CampusClubSign-郑红.pdf`，要点见本节表格与图 7-2、7-4 |

本人项目的自部署结果是确定的：**成功**。证据为 `/health` 返回 `status:UP`、`database:8.0.28`，以及局域网地址可访问登录页（图 7-1）。

![局域网访问]([[SHOT:club_lan_login.png|图 7-1 以局域网地址 192.168.150.162:8080 访问部署后的应用（非 IDE、非 localhost）]])

（注：报告中的页面截图为无头浏览器抓取，不含浏览器地址栏；访问地址已在图注与正文中给出，可用同一局域网内的其他设备在地址栏输入验证。）

## 二·一、搭档回执要点（郑红部署我的项目）

郑红于 **2026 年 12 月 1 日** 出具《搭档项目部署回执》（3 页，PDF 归档于 `docs/partner/部署回执-CampusClubSign-郑红.pdf`），要点如下：

| 项目 | 回执内容 |
| --- | --- |
| 部署人 | 郑红（24110741104，24 软工 2） |
| 部署提交 | `84aeeec`（Add schema.sql and update README，2026-11-03） |
| 部署环境 | Windows 11 家庭中文版 · JDK 1.8.0_504 · Maven 3.9.16 · MySQL 8.0.36 · tomcat7-maven-plugin（内嵌 Tomcat 7.0.47） |
| 访问地址 | `http://localhost:8080/jsp/login.jsp`，HTTP 200 |
| 部署结论 | **成功**：学生、社团管理员、超级管理员三个账号均可登录并完成主流程 |
| 执行步骤 | `git clone`（拉取 42 个对象）→ `mysql --default-character-set=utf8mb4 -uroot -p < schema.sql`（建库 + 5 张表 + 3 个示例账号）→ `mvn clean package -DskipTests`（BUILD SUCCESS，产物 `target/campus-sign-1.0-SNAPSHOT.war`）→ `mvn tomcat7:run` 启动 → 浏览器访问 200 |
| 改动声明 | 仅改本机副本 `DBUtil.java` 的数据库口令，未改业务代码，未提交、未推送 |

![部署回执首页]([[SHOT:receipt_p1.png|图 7-2 郑红出具的《搭档项目部署回执》第 1 页：基本信息、部署步骤与执行结果]])

回执第四节给出 5 条改进建议，本次加固已逐条落实，形成"建议—整改—落点"闭环：

| 郑红的建议 | 我方整改 | 落点 |
| --- | --- | --- |
| `schema.sql` 未说明导入字符集，首次导入报 `ERROR 1406 (Data too long for column 'real_name')` | 在 `DEPLOY.md` 第 3 节把导入命令写成 `--default-character-set=utf8mb4`，并写入故障分支表 | `DEPLOY.md`（提交 `ad33439`） |
| `DBUtil.java` 把账号口令写死为 root/root | 改为"系统属性 > 环境变量 `CAMPUS_DB_*` > `db.properties`"三级配置，口令允许空串 | `DBUtil.java`（提交 `8ba848d`）、`.env.example`（`9050be5`） |
| `README` 未说明 `tomcat7-maven-plugin` 版本与端口、端口占用如何改 | `DEPLOY.md` 明确要求 Tomcat 9.0.x 与 8080，并给出端口冲突的排查与改法 | `DEPLOY.md` 第 1、8 节 |
| 缺少独立的 `DEPLOY.md` | 已新增 `DEPLOY.md`：环境前提、构建、库初始化、启动、验证、8 类故障分支 | 提交 `ad33439` |
| 建议启动时打印访问地址与测试账号，减少"猜账号" | 新增 `/health` 端点（应用 + 数据库状态），并用 `deploy/verify.bat` 三步探活 | `HealthServlet`（`712f386`）、`deploy/verify.bat`（`16194c5`） |

![回执问题与建议]([[SHOT:receipt_p2.png|图 7-3 回执第 2 页：功能验证结果、五条改进建议、改动声明与运行截图]])

需要如实记录一处**环境差异**：郑红是用 `tomcat7-maven-plugin`（内嵌 **Tomcat 7.0.47**）启动的，`javax.servlet` 兼容、功能全通，但与本课程"Tomcat 9"基线不完全一致。因此本节判定为"**部署成功，但基线一致性由我方加固后的部署补齐**"——我方部署使用 Tomcat **9.0.124**，`/health` 返回 `"servletApi":"4.0"`、`"database":"8.0.28"`；同时 `DEPLOY.md` 已明确禁止 Tomcat 10+ 并要求 Tomcat 9.0.x，回执第 3 条建议正是针对这一点。

## 三、两项部署加固

### 加固一：数据库连接从"硬编码"改为"配置外置"

**加固前问题**：`DBUtil` 把 URL、账号、口令写死在静态块里，换一台机器（端口不同、口令不同）就必须改 Java 代码并重新打包；且仓库是 public，硬编码口令等于公开凭据。

加固前代码（仓库历史版本快照）：

[[CODE:campus-club/docs/DBUtil_before_hardening.java|DBUtil.java（加固前：URL、root/root 全部硬编码）]]

**加固措施**：改为三级优先级——系统属性 `campus.db.*` > 环境变量 `CAMPUS_DB_*` > 类路径 `db.properties` 默认值；同时补上连接池参数（`maxActive=10`、`maxWait=5000`、`validationQuery=SELECT 1`）。

[[CODE:campus-club/src/main/java/com/club/util/DBUtil.java|DBUtil.java（加固后：环境变量 + 配置文件，口令允许为空串）]]

**加固后验证**：同一份 WAR 不改代码，仅把 URL 端口从 3306 改为 3307、口令置空，部署后 `/health` 立即返回 `"database":"8.0.28"`，登录与报名全流程正常。前置校验（`validationQuery`）也让连接失效能被池自动剔除。

### 加固二：新增健康检查端点 + 补齐故障分支

**加固前问题**：部署后只能靠"打开首页是否白屏"判断成功，出问题时无法区分是应用没起来、还是数据库连不上；排错只能翻 `catalina.log`。

**加固措施**：新增 `/health` 端点，返回应用状态、Java 版本、Servlet 规范版本与数据库版本，数据库不可用时返回 HTTP 503：

[[CODE:campus-club/src/main/java/com/club/servlet/HealthServlet.java|HealthServlet.java：/health 健康检查端点]]

同时在 `DEPLOY.md` 第 8 节补齐 8 类故障分支（端口冲突、404 上下文、驱动缺失、Access denied、中文乱码、登录 500、javax 编译失败、名额统计疑问），并在 `deploy/verify.bat` 中固化为"健康检查 + 登录页 + 数据库"三步验证脚本。

**加固后验证**：

![健康检查]([[SHOT:club_health.png|图 7-4 /health 返回 JSON：status=UP、javaVersion=11.0.33.1、database=8.0.28]])

## 四、最终部署工件清单

| 工件 | 仓库路径 | 说明 |
| --- | --- | --- |
| 部署手册 | `DEPLOY.md` | 环境前提、构建、库初始化、启动、验证、8 类故障分支 |
| Docker 编排（可选） | `docker-compose.yml` | Tomcat **9** JDK11 镜像 + MySQL 8.0.28，含健康检查与依赖顺序 |
| 配置模板 | `.env.example` | 口令与连接串外置模板，复制为 `.env` 使用 |
| 数据库初始化 | `schema.sql` | 建库、5 张表、示例账号与社团活动数据 |
| 演示数据 | `sql/demo-data.sql` | 覆盖"报名中 / 名额已满 / 报名截止 / 进行中"四种规则场景 |
| 部署验证脚本 | `deploy/verify.bat` | 健康检查 + 登录页 + 数据库三步验证 |
| 构建配置 | `pom.xml` | war 打包、`javax.servlet-api 3.1.0 provided`、JSTL、Druid、MySQL 驱动 |

> 说明：`docker-compose.yml` 与 `.env.example` 为本次加固产出的工件，本机未安装 Docker，**未做容器运行验证**；已按 Tomcat 9 / MySQL 8 的镜像与参数编写，并在文件头注明"未验证"。

## 五、部署决策说明（300—500 字）

最终选择"**Tomcat 9 手工部署 WAR + 配置外置**"为主方案，Docker 编排为可选方案。理由有三：其一，验收环境是机房的 Windows 机器，JDK 与 MySQL 已就绪，把 WAR 复制进 `webapps` 是最短路径，不需要容器运行时与镜像拉取；其二，手工部署能暴露真实问题——依赖是否打进 `WEB-INF/lib`、上下文路径是否与 WAR 名一致、数据库端口与口令是否匹配，这些在 IDE 的 `war exploded` 模式下常被掩盖；其三，配合配置外置与 `/health`，同一份 WAR 换参数即可在局域网机器或云服务器启动，交付成本最低。

该方案适合教学、内网、单机或少量节点：部署者能登录服务器、执行命令、查看日志。它不适合弹性伸缩、灰度发布、多实例共享会话的生产场景——那需要容器编排与外部会话存储，超出本课程范围。

坚持 Java EE 8 + Tomcat 9 而不升级的原因：课程基线禁止 `jakarta.*` 与 Tomcat 10+；本项目 23 个 Java 文件共 60 处 `import javax.servlet`，升级等于全量改写包名与 `web.xml` 版本，收益在项目规模下几乎为零；而 Tomcat 9 + JDK 11 的组合已被本次实验完整验证，换用未验证的组合只会引入风险。

## 六、AI 辅助加固记录

| AI 建议 | 兼容性判断 | 验证结果 |
| --- | --- | --- |
| "把连接参数通过 `System.getenv` 读取，Docker/K8s 里用环境变量注入" | **兼容**：与 Java EE 8 无关，属于标准 JDK API，Tomcat 9 下可用 | 采纳并实现三级优先级；`db.properties` 缺失时也不会抛异常，直接走环境变量 |
| "用 Spring Boot Actuator 提供 `/actuator/health`" | **不兼容**：Spring Boot 3 需要 Jakarta EE 9+ 与 JDK 17+，与课程基线冲突 | 拒绝，改为手写 `HealthServlet`（30 行），零额外依赖 |
| "Dockerfile 基于 `tomcat:latest`" | **不兼容**：`latest` 已指向 Tomcat 10/11，`javax.*` 会编译失败 | 拒绝，明确固定 `tomcat:9.0-jdk11-temurin`，并在 `docker-compose.yml` 注释中写明禁止换成 10+ |
