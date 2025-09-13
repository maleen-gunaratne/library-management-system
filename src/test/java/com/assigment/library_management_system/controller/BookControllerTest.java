package com.assigment.library_management_system.controller;

import com.assigment.library_management_system.contoller.BookController;
import com.assigment.library_management_system.dto.BookResponse;
import com.assigment.library_management_system.dto.CreateBookRequest;
import com.assigment.library_management_system.exception.customExceptions.BookNotFoundException;
import com.assigment.library_management_system.exception.customExceptions.InvalidBookDataException;
import com.assigment.library_management_system.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    private BookResponse bookResponse;
    private CreateBookRequest createBookRequest;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        bookResponse = new BookResponse(
                1L,
                "978-0134685991",
                "Effective Java",
                "Joshua Bloch",
                true,
                now,
                now
        );

        createBookRequest = new CreateBookRequest();
        createBookRequest.setIsbn("978-0134685991");
        createBookRequest.setTitle("Effective Java");
        createBookRequest.setAuthor("Joshua Bloch");
    }

    @Test
    void registerBook_Success() throws Exception {
        when(bookService.registerBook(any(CreateBookRequest.class))).thenReturn(bookResponse);

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBookRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.isbn").value("978-0134685991"))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.isAvailable").value(true));
    }

    @Test
    void registerBook_InvalidRequest_BadRequest() throws Exception {
        CreateBookRequest invalidRequest = new CreateBookRequest();
        // Missing required fields

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerBook_InvalidBookData_Conflict() throws Exception {
        when(bookService.registerBook(any(CreateBookRequest.class)))
                .thenThrow(new InvalidBookDataException("ISBN already exists with different title"));

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBookRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void getBookById_Success() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(bookResponse);

        mockMvc.perform(get("/api/v1/books/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.isbn").value("978-0134685991"))
                .andExpect(jsonPath("$.title").value("Effective Java"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"));
    }

    @Test
    void getBookById_NotFound() throws Exception {
        when(bookService.getBookById(999L)).thenThrow(new BookNotFoundException(999L));

        mockMvc.perform(get("/api/v1/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllBooks_Success() throws Exception {
        BookResponse secondBook = new BookResponse(
                2L, "123456789", "Another Book", "Another Author", true, now, now
        );
        List<BookResponse> books = Arrays.asList(bookResponse, secondBook);

        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }

    @Test
    void getAllBooks_EmptyList() throws Exception {
        when(bookService.getAllBooks()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getAvailableBooks_Success() throws Exception {
        List<BookResponse> availableBooks = Collections.singletonList(bookResponse);

        when(bookService.getAvailableBooks()).thenReturn(availableBooks);

        mockMvc.perform(get("/api/v1/books/available"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].isAvailable").value(true));
    }

    @Test
    void getBooksByIsbn_Success() throws Exception {
        List<BookResponse> books = Collections.singletonList(bookResponse);

        when(bookService.getBooksByIsbn("978-0134685991")).thenReturn(books);

        mockMvc.perform(get("/api/v1/books/isbn/978-0134685991"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].isbn").value("978-0134685991"));
    }

    @Test
    void searchBooksByTitle_Success() throws Exception {
        List<BookResponse> books = Collections.singletonList(bookResponse);

        when(bookService.searchBooksByTitle("Java")).thenReturn(books);

        mockMvc.perform(get("/api/v1/books/search/title")
                        .param("title", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));
    }

    @Test
    void searchBooksByTitle_EmptyResult() throws Exception {
        when(bookService.searchBooksByTitle("NonExistent")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/books/search/title")
                        .param("title", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void searchBooksByAuthor_Success() throws Exception {
        List<BookResponse> books = Collections.singletonList(bookResponse);

        when(bookService.searchBooksByAuthor("Bloch")).thenReturn(books);

        mockMvc.perform(get("/api/v1/books/search/author")
                        .param("author", "Bloch"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].author").value("Joshua Bloch"));
    }

    @Test
    void getBookStatsByIsbn_Success() throws Exception {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalCopies", 5L);
        stats.put("availableCopies", 3L);
        stats.put("borrowedCopies", 2L);

        when(bookService.getBookStatsByIsbn("978-0134685991")).thenReturn(stats);

        mockMvc.perform(get("/api/v1/books/stats/isbn/978-0134685991"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalCopies").value(5))
                .andExpect(jsonPath("$.availableCopies").value(3))
                .andExpect(jsonPath("$.borrowedCopies").value(2));
    }

    @Test
    void getBookStatsByIsbn_NoBooks() throws Exception {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalCopies", 0L);
        stats.put("availableCopies", 0L);
        stats.put("borrowedCopies", 0L);

        when(bookService.getBookStatsByIsbn("unknown")).thenReturn(stats);

        mockMvc.perform(get("/api/v1/books/stats/isbn/unknown"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalCopies").value(0))
                .andExpect(jsonPath("$.availableCopies").value(0))
                .andExpect(jsonPath("$.borrowedCopies").value(0));
    }
}