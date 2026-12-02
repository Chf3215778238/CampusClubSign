package cn.edu.kmu.jee.lab3.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 统一编码过滤器：拦截所有请求，把请求与响应编码一次性设为 UTF-8。
 * <p>
 * 拦截路径 /*、放行规则为无条件放行（只改编码，不做访问控制），
 * 在过滤器链中通过 @WebFilter 的默认顺序注册，先于 AuthFilter 执行。
 */
@WebFilter(filterName = "encodingFilter", urlPatterns = {"/*"})
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig config) throws ServletException {
        String configured = config.getInitParameter("encoding");
        if (configured != null && !configured.trim().isEmpty()) {
            encoding = configured.trim();
        }
        System.out.println("[FILTER] EncodingFilter 初始化，encoding=" + encoding);
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 注意：必须在读取任何参数之前设置，否则 setCharacterEncoding 无效
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding(encoding);
        }
        response.setCharacterEncoding(encoding);
        response.setContentType("text/html;charset=" + encoding);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        System.out.println("[FILTER] EncodingFilter 销毁");
    }
}
