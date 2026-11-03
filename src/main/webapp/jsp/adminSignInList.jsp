<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%@ page import="com.club.entity.SignIn" %>
<%@ page import="com.club.dao.SignInDao" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%
    User loginUser = (User) session.getAttribute("loginUser");
    if(loginUser == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
    int id = Integer.parseInt(request.getParameter("id"));
    SignInDao signInDao = new SignInDao();
    List<SignIn> list = signInDao.listByActivity(id);
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    int total = list == null ? 0 : list.size();
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>签到名单</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <span class="role-tag">社团管理员</span>
            <a href="<%=ctx%>/jsp/adminActivityList.jsp">活动管理</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>签到名单</h2>
            <div class="crumb">共 <%=total%> 人 · <a href="<%=ctx%>/jsp/adminActivityList.jsp">← 返回活动管理</a></div>
        </div>
        <div class="table-wrap">
        <table>
            <thead>
            <tr><th>序号</th><th>学号/工号</th><th>姓名</th><th>签到时间</th></tr>
            </thead>
            <tbody>
        <%
            if(total > 0){
                int no = 1;
                for(SignIn si : list){
        %>
            <tr>
                <td><span class="tag tag-id"><%=no++%></span></td>
                <td><%=si.getUsername()%></td>
                <td><%=si.getRealName()%></td>
                <td><%=sdf.format(si.getSignInTime())%></td>
            </tr>
        <%
                }
            } else {
        %>
            <tr><td colspan="4" class="empty">暂无签到</td></tr>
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
