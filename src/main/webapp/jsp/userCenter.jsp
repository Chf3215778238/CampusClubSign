<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%@ page import="com.club.entity.SignUp" %>
<%@ page import="com.club.entity.SignIn" %>
<%@ page import="com.club.dao.SignUpDao" %>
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
    SignUpDao signUpDao = new SignUpDao();
    SignInDao signInDao = new SignInDao();
    List<SignUp> mySignUps = signUpDao.listByUser(loginUser.getId());
    List<SignIn> mySignIns = signInDao.listByUser(loginUser.getId());
    int signUpPoints = signUpDao.sumPointsByUser(loginUser.getId());
    int signInPoints = signInDao.sumPointsByUser(loginUser.getId());
    int totalPoints = signInPoints; // 积分以签到为准（真正参加活动）
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    String roleText;
    if("superAdmin".equals(loginUser.getRole())) roleText = "超级管理员";
    else if("clubAdmin".equals(loginUser.getRole())) roleText = "社团管理员";
    else roleText = "学生";
    int upCount = mySignUps == null ? 0 : mySignUps.size();
    int inCount = mySignIns == null ? 0 : mySignIns.size();
    String name = loginUser.getRealName();
    char initial = name != null && name.length() > 0 ? name.charAt(name.length()-1) : '我';
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>个人中心</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
    <style>
      .profile-hero{display:flex;align-items:center;gap:20px;padding:26px 24px;border-radius:20px;color:#fff;background:linear-gradient(135deg,#7c5cff,#a06bff 55%,#ff6fa5);box-shadow:0 10px 30px rgba(124,92,255,.3)}
      .profile-hero .avatar{width:72px;height:72px;border-radius:50%;background:rgba(255,255,255,.25);display:flex;align-items:center;justify-content:center;font-size:34px;font-weight:700;border:3px solid rgba(255,255,255,.6);flex:none}
      .profile-hero .p-name{font-size:22px;font-weight:700}
      .profile-hero .p-meta{font-size:13px;opacity:.9;margin-top:6px;display:flex;gap:10px;flex-wrap:wrap}
      .profile-hero .p-edit{margin-left:auto;background:rgba(255,255,255,.22);border:1px solid rgba(255,255,255,.5);color:#fff;border-radius:99px;padding:7px 18px;font-size:13.5px;text-decoration:none;transition:.2s}
      .profile-hero .p-edit:hover{background:rgba(255,255,255,.35)}
      .stat-cards{display:grid;grid-template-columns:1fr;gap:16px;margin-bottom:22px}
      .stat-card{display:flex;align-items:center;gap:16px;background:#fff;border:1px solid #efe9fb;border-radius:16px;padding:18px 22px;box-shadow:0 6px 18px rgba(90,60,200,.06);transition:.2s;cursor:pointer;text-decoration:none}
      .stat-card:hover{transform:translateY(-2px);box-shadow:0 10px 26px rgba(124,92,255,.16)}
      .stat-card .s-ic{width:46px;height:46px;border-radius:14px;display:flex;align-items:center;justify-content:center;font-size:20px;color:#fff;flex:none}
      .stat-card .s-num{font-size:26px;font-weight:700;line-height:1.2}
      .stat-card .s-lab{font-size:13px;color:#8a82a6}
      .stat-card .s-go{margin-left:auto;color:#c9c0e8;font-size:20px}
      @media (min-width:640px){ .stat-cards{grid-template-columns:repeat(3,1fr)} }
      .tag-points{display:inline-block;border-radius:99px;padding:3px 12px;font-size:12.5px;font-weight:600;white-space:nowrap}
      .detail-panel{display:none}
      .detail-panel.active{display:block}
    </style>
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <span class="role-tag"><%=roleText%></span>
            <a href="<%=ctx%>/jsp/index.jsp">首页</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>个人中心</h2>
            <div class="crumb"><a href="<%=ctx%>/jsp/index.jsp">← 返回首页</a></div>
        </div>

        <!-- 账号信息（美化卡片 + 可编辑） -->
        <div class="profile-hero">
            <div class="avatar"><%=initial%></div>
            <div>
                <div class="p-name"><%=loginUser.getRealName()%></div>
                <div class="p-meta">
                    <span>账号：<%=loginUser.getUsername()%></span>
                    <span>·</span>
                    <span><%=roleText%></span>
                    <span>·</span>
                    <span>手机：<%=loginUser.getPhone() == null ? "未填写" : loginUser.getPhone()%></span>
                </div>
            </div>
            <a class="p-edit" href="<%=ctx%>/jsp/editProfile.jsp">编辑资料</a>
        </div>

        <!-- 统计卡片（点击切换明细） -->
        <div class="stat-cards">
            <a class="stat-card" href="javascript:void(0)" onclick="showPanel('points')">
                <div class="s-ic" style="background:linear-gradient(135deg,#7c5cff,#a06bff)">积</div>
                <div>
                    <div class="s-num" style="color:#5b3cf0"><%=totalPoints%></div>
                    <div class="s-lab">累计积分</div>
                </div>
                <div class="s-go">›</div>
            </a>
            <a class="stat-card" href="javascript:void(0)" onclick="showPanel('signin')">
                <div class="s-ic" style="background:linear-gradient(135deg,#2ec9a5,#45e0b5)">签</div>
                <div>
                    <div class="s-num" style="color:#0e9c76"><%=inCount%></div>
                    <div class="s-lab">已签到活动</div>
                </div>
                <div class="s-go">›</div>
            </a>
            <a class="stat-card" href="javascript:void(0)" onclick="showPanel('signup')">
                <div class="s-ic" style="background:linear-gradient(135deg,#ff6fa5,#ff8fb5)">报</div>
                <div>
                    <div class="s-num" style="color:#ff6fa5"><%=upCount%></div>
                    <div class="s-lab">已报名活动</div>
                </div>
                <div class="s-go">›</div>
            </a>
        </div>

        <!-- 积分明细 -->
        <div class="card detail-panel" id="panel-points">
            <h3>积分明细</h3>
            <div class="table-wrap" style="border:none;padding:0;box-shadow:none">
            <table>
                <thead><tr><th>序号</th><th>活动</th><th>积分类型</th><th>获得积分</th><th>签到时间</th></tr></thead>
                <tbody>
            <%
                if(inCount > 0){
                    int no = 1;
                    for(SignIn si : mySignIns){
                        String typeTxt = ""; String tCls = "#f3efff;color:#7c5cff";
                        try {
                            com.club.dao.ActivityDao ad = new com.club.dao.ActivityDao();
                            com.club.entity.Activity a = ad.findById(si.getActivityId());
                            if(a != null && a.getTag() != null){
                                typeTxt = a.getTag();
                                if("思想成长".equals(typeTxt)) tCls = "#eef1ff;color:#3b5bfe";
                                else if("文体活动".equals(typeTxt)) tCls = "#fff0e8;color:#ff7a45";
                                else if("创新创业".equals(typeTxt)) tCls = "#e8f7ff;color:#0b7fd0";
                                else if("志愿公益".equals(typeTxt)) tCls = "#e6f7f0;color:#0e9c76";
                                else if("实践实习".equals(typeTxt)) tCls = "#ffeef7;color:#d6336c";
                                else if("技能培训".equals(typeTxt)) tCls = "#fffbe6;color:#d4a017";
                            }
                        } catch(Exception e){}
            %>
                    <tr>
                        <td><span class="tag tag-id"><%=no++%></span></td>
                        <td><a href="<%=ctx%>/jsp/activityDetail.jsp?id=<%=si.getActivityId()%>"><%=si.getActivityTitle()%></a></td>
                        <td><span class="tag-points" style="background:<%=tCls%>"><%=typeTxt.isEmpty() ? "活动" : typeTxt%></span></td>
                        <td><span class="tag tag-normal">＋<%=si.getPoints() == null ? 0 : si.getPoints()%></span></td>
                        <td><%=sdf.format(si.getSignInTime())%></td>
                    </tr>
            <%
                    }
                } else {
            %>
                    <tr><td colspan="5" class="empty">还没有获得积分，快去报名签到吧</td></tr>
            <%
                }
            %>
                </tbody>
            </table>
            </div>
        </div>

        <!-- 我的签到 -->
        <div class="card detail-panel" id="panel-signin">
            <h3>我的签到</h3>
            <div class="table-wrap" style="border:none;padding:0;box-shadow:none">
            <table>
                <thead><tr><th>序号</th><th>活动</th><th>积分类型</th><th>获得积分</th><th>签到时间</th></tr></thead>
                <tbody>
            <%
                if(inCount > 0){
                    int no = 1;
                    for(SignIn si : mySignIns){
                        String typeTxt = ""; String tCls = "#f3efff;color:#7c5cff";
                        try {
                            com.club.dao.ActivityDao ad = new com.club.dao.ActivityDao();
                            com.club.entity.Activity a = ad.findById(si.getActivityId());
                            if(a != null && a.getTag() != null){
                                typeTxt = a.getTag();
                                if("思想成长".equals(typeTxt)) tCls = "#eef1ff;color:#3b5bfe";
                                else if("文体活动".equals(typeTxt)) tCls = "#fff0e8;color:#ff7a45";
                                else if("创新创业".equals(typeTxt)) tCls = "#e8f7ff;color:#0b7fd0";
                                else if("志愿公益".equals(typeTxt)) tCls = "#e6f7f0;color:#0e9c76";
                                else if("实践实习".equals(typeTxt)) tCls = "#ffeef7;color:#d6336c";
                                else if("技能培训".equals(typeTxt)) tCls = "#fffbe6;color:#d4a017";
                            }
                        } catch(Exception e){}
            %>
                    <tr>
                        <td><span class="tag tag-id"><%=no++%></span></td>
                        <td><a href="<%=ctx%>/jsp/activityDetail.jsp?id=<%=si.getActivityId()%>"><%=si.getActivityTitle()%></a></td>
                        <td><span class="tag-points" style="background:<%=tCls%>"><%=typeTxt.isEmpty() ? "活动" : typeTxt%></span></td>
                        <td><span class="tag tag-normal">＋<%=si.getPoints() == null ? 0 : si.getPoints()%></span></td>
                        <td><%=sdf.format(si.getSignInTime())%></td>
                    </tr>
            <%
                    }
                } else {
            %>
                    <tr><td colspan="5" class="empty">你还没有签到记录</td></tr>
            <%
                }
            %>
                </tbody>
            </table>
            </div>
        </div>

        <!-- 我的报名 -->
        <div class="card detail-panel" id="panel-signup">
            <h3>我的报名</h3>
            <div class="table-wrap" style="border:none;padding:0;box-shadow:none">
            <table>
                <thead><tr><th>序号</th><th>活动</th><th>积分类型</th><th>报名时间</th></tr></thead>
                <tbody>
            <%
                if(upCount > 0){
                    int no = 1;
                    for(SignUp su : mySignUps){
                        String typeTxt = ""; String tCls = "#f3efff;color:#7c5cff";
                        try {
                            com.club.dao.ActivityDao ad = new com.club.dao.ActivityDao();
                            com.club.entity.Activity a = ad.findById(su.getActivityId());
                            if(a != null && a.getTag() != null){
                                typeTxt = a.getTag();
                                if("思想成长".equals(typeTxt)) tCls = "#eef1ff;color:#3b5bfe";
                                else if("文体活动".equals(typeTxt)) tCls = "#fff0e8;color:#ff7a45";
                                else if("创新创业".equals(typeTxt)) tCls = "#e8f7ff;color:#0b7fd0";
                                else if("志愿公益".equals(typeTxt)) tCls = "#e6f7f0;color:#0e9c76";
                                else if("实践实习".equals(typeTxt)) tCls = "#ffeef7;color:#d6336c";
                                else if("技能培训".equals(typeTxt)) tCls = "#fffbe6;color:#d4a017";
                            }
                        } catch(Exception e){}
            %>
                    <tr>
                        <td><span class="tag tag-id"><%=no++%></span></td>
                        <td><a href="<%=ctx%>/jsp/activityDetail.jsp?id=<%=su.getActivityId()%>"><%=su.getActivityTitle()%></a></td>
                        <td><span class="tag-points" style="background:<%=tCls%>"><%=typeTxt.isEmpty() ? "活动" : typeTxt%></span></td>
                        <td><%=sdf.format(su.getSignTime())%></td>
                    </tr>
            <%
                    }
                } else {
            %>
                    <tr><td colspan="4" class="empty">你还没有报名任何活动</td></tr>
            <%
                }
            %>
                </tbody>
            </table>
            </div>
        </div>

        <footer>校园社团活动报名与签到系统</footer>
    </div>
    <script>
        function showPanel(name){
            var panels = document.querySelectorAll('.detail-panel');
            for(var i=0;i<panels.length;i++){ panels[i].classList.remove('active'); }
            var target = document.getElementById('panel-' + name);
            if(target){ target.classList.add('active'); target.scrollIntoView({behavior:'smooth', block:'start'}); }
        }
    </script>
</body>
</html>
