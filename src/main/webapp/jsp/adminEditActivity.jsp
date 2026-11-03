<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%@ page import="com.club.entity.Activity" %>
<%@ page import="com.club.dao.ActivityDao" %>
<%@ page import="com.club.dao.ClubDao" %>
<%@ page import="com.club.entity.Club" %>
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
    if(myClub == null){
        response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
        return;
    }
    int editId = -1;
    Activity act = null;
    String idParam = request.getParameter("id");
    if(idParam != null && !idParam.isEmpty()){
        editId = Integer.parseInt(idParam);
        ActivityDao actDao = new ActivityDao();
        act = actDao.findById(editId);
    }
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
    String title = act != null ? act.getTitle() : "";
    String content = act != null ? (act.getContent() == null ? "" : act.getContent()) : "";
    String startTime = act != null ? sdf.format(act.getStartTime()) : "";
    String endTime = act != null ? sdf.format(act.getEndTime()) : "";
    String signStart = act != null ? sdf.format(act.getSignStart()) : "";
    String signEnd = act != null ? sdf.format(act.getSignEnd()) : "";
    int maxNum = act != null && act.getMaxNum() != null ? act.getMaxNum() : 0;
    String tag = act != null && act.getTag() != null ? act.getTag() : "综合";
    int points = act != null && act.getPoints() != null ? act.getPoints() : 0;
    String pageTitle = act != null ? "编辑活动" : "发布新活动";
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
            <span class="role-tag">社团管理员</span>
            <a href="<%=ctx%>/jsp/adminIndex.jsp">管理中心</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2><%=pageTitle%></h2>
            <div class="crumb"><a href="<%=ctx%>/jsp/adminActivityList.jsp">← 返回活动管理</a></div>
        </div>
        <div class="card">
            <h3><%=pageTitle%> · <%=myClub.getClubName()%></h3>
            <form action="<%=ctx%>/manage/activity" method="post">
                <input type="hidden" name="clubId" value="<%=myClub.getId()%>">
                <% if(act != null){ %>
                <input type="hidden" name="id" value="<%=act.getId()%>">
                <% } %>
                <table class="form-table">
                    <tr><td style="width:110px"><label>活动名称</label></td><td><input type="text" name="title" value="<%=title%>" required></td></tr>
                    <tr><td><label>活动详情</label></td><td><textarea name="content" rows="5"><%=content%></textarea></td></tr>
                    <tr><td><label>活动标签</label></td><td>
                        <select name="tag" required>
                            <option value="思想成长" <%= "思想成长".equals(tag) ? "selected" : ""%>>思想成长</option>
                            <option value="文体活动" <%= "文体活动".equals(tag) ? "selected" : ""%>>文体活动</option>
                            <option value="创新创业" <%= "创新创业".equals(tag) ? "selected" : ""%>>创新创业</option>
                            <option value="志愿公益" <%= "志愿公益".equals(tag) ? "selected" : ""%>>志愿公益</option>
                            <option value="实践实习" <%= "实践实习".equals(tag) ? "selected" : ""%>>实践实习</option>
                            <option value="技能培训" <%= "技能培训".equals(tag) ? "selected" : ""%>>技能培训</option>
                            <option value="综合" <%= "综合".equals(tag) ? "selected" : ""%>>综合</option>
                        </select>
                        <span style="color:#8a82a6;font-size:13px">按积分类型分类</span>
                    </td></tr>
                    <tr><td><label>活动积分</label></td><td><input type="number" name="points" value="<%=points%>" min="0"> <span style="color:#8a82a6;font-size:13px">参与签到后获得的积分</span></td></tr>
                    <tr><td><label>开始时间</label></td><td><input type="datetime-local" name="startTime" value="<%=startTime%>" required></td></tr>
                    <tr><td><label>结束时间</label></td><td><input type="datetime-local" name="endTime" value="<%=endTime%>" required></td></tr>
                    <tr><td><label>报名开始</label></td><td><input type="datetime-local" name="signStart" value="<%=signStart%>" required></td></tr>
                    <tr><td><label>报名截止</label></td><td><input type="datetime-local" name="signEnd" value="<%=signEnd%>" required></td></tr>
                    <tr><td><label>人数上限</label></td><td><input type="number" name="maxNum" value="<%=maxNum%>" min="0"> <span style="color:#8a82a6;font-size:13px">0 表示不限制</span></td></tr>
                    <tr><td></td><td style="padding-top:12px"><button type="submit" class="btn btn-primary">保存</button></td></tr>
                </table>
            </form>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
