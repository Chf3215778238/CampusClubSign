package com.club.servlet;

import com.club.dao.SignUpDao;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/signup")
public class SignUpServlet extends HttpServlet {
    private SignUpDao signUpDao = new SignUpDao();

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

        String action = request.getParameter("action");
        int activityId = Integer.parseInt(request.getParameter("activityId"));
        int userId = loginUser.getId();

        if ("cancel".equals(action)) {
            // 取消报名
            signUpDao.delete(activityId, userId);
        } else {
            // 报名
            if (!signUpDao.isSignedUp(activityId, userId)) {
                signUpDao.insert(activityId, userId);
            }
        }
        response.sendRedirect("jsp/activityDetail.jsp?id=" + activityId);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }
}
