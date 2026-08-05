package ru.hirelinx.blog.model;

import lombok.Data;

import java.util.Collection;

@Data
public class Post {
    Long id;
    String title;
    String text;
    Collection<String> tags;
    Long likesCount;
    Long commentsCount;
}
