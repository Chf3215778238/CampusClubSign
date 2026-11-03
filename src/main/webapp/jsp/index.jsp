<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%
    User user = (User) session.getAttribute("loginUser");
    if(user == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
    String roleText;
    if("superAdmin".equals(user.getRole())) roleText = "超级管理员";
    else if("clubAdmin".equals(user.getRole())) roleText = "社团管理员";
    else roleText = "学生";
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>系统首页</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=user.getRealName()%></span>
            <span class="role-tag"><%=roleText%></span>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>功能菜单</h2>
            <div class="crumb">首页</div>
        </div>
        <div class="home-menu">
            <a class="menu-item" href="<%=ctx%>/jsp/userCenter.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#ff6fa5,#ff8fb5)">我</div>
                <div class="m-tx"><b>个人中心</b><span>查看我的报名、签到与积分</span></div>
                <div class="m-go">›</div>
            </a>
            <a class="menu-item" href="<%=ctx%>/jsp/activityList.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#7c5cff,#a06bff)">活</div>
                <div class="m-tx"><b>查看活动列表</b><span>浏览全部活动，点击报名</span></div>
                <div class="m-go">›</div>
            </a>
            <%
                if("superAdmin".equals(user.getRole())){
            %>
            <a class="menu-item" href="<%=ctx%>/jsp/superIndex.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#ff6fa5,#ff8fb5)">管</div>
                <div class="m-tx"><b>超级管理员中心</b><span>管理社团与负责人</span></div>
                <div class="m-go">›</div>
            </a>
            <%
                } else if("clubAdmin".equals(user.getRole())){
            %>
            <a class="menu-item" href="<%=ctx%>/jsp/adminIndex.jsp">
                <div class="m-ic" style="background:linear-gradient(135deg,#2ec9a5,#45e0b5)">社</div>
                <div class="m-tx"><b>社团管理员中心</b><span>发布活动、查看名单</span></div>
                <div class="m-go">›</div>
            </a>
            <%
                }
            %>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
