package ru.hirelinx.blog.integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.hirelinx.blog.config.RealRepositoryConfig;
import ru.hirelinx.blog.config.RootConfig;
import ru.hirelinx.blog.config.ServiceConfig;
import ru.hirelinx.blog.model.Post;
import ru.hirelinx.blog.repository.PostRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@TestPropertySource(locations = "classpath:test-application.properties")
@TestPropertySource(locations = "classpath:application.properties")
@ContextHierarchy({
        @ContextConfiguration(name = "root", classes = RootConfig.class),
        @ContextConfiguration(name = "realRepo", classes = RealRepositoryConfig.class),
        @ContextConfiguration(name = "service", classes = ServiceConfig.class)
})
@ActiveProfiles("light")
public class PostRepositoryTest {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setup() {
        jdbcTemplate = namedParameterJdbcTemplate.getJdbcTemplate();

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("""
                INSERT INTO posts (id, title, text, tags, likesCount)
                VALUES
                    (1, 'Spring tips', 'text1', '["java", "spring"]', 10),
                    (2, 'Other post', 'text2', '["misc"]', 5),
                    (3, 'Spring boot', 'text3', '["java"]', 7)
                """);
        jdbcTemplate.execute("""
                INSERT INTO comments(id, postId, text)
                VALUES
                    (1, 1, 'c1'),
                    (2, 1, 'c2'),
                    (3, 3, 'c3')
                """);
    }

    @Test
    public void givenQuery_whenFindByQuery_thenReturnMatchingPostsWithPaging() {
        var page1 = postRepository.findByQuery("spring", 1L, 1L);
        var page2 = postRepository.findByQuery("spring", 2L, 1L);

        assertEquals(1, page1.size());
        assertEquals(1, page2.size());
        assertTrue(page1.getFirst().getTitle().toLowerCase().contains("spring"));
        assertTrue(page2.getFirst().getTitle().toLowerCase().contains("spring"));
        assertTrue(!page1.getFirst().getId().equals(page2.getFirst().getId()));
    }

    @Test
    public void givenQuery_whenCountByQuery_thenReturnMatchCount() {
        assertEquals(2L, postRepository.countByQuery("spring"));
        assertEquals(0L, postRepository.countByQuery("missing"));
    }

    @Test
    public void givenPost_whenInsert_thenPersistAndReturnWithId() {
        var post = post("New title", "new text", List.of("tagA", "tagB"), 0L);

        var saved = postRepository.insert(post);

        assertTrue(saved.getId() != null && saved.getId() > 0);
        assertEquals("New title", saved.getTitle());
        assertEquals("new text", saved.getText());
        assertEquals(List.of("tagA", "tagB"), List.copyOf(saved.getTags()));
        assertEquals(0L, saved.getLikesCount());
    }

    @Test
    public void givenExistingId_whenFindById_thenReturnPostWithCommentsCount() {
        var found = postRepository.findById(1L);

        assertTrue(found.isPresent());
        assertEquals("Spring tips", found.get().getTitle());
        assertEquals(List.of("java", "spring"), List.copyOf(found.get().getTags()));
        assertEquals(10L, found.get().getLikesCount());
        assertEquals(2L, found.get().getCommentsCount());
    }

    @Test
    public void givenMissingId_whenFindById_thenReturnEmpty() {
        assertTrue(postRepository.findById(99L).isEmpty());
    }

    @Test
    public void givenExistingPost_whenSave_thenUpdateFields() {
        var existing = postRepository.findById(1L).orElseThrow();
        existing.setTitle("Updated");
        existing.setText("updated text");
        existing.setTags(new ArrayList<>(List.of("new")));
        existing.setLikesCount(42L);

        var saved = postRepository.save(existing);

        assertEquals(1L, saved.getId());
        assertEquals("Updated", saved.getTitle());
        assertEquals("updated text", saved.getText());
        assertEquals(List.of("new"), List.copyOf(saved.getTags()));
        assertEquals(42L, saved.getLikesCount());

        var reloaded = postRepository.findById(1L).orElseThrow();
        assertEquals("Updated", reloaded.getTitle());
        assertEquals(42L, reloaded.getLikesCount());
    }

    @Test
    public void givenExistingId_whenDeleteById_thenPostRemoved() {
        postRepository.deleteById(2L);

        assertTrue(postRepository.findById(2L).isEmpty());
    }

    private static Post post(String title, String text, List<String> tags, Long likesCount) {
        var post = new Post();
        post.setTitle(title);
        post.setText(text);
        post.setTags(new ArrayList<>(tags));
        post.setLikesCount(likesCount);
        return post;
    }
}
