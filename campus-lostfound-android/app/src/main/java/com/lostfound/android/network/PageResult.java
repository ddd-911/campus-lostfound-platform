package com.lostfound.android.network;

import java.util.List;

/**
 * 后端分页结果，对应 MyBatis-Plus IPage 的 JSON 结构
 * { "records": [], "total": 0, "size": 10, "current": 1, "pages": 0 }
 */
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long size;
    private long current;
    private long pages;

    public List<T> getRecords() { return records; }
    public void setRecords(List<T> records) { this.records = records; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }
    public long getCurrent() { return current; }
    public void setCurrent(long current) { this.current = current; }
    public long getPages() { return pages; }
    public void setPages(long pages) { this.pages = pages; }
}
