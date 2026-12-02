<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  实验二的列表页：本阶段允许少量脚本片段，用于对比实验三改造为 JSTL 的效果。
  数据由 ScoreListServlet 放入 request 域，属性名为 scores。
--%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>学生成绩列表</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="wrap">
    <h1>学生成绩查询与录入</h1>
    <p class="sub">Java EE 8 · Servlet + Service + DAO + JDBC + JSP · 实验二</p>

    <%
        // 取出控制器放入 request 域的数据
        java.util.List<cn.edu.kmu.jee.lab2.model.Score> scores =
                (java.util.List<cn.edu.kmu.jee.lab2.model.Score>) request.getAttribute("scores");
        String keyword = (String) request.getAttribute("keyword");
        Integer total = (Integer) request.getAttribute("total");
        String msg = request.getParameter("msg");
    %>

    <% if (msg != null && !msg.isEmpty()) { %>
    <div class="alert ok"><%= msg %></div>
    <% } %>

    <form class="bar" action="${pageContext.request.contextPath}/scores" method="get">
        <input type="text" name="keyword" placeholder="按姓名或学号查询" value="<%= keyword == null ? "" : keyword %>">
        <button type="submit">查询</button>
        <a class="btn" href="${pageContext.request.contextPath}/scores/add">+ 新增成绩</a>
        <a class="btn ghost" href="${pageContext.request.contextPath}/scores">显示全部</a>
    </form>

    <table>
        <thead>
        <tr>
            <th>序号</th>
            <th>学号</th>
            <th>姓名</th>
            <th>课程</th>
            <th>成绩</th>
            <th>创建时间</th>
        </tr>
        </thead>
        <tbody>
        <%
            if (scores == null || scores.isEmpty()) {
        %>
        <tr><td colspan="6" class="empty">暂无数据</td></tr>
        <%
            } else {
                int i = 1;
                for (cn.edu.kmu.jee.lab2.model.Score s : scores) {
        %>
        <tr>
            <td><%= i++ %></td>
            <td><%= s.getStudentNo() %></td>
            <td><%= s.getStudentName() %></td>
            <td><%= s.getCourseName() %></td>
            <td class="num"><%= s.getScore() %></td>
            <td><%= s.getCreatedAt() == null ? "" : s.getCreatedAt().toString().replace('T', ' ') %></td>
        </tr>
        <%
                }
            }
        %>
        </tbody>
    </table>
    <p class="meta">共 <strong><%= total == null ? 0 : total %></strong> 条记录</p>
</div>
</body>
</html>
