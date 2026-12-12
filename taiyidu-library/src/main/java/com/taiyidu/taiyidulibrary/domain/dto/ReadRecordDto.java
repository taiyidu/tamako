package com.taiyidu.taiyidulibrary.domain.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 阅读进度返回
 */
@Data
public class ReadRecordDto implements Serializable {

    /** 文档ID */
    private Long docId;

    /** EPUB 阅读位置 CFI */
    private String cfi;

    /** 全书进度 0~1 */
    private BigDecimal fraction;

    /** TXT 滚动进度 0~1 */
    private BigDecimal scrollRatio;

    /** 记录时的文件地址 */
    private String fileUrl;

    /** 最后阅读时间 */
    private LocalDateTime lastReadTime;
}