package com.taiyidu.taiyidufile.domain.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件存储记录表
 */
@Data
@TableName("doc_file")
public class DocFile implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 文件ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 上传用户ID
     */
    @TableField("uploader_id")
    private Long uploaderId;

    /**
     * 原始文件名
     */
    @TableField("original_name")
    private String originalName;

    /**
     * 存储路径或访问URL (你在OSS里的 objectName)
     */
    @TableField("file_url")
    private String fileUrl;

    /**
     * 文件后缀（pdf/epub/txt/docx等）
     */
    @TableField("file_ext")
    private String fileExt;

    /**
     * 文件大小（字节）
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 文件MD5，用于去重或校验
     */
    @TableField("file_md5")
    private String fileMd5;

    /**
     * 用途类型：1-正文/主文件，2-封面，3-附件/分卷
     */
    @TableField("file_type")
    private Integer fileType;

    /**
     * 上传时间 (插入时自动填充)
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除：0-未删除，1-已删除 
     * 加了 @TableLogic 后，MP 的 delete 会自动转为 update 语句
     */
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;
}