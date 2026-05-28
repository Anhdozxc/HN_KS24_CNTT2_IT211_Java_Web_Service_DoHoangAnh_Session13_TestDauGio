package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ra.demo.exception.BookNotFound;
import ra.demo.model.dto.request.BookDTO;
import ra.demo.model.entity.Book;
import ra.demo.repository.BookResporitory;
import ra.demo.service.BookService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookServiceImpl implements BookService {

    private final BookResporitory bookRepository;

    @Override
    public List<Book> getAllBooks() {
        log.debug("getAllBooks() - Nhận request lấy danh sách tất cả sách");
        List<Book> books = bookRepository.findAll();
        log.info("getAllBooks() - Thành công, trả về {} cuốn sách", books.size());
        return books;
    }

    @Override
    public Book getBookById(Long id) {
        log.debug("getBookById() - Nhận request với id = {}", id);
        Book book = bookRepository.findById(id).orElseThrow(() -> {
            log.error("getBookById() - Không tìm thấy sách với id = {}", id);
            return new BookNotFound("Book not found with id: " + id);
        });
        log.info("getBookById() - Thành công, tìm thấy sách: {}", book.getTitle());
        return book;
    }

    @Override
    public Book insertBook(BookDTO bookDTO) {
        log.debug("insertBook() - Nhận request tạo sách mới: {}", bookDTO);
        Book savedBook = bookRepository.save(toBook(bookDTO));
        log.info("insertBook() - Thành công, đã tạo sách với id = {}", savedBook.getId());
        return savedBook;
    }

    @Override
    public Book updateBook(Long id, BookDTO bookDTO) {
        log.debug("updateBook() - Nhận request cập nhật sách id = {}", id);
        Book existing = bookRepository.findById(id).orElseThrow(() -> {
            log.error("updateBook() - Không tìm thấy sách với id = {}", id);
            return new BookNotFound("Book not found with id: " + id);
        });
        Book updatedBook = toBook(bookDTO);
        updatedBook.setId(existing.getId());
        Book updated = bookRepository.save(updatedBook);
        log.info("updateBook() - Thành công, cập nhật sách id = {}", id);
        return updated;
    }

    @Override
    public Book updatePartialBook(Long id, BookDTO bookDTO) {
        log.debug("updatePartialBook() - Nhận request cập nhật một phần sách id = {}", id);
        Book existing = bookRepository.findById(id).orElseThrow(() -> {
            log.error("updatePartialBook() - Không tìm thấy sách với id = {}", id);
            return new BookNotFound("Book not found with id: " + id);
        });
        if (bookDTO.getTitle() != null) {
            existing.setTitle(bookDTO.getTitle());
        }
        if (bookDTO.getAuthor() != null) {
            existing.setAuthor(bookDTO.getAuthor());
        }
        if (bookDTO.getCategory() != null) {
            existing.setCategory(bookDTO.getCategory());
        }
        if (bookDTO.getQuantity() != null) {
            existing.setQuantity(bookDTO.getQuantity());
        }
        Book patched = bookRepository.save(existing);
        log.info("updatePartialBook() - Thành công, cập nhật sách id = {}", id);
        return patched;
    }

    @Override
    public boolean deleteBook(Long id) {
        log.debug("deleteBook() - Nhận request xóa sách id = {}", id);
        if (!bookRepository.existsById(id)) {
            log.error("deleteBook() - Không tìm thấy sách với id = {}", id);
            throw new BookNotFound("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
        log.info("deleteBook() - Thành công, đã xóa sách id = {}", id);
        return true;
    }

    private Book toBook(BookDTO bookDTO) {
        return Book.builder()
                .title(bookDTO.getTitle())
                .author(bookDTO.getAuthor())
                .category(bookDTO.getCategory())
                .quantity(bookDTO.getQuantity())
                .build();
    }
}