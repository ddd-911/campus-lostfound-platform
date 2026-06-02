package com.lostfound.android.bean;

public class MessageBean {
    private long id;
    private int publishType;
    private long publishId;
    private long fromUserId;
    private String fromUserName;
    private String content;
    private String createTime;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getPublishType() { return publishType; }
    public void setPublishType(int publishType) { this.publishType = publishType; }

    public long getPublishId() { return publishId; }
    public void setPublishId(long publishId) { this.publishId = publishId; }

    public long getFromUserId() { return fromUserId; }
    public void setFromUserId(long fromUserId) { this.fromUserId = fromUserId; }

    public String getFromUserName() { return fromUserName; }
    public void setFromUserName(String fromUserName) { this.fromUserName = fromUserName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
}
