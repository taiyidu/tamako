package com.taiyidu.taiyidulibrary.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 查询阅读进度
 */
@Data
public class ReadRecordQueryDto implements Serializable {

    /** 文档ID */
    @NotNull(message = "文档ID不能为空")
    private Long docId;
}