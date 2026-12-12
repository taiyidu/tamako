package com.taiyidu.taiyidulibrary.controller;

import com.taiyidu.taiyiducommon.constant.UserContext;
import com.taiyidu.taiyiducommon.result.Result;
import com.taiyidu.taiyidulibrary.domain.dto.ReadRecordDto;
import com.taiyidu.taiyidulibrary.domain.dto.ReadRecordQueryDto;
import com.taiyidu.taiyidulibrary.domain.dto.SaveReadRecordDto;
import com.taiyidu.taiyidulibrary.service.ReadRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/readrecord")
@RequiredArgsConstructor
public class ReadRecordController {

    private final ReadRecordService readRecordService;

    /** 保存 / 更新阅读进度 */
    @PostMapping("/save")
    public Result<Void> save(@RequestBody @Valid SaveReadRecordDto dto) {
        log.info("saveProgress: {}", dto);
        readRecordService.saveProgress(UserContext.getUserId(), dto);
        return Result.success();
    }

    /** 获取阅读进度，无记录返回 null */
    @GetMapping("/get")
    public Result<ReadRecordDto> get(@Valid ReadRecordQueryDto query) {
        log.info("getProgress: {}", query);
        return Result.success(
            readRecordService.getProgress(UserContext.getUserId(), query.getDocId())
        );
    }
}