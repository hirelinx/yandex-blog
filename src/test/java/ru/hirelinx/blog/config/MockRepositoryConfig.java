package ru.hirelinx.blog.config;

import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import ru.hirelinx.blog.repository.CommentRepository;
import ru.hirelinx.blog.repository.PostRepository;

@TestConfiguration
public class MockRepositoryConfig {
    @Bean
    public CommentRepository commentRepository() {
        return Mockito.mock(CommentRepository.class);
    }

    @Bean
    public PostRepository postRepository() {
        return Mockito.mock(PostRepository.class);
    }
}
