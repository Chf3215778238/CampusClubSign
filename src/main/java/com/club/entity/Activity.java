package com.club.entity;

import java.util.Date;

public class Activity {
    private Integer id;
    private Integer clubId;
    private String title;
    private String content;
    private String tag;
    private Integer points;
    private Date startTime;
    private Date endTime;
    private Date signStart;
    private Date signEnd;
    private Integer maxNum;
    private String status;
    private Date createTime;

    public Activity(){}

    public Activity(Integer id, Integer clubId, String title, String content, String tag, Integer points, Date startTime, Date endTime, Date signStart, Date signEnd, Integer maxNum, String status, Date createTime) {
        this.id = id;
        this.clubId = clubId;
        this.title = title;
        this.content = content;
        this.tag = tag;
        this.points = points;
        this.startTime = startTime;
        this.endTime = endTime;
        this.signStart = signStart;
        this.signEnd = signEnd;
        this.maxNum = maxNum;
        this.status = status;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public Integer getClubId() {
        return clubId;
    }
    public void setClubId(Integer clubId) {
        this.clubId = clubId;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }
    public String getTag() {
        return tag;
    }
    public void setTag(String tag) {
        this.tag = tag;
    }
    public Integer getPoints() {
        return points;
    }
    public void setPoints(Integer points) {
        this.points = points;
    }
    public Date getStartTime() {
        return startTime;
    }
    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }
    public Date getEndTime() {
        return endTime;
    }
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }
    public Date getSignStart() {
        return signStart;
    }
    public void setSignStart(Date signStart) {
        this.signStart = signStart;
    }
    public Date getSignEnd() {
        return signEnd;
    }
    public void setSignEnd(Date signEnd) {
        this.signEnd = signEnd;
    }
    public Integer getMaxNum() {
        return maxNum;
    }
    public void setMaxNum(Integer maxNum) {
        this.maxNum = maxNum;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public Date getCreateTime() {
        return createTime;
    }
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
