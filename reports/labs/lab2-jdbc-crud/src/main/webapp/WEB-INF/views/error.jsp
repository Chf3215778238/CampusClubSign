<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>出错了</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="wrap">
    <h1>操作失败</h1>
    <div class="alert err">${requestScope.errorMessage}</div>
    <p><a class="btn" href="${pageContext.request.contextPath}/scores">返回成绩列表</a></p>
</div>
</body>
</html>
