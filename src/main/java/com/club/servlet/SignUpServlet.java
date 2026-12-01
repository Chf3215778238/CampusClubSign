package com.club.servlet;

import com.club.entity.User;
import com.club.service.SignUpService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 报名控制器（实验五改造后）。
 * <p>
 * 改造前：Servlet 内直接调用 DAO，只判断“是否已报名”，活动状态、报名时间窗、
 * 名额上限全部缺失，属于纯 CRUD。
 * 改造后：规则下沉到 SignUpService，Servlet 只做三件事——取参数、调服务、回传结果消息。
 * 结果通过 session 的 signMsg / signMsgOk 回显到活动详情页。
 */
@WebServlet("/signup")
public class SignUpServlet extends HttpServlet {

    private final SignUpService signUpService = new SignUpService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");

        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect("jsp/login.jsp");
            return;
        }

        String activityIdText = request.getParameter("activityId");
        int activityId;
        try {
            activityId = Integer.parseInt(activityIdText);
        } catch (NumberFormatException e) {
            session.setAttribute("signMsg", "活动参数不合法");
            session.setAttribute("signMsgOk", Boolean.FALSE);
            response.sendRedirect(request.getContextPath() + "/jsp/activityList.jsp");
            return;
        }

        String action = request.getParameter("action");
        SignUpService.Result result = "cancel".equals(action)
                ? signUpService.cancel(activityId, loginUser.getId())
                : signUpService.signUp(activityId, loginUser.getId());

        session.setAttribute("signMsg", result.message);
        session.setAttribute("signMsgOk", result.ok);
        response.sendRedirect(request.getContextPath() + "/jsp/activityDetail.jsp?id=" + activityId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
