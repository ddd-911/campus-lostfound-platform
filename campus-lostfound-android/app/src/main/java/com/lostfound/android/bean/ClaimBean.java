package com.lostfound.android.bean;

/**
 * 认领记录，对应后端 ClaimRecord
 * {
 *   id, publishType, publishId, applyUserId, applyDesc,
 *   checkStatus, createTime, applyUserName, goodsName
 * }
 */
public class ClaimBean {
    private long id;
    private int publishType;      // 1=失物, 2=拾物
    private long publishId;
    private long applyUserId;
    private String applyUserName;
    private String applyDesc;
    private int checkStatus;       // 0=待确认, 1=已通过, 2=已驳回
    private String createTime;
    private String goodsName;      // 后端关联查询填充

    // 计算字段（非后端返回）
    public String getCheckStatusText() {
        switch (checkStatus) {
            case 0: return "待确认";
            case 1: return "已通过 ✓";
            case 2: return "已驳回 ✗";
            default: return "未知";
        }
    }

    public String getPublishTypeText() {
        return publishType == 1 ? "失物" : "拾物";
    }

    // ========== Getters & Setters ==========

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getPublishType() { return publishType; }
    public void setPublishType(int publishType) { this.publishType = publishType; }

    public long getPublishId() { return publishId; }
    public void setPublishId(long publishId) { this.publishId = publishId; }

    public long getApplyUserId() { return applyUserId; }
    public void setApplyUserId(long applyUserId) { this.applyUserId = applyUserId; }

    public String getApplyUserName() { return applyUserName; }
    public void setApplyUserName(String applyUserName) { this.applyUserName = applyUserName; }

    public String getApplyDesc() { return applyDesc; }
    public void setApplyDesc(String applyDesc) { this.applyDesc = applyDesc; }

    public int getCheckStatus() { return checkStatus; }
    public void setCheckStatus(int checkStatus) { this.checkStatus = checkStatus; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getGoodsName() { return goodsName; }
    public void setGoodsName(String goodsName) { this.goodsName = goodsName; }
}
