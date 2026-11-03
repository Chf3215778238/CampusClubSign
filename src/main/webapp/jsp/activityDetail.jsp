<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%@ page import="com.club.entity.Activity" %>
<%@ page import="com.club.entity.Club" %>
<%@ page import="com.club.dao.ActivityDao" %>
<%@ page import="com.club.dao.ClubDao" %>
<%@ page import="com.club.dao.SignUpDao" %>
<%@ page import="com.club.dao.SignInDao" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%
    User loginUser = (User) session.getAttribute("loginUser");
    if(loginUser == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
    int id = Integer.parseInt(request.getParameter("id"));
    ActivityDao actDao = new ActivityDao();
    ClubDao clubDao = new ClubDao();
    SignUpDao signUpDao = new SignUpDao();
    SignInDao signInDao = new SignInDao();
    Activity act = actDao.findById(id);
    if(act == null){
        response.sendRedirect(ctx + "/jsp/activityList.jsp");
        return;
    }
    Club club = clubDao.findById(act.getClubId());
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    boolean signedUp = signUpDao.isSignedUp(id, loginUser.getId());
    boolean signedIn = signInDao.isSignedIn(id, loginUser.getId());
    int signUpCount = signUpDao.countByActivity(id);
    int signInCount = signInDao.countByActivity(id);
    // 读取签到提示（Servlet 写入的 session）
    Object signMsgObj = session.getAttribute("signMsg");
    String signMsg = signMsgObj == null ? null : signMsgObj.toString();
    session.removeAttribute("signMsg");
    // 签到时间判断：当前是否在活动时间范围内
    Date now = new Date();
    boolean canSignInNow = "normal".equals(act.getStatus())
            && act.getStartTime() != null && act.getEndTime() != null
            && now.after(act.getStartTime()) && now.before(act.getEndTime());
    String statusText, statusCls;
    if("normal".equals(act.getStatus())) { statusText = "进行中"; statusCls = "tag-normal"; }
    else if("end".equals(act.getStatus())) { statusText = "已结束"; statusCls = "tag-end"; }
    else { statusText = "已取消"; statusCls = "tag-cancel"; }
    String tagTxt = act.getTag() == null ? "综合" : act.getTag();
    String tagCls;
    if("思想成长".equals(tagTxt)) tagCls = "#eef1ff;color:#3b5bfe";
    else if("文体活动".equals(tagTxt)) tagCls = "#fff0e8;color:#ff7a45";
    else if("创新创业".equals(tagTxt)) tagCls = "#e8f7ff;color:#0b7fd0";
    else if("志愿公益".equals(tagTxt)) tagCls = "#e6f7f0;color:#0e9c76";
    else if("实践实习".equals(tagTxt)) tagCls = "#ffeef7;color:#d6336c";
    else if("技能培训".equals(tagTxt)) tagCls = "#fffbe6;color:#d4a017";
    else tagCls = "#f3efff;color:#7c5cff";
    String roleText;
    if("superAdmin".equals(loginUser.getRole())) roleText = "超级管理员";
    else if("clubAdmin".equals(loginUser.getRole())) roleText = "社团管理员";
    else roleText = "学生";
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%=act.getTitle()%></title>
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
            <h2><%=act.getTitle()%></h2>
            <div class="crumb"><a href="<%=ctx%>/jsp/activityList.jsp">← 返回活动列表</a></div>
        </div>

        <div class="card">
            <h3><span class="tag <%=statusCls%>"><%=statusText%></span> 活动详情</h3>
            <div class="detail-box">
                <div class="row"><div class="key">所属社团</div><div class="val"><%=club != null ? club.getClubName() : "未知"%></div></div>
                <div class="row"><div class="key">活动标签</div><div class="val"><span class="tag" style="background:<%=tagCls%>"><%=tagTxt%></span></div></div>
                <div class="row"><div class="key">活动积分</div><div class="val"><span class="tag tag-normal">＋<%=act.getPoints() == null ? 0 : act.getPoints()%> 积分</span></div></div>
                <div class="row"><div class="key">活动时间</div><div class="val"><%=sdf.format(act.getStartTime())%> ~ <%=sdf.format(act.getEndTime())%></div></div>
                <div class="row"><div class="key">报名时间</div><div class="val"><%=sdf.format(act.getSignStart())%> ~ <%=sdf.format(act.getSignEnd())%></div></div>
                <div class="row"><div class="key">报名人数</div><div class="val"><%=signUpCount%> 人报名 · <%=signInCount%> 人已签到</div></div>
                <div class="row"><div class="key">活动详情</div><div class="val"><%=act.getContent()%></div></div>
            </div>
        </div>

        <div class="card">
            <h3>报名与签到</h3>
            <%
                if(signMsg != null){
            %>
                <div class="msg" style="margin-bottom:12px"><%=signMsg%></div>
            <%
                }
            %>
            <div class="detail-box" style="margin-bottom:14px">
                <div class="row"><div class="key">签到时间范围</div><div class="val"><%=sdf.format(act.getStartTime())%> ~ <%=sdf.format(act.getEndTime())%></div></div>
            </div>
            <%
                if("normal".equals(act.getStatus())){
                    if(signedUp){
            %>
                <div class="status-panel status-ok">
                    <span>你已成功报名本活动</span>
                    <a class="btn btn-danger" href="<%=ctx%>/signup?action=cancel&activityId=<%=act.getId()%>">取消报名</a>
                    <%
                        if(signedIn){
                    %>
                    <span class="tag tag-normal">已完成签到</span>
                    <%
                        } else {
                            if(canSignInNow){
                    %>
                    <a class="btn btn-green" href="<%=ctx%>/signin?activityId=<%=act.getId()%>">点此签到</a>
                    <%
                            } else {
                    %>
                    <span class="tag tag-end" style="background:#eef0f5;color:#6b7280">未到签到时间或已过签到时间</span>
                    <%
                            }
                        }
                    %>
                </div>
            <%
                    } else {
            %>
                <div class="status-panel">
                    <span>还未报名本活动</span>
                    <a class="btn btn-primary" href="<%=ctx%>/signup?action=do&activityId=<%=act.getId()%>">我要报名</a>
                </div>
            <%
                    }
                } else {
            %>
                <div class="status-panel">
                    <span>本活动已结束，无法报名 / 签到</span>
                </div>
            <%
                }
            %>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
