package ru.hirelinx.blog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hirelinx.blog.dto.AddCommentDto;
import ru.hirelinx.blog.dto.CommentDto;
import ru.hirelinx.blog.exception.NoSuchCommentException;
import ru.hirelinx.blog.service.CommentService;

import java.util.List;


@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class PostCommentController {
    private final CommentService commentService;

    public PostCommentController(CommentService commentService) {
        this.commentService = commentService;
    }


    @GetMapping
    public List<CommentDto> getComments(
            @PathVariable("postId") Long postId
    ) {
        return commentService.retrieveAll(postId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentDto> getComment(
            @PathVariable("postId") Long postId,
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.of(commentService.retrieve(id, postId));
    }

    @PostMapping
    public ResponseEntity<CommentDto> postComments(
            @PathVariable("postId") Long postId,
            @RequestBody AddCommentDto addCommentDto
    ) {
        if (!postId.equals(addCommentDto.postId())) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().body(commentService.register(addCommentDto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentDto> putComments(
            @PathVariable("postId") Long postId,
            @RequestBody CommentDto editCommentDto,
            @PathVariable("id") Long id
    ) {
        if (!editCommentDto.id().equals(id)) {
            return ResponseEntity.badRequest().build();
        }
//        Отмена из-за бага фронтэнда
//        if (!postId.equals(editCommentDto.postId())) {
//            return ResponseEntity.badRequest().build();
//        }

        return ResponseEntity.ok().body(commentService.edit(editCommentDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComments(
            @PathVariable("postId") Long postId,
            @PathVariable("id") Long id
    ) {
        commentService.remove(id, postId);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(NoSuchCommentException.class)
    public ResponseEntity<?> handleNoSuchCommentException(NoSuchCommentException e) {
        return ResponseEntity.notFound().build();
    }
}
