package cn.edu.kmu.jee.lab3.web;

import cn.edu.kmu.jee.lab3.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.sql.SQLException;

/**
 * 新增控制器：
 * GET  /scores/add -> 展示表单
 * POST /scores/add -> 校验并插入，成功后重定向回列表（PRG 模式）。
 * <p>
 * 采用 PRG（Post-Redirect-Get）而不是直接 forward，是为了刷新页面时
 * 不会重复提交表单，这一点在实验二的功能验证中被专门验证过。
 */
@WebServlet(name = "scoreAdd", urlPatterns = {"/scores/add"})
public class ScoreAddServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/add.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // POST 中文必须在此设置，否则 getParameter 得到乱码
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String studentNo = req.getParameter("studentNo");
        String studentName = req.getParameter("studentName");
        String courseName = req.getParameter("courseName");
        String score = req.getParameter("score");

        try {
            String error = scoreService.add(studentNo, studentName, courseName, score);
            if (error != null) {
                // 校验失败：回填用户输入，避免重新填写
                req.setAttribute("errorMessage", error);
                req.setAttribute("studentNo", studentNo);
                req.setAttribute("studentName", studentName);
                req.setAttribute("courseName", courseName);
                req.setAttribute("score", score);
                req.getRequestDispatcher("/WEB-INF/views/add.jsp").forward(req, resp);
                return;
            }
            String msg = URLEncoder.encode("新增成功：" + studentName + " / " + courseName,
                    "UTF-8");
            resp.sendRedirect(req.getContextPath() + "/scores?msg=" + msg);
        } catch (SQLException e) {
            log("新增成绩失败", e);
            req.setAttribute("errorMessage", "新增失败：" + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}
