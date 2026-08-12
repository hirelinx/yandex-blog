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
import ru.hirelinx.blog.model.Comment;
import ru.hirelinx.blog.repository.CommentRepository;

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
public class CommentRepositoryTest {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @BeforeEach
    void setup() {
        JdbcTemplate jdbcTemplate = namedParameterJdbcTemplate.getJdbcTemplate();

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("""
                INSERT INTO posts (id, title, text, tags, likesCount)
                VALUES
                    (1, 'title1', 'text1', '["t1"]', 10),
                    (2, 'title2', 'text2', '["t2"]', 5)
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
    public void givenPostId_whenFindByPostId_thenReturnCommentsForPost() {
        var comments = commentRepository.findByPostId(1L);

        assertEquals(2, comments.size());
        assertTrue(comments.stream().allMatch(c -> c.getPostId().equals(1L)));
    }

    @Test
    public void givenExistingId_whenFindById_thenReturnComment() {
        var found = commentRepository.findById(1L);

        assertTrue(found.isPresent());
        assertEquals(1L, found.get().getId());
        assertEquals(1L, found.get().getPostId());
        assertEquals("text1-1", found.get().getText());
    }

    @Test
    public void givenMissingId_whenFindById_thenReturnEmpty() {
        assertTrue(commentRepository.findById(99L).isEmpty());
    }

    @Test
    public void givenComment_whenInsert_thenPersistAndReturnWithId() {
        var comment = comment(null, "fresh", 1L);

        var saved = commentRepository.insert(comment);

        assertTrue(saved.getId() != null && saved.getId() > 0);
        assertEquals("fresh", saved.getText());
        assertEquals(1L, saved.getPostId());
    }

    @Test
    public void givenExistingComment_whenSave_thenUpdateFields() {
        var existing = commentRepository.findById(1L).orElseThrow();
        existing.setText("updated");
        existing.setPostId(2L);

        var saved = commentRepository.save(existing);

        assertEquals(1L, saved.getId());
        assertEquals("updated", saved.getText());
        assertEquals(2L, saved.getPostId());

        var reloaded = commentRepository.findById(1L).orElseThrow();
        assertEquals("updated", reloaded.getText());
        assertEquals(2L, reloaded.getPostId());
    }

    @Test
    public void givenIdAndPostId_whenDeleteByIdAndPostId_thenCommentRemoved() {
        commentRepository.deleteByIdAndPostId(1L, 1L);

        assertTrue(commentRepository.findById(1L).isEmpty());
        assertEquals(1, commentRepository.findByPostId(1L).size());
    }

    @Test
    public void givenWrongPostId_whenDeleteByIdAndPostId_thenCommentRemains() {
        commentRepository.deleteByIdAndPostId(1L, 2L);

        assertTrue(commentRepository.findById(1L).isPresent());
    }

    private static Comment comment(Long id, String text, Long postId) {
        var comment = new Comment();
        comment.setId(id);
        comment.setText(text);
        comment.setPostId(postId);
        return comment;
    }
}
