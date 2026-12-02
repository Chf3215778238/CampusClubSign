package cn.edu.kmu.jee.lab3.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 实验三重构产物：把 JDBC 的“模板代码”（取连接、建语句、绑定参数、
 * 遍历结果集、关资源）收敛到一个工具类里，DAO 只保留 SQL 与行映射。
 * <p>
 * 重构前：每个 DAO 方法都重复 20 余行 try/finally 与资源关闭代码；
 * 重构后：DAO 方法平均 3-5 行，异常统一向上抛出为 SQLException。
 */
public final class JdbcHelper {

    /** 行映射回调：把 ResultSet 的当前行转成实体 */
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private JdbcHelper() {
    }

    /** 查询列表 */
    public static <T> List<T> queryList(String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params);
            rs = ps.executeQuery();
            List<T> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapper.map(rs));
            }
            return list;
        } finally {
            DbUtil.close(rs, ps, conn);
        }
    }

    /** 查询单条，无结果返回 null */
    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        List<T> list = queryList(sql, mapper, params);
        return list.isEmpty() ? null : list.get(0);
    }

    /** 统计型查询，返回 long */
    public static long queryCount(String sql, Object... params) throws SQLException {
        Long value = queryOne(sql, rs -> rs.getLong(1), params);
        return value == null ? 0L : value;
    }

    /** 增删改，返回影响行数 */
    public static int update(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params);
            return ps.executeUpdate();
        } finally {
            DbUtil.close(null, ps, conn);
        }
    }

    /** 插入并返回自增主键 */
    public static long insert(String sql, Object... params) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bind(ps, params);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("插入失败，影响行数为 0");
            }
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getLong(1) : -1L;
        } finally {
            DbUtil.close(rs, ps, conn);
        }
    }

    /** 按顺序绑定占位符参数，下标从 1 开始 */
    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
