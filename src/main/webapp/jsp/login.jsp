<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>校园社团活动系统-登录</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="login-body">
    <div class="login-card">
        <div class="logo-big">社</div>
        <h1>校园社团活动系统</h1>
        <p class="sub">报名 · 签到 · 一站式管理</p>
        <%
            String msg = (String) request.getAttribute("msg");
            if(msg != null){
        %>
        <div class="msg"><%=msg%></div>
        <%
            }
        %>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="login-field">
                <label>账号</label>
                <input type="text" name="username" placeholder="请输入学号/工号" required>
            </div>
            <div class="login-field">
                <label>密码</label>
                <input type="password" name="password" placeholder="请输入密码" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">登 录</button>
        </form>
        <p class="sub" style="margin-top:18px;margin-bottom:0;display:flex;justify-content:center;gap:24px">
            <a href="${pageContext.request.contextPath}/jsp/register.jsp">注册账号</a>
            <a href="${pageContext.request.contextPath}/jsp/forgot.jsp">忘记密码</a>
        </p>
    </div>
</body>
</html>
