package com.neo.common;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer pageNum;
    private Integer pageSize;
    private Long total;
    private Integer pages;
    private List<T> list;
    private Boolean hasNextPage;
    private Boolean hasPreviousPage;

    public PageResult() {
    }

    public PageResult(Integer pageNum, Integer pageSize, Long total, Integer pages, List<T> list) {
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.pages = pages;
        this.list = list;
        this.hasNextPage = pageNum < pages;
        this.hasPreviousPage = pageNum > 1;
    }

    public static <T> PageResult<T> of(PageInfo<T> pageInfo) {
        return new PageResult<>(
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getTotal(),
                pageInfo.getPages(),
                pageInfo.getList()
        );
    }

    public static <T> PageResult<T> of(Integer pageNum, Integer pageSize, Long total, Integer pages, List<T> list) {
        return new PageResult<>(pageNum, pageSize, total, pages, list);
    }
}
