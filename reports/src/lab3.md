## 一、实验目的与要求

本实验在实验二项目（学生成绩查询与录入）基础上，完成三件事：加入登录/会话场景，编写过滤器统一处理编码与登录检查，用 JSTL/EL 改造 JSP 并降低分层耦合；最后完成个人项目选题意向登记。

本实验仍**不使用 AI 编程助手**，不引入 Jakarta EE，技术栈为 Java EE 8（`javax.servlet.*`、`javax.servlet.jsp.*`、`javax.servlet.http.*`）+ Tomcat 9 + JDK 11 + MySQL 8。

## 二、会话管理

### 2.1 登录写入 Session

新增用户表 `sys_user`，口令**只存 SHA-256 摘要**，登录时对输入口令求摘要后比对，数据库泄漏也拿不到明文：

[[CODE_EXCERPT:labs/lab3-session-filter-jstl/sql/lab3.sql|1|22|sys_user 建表与 SHA-256 摘要初始化]]

`LoginServlet` 校验通过后先作废旧 session 再新建，防止会话固定攻击：

[[CODE:labs/lab3-session-filter-jstl/src/main/java/cn/edu/kmu/jee/lab3/web/LoginServlet.java|LoginServlet.java：摘要校验、session 写入、防会话固定、开放重定向防护]]

三个关键动作：

- **写入**：`session.setAttribute("loginUser", user)`，同时 `setMaxInactiveInterval(30*60)` 设定 30 分钟超时；
- **作废旧会话**：先 `req.getSession(false).invalidate()` 再 `getSession(true)`，攻击者预置的 sessionId 无法继续使用；
- **回跳地址校验**：`target` 只接受以 `/` 开头且不以 `//` 开头的站内路径，阻断 `?target=https://evil.com` 这类开放重定向。

### 2.2 受保护页面校验与注销

受保护页面不再在 JSP 里判断登录状态，而是统一交给过滤器（见第三节）。注销调用 `session.invalidate()`，它会清空所有属性并解绑监听器，比逐个 `removeAttribute` 更彻底：

[[CODE:labs/lab3-session-filter-jstl/src/main/java/cn/edu/kmu/jee/lab3/web/LogoutServlet.java|LogoutServlet.java：invalidate 注销]]

## 三、过滤器

### 3.1 两个过滤器的分工

| 过滤器 | 拦截路径 | 放行规则 | 职责 |
| --- | --- | --- | --- |
| `EncodingFilter` | `/*` | 无条件放行 | 统一把请求/响应编码设为 UTF-8 |
| `AuthFilter` | `/scores`、`/scores/*` | session 中有 `loginUser` 才放行，白名单 `/scores/public` | 未登录跳转登录页；AJAX 请求返回 401 |

**链顺序**：`EncodingFilter` 必须先执行。原因是登录表单是 POST 提交，若编码过滤器排在鉴权之后，未登录时虽然会被拦截，但登录成功后首次读取参数仍可能拿到乱码；把编码放在最前面可以保证链上后续所有环节拿到的都是已解码的 UTF-8 参数。

[[CODE:labs/lab3-session-filter-jstl/src/main/java/cn/edu/kmu/jee/lab3/filter/EncodingFilter.java|EncodingFilter.java：请求/响应统一 UTF-8]]

[[CODE:labs/lab3-session-filter-jstl/src/main/java/cn/edu/kmu/jee/lab3/filter/AuthFilter.java|AuthFilter.java：登录检查、白名单、AJAX 401、target 回跳]]

未登录访问 `/lab3/scores` 时，过滤器直接 302 到登录页并携带回跳地址，实测响应头：

```
HTTP/1.1 302
Location: /lab3/login?target=%2Fscores
```

![未登录拦截]([[SHOT:l3_intercept_302.png|图 3-1 未登录访问 /lab3/scores 被 AuthFilter 拦截并 302 到登录页]])

## 四、JSTL/EL 改造（前后对比）

改造的三个位置都在列表页：循环输出、条件判断、空数据提示。

**改造一：循环输出。** 改造前用脚本片段强转 `List` 再 `for` 循环，页面里出现完整类名：

```jsp
<% java.util.List<cn.edu.kmu.jee.lab2.model.Score> scores =
        (java.util.List<cn.edu.kmu.jee.lab2.model.Score>) request.getAttribute("scores");
   for (cn.edu.kmu.jee.lab2.model.Score s : scores) { %>
   <tr><td><%= s.getStudentName() %></td><td><%= s.getScore() %></td></tr>
<% } %>
```

改造后：

```jsp
<c:forEach var="s" items="${scores}" varStatus="st">
  <tr><td>${st.count}</td>
      <td><c:out value="${s.studentName}"/></td>
      <td class="num">${s.score}</td></tr>
</c:forEach>
```

**改造二：条件判断。** 改造前是 `if (s.getScore().doubleValue() >= 90) { %> 优秀 <% } else if ...`，多层嵌套后 HTML 与 Java 交错，几乎无法阅读；改造后用 `<c:choose>` 表达同一逻辑，并给出"优秀/良好/及格/不及格"四档：

```jsp
<c:choose>
  <c:when test="${s.score >= 90}"><span class="badge ok">优秀</span></c:when>
  <c:when test="${s.score >= 80}"><span class="badge">良好</span></c:when>
  <c:when test="${s.score >= 60}"><span class="badge warn">及格</span></c:when>
  <c:otherwise><span class="badge dark">不及格</span></c:otherwise>
</c:choose>
```

**改造三：空数据提示。** 改造前 `if (scores == null || scores.isEmpty())` 输出"暂无数据"；改造后 `<c:choose><c:when test="${empty scores}">没有查询到成绩记录</c:when>`，并且不再需要判空强转。

改造后的完整列表页已无任何脚本片段，全部使用 EL 与 JSTL，输出值统一走 `<c:out>` 转义，避免 XSS：

[[CODE:labs/lab3-session-filter-jstl/src/main/webapp/WEB-INF/views/list.jsp|list.jsp：JSTL/EL 改造后的完整页面]]

**改造收益**（可量化对比）：

| 指标 | 改造前（脚本片段） | 改造后（JSTL/EL） |
| --- | --- | --- |
| 页面中 Java 代码行数 | 约 26 行 | 0 行 |
| 是否出现完整类名 | 是（`cn.edu.kmu.jee.lab2.model.Score`） | 否 |
| 输出是否默认转义 | 否（`<%= %>` 原样输出） | 是（`<c:out>`） |
| 前端人员能否独立修改 | 不能 | 能 |

登录页与改造后的列表页效果：

![登录页]([[SHOT:l3_login.png|图 3-2 登录页（JSTL 改造，含错误提示与测试账号说明）]])

![JSTL 列表页]([[SHOT:l3_list_jstl.png|图 3-3 登录后的列表页：当前用户、等级标签、共 5 条记录]])

## 五、分层重构

**重构前的问题**：每个 DAO 方法都重复"取连接 → 建 PreparedStatement → 绑定参数 → 遍历结果集 → finally 关闭"约 20 行模板代码；异常处理各写各的；同一行映射在多个方法里重复。

**重构措施**：

1. 抽出 `JdbcHelper`，用 `RowMapper` 回调把"结果集 → 实体"的映射交给调用方，模板代码只写一次；
2. `DbUtil.close` 统一资源关闭顺序；
3. `ScoreDao` 重写为"SQL 常量 + 一个 MAPPER + 3-5 行方法体"；
4. 新增 `UserDao` 直接复用 `JdbcHelper`，不再复制模板代码。

[[CODE_EXCERPT:labs/lab3-session-filter-jstl/src/main/java/cn/edu/kmu/jee/lab3/util/JdbcHelper.java|25|100|JdbcHelper.java（节选）：queryList / queryOne / update 与统一关资源；完整文件见文末附录]]

重构后的 DAO 对比（方法体从 25 行降到 3 行）：

[[CODE:labs/lab3-session-filter-jstl/src/main/java/cn/edu/kmu/jee/lab3/dao/ScoreDao.java|ScoreDao.java：重构后，只剩 SQL 常量与行映射]]

**重构后验证**：登录、未登录拦截、列表查询、新增记录四条回归用例全部通过，页面数据与数据库一致。

## 六、功能回归验证

| 用例 | 操作 | 预期 | 实测 |
| --- | --- | --- | --- |
| 登录成功 | admin / Admin@123 | 302 → /scores，页面显示"系统管理员" | 通过 |
| 登录失败 | admin / 错误口令 | 停留登录页，提示"用户名或密码错误" | 通过 |
| 未登录拦截 | 直接访问 /scores | 302 → /login?target=/scores | 通过（图 3-1） |
| 列表查询 | 关键词"张" | 只显示张伟的两条记录 | 通过 |
| 新增记录 | 学号 24110741011 / 陈寒峰 / 数据库原理 / 91 | 重定向列表并显示成功后可见新记录 | 通过（图 3-4、3-5） |
| 注销 | 点击"注销" | session 失效，再访问 /scores 重新拦截 | 通过 |

新增表单与新增后的列表（登录态下访问 `/lab3/scores/add`）：

![实验三新增表单]([[SHOT:l3_add_form.png|图 3-4 实验三的新增页：已改为 JSTL/EL，回填值统一用 c:out 转义]])

![实验三新增后列表]([[SHOT:l3_after_add.png|图 3-5 新增成功后列表显示 6 条记录（含新增的 数据库原理 91 分）]])

## 七、个人项目选题意向登记

| 项目 | 内容 |
| --- | --- |
| 题目 | 校园社团活动系统（CampusClubSign） |
| 一句话描述 | 面向校园社团的活动发布、报名与现场签到管理系统，学生报名参加活动，社团管理员维护活动与名单，超级管理员管理社团与账号。 |
| 业务实体（3 个） | 用户 `user`（学生/社团管理员/超级管理员）、社团 `club`、活动 `activity`；支撑实体：报名 `sign_up`、签到 `sign_in` |
| 核心用例（5 个） | ① 注册与登录（按角色进入不同首页）；② 浏览活动列表与详情；③ 报名/取消报名（名额与时间窗校验）；④ 现场签到（报名校验 + 签到时间窗）；⑤ 管理员维护社团与活动、查看报名与签到名单 |
| 预计技术栈 | Java EE 8（`javax.servlet.*`、JSP + JSTL）、Tomcat 9、JDK 8/11、Maven（war）、MySQL 8、Druid 连接池；持久层使用原生 JDBC，不引入 Spring Boot 3 等不兼容版本 |
| 部署目标设想 | 本地 Tomcat 9 手工部署 WAR；后续尝试 Docker（Tomcat 9 镜像 + MySQL 8）或云服务器直接部署 |
| 可行性说明 | 不依赖第三方 API 与特殊硬件；数据模型清晰（5 张表）；功能可演示、可部署，符合选题要求 |

## 八、实验总结（200 字以内）

Java EE 8 的 Servlet/JSP 栈里，最容易产生重复代码的环节有三处：一是每个 DAO 里的取连接与关资源模板；二是每个 Servlet 里的参数读取、编码设置与跳转；三是每个 JSP 里的判空与循环脚本。缓解办法是把它们分别收敛到工具类（`JdbcHelper`/`DbUtil`）、过滤器（编码与鉴权）和 JSTL/EL（视图逻辑），让每一层只保留自己的职责。这样重复代码从"每个方法一份"变成"全局一份"，修改时只需改一处。
