package com.club.dao;

import com.club.entity.SignIn;
import com.club.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SignInDao {

    // 某用户是否已签到某活动
    public boolean isSignedIn(int activityId, int userId) {
        String sql = "select count(*) from sign_in where activity_id=? and user_id=?";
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

    // 签到
    public boolean insert(int activityId, int userId) {
        String sql = "insert into sign_in(activity_id,user_id) values(?,?)";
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

    // 某活动的签到人数
    public int countByActivity(int activityId) {
        String sql = "select count(*) from sign_in where activity_id=?";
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

    // 某活动的签到名单
    public List<SignIn> listByActivity(int activityId) {
        List<SignIn> list = new ArrayList<>();
        String sql = "select s.id,s.activity_id,s.user_id,s.sign_in_time,u.real_name,u.username " +
                "from sign_in s join user u on s.user_id=u.id where s.activity_id=? order by s.sign_in_time";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, activityId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SignIn si = new SignIn();
                si.setId(rs.getInt("id"));
                si.setActivityId(rs.getInt("activity_id"));
                si.setUserId(rs.getInt("user_id"));
                si.setSignInTime(rs.getTimestamp("sign_in_time"));
                si.setRealName(rs.getString("real_name"));
                si.setUsername(rs.getString("username"));
                list.add(si);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 某用户的签到记录（含活动标题与积分，供个人中心）
    public List<SignIn> listByUser(int userId) {
        List<SignIn> list = new ArrayList<>();
        String sql = "select s.id,s.activity_id,s.user_id,s.sign_in_time,u.real_name,u.username,a.title as act_title,a.points " +
                "from sign_in s join user u on s.user_id=u.id join activity a on s.activity_id=a.id " +
                "where s.user_id=? order by s.sign_in_time desc";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                SignIn si = new SignIn();
                si.setId(rs.getInt("id"));
                si.setActivityId(rs.getInt("activity_id"));
                si.setUserId(rs.getInt("user_id"));
                si.setSignInTime(rs.getTimestamp("sign_in_time"));
                si.setRealName(rs.getString("real_name"));
                si.setUsername(rs.getString("username"));
                si.setActivityTitle(rs.getString("act_title"));
                si.setPoints(rs.getInt("points"));
                list.add(si);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 某用户的累计积分（签到获得的积分）
    public int sumPointsByUser(int userId) {
        String sql = "select ifnull(sum(a.points),0) from sign_in s join activity a on s.activity_id=a.id where s.user_id=?";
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
