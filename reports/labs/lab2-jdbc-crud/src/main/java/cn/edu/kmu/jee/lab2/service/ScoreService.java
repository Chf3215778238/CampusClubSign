package cn.edu.kmu.jee.lab2.service;

import cn.edu.kmu.jee.lab2.dao.ScoreDao;
import cn.edu.kmu.jee.lab2.model.Score;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * 成绩业务层：承担校验与业务规则，是 Servlet 与 DAO 之间的隔离带。
 * Servlet 只负责收参数、调 Service、选视图，不写任何 SQL。
 */
public class ScoreService {

    private final ScoreDao scoreDao = new ScoreDao();

    public List<Score> list(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return scoreDao.findAll();
        }
        return scoreDao.findByKeyword(keyword.trim());
    }

    /**
     * 新增成绩，返回校验错误信息；返回 null 表示成功。
     * 这里集中了三条业务规则：学号必填且格式合法、姓名必填、成绩在 0-100 之间，
     * 另外加一条唯一性校验，避免同一学生同一课程重复录入。
     */
    public String add(String studentNo, String studentName, String courseName, String scoreText)
            throws SQLException {
        if (isBlank(studentNo)) {
            return "学号不能为空";
        }
        if (!studentNo.trim().matches("\\d{8,20}")) {
            return "学号必须为 8-20 位数字";
        }
        if (isBlank(studentName)) {
            return "姓名不能为空";
        }
        if (studentName.trim().length() > 30) {
            return "姓名长度不能超过 30 个字符";
        }
        if (isBlank(courseName)) {
            return "课程名称不能为空";
        }
        BigDecimal scoreValue;
        try {
            scoreValue = new BigDecimal(scoreText.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return "成绩必须是数字，例如 92.5";
        }
        if (scoreValue.compareTo(BigDecimal.ZERO) < 0 || scoreValue.compareTo(new BigDecimal("100")) > 0) {
            return "成绩必须在 0 到 100 之间";
        }
        if (scoreDao.exists(studentNo.trim(), courseName.trim())) {
            return "该学生的这门课程成绩已存在，请勿重复录入";
        }

        Score score = new Score();
        score.setStudentNo(studentNo.trim());
        score.setStudentName(studentName.trim());
        score.setCourseName(courseName.trim());
        score.setScore(scoreValue);
        scoreDao.insert(score);
        return null;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
