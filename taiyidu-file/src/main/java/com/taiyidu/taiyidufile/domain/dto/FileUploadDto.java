package com.taiyidu.taiyidufile.domain.dto;

import lombok.Data;

@Data
public class FileUploadDto {
    // 文件在 OSS 的唯一路径（最核心！就是 objectName）
    private String fileKey;
}