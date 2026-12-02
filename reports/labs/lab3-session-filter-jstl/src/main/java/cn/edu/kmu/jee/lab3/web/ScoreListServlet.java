package cn.edu.kmu.jee.lab3.web;

import cn.edu.kmu.jee.lab3.model.Score;
import cn.edu.kmu.jee.lab3.service.ScoreService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * 列表控制器：接收 /scores 请求，调用 Service 取数据，转发到 JSP 视图。
 * 控制器中不出现任何 SQL，也不做业务校验，保持“薄”。
 */
@WebServlet(name = "scoreList", urlPatterns = {"/scores"})
public class ScoreListServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ScoreService scoreService = new ScoreService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/html;charset=UTF-8");

        String keyword = req.getParameter("keyword");
        try {
            List<Score> scores = scoreService.list(keyword);
            req.setAttribute("scores", scores);
            req.setAttribute("keyword", keyword == null ? "" : keyword);
            req.setAttribute("total", scores.size());
            req.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(req, resp);
        } catch (SQLException e) {
            // 统一把底层异常转成可读的页面提示，同时打印完整栈到容器日志
            log("查询成绩失败", e);
            req.setAttribute("errorMessage", "查询成绩失败：" + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}
