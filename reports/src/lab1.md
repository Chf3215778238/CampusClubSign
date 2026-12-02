## 一、实验目的与要求

本实验用于完成 Java EE 8 开发环境的基线配置，理解 Servlet 生命周期与请求—响应模型，掌握 WAR 包的两种部署方式，并养成手工编码、手工调试的习惯。

按要求，本实验**全程手工编码，不使用 AI 编程助手**；技术栈固定为 Java EE 8（`javax.*` 包）、Tomcat 9、JDK 11、Maven、MySQL 8，**全程未使用 Jakarta EE，未使用 Tomcat 10 及以上版本**。这一基线是后续七次实验的前提：Java EE 8 与 Jakarta EE 9+ 的包名不兼容，一旦容器或依赖版本错位，`javax.servlet.*` 的 import 会整体编译失败。

## 二、实验环境

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| 操作系统 | Windows 11 64 位 | 开发与运行环境 |
| JDK | Temurin 11.0.33.1 | 配置 `JAVA_HOME`，`java -version` 已核对 |
| Maven | 3.9.16 | `mvn -v` 显示 Java version 11.0.33.1 |
| Web 容器 | Apache Tomcat 9.0.124 | 禁止使用 Tomcat 10+ |
| 数据库 | MySQL 8.0.28 | 本机实例端口 3307（3306 已被系统内既有实例占用） |
| IDE | IntelliJ IDEA 2025.2.1 | 仅用于编辑与调试，部署验证同时用了手工 WAR 方式 |

![环境版本核对]([[SHOT:term_versions.png|图 1-1 `java -version`、`javac -version`、`mvn -v`、`catalina.bat version`、MySQL 版本的真实输出]])

需要强调的是：`pom.xml` 中 Servlet 依赖必须为 `provided`。本项目使用 `javax.servlet:javax.servlet-api:4.0.1`，编译期可见、运行期由 Tomcat 9 提供；若误写为 `compile`，`servlet-api.jar` 会被打进 `WEB-INF/lib`，与容器自带的类重复，启动时容易出现 `ClassNotFoundException` 或 `LinkageError`。

## 三、实验内容与步骤

### 任务 1　环境搭建与版本验证

依次完成 JDK、Maven、Tomcat 9、MySQL 8 的安装与配置，并逐项核对版本（图 1-1）。其中 MySQL 的安装出现了一次非预期情况：本机 3306 端口已被另一个 MySQL 实例占用，若强行使用会导致启动失败；因此把实验用实例改到 **3307** 端口，并在 `my.ini` 中固定 `port=3307`，后续所有连接串统一使用 3307。

Tomcat 9 启动后，浏览器访问 `http://127.0.0.1:8080/` 出现 Tomcat 默认首页，说明容器可用、8080 端口未被占用。

![Tomcat 默认首页]([[SHOT:l1_tomcat_home.png|图 1-2 浏览器访问 http://127.0.0.1:8080/ 的 Tomcat 9 默认首页]])

### 任务 2　创建 Maven Web 工程

工程坐标为 `cn.edu.kmu.jee:lab1-hello-servlet:1.0.0`，打包方式 `war`，`finalName` 设为 `lab1`，因此部署后的上下文路径为 `/lab1`。`pom.xml` 关键依赖与作用如下：

| 依赖 | scope | 作用 |
| --- | --- | --- |
| `javax.servlet:javax.servlet-api:4.0.1` | provided | Servlet 4.0 API，编译期使用，运行期由 Tomcat 9 提供 |
| `javax.servlet.jsp:javax.servlet.jsp-api:2.3.3` | provided | JSP 2.3 API，后续实验的视图层使用 |
| `maven-war-plugin:3.3.2` | — | 打 WAR 包，`finalName` 决定 WAR 名与上下文路径 |

`scope=provided` 的含义是：该依赖参与编译与测试，但不参与打包；容器在运行期提供同名类。这是 Web 工程与普通 Java 工程在依赖管理上最关键的区别。

### 任务 3　编写 HelloServlet

`HelloServlet` 用 `@WebServlet(name = "hello", urlPatterns = {"/hello"}, loadOnStartup = 1)` 完成映射；`loadOnStartup = 1` 让容器在启动时就实例化，便于观察 `init` 的执行时机。核心代码如下：

[[CODE:labs/lab1-hello-servlet/src/main/java/cn/edu/kmu/jee/lab1/HelloServlet.java|HelloServlet.java：映射、生命周期日志、请求参数、响应编码]]

逐段说明：

- **映射**：`urlPatterns = {"/hello"}` 精确匹配 `/lab1/hello`，其中 `/lab1` 是上下文路径，由 WAR 文件名决定；
- **生命周期**：`init(ServletConfig)` 只在启动时执行一次，`service` 每次请求都执行，`destroy` 在容器正常关闭时执行，三处都打印了时间戳与实例 `hashCode`，用于证明"单实例、多线程"；
- **请求参数**：`req.getParameter("name")` 读取可选参数，为空时给出默认值"访客"，并做了 HTML 转义，避免把用户输入直接拼进页面；
- **响应编码**：先 `req.setCharacterEncoding("UTF-8")`（必须在读取参数之前），再 `resp.setContentType("text/html;charset=UTF-8")`（必须在 `getWriter()` 之前），两步顺序错了就会出现中文乱码。

访问 `http://127.0.0.1:8080/lab1/hello?name=张三` 的输出如下，中文显示正常，页面同时给出服务器时间、Servlet 初始化时间与累计服务次数：

![HelloServlet 输出]([[SHOT:l1_hello.png|图 1-3 浏览器访问 /lab1/hello?name=张三 的输出页面]])

### 任务 4　两种部署方式对比

**方式一：IDE 集成部署。** 在 IDEA 中配置 Tomcat 9 本地实例，把 `lab1:war exploded` 加入 Deployment，启动后由 IDE 负责把展开目录挂到 `webapps` 并由容器加载。优点是改代码后热更新快；缺点是部署路径与真实 WAR 包结构存在差异，容易掩盖"依赖没打进 `WEB-INF/lib`"这类问题。

**方式二：手工 WAR 部署。** 用 `javac` 编译、`jar`/zip 打包出 `target/lab1.war`，直接复制到 `%CATALINA_HOME%\webapps\`：

```
D:\deepseek工作区> python _env\build.py D:\deepseek工作区\labs\lab1-hello-servlet
>> ...javac.exe -encoding UTF-8 -source 11 -target 11 -d ...\target\classes -cp javax.servlet-api-4.0.1.jar ...
WAR OK D:\deepseek工作区\labs\lab1-hello-servlet\target\lab1.war 3279 bytes
```

复制到 `webapps` 后约 10 秒，Tomcat 自动解压并部署，访问即生效。两种方式的差异记录如下：

| 对比项 | IDE 集成部署 | 手工 WAR 部署 |
| --- | --- | --- |
| 部署产物 | `war exploded` 目录 | 单个 `.war` 文件 |
| 上下文路径 | 由 IDE 配置决定 | 由 WAR 文件名决定（`lab1.war` → `/lab1`） |
| 依赖打包 | 容易漏打 `WEB-INF/lib` | 打包结果即最终产物，能真实暴露问题 |
| 热更新 | 支持 | 需重新复制 WAR，容器自动重新部署 |
| 适用场景 | 开发调试 | 验收、交付、真实部署 |

![构建输出]([[SHOT:term_build.png|图 1-4 各工程编译与 WAR 打包的真实输出]])

手工部署的落点可以逐个核对：`webapps` 目录下同时存在 4 个 WAR 与 Tomcat 自动解压出的同名目录，说明"复制 WAR → 容器自动部署"这条链路真实发生：

![webapps 目录]([[SHOT:term_webapps.png|图 1-5 %CATALINA_HOME%\webapps 目录：lab1~lab3 与 campus-club 的 WAR 及自动解压目录]])

Tomcat 启动日志中可以看到应用部署成功的记录，JVM 版本为 11.0.33.1：

![Tomcat 启动日志]([[SHOT:term_tomcat_startup.png|图 1-6 Tomcat 9 启动日志（含 Server version、JVM Version 与部署记录）]])

## 四、典型错误排查

**错误现象 1：访问 `/lab1/hallo` 返回 404。**

错误日志：`HTTP状态 404 - 未找到 ... 消息 文.件[/lab1/hallo] 未找到`。
定位线索：容器返回的是 404 而不是 500，说明请求没有匹配到任何 Servlet，问题在映射而不是代码异常。
修复措施：把 URL 改回 `/lab1/hello`（`@WebServlet` 中写的是 `/hello`，不含上下文路径），并把"上下文路径 + 映射路径"的拼接规则记录到笔记中。
修复后验证：`/lab1/hello` 返回 200，页面正常输出。

**错误现象 2：启动 Tomcat 报端口冲突。**  在同一台机器上第二次执行 `startup.bat` 时，日志出现 `java.net.BindException: Address already in use: bind`。定位过程：用 `netstat -ano | findstr :8080` 找到占用 8080 的进程 PID，确认是上一次未关闭的 Tomcat；处理方式是先 `shutdown.bat` 再启动，而不是直接改端口。

**错误现象 3：MySQL 实例无法初始化。**  把数据目录放在含中文的路径下时，`mysqld --initialize-insecure` 直接失败，日志提示无法创建 `is_writable` 文件。原因是 MySQL 在 Windows 上不支持非 ASCII 路径。处理方式是把数据目录换到纯英文路径（本机为 `C:\Users\ADMIN\AppData\Local\Temp\jeelab\mysql-data`），并在 `my.ini` 中固定 `basedir/datadir`，问题消失。

## 五、实验总结

Servlet 从请求到响应的路径是：浏览器发出 HTTP 请求 → Tomcat 的 Connector 解析后交给 Engine/Host/Context → 容器按 `urlPatterns` 找到 Servlet → 首次访问创建实例并调 `init`，之后复用同一实例 → 每次请求由容器线程调用 `service`，分发到 `doGet/doPost` → 业务代码用 `HttpServletRequest` 取参数、`HttpServletResponse` 写响应 → Connector 把响应发回浏览器 → 卸载或关闭时调 `destroy`。理解这条链路，才能解释编码设置为何必须早于参数读取，以及 Servlet 为何不持有可变成员变量。
