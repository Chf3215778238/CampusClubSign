<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%
    User loginUser = (User) session.getAttribute("loginUser");
    if(loginUser == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>社团管理员中心</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <span class="role-tag">社团管理员</span>
            <a href="<%=ctx%>/jsp/index.jsp">首页</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>社团管理员中心</h2>
            <div class="crumb">管理中心</div>
        </div>
        <div class="home-menu">
            <a class="menu-item" href="<%=ctx%>/jsp/adminActivityList.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#7c5cff,#a06bff)">活</div>
                <div class="m-tx"><b>活动管理</b><span>发布、编辑、删除活动</span></div>
                <div class="m-go">›</div>
            </a>
            <a class="menu-item" href="<%=ctx%>/jsp/activityList.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#2ec9a5,#45e0b5)">览</div>
                <div class="m-tx"><b>前台活动列表</b><span>以访客视角浏览活动</span></div>
                <div class="m-go">›</div>
            </a>
            <a class="menu-item" href="<%=ctx%>/jsp/index.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#ff6fa5,#ff8fb5)">首</div>
                <div class="m-tx"><b>返回系统首页</b><span>回到功能菜单</span></div>
                <div class="m-go">›</div>
            </a>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
