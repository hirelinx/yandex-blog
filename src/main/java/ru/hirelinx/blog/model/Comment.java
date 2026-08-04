package ru.hirelinx.blog.model;

import lombok.Data;

@Data
public class Comment {
        Long id;
        String text;
        Long postId;
}
