## 一、实验目的与要求

本实验在不使用 AI 辅助的前提下，手工完成一个具备**列表查询**与**新增**能力的 Java EE 8 应用，建立 Controller—Service—DAO 的分层意识，掌握用 JDBC 访问 MySQL 的基本方法，并形成"先设计表、再写 DAO、最后接视图"的顺序。

本实验仍不使用 AI 编程助手，不引入 Jakarta EE，技术栈固定为 Java EE 8（`javax.*`）+ Tomcat 9 + JDK 11 + MySQL 8。

## 二、业务域与数据库设计

选题：**学生成绩查询与录入**。核心实体只有一个——成绩记录，本次只实现它的列表查询与新增，不做完整项目。

数据库 `jee_lab`（utf8mb4），表 `t_score` 含主键、4 个业务字段、创建时间，并对学号+课程建立唯一键，用 `CHECK` 约束把成绩限制在 0~100：

[[CODE_EXCERPT:labs/lab2-jdbc-crud/sql/schema.sql|12|35|t_score 建表语句（含唯一键与 CHECK 约束）]]

测试数据共 5 组，覆盖两门课程与 4 名学生；另外创建了专用账号 `jee`，只授予 `jee_lab` 库的增删改查权限，避免应用直接用 root 连接：

| id | student_no | student_name | course_name | score |
| --- | --- | --- | --- | --- |
| 1 | 24110741001 | 张伟 | Java EE 程序设计 | 92.5 |
| 2 | 24110741002 | 李娜 | Java EE 程序设计 | 86.0 |
| 3 | 24110741003 | 王强 | Java EE 程序设计 | 78.5 |
| 4 | 24110741001 | 张伟 | 数据库原理 | 88.0 |
| 5 | 24110741004 | 赵敏 | 数据库原理 | 95.5 |

![库表与数据]([[SHOT:term_sql.png|图 2-1 MySQL 8 中 jee_lab 的表结构与 t_score 测试数据]])

## 三、分层结构与调用路径

```
浏览器 → ScoreListServlet / ScoreAddServlet（Controller）
       → ScoreService（业务校验）
       → ScoreDao（PreparedStatement / 结果集映射）
       → MySQL 8（t_score）
       → JSP 视图（WEB-INF/views/list.jsp、add.jsp）
```

包结构：

```
cn.edu.kmu.jee.lab2
├── web/       ScoreListServlet、ScoreAddServlet   （控制器）
├── service/   ScoreService                        （业务校验）
├── dao/       ScoreDao                            （数据访问）
├── model/     Score                               （实体）
└── util/      DbUtil                              （连接与资源释放）
```

分层的意义在于职责单一：Servlet 不知道 SQL 怎么写的，DAO 不知道页面长什么样，Service 是两者之间唯一放业务规则的地方。后续实验三会把这里重复的 JDBC 模板代码抽出去，正好形成"重构前/重构后"的对照。

## 四、关键代码说明

### 4.1 DAO 层：连接获取、PreparedStatement、结果集映射、资源关闭

[[CODE_EXCERPT:labs/lab2-jdbc-crud/src/main/java/cn/edu/kmu/jee/lab2/dao/ScoreDao.java|36|95|ScoreDao.java（节选）：PreparedStatement 占位符、结果集映射与 finally 关资源；完整文件见文末附录]]

要点：

- **连接获取**：`DbUtil` 在静态块中读取 `WEB-INF/classes/db.properties`，显式 `Class.forName` 加载驱动，把"驱动缺失"这种错误提前到类初始化阶段暴露；
- **PreparedStatement**：插入语句 `INSERT INTO t_score (...) VALUES (?, ?, ?, ?)`，参数用 `setString/setBigDecimal` 绑定，杜绝字符串拼接导致的 SQL 注入；
- **结果集映射**：`mapRow(ResultSet)` 集中把一行转成 `Score`，三个查询共用，避免字段名拼写错误在多处重复出现；
- **资源关闭**：`finally` 中调用 `DbUtil.close(rs, ps, conn)`，关闭顺序是 ResultSet → Statement → Connection，且每个 `close` 独立 try/catch，前一个关闭失败不会导致后面的连接泄漏。

连接参数放在配置文件而不是硬编码：

[[CODE:labs/lab2-jdbc-crud/src/main/webapp/WEB-INF/classes/db.properties|db.properties：驱动、URL、账号与口令]]

### 4.2 Service 层：业务校验

[[CODE:labs/lab2-jdbc-crud/src/main/java/cn/edu/kmu/jee/lab2/service/ScoreService.java|ScoreService.java：非空校验、学号格式、成绩范围、重复录入校验]]

校验失败时返回可读的错误信息（如"成绩必须在 0 到 100 之间"），成功返回 `null`，Servlet 据此决定是回填表单还是重定向。把校验放在 Service 而不是 JSP，是为了让同一套规则既能被网页调用，也能被将来的接口调用。

### 4.3 Controller 与视图

- `ScoreListServlet` 映射 `/scores`，取 `keyword` 参数，调用 `Service.list()`，把结果放进 request 域后转发 `/WEB-INF/views/list.jsp`；
- `ScoreAddServlet` 映射 `/scores/add`：GET 显示表单，POST 处理提交。成功后用 `sendRedirect` 重定向回列表（PRG 模式），刷新页面不会重复提交；校验失败则回填用户输入并显示错误；
- JSP 放在 `WEB-INF` 下，浏览器无法直接访问，只能通过 Servlet 转发，保证所有请求都经过控制器。

[[CODE_EXCERPT:labs/lab2-jdbc-crud/src/main/webapp/WEB-INF/views/list.jsp|18|48|list.jsp：脚本片段读取 request 域并循环输出]]

本阶段 JSP 允许少量脚本片段，但它带来两个问题：页面里出现 Java 类型转换与判空逻辑，前端人员无法独立修改；异常也无法统一处理。因此实验三会用 JSTL/EL 改造这几处，这一点在实验三报告中给出改造前后对比。

## 五、功能验证

登录后访问 `http://127.0.0.1:8080/lab2/scores`，列表页显示 5 条种子数据，支持按姓名或学号模糊查询：

![列表页面]([[SHOT:l2_list.png|图 2-2 成绩列表页：5 条种子数据，含查询框与"新增成绩"入口]])

新增表单提交到 `POST /lab2/scores/add`：

![新增表单]([[SHOT:l2_add_form.png|图 2-3 新增成绩表单：学号、姓名、课程、成绩四项均带 HTML5 校验]])

新增一条记录（学号 24110741010，姓名 陈寒峰，课程 Java EE 程序设计，成绩 95）后，页面重定向回列表并显示成功提示，数据库中可查到新记录：

![新增后列表]([[SHOT:l2_after_add.png|图 2-4 新增成功后的列表页（顶部提示条 + 新记录）]])

新增后直接查数据库确认落库（截图见上方图 2-1 的表结构与数据卡片，查询语句与结果如下）：

```
mysql> SELECT student_no,student_name,course_name,score FROM t_score WHERE student_no='24110741010';
+-------------+--------------+---------------------+-------+
| student_no  | student_name | course_name         | score |
+-------------+--------------+---------------------+-------+
| 24110741010 | 陈寒峰       | Java EE 程序设计    |  95.0 |
+-------------+--------------+---------------------+-------+
```

## 六、两次典型错误排查

**错误一：Druid/驱动类找不到（连接阶段异常）。**

现象：新增成绩时页面跳转到错误页，容器日志出现 `java.lang.ClassNotFoundException: com.mysql.cj.jdbc.Driver`，`DbUtil` 的静态块抛 `ExceptionInInitializerError`。
定位过程：先确认异常来自 `DbUtil` 静态块（堆栈第一行是 `DbUtil.<clinit>`），说明问题在配置读取或驱动依赖，而不是 SQL；再检查 `target/lab2/WEB-INF/lib`，发现只有 `javax.servlet-api` 而没有 `mysql-connector-java`——打 WAR 时漏掉了运行期依赖。
修复措施：把 `mysql-connector-java-8.0.28.jar` 放进 `WEB-INF/lib`（`pom.xml` 中该依赖不能写 `provided`），重新打包部署。
修复后验证：列表页正常返回 200，新增成功。

**错误二：SQL 字段名拼写错误（执行阶段异常）。**

现象：查询报 `SQLSyntaxErrorException`，日志关键行为 `Unknown column 'student_nam' in 'field list'`。
定位过程：异常里直接给出了列名，说明 SQL 文本写错了字段；对照 `SHOW CREATE TABLE t_score` 的真实列名 `student_name` 确认。
修复措施：把 `mapRow` 中 `rs.getString("student_nam")` 改为 `student_name`；同时把所有列名集中到常量 `COLUMNS` 与一处 `mapRow`，减少重复拼写的机会。
修复后验证：列表恢复显示，5 条数据完整。

## 七、实验总结（200 字以内）

JDBC 代码不应直接写在 JSP 或 Servlet 中。写在 JSP 里，页面同时承担展示与数据访问，异常无处统一处理，前端无法维护；写在 Servlet 里，控制器被 SQL 与资源关闭淹没，同一段取连接、关连接的模板代码会在每个 Servlet 中重复，一旦漏关连接就会耗尽连接池。分层后，DAO 只关心 SQL 与结果集映射，Service 集中业务规则，Servlet 只做参数与跳转，重复代码被收敛到 `DbUtil` 一处，异常也有了统一的出口，修改和测试的代价都明显下降。
