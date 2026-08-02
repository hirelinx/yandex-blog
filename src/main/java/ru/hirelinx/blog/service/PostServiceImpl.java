package ru.hirelinx.blog.service;

import org.springframework.stereotype.Service;
import ru.hirelinx.blog.mapper.PostMapper;
import ru.hirelinx.blog.model.Post;
import ru.hirelinx.blog.dto.SearchPostDto;
import ru.hirelinx.blog.repository.PostRepository;

import java.util.List;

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
        return new SearchPostDto(retrieved.stream().map(postMapper::toPostItemDto).toList(), count, pageNumber, pageSize);
    }
}
