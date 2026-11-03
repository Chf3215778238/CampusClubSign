package com.club.dao;

import com.club.entity.SignUp;
import com.club.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SignUpDao {

    // 某用户是否已报名某活动
    public boolean isSignedUp(int activityId, int userId) {
        String sql = "select count(*) from sign_up where activity_id=? and user_id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            pstmt.setInt(2, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return false;
    }

    // 报名
    public boolean insert(int activityId, int userId) {
        String sql = "insert into sign_up(activity_id,user_id) values(?,?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 取消报名
    public boolean delete(int activityId, int userId) {
        String sql = "delete from sign_up where activity_id=? and user_id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            pstmt.setInt(2, userId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 某活动的报名人数
    public int countByActivity(int activityId) {
        String sql = "select count(*) from sign_up where activity_id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }

    // 某活动的报名记录（含用户信息，供管理员查看名单）
    public List<SignUp> listByActivity(int activityId) {
        List<SignUp> list = new ArrayList<>();
        String sql = "select s.id,s.activity_id,s.user_id,s.sign_time,u.real_name,u.username " +
                "from sign_up s join user u on s.user_id=u.id where s.activity_id=? order by s.sign_time";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SignUp su = new SignUp();
                su.setId(rs.getInt("id"));
                su.setActivityId(rs.getInt("activity_id"));
                su.setUserId(rs.getInt("user_id"));
                su.setSignTime(rs.getTimestamp("sign_time"));
                su.setRealName(rs.getString("real_name"));
                su.setUsername(rs.getString("username"));
                list.add(su);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 某用户的报名记录（含活动标题与积分，供个人中心）
    public List<SignUp> listByUser(int userId) {
        List<SignUp> list = new ArrayList<>();
        String sql = "select s.id,s.activity_id,s.user_id,s.sign_time,u.real_name,u.username,a.title as act_title,a.points " +
                "from sign_up s join user u on s.user_id=u.id join activity a on s.activity_id=a.id " +
                "where s.user_id=? order by s.sign_time desc";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SignUp su = new SignUp();
                su.setId(rs.getInt("id"));
                su.setActivityId(rs.getInt("activity_id"));
                su.setUserId(rs.getInt("user_id"));
                su.setSignTime(rs.getTimestamp("sign_time"));
                su.setRealName(rs.getString("real_name"));
                su.setUsername(rs.getString("username"));
                su.setActivityTitle(rs.getString("act_title"));
                su.setPoints(rs.getInt("points"));
                list.add(su);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 某用户的累计积分
    public int sumPointsByUser(int userId) {
        String sql = "select ifnull(sum(a.points),0) from sign_up s join activity a on s.activity_id=a.id where s.user_id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return 0;
    }
}
