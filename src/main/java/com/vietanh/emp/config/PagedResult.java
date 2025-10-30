package com.vietanh.emp.config;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PagedResult<T> {
    private List<T> content;   // dữ liệu trang hiện tại
    private int page;          // trang hiện tại (1-based)
    private int size;          // số item mỗi trang 
    private long totalItems;   // tổng số record trong DB
    private int totalPages;    // tổng số trang
    public PagedResult(List<T> content, int page, int size, long totalItems) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalItems = totalItems;
        this.totalPages = (int) Math.ceil((double) totalItems / size);
    }
}
