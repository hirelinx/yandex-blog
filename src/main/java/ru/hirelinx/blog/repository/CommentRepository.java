package ru.hirelinx.blog.repository;

import ru.hirelinx.blog.model.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    List<Comment> findByPostId(Long postId);

    Optional<Comment> findById(Long id);

    Comment insert(Comment comment);

    Comment save(Comment comment);

    void deleteByIdAndPostId(Long id, Long postId);
}
