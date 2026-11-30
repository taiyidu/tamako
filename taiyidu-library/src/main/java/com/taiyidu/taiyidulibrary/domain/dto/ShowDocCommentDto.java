package com.taiyidu.taiyidulibrary.domain.dto;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShowDocCommentDto {

    /** 评论内容 */
    private String content;

    /** 评论时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
