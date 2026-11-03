<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>校园社团活动系统-注册</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="login-body">
    <div class="login-card">
        <div class="logo-big">社</div>
        <h1>注册账号</h1>
        <p class="sub">加入校园社团活动</p>
        <%
            String msg = (String) request.getAttribute("msg");
            if(msg != null){
        %>
        <div class="msg"><%=msg%></div>
        <%
            }
        %>
        <form action="${pageContext.request.contextPath}/register" method="post">
            <div class="login-field">
                <label>账号</label>
                <input type="text" name="username" placeholder="请输入学号/工号" required>
            </div>
            <div class="login-field">
                <label>姓名</label>
                <input type="text" name="realName" placeholder="请输入真实姓名" required>
            </div>
            <div class="login-field">
                <label>手机号（选填，用于找回密码）</label>
                <input type="text" name="phone" placeholder="请输入手机号">
            </div>
            <div class="login-field">
                <label>密码</label>
                <input type="password" name="password" placeholder="请输入密码" required>
            </div>
            <div class="login-field">
                <label>确认密码</label>
                <input type="password" name="confirm" placeholder="请再次输入密码" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">注 册</button>
        </form>
        <p class="sub" style="margin-top:18px;margin-bottom:0">
            已有账号？<a href="${pageContext.request.contextPath}/jsp/login.jsp">返回登录</a>
        </p>
    </div>
</body>
</html>
