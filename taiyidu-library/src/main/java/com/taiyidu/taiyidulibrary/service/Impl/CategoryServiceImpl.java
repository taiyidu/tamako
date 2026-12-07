package com.taiyidu.taiyidulibrary.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.taiyidu.taiyiducommon.annotation.DistributedCacheable;
import com.taiyidu.taiyidulibrary.domain.dto.DocCategoryDto;
import com.taiyidu.taiyidulibrary.domain.po.DocCategory;
import com.taiyidu.taiyidulibrary.mapper.CategoryMapper;
import com.taiyidu.taiyidulibrary.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {
    private final CategoryMapper categoryMapper;

    /**
     * 在添加新书的时候向书库展示分类列表
     * @return 分类列表
     */
    @Override
    @DistributedCacheable(
            cacheKey = "'taiyidulibrary:DocCategoryDto:showCategoryList'",
            lockKey = "'lock:taiyidulibrary:DocCategoryDto:showCategoryList'",
            ttlMinutes = 30,
            nullTtlMinutes = 2,
            waitTime = 100
    )
    public List<DocCategoryDto> showCategoryList() {
        List<DocCategory> docCategories = categoryMapper.selectList(null);
        return BeanUtil.copyToList(docCategories, DocCategoryDto.class);
    }
}
