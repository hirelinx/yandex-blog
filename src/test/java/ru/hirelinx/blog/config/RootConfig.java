package ru.hirelinx.blog.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import ru.hirelinx.blog.mapper.CommentMapper;
import ru.hirelinx.blog.mapper.CommentMapperImpl;
import ru.hirelinx.blog.mapper.PostMapper;
import ru.hirelinx.blog.mapper.PostMapperImpl;


@TestConfiguration
public class RootConfig {
    @Bean
    public CommentMapper commentMapper() {
        return new CommentMapperImpl();
    }

    @Bean
    public PostMapper postMapper() {
        return new PostMapperImpl();
    }
}
