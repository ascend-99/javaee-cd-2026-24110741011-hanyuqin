package com.zhihang.grade.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

/**
 * 页面渲染完成后移除一次性提示；302 跳转时保留，供下一次 GET 显示。
 */
public class FlashFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
        // no-op
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        chain.doFilter(request, response);
        if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
            HttpServletRequest httpRequest = (HttpServletRequest) request;
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            int status = httpResponse.getStatus();
            if (status < 300 || status >= 400) {
                HttpSession session = httpRequest.getSession(false);
                if (session != null) {
                    session.removeAttribute("flashType");
                    session.removeAttribute("flashMessage");
                }
            }
        }
    }

    @Override
    public void destroy() {
        // no-op
    }
}
