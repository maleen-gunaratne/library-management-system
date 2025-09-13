package com.assigment.library_management_system.service;


import com.assigment.library_management_system.dto.BookResponse;
import com.assigment.library_management_system.dto.CreateBookRequest;
import com.assigment.library_management_system.entity.Book;
import com.assigment.library_management_system.exception.customExceptions.BookNotFoundException;
import com.assigment.library_management_system.exception.customExceptions.InvalidBookDataException;
import com.assigment.library_management_system.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing book operations.
 *
 * This service handles all business logic related to book registration,
 * retrieval, and management. It ensures data integrity and enforces
 * business rules such as ISBN validation and consistency.
 */
@Service
@Transactional
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;

    @Autowired
    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    /**
     * Registers a new book in the system.
     *
     * Multiple copies of the same book (same ISBN) can be registered
     * with different IDs. This method validates that books with the same
     * ISBN have consistent title and author information.
     *
     * @param request the book registration request
     * @return the created book response
     * @throws InvalidBookDataException if ISBN/title/author combination is invalid
     */
    public BookResponse registerBook(CreateBookRequest request) {
        logger.info("Attempting to register new book with ISBN: {}", request.getIsbn());

        // Validate ISBN format and consistency
        validateBookData(request);

        // Create and save new book
        Book book = new Book(request.getIsbn(), request.getTitle(), request.getAuthor());
        Book savedBook = bookRepository.save(book);

        logger.info("Successfully registered new book with ID: {} and ISBN: {}",
                savedBook.getId(), savedBook.getIsbn());

        return mapToResponse(savedBook);
    }

    /**
     * Retrieves a book by its ID.
     *
     * @param bookId the book's ID
     * @return the book response
     * @throws BookNotFoundException if book not found
     */
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long bookId) {
        logger.debug("Retrieving book with ID: {}", bookId);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> {
                    logger.warn("Book not found with ID: {}", bookId);
                    return new BookNotFoundException(bookId);
                });

        return mapToResponse(book);
    }

    /**
     * Retrieves all books in the system.
     *
     * @return list of all book responses
     */
    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        logger.debug("Retrieving all books");

        List<Book> books = bookRepository.findAll();
        logger.debug("Found {} books", books.size());

        return books.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all available books (not currently borrowed).
     *
     * @return list of available book responses
     */
    @Transactional(readOnly = true)
    public List<BookResponse> getAvailableBooks() {
        logger.debug("Retrieving all available books");

        List<Book> availableBooks = bookRepository.findByIsAvailableTrue();
        logger.debug("Found {} available books", availableBooks.size());

        return availableBooks.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves books by ISBN number.
     *
     * @param isbn the ISBN number
     * @return list of books with the specified ISBN
     */
    @Transactional(readOnly = true)
    public List<BookResponse> getBooksByIsbn(String isbn) {
        logger.debug("Retrieving books with ISBN: {}", isbn);

        List<Book> books = bookRepository.findByIsbn(isbn);
        logger.debug("Found {} books with ISBN: {}", books.size(), isbn);

        return books.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Searches for books by title (case-insensitive partial match).
     *
     * @param title the title or partial title to search for
     * @return list of books matching the title
     */
    @Transactional(readOnly = true)
    public List<BookResponse> searchBooksByTitle(String title) {
        logger.debug("Searching books by title: {}", title);

        List<Book> books = bookRepository.findByTitleContainingIgnoreCase(title);
        logger.debug("Found {} books matching title: {}", books.size(), title);

        return books.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Searches for books by author (case-insensitive partial match).
     *
     * @param author the author or partial author name to search for
     * @return list of books by the author
     */
    @Transactional(readOnly = true)
    public List<BookResponse> searchBooksByAuthor(String author) {
        logger.debug("Searching books by author: {}", author);

        List<Book> books = bookRepository.findByAuthorContainingIgnoreCase(author);
        logger.debug("Found {} books by author: {}", books.size(), author);

        return books.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a book entity by ID (internal use).
     *
     * @param bookId the book's ID
     * @return the book entity
     * @throws BookNotFoundException if book not found
     */
    @Transactional(readOnly = true)
    public Book findBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
    }

    /**
     * Gets statistics about books with a specific ISBN.
     *
     * @param isbn the ISBN number
     * @return map containing total copies and available copies
     */
    @Transactional(readOnly = true)
    public java.util.Map<String, Long> getBookStatsByIsbn(String isbn) {
        logger.debug("Getting statistics for ISBN: {}", isbn);

        long totalCopies = bookRepository.countByIsbn(isbn);
        long availableCopies = bookRepository.countByIsbnAndIsAvailableTrue(isbn);

        java.util.Map<String, Long> stats = new java.util.HashMap<>();
        stats.put("totalCopies", totalCopies);
        stats.put("availableCopies", availableCopies);
        stats.put("borrowedCopies", totalCopies - availableCopies);

        return stats;
    }

    /**
     * Validates book data for registration.
     * Ensures that books with the same ISBN have consistent title and author.
     *
     * @param request the book registration request
     * @throws InvalidBookDataException if validation fails
     */
    private void validateBookData(CreateBookRequest request) {
        // Check if there are existing books with the same ISBN
        List<Book> existingBooksWithSameIsbn = bookRepository.findByIsbn(request.getIsbn());

        if (!existingBooksWithSameIsbn.isEmpty()) {
            // Verify that title and author match existing books with same ISBN
            Book existingBook = existingBooksWithSameIsbn.get(0);

            if (!existingBook.getTitle().equalsIgnoreCase(request.getTitle())) {
                String errorMsg = String.format(
                        "ISBN %s already exists with different title. Existing: '%s', Provided: '%s'",
                        request.getIsbn(), existingBook.getTitle(), request.getTitle()
                );
                logger.warn(errorMsg);
                throw new InvalidBookDataException(errorMsg);
            }

            if (!existingBook.getAuthor().equalsIgnoreCase(request.getAuthor())) {
                String errorMsg = String.format(
                        "ISBN %s already exists with different author. Existing: '%s', Provided: '%s'",
                        request.getIsbn(), existingBook.getAuthor(), request.getAuthor()
                );
                logger.warn(errorMsg);
                throw new InvalidBookDataException(errorMsg);
            }
        }
    }

    /**
     * Maps a Book entity to a BookResponse DTO.
     *
     * @param book the book entity
     * @return the book response DTO
     */
    private BookResponse mapToResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsAvailable(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
