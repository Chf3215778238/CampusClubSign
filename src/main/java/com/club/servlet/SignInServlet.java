package com.club.servlet;

import com.club.dao.ActivityDao;
import com.club.dao.SignInDao;
import com.club.dao.SignUpDao;
import com.club.entity.Activity;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;

@WebServlet("/signin")
public class SignInServlet extends HttpServlet {
    private SignInDao signInDao = new SignInDao();
    private SignUpDao signUpDao = new SignUpDao();
    private ActivityDao actDao = new ActivityDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");

        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect("jsp/login.jsp");
            return;
        }

        int activityId = Integer.parseInt(request.getParameter("activityId"));
        int userId = loginUser.getId();
        String ctx = request.getContextPath();

        // 查询活动
        Activity act = actDao.findById(activityId);
        if (act == null) {
            response.sendRedirect(ctx + "/jsp/activityList.jsp");
            return;
        }

        // 签到时间范围判断：当前时间必须在 活动开始 ~ 活动结束 之间
        Date now = new Date();
        Date start = act.getStartTime();
        Date end = act.getEndTime();
        boolean inTime = start != null && end != null && now.after(start) && now.before(end);
        // 活动必须处于进行中
        boolean normal = "normal".equals(act.getStatus());

        if (!normal || !inTime) {
            String msg = !normal ? "该活动已结束，无法签到" : "当前不在活动签到时间范围内，无法签到";
            session.setAttribute("signMsg", msg);
            response.sendRedirect(ctx + "/jsp/activityDetail.jsp?id=" + activityId);
            return;
        }

        // 必须已报名才能签到
        if (signUpDao.isSignedUp(activityId, userId)) {
            if (!signInDao.isSignedIn(activityId, userId)) {
                signInDao.insert(activityId, userId);
            }
        }
        response.sendRedirect(ctx + "/jsp/activityDetail.jsp?id=" + activityId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
