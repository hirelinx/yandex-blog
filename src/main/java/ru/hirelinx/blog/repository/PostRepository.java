package ru.hirelinx.blog.repository;

import ru.hirelinx.blog.model.Post;

import java.util.List;

public interface PostRepository {
    List<Post> findByQuery(String query, Long pageNumber, Long pageSize);

    Long countByQuery(String query);

    Post insert(Post post);
}
