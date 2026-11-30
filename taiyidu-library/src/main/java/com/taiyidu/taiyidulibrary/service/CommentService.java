package com.taiyidu.taiyidulibrary.service;

import com.taiyidu.taiyidulibrary.domain.dto.SaveCommentDto;
import com.taiyidu.taiyidulibrary.domain.dto.ShowDocCommentDto;

import java.util.List;

public interface CommentService {
    List<ShowDocCommentDto> showComment(String docId);

    void saveComment(SaveCommentDto saveCommentDto);
}
