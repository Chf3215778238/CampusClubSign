<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%@ page import="com.club.entity.Activity" %>
<%@ page import="com.club.entity.Club" %>
<%@ page import="com.club.dao.ActivityDao" %>
<%@ page import="com.club.dao.ClubDao" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    User loginUser = (User) session.getAttribute("loginUser");
    if(loginUser == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
    ClubDao clubDao = new ClubDao();
    Club myClub = clubDao.findByAdmin(loginUser.getId());
    int clubId = myClub != null ? myClub.getId() : -1;
    ActivityDao actDao = new ActivityDao();
    List<Activity> list = clubId > 0 ? actDao.listByClub(clubId) : null;
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>活动管理</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <span class="role-tag">社团管理员</span>
            <a href="<%=ctx%>/jsp/adminIndex.jsp">管理中心</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>活动管理</h2>
            <div class="crumb"><a href="<%=ctx%>/jsp/adminIndex.jsp">← 返回管理中心</a></div>
        </div>
    <%
        if(myClub == null){
    %>
        <div class="card">
            <p style="color:#d6336c">当前账号尚未绑定社团，请联系超级管理员分配。</p>
        </div>
    <%
        } else {
    %>
        <div class="card" style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:12px">
            <div>所属社团：<strong style="color:#5b3cf0"><%=myClub.getClubName()%></strong></div>
            <a class="btn btn-primary" href="<%=ctx%>/jsp/adminEditActivity.jsp">＋ 发布新活动</a>
        </div>
        <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>ID</th><th>活动名称</th><th>开始时间</th><th>报名截止</th><th>状态</th><th>操作</th>
            </tr>
            </thead>
            <tbody>
        <%
            if(list != null && !list.isEmpty()){
                for(Activity act : list){
                    String statusText, statusCls;
                    if("normal".equals(act.getStatus())) { statusText = "进行中"; statusCls = "tag-normal"; }
                    else if("end".equals(act.getStatus())) { statusText = "已结束"; statusCls = "tag-end"; }
                    else { statusText = "已取消"; statusCls = "tag-cancel"; }
        %>
            <tr>
                <td><span class="tag tag-id"><%=act.getId()%></span></td>
                <td><%=act.getTitle()%></td>
                <td><%=sdf.format(act.getStartTime())%></td>
                <td><%=sdf.format(act.getSignEnd())%></td>
                <td><span class="tag <%=statusCls%>"><%=statusText%></span></td>
                <td style="white-space:nowrap">
                    <a class="op op-edit" href="<%=ctx%>/jsp/adminEditActivity.jsp?id=<%=act.getId()%>">编辑</a>
                    <a class="op op-list" href="<%=ctx%>/jsp/adminSignUpList.jsp?id=<%=act.getId()%>">报名名单</a>
                    <a class="op op-list" href="<%=ctx%>/jsp/adminSignInList.jsp?id=<%=act.getId()%>">签到名单</a>
                    <a class="op op-del" href="<%=ctx%>/manage/activity?action=delete&id=<%=act.getId()%>" onclick="return confirm('确认删除该活动？')">删除</a>
                    <%
                        if("normal".equals(act.getStatus())){
                    %>
                    <a class="op op-end" href="<%=ctx%>/manage/activity?action=status&id=<%=act.getId()%>&status=end">结束</a>
                    <%
                        }
                    %>
                </td>
            </tr>
        <%
                }
            } else {
        %>
            <tr><td colspan="6" class="empty">暂无活动</td></tr>
        <%
            }
        %>
            </tbody>
        </table>
        </div>
    <%
        }
    %>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
