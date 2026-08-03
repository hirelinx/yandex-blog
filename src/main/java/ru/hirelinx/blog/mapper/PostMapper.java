package ru.hirelinx.blog.mapper;

import org.mapstruct.*;
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.EditPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.model.Post;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface PostMapper {
    PostDto toPostDto(Post post);

    Post toPost(AddPostDto addPostDto);

    @Mapping(target = "id", ignore = true)
    void updatePost(@MappingTarget Post post, EditPostDto postDto);
}
