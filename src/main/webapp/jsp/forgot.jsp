<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>校园社团活动系统-忘记密码</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css">
</head>
<body class="login-body">
    <div class="login-card">
        <div class="logo-big">社</div>
        <h1>重置密码</h1>
        <p class="sub">通过账号 + 注册手机号验证后重置</p>
        <%
            String msg = (String) request.getAttribute("msg");
            if(msg != null){
        %>
        <div class="msg"><%=msg%></div>
        <%
            }
        %>
        <form action="${pageContext.request.contextPath}/forgot" method="post">
            <div class="login-field">
                <label>账号</label>
                <input type="text" name="username" placeholder="请输入你的账号" required>
            </div>
            <div class="login-field">
                <label>注册手机号</label>
                <input type="text" name="phone" placeholder="请输入注册时填写的手机号" required>
            </div>
            <div class="login-field">
                <label>新密码</label>
                <input type="password" name="newPassword" placeholder="请输入新密码" required>
            </div>
            <div class="login-field">
                <label>确认新密码</label>
                <input type="password" name="confirm" placeholder="请再次输入新密码" required>
            </div>
            <button type="submit" class="btn btn-primary btn-block">重置密码</button>
        </form>
        <p class="sub" style="margin-top:18px;margin-bottom:0">
            想起来了？<a href="${pageContext.request.contextPath}/jsp/login.jsp">返回登录</a>
        </p>
    </div>
</body>
</html>
