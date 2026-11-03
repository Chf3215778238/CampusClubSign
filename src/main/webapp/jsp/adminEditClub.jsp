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
    int editId = -1;
    Club club = null;
    String idParam = request.getParameter("id");
    if(idParam != null && !idParam.isEmpty()){
        editId = Integer.parseInt(idParam);
        ClubDao clubDao = new ClubDao();
        club = clubDao.findById(editId);
    }
    UserDao userDao = new UserDao();
    List<User> admins = userDao.listClubAdmins();
    String clubName = club != null ? club.getClubName() : "";
    String intro = club != null ? (club.getIntro() == null ? "" : club.getIntro()) : "";
    int adminId = club != null ? club.getAdminId() : -1;
    String pageTitle = club != null ? "编辑社团" : "新建社团";
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%=pageTitle%></title>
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
            <h2><%=pageTitle%></h2>
            <div class="crumb"><a href="<%=ctx%>/jsp/adminClubList.jsp">← 返回社团管理</a></div>
        </div>
        <div class="card">
            <h3><%=pageTitle%></h3>
            <form action="<%=ctx%>/manage/club" method="post">
                <% if(club != null){ %>
                <input type="hidden" name="id" value="<%=club.getId()%>">
                <% } %>
                <table class="form-table">
                    <tr><td style="width:110px"><label>社团名称</label></td><td><input type="text" name="clubName" value="<%=clubName%>" required></td></tr>
                    <tr><td><label>社团简介</label></td><td><textarea name="intro" rows="4"><%=intro%></textarea></td></tr>
                    <tr>
                        <td><label>负责人</label></td>
                        <td>
                            <select name="adminId" required>
                                <option value="">-- 请选择社团管理员 --</option>
                                <%
                                    if(admins != null){
                                        for(User u : admins){
                                            String sel = (u.getId() == adminId) ? "selected" : "";
                                %>
                                <option value="<%=u.getId()%>" <%=sel%>><%=u.getRealName()%>（<%=u.getUsername()%>）</option>
                                <%
                                        }
                                    }
                                %>
                            </select>
                        </td>
                    </tr>
                    <tr><td></td><td style="padding-top:12px"><button type="submit" class="btn btn-primary">保存</button></td></tr>
                </table>
            </form>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
