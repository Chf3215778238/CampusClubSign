package cn.edu.kmu.jee.lab3.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库工具类：集中管理驱动加载、连接获取与资源释放。
 * <p>
 * 实验二阶段先把连接参数放在 WEB-INF/classes/db.properties 中读取，
 * 目的是避免把账号密码硬编码到每一个 DAO 里；实验三会在此基础上
 * 抽取公共关闭方法，实验七再把配置外置成环境变量。
 */
public final class DbUtil {

    private static final Properties CONFIG = new Properties();
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DbUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("类路径下找不到 db.properties");
            }
            CONFIG.load(in);
            // 显式加载驱动：JDBC 4.0 之后可以省略，但显式加载能让
            // ClassNotFoundException 在启动阶段就暴露，便于排查
            Class.forName(CONFIG.getProperty("jdbc.driver"));
            url = CONFIG.getProperty("jdbc.url");
            username = CONFIG.getProperty("jdbc.username");
            password = CONFIG.getProperty("jdbc.password");
        } catch (IOException | ClassNotFoundException e) {
            // 静态块抛出的异常会被包装成 ExceptionInInitializerError，
            // 这里转成 IllegalStateException 并保留原始信息，方便定位
            throw new IllegalStateException("数据库初始化失败：" + e.getMessage(), e);
        }
    }

    private DbUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * 统一关闭顺序：ResultSet -> Statement -> Connection。
     * 三个参数都允许为 null，且每个 close 独立 try/catch，
     * 避免前一个异常导致后面的资源没有释放。
     */
    public static void close(ResultSet rs, Statement st, Connection conn) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
                // 关闭失败不影响主流程，记录到 stderr 便于排查
                System.err.println("关闭 ResultSet 失败：" + ignored.getMessage());
            }
        }
        if (st != null) {
            try {
                st.close();
            } catch (SQLException ignored) {
                System.err.println("关闭 Statement 失败：" + ignored.getMessage());
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
                System.err.println("关闭 Connection 失败：" + ignored.getMessage());
            }
        }
    }
}
