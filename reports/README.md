# Java EE 实验报告归档

《Java EE 程序设计实验》实验一至实验八的全部交付材料。项目本体（CampusClubSign）在**仓库根目录**，本目录只放报告与过程证据。

## 目录说明

| 路径 | 内容 |
| --- | --- |
| `JavaEE8实验报告-实验1~8-*.docx` | 八份实验报告成品，可直接提交/打印 |
| `src/` | 报告正文的 Markdown 源（`lab1.md`~`lab8.md`）、代码清单 `code_files.json`、封面配置 `covers.json` |
| `evidence/` | 命令输出证据：构建日志、Tomcat 启动、数据库建表、接口返回 JSON、GitHub 提交记录等 |
| `shots/` | 报告引用的页面与终端截图（PNG），以及生成截图用的中间 HTML |
| `partner/` | 搭档郑红（kiyoyam）出具的《搭档项目部署回执》PDF（3 页） |
| `labs/lab1-hello-servlet/` | 实验一：HelloServlet 入门（Maven + Servlet） |
| `labs/lab2-jdbc-crud/` | 实验二：JDBC + MVC 分层 CRUD |
| `labs/lab3-session-filter-jstl/` | 实验三：会话、过滤器与 JSTL 重构 |
| `partner-project/` | 搭档项目（校园跑腿任务系统）源码快照，实验六「配对部署」用 |

## 未收录的内容

- `_env/`：本机的 JDK、MySQL、Maven 仓库、Tomcat 等运行环境（1.3 GB），可由 `DEPLOY.md` 从零复现。
- `target/`、`*.class`、`*.jar`、`*.zip`：构建产物与压缩包，可 `mvn package` 重新生成。
- `.idea/`：IDE 工程配置。

## 相关链接

- 项目仓库：<https://github.com/Chf3215778238/CampusClubSign>
- 部署手册：根目录 [`DEPLOY.md`](../DEPLOY.md)
- 配对部署记录：根目录 [`docs/PAIRING-DEPLOY.md`](../docs/PAIRING-DEPLOY.md)
