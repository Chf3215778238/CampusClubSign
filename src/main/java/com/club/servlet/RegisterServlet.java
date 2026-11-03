package com.club.servlet;

import com.club.dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");
        String ctx = request.getContextPath();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        String realName = request.getParameter("realName");
        String phone = request.getParameter("phone");

        String msg = null;

        // 基本校验
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || realName == null || realName.trim().isEmpty()) {
            msg = "账号、密码、姓名不能为空";
        } else if (!password.equals(confirm)) {
            msg = "两次输入的密码不一致";
        } else if (userDao.findByUsername(username.trim()) != null) {
            msg = "该账号已被注册，请更换";
        } else if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("1\\d{10}")) {
            msg = "手机号格式不正确";
        }

        if (msg != null) {
            request.setAttribute("msg", msg);
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
            return;
        }

        boolean ok = userDao.register(username.trim(), password, realName.trim(),
                phone == null ? null : phone.trim());
        if (ok) {
            request.setAttribute("msg", "注册成功，请登录");
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        } else {
            request.setAttribute("msg", "注册失败，请重试");
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/jsp/register.jsp");
    }
}
