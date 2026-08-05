package ru.hirelinx.blog.unit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import ru.hirelinx.blog.config.MockRepositoryConfig;
import ru.hirelinx.blog.config.RootConfig;
import ru.hirelinx.blog.config.ServiceConfig;
import ru.hirelinx.blog.dto.AddCommentDto;
import ru.hirelinx.blog.dto.CommentDto;
import ru.hirelinx.blog.exception.NoSuchCommentException;
import ru.hirelinx.blog.mapper.CommentMapper;
import ru.hirelinx.blog.model.Comment;
import ru.hirelinx.blog.repository.CommentRepository;
import ru.hirelinx.blog.service.CommentService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith({SpringExtension.class, MockitoExtension.class})
@ContextHierarchy({
        @ContextConfiguration(name = "root", classes = RootConfig.class),
        @ContextConfiguration(name = "mockRepo", classes = MockRepositoryConfig.class),
        @ContextConfiguration(name = "service", classes = ServiceConfig.class)
})
@ActiveProfiles("light")
public class CommentServiceTest {
    @Autowired
    private CommentService commentService;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CommentRepository commentRepository;

    @AfterEach
    public void resetMocks() {
        Mockito.reset(commentRepository);
    }

    @Test
    public void givenPostId_whenRetrieveAll_thenReturnMappedDtos() {
        var postId = 10L;
        var first = comment(1L, "first", postId);
        var second = comment(2L, "second", postId);
        var expected = List.of(first, second);

        Mockito.when(commentRepository.findByPostId(postId)).thenReturn(expected);

        var retrieved = commentService.retrieveAll(postId);

        assertEquals(expected.stream().map(commentMapper::toCommentDto).toList(), retrieved);
    }

    @Test
    public void givenExistingId_whenRetrieve_thenReturnCommentDto() {
        var id = 1L;
        var postId = 10L;
        var existing = comment(id, "text", postId);

        Mockito.when(commentRepository.findById(id)).thenReturn(Optional.of(existing));

        var retrieved = commentService.retrieve(id, postId);

        assertTrue(retrieved.isPresent());
        assertEquals(commentMapper.toCommentDto(existing), retrieved.get());
    }

    @Test
    public void givenMissingId_whenRetrieve_thenReturnEmpty() {
        var id = 99L;
        var postId = 10L;

        Mockito.when(commentRepository.findById(id)).thenReturn(Optional.empty());

        var retrieved = commentService.retrieve(id, postId);

        assertTrue(retrieved.isEmpty());
    }

    @Test
    public void givenAddCommentDto_whenRegister_thenReturnSavedComment() {
        var addCommentDto = new AddCommentDto("text", 10L);
        var comment = commentMapper.toComment(addCommentDto);
        var commentWithId = commentMapper.toComment(addCommentDto);
        commentWithId.setId(1L);

        Mockito.when(commentRepository.insert(comment)).thenReturn(commentWithId);

        var saved = commentService.register(addCommentDto);

        assertEquals(commentMapper.toCommentDto(commentWithId), saved);
    }

    @Test
    public void givenExistingComment_whenEdit_thenReturnUpdatedDto() {
        var id = 1L;
        var existing = comment(id, "old text", 10L);
        var editCommentDto = new CommentDto(id, "new text", 10L);

        Mockito.when(commentRepository.findById(id)).thenReturn(Optional.of(existing));
        Mockito.when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var edited = commentService.edit(editCommentDto);

        assertEquals(commentMapper.toCommentDto(existing), edited);
        assertEquals("new text", existing.getText());
        Mockito.verify(commentRepository).save(existing);
    }

    @Test
    public void givenMissingComment_whenEdit_thenThrowNoSuchCommentException() {
        var id = 99L;
        var editCommentDto = new CommentDto(id, "text", 10L);

        Mockito.when(commentRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchCommentException.class, () -> commentService.edit(editCommentDto));
        Mockito.verify(commentRepository, Mockito.never()).save(any(Comment.class));
    }

    @Test
    public void givenIdAndPostId_whenRemove_thenDeleteByIdAndPostIdCalled() {
        var id = 1L;
        var postId = 10L;

        commentService.remove(id, postId);

        Mockito.verify(commentRepository).deleteByIdAndPostId(eq(id), eq(postId));
    }

    private static Comment comment(Long id, String text, Long postId) {
        var comment = new Comment();
        comment.setId(id);
        comment.setText(text);
        comment.setPostId(postId);
        return comment;
    }
}
