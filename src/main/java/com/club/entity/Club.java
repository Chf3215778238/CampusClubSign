package com.club.entity;

import java.util.Date;

public class Club {
    private Integer id;
    private String clubName;
    private String intro;
    private Integer adminId;
    private Date createTime;

    public Club(){}

    public Club(Integer id, String clubName, String intro, Integer adminId, Date createTime) {
        this.id = id;
        this.clubName = clubName;
        this.intro = intro;
        this.adminId = adminId;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getClubName() {
        return clubName;
    }
    public void setClubName(String clubName) {
        this.clubName = clubName;
    }
    public String getIntro() {
        return intro;
    }
    public void setIntro(String intro) {
        this.intro = intro;
    }
    public Integer getAdminId() {
        return adminId;
    }
    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }
    public Date getCreateTime() {
        return createTime;
    }
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
