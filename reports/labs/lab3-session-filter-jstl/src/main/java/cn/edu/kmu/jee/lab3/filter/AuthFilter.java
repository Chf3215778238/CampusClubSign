package cn.edu.kmu.jee.lab3.filter;

import cn.edu.kmu.jee.lab3.model.User;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录检查过滤器：
 * <p>
 * 拦截路径：/scores、/scores/*（只保护业务页面，静态资源与登录页放行）；
 * 放行规则：session 中存在 loginUser 直接放行；否则 302 到 /login，
 * 并把原始请求地址放进 target 参数，登录后跳回。
 * <p>
 * 过滤器链顺序：EncodingFilter(/*) -> AuthFilter(/scores/*) -> Servlet。
 * 编码过滤器必须排在前面，否则登录页 POST 的中文用户名会乱码。
 */
@WebFilter(filterName = "authFilter", urlPatterns = {"/scores", "/scores/*"})
public class AuthFilter implements Filter {

    /** 白名单：即使命中拦截路径也直接放行（本实验暂未使用，保留扩展点） */
    private final Set<String> whiteList = new HashSet<>(Arrays.asList("/scores/public"));

    @Override
    public void init(FilterConfig config) throws ServletException {
        System.out.println("[FILTER] AuthFilter 初始化，保护路径=/scores,/scores/*");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (whiteList.contains(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("loginUser");
        if (user != null) {
            // 已登录：放行，并把当前用户放到 request 域供页面显示
            req.setAttribute("currentUser", user);
            chain.doFilter(request, response);
            return;
        }

        // 未登录：AJAX 请求返回 401，普通请求跳登录页
        String requestedWith = req.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"code\":401,\"message\":\"未登录\"}");
            return;
        }

        String target = req.getRequestURI().substring(req.getContextPath().length());
        if (req.getQueryString() != null) {
            target += "?" + req.getQueryString();
        }
        System.out.println("[FILTER] 未登录访问被拦截：" + target);
        resp.sendRedirect(req.getContextPath() + "/login?target="
                + URLEncoder.encode(target, "UTF-8"));
    }

    @Override
    public void destroy() {
        System.out.println("[FILTER] AuthFilter 销毁");
    }
}
