<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.club.entity.User" %>
<%
    User loginUser = (User) session.getAttribute("loginUser");
    if(loginUser == null){
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
    String ctx = request.getContextPath();
    String msg = (String) request.getAttribute("msg");
    String realName = request.getParameter("realName");
    String phone = request.getParameter("phone");
    if(realName == null || realName.isEmpty()) realName = loginUser.getRealName();
    if(phone == null) phone = loginUser.getPhone();
%>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>编辑个人资料</title>
    <link rel="stylesheet" href="<%=ctx%>/static/css/style.css">
</head>
<body>
    <div class="topbar">
        <div class="brand"><div class="logo">社</div>校园社团活动系统</div>
        <div class="right">
            <span>欢迎，<%=loginUser.getRealName()%></span>
            <a href="<%=ctx%>/jsp/userCenter.jsp">个人中心</a>
            <a class="out" href="<%=ctx%>/logout">退出登录</a>
        </div>
    </div>
    <div class="page">
        <div class="page-title">
            <h2>编辑个人资料</h2>
            <div class="crumb"><a href="<%=ctx%>/jsp/userCenter.jsp">← 返回个人中心</a></div>
        </div>
        <div class="card">
            <h3>修改姓名与联系方式</h3>
            <%
                if(msg != null){
            %>
            <div class="msg" style="margin-bottom:14px"><%=msg%></div>
            <%
                }
            %>
            <form action="<%=ctx%>/profile" method="post">
                <table class="form-table">
                    <tr><td style="width:110px"><label>姓名</label></td><td><input type="text" name="realName" value="<%=realName%>" required></td></tr>
                    <tr><td><label>手机号</label></td><td><input type="text" name="phone" value="<%=phone == null ? "" : phone%>" placeholder="用于找回密码"></td></tr>
                    <tr><td></td><td style="padding-top:12px"><button type="submit" class="btn btn-primary">保存</button></td></tr>
                </table>
            </form>
        </div>
        <footer>校园社团活动报名与签到系统</footer>
    </div>
</body>
</html>
