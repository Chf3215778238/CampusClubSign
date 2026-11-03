package com.club.servlet;

import com.club.dao.ClubDao;
import com.club.entity.Club;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/manage/club")
public class ClubManageServlet extends HttpServlet {
    private ClubDao clubDao = new ClubDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("text/html;charset=utf-8");

        HttpSession session = request.getSession();
        User loginUser = (User) session.getAttribute("loginUser");
        if (loginUser == null || !"superAdmin".equals(loginUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }
        String ctx = request.getContextPath();
        String action = request.getParameter("action");

        // 删除社团
        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            clubDao.delete(id);
            response.sendRedirect(ctx + "/jsp/adminClubList.jsp");
            return;
        }

        // 新增/修改
        String idParam = request.getParameter("id");
        String clubName = request.getParameter("clubName");
        String intro = request.getParameter("intro");
        String adminId = request.getParameter("adminId");

        if (clubName == null || clubName.isEmpty() || adminId == null || adminId.isEmpty()) {
            response.sendRedirect(ctx + "/jsp/adminClubList.jsp");
            return;
        }

        Club club = new Club();
        club.setClubName(clubName);
        club.setIntro(intro);
        club.setAdminId(Integer.parseInt(adminId));

        if (idParam != null && !idParam.isEmpty()) {
            club.setId(Integer.parseInt(idParam));
            clubDao.update(club);
        } else {
            clubDao.insert(club);
        }
        response.sendRedirect(ctx + "/jsp/adminClubList.jsp");
    }
}
