package com.club.service;

import com.club.dao.ActivityDao;
import com.club.dao.SignUpDao;
import com.club.entity.Activity;

import java.util.Date;

/**
 * 报名业务服务（实验五新增）。
 * <p>
 * 实验四的 MVP 里，SignUpServlet 只做了“没报过名就插入”，属于纯 CRUD：
 * 活动已结束也能报、名额满了也能报、报名时间窗形同虚设。
 * 本类把报名规则集中起来，Servlet 只负责取参数与跳转，形成
 * Controller -> Service -> DAO 的三层结构。
 * <p>
 * 规则清单：
 * R1 活动必须处于 normal 状态；
 * R2 当前时间必须落在 sign_start ~ sign_end 报名时间窗内；
 * R3 报名人数不得超过 max_num（0 表示不限）；
 * R4 同一用户不能重复报名（数据库唯一键 + 业务校验双保险）；
 * R5 取消报名只在报名截止前允许。
 */
public class SignUpService {

    private final SignUpDao signUpDao = new SignUpDao();
    private final ActivityDao activityDao = new ActivityDao();

    /** 报名结果：error 为 null 表示成功 */
    public static class Result {
        public final boolean ok;
        public final String message;

        private Result(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }

        public static Result ok(String msg) {
            return new Result(true, msg);
        }

        public static Result fail(String msg) {
            return new Result(false, msg);
        }
    }

    public Result signUp(int activityId, int userId) {
        Activity act = activityDao.findById(activityId);
        if (act == null) {
            return Result.fail("活动不存在或已被删除");
        }
        // R1：活动状态
        if (!"normal".equals(act.getStatus())) {
            return Result.fail("该活动当前状态为“" + statusText(act.getStatus()) + "”，无法报名");
        }
        // R2：报名时间窗
        Date now = new Date();
        if (act.getSignStart() != null && now.before(act.getSignStart())) {
            return Result.fail("报名尚未开始，开始时间：" + act.getSignStart());
        }
        if (act.getSignEnd() != null && now.after(act.getSignEnd())) {
            return Result.fail("报名已于 " + act.getSignEnd() + " 截止");
        }
        // R4：重复报名
        if (signUpDao.isSignedUp(activityId, userId)) {
            return Result.fail("你已经报名该活动，无需重复报名");
        }
        // R3：名额上限
        if (act.getMaxNum() > 0) {
            int current = signUpDao.countByActivity(activityId);
            if (current >= act.getMaxNum()) {
                return Result.fail("该活动名额已满（" + current + "/" + act.getMaxNum() + "）");
            }
        }
        boolean done = signUpDao.insert(activityId, userId);
        return done ? Result.ok("报名成功，请按时参加并在活动现场签到")
                : Result.fail("报名失败，请稍后重试");
    }

    /** R5：取消报名，报名截止后不再允许取消 */
    public Result cancel(int activityId, int userId) {
        Activity act = activityDao.findById(activityId);
        if (act == null) {
            return Result.fail("活动不存在");
        }
        Date now = new Date();
        if (act.getSignEnd() != null && now.after(act.getSignEnd())) {
            return Result.fail("报名已截止，无法取消报名");
        }
        if (!signUpDao.isSignedUp(activityId, userId)) {
            return Result.fail("你尚未报名该活动");
        }
        boolean done = signUpDao.delete(activityId, userId);
        return done ? Result.ok("已取消报名") : Result.fail("取消失败，请稍后重试");
    }

    private String statusText(String status) {
        if ("end".equals(status)) {
            return "已结束";
        }
        if ("cancel".equals(status)) {
            return "已取消";
        }
        return status;
    }
}
