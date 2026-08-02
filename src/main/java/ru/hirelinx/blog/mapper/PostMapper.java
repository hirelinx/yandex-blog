package ru.hirelinx.blog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import ru.hirelinx.blog.dto.PostItemDto;
import ru.hirelinx.blog.model.Post;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS
)
public interface PostMapper {
    PostItemDto toPostItemDto(Post post);
}
