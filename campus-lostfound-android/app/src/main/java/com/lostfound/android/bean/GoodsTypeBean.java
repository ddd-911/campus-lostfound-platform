package com.lostfound.android.bean;

public class GoodsTypeBean {
    private int id;
    private String typeName;
    private int sort;

    public GoodsTypeBean() {}

    public GoodsTypeBean(int id, String typeName) {
        this.id = id;
        this.typeName = typeName;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public int getSort() { return sort; }
    public void setSort(int sort) { this.sort = sort; }
}
