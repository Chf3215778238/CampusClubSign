<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 学生成绩管理</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="wrap narrow">
    <h1>登录</h1>
    <p class="sub">Java EE 8 · HttpSession + Filter · 实验三</p>

    <c:if test="${not empty requestScope.errorMessage}">
        <div class="alert err">${requestScope.errorMessage}</div>
    </c:if>
    <c:if test="${param.msg eq 'logout'}">
        <div class="alert ok">已安全退出登录</div>
    </c:if>

    <form class="card" action="${pageContext.request.contextPath}/login" method="post">
        <input type="hidden" name="target" value="${param.target}">
        <label>用户名
            <input type="text" name="username" required autofocus
                   value="${requestScope.username}" placeholder="admin 或 teacher">
        </label>
        <label>密码
            <input type="password" name="password" required placeholder="Admin@123">
        </label>
        <div class="actions">
            <button type="submit">登录</button>
        </div>
    </form>
    <p class="meta">测试账号：admin / Admin@123（管理员），teacher / Teacher@123（教师）</p>
</div>
</body>
</html>
