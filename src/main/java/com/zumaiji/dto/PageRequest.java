package com.zumaiji.dto;

import lombok.Data;

@Data
public class PageRequest {

    private Integer page = 1;
    private Integer pageSize = 20;

    public Integer getPage() {
        return page != null && page > 0 ? page : 1;
    }

    public Integer getPageSize() {
        if (pageSize == null || pageSize <= 0) {
            return 20;
        }
        return Math.min(pageSize, 100);
    }
}
