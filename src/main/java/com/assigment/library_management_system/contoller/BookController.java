package com.assigment.library_management_system.contoller;

import com.assigment.library_management_system.dto.BookResponse;
import com.assigment.library_management_system.dto.CreateBookRequest;
import com.assigment.library_management_system.service.BookService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller for book management operations.
 *
 * This controller provides endpoints for:
 * - Registering new books
 * - Retrieving book information
 * - Searching books by various criteria
 */


@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private static final Logger logger = LoggerFactory.getLogger(BookController.class);

    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * Registers a new book in the library system.
     *
     * @param request the book registration request
     * @return the created book information
     */
    @PostMapping
    public ResponseEntity<BookResponse> registerBook(
            @Valid @RequestBody CreateBookRequest request) {

        logger.info("Received book registration request for ISBN: {}", request.getIsbn());

        BookResponse response = bookService.registerBook(request);

        logger.info("Successfully registered book with ID: {} and ISBN: {}",
                response.getId(), response.getIsbn());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieves a book by its unique ID.
     *
     */

    @GetMapping("/{bookId}")
    public ResponseEntity<BookResponse> getBookById(
            @PathVariable Long bookId) {

        logger.debug("Received request to get book with ID: {}", bookId);

        BookResponse response = bookService.getBookById(bookId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all books in the library system.
     */
    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks() {

        logger.debug("Received request to get all books");

        List<BookResponse> responses = bookService.getAllBooks();

        logger.debug("Returning {} books", responses.size());

        return ResponseEntity.ok(responses);
    }

    /**
     * Retrieves all available books (not currently borrowed).
     *
     * @return list of available books
     */
    @GetMapping("/available")
    public ResponseEntity<List<BookResponse>> getAvailableBooks() {

        logger.debug("Received request to get available books");

        List<BookResponse> responses = bookService.getAvailableBooks();

        logger.debug("Returning {} available books", responses.size());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<List<BookResponse>> getBooksByIsbn(
            @PathVariable String isbn) {

        logger.debug("Received request to get books with ISBN: {}", isbn);

        List<BookResponse> responses = bookService.getBooksByIsbn(isbn);

        logger.debug("Found {} books with ISBN: {}", responses.size(), isbn);

        return ResponseEntity.ok(responses);
    }

    /**
     * Searches for books by title (case-insensitive partial match).
     *
     */
    @GetMapping("/search/title")
    public ResponseEntity<List<BookResponse>> searchBooksByTitle(
            @RequestParam String title) {

        logger.debug("Received request to search books by title: {}", title);

        List<BookResponse> responses = bookService.searchBooksByTitle(title);

        logger.debug("Found {} books matching title: {}", responses.size(), title);

        return ResponseEntity.ok(responses);
    }

    /**
     * Searches for books by author (case-insensitive partial match).
     *
     * @param author the author or partial author name to search for
     * @return list of books by the author
     */
    @GetMapping("/search/author")
    public ResponseEntity<List<BookResponse>> searchBooksByAuthor(
            @RequestParam String author) {

        logger.debug("Received request to search books by author: {}", author);

        List<BookResponse> responses = bookService.searchBooksByAuthor(author);

        logger.debug("Found {} books by author: {}", responses.size(), author);

        return ResponseEntity.ok(responses);
    }

    /**
     * Gets statistics about books with a specific ISBN.
     *
     * @param isbn the ISBN number
     * @return statistics including total copies, available copies, and borrowed copies
     */
    @GetMapping("/stats/isbn/{isbn}")
    public ResponseEntity<Map<String, Long>> getBookStatsByIsbn(
            @PathVariable String isbn) {

        logger.debug("Received request for book statistics for ISBN: {}", isbn);

        Map<String, Long> stats = bookService.getBookStatsByIsbn(isbn);

        logger.debug("Returning statistics for ISBN {}: {}", isbn, stats);

        return ResponseEntity.ok(stats);
    }
}
