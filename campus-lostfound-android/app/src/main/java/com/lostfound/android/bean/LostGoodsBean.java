package com.lostfound.android.bean;

/**
 * 失物信息，对应后端 LostGoods
 * { id, userId, typeId, goodsName, lostAddress, lostTime,
 *   goodsDesc, goodsImg, status, createTime, userName, typeName, phone }
 */
public class LostGoodsBean {
    private long id;
    private long userId;
    private String userName;
    private int typeId;
    private String typeName;
    private String goodsName;
    private String lostAddress;
    private String lostTime;
    private String goodsDesc;
    private String goodsImg;
    private int status;            // 0=待审核, 1=审核通过, 2=驳回, 3=已认领
    private String createTime;
    private String phone;

    public LostGoodsBean() {}

    // 计算状态文本
    public String getStatusText() {
        switch (status) {
            case 0: return "待审核";
            case 1: return "审核通过";
            case 2: return "已驳回";
            case 3: return "已认领完成";
            default: return "未知";
        }
    }

    // ========== Getters & Setters ==========

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getTypeId() { return typeId; }
    public void setTypeId(int typeId) { this.typeId = typeId; }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public String getGoodsName() { return goodsName; }
    public void setGoodsName(String goodsName) { this.goodsName = goodsName; }

    public String getLostAddress() { return lostAddress; }
    public void setLostAddress(String lostAddress) { this.lostAddress = lostAddress; }

    public String getLostTime() { return lostTime; }
    public void setLostTime(String lostTime) { this.lostTime = lostTime; }

    public String getGoodsDesc() { return goodsDesc; }
    public void setGoodsDesc(String goodsDesc) { this.goodsDesc = goodsDesc; }

    public String getGoodsImg() { return goodsImg; }
    public void setGoodsImg(String goodsImg) { this.goodsImg = goodsImg; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
