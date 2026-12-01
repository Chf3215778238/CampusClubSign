package com.club.util;

import com.alibaba.druid.pool.DruidDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据源工具类（实验七部署加固版本）。
 * <p>
 * 加固前：URL、账号、口令全部硬编码在本类中，换环境必须改代码再重新打包；
 * 加固后：优先读取环境变量 CAMPUS_DB_URL / CAMPUS_DB_USER / CAMPUS_DB_PASSWORD，
 * 没有环境变量时回退到类路径下的 db.properties，实现“同一份 WAR 多环境部署”。
 */
public class DBUtil {

    private static final DruidDataSource dataSource = new DruidDataSource();

    static {
        Properties props = new Properties();
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取 db.properties 失败", e);
        }

        String driver = firstNonBlank(System.getProperty("campus.db.driver"),
                System.getenv("CAMPUS_DB_DRIVER"), props.getProperty("jdbc.driver"),
                "com.mysql.cj.jdbc.Driver");
        String url = firstNonBlank(System.getProperty("campus.db.url"),
                System.getenv("CAMPUS_DB_URL"), props.getProperty("jdbc.url"),
                "jdbc:mysql://localhost:3306/campus_club?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=UTF-8");
        String user = firstNonBlank(System.getProperty("campus.db.user"),
                System.getenv("CAMPUS_DB_USER"), props.getProperty("jdbc.username"), "root");
        // 口令允许为空字符串（本地无口令实例），因此只把 null 视为“未配置”
        String password = System.getProperty("campus.db.password");
        if (password == null) {
            password = System.getenv("CAMPUS_DB_PASSWORD");
        }
        if (password == null) {
            password = props.getProperty("jdbc.password", "root");
        }

        dataSource.setDriverClassName(driver);
        dataSource.setUrl(url);
        dataSource.setUsername(user);
        dataSource.setPassword(password);
        // 连接池参数：与 Tomcat 线程数匹配，避免连接泄漏拖垮数据库
        dataSource.setInitialSize(2);
        dataSource.setMinIdle(2);
        dataSource.setMaxActive(10);
        dataSource.setMaxWait(5000);
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setTestWhileIdle(true);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void close(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (pstmt != null) pstmt.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
    }

    /** 用于健康检查页展示当前连接的数据库版本 */
    public static String databaseVersion() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT VERSION()");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : "unknown";
        } catch (SQLException e) {
            return "DOWN: " + e.getMessage();
        }
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }
}
