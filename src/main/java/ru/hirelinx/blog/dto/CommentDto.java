package ru.hirelinx.blog.dto;

public record CommentDto (
    Long id,
    String text,
    Long postId
){}
