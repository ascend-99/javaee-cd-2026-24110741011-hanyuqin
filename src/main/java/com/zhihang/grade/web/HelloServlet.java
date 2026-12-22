package com.zhihang.grade.web;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 实验一：Servlet 生命周期与请求响应示例。
 * 映射：/hello（web.xml 中配置）。
 */
public class HelloServlet extends HttpServlet {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void init() {
        log("HelloServlet init: servlet 初始化，只执行一次");
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        log("HelloServlet service: " + request.getMethod() + " " + request.getRequestURI());
        super.service(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        String name = request.getParameter("name");
        if (name == null || name.trim().isEmpty()) {
            name = "同学";
        }
        String now = LocalDateTime.now().format(TIME_FORMAT);
        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang='zh-CN'><head><meta charset='UTF-8'>");
        out.println("<title>JavaEE8 HelloServlet</title>");
        out.println("<style>body{font-family:'Microsoft YaHei',sans-serif;background:#0f172a;color:#e2e8f0;"
                + "display:flex;align-items:center;justify-content:center;height:100vh;margin:0}"
                + ".box{padding:36px 48px;border:1px solid #334155;border-radius:18px;background:#111c36;"
                + "box-shadow:0 24px 60px rgba(0,0,0,.3)}h1{color:#f5c66e;margin:0 0 12px}"
                + "p{margin:6px 0;color:#9fb0c9}strong{color:#fff}</style></head><body>");
        out.println("<div class='box'><h1>Hello, " + escape(name) + "!</h1>");
        out.println("<p>当前服务器时间：<strong>" + now + "</strong></p>");
        out.println("<p>技术栈：JavaEE8 / javax.servlet / Tomcat9</p>");
        out.println("<p>请求路径：" + escape(request.getRequestURI()) + "</p></div>");
        out.println("</body></html>");
    }

    @Override
    public void destroy() {
        log("HelloServlet destroy: servlet 销毁");
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
