<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- 实验三：JSTL/EL 改造后的列表页，页面内已无 Java 脚本片段 --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>学生成绩列表</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="wrap">
    <div class="topbar">
        <h1>学生成绩管理</h1>
        <div class="who">
            <c:if test="${not empty sessionScope.loginUser}">
                当前用户：<strong>${sessionScope.loginUser.realName}</strong>
                <span class="badge">${sessionScope.loginUser.role}</span>
                <a class="btn ghost sm" href="${pageContext.request.contextPath}/logout">注销</a>
            </c:if>
        </div>
    </div>
    <p class="sub">Java EE 8 · 会话 + 过滤器 + JSTL/EL · 实验三</p>

    <%-- 条件判断：成功提示 --%>
    <c:if test="${not empty param.msg}">
        <div class="alert ok"><c:out value="${param.msg}"/></div>
    </c:if>

    <form class="bar" action="${pageContext.request.contextPath}/scores" method="get">
        <input type="text" name="keyword" placeholder="按姓名或学号查询" value="${fn:escapeXml(keyword)}">
        <button type="submit">查询</button>
        <a class="btn" href="${pageContext.request.contextPath}/scores/add">+ 新增成绩</a>
        <a class="btn ghost" href="${pageContext.request.contextPath}/scores">显示全部</a>
    </form>

    <%-- 循环输出 + 条件判断：数据为空时给出提示 --%>
    <c:choose>
        <c:when test="${empty scores}">
            <div class="alert warn">没有查询到成绩记录</div>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th>序号</th>
                    <th>学号</th>
                    <th>姓名</th>
                    <th>课程</th>
                    <th>成绩</th>
                    <th>等级</th>
                    <th>创建时间</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${scores}" varStatus="st">
                    <tr>
                        <td>${st.count}</td>
                        <td><c:out value="${s.studentNo}"/></td>
                        <td><c:out value="${s.studentName}"/></td>
                        <td><c:out value="${s.courseName}"/></td>
                        <td class="num">${s.score}</td>
                        <td>
                            <%-- 条件分支：按分数段给出等级，避免多层 if-else --%>
                            <c:choose>
                                <c:when test="${s.score >= 90}"><span class="badge ok">优秀</span></c:when>
                                <c:when test="${s.score >= 80}"><span class="badge">良好</span></c:when>
                                <c:when test="${s.score >= 60}"><span class="badge warn">及格</span></c:when>
                                <c:otherwise><span class="badge dark">不及格</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>${fn:replace(s.createdAt, 'T', ' ')}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <p class="meta">共 <strong>${fn:length(scores)}</strong> 条记录</p>
</div>
</body>
</html>
