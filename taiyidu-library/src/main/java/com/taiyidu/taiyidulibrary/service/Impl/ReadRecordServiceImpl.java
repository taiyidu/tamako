package com.taiyidu.taiyidulibrary.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taiyidu.taiyiducommon.annotation.ReadingPositionCacheable;
import com.taiyidu.taiyiducommon.annotation.ReadingPositionPersist;
import com.taiyidu.taiyidulibrary.domain.dto.ReadRecordDto;
import com.taiyidu.taiyidulibrary.domain.dto.SaveReadRecordDto;
import com.taiyidu.taiyidulibrary.domain.po.UserReadRecord;
import com.taiyidu.taiyidulibrary.mapper.ReadRecordMapper;
import com.taiyidu.taiyidulibrary.service.ReadRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReadRecordServiceImpl implements ReadRecordService {
    private final ReadRecordMapper readRecordMapper;
    /**
     * 保存阅读进度
     * @param userId 用户ID
     * @param dto 阅读进度数据传输对象
     */
    @Override
    @Transactional
    @ReadingPositionPersist(bookId = "#dto.docId", readerId = "#userId", progress = "#dto")
    public void saveProgress(Long userId, SaveReadRecordDto dto) {
//        LambdaQueryWrapper<UserReadRecord> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.eq(UserReadRecord::getUserId, userId).eq(UserReadRecord::getDocId, dto.getDocId());
//        UserReadRecord record = readRecordMapper.selectOne(queryWrapper);
//        if (record == null) {
//            record = new UserReadRecord();
//            BeanUtil.copyProperties(dto, record);
//            record.setUserId(userId);
//            record.setLastReadTime(LocalDateTime.now());
//            record.setCreateTime(LocalDateTime.now());
//            record.setUpdateTime(LocalDateTime.now());
//            record.setIsDeleted(0);
//            readRecordMapper.insert(record);
//        } else {
//            // 只覆盖本次带来的字段，避免 TXT 上报把 cfi 清空
//            if (dto.getCfi() != null) record.setCfi(dto.getCfi());
//            if (dto.getFraction() != null) record.setFraction(dto.getFraction());
//            if (dto.getScrollRatio() != null) record.setScrollRatio(dto.getScrollRatio());
//            if (dto.getFileUrl() != null) record.setFileUrl(dto.getFileUrl());
//            record.setLastReadTime(LocalDateTime.now());
//            readRecordMapper.updateById(record);
//        }
    }

    @Override
    @ReadingPositionCacheable(bookId = "#docId", readerId = "#userId")
    public ReadRecordDto getProgress(Long userId, Long docId) {
        LambdaQueryWrapper<UserReadRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserReadRecord::getUserId, userId).eq(UserReadRecord::getDocId, docId);
        UserReadRecord record = readRecordMapper.selectOne(queryWrapper);
        if (record == null){
            return null;
        }
        return BeanUtil.copyProperties(record, ReadRecordDto.class);
    }
}
