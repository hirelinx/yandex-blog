package ru.hirelinx.blog.dto;

public record AddCommentDto(
        String text,
        Long postId
) {
}
