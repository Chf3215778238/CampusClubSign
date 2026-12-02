## 一、实验目的与要求

本实验通过"在自己的环境中独立部署另一个 Java EE 项目"，检验部署文档的可复现性与环境独立性，实践配对沟通、远程排查与产品视角反馈。

配对对象：**郑红（GitHub：kiyoyam）**，仓库 <https://github.com/kiyoyam/IdeaProjects>，项目为「校园跑腿任务发布与接单系统」。本人已在自己的仓库 `Settings → Collaborators and teams` 中将 `kiyoyam` 添加为协作者（Write），用于其部署与提交改动。

## 二、部署环境描述

| 项目 | 版本 / 取值 |
| --- | --- |
| 操作系统 | Windows 11 64 位 |
| JDK | Temurin **11.0.33.1**（`JAVA_HOME` 已配置） |
| Maven | **3.9.16**（本地仓库 `_env\m2repo2`，镜像 aliyun https） |
| 数据库 | MySQL **8.0.28**，本机端口 **3307** |
| 搭档项目技术栈 | Spring Boot **2.7.18** + MyBatis-Plus 3.5.7 + MySQL 8（内嵌 Tomcat **9.0.83**）+ 前端 Vue 3 |
| 容器运行时 | 本机未安装 Docker，本实验未使用容器 |
| 端口规划 | Tomcat 9（本人项目）8080；搭档项目 8081；MySQL 3307 |

> 说明：搭档项目是 Spring Boot 打成的可执行 jar，运行时自带内嵌 Tomcat 9.0.83，Servlet 规范仍是 `javax.servlet`（启动日志可见 `tomcat-embed-core-9.0.83.jar` 与 `javax.servlet.http.HttpServlet`），因此与本课程"Java EE 8 + Tomcat 9"的基线在 Servlet 侧兼容，区别只在部署形态是"胖 jar"而不是"WAR + 外部容器"。

## 三、从取得代码到访问成功的完整过程

### 3.1 实际执行的命令与关键输出

```bat
:: ① 取得代码：本机未安装 git，改用仓库归档包（等价于 clone 后的工作副本）
::    若本机已装 git，等价命令为：git clone https://github.com/kiyoyam/IdeaProjects.git
::    本机实际使用归档包：https://codeload.github.com/kiyoyam/IdeaProjects/zip/refs/heads/main
::    解压到 D:\deepseek工作区\partner\x\IdeaProjects-main
::    目录结构：backend\（Spring Boot 工程） frontend\（Vue3） README.md

:: ② 数据库：按 README"五、快速启动"导入（注意 README 给的是 E:\IdeaProjects\... 绝对路径）
python _env\mysql_run.py --file backend\sql\campus_errand.sql
python _env\mysql_run.py --db campus_errand --table --sql "SHOW TABLES;"

:: ③ 构建（README 未给构建命令，按 Maven 约定执行；http 镜像停滞，改 https 后成功）
mvn -s _env\maven-settings2.xml -B -DskipTests package
::   [INFO] BUILD SUCCESS   Total time: 04:49 min
::   产物：backend\target\errand-server-1.0.0.jar

:: ④ 启动：README 的 8080 与本机 Tomcat 冲突，改 8081；数据库端口/口令用命令行参数覆盖
java "-Dfile.encoding=UTF-8" -jar errand-server-1.0.0.jar --server.port=8081 ^
  "--spring.datasource.url=jdbc:mysql://127.0.0.1:3307/campus_errand?..." ^
  --spring.datasource.username=root --spring.datasource.password=

:: ⑤ 验证
curl -o NUL -w "%{http_code}" http://127.0.0.1:8081/api/swagger-ui/index.html   ^> 200
curl -o NUL -w "%{http_code}" http://127.0.0.1:8081/api/v3/api-docs            ^> 200
curl -X POST -H "Content-Type: application/json" --data @login.json ^
     http://127.0.0.1:8081/api/auth/login
::   {"code":200,"message":"操作成功","data":{"token":"eyJhbGciOiJIUzI1NiJ9..."}}
curl -H "Authorization: Bearer <token>" "http://127.0.0.1:8081/api/tasks?page=1&size=3"
::   {"code":200,...,"data":{"total":3,"records":[{"id":1,"title":"帮取快递（菜鸟驿站）",...}]}}
```

构建的可复现性也验证了一次：首次构建需要下载 Spring Boot 全家桶依赖，耗时 4 分 49 秒；依赖进入本地仓库后，用同一命令加 `-o`（离线）再执行一次，仅 2.166 秒即 `BUILD SUCCESS`，说明构建过程本身不依赖外部临时状态：

![搭档项目构建]([[SHOT:partner_build.png|图 6-1 搭档项目第二次构建（离线复用本地仓库）：BUILD SUCCESS，2.166 秒]])

数据库导入结果（应 6 张表，实际一致）：

```
+-------------------------+
| Tables_in_campus_errand |
+-------------------------+
| errand_order            |
| evaluation              |
| settlement              |
| task                    |
| user                    |
| withdrawal              |
+-------------------------+
```

启动日志关键行（真实）：

```
Starting ErrandApplication v1.0.0 using Java 11.0.33.1 ...
Tomcat initialized with port(s): 8081 (http)
Starting Servlet engine: [Apache Tomcat/9.0.83]
Tomcat started on port(s): 8081 (http) with context path '/api'
Started ErrandApplication in 44.225 seconds
初始化测试账号完成：admin / stu001 / runner001（密码均为 123456）
初始化示例任务完成
```

![搭档项目部署成功]([[SHOT:partner_swagger.png|图 6-2 搭档项目部署后访问 http://127.0.0.1:8081/api/swagger-ui/index.html，接口文档加载成功]])

### 3.2 预判 3 个卡点 vs 实际卡点

| 序号 | 我的预判 | 实际是否卡住 | 实际卡点与处理 |
| --- | --- | --- | --- |
| 1 | JDK 版本不一致（README 要求 Java 8，本机只有 11） | 否 | Spring Boot 2.7 支持 JDK 8~17，JDK 11 构建与运行均通过 |
| 2 | 数据库口令/端口与本机不一致 | **是** | README 把口令明文写在命令里（`-p715620504`），`application.yml` 又把 URL 硬编码为 `localhost:3306`；本机 MySQL 在 **3307**。用 `--spring.datasource.url/username/password` 覆盖后连通 |
| 3 | 缺少构建命令 | **是** | README 只写"IDEA 里运行启动类"，没有 `mvn package`。按 Maven 约定构建，但依赖下载走 http 镜像时停滞约 10 分钟，换 https 镜像后 4 分 49 秒完成 |
| 4（新增） | 未预判 | **是** | README 的 SQL 命令写的是本机绝对路径 `E:\IdeaProjects\campus-errand\backend\sql\...`，克隆到别的机器后该路径不存在，必须自己找到 `backend\sql\campus_errand.sql` |

### 3.3 向搭档提问的记录

| 对象 | 问题 | 处理 |
| --- | --- | --- |
| 搭档（郑红） | 本次**未提问**：上述 4 个卡点均通过 README、启动日志与命令行参数在 30 分钟内自行解决 | — |
| 搭档（郑红） | 她那侧部署我的项目时的环境与结论 | 已收到 2026-12-01 部署回执：成功（JDK 1.8.0_504 + MySQL 8.0.36 + 内嵌 Tomcat 7.0.47），并提出 5 条改进建议，已在实验七逐条整改 |

## 四、对搭档"部署文档"的可复现性评分

搭档仓库只有 `README.md`（约 10 KB），**没有独立的 `DEPLOY.md`**。评分：**3 / 5 分**。

扣分理由与改进建议：

1. **命令里出现本机绝对路径（严重）**：`mysql -uroot -p715620504 < E:\IdeaProjects\campus-errand\backend\sql\campus_errand.sql`。别人拿到代码后路径必然不同，建议改成相对路径 `mysql -uroot -p < backend/sql/campus_errand.sql`，并注明"在仓库根目录执行"。
2. **缺少独立部署文档与构建命令**：README 的"快速启动"只有 IDEA 运行方式，没有 `mvn clean package -DskipTests` 与 `java -jar target/xxx.jar`，也没有说明 `server.port` 与 `context-path: /api`（直接访问 `http://localhost:8081/tasks` 会 404，必须带 `/api` 前缀）。
3. **口令明文与端口硬编码**：`application.yml` 中 `password: ${MYSQL_PASSWORD:715620504}` 带默认明文口令，URL 写死 `localhost:3306`。建议 URL 也改成 `${MYSQL_URL:...}`，并在文档中列出"若 MySQL 不在 3306 需同时改 URL"。
4. （附加）**前端启动缺少前置条件**：`npm install` 前未说明 Node 版本要求，也未说明 `vite.config.js` 的 `/api → localhost:8080` 代理在换端口后需要同步修改。

## 五、以普通用户身份使用后的产品反馈

以"没看过代码的学生"身份体验（后端接口 + README 描述的功能）：

- **做得好的地方**：接口统一前缀 `/api`、统一返回体 `{code,message,data}`，登录返回 JWT，Swagger 文档可直接调试；示例数据开箱可用（3 条任务、3 个账号），用 `stu001/123456` 登录后能直接看到"帮取快递"等中文任务，演示成本很低。
- **困惑点 1**：启动后访问 `http://localhost:8081/swagger-ui.html` 会 404，必须加 `/api` 前缀；README 没说"端口改了前缀不变"，换端口调试时容易误判为部署失败。
- **困惑点 2**：README 的数据库口令与本机强绑定，外部使用者第一反应是"我不知道这个口令"，缺少"如何改成自己的"这一步说明。
- **困惑点 3**：前后端是两个独立工程，README 未给"先起后端还是先起前端"的顺序，也未说明前端 5173 与后端 8081 端口不一致时如何改代理。

## 六、AI 辅助排查记录

| 环节 | AI 建议 | 是否适用 | 我的处置 |
| --- | --- | --- | --- |
| Maven 构建慢 | "用 `-o` 离线模式加速" | **不适用** | 拒绝：本地仓库为空，离线必然失败；真实原因是 http 镜像停滞，换 `https://maven.aliyun.com/repository/public` 后 4 分 49 秒完成 |
| 数据库连不上 | "在 `application.yml` 里把 url 改成 3307" | 部分适用 | 未改对方源码（遵守"不修改搭档源码"要求），改用 Spring Boot 的 `--spring.datasource.url` 命令行参数覆盖 |
| 登录返回 500 | "检查密码加密方式是否 BCrypt" | 不适用 | 拒绝：日志显示 `JsonParseException: Unexpected character ('u')`，真实原因是 PowerShell 传 JSON 时引号被吞，改用 `--data-binary @login.json` 后返回 200 |
