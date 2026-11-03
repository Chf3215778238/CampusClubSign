package com.club.dao;

import com.club.entity.Club;
import com.club.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClubDao {

    // 查询全部社团
    public List<Club> listAll() {
        List<Club> list = new ArrayList<>();
        String sql = "select * from club order by create_time desc";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(rowToClub(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    // 根据id查询
    public Club findById(int id) {
        String sql = "select * from club where id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rowToClub(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    // 根据管理员id查询（一个管理员对应一个社团）
    public Club findByAdmin(int adminId) {
        String sql = "select * from club where admin_id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, adminId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rowToClub(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }

    // 新增社团
    public boolean insert(Club club) {
        String sql = "insert into club(club_name,intro,admin_id) values(?,?,?)";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, club.getClubName());
            pstmt.setString(2, club.getIntro());
            pstmt.setInt(3, club.getAdminId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 更新社团
    public boolean update(Club club) {
        String sql = "update club set club_name=?,intro=? where id=?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, club.getClubName());
            pstmt.setString(2, club.getIntro());
            pstmt.setInt(3, club.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
        return false;
    }

    // 删除社团（同时删除其活动）
    public boolean delete(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            // 删除该社团的活动及其报名、签到
            String sql0 = "select id from activity where club_id=?";
            pstmt = conn.prepareStatement(sql0);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            List<Integer> actIds = new ArrayList<>();
            while (rs.next()) {
                actIds.add(rs.getInt("id"));
            }
            rs.close();
            for (Integer aid : actIds) {
                String s1 = "delete from sign_up where activity_id=?";
                pstmt = conn.prepareStatement(s1);
                pstmt.setInt(1, aid);
                pstmt.executeUpdate();
                String s2 = "delete from sign_in where activity_id=?";
                pstmt = conn.prepareStatement(s2);
                pstmt.setInt(1, aid);
                pstmt.executeUpdate();
            }
            String s3 = "delete from activity where club_id=?";
            pstmt = conn.prepareStatement(s3);
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            String s4 = "delete from club where id=?";
            pstmt = conn.prepareStatement(s4);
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
    private Club rowToClub(ResultSet rs) throws SQLException {
        Club club = new Club();
        club.setId(rs.getInt("id"));
        club.setClubName(rs.getString("club_name"));
        club.setIntro(rs.getString("intro"));
        club.setAdminId(rs.getInt("admin_id"));
        club.setCreateTime(rs.getTimestamp("create_time"));
        return club;
    }
}
