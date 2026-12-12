package com.taiyidu.taiyidulibrary.task;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taiyidu.taiyiducommon.domain.dto.ReadRecordDto;
import com.taiyidu.taiyidulibrary.domain.po.UserReadRecord;
import com.taiyidu.taiyidulibrary.mapper.ReadRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 阅读进度同步任务
 * 作用：定时把 Redis 里的最新进度，批量搬运到 MySQL 数据库里
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ReadingPositionSyncTask {

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final ReadRecordMapper readRecordMapper; // 你自己的 Mapper

    /**
     * 每 30 秒执行一次同步
     * fixedDelay = 30000 意思是：上一次任务执行完毕，等 30 秒后再执行下一次
     */
    @Scheduled(fixedDelay = 30000)
    public void syncRedisToDatabase() {
        String dirtySetKey = "reading:pos:dirty";

        try {
            // 1. 点名：获取所有被打上“脏标记”的数据（例如 ["5:100", "6:200"]）
            Set<String> dirtyMembers = redis.opsForSet().members(dirtySetKey);
            if (dirtyMembers == null || dirtyMembers.isEmpty()) {
                log.info("当前没有需要同步的阅读进度数据");
                return; // 本子是空的，说明没人改数据，直接下班
            }
            log.info("当前有 {} 条阅读进度数据需要同步", dirtyMembers.size());

            List<UserReadRecord> updateList = new ArrayList<>();

            // 2. 查最新数据：遍历脏标记，去 Redis 拿最新数据
            for (String member : dirtyMembers) {
                // member 的格式是 "bookId:readerId"
                String[] parts = member.split(":");
                if (parts.length != 2) {
                    continue; // 防止有人乱塞数据导致数组越界
                }
                String bookIdStr = parts[0];
                String readerIdStr = parts[1];

                String redisKey = "reading:pos:book:" + bookIdStr;
                // 【修复】强转为 String，不要调 toString()，防止空指针
//                String json = (String) redis.opsForHash().get(redisKey, readerIdStr);
                Object object = redis.opsForHash().get(redisKey, readerIdStr);

                if (object != null ) {
//                    // 直接强转
//                    ReadRecordDto targetDto = (ReadRecordDto) object;
//                    UserReadRecord userReadRecord = BeanUtil.copyProperties(targetDto, UserReadRecord.class);
//                    userReadRecord.setLastReadTime(LocalDateTime.now());
//                    userReadRecord.setUserId(Long.parseLong(readerIdStr));
////                    userReadRecord.setDocId(Long.parseLong(bookIdStr));
//                    userReadRecord.setUpdateTime(LocalDateTime.now());
//                    updateList.add(userReadRecord);
                    try {
                        // 2. 转成 String
                        String json = object.toString();

                        // 3. 把 JSON 反序列化成你想要的 DTO 对象
                        ReadRecordDto targetDto = objectMapper.readValue(json, ReadRecordDto.class);

                        UserReadRecord userReadRecord = BeanUtil.copyProperties(targetDto, UserReadRecord.class);
                        userReadRecord.setUserId(Long.parseLong(readerIdStr));
                        // userReadRecord.setDocId(Long.parseLong(bookIdStr));
                        userReadRecord.setLastReadTime(LocalDateTime.now());
                        userReadRecord.setUpdateTime(LocalDateTime.now());

                        // 6. 加入待更新列表
                        updateList.add(userReadRecord);

                    } catch (Exception e) {
                        log.error("解析 Redis 进度数据失败, json={}", object.toString(), e);
                    }
                }

//                if (object != null) {
////                    // 把 JSON 转成你的实体类对象
////                    UserReadRecord pos = objectMapper.readValue(json, UserReadRecord.class);
////                    // 补齐 ID（因为 JSON 里可能没存 ID）
////                    pos.setDocId(Long.parseLong(bookIdStr));
////                    pos.setUserId(Long.parseLong(readerIdStr));
////                    updateList.add(pos);
//                    UserReadRecord pos = new UserReadRecord();
//                    pos.setDocId(Long.parseLong(bookIdStr));
//                    pos.setUserId(Long.parseLong(readerIdStr));
//                    pos.setCfi(json);
//                    pos.setUpdateTime(LocalDateTime.now());
//                    pos.setLastReadTime(LocalDateTime.now());
//                    updateList.add(pos);
//                }
            }

            // 3. 批量入库：把收集到的几十条数据，一次性写进数据库
            if (!updateList.isEmpty()) {
//
//                // 循环你收集到的每一条进度
//                for (UserReadRecord pos : updateList) {
//                    // 构建更新条件：where doc_id = ? and user_id = ?
//                    UpdateWrapper<UserReadRecord> updateWrapper = new UpdateWrapper<>();
//                    updateWrapper.eq("doc_id", pos.getDocId())
//                            .eq("user_id", pos.getUserId());
//
//                    // 执行更新（实体类里非空的字段会被更新）
//                    readRecordMapper.update(pos, updateWrapper);
//                }
//                log.info("成功同步阅读进度到数据库，共 {} 条", updateList.size());
                //如果数据库中没有直接Insert有的话就Update
                int i = readRecordMapper.batchInsertOrUpdate(updateList);
                if(i<updateList.size()){
                    log.warn("有 {} 个数据没有同步", updateList.size()-i);
                }
                log.info("成功同步阅读进度到数据库，共 {} 条", updateList.size());

            }

            // 4. 擦除标记：数据库写成功了，把本子上的这些名字擦掉
            for (String member : dirtyMembers) {
                redis.opsForSet().remove(dirtySetKey, member);
            }

        } catch (Exception e) {
            // 如果发生了异常（比如数据库突然断开），脏标记会保留在 Redis 里
            // 30 秒后的下一轮，程序会再次尝试获取并保存
            log.error("定时同步阅读进度到数据库发生异常", e);
        }
    }
}