package ru.hirelinx.blog.service;


import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.dto.SearchPostDto;

public interface PostService {
    SearchPostDto search(String search, Long pageNumber, Long pageSize);

    PostDto register(AddPostDto addPostDto);
}
