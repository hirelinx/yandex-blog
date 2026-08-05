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
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.EditPostDto;
import ru.hirelinx.blog.dto.SearchPostDto;
import ru.hirelinx.blog.exception.NoSuchPostException;
import ru.hirelinx.blog.mapper.PostMapper;
import ru.hirelinx.blog.model.Post;
import ru.hirelinx.blog.repository.PostRepository;
import ru.hirelinx.blog.service.PostService;

import java.util.ArrayList;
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
public class PostServiceTest {
    @Autowired
    private PostService postService;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostRepository postRepository;

    @AfterEach
    public void resetMocks() {
        Mockito.reset(postRepository);
    }

    @Test
    public void givenQueryWithPaging_whenSearchPosts_thenReturnExpectedDto() {
        var query = "title";
        var pageSize = 2L;
        var pageNumber = 1L;

        var f = post(1L, "title", "text", List.of("tag1", "tag2"), 10L, 5L);
        var s = post(2L, "title", "text", List.of("tag1", "tag2"), 10L, 5L);
        var expected = List.of(f, s);

        var expectedDto = new SearchPostDto(expected.stream().map(postMapper::toPostDto).toList(), 2L, pageSize, pageNumber);

        Mockito.when(postRepository.findByQuery(query, pageNumber, pageSize)).thenReturn(expected);
        Mockito.when(postRepository.countByQuery(query)).thenReturn(2L);

        var searched = postService.search(query, pageNumber, pageSize);

        assertEquals(expectedDto, searched);
    }

    @Test
    public void givenAddPostDto_whenRegisterPost_thenReturnSavedPost() {
        AddPostDto addPostDto = new AddPostDto("title", "text", List.of("tag1", "tag2"));
        var post = postMapper.toPost(addPostDto);
        var postWithId = postMapper.toPost(addPostDto);
        var id = 0L;
        postWithId.setId(id);

        var expectedDto = postMapper.toPostDto(postWithId);

        Mockito.when(postRepository.insert(post)).thenReturn(postWithId);

        var savedPost = postService.register(addPostDto);

        assertEquals(expectedDto, savedPost);
    }

    @Test
    public void givenExistingId_whenRetrievePost_thenReturnPostDto() {
        var id = 1L;
        var existing = post(id, "title", "text", List.of("tag1", "tag2"), 10L, 5L);
        var expectedDto = postMapper.toPostDto(existing);

        Mockito.when(postRepository.findById(id)).thenReturn(Optional.of(existing));

        var retrieved = postService.retrieve(id);

        assertTrue(retrieved.isPresent());
        assertEquals(expectedDto, retrieved.get());
    }

    @Test
    public void givenMissingId_whenRetrievePost_thenReturnEmpty() {
        var id = 99L;

        Mockito.when(postRepository.findById(id)).thenReturn(Optional.empty());

        var retrieved = postService.retrieve(id);

        assertTrue(retrieved.isEmpty());
    }

    @Test
    public void givenExistingPost_whenEditPost_thenReturnUpdatedDto() {
        var id = 1L;
        var existing = post(id, "old title", "old text", new ArrayList<>(List.of("old")), 10L, 5L);
        var editPostDto = new EditPostDto(id, "new title", "new text", List.of("tag1", "tag2"));

        Mockito.when(postRepository.findById(id)).thenReturn(Optional.of(existing));
        Mockito.when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var edited = postService.edit(editPostDto);

        assertEquals(postMapper.toPostDto(existing), edited);
        assertEquals("new title", existing.getTitle());
        assertEquals("new text", existing.getText());
        assertEquals(List.of("tag1", "tag2"), existing.getTags());
        Mockito.verify(postRepository).save(existing);
    }

    @Test
    public void givenMissingPost_whenEditPost_thenThrowNoSuchPostException() {
        var id = 99L;
        var editPostDto = new EditPostDto(id, "title", "text", List.of("tag"));

        Mockito.when(postRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchPostException.class, () -> postService.edit(editPostDto));
        Mockito.verify(postRepository, Mockito.never()).save(any(Post.class));
    }

    @Test
    public void givenId_whenRemovePost_thenDeleteByIdCalled() {
        var id = 1L;

        postService.remove(id);

        Mockito.verify(postRepository).deleteById(eq(id));
    }

    @Test
    public void givenExistingPost_whenIncrementLikes_thenReturnIncreasedCount() {
        var id = 1L;
        var existing = post(id, "title", "text", List.of("tag1"), 10L, 5L);

        Mockito.when(postRepository.findById(id)).thenReturn(Optional.of(existing));
        Mockito.when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var likes = postService.incrementLikes(id);

        assertEquals(11L, likes);
        assertEquals(11L, existing.getLikesCount());
        Mockito.verify(postRepository).save(existing);
    }

    @Test
    public void givenMissingPost_whenIncrementLikes_thenThrowNoSuchPostException() {
        var id = 99L;

        Mockito.when(postRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(NoSuchPostException.class, () -> postService.incrementLikes(id));
        Mockito.verify(postRepository, Mockito.never()).save(any(Post.class));
    }

    private static Post post(Long id, String title, String text, List<String> tags, Long likesCount, Long commentsCount) {
        var post = new Post();
        post.setId(id);
        post.setTitle(title);
        post.setText(text);
        post.setTags(tags);
        post.setLikesCount(likesCount);
        post.setCommentsCount(commentsCount);
        return post;
    }
}
