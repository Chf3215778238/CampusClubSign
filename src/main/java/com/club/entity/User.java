package com.club.entity;

import java.util.Date;

public class User {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String role;
    private String phone;
    private Date createTime;

    public User(){}

    public User(Integer id, String username, String password, String realName, String role, String phone, Date createTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.realName = realName;
        this.role = role;
        this.phone = phone;
        this.createTime = createTime;
    }

    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}
    public String getUsername() {return username;}
    public void setUsername(String username) {this.username = username;}
    public String getPassword() {return password;}
    public void setPassword(String password) {this.password = password;}
    public String getRealName() {return realName;}
    public void setRealName(String realName) {this.realName = realName;}
    public String getRole() {return role;}
    public void setRole(String role) {this.role = role;}
    public String getPhone() {return phone;}
    public void setPhone(String phone) {this.phone = phone;}
    public Date getCreateTime() {return createTime;}
    public void setCreateTime(Date createTime) {this.createTime = createTime;}
}
