package com.taiyidu.taiyidulibrary.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taiyidu.taiyiducommon.annotation.DistributedCacheEvict;
import com.taiyidu.taiyiducommon.annotation.DistributedCacheable;
import com.taiyidu.taiyiducommon.exception.BusinessException;
import com.taiyidu.taiyidulibrary.domain.dto.SaveCommentDto;
import com.taiyidu.taiyidulibrary.domain.dto.ShowDocCommentDto;
import com.taiyidu.taiyidulibrary.domain.po.DocComment;
import com.taiyidu.taiyidulibrary.mapper.CommentMapper;
import com.taiyidu.taiyidulibrary.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentServiceImpl implements CommentService {
    private final CommentMapper commentMapper;

    @Override
    @DistributedCacheable(
            cacheKey = "'taiyidulibrary:ShowDocCommentDto:' + #docId",
            lockKey = "'lock:taiyidulibrary:ShowDocCommentDto:' + #docId",
            ttlMinutes = 30,
            nullTtlMinutes = 2,
            waitTime = 100
    )
    public List<ShowDocCommentDto> showComment(String docId) {
        LambdaQueryWrapper<DocComment> docCommentLambdaQueryWrapper = new LambdaQueryWrapper<>();
        docCommentLambdaQueryWrapper.eq(DocComment::getDocId, docId);
        docCommentLambdaQueryWrapper.eq(DocComment::getStatus, 1);
        docCommentLambdaQueryWrapper.eq(DocComment::getIsDeleted, 0);
        List<DocComment> docComments = commentMapper.selectList(docCommentLambdaQueryWrapper);
        log.info("docComments: {}", docComments.toString());
        return BeanUtil.copyToList(docComments, ShowDocCommentDto.class);
    }

    @Override
    @DistributedCacheEvict(cacheKey = "'taiyidulibrary:ShowDocCommentDto:' + #saveCommentDto.docId")
    public void saveComment(SaveCommentDto saveCommentDto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new BusinessException("登录消息有误或者位置错误，请向管理员申报");
        }
        Long userId = Long.valueOf(auth.getPrincipal().toString()); // 拿网关传的 ID
        DocComment docComment = BeanUtil.copyProperties(saveCommentDto, DocComment.class);
        docComment.setUserId(userId);
        docComment.setCreateTime(LocalDateTime.now());
        docComment.setUpdateTime(LocalDateTime.now());
        docComment.setStatus(1);
        docComment.setIsDeleted(0);
        commentMapper.insert(docComment);
    }
}
