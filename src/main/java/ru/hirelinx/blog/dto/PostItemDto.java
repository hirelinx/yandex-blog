package ru.hirelinx.blog.dto;

import java.util.Collection;

public record PostItemDto (
        Long id,
        String title,
        String text,
        Collection<String> tags,
        Long likesCount,
        Long commentsCount
){}
