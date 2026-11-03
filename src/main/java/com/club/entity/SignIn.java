package com.club.entity;

import java.util.Date;

public class SignIn {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private Date signInTime;
    // 展示字段（关联查询填充）
    private String realName;
    private String username;
    private String activityTitle;
    private Integer points;

    public SignIn(){}

    public SignIn(Integer id, Integer activityId, Integer userId, Date signInTime) {
        this.id = id;
        this.activityId = activityId;
        this.userId = userId;
        this.signInTime = signInTime;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public Integer getActivityId() {
        return activityId;
    }
    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }
    public Integer getUserId() {
        return userId;
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    public Date getSignInTime() {
        return signInTime;
    }
    public void setSignInTime(Date signInTime) {
        this.signInTime = signInTime;
    }
    public String getRealName() {
        return realName;
    }
    public void setRealName(String realName) {
        this.realName = realName;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getActivityTitle() {
        return activityTitle;
    }
    public void setActivityTitle(String activityTitle) {
        this.activityTitle = activityTitle;
    }
    public Integer getPoints() {
        return points;
    }
    public void setPoints(Integer points) {
        this.points = points;
    }
}
