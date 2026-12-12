package com.taiyidu.taiyidulibrary.domain.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 保存阅读进度
 */
@Data
public class SaveReadRecordDto implements Serializable {

    /** 文档ID */
    @NotNull(message = "文档ID不能为空")
    private Long docId;

    /** EPUB 阅读位置 CFI，TXT 不传 */
    @Size(max = 512, message = "CFI 长度不能超过512个字符")
    private String cfi;

    /** 全书进度 0~1，EPUB 兜底用 */
    @DecimalMin(value = "0", message = "阅读进度不能小于0")
    @DecimalMax(value = "1", message = "阅读进度不能大于1")
    private BigDecimal fraction;

    /** TXT 滚动进度 0~1 */
    @DecimalMin(value = "0", message = "滚动进度不能小于0")
    @DecimalMax(value = "1", message = "滚动进度不能大于1")
    private BigDecimal scrollRatio;

    /** 记录时使用的文件地址，用于判断 CFI 是否还有效 */
    @Size(max = 500, message = "文件地址长度不能超过500个字符")
    private String fileUrl;

    /** 最后阅读时间 */
    private LocalDateTime lastReadTime;
}