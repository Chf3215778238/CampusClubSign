## 一、实验目的与要求

本实验引入 AI 编程助手，建立"**AI 生成 → 人工审查 → 运行验证 → 记录**"的工作流；在 Java EE 8 技术栈内完成个人项目正式选题与初始 MVP；并识别、拒绝 AI 关于 Jakarta EE / Tomcat 10+ 的错误建议。

技术栈仍固定为 Java EE 8（`javax.servlet.*`）+ Tomcat 9 + JDK 8/11 + MySQL 8，**不使用 `jakarta.*`，不使用 Tomcat 10+**。本实验起允许使用 AI 辅助，但 AI 生成的代码未经审查与运行验证不得写入结论。

## 二、AI 工具与工作流

| 项目 | 内容 |
| --- | --- |
| AI 工具 | DeepSeek 编程助手（Web 对话形态），模型版本随服务端更新，本机使用日期 2026 年 12 月 1 日 |
| 使用方式 | 在对话中给出技术基线与类名，要求生成单文件代码；生成结果复制进 IDEA，编译、部署、访问验证 |
| 记录方式 | 每个功能点固定记录四段：prompt 摘要、AI 输出要点、人工修改、运行验证结果 |

四段证据样例（以报名功能为例）：

| 环节 | 内容 |
| --- | --- |
| prompt 摘要 | "用 Java EE 8（`javax.servlet.*`）+ Tomcat 9 写一个报名 Servlet，接收 activityId 与 action，登录用户来自 session 的 loginUser，解决中文编码" |
| AI 输出要点 | 生成了 `@WebServlet("/signup")` 的 Servlet，包含 `getSession()` 取用户、`Integer.parseInt` 取参数、报名/取消分支与 `sendRedirect` |
| 人工修改 | ① 补 `response.setContentType("text/html;charset=utf-8")`；② 把 AI 直接拼 `sendRedirect("jsp/activityDetail.jsp?id="+id)` 改为带 `getContextPath()` 的绝对路径；③ `activityId` 参数增加 `try/catch NumberFormatException`，避免非法参数导致 500 |
| 运行验证 | 学生登录后报名、取消各一次，详情页报名人数从 0→1→0；非法参数 `?activityId=abc` 返回友好提示而不是 500 |

## 三、"AI 建议 vs Java EE 8 基线"冲突记录

| AI 建议内容 | 冲突点 | 我的处置 | 验证结果 |
| --- | --- | --- | --- |
| "建议升级到 Tomcat 10，并改用 `jakarta.servlet.http.HttpServlet`" | 课程基线固定 Tomcat 9 + `javax.*`；Tomcat 10 的 API 包名不同，升级会导致全部 import 失效 | 拒绝升级，保留 `javax.servlet.*` 与 Tomcat 9.0.124 | 全工程 23 个 Java 文件中 60 处 `import javax.servlet`，`javac` 编译通过，Tomcat 9 部署成功 |
| "用 Spring Boot 3 简化配置，内置 Tomcat" | Spring Boot 3 要求 Jakarta EE 9+ 与 JDK 17+，与本课程 Java EE 8 / JDK 11 基线冲突 | 拒绝引入，继续使用 Servlet + JSP + JDBC 手工分层 | 项目 `pom.xml` 仅含 servlet-api、jsp-api、jstl、mysql-connector、druid，无 Spring 依赖 |
| "数据库连接可以直接写成 `DriverManager.getConnection(url,\"root\",\"root\")`" | 可用但与项目已有 Druid 连接池重复；且口令硬编码有安全隐患 | 采纳思路、拒绝写法：保留 Druid，后续实验七把连接参数外置 | `/health` 显示 `"database":"8.0.28"`，连接池工作正常 |

## 四、正式选题登记表

| 项目 | 内容 |
| --- | --- |
| 题目 | 校园社团活动系统（CampusClubSign） |
| 一句话功能描述 | 面向校园社团的活动发布、报名与现场签到系统：学生浏览活动并报名，活动现场签到，社团管理员维护活动与名单，超级管理员管理社团与账号。 |
| 业务实体 | `user`（学生 / 社团管理员 / 超级管理员）、`club`（社团）、`activity`（活动）；支撑实体 `sign_up`（报名）、`sign_in`（签到） |
| 核心用例（5 个） | ① 注册/登录，按角色进入不同首页；② 浏览活动列表与详情；③ 报名与取消报名（含时间窗、名额、重复报名校验）；④ 现场签到（须已报名且在活动时间范围内）；⑤ 管理员维护社团/活动、查看报名与签到名单 |
| 技术栈 | Java EE 8（`javax.servlet.*`、JSP + JSTL）、Tomcat 9、JDK 8/11、Maven（war 打包）、MySQL 8、Druid 连接池、原生 JDBC 持久层 |
| 部署目标 | 本地 Tomcat 9 手工部署 WAR 为基线；计划尝试 Docker（Tomcat 9 镜像 + MySQL 8）与局域网/云服务器访问 |

## 五、初始 MVP

MVP 的范围是"能登录、能看活动、能报名"三条主链路，不追求完整性。活动列表按开始时间排序，展示标签、积分、所属社团与状态：

![MVP 活动列表]([[SHOT:club_activity_list.png|图 4-1 初始 MVP：学生登录后的活动列表页]])

活动详情页给出所属社团、标签、积分、活动时间、报名时间、报名人数与签到时间范围，是后续加业务规则的主要页面：

![MVP 活动详情]([[SHOT:club_activity_detail.png|图 4-2 初始 MVP：活动详情页（报名入口 + 签到时间范围说明）]])

MVP 阶段的报名 Servlet 只做了"没报过名就插入"，属于纯 CRUD，这正是实验五要补业务规则的地方：

[[CODE:campus-club/docs/SignUpServlet_MVP_snapshot.java|SignUpServlet.java（MVP 版本：参数解析 + DAO 调用）]]

数据访问层按实体拆分，`SignUpDao` 提供 `isSignedUp / insert / delete / countByActivity / listByActivity` 等方法：

[[CODE_EXCERPT:campus-club/src/main/java/com/club/dao/SignUpDao.java|38|75|SignUpDao：报名、取消报名与资源关闭]]

## 六、GitHub 仓库与提交记录

仓库地址：<https://github.com/Chf3215778238/CampusClubSign>（public，默认分支 `main`，语言 Java）。

截至本实验的实际提交记录（来自 GitHub 仓库，可复核）：

| 序号 | commit 短哈希 | 提交信息 | 时间 |
| --- | --- | --- | --- |
| 3（最新） | `84aeeec` | Add schema.sql and update README | 2026-11-03 15:25 |
| 2 | `fa1d22c` | Initial commit: campus club sign-in system | 2026-11-03 15:16 |
| 1 | `b21941f` | Initial commit | 2026-11-03 15:16 |

![GitHub 提交记录]([[SHOT:github_commits.png|图 4-3 仓库提交记录（api.github.com 返回；截图取自实验八补齐 15 次提交后的状态，故总数显示 18 次，本实验当时的 3 次为前三条）]])

本实验要求"至少 3 次有意义的 commit"，当前仓库已满足数量下限，但前两条为初始化提交，**意义性不足**；下一阶段需要按功能拆分提交（见第七节目标 3），以便在实验八达到"累计有意义提交不少于 15 次"的要求。（补充：实验八阶段已按该目标补充 15 次功能与文档提交，仓库累计 18 次，最新提交 `96a2986`，详见实验八报告。）

## 七、下一阶段（实验五）的三个具体目标

1. **补齐报名业务规则**：报名时间窗（`sign_start`~`sign_end`）、名额上限（`max_num`）、重复报名与活动状态校验，把规则从 Servlet 下沉到 Service 层。
2. **完成核心业务闭环并验证四类拒绝场景**：重复报名、名额已满、报名截止、未报名签到，每类都要有页面截图与数据库记录。
3. **把部署文档写成可复现手册**：补 `DEPLOY.md`（环境前提、库初始化、构建、启动、验证、故障分支），并完成一次脱离 IDEA 的 WAR 部署与局域网访问验证。
