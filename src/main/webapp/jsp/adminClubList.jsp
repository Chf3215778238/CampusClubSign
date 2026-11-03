<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%@ page import="com.club.entity.Club" %>
<%@ page import="com.club.dao.ClubDao" %>
<%@ page import="com.club.dao.UserDao" %>
<%@ page import="java.util.List" %>
<%
    User loginUser = (User) session.getAttribute("loginUser");
    if(loginUser == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
    ClubDao clubDao = new ClubDao();
    UserDao userDao = new UserDao();
    List<Club> list = clubDao.listAll();
    int total = list == null ? 0 : list.size();
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>社团管理</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <span class="role-tag">超级管理员</span>
            <a href="<%=ctx%>/jsp/superIndex.jsp">管理中心</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>社团管理</h2>
            <div class="crumb">共 <%=total%> 个社团 · <a href="<%=ctx%>/jsp/superIndex.jsp">← 返回管理中心</a></div>
        </div>
        <div style="margin-bottom:16px"><a class="btn btn-primary" href="<%=ctx%>/jsp/adminEditClub.jsp">＋ 新建社团</a></div>
        <div class="table-wrap">
        <table>
            <thead>
            <tr><th>ID</th><th>社团名称</th><th>简介</th><th>负责人ID</th><th>操作</th></tr>
            </thead>
            <tbody>
        <%
            if(total > 0){
                for(Club club : list){
        %>
            <tr>
                <td><span class="tag tag-id"><%=club.getId()%></span></td>
                <td><strong><%=club.getClubName()%></strong></td>
                <td><%=club.getIntro()%></td>
                <td><%=club.getAdminId()%></td>
                <td style="white-space:nowrap">
                    <a class="op op-edit" href="<%=ctx%>/jsp/adminEditClub.jsp?id=<%=club.getId()%>">编辑</a>
                    <a class="op op-del" href="<%=ctx%>/manage/club?action=delete&id=<%=club.getId()%>" onclick="return confirm('确认删除该社团及旗下所有活动？')">删除</a>
                </td>
            </tr>
        <%
                }
            } else {
        %>
            <tr><td colspan="5" class="empty">暂无社团</td></tr>
        <%
            }
        %>
            </tbody>
        </table>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
