package com.lostfound.android.bean;

public class UserBean {
    private long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String avatar;
    private String createTime;

    public UserBean() {}

    public UserBean(long id, String username, String realName, String phone) {
        this.id = id;
        this.username = username;
        this.realName = realName;
        this.phone = phone;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
