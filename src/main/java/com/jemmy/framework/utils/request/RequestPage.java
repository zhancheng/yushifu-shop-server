package com.jemmy.framework.utils.request;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public class RequestPage {

    private Integer page;

    private Integer pageSize = 10;

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public Pageable getPageable() {
        return PageRequest.of(page, pageSize, Sort.Direction.DESC, "createdDate");
    }

    public Pageable getPageable(Sort.Direction direction, String... properties) {
        return PageRequest.of(page, pageSize, direction, properties);
    }

    public Pageable getPageableNotSort() {
        return PageRequest.of(page, pageSize);
    }
}
