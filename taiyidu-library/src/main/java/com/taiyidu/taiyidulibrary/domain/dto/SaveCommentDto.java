package com.taiyidu.taiyidulibrary.domain.dto;

import lombok.Data;

@Data
public class SaveCommentDto {
    /** 文档ID */
    private Long docId;
    /** 评论内容 */
    private String content;
}
