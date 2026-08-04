package ru.hirelinx.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.hirelinx.blog.dto.AddCommentDto;
import ru.hirelinx.blog.dto.CommentDto;
import ru.hirelinx.blog.model.Comment;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface CommentMapper {
    CommentDto toCommentDto(Comment comment);

    void updateComment(@MappingTarget Comment comment, CommentDto editCommentDto);

    Comment toComment(AddCommentDto addCommentDto);
}
