package cn.edu.kmu.jee.lab2.dao;

import cn.edu.kmu.jee.lab2.model.Score;
import cn.edu.kmu.jee.lab2.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩 DAO：只负责 SQL 与结果集映射，不做业务校验。
 * 所有 SQL 一律使用 PreparedStatement 占位符，杜绝字符串拼接带来的注入风险。
 */
public class ScoreDao {

    private static final String SQL_FIND_ALL =
            "SELECT id, student_no, student_name, course_name, score, created_at "
                    + "FROM t_score ORDER BY created_at DESC, id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
            "SELECT id, student_no, student_name, course_name, score, created_at "
                    + "FROM t_score WHERE student_name LIKE ? OR student_no LIKE ? "
                    + "ORDER BY created_at DESC, id DESC";

    private static final String SQL_INSERT =
            "INSERT INTO t_score (student_no, student_name, course_name, score) VALUES (?, ?, ?, ?)";

    private static final String SQL_EXISTS =
            "SELECT COUNT(1) FROM t_score WHERE student_no = ? AND course_name = ?";

    /** 查询全部成绩 */
    public List<Score> findAll() throws SQLException {
        List<Score> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(SQL_FIND_ALL);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } finally {
            // finally 中关闭，保证异常时也不泄漏连接
            DbUtil.close(rs, ps, conn);
        }
        return list;
    }

    /** 按姓名或学号模糊查询 */
    public List<Score> findByKeyword(String keyword) throws SQLException {
        List<Score> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(SQL_FIND_BY_KEYWORD);
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } finally {
            DbUtil.close(rs, ps, conn);
        }
        return list;
    }

    /** 插入一条成绩，返回自增主键 */
    public long insert(Score score) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, score.getStudentNo());
            ps.setString(2, score.getStudentName());
            ps.setString(3, score.getCourseName());
            ps.setBigDecimal(4, score.getScore());
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new SQLException("插入失败，影响行数为 0");
            }
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getLong(1);
            }
            return -1L;
        } finally {
            DbUtil.close(rs, ps, conn);
        }
    }

    /** 判断同一学生同一课程是否已存在，供 Service 做业务校验 */
    public boolean exists(String studentNo, String courseName) throws SQLException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(SQL_EXISTS);
            ps.setString(1, studentNo);
            ps.setString(2, courseName);
            rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } finally {
            DbUtil.close(rs, ps, conn);
        }
    }

    /** 结果集到实体的映射，集中一处，避免每个方法重复取值 */
    private Score mapRow(ResultSet rs) throws SQLException {
        Score s = new Score();
        s.setId(rs.getLong("id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setStudentName(rs.getString("student_name"));
        s.setCourseName(rs.getString("course_name"));
        s.setScore(rs.getBigDecimal("score"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            s.setCreatedAt(ts.toLocalDateTime());
        }
        return s;
    }
}
