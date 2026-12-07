package com.taiyidu.taiyidulibrary.domain.dto;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文档分类表
 */
@Data
public class DocCategoryDto implements Serializable {
    /** 父分类ID，0表示顶级分类 */
    private Long parentId;
    /** 分类名称 */
    private String name;
}