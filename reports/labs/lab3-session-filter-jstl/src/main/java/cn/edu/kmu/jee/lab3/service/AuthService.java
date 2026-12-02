package cn.edu.kmu.jee.lab3.service;

import cn.edu.kmu.jee.lab3.dao.UserDao;
import cn.edu.kmu.jee.lab3.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

/**
 * 登录业务：口令摘要校验 + 账号状态检查。
 * 数据库里存的是 SHA-256 摘要，这里用同样算法对输入口令求摘要后比对，
 * 数据库泄漏也拿不到明文口令。
 */
public class AuthService {

    private final UserDao userDao = new UserDao();

    /**
     * 校验登录，成功返回用户对象，失败返回 null。
     * 不区分“用户名不存在”和“口令错误”，避免账号枚举。
     */
    public User login(String username, String rawPassword) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || !user.isEnabled()) {
            return null;
        }
        String digest = sha256Hex(rawPassword);
        if (!digest.equalsIgnoreCase(user.getPassword())) {
            return null;
        }
        // 返回前清掉摘要，避免被带进 session 或页面
        user.setPassword(null);
        return user;
    }

    public static String sha256Hex(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 SHA-256", e);
        }
    }
}
