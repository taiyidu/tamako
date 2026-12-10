package com.taiyidu.taiyidulibrary.service;

import com.taiyidu.taiyidulibrary.domain.dto.DocPageInfoDto;
import com.taiyidu.taiyidulibrary.domain.dto.SaveDocInfoDto;

import java.util.List;

public interface DocInfoService {
    List<DocPageInfoDto> showNewDoc();

    List<DocPageInfoDto> showRecommendDoc();

    List<DocPageInfoDto> showFavoriteDoc();

    List<DocPageInfoDto> searcher(String keyword);

    void saveDocInfo(SaveDocInfoDto dto);
}
