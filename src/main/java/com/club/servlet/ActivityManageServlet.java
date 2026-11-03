package com.club.servlet;

import com.club.dao.ActivityDao;
import com.club.entity.Activity;
import com.club.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

@WebServlet("/manage/activity")
public class ActivityManageServlet extends HttpServlet {
    private ActivityDao actDao = new ActivityDao();
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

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
        if (loginUser == null || !"clubAdmin".equals(loginUser.getRole())) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }
        String ctx = request.getContextPath();
        String action = request.getParameter("action");

        // 删除
        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            actDao.delete(id);
            response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
            return;
        }

        // 改状态（结束/取消/恢复）
        if ("status".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");
            actDao.updateStatus(id, status);
            response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
            return;
        }

        // 新增或修改
        String idParam = request.getParameter("id");
        String clubId = request.getParameter("clubId");
        String title = request.getParameter("title");
        String content = request.getParameter("content");
        String startTime = request.getParameter("startTime");
        String endTime = request.getParameter("endTime");
        String signStart = request.getParameter("signStart");
        String signEnd = request.getParameter("signEnd");
        String maxNum = request.getParameter("maxNum");
        String tag = request.getParameter("tag");
        String points = request.getParameter("points");

        if (title == null || startTime == null || endTime == null || signStart == null || signEnd == null) {
            response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
            return;
        }

        try {
            Activity act = new Activity();
            act.setTitle(title);
            act.setContent(content);
            act.setTag(tag == null || tag.trim().isEmpty() ? "综合" : tag.trim());
            act.setPoints(points == null || points.trim().isEmpty() ? 0 : Integer.parseInt(points.trim()));
            act.setClubId(Integer.parseInt(clubId));
            act.setStartTime(sdf.parse(startTime));
            act.setEndTime(sdf.parse(endTime));
            act.setSignStart(sdf.parse(signStart));
            act.setSignEnd(sdf.parse(signEnd));
            act.setMaxNum(maxNum == null || maxNum.isEmpty() ? 0 : Integer.parseInt(maxNum));

            if (idParam != null && !idParam.isEmpty()) {
                act.setId(Integer.parseInt(idParam));
                actDao.update(act);
            } else {
                actDao.insert(act);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        response.sendRedirect(ctx + "/jsp/adminActivityList.jsp");
    }
}
