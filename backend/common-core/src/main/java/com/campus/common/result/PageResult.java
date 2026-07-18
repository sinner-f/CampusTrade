package com.campus.common.result;

import java.util.Collections;
import java.util.List;

public class PageResult<T> {
    private List<T> records;
    private long page;
    private long size;
    private long total;
    private long pages;

    public PageResult() {
        this.records = Collections.emptyList();
    }

    public static <T> PageResult<T> of(List<T> records, long page, long size, long total) {
        PageResult<T> result = new PageResult<>();
        result.records = records == null ? Collections.emptyList() : Collections.unmodifiableList(records);
        result.page = page;
        result.size = size;
        result.total = total;
        result.pages = size <= 0 ? 0 : (total + size - 1) / size;
        return result;
    }

    public List<T> getRecords() { return records; }
    public void setRecords(List<T> records) { this.records = records; }

    public long getPage() { return page; }
    public void setPage(long page) { this.page = page; }

    public long getSize() { return size; }
    public void setSize(long size) { this.size = size; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public long getPages() { return pages; }
    public void setPages(long pages) { this.pages = pages; }
}
