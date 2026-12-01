package com.taiyidu.taiyidulibrary.task;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Index;
import com.taiyidu.taiyidulibrary.domain.dto.DocPageInfoDto;
import com.taiyidu.taiyidulibrary.domain.po.DocInfo;
import com.taiyidu.taiyidulibrary.mapper.DocInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class MyTask {
    @Autowired
    private Client client;
    @Value("${meilisearch.index}")
    private String indexName;
    private final DocInfoMapper docInfoMapper;

    /**
     * fixedRate：固定速率，每隔多久执行（不管上一次有没有跑完）
     * 单位ms，这里3秒
     */
    @Scheduled(fixedRate = 600000, initialDelay = 0)
    public void rateTask() {
        Index index = client.index(indexName);
        LambdaQueryWrapper<DocInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocInfo::getIsDeleted, 0);
        List<DocInfo> docInfos = docInfoMapper.selectList(queryWrapper);
        List<DocPageInfoDto> docPageInfoDtos = docInfos.stream().map(docInfo -> {
            return BeanUtil.copyProperties(docInfo, DocPageInfoDto.class);
        }).collect(Collectors.toList());
        String json = JSONUtil.toJsonStr(docPageInfoDtos);
        index.addDocuments(json, "id"); // "id" 是文档主键

        log.info("[Task] search data is being sync...");
    }
}
