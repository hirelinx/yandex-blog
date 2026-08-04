package ru.hirelinx.blog.service;

import org.springframework.stereotype.Service;
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.EditPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.exception.NoSuchPostException;
import ru.hirelinx.blog.mapper.PostMapper;
import ru.hirelinx.blog.model.Post;
import ru.hirelinx.blog.dto.SearchPostDto;
import ru.hirelinx.blog.repository.PostRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {
    private final PostMapper postMapper;
    PostRepository postRepository;

    public PostServiceImpl(PostRepository postRepository, PostMapper postMapper) {
        this.postRepository = postRepository;
        this.postMapper = postMapper;
    }

    @Override
    public SearchPostDto search(String query, Long pageNumber, Long pageSize) {
        List<Post> retrieved = postRepository.findByQuery(query, pageNumber, pageSize);
        Long count = postRepository.countByQuery(query);
        return new SearchPostDto(retrieved.stream().map(postMapper::toPostDto).toList(), count, pageSize, pageNumber);
    }

    @Override
    public PostDto register(AddPostDto addPostDto) {
        Post post = postMapper.toPost(addPostDto);
        post = postRepository.insert(post);
        return postMapper.toPostDto(post);
    }

    @Override
    public Optional<PostDto> retrieve(Long id) {
        Optional<Post> optionalPost = postRepository.findById(id);
        return optionalPost.map(postMapper::toPostDto);
    }

    @Override
    public PostDto edit(EditPostDto editPostDto) {
        Post post = postRepository.findById(editPostDto.id())
                .orElseThrow(() -> new NoSuchPostException("with id: " + editPostDto.id()));

        postMapper.updatePost(post, editPostDto);

        return postMapper.toPostDto(postRepository.save(post));
    }

    @Override
    public void remove(Long id) {
        postRepository.deleteById(id);
    }

    @Override
    public Long incrementLikes(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new NoSuchPostException("with id: " + id));

        post.setLikesCount(post.getLikesCount() + 1);

        return postRepository.save(post).getLikesCount();
    }
}
