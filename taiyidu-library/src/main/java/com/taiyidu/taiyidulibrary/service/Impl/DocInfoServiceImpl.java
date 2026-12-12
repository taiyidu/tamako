package com.taiyidu.taiyidulibrary.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.SearchRequest;
import com.meilisearch.sdk.model.Searchable;
import com.taiyidu.taiyiducommon.annotation.DistributedCacheable;
import com.taiyidu.taiyiducommon.constant.UserContext;
import com.taiyidu.taiyiducommon.exception.BusinessException;
import com.taiyidu.taiyidulibrary.domain.dto.DocPageInfoDto;
import com.taiyidu.taiyidulibrary.domain.dto.SaveDocInfoDto;
import com.taiyidu.taiyidulibrary.domain.po.DocFavorite;
import com.taiyidu.taiyidulibrary.domain.po.DocInfo;
import com.taiyidu.taiyidulibrary.mapper.DocFavoriteMapper;
import com.taiyidu.taiyidulibrary.mapper.DocInfoMapper;
import com.taiyidu.taiyidulibrary.service.DocInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.print.Doc;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocInfoServiceImpl implements DocInfoService{
    private final DocInfoMapper docInfoMapper;
    private final DocFavoriteMapper docFavoriteMapper;
    @Autowired
    private Client client;
    @Value("${meilisearch.index}")
    private String indexName;
    /**
     * 新书榜单展示
     * @return List<DocPageInfoDto> 展示dto的list
     * key的命名格式是  业务模块:数据类型:唯一标识
     * sync 在这里的作用是防止缓存击穿，即在在大量的请求进来的时候这个时候的缓存刚好过期，这个时候每一个请求都会查询数据库，但是数据库的查询需要时间
     * 字这个时间里，所有的请求竟来都需要进行处理，直接压死后端，这个时候我使用 sync 让一个线程去查询数据，但是实际上在多个服务共同去处理的时候这个还
     * 是会让多个线程去空转，所以我后面得改造一下使用redisson入解决这个问题
     *
     * 现在上面的问题已经解决，现在没有什么问题了
     */
    @Override
//    @Cacheable(value = "taiyidulibrary:DocPageInfoDto",
//            key = CacheConstants.NEW_DOC_KEY,
//            sync = true)
    @DistributedCacheable(
            cacheKey = "'taiyidulibrary:DocPageInfoDto:showNewDoc'",
            lockKey = "'lock:taiyidulibrary:DocPageInfoDto:showNewDoc'",
            ttlMinutes = 30,
            nullTtlMinutes = 2,
            waitTime = 100
    )
    public List<DocPageInfoDto> showNewDoc() {
        LambdaQueryWrapper<DocInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(DocInfo::getCreateTime);
        queryWrapper.last("LIMIT 40");
        queryWrapper.eq(DocInfo::getAuditStatus, 1);
        queryWrapper.eq(DocInfo::getIsDeleted, 0);
        List<DocInfo> docInfos = docInfoMapper.selectList(queryWrapper);
        //转换 DTO 并返回
        return BeanUtil.copyToList(docInfos, DocPageInfoDto.class);
    }

    /**
     * 推荐榜单展示
     * @return List<DocPageInfoDto> 展示dto的list
     */
    @Override
    @DistributedCacheable(
            cacheKey = "'taiyidulibrary:DocPageInfoDto:showRecommendDoc'",
            lockKey = "'lock:taiyidulibrary:DocPageInfoDto:showRecommendDoc'",
            ttlMinutes = 30,
            nullTtlMinutes = 2,
            waitTime = 100
    )
    public List<DocPageInfoDto> showRecommendDoc() {
        LambdaQueryWrapper<DocInfo> docInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
        docInfoLambdaQueryWrapper.orderByDesc(DocInfo::getViewCount); // 假设你的表里有 view_count 字段
        docInfoLambdaQueryWrapper.last("LIMIT 40");
        docInfoLambdaQueryWrapper.eq(DocInfo::getAuditStatus, 1);
        docInfoLambdaQueryWrapper.eq(DocInfo::getIsDeleted, 0);
        List<DocInfo> docInfos = docInfoMapper.selectList(docInfoLambdaQueryWrapper);
        return BeanUtil.copyToList(docInfos, DocPageInfoDto.class);
    }

    /**
     * 展示喜欢的书籍的集合
     * @return List<DocPageInfoDto> 展示dto的list
     */
    @Override
    public List<DocPageInfoDto> showFavoriteDoc() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new BusinessException("登录消息有误或者位置错误，请向管理员申报");
        }
        String userId = (String) auth.getPrincipal(); // 拿网关传的 ID
        LambdaQueryWrapper<DocFavorite> docFavoriteLambdaQueryWrapper = new LambdaQueryWrapper<>();
        docFavoriteLambdaQueryWrapper.eq(DocFavorite::getUserId, userId);
        List<DocFavorite> docFavoritesList = docFavoriteMapper.selectList(docFavoriteLambdaQueryWrapper);
        List<Long> docIds = docFavoritesList.stream().map(DocFavorite::getDocId).collect(Collectors.toList());
//        List<DocInfo> docInfos = Collections.emptyList();
        if (docIds.isEmpty()) {
//            docInfos = docInfoMapper.selectBatchIds(docIds);
            throw new BusinessException(200,"你的书架上好像没有书籍呢");
        }
        List<DocInfo> docInfos = docInfoMapper.selectBatchIds(docIds);
        return BeanUtil.copyToList(docInfos, DocPageInfoDto.class);
    }

    @Override
    public List<DocPageInfoDto> searcher(String keyword) {
        SearchRequest.SearchRequestBuilder builder = SearchRequest.builder();
//        builder.page(page);
//        builder.hitsPerPage(size);

        // 关键词
        if (StrUtil.isNotBlank(keyword)) {
            builder.q(keyword);
        }

//        // 分类筛选（前提是该字段已设为 filterableAttributes）
//        if (StrUtil.isNotBlank(category)) {
//            builder.filter(new String[]{"category = " + category});
//        }

//        // 价格排序（前提是该字段已设为 sortableAttributes）
//        if (order == 0) {
//            builder.sort(new String[]{"price:asc"});
//        } else if (order == 1) {
//            builder.sort(new String[]{"price:desc"});
//        }

        Searchable result = client.index(indexName).search(builder.build());
        List<DocPageInfoDto> docPageInfoDtos = result.getHits().stream().map(
                docPageInfoDto -> BeanUtil.mapToBean(docPageInfoDto, DocPageInfoDto.class, false))
                .collect(Collectors.toList());
        return docPageInfoDtos;
    }

    /**
     * 现在保存的时候默认的设置的状态不是发布的状态
     * @param dto 保存的dto
     */
    @Override
    public void saveDocInfo(SaveDocInfoDto dto) {
        DocInfo docInfo = new DocInfo();
        BeanUtils.copyProperties(dto, docInfo);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new BusinessException("登录消息有误或者位置错误，请向管理员申报");
        }
        String userId = (String) auth.getPrincipal(); // 拿网关传的 ID
        docInfo.setUploaderId(UserContext.getUserId());
        docInfo.setFileSize(0L);
        docInfo.setDownloadCount(0L);
        docInfo.setCollectCount(0);
        //TODO 仙子啊是测试状态就直接将提交状态改成已提交
        docInfo.setAuditStatus(1);
        docInfo.setViewCount(0L);
        docInfo.setIsDeleted(0);
        docInfo.setCreateTime(LocalDateTime.now());
        docInfo.setUpdateTime(LocalDateTime.now());
        docInfoMapper.insert(docInfo);
    }
}
