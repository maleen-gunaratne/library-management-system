package com.assigment.library_management_system.service;

import com.assigment.library_management_system.dto.BookResponse;
import com.assigment.library_management_system.dto.CreateBookRequest;
import com.assigment.library_management_system.entity.Book;
import com.assigment.library_management_system.exception.customExceptions.BookNotFoundException;
import com.assigment.library_management_system.exception.customExceptions.InvalidBookDataException;
import com.assigment.library_management_system.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book testBook;
    private CreateBookRequest createBookRequest;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        testBook = Book.builder()
                .id(1L)
                .isbn("978-0134685991")
                .title("Effective Java")
                .author("Joshua Bloch")
                .isAvailable(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        createBookRequest = new CreateBookRequest();
        createBookRequest.setIsbn("978-0134685991");
        createBookRequest.setTitle("Effective Java");
        createBookRequest.setAuthor("Joshua Bloch");
    }

    @Test
    void registerBook_Success() {
        when(bookRepository.findByIsbn(createBookRequest.getIsbn())).thenReturn(Collections.emptyList());
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        BookResponse result = bookService.registerBook(createBookRequest);

        assertNotNull(result);
        assertEquals(testBook.getId(), result.getId());
        assertEquals(testBook.getIsbn(), result.getIsbn());
        assertEquals(testBook.getTitle(), result.getTitle());
        assertEquals(testBook.getAuthor(), result.getAuthor());
        assertTrue(result.getIsAvailable());

        verify(bookRepository).findByIsbn(createBookRequest.getIsbn());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void registerBook_SameIsbnDifferentTitle_ThrowsException() {
        Book existingBook = Book.builder()
                .isbn("978-0134685991")
                .title("Different Title")
                .author("Joshua Bloch")
                .build();

        when(bookRepository.findByIsbn(createBookRequest.getIsbn()))
                .thenReturn(Collections.singletonList(existingBook));

        InvalidBookDataException exception = assertThrows(
                InvalidBookDataException.class,
                () -> bookService.registerBook(createBookRequest)
        );

        assertTrue(exception.getMessage().contains("already exists with different title"));
        verify(bookRepository).findByIsbn(createBookRequest.getIsbn());
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void registerBook_SameIsbnDifferentAuthor_ThrowsException() {
        Book existingBook = Book.builder()
                .isbn("978-0134685991")
                .title("Effective Java")
                .author("Different Author")
                .build();

        when(bookRepository.findByIsbn(createBookRequest.getIsbn()))
                .thenReturn(Collections.singletonList(existingBook));

        InvalidBookDataException exception = assertThrows(
                InvalidBookDataException.class,
                () -> bookService.registerBook(createBookRequest)
        );

        assertTrue(exception.getMessage().contains("already exists with different author"));
        verify(bookRepository).findByIsbn(createBookRequest.getIsbn());
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void registerBook_SameIsbnSameTitleAndAuthor_Success() {
        Book existingBook = Book.builder()
                .isbn("978-0134685991")
                .title("Effective Java")
                .author("Joshua Bloch")
                .build();

        when(bookRepository.findByIsbn(createBookRequest.getIsbn()))
                .thenReturn(Collections.singletonList(existingBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        BookResponse result = bookService.registerBook(createBookRequest);

        assertNotNull(result);
        assertEquals(testBook.getId(), result.getId());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void getBookById_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        BookResponse result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(testBook.getId(), result.getId());
        assertEquals(testBook.getTitle(), result.getTitle());
        verify(bookRepository).findById(1L);
    }

    @Test
    void getBookById_NotFound_ThrowsException() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> bookService.getBookById(999L)
        );

        verify(bookRepository).findById(999L);
    }

    @Test
    void getAllBooks_Success() {
        List<Book> books = Arrays.asList(testBook, 
                Book.builder().id(2L).isbn("123").title("Book 2").author("Author 2").isAvailable(true).build());
        when(bookRepository.findAll()).thenReturn(books);

        List<BookResponse> result = bookService.getAllBooks();

        assertEquals(2, result.size());
        assertEquals(testBook.getId(), result.get(0).getId());
        verify(bookRepository).findAll();
    }

    @Test
    void getAllBooks_EmptyList() {
        when(bookRepository.findAll()).thenReturn(Collections.emptyList());

        List<BookResponse> result = bookService.getAllBooks();

        assertTrue(result.isEmpty());
        verify(bookRepository).findAll();
    }

    @Test
    void getAvailableBooks_Success() {
        List<Book> availableBooks = Collections.singletonList(testBook);
        when(bookRepository.findByIsAvailableTrue()).thenReturn(availableBooks);

        List<BookResponse> result = bookService.getAvailableBooks();

        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsAvailable());
        verify(bookRepository).findByIsAvailableTrue();
    }

    @Test
    void getBooksByIsbn_Success() {
        List<Book> books = Collections.singletonList(testBook);
        when(bookRepository.findByIsbn("978-0134685991")).thenReturn(books);

        List<BookResponse> result = bookService.getBooksByIsbn("978-0134685991");

        assertEquals(1, result.size());
        assertEquals("978-0134685991", result.get(0).getIsbn());
        verify(bookRepository).findByIsbn("978-0134685991");
    }

    @Test
    void searchBooksByTitle_Success() {
        List<Book> books = Collections.singletonList(testBook);
        when(bookRepository.findByTitleContainingIgnoreCase("Java")).thenReturn(books);

        List<BookResponse> result = bookService.searchBooksByTitle("Java");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getTitle().contains("Java"));
        verify(bookRepository).findByTitleContainingIgnoreCase("Java");
    }

    @Test
    void searchBooksByAuthor_Success() {
        List<Book> books = Collections.singletonList(testBook);
        when(bookRepository.findByAuthorContainingIgnoreCase("Bloch")).thenReturn(books);

        List<BookResponse> result = bookService.searchBooksByAuthor("Bloch");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getAuthor().contains("Bloch"));
        verify(bookRepository).findByAuthorContainingIgnoreCase("Bloch");
    }

    @Test
    void findBookById_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        Book result = bookService.findBookById(1L);

        assertEquals(testBook, result);
        verify(bookRepository).findById(1L);
    }

    @Test
    void findBookById_NotFound_ThrowsException() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> bookService.findBookById(999L)
        );

        verify(bookRepository).findById(999L);
    }

    @Test
    void getBookStatsByIsbn_Success() {
        when(bookRepository.countByIsbn("978-0134685991")).thenReturn(5L);
        when(bookRepository.countByIsbnAndIsAvailableTrue("978-0134685991")).thenReturn(3L);

        Map<String, Long> stats = bookService.getBookStatsByIsbn("978-0134685991");

        assertEquals(5L, stats.get("totalCopies"));
        assertEquals(3L, stats.get("availableCopies"));
        assertEquals(2L, stats.get("borrowedCopies"));
        verify(bookRepository).countByIsbn("978-0134685991");
        verify(bookRepository).countByIsbnAndIsAvailableTrue("978-0134685991");
    }

    @Test
    void getBookStatsByIsbn_NoBooks() {
        when(bookRepository.countByIsbn("unknown")).thenReturn(0L);
        when(bookRepository.countByIsbnAndIsAvailableTrue("unknown")).thenReturn(0L);

        Map<String, Long> stats = bookService.getBookStatsByIsbn("unknown");

        assertEquals(0L, stats.get("totalCopies"));
        assertEquals(0L, stats.get("availableCopies"));
        assertEquals(0L, stats.get("borrowedCopies"));
    }
}