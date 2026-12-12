package com.taiyidu.taiyidulibrary.service;

import com.taiyidu.taiyidulibrary.domain.dto.ReadRecordDto;
import com.taiyidu.taiyidulibrary.domain.dto.SaveReadRecordDto;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

public interface ReadRecordService {
    void saveProgress(Long userId, @Valid SaveReadRecordDto dto);

    ReadRecordDto getProgress(Long userId, @NotNull(message = "文档ID不能为空") Long docId);
}
