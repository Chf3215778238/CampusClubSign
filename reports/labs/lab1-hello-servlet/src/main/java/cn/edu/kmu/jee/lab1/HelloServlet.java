package cn.edu.kmu.jee.lab1;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 实验一：HelloServlet
 * <p>
 * 1. 用 @WebServlet 注解完成 /hello 映射，避免额外维护 web.xml；
 * 2. 重写 init / service / destroy，在容器日志中打印时间戳与实例计数，
 *    用来观察 Servlet 的生命周期（单实例、多线程）；
 * 3. doGet 读取可选参数 name，输出服务器时间与自定义信息；
 * 4. 统一设置 UTF-8 请求/响应编码，避免中文乱码。
 */
@WebServlet(name = "hello", urlPatterns = {"/hello"}, loadOnStartup = 1)
public class HelloServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** 统计 init 次数，正常情况下应始终为 1，用于证明容器只创建单个实例 */
    private static final AtomicInteger INIT_COUNT = new AtomicInteger(0);
    /** 统计被服务的请求数，用于证明多线程复用同一实例 */
    private static final AtomicInteger REQUEST_COUNT = new AtomicInteger(0);

    private String initTime;

    private static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
    }

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        initTime = now();
        int n = INIT_COUNT.incrementAndGet();
        log("[LIFECYCLE] init() 被执行，第 " + n + " 次，实例 hash=" + this.hashCode()
                + "，时间=" + initTime + "，loadOnStartup=" + config.getInitParameter("debug"));
    }

    @Override
    public void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // service 是请求的总入口，容器在此按 HTTP 方法分派到 doGet/doPost
        log("[LIFECYCLE] service() 收到请求：" + req.getMethod() + " "
                + req.getRequestURI() + "，来自 " + req.getRemoteAddr());
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // 顺序很重要：先设请求编码，必须在读取任何参数之前
        req.setCharacterEncoding("UTF-8");
        // 再设响应类型与字符集，必须在 getWriter() 之前
        resp.setContentType("text/html;charset=UTF-8");

        String name = req.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "访客";
        }
        // 转义，避免把用户输入直接拼进 HTML
        name = escapeHtml(name);
        int seq = REQUEST_COUNT.incrementAndGet();

        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"zh-CN\"><head><meta charset=\"UTF-8\">");
            out.println("<title>实验一 HelloServlet</title>");
            out.println("<style>body{font-family:'Microsoft YaHei',sans-serif;margin:40px;background:#f7f9fb;}"
                    + "h1{color:#1a5fb4;}table{border-collapse:collapse;margin-top:16px;}"
                    + "td,th{border:1px solid #c9d6e4;padding:8px 14px;}th{background:#eaf2fb;text-align:left;}"
                    + ".tip{background:#fff8e1;border-left:4px solid #f5b301;padding:10px 14px;margin:18px 0;}</style>");
            out.println("</head><body>");
            out.println("<h1>Java EE 8 + Tomcat 9 环境验证页面</h1>");
            out.println("<table>");
            out.println("<tr><th>访问者</th><td>" + name + "</td></tr>");
            out.println("<tr><th>服务器当前时间</th><td>" + now() + "</td></tr>");
            out.println("<tr><th>Servlet 初始化时间</th><td>" + initTime + "</td></tr>");
            out.println("<tr><th>本实例累计服务次数</th><td>" + seq + "</td></tr>");
            out.println("<tr><th>实例 hash</th><td>" + this.hashCode() + "</td></tr>");
            out.println("<tr><th>Servlet 信息</th><td>" + getServletInfo() + "</td></tr>");
            out.println("<tr><th>上下文路径</th><td>" + req.getContextPath() + "</td></tr>");
            out.println("</table>");
            out.println("<div class=\"tip\">本页面由 javax.servlet（Java EE 8）提供，"
                    + "运行在 Tomcat 9 上，未使用 jakarta.* 包，也未使用 Tomcat 10+。</div>");
            out.println("<p>自定义信息：实验一环境搭建验证通过，Servlet 请求-响应链路正常。</p>");
            out.println("</body></html>");
        }
    }

    @Override
    public void destroy() {
        log("[LIFECYCLE] destroy() 被执行，容器准备销毁实例，hash=" + this.hashCode()
                + "，累计服务 " + REQUEST_COUNT.get() + " 次，时间=" + now());
    }

    @Override
    public String getServletInfo() {
        return "HelloServlet 1.0 (Java EE 8 / javax.servlet-api 4.0.1 / Tomcat 9)";
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
