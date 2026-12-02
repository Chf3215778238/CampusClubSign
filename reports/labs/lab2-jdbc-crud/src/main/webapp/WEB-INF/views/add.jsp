<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>新增成绩</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="wrap">
    <h1>新增成绩</h1>
    <p class="sub">Form 提交到 POST /scores/add，由 ScoreAddServlet 接收</p>

    <%
        String error = (String) request.getAttribute("errorMessage");
        String studentNo = (String) request.getAttribute("studentNo");
        String studentName = (String) request.getAttribute("studentName");
        String courseName = (String) request.getAttribute("courseName");
        String score = (String) request.getAttribute("score");
        if (error != null) {
    %>
    <div class="alert err"><%= error %></div>
    <% } %>

    <form class="card" action="${pageContext.request.contextPath}/scores/add" method="post">
        <label>学号
            <input type="text" name="studentNo" required maxlength="20"
                   placeholder="8-20 位数字" value="<%= studentNo == null ? "" : studentNo %>">
        </label>
        <label>姓名
            <input type="text" name="studentName" required maxlength="30"
                   value="<%= studentName == null ? "" : studentName %>">
        </label>
        <label>课程名称
            <input type="text" name="courseName" required maxlength="60"
                   value="<%= courseName == null ? "" : courseName %>">
        </label>
        <label>成绩
            <input type="number" name="score" required min="0" max="100" step="0.5"
                   value="<%= score == null ? "" : score %>">
        </label>
        <div class="actions">
            <button type="submit">保存</button>
            <a class="btn ghost" href="${pageContext.request.contextPath}/scores">返回列表</a>
        </div>
    </form>
</div>
</body>
</html>
