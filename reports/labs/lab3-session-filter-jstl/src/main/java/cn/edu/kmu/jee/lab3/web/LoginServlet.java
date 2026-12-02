package cn.edu.kmu.jee.lab3.web;

import cn.edu.kmu.jee.lab3.model.User;
import cn.edu.kmu.jee.lab3.service.AuthService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * 登录控制器：
 * GET  /login  -> 登录页
 * POST /login  -> 校验成功写入 HttpSession，并按来源地址跳回受保护页面
 */
@WebServlet(name = "login", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        // 已登录则直接回列表，避免重复登录
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("loginUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/scores");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String target = req.getParameter("target");

        try {
            User user = authService.login(username, password);
            if (user == null) {
                req.setAttribute("errorMessage", "用户名或密码错误");
                req.setAttribute("username", username);
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                return;
            }
            // 登录成功：先取旧 session 并作废，再新建，防止会话固定攻击
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("loginUser", user);
            session.setMaxInactiveInterval(30 * 60);
            log("用户登录成功：" + user.getUsername() + "，sessionId=" + session.getId());

            // 只允许站内相对路径，阻断开放重定向
            if (target != null && target.startsWith("/") && !target.startsWith("//")) {
                resp.sendRedirect(req.getContextPath() + target);
            } else {
                resp.sendRedirect(req.getContextPath() + "/scores");
            }
        } catch (SQLException e) {
            log("登录查询失败", e);
            req.setAttribute("errorMessage", "系统繁忙，请稍后再试");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}
