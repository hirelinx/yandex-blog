package ru.hirelinx.blog.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import ru.hirelinx.blog.repository.CommentRepository;
import ru.hirelinx.blog.repository.PostRepository;
import ru.hirelinx.blog.repository.SqlLiteCommentRepository;
import ru.hirelinx.blog.repository.SqlLitePostRepository;

import javax.sql.DataSource;

@TestConfiguration
public class RealRepositoryConfig {

    @EventListener
    public void populate(ContextRefreshedEvent event) {
        DataSource dataSource = event.getApplicationContext().getBean(DataSource.class);

        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("schema.sql")); // Файл должен находиться в ресурсах
        populator.execute(dataSource);
    }

    @Bean
    public CommentRepository commentRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        return new SqlLiteCommentRepository(namedParameterJdbcTemplate);
    }

    @Bean
    public PostRepository postRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        return new SqlLitePostRepository(namedParameterJdbcTemplate);
    }
}
