package ru.hirelinx.blog.unit;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.hirelinx.blog.dto.SearchPostDto;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class SearchPostDtoTest {

    @ParameterizedTest
    @CsvSource({
            "6,2,1,false,true,3",
            "6,2,2,true,true,3",
            "6,2,3,true,false,3",
            "6,3,1,false,true,2",
            "6,3,2,true,false,2",
            "6,6,1,false,false,1",
    })
    public void givenPaging_whenSearchPostDto_thenCorrectPaging(
            int count,
            int pageSize,
            int pageNumber,
            Boolean hasPrev,
            Boolean hasNext,
            int lastPage) {
        var searchPostDto = new SearchPostDto(List.of(), (long) count, (long) pageSize, (long) pageNumber);

        assertEquals(hasPrev, searchPostDto.getHasPrev());
        assertEquals(hasNext, searchPostDto.getHasNext());
        assertEquals(lastPage, searchPostDto.getLastPage());
    }
}
