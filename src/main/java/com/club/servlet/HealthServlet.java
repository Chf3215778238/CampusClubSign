package com.club.servlet;

import com.club.entity.User;
import com.club.service.SignUpService;
import com.club.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 健康检查端点（实验七部署加固新增）：/health
 * 返回 JSON，数据库不通时 HTTP 503，便于部署脚本与监控一键探活。
 */
@WebServlet("/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        String db = DBUtil.databaseVersion();
        boolean up = !db.startsWith("DOWN");
        response.setStatus(up ? 200 : 503);
        try (PrintWriter out = response.getWriter()) {
            out.print("{\"status\":\"" + (up ? "UP" : "DOWN") + "\","
                    + "\"app\":\"campus-club\","
                    + "\"javaVersion\":\"" + System.getProperty("java.version") + "\","
                    + "\"servletApi\":\"" + getServletContext().getMajorVersion() + "."
                    + getServletContext().getMinorVersion() + "\","
                    + "\"database\":\"" + db + "\","
                    + "\"time\":\"" + LocalDateTime.now()
                    .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\"}");
        }
    }
}
