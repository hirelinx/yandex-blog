package ru.hirelinx.blog.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import ru.hirelinx.blog.config.props.DbConfigProps;
import ru.hirelinx.blog.repository.CommentRepository;
import ru.hirelinx.blog.repository.PostRepository;
import ru.hirelinx.blog.repository.SqlLiteCommentRepository;
import ru.hirelinx.blog.repository.SqlLitePostRepository;

import javax.sql.DataSource;

@Configuration
@Profile("light")
@Import(DbConfigProps.class)
public class RealRepositoryConfig {
    @Bean
    public DataSource dataSource(
            // Настройки соединения возьмём из Environment
            @Autowired DbConfigProps dbConfigProps
    ) throws ClassNotFoundException {
        Class.forName(dbConfigProps.driver());

        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setUrl(dbConfigProps.url());
        dataSource.setUsername(dbConfigProps.username());
        dataSource.setPassword(dbConfigProps.password());

        return dataSource;
    }

    @Bean
    public NamedParameterJdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }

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
