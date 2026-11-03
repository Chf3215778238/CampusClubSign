package com.club.dao;

import com.club.entity.Activity;
import com.club.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ActivityDao {

    // 查询全部活动（支持关键词搜索，null或空则查全部）
    public List<Activity> listAll(String keyword) {
        List<Activity> list = new ArrayList<>();
        String sql = "select * from activity where 1=1";
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql += " and (title like ? or tag like ?)";
        }
        sql += " order by start_time desc";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            if (keyword != null && !keyword.trim().isEmpty()) {
                String k = "%" + keyword.trim() + "%";
                pstmt.setString(1, k);
                pstmt.setString(2, k);
            }
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(rowToActivity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 兼容无参调用
    public List<Activity> listAll() {
        return listAll(null);
    }

    // 根据社团id查询活动
    public List<Activity> listByClub(int clubId) {
        List<Activity> list = new ArrayList<>();
        String sql = "select * from activity where club_id=? order by start_time desc";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, clubId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(rowToActivity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 根据id查询单个活动
    public Activity findById(int id) {
        String sql = "select * from activity where id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rowToActivity(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    // 新增活动
    public boolean insert(Activity act) {
        String sql = "insert into activity(club_id,title,content,tag,points,start_time,end_time,sign_start,sign_end,max_num,status) values(?,?,?,?,?,?,?,?,?,?,'normal')";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, act.getClubId());
            pstmt.setString(2, act.getTitle());
            pstmt.setString(3, act.getContent());
            pstmt.setString(4, act.getTag() == null ? "综合" : act.getTag());
            pstmt.setInt(5, act.getPoints() == null ? 0 : act.getPoints());
            pstmt.setTimestamp(6, new java.sql.Timestamp(act.getStartTime().getTime()));
            pstmt.setTimestamp(7, new java.sql.Timestamp(act.getEndTime().getTime()));
            pstmt.setTimestamp(8, new java.sql.Timestamp(act.getSignStart().getTime()));
            pstmt.setTimestamp(9, new java.sql.Timestamp(act.getSignEnd().getTime()));
            pstmt.setInt(10, act.getMaxNum() == null ? 0 : act.getMaxNum());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 更新活动
    public boolean update(Activity act) {
        String sql = "update activity set title=?,content=?,tag=?,points=?,start_time=?,end_time=?,sign_start=?,sign_end=?,max_num=? where id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, act.getTitle());
            pstmt.setString(2, act.getContent());
            pstmt.setString(3, act.getTag() == null ? "综合" : act.getTag());
            pstmt.setInt(4, act.getPoints() == null ? 0 : act.getPoints());
            pstmt.setTimestamp(5, new java.sql.Timestamp(act.getStartTime().getTime()));
            pstmt.setTimestamp(6, new java.sql.Timestamp(act.getEndTime().getTime()));
            pstmt.setTimestamp(7, new java.sql.Timestamp(act.getSignStart().getTime()));
            pstmt.setTimestamp(8, new java.sql.Timestamp(act.getSignEnd().getTime()));
            pstmt.setInt(9, act.getMaxNum() == null ? 0 : act.getMaxNum());
            pstmt.setInt(10, act.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 更新状态
    public boolean updateStatus(int id, String status) {
        String sql = "update activity set status=? where id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 删除活动
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 先删关联的报名、签到
            String sql1 = "delete from sign_up where activity_id=?";
            pstmt = conn.prepareStatement(sql1);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            String sql2 = "delete from sign_in where activity_id=?";
            pstmt = conn.prepareStatement(sql2);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            String sql3 = "delete from activity where id=?";
            pstmt = conn.prepareStatement(sql3);
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 行转对象
    private Activity rowToActivity(ResultSet rs) throws SQLException {
        Activity act = new Activity();
        act.setId(rs.getInt("id"));
        act.setClubId(rs.getInt("club_id"));
        act.setTitle(rs.getString("title"));
        act.setContent(rs.getString("content"));
        act.setTag(rs.getString("tag"));
        act.setPoints(rs.getInt("points"));
        act.setStartTime(rs.getTimestamp("start_time"));
        act.setEndTime(rs.getTimestamp("end_time"));
        act.setSignStart(rs.getTimestamp("sign_start"));
        act.setSignEnd(rs.getTimestamp("sign_end"));
        act.setMaxNum(rs.getInt("max_num"));
        act.setStatus(rs.getString("status"));
        act.setCreateTime(rs.getTimestamp("create_time"));
        return act;
    }
}
