<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 实验三：新增页同样改为 JSTL/EL，回填值统一用 c:out 转义 --%>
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
    <p class="sub">POST /scores/add，经 AuthFilter 校验登录后进入 Servlet</p>

    <c:if test="${not empty errorMessage}">
        <div class="alert err"><c:out value="${errorMessage}"/></div>
    </c:if>

    <form class="card" action="${pageContext.request.contextPath}/scores/add" method="post">
        <label>学号
            <input type="text" name="studentNo" required maxlength="20" placeholder="8-20 位数字"
                   value="<c:out value='${studentNo}'/>">
        </label>
        <label>姓名
            <input type="text" name="studentName" required maxlength="30"
                   value="<c:out value='${studentName}'/>">
        </label>
        <label>课程名称
            <input type="text" name="courseName" required maxlength="60"
                   value="<c:out value='${courseName}'/>">
        </label>
        <label>成绩
            <input type="number" name="score" required min="0" max="100" step="0.5"
                   value="<c:out value='${score}'/>">
        </label>
        <div class="actions">
            <button type="submit">保存</button>
            <a class="btn ghost" href="${pageContext.request.contextPath}/scores">返回列表</a>
        </div>
    </form>
</div>
</body>
</html>
