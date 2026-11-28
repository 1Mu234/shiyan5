package org.example.common;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 全站 UTF-8 编码过滤器
 * 覆盖 REQUEST / FORWARD / ERROR / INCLUDE 四种分发类型
 * 确保无论正常请求还是错误页，都统一使用 UTF-8 输出
 *
 * JavaEE8 / javax.servlet.* / Tomcat9 完美兼容
 * 注意：绝对不能用 jakarta.servlet.*
 */
@WebFilter(
    filterName = "EncodingFilter",
    urlPatterns = {"/*"},
    dispatcherTypes = {DispatcherType.REQUEST, DispatcherType.FORWARD,
                       DispatcherType.ERROR,  DispatcherType.INCLUDE}
)
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        String configEncoding = filterConfig.getInitParameter("encoding");
        if (configEncoding != null && !configEncoding.isEmpty()) {
            this.encoding = configEncoding;
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        // 设置请求/响应编码
        request.setCharacterEncoding(encoding);
        response.setCharacterEncoding(encoding);
        response.setContentType("text/html;charset=" + encoding);

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // nothing
    }
}
