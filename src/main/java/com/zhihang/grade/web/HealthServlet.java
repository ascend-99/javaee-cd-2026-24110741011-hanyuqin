package com.zhihang.grade.web;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;

/**
 * 部署后健康检查：GET /health
 */
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().println("OK");
        response.getWriter().println("app=zhihang-grade-manager");
        response.getWriter().println("time=" + LocalDateTime.now());
        response.getWriter().println("java=" + System.getProperty("java.version"));
    }
}
