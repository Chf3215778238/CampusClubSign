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
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    ActivityDao actDao = new ActivityDao();
    ClubDao clubDao = new ClubDao();
    String keyword = request.getParameter("keyword");
    List<Activity> list = actDao.listAll(keyword);
    String roleText;
    if("superAdmin".equals(loginUser.getRole())) roleText = "超级管理员";
    else if("clubAdmin".equals(loginUser.getRole())) roleText = "社团管理员";
    else roleText = "学生";
    String kVal = keyword == null ? "" : keyword;
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>活动列表</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <span class="role-tag"><%=roleText%></span>
            <a href="<%=ctx%>/jsp/userCenter.jsp">个人中心</a>
            <a href="<%=ctx%>/jsp/index.jsp">首页</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>活动列表</h2>
            <div class="crumb">共 <%=list == null ? 0 : list.size()%> 场活动</div>
        </div>
        <div class="card" style="padding:14px 18px;display:flex;align-items:center;gap:12px;flex-wrap:wrap">
            <form action="<%=ctx%>/jsp/activityList.jsp" method="get" style="display:flex;gap:10px;flex:1;min-width:240px">
                <input type="text" name="keyword" value="<%=kVal%>" placeholder="搜索活动名称或标签，如：音乐、讲座" style="flex:1">
                <button type="submit" class="btn btn-primary">搜索</button>
            </form>
            <%
                if(keyword != null && !keyword.trim().isEmpty()){
            %>
            <a class="btn btn-ghost" href="<%=ctx%>/jsp/activityList.jsp">清除</a>
            <%
                }
            %>
        </div>
        <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>活动名称</th>
                <th>标签</th>
                <th>积分</th>
                <th>所属社团</th>
                <th>开始时间</th>
                <th>状态</th>
                <th>操作</th>
            </tr>
            </thead>
            <tbody>
        <%
            if(list != null && !list.isEmpty()){
                for(Activity act : list){
                    Club club = clubDao.findById(act.getClubId());
                    String clubName = (club != null) ? club.getClubName() : "未知";
                    String statusText, statusCls;
                    if("normal".equals(act.getStatus())) { statusText = "进行中"; statusCls = "tag-normal"; }
                    else if("end".equals(act.getStatus())) { statusText = "已结束"; statusCls = "tag-end"; }
                    else { statusText = "已取消"; statusCls = "tag-cancel"; }
                    String t = act.getTag() == null ? "综合" : act.getTag();
                    String tagCls;
                    if("思想成长".equals(t)) tagCls = "#eef1ff;color:#3b5bfe";
                    else if("文体活动".equals(t)) tagCls = "#fff0e8;color:#ff7a45";
                    else if("创新创业".equals(t)) tagCls = "#e8f7ff;color:#0b7fd0";
                    else if("志愿公益".equals(t)) tagCls = "#e6f7f0;color:#0e9c76";
                    else if("实践实习".equals(t)) tagCls = "#ffeef7;color:#d6336c";
                    else if("技能培训".equals(t)) tagCls = "#fffbe6;color:#d4a017";
                    else tagCls = "#f3efff;color:#7c5cff";
        %>
            <tr>
                <td><span class="tag tag-id"><%=act.getId()%></span></td>
                <td><a href="<%=ctx%>/jsp/activityDetail.jsp?id=<%=act.getId()%>"><%=act.getTitle()%></a></td>
                <td><span class="tag" style="background:<%=tagCls%>"><%=t%></span></td>
                <td><span class="tag tag-normal">＋<%=act.getPoints() == null ? 0 : act.getPoints()%> 积分</span></td>
                <td><%=clubName%></td>
                <td><%=sdf.format(act.getStartTime())%></td>
                <td><span class="tag <%=statusCls%>"><%=statusText%></span></td>
                <td><a class="op op-edit" href="<%=ctx%>/jsp/activityDetail.jsp?id=<%=act.getId()%>">查看 / 报名</a></td>
            </tr>
        <%
                }
            } else {
        %>
            <tr><td colspan="8" class="empty">暂无活动</td></tr>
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
