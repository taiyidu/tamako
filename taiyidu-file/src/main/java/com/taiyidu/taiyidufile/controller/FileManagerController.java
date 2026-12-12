package com.taiyidu.taiyidufile.controller;

import com.taiyidu.taiyiducommon.constant.UserContext;
import com.taiyidu.taiyiducommon.result.Result;
import com.taiyidu.taiyidufile.domain.dto.FileUploadDto;
import com.taiyidu.taiyidufile.domain.dto.ShowDocFileDto;
import com.taiyidu.taiyidufile.service.FileManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/file")
@RestController
public class FileManagerController {
    private final FileManagerService fileManagerService;
    @PostMapping("/uploadfile")
    public Result<FileUploadDto> uploadFile(@RequestParam("file") MultipartFile file,
                         @RequestParam(value = "bizType", defaultValue = "BOOK") String bizType) {
        log.info("uploadFile file: {}, bizType: {}", file.getOriginalFilename(), bizType);
        FileUploadDto fileUploadDto = fileManagerService.uploadFile(file, bizType);
        return Result.success(fileUploadDto);
    }
    @GetMapping("/showuploadlist")
    public Result<List<ShowDocFileDto>> showUploadList() {
        log.info("showUploadList id:{}", UserContext.getUserId());
        List<ShowDocFileDto> showDocFileDtos = fileManagerService.showUploadList();
        return Result.success(showDocFileDtos);
    }
}
