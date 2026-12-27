package com.readmate.buddle.domain.shelf.converter;

import com.readmate.buddle.domain.book.entity.Book;
import com.readmate.buddle.domain.shelf.dto.response.CreateShelfResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfListResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfListResponse.ShelfItem;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse.BookInfo;
import com.readmate.buddle.domain.shelf.dto.response.GetShelfResponse.RoomInfo;
import com.readmate.buddle.domain.shelf.entity.UserBook;
import java.util.List;

public final class ShelfConverter {

  private ShelfConverter() {
  }

  public static CreateShelfResponse toCreateShelfResponse(UserBook userBook) {
    return new CreateShelfResponse(userBook.getId());
  }

  public static GetShelfListResponse toShelfListResponse(List<UserBook> userBooks) {
    return new GetShelfListResponse(userBooks.stream().map(ShelfConverter::toShelfItem).toList());
  }

  // TODO: 방 도메인이 생기면 이 책이 있는 내 방 목록(rooms)을 채운다
  public static GetShelfResponse toShelfResponse(UserBook userBook) {
    List<RoomInfo> rooms = List.of();
    return new GetShelfResponse(userBook.getId(), toBookInfo(userBook.getBook()),
        userBook.getReadingStatus(), userBook.getCurrentPage(), userBook.getTotalPage(),
        userBook.progressRate(), userBook.getStartedAt(), userBook.getFinishedAt(), rooms);
  }

  private static ShelfItem toShelfItem(UserBook userBook) {
    Book book = userBook.getBook();
    return new ShelfItem(userBook.getId(), book.getId(), book.getTitle(), book.getAuthor(),
        book.getCoverImageUrl(), book.isCustom(), userBook.getReadingStatus(),
        userBook.getCurrentPage(), userBook.getTotalPage(), userBook.progressRate(),
        userBook.getStartedAt(), userBook.getFinishedAt());
  }

  private static BookInfo toBookInfo(Book book) {
    return new BookInfo(book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(),
        book.getPublisher(), book.getCoverImageUrl(), book.isCustom());
  }
}
