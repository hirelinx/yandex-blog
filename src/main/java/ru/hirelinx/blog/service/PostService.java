package ru.hirelinx.blog.service;


import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.EditPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.dto.SearchPostDto;

import java.util.Optional;

public interface PostService {
    SearchPostDto search(String search, Long pageNumber, Long pageSize);

    PostDto register(AddPostDto addPostDto);

    Optional<PostDto> retrieve(Long id);

    PostDto edit(EditPostDto editPostDto);

    void remove(Long id);

    Long incrementLikes(Long id);
}
