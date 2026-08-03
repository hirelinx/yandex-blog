package ru.hirelinx.blog.dto;

import java.util.Collection;

public record EditPostDto(
        Long id,
        String title,
        String text,
        Collection<String> tags
){}
