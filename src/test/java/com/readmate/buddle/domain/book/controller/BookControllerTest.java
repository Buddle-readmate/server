package com.readmate.buddle.domain.book.controller;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.readmate.buddle.domain.book.dto.response.GetBookListResponse;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse.BookItem;
import com.readmate.buddle.domain.book.dto.response.GetBookListResponse.CustomBookItem;
import com.readmate.buddle.domain.book.dto.response.GetBookPageCountResponse;
import com.readmate.buddle.domain.book.exception.BookErrorCode;
import com.readmate.buddle.global.exception.BusinessException;
import com.readmate.buddle.domain.book.service.BookService;
import java.security.Principal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// 컨트롤러만 띄워서 응답 형식(ApiResponse)과 에러 응답을 확인한다. 로그인 필터는 끈다.
@WebMvcTest(BookController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookControllerTest {

  // 로그인 필터를 껐으므로 @LoginUser가 읽을 로그인 사용자를 직접 넣는다
  private static final Long ME = 1L;
  private static final Principal LOGIN_USER = () -> String.valueOf(ME);

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private BookService bookService;

  @Test
  void 책_검색_결과를_내려준다() throws Exception {
    BookItem book = new BookItem("9788937460449", "데미안", "헤르만 헤세", "민음사",
        "https://thumb.example/demian.jpg");
    CustomBookItem myBook = new CustomBookItem(7L, "데미안 필사 노트", "나");
    given(bookService.getBookList(ME, "데미안", 1, 10))
        .willReturn(new GetBookListResponse(List.of(book), List.of(myBook), true));

    mockMvc.perform(get("/books/search").principal(LOGIN_USER).param("query", "데미안"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.books[0].isbn").value("9788937460449"))
        .andExpect(jsonPath("$.data.books[0].title").value("데미안"))
        .andExpect(jsonPath("$.data.customBooks[0].bookId").value(7))
        .andExpect(jsonPath("$.data.isEnd").value(true));
  }

  @Test
  void 검색어가_없으면_400이다() throws Exception {
    mockMvc.perform(get("/books/search").principal(LOGIN_USER))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 페이지_범위를_벗어나면_400이다() throws Exception {
    mockMvc.perform(get("/books/search").principal(LOGIN_USER).param("query", "데미안").param("page", "51"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void 빈_검색어는_400과_안내_메시지를_준다() throws Exception {
    given(bookService.getBookList(anyLong(), anyString(), anyInt(), anyInt()))
        .willThrow(new BusinessException(BookErrorCode.BOOK_INVALID_SEARCH_QUERY));

    mockMvc.perform(get("/books/search").principal(LOGIN_USER).param("query", " "))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("BOOK_INVALID_SEARCH_QUERY"));
  }

  @Test
  void 외부_API가_실패하면_503과_안내_메시지를_준다() throws Exception {
    given(bookService.getBookList(anyLong(), anyString(), anyInt(), anyInt()))
        .willThrow(new BusinessException(BookErrorCode.BOOK_EXTERNAL_API_UNAVAILABLE));

    mockMvc.perform(get("/books/search").principal(LOGIN_USER).param("query", "데미안"))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.error").value("BOOK_EXTERNAL_API_UNAVAILABLE"))
        .andExpect(jsonPath("$.message").value(BookErrorCode.BOOK_EXTERNAL_API_UNAVAILABLE.message()));
  }

  @Test
  void 쪽수를_내려준다() throws Exception {
    given(bookService.getBookPageCount("9788937460449"))
        .willReturn(new GetBookPageCountResponse("9788937460449", 254));

    mockMvc.perform(get("/books/page-count").param("isbn", "9788937460449"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalPage").value(254));
  }

  @Test
  void 쪽수_정보가_없으면_null로_내려준다() throws Exception {
    given(bookService.getBookPageCount("9791190000000"))
        .willReturn(new GetBookPageCountResponse("9791190000000", null));

    mockMvc.perform(get("/books/page-count").param("isbn", "9791190000000"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalPage").doesNotExist());
  }
}
