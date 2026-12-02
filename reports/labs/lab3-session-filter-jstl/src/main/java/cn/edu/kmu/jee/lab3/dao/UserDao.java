package cn.edu.kmu.jee.lab3.dao;

import cn.edu.kmu.jee.lab3.model.User;
import cn.edu.kmu.jee.lab3.util.JdbcHelper;

import java.sql.SQLException;

/**
 * 用户 DAO（重构后写法）：只保留 SQL 与行映射，资源由 JdbcHelper 统一关闭。
 */
public class UserDao {

    private static final String SQL_FIND_BY_USERNAME =
            "SELECT id, username, password, real_name, role, enabled, created_at "
                    + "FROM sys_user WHERE username = ?";

    public User findByUsername(String username) throws SQLException {
        return JdbcHelper.queryOne(SQL_FIND_BY_USERNAME, rs -> {
            User u = new User();
            u.setId(rs.getLong("id"));
            u.setUsername(rs.getString("username"));
            u.setPassword(rs.getString("password"));
            u.setRealName(rs.getString("real_name"));
            u.setRole(rs.getString("role"));
            u.setEnabled(rs.getBoolean("enabled"));
            if (rs.getTimestamp("created_at") != null) {
                u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            }
            return u;
        }, username);
    }
}
