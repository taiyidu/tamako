package com.taiyidu.taiyidufile.domain.dto;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件存储记录表
 */
@Data
public class ShowDocFileDto {
    /**
     * 原始文件名
     */
    @TableField("original_name")
    private String originalName;
    /**
     * 上传时间 (插入时自动填充)
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}