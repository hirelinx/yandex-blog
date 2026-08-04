package ru.hirelinx.blog.config;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import ru.hirelinx.blog.repository.CommentRepository;
import ru.hirelinx.blog.repository.PostRepository;

@Configuration
@Profile("light")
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
