package ru.hirelinx.blog.service;

import org.springframework.stereotype.Service;
import ru.hirelinx.blog.dto.AddCommentDto;
import ru.hirelinx.blog.dto.CommentDto;
import ru.hirelinx.blog.exception.NoSuchCommentException;
import ru.hirelinx.blog.mapper.CommentMapper;
import ru.hirelinx.blog.model.Comment;
import ru.hirelinx.blog.repository.CommentRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CommentServiceImpl implements CommentService {
    private final CommentMapper commentMapper;
    private final CommentRepository commentRepository;

    public CommentServiceImpl(CommentMapper commentMapper, CommentRepository postRepository) {
        this.commentMapper = commentMapper;
        this.commentRepository = postRepository;
    }

    @Override
    public List<CommentDto> retrieveAll(Long postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);
        return comments.stream().map(commentMapper::toCommentDto).toList();
    }

    @Override
    public Optional<CommentDto> retrieve(Long id, Long postId) {
        Optional<Comment> optionalComment = commentRepository.findById(id);
        return optionalComment.map(commentMapper::toCommentDto);
    }

    @Override
    public CommentDto register(AddCommentDto addCommentDto) {
        Comment comment = commentMapper.toComment(addCommentDto);
        comment = commentRepository.insert(comment);
        return commentMapper.toCommentDto(comment);
    }

    @Override
    public CommentDto edit(CommentDto editCommentDto) {
        Comment comment = commentRepository.findById(editCommentDto.id())
                .orElseThrow(() -> new NoSuchCommentException("with id: " + editCommentDto.id()));

        commentMapper.updateComment(comment, editCommentDto);

        return commentMapper.toCommentDto(commentRepository.save(comment));
    }

    @Override
    public void remove(Long id, Long postId) {
        commentRepository.deleteByIdAndPostId(id, postId);
    }
}
