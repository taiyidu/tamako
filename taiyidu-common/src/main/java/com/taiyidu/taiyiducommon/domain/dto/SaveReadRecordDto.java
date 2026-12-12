package com.taiyidu.taiyiducommon.domain.dto;

import lombok.Data;


import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 保存阅读进度
 */
@Data
public class SaveReadRecordDto implements Serializable {

    /** 文档ID */
    private Long docId;

    /** EPUB 阅读位置 CFI，TXT 不传 */
    private String cfi;

    /** 全书进度 0~1，EPUB 兜底用 */
    private BigDecimal fraction;

    /** TXT 滚动进度 0~1 */
    private BigDecimal scrollRatio;

    /** 记录时使用的文件地址，用于判断 CFI 是否还有效 */
    private String fileUrl;

    /** 最后阅读时间 */
    private LocalDateTime lastReadTime;
}