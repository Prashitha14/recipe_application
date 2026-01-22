package com.recipe.dto;

import java.util.List;

public class PaginatedResponse<T> {
    private Integer page;
    private Integer limit;
    private Long total;
    private List<T> data;

    public PaginatedResponse() {
    }

    public PaginatedResponse(Integer page, Integer limit, Long total, List<T> data) {
        this.page = page;
        this.limit = limit;
        this.total = total;
        this.data = data;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }
}
