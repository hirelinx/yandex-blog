package ru.hirelinx.blog.dto;

import java.util.Collection;

public record AddPostDto (
        String title,
        String text,
        Collection<String> tags
) {}
