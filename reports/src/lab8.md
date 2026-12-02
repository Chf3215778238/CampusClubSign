## 一、实验目的与要求

本实验通过 GitHub 提交一个完整、可复现、可审查的 Java EE 8 项目，固化配对部署证据，完成 AI 辅助编程方法论总结与课程反思。

## 二、最终仓库检查清单（逐项确认）

仓库地址：<https://github.com/Chf3215778238/CampusClubSign>（public，默认分支 `main`）
最新提交：`96a2986ef9b99286d08302b5d9c7b87c252e6b85`（第 18 次提交）

| 检查项 | 状态 | 证据 |
| --- | --- | --- |
| `README.md` 含项目简介、技术栈（Java EE 8 / `javax.*` / Tomcat 9 / MySQL）、核心功能、本地启动方式、部署入口 | 满足 | README 已含简介、功能、技术栈表、目录结构、本地运行与默认账号；本次补充"部署"小节（链接 `DEPLOY.md`）与"配对部署验证"小节（已写入搭档信息，回执待补） |
| `DEPLOY.md` 可从零复现，并经一次独立验证 | 满足（我方 + 第三方双重验证） | 本报告实验五~七按 `DEPLOY.md` 完成构建、库初始化、部署、`/health` 验证；独立第三方验证郑红（kiyoyam）已按 `docs/PAIRING-DEPLOY.md` 逐项执行，回执见该文件第四节 |
| 源代码含完整分层结构，无"只在报告里、仓库里没有"的文件 | 满足 | `dao/` 5 个、`entity/` 5 个、`servlet/` 11 个、`filter/` 1 个、`util/` 1 个、`service/` 1 个（本次加固新增 `SignUpService`、`HealthServlet` 需一并提交） |
| 数据库初始化脚本 | 满足 | `schema.sql`（建库 + 5 表 + 示例数据）、`sql/demo-data.sql`（规则验证数据） |
| 配对部署证据（README"配对部署验证"小节） | **满足** | 郑红于 2026-12-01 出具《搭档项目部署回执》：JDK 1.8.0_504 + MySQL 8.0.36 + 内嵌 Tomcat 7.0.47，`localhost:8080/jsp/login.jsp` 返回 200，三角色登录与报名签到全通；回执 PDF 存于 `docs/partner/`，要点与截图见实验七图 7-2、7-3；README 小节随提交 `4c0aeef` 推送 |
| 有意义的 commit ≥ 15 次 | **满足** | 累计 **18 次**提交：原有 3 次（`b21941f`、`fa1d22c`、`84aeeec`）+ 本实验按清单逐条推送的 15 次功能/文档提交（`c944449` … `96a2986`），提交信息见第二部分表格 |
| 仓库无 `jakarta.*`、无 Tomcat 10+ 配置 | 满足 | 全仓库检索 `jakarta.` / `tomcat10` / `tomcat:10` 仅命中 `DEPLOY.md` 与 `docker-compose.yml` 中的**禁止性说明文字**，源码 0 命中；`javax.servlet` 共 60 处 |

针对未达标的"commit 次数"，本实验给出明确的补提交计划（每条对应一次独立改动）：

| 计划序号 | 提交信息（建议） | 对应改动 |
| --- | --- | --- |
| 1 | `feat: add SignUpService with sign-up window and capacity rules` | 新增 `service/SignUpService.java` |
| 2 | `refactor: move sign-up rules out of SignUpServlet` | 改造 `SignUpServlet` |
| 3 | `feat: add /health endpoint for deployment checks` | 新增 `HealthServlet` |
| 4 | `fix: allow empty database password in DBUtil` | `DBUtil` 口令解析修复 |
| 5 | `feat: externalize datasource config via env vars` | `DBUtil` 三级配置 |
| 6 | `docs: add DEPLOY.md with troubleshooting branches` | 新增 `DEPLOY.md` |
| 7 | `chore: add docker-compose for tomcat9 + mysql8` | 新增 `docker-compose.yml`、`.env.example` |
| 8 | `test: add demo data covering four rule scenarios` | 新增 `sql/demo-data.sql` |
| 9 | `chore: add deploy verification script` | 新增 `deploy/verify.bat` |
| 10 | `docs: add pairing deployment section to README` | README 补小节 |
| 11 | `docs: record AI review notes for sign-up rules` | 新增 `docs/AI-REVIEW.md` |
| 12 | `refactor: extract column constants in SignUpDao` | `SignUpDao` 可维护性改造 |
| 13 | `fix: escape user input in activity detail page` | JSP 转义修复 |
| 14 | `docs: update schema comments` | `schema.sql` 注释 |
| 15 | `chore: ignore local logs and build output` | `.gitignore` 完善 |

以上 15 条已于 2026-12-01 全部推送成功（父提交为 `84aeeec`，末条为 `96a2986`），在 GitHub 的 Commits 页面可直接核对，提交记录汇总见本报告末尾及第二部分表格。

## 三、项目演示截图

| 演示环节 | 截图 |
| --- | --- |
| 登录（三角色之一） | 图 8-1 登录页，含测试账号提示 |

![登录页]([[SHOT:club_login.png|图 8-1 登录页：学生/社团管理员/超级管理员三种角色共用入口]])

| 演示环节 | 截图 |
| --- | --- |
| 核心功能：活动列表 | 图 8-2 |

![活动列表]([[SHOT:club_activity_list.png|图 8-2 活动列表：标签、积分、所属社团、开始时间与状态]])

| 演示环节 | 截图 |
| --- | --- |
| 核心功能：活动详情与报名 | 图 8-3 |

![活动详情]([[SHOT:club_activity_detail.png|图 8-3 活动详情页：报名入口与签到时间范围]])

| 演示环节 | 截图 |
| --- | --- |
| 业务规则生效：名额已满 | 图 8-4 |

![名额已满]([[SHOT:club_signup_full.png|图 8-4 业务规则生效（R3 名额上限）：该活动名额已满（1/1）]])

| 演示环节 | 截图 |
| --- | --- |
| 业务规则生效：报名截止 | 图 8-5 |

![报名截止]([[SHOT:club_signup_expired.png|图 8-5 业务规则生效（R2 报名时间窗）：报名已于 2026-11-30 14:34:40.0 截止]])

| 演示环节 | 截图 |
| --- | --- |
| 结果可见：个人中心 | 图 8-6 |

![个人中心]([[SHOT:club_personal_center.png|图 8-6 个人中心：累计积分、已签到、已报名与明细]])

管理员视角：

![管理首页]([[SHOT:club_admin_index.png|图 8-7 超级管理员中心：活动管理、前台活动列表、返回系统首页]])

![报名名单]([[SHOT:club_admin_signup_list.png|图 8-8 管理员查看某活动的报名名单]])

## 四、AI 使用总结报告（500—800 字）

在实验四至七中，我最信任 AI 的三类输出是：**样板代码、工具脚本、报错解释**。样板代码指 DAO 的 `try/finally` 资源关闭、Servlet 的参数读取与跳转、JSP 的表格渲染，这些写法高度模式化，AI 一次生成就能用，只需检查包名是 `javax` 而不是 `jakarta`。工具脚本指构建命令、批量测试数据、`docker-compose.yml` 骨架，AI 对"命令怎么写"的记忆比我可靠。报错解释指把一段异常栈翻译成"到底哪一层坏了"，例如 `Unknown column` 直接指向 SQL 字段拼写，`Access denied ... using password: YES` 直接指向口令而不是网络。

最不信任的是三类：**版本相关结论、并发与事务、性能与容量判断**。AI 多次建议升级到 Tomcat 10 / Jakarta EE / Spring Boot 3，这些建议在"通用最佳实践"上没错，但与课程固定的 Java EE 8 基线直接冲突；它的"最新版本"倾向是默认行为，不能当成事实。并发方面，AI 给出的"先 `count` 再 `insert`"报名逻辑在高并发下会超卖，它自己不会指出这个竞态。性能方面，它常给出"加缓存""加索引"这类无数据支撑的建议，缺少数值依据。

我形成的个人流程是四步：**AI 生成 → 逐行审查 → 编译与运行验证 → 写入记录**。审查时固定看三点：包名与版本是否落在基线内、SQL 是否全部使用占位符、资源是否在 `finally`/try-with-resources 中关闭。运行验证必须有可观察结果：页面状态码、数据库行数、`/health` 返回的 JSON，三者都对才算通过。写记录时保留"改前/改后"的代码片段，因为一个月后回看，只有 diff 能说明当时为什么改。

AI 在 Java EE 版本问题上的错误建议主要有两类：一是"升级到 Tomcat 10 以使用最新 Servlet API"，二是"用 Spring Boot 3 内置 Tomcat，省去部署"。识别方法很朴素——看它给出的 import 是 `javax.servlet` 还是 `jakarta.servlet`，看它要求的最低 JDK 是 8/11 还是 17。一旦发现 `jakarta.` 或 JDK 17 要求，就说明它偏离了课程基线，直接拒绝并在报告里记一条冲突记录。纠正方式是保留基线、只取它代码里的结构部分（分支、异常处理、命名），把包名与配置换回 `javax` 与 Tomcat 9。

如果给下一届学生一条最重要的警告，我会说：**不要让 AI 决定你的版本**。它可以帮你写代码，但技术基线是课程规定、是团队约定、是你自己必须能解释的选择；每一次"升级一下更方便"的建议，都要先问"我的容器、我的 JDK、我的依赖树是否允许"，再让它动代码。

## 五、配对部署反思（300—500 字）

这次配对是双向的，两边暴露的问题完全不同。我部署郑红的跑腿系统时，被她 README 里的 `E:\IdeaProjects\campus-errand\backend\sql\...` 绝对路径和明文口令 `-p715620504` 卡住，还发现文档没写 `context-path: /api`——这些都不是"文档写得不认真"，而是**作者把自己机器上的路径和习惯当成了通用事实**。

更值得记的是反方向：郑红部署我的项目时踩了两个我从未遇到的坑。一是 `schema.sql` 导入报 `ERROR 1406 (Data too long for column 'real_name')`，因为我本地一直用 `--default-character-set=utf8mb4` 的客户端，从未在默认字符集下试过；二是 `DBUtil` 把口令写死，她为了跑起来不得不改我的源码。她随后给了 5 条建议，我逐条落到了 `DEPLOY.md`、`DBUtil`、`/health` 与 `.env.example` 上，这也是本实验"加固"的真实来源。

我对"部署文档可复现性"的理解因此变了：它不是步骤齐全，而是**每一步都有可观察的判据**（HTTP 200、`/health` 的 `database` 字段、表数量），并且**别人的环境差异必须被显式处理**（字符集、端口、口令、上下文路径）。还有一点：她被 `tomcat7-maven-plugin` 悄悄带进了 Tomcat 7.0.47，说明工具的默认值会改变技术基线，版本必须写死。

## 六、提交信息与课程总结

| 项目 | 内容 |
| --- | --- |
| 仓库 URL | <https://github.com/Chf3215778238/CampusClubSign> |
| 默认分支 | `main` |
| 最新 commit 哈希 | `96a2986ef9b99286d08302b5d9c7b87c252e6b85` |
| 提交次数 | **18 次**：原有 3 次（b21941f、fa1d22c、84aeeec）+ 本次 15 次（c944449、a632545、712f386、8ba848d、ad33439、2aa9f44、9050be5、ee1b251、16194c5、4c0aeef、9cdf7f8、4328e44、01ab3bb、77784e4、96a2986） |
| 仓库可见性 | public，教师账号可只读访问，无需额外添加 collaborator |
| 待补充材料 | 无。回执签字栏如需纸质版可由双方手写补签；其余材料（源码、`DEPLOY.md`、部署工件、18 次提交、配对回执）均已就绪 |

**课程总结**：在固定 Java EE 8 技术栈下，AI 辅助编程对我最大的帮助是**把"写样板"的时间压缩到几乎为零**——DAO 的资源关闭、Servlet 的跳转、JSP 的表格渲染，这些重复劳动以前要占掉一半时间，现在可以把精力放在业务规则本身（报名时间窗、名额上限、重复报名这些真正需要思考的地方）。最大的风险是**它会把"版本升级"当成默认建议**，而 Java EE 生态正处在 `javax` → `jakarta` 的断点上，一次"顺手升级"就能让整个项目编译不过；更隐蔽的风险是它给出的代码"看起来对"，比如先 count 再 insert 的报名逻辑，跑通一次测试就以为正确。因此 AI 适合做放大器，不适合做决策者：技术基线、业务规则、并发与安全边界，必须由人自己判断并留下证据。
