package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/forgot")
public class ForgotPasswordServlet extends HttpServlet {
    private UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");

        String username = request.getParameter("username");
        String phone = request.getParameter("phone");
        String newPassword = request.getParameter("newPassword");
        String confirm = request.getParameter("confirm");

        String msg = null;

        if (username == null || username.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()) {
            msg = "账号、手机号、新密码不能为空";
        } else if (!newPassword.equals(confirm)) {
            msg = "两次输入的密码不一致";
        } else {
            User user = userDao.findByUsername(username.trim());
            if (user == null) {
                msg = "该账号不存在";
            } else if (user.getPhone() == null || !user.getPhone().equals(phone.trim())) {
                msg = "手机号与账号不匹配，无法重置";
            } else {
                boolean ok = userDao.resetPassword(username.trim(), newPassword);
                if (ok) {
                    request.setAttribute("msg", "密码已重置，请用新密码登录");
                    request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
                    return;
                } else {
                    msg = "重置失败，请重试";
                }
            }
        }
        request.setAttribute("msg", msg);
        request.getRequestDispatcher("/jsp/forgot.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/jsp/forgot.jsp");
    }
}
