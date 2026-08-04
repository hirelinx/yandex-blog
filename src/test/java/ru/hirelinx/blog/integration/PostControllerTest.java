package ru.hirelinx.blog.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.hirelinx.blog.YandexBlogApplication;
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.EditPostDto;
import ru.hirelinx.blog.dto.PostDto;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitConfig(classes = {YandexBlogApplication.class})
@TestPropertySource(locations = "classpath:test-application.properties")
@WebAppConfiguration
public class PostControllerTest {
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
                    (1, 'title1', 'text1', '["tags1", "tags2"]', 10),
                    (2, 'title2', 'text2', '["tags3"]', 5)
                """);
        jdbcTemplate.execute("""
                INSERT INTO comments(id, postId, text)
                VALUES
                    (1, 1, 'text1-1'),
                    (2, 1, 'text1-2'),
                    (3, 1, 'text1-3'),
                    (4, 2, 'text2-1'),
                    (5, 2, 'text2-2')
                """);
    }

    @Test
    public void givenSearchQuery_whenGetPosts_thenReturnPagedResults() throws Exception {
        var response = mockMvc.perform(get("/api/posts")
                        .param("search", "title")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode result = objectMapper.readTree(response);

        assertEquals(2, result.get("posts").size());
        assertFalse(result.get("hasPrev").asBoolean());
        assertFalse(result.get("hasNext").asBoolean());
        assertEquals(1L, result.get("lastPage").asLong());
    }

    @Test
    public void givenExistingId_whenGetPost_thenReturnPost() throws Exception {
        var response = mockMvc.perform(get("/api/posts/{id}", 1))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var post = objectMapper.readValue(response, PostDto.class);

        assertEquals(1L, post.id());
        assertEquals("title1", post.title());
        assertEquals("text1", post.text());
        assertEquals(List.of("tags1", "tags2"), List.copyOf(post.tags()));
        assertEquals(10L, post.likesCount());
        assertEquals(3L, post.commentsCount());
    }

    @Test
    public void givenMissingId_whenGetPost_thenReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/posts/{id}", 99))
                .andExpect(status().isNotFound());
    }

    @Test
    public void givenAddPostDto_whenPostPosts_thenCreateAndReturnPost() throws Exception {
        var body = new AddPostDto("new title", "new text", List.of("tagA", "tagB"));

        var response = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var created = objectMapper.readValue(response, PostDto.class);

        assertEquals("new title", created.title());
        assertEquals("new text", created.text());
        assertEquals(List.of("tagA", "tagB"), List.copyOf(created.tags()));
        assertTrue(created.id() != null && created.id() > 0);

        mockMvc.perform(get("/api/posts/{id}", created.id()))
                .andExpect(status().isOk());
    }

    @Test
    public void givenMatchingIds_whenPutPosts_thenUpdatePost() throws Exception {
        var body = new EditPostDto(1L, "updated title", "updated text", List.of("newTag"));

        var response = mockMvc.perform(put("/api/posts/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var updated = objectMapper.readValue(response, PostDto.class);

        assertEquals(1L, updated.id());
        assertEquals("updated title", updated.title());
        assertEquals("updated text", updated.text());
        assertEquals(List.of("newTag"), List.copyOf(updated.tags()));
    }

    @Test
    public void givenMismatchedIds_whenPutPosts_thenReturnBadRequest() throws Exception {
        var body = new EditPostDto(2L, "title", "text", List.of("tag"));

        mockMvc.perform(put("/api/posts/{id}", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void givenExistingId_whenDeletePosts_thenPostRemoved() throws Exception {
        mockMvc.perform(delete("/api/posts/{id}", 2))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/{id}", 2))
                .andExpect(status().isNotFound());
    }

    @Test
    public void givenExistingId_whenPostLike_thenReturnIncrementedLikes() throws Exception {
        var response = mockMvc.perform(post("/api/posts/{id}/likes", 1))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertEquals("11", response);
    }

    @Test
    public void givenImage_whenPutAndGetPostImage_thenRoundTripSucceeds() throws Exception {
        var content = "image-bytes".getBytes(StandardCharsets.UTF_8);
        var image = new MockMultipartFile("image", "photo.png", "image/png", content);

        mockMvc.perform(multipart("/api/posts/{id}/image", 1)
                        .file(image)
                        .with(request -> {
                            request.setMethod("PUT");
                            return request;
                        }))
                .andExpect(status().isOk());

        var mvcResult = mockMvc.perform(get("/api/posts/{id}/image", 1))
                .andExpect(status().isOk())
                .andReturn();

        assertEquals(MediaType.APPLICATION_OCTET_STREAM_VALUE, mvcResult.getResponse().getContentType());
        assertArrayEquals(content, mvcResult.getResponse().getContentAsByteArray());
    }

    @Test
    public void givenMissingImage_whenGetPostImage_thenReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/posts/{id}/image", 99))
                .andExpect(status().isNotFound());
    }
}
