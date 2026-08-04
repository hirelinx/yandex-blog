package ru.hirelinx.blog.service;

import ru.hirelinx.blog.dto.AddCommentDto;
import ru.hirelinx.blog.dto.CommentDto;

import java.util.List;
import java.util.Optional;

public interface CommentService {
    List<CommentDto> retrieveAll(Long postId);

    Optional<CommentDto> retrieve(Long id, Long postId);

    CommentDto register(AddCommentDto addCommentDto);

    CommentDto edit(CommentDto editCommentDto);

    void remove(Long id, Long postId);
}
