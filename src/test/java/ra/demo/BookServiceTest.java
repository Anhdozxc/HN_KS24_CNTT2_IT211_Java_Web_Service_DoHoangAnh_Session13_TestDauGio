package ra.demo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ra.demo.exception.BookNotFound;
import ra.demo.model.entity.Book;
import ra.demo.repository.BookResporitory;
import ra.demo.service.impl.BookServiceImpl;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookResporitory bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void getAllBooks_returnList() {
        // Arrange: mock repository trả về 2 cuốn sách
        Book book1 = Book.builder().id(1L).title("Clean Code").author("Robert Martin").build();
        Book book2 = Book.builder().id(2L).title("Effective Java").author("Joshua Bloch").build();
        when(bookRepository.findAll()).thenReturn(Arrays.asList(book1, book2));

        // Act
        List<Book> result = bookService.getAllBooks();

        // Assert: phải trả về đúng 2 phần tử
        assertEquals(2, result.size());
        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void getBookById_found() {
        // Arrange: mock findById trả về Optional có giá trị
        Book book = Book.builder().id(1L).title("Clean Code").author("Robert Martin").build();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        // Act
        Book result = bookService.getBookById(1L);

        // Assert: phải trả về đúng book
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Clean Code", result.getTitle());
        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void getBookById_notFound() {
        // Arrange: mock findById trả về Optional.empty()
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert: phải ném BookNotFound
        assertThrows(BookNotFound.class, () -> bookService.getBookById(99L));
        verify(bookRepository, times(1)).findById(99L);
    }
}