package com.taiyidu.taiyidulibrary.domain.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 文档主表
 */
@Data
public class SaveDocInfoDto implements Serializable {
    /** 文档标题 */
    private String title;

    /** 文档简介/摘要 */
    private String summary;

    /** 分类ID */
    private Long categoryId;

    /** 文件存储路径或URL */
    private String fileUrl;

    /** 封面图URL */
    private String coverUrl;

    /** 文件格式（pdf/docx/pptx/md等） */
    private String fileExt;

    /** 文档页数 */
    private Integer pageCount;

    /** 下载所需积分（0表示免费） */
    private Integer downloadPoints;
}