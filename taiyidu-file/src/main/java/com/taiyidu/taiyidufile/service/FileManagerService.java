package com.taiyidu.taiyidufile.service;

import com.taiyidu.taiyidufile.domain.dto.FileUploadDto;
import org.springframework.web.multipart.MultipartFile;

public interface FileManagerService {
    FileUploadDto uploadFile(MultipartFile file, String bizType);
}
