package ru.hirelinx.blog.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.dto.SearchPostDto;
import ru.hirelinx.blog.service.PostService;

@Controller
@ResponseBody
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public SearchPostDto getPosts(
            @RequestParam("search") String search,
            @RequestParam("pageNumber") Long pageNumber,
            @RequestParam("pageSize") Long pageSize
            ) {
        return postService.search(search, pageNumber, pageSize);
    }

    @PostMapping
    public PostDto postPosts(
            @RequestBody AddPostDto addPostDto
            ) {
        return postService.register(addPostDto);
    }
}
