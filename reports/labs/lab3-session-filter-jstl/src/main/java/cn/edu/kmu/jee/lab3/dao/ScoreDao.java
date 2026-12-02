package cn.edu.kmu.jee.lab3.dao;

import cn.edu.kmu.jee.lab3.model.Score;
import cn.edu.kmu.jee.lab3.util.JdbcHelper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 成绩 DAO（重构后）：对比实验二的写法，
 * 取连接、绑定参数、关闭资源全部下沉到 JdbcHelper，
 * 本类只剩 SQL 常量与行映射，方法体从 25 行降到 3 行。
 */
public class ScoreDao {

    private static final String COLUMNS =
            "id, student_no, student_name, course_name, score, created_at";

    private static final String SQL_FIND_ALL =
            "SELECT " + COLUMNS + " FROM t_score ORDER BY created_at DESC, id DESC";

    private static final String SQL_FIND_BY_KEYWORD =
            "SELECT " + COLUMNS + " FROM t_score "
                    + "WHERE student_name LIKE ? OR student_no LIKE ? "
                    + "ORDER BY created_at DESC, id DESC";

    private static final String SQL_INSERT =
            "INSERT INTO t_score (student_no, student_name, course_name, score) VALUES (?, ?, ?, ?)";

    private static final String SQL_EXISTS =
            "SELECT COUNT(1) FROM t_score WHERE student_no = ? AND course_name = ?";

    /** 行映射只写一次，三个查询共用 */
    private static final JdbcHelper.RowMapper<Score> MAPPER = rs -> {
        Score s = new Score();
        s.setId(rs.getLong("id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setStudentName(rs.getString("student_name"));
        s.setCourseName(rs.getString("course_name"));
        s.setScore(rs.getBigDecimal("score"));
        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            s.setCreatedAt(ts.toLocalDateTime());
        }
        return s;
    };

    public List<Score> findAll() throws SQLException {
        return JdbcHelper.queryList(SQL_FIND_ALL, MAPPER);
    }

    public List<Score> findByKeyword(String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        return JdbcHelper.queryList(SQL_FIND_BY_KEYWORD, MAPPER, like, like);
    }

    public long insert(Score score) throws SQLException {
        return JdbcHelper.insert(SQL_INSERT, score.getStudentNo(), score.getStudentName(),
                score.getCourseName(), score.getScore());
    }

    public boolean exists(String studentNo, String courseName) throws SQLException {
        return JdbcHelper.queryCount(SQL_EXISTS, studentNo, courseName) > 0;
    }

    /** 兼容旧调用：保留结果集映射工具方法，便于单元测试直接使用 */
    static Score mapRow(ResultSet rs) throws SQLException {
        return MAPPER.map(rs);
    }
}
