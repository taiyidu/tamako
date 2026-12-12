package com.taiyidu.taiyidulibrary.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户阅读记录
 */
@Data
@TableName("user_read_record")
public class UserReadRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    @TableField("user_id")
    private Long userId;

    /** 文档ID */
    @TableField("doc_id")
    private Long docId;

    /** EPUB 阅读位置 CFI */
    private String cfi;

    /** 全书进度 0~1 */
    private BigDecimal fraction;

    /** TXT 滚动进度 0~1 */
    @TableField("scroll_ratio")
    private BigDecimal scrollRatio;

    /** 记录时的文件地址 */
    @TableField("file_url")
    private String fileUrl;

    /** 最后阅读时间 */
    @TableField("last_read_time")
    private LocalDateTime lastReadTime;

    /** 创建时间 */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除：0-未删除，1-已删除 */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}