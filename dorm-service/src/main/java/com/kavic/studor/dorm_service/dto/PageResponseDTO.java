package com.kavic.studor.dorm_service.dto;

import lombok.Data;

import java.util.List;

/**
 * 分页响应DTO
 */
@Data
public class PageResponseDTO<T> {
    
    /**
     * 当前页码
     */
    private Integer pageNum;
    
    /**
     * 每页记录数
     */
    private Integer pageSize;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 总页数
     */
    private Integer totalPages;
    
    /**
     * 数据列表
     */
    private List<T> list;
    
    /**
     * 创建分页响应
     */
    public static <T> PageResponseDTO<T> of(Integer pageNum, Integer pageSize, Long total, List<T> list) {
        PageResponseDTO<T> response = new PageResponseDTO<>();
        response.setPageNum(pageNum);
        response.setPageSize(pageSize);
        response.setTotal(total);
        response.setList(list);
        
        // 计算总页数
        if (total > 0 && pageSize > 0) {
            response.setTotalPages((int) Math.ceil((double) total / pageSize));
        } else {
            response.setTotalPages(0);
        }
        
        return response;
    }
}
