package ru.hirelinx.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.hirelinx.blog.dto.AddPostDto;
import ru.hirelinx.blog.dto.PostDto;
import ru.hirelinx.blog.model.Post;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface PostMapper {
    PostDto toPostDto(Post post);

    Post toPost(AddPostDto addPostDto);
}
