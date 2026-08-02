package ru.hirelinx.blog.dto;

import lombok.Value;

import java.util.Collection;

@Value
public class SearchPostDto {
    Collection<PostItemDto> posts;
    Boolean hasPrev;
    Boolean hasNext;
    Long lastPage;

    public SearchPostDto(Collection<PostItemDto> posts, Long count, Long pageSize, Long pageNumber) {
        this.posts = posts;
        this.lastPage = Math.max(1, (count + pageSize - 1) / pageSize);
        this.hasPrev = pageNumber > 1;
        this.hasNext = pageNumber < lastPage;
    }
}
