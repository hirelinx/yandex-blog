package ru.hirelinx.blog.repository;

import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {
    List<Post> findByQuery(String query, Long pageNumber, Long pageSize);

    Long countByQuery(String query);

    Post insert(Post post);

    Optional<Post> findById(Long id);

    Post save(Post post);

    void deleteById(Long id);
}
