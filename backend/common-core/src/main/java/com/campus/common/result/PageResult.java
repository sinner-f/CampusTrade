package com.campus.common.result;

import java.util.Collections;
import java.util.List;

public class PageResult<T> {
    private final List<T> records;
    private final long page;
    private final long size;
    private final long total;
    private final long pages;

    private PageResult(List<T> records, long page, long size, long total, long pages) {
        this.records = records == null ? Collections.emptyList() : Collections.unmodifiableList(records);
        this.page = page;
        this.size = size;
        this.total = total;
        this.pages = pages;
    }

    public static <T> PageResult<T> of(List<T> records, long page, long size, long total) {
        long pages = size <= 0 ? 0 : (total + size - 1) / size;
        return new PageResult<>(records, page, size, total, pages);
    }

    public List<T> getRecords() {
        return records;
    }

    public long getPage() {
        return page;
    }

    public long getSize() {
        return size;
    }

    public long getTotal() {
        return total;
    }

    public long getPages() {
        return pages;
    }
}

