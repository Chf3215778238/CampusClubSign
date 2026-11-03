package com.club.servlet;

import com.club.dao.UserDao;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");
        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        String ctx = request.getContextPath();
        if (loginUser == null) {
            response.sendRedirect(ctx + "/jsp/login.jsp");
            return;
        }

        String realName = request.getParameter("realName");
        String phone = request.getParameter("phone");

        String msg = null;
        if (realName == null || realName.trim().isEmpty()) {
            msg = "姓名不能为空";
        } else if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("1\\d{10}")) {
            msg = "手机号格式不正确";
        }

        if (msg != null) {
            request.setAttribute("msg", msg);
            request.getRequestDispatcher("/jsp/editProfile.jsp").forward(request, response);
            return;
        }

        boolean ok = userDao.updateInfo(loginUser.getId(), realName.trim(),
                phone == null ? null : phone.trim());
        if (ok) {
            // 同步更新 session 里的用户信息
            loginUser.setRealName(realName.trim());
            loginUser.setPhone(phone == null ? null : phone.trim());
            session.setAttribute("loginUser", loginUser);
            request.setAttribute("msg", "保存成功");
        } else {
            request.setAttribute("msg", "保存失败，请重试");
        }
        request.getRequestDispatcher("/jsp/editProfile.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/jsp/editProfile.jsp");
    }
}
