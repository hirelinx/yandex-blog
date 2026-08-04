package ru.hirelinx.blog.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.EditPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.dto.SearchPostDto;
import ru.hirelinx.blog.exception.NoSuchFileException;
import ru.hirelinx.blog.service.FilesService;
import ru.hirelinx.blog.service.PostService;

@Controller
@ResponseBody
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;
    private final FilesService filesService;

    public PostController(PostService postService, FilesService filesService) {
        this.postService = postService;
        this.filesService = filesService;
    }

    @GetMapping
    public SearchPostDto getPosts(
            @RequestParam("search") String search,
            @RequestParam("pageNumber") Long pageNumber,
            @RequestParam("pageSize") Long pageSize
            ) {
        return postService.search(search, pageNumber, pageSize);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPost(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.of(postService.retrieve(id));
    }

    @PostMapping
    public PostDto postPosts(
            @RequestBody AddPostDto addPostDto
            ) {
        return postService.register(addPostDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDto> putPosts(
            @RequestBody EditPostDto editPostDto,
            @PathVariable("id") Long id
    ) {
        if (!editPostDto.id().equals(id)) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok().body(postService.edit(editPostDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePosts(
            @PathVariable("id") Long id
    ) {
        postService.remove(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/likes")
    public Long postLike(
            @PathVariable("id") Long id
    ) {
        return postService.incrementLikes(id);
    }

    @PutMapping("/{id}/image")
    public ResponseEntity<?> putPostImage(@RequestParam("image") MultipartFile multipartFile, @PathVariable("id") Long id) {
        filesService.upload( multipartFile, id+ ".png");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> getPostImage(@PathVariable("id") Long id) {
        Resource file = filesService.download(id + ".png");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file);
    }

    @ExceptionHandler(NoSuchFileException.class)
    public ResponseEntity<?> handleNoSuchFileException(NoSuchFileException e) {
        return ResponseEntity.notFound().build();
    }

}
