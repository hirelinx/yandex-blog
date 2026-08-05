package ru.hirelinx.blog.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.hirelinx.blog.YandexBlogApplication;
import ru.hirelinx.blog.dto.AddCommentDto;
import ru.hirelinx.blog.dto.CommentDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitConfig(classes = {YandexBlogApplication.class})
@TestPropertySource(locations = "classpath:test-application.properties")
@WebAppConfiguration
public class PostCommentControllerTest {
    @Autowired
    private WebApplicationContext wac;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private MockMvc mockMvc;
    private JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
        jdbcTemplate = namedParameterJdbcTemplate.getJdbcTemplate();

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("""
                INSERT INTO posts (id, title, text, tags, likesCount)
                VALUES
                    (1, 'title1', 'text1', '["tags1"]', 10),
                    (2, 'title2', 'text2', '["tags2"]', 5)
                """);
        jdbcTemplate.execute("""
                INSERT INTO comments(id, postId, text)
                VALUES
                    (1, 1, 'text1-1'),
                    (2, 1, 'text1-2'),
                    (3, 2, 'text2-1')
                """);
    }

    @Test
    public void givenPostId_whenGetComments_thenReturnCommentsForPost() throws Exception {
        var response = mockMvc.perform(get("/api/posts/{postId}/comments", 1))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<CommentDto> comments = objectMapper.readValue(response, new TypeReference<>() {});

        assertEquals(2, comments.size());
        assertTrue(comments.stream().allMatch(c -> c.postId().equals(1L)));
    }

    @Test
    public void givenExistingId_whenGetComment_thenReturnComment() throws Exception {
        var response = mockMvc.perform(get("/api/posts/{postId}/comments/{id}", 1, 1))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var comment = objectMapper.readValue(response, CommentDto.class);

        assertEquals(1L, comment.id());
        assertEquals(1L, comment.postId());
        assertEquals("text1-1", comment.text());
    }

    @Test
    public void givenMissingId_whenGetComment_thenReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/posts/{postId}/comments/{id}", 1, 99))
                .andExpect(status().isNotFound());
    }

    @Test
    public void givenMatchingPostId_whenPostComments_thenCreateComment() throws Exception {
        var body = new AddCommentDto("new comment", 1L);

        var response = mockMvc.perform(post("/api/posts/{postId}/comments", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var created = objectMapper.readValue(response, CommentDto.class);

        assertEquals("new comment", created.text());
        assertEquals(1L, created.postId());
        assertTrue(created.id() != null && created.id() > 0);
    }

    @Test
    public void givenMismatchedPostId_whenPostComments_thenReturnBadRequest() throws Exception {
        var body = new AddCommentDto("new comment", 2L);

        mockMvc.perform(post("/api/posts/{postId}/comments", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void givenMatchingIds_whenPutComments_thenUpdateComment() throws Exception {
        var body = new CommentDto(1L, "updated text", 1L);

        var response = mockMvc.perform(put("/api/posts/{postId}/comments/{id}", 1, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var updated = objectMapper.readValue(response, CommentDto.class);

        assertEquals(1L, updated.id());
        assertEquals("updated text", updated.text());
        assertEquals(1L, updated.postId());
    }

    @Test
    public void givenMismatchedIds_whenPutComments_thenReturnBadRequest() throws Exception {
        var body = new CommentDto(2L, "text", 1L);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", 1, 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void givenMissingComment_whenPutComments_thenReturnNotFound() throws Exception {
        var body = new CommentDto(99L, "text", 1L);

        mockMvc.perform(put("/api/posts/{postId}/comments/{id}", 1, 99)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void givenExistingId_whenDeleteComments_thenCommentRemoved() throws Exception {
        mockMvc.perform(delete("/api/posts/{postId}/comments/{id}", 1, 1))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{postId}/comments/{id}", 1, 1))
                .andExpect(status().isNotFound());
    }
}
