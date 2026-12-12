package com.taiyidu.taiyidufile.service;

import com.taiyidu.taiyidufile.domain.dto.FileUploadDto;
import com.taiyidu.taiyidufile.domain.dto.ShowDocFileDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileManagerService {
    FileUploadDto uploadFile(MultipartFile file, String bizType);

    List<ShowDocFileDto> showUploadList();
}
