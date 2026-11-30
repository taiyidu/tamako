package com.taiyidu.taiyidulibrary.controller;

import com.taiyidu.taiyiducommon.result.Result;
import com.taiyidu.taiyidulibrary.domain.dto.SaveCommentDto;
import com.taiyidu.taiyidulibrary.domain.dto.ShowDocCommentDto;
import com.taiyidu.taiyidulibrary.service.CommentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RequestMapping("/comment")
@RequiredArgsConstructor
@RestController
public class CommentController {
    private final CommentService commentService;
    @GetMapping("/showcomment")
    public Result<List<ShowDocCommentDto>> showComment(@RequestParam String docId) {
        log.info("Getting comment for document ID: {}", docId);
        return Result.success(commentService.showComment(docId));
    }
    @PostMapping("/savecomment")
    public Result saveComment(@RequestBody SaveCommentDto saveCommentDto) {
        log.info("Saving comment for document ID: {}", saveCommentDto.getDocId());
        commentService.saveComment(saveCommentDto);
        return Result.success();
    }
}
