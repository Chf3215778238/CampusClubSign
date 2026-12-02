package cn.edu.kmu.jee.lab3.web;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/** 注销：让当前会话立即失效，再重定向到登录页 */
@WebServlet(name = "logout", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            log("用户注销：" + session.getAttribute("loginUser") + "，sessionId=" + session.getId());
            // invalidate 会清空所有属性并解绑监听器，比 removeAttribute 更彻底
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?msg=logout");
    }
}
