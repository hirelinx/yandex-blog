package ru.hirelinx.blog.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import ru.hirelinx.blog.mapper.CommentMapper;
import ru.hirelinx.blog.mapper.PostMapper;
import ru.hirelinx.blog.repository.CommentRepository;
import ru.hirelinx.blog.repository.PostRepository;
import ru.hirelinx.blog.service.CommentService;
import ru.hirelinx.blog.service.CommentServiceImpl;
import ru.hirelinx.blog.service.PostService;
import ru.hirelinx.blog.service.PostServiceImpl;

@TestConfiguration
public class ServiceConfig {
    @Bean
    public PostService postService(PostRepository postRepository, PostMapper postMapper) {
        return new PostServiceImpl(postRepository, postMapper);
    }

    @Bean
    public CommentService commentService(CommentRepository commentRepository, CommentMapper commentMapper) {
        return new CommentServiceImpl(commentMapper, commentRepository);
    }
}
