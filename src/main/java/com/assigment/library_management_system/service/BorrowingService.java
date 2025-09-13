package com.assigment.library_management_system.service;


import com.assigment.library_management_system.dto.BorrowBookRequest;
import com.assigment.library_management_system.dto.BorrowingResponse;
import com.assigment.library_management_system.dto.ReturnBookRequest;
import com.assigment.library_management_system.entity.Book;
import com.assigment.library_management_system.entity.Borrower;
import com.assigment.library_management_system.entity.BorrowingRecord;
import com.assigment.library_management_system.exception.customExceptions.BookAlreadyBorrowedException;
import com.assigment.library_management_system.exception.customExceptions.BookAlreadyReturnedException;
import com.assigment.library_management_system.exception.customExceptions.BookNotAvailableException;
import com.assigment.library_management_system.exception.customExceptions.BookNotBorrowedByBorrowerException;
import com.assigment.library_management_system.repository.BorrowingRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for managing borrowing operations.
 *
 * This service handles all business logic related to borrowing and returning books.
 * It ensures that business rules are enforced, such as only one borrower per book
 * at a time, and maintains accurate borrowing records.
 */
@Service
@Transactional
public class BorrowingService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowingService.class);

    private final BorrowingRecordRepository borrowingRecordRepository;
    private final BorrowerService borrowerService;
    private final BookService bookService;

    @Autowired
    public BorrowingService(BorrowingRecordRepository borrowingRecordRepository,
                            BorrowerService borrowerService,
                            BookService bookService) {
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.borrowerService = borrowerService;
        this.bookService = bookService;
    }

    /**
     * Processes a book borrowing request.
     *
     * Validates that:
     * - Borrower exists
     * - Book exists and is available
     * - Book is not currently borrowed by anyone
     *
     * @param request the borrow book request
     * @return the borrowing response with transaction details
     * @throws BorrowerNotFoundException if borrower not found
     * @throws BookNotFoundException if book not found
     * @throws BookAlreadyBorrowedException if book is already borrowed
     * @throws BookNotAvailableException if book is not available
     */
    public BorrowingResponse borrowBook(BorrowBookRequest request) {
        logger.info("Processing borrow request - Borrower ID: {}, Book ID: {}",
                request.getBorrowerId(), request.getBookId());

        // Validate borrower exists
        Borrower borrower = borrowerService.findBorrowerById(request.getBorrowerId());

        // Validate book exists
        Book book = bookService.findBookById(request.getBookId());

        // Check if book is available
        if (!book.getIsAvailable()) {
            logger.warn("Book borrowing failed - Book ID {} is not available", request.getBookId());
            throw new BookNotAvailableException(request.getBookId());
        }

        // Check if book is currently borrowed by someone else
        Optional<BorrowingRecord> existingBorrowing =
                borrowingRecordRepository.findByBookAndReturnedAtIsNull(book);

        if (existingBorrowing.isPresent()) {
            logger.warn("Book borrowing failed - Book ID {} is already borrowed by borrower ID {}",
                    request.getBookId(), existingBorrowing.get().getBorrower().getId());
            throw new BookAlreadyBorrowedException(request.getBookId());
        }

        // Create borrowing record
        BorrowingRecord borrowingRecord = new BorrowingRecord(borrower, book);
        borrowingRecord = borrowingRecordRepository.save(borrowingRecord);

        // Mark book as not available
        book.markAsBorrowed();

        logger.info("Successfully processed borrow request - Record ID: {}, Borrower: {}, Book: {}",
                borrowingRecord.getId(), borrower.getName(), book.getTitle());

        return mapToResponse(borrowingRecord);
    }

    /**
     * Processes a book return request.
     *
     * Validates that:
     * - Borrower exists
     * - Book exists
     * - Book is currently borrowed by the specified borrower
     * - Book hasn't already been returned
     *
     * @param request the return book request
     * @return the borrowing response with updated transaction details
     * @throws BorrowerNotFoundException if borrower not found
     * @throws BookNotFoundException if book not found
     * @throws BookNotBorrowedByBorrowerException if book not borrowed by borrower
     * @throws BookAlreadyReturnedException if book already returned
     */
    public BorrowingResponse returnBook(ReturnBookRequest request) {
        logger.info("Processing return request - Borrower ID: {}, Book ID: {}",
                request.getBorrowerId(), request.getBookId());

        // Validate borrower exists
        Borrower borrower = borrowerService.findBorrowerById(request.getBorrowerId());

        // Validate book exists
        Book book = bookService.findBookById(request.getBookId());

        // Find active borrowing record for this borrower and book
        Optional<BorrowingRecord> activeBorrowingOpt =
                borrowingRecordRepository.findByBorrowerAndBookAndReturnedAtIsNull(borrower, book);

        if (activeBorrowingOpt.isEmpty()) {
            logger.warn("Book return failed - Book ID {} is not currently borrowed by borrower ID {}",
                    request.getBookId(), request.getBorrowerId());
            throw new BookNotBorrowedByBorrowerException(
                    request.getBorrowerId(), request.getBookId());
        }

        BorrowingRecord borrowingRecord = activeBorrowingOpt.get();

        // Check if already returned (should not happen due to query above, but safety check)
        if (borrowingRecord.isReturned()) {
            logger.warn("Book return failed - Book ID {} has already been returned", request.getBookId());
            throw new BookAlreadyReturnedException(request.getBookId());
        }

        // Mark as returned
        borrowingRecord.markAsReturned();
        borrowingRecord = borrowingRecordRepository.save(borrowingRecord);

        // Mark book as available
        book.markAsReturned();

        logger.info("Successfully processed return request - Record ID: {}, Borrower: {}, Book: {}",
                borrowingRecord.getId(), borrower.getName(), book.getTitle());

        return mapToResponse(borrowingRecord);
    }

    /**
     * Retrieves all borrowing records for a specific borrower.
     *
     * @param borrowerId the borrower's ID
     * @return list of borrowing records for the borrower
     * @throws BorrowerNotFoundException if borrower not found
     */
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getBorrowingHistoryForBorrower(Long borrowerId) {
        logger.debug("Retrieving borrowing history for borrower ID: {}", borrowerId);

        // Validate borrower exists
        Borrower borrower = borrowerService.findBorrowerById(borrowerId);

        List<BorrowingRecord> borrowingRecords = borrowingRecordRepository.findByBorrower(borrower);
        logger.debug("Found {} borrowing records for borrower ID: {}", borrowingRecords.size(), borrowerId);

        return borrowingRecords.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all active borrowing records for a specific borrower.
     *
     * @param borrowerId the borrower's ID
     * @return list of active borrowing records for the borrower
     * @throws BorrowerNotFoundException if borrower not found
     */
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getActiveBorrowingsForBorrower(Long borrowerId) {
        logger.debug("Retrieving active borrowings for borrower ID: {}", borrowerId);

        // Validate borrower exists
        Borrower borrower = borrowerService.findBorrowerById(borrowerId);

        List<BorrowingRecord> activeBorrowings =
                borrowingRecordRepository.findByBorrowerAndReturnedAtIsNull(borrower);
        logger.debug("Found {} active borrowings for borrower ID: {}", activeBorrowings.size(), borrowerId);

        return activeBorrowings.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all active borrowing records in the system.
     *
     * @return list of all active borrowing records
     */
    @Transactional(readOnly = true)
    public List<BorrowingResponse> getAllActiveBorrowings() {
        logger.debug("Retrieving all active borrowings");

        List<BorrowingRecord> activeBorrowings = borrowingRecordRepository.findByReturnedAtIsNull();
        logger.debug("Found {} active borrowings", activeBorrowings.size());

        return activeBorrowings.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Checks if a specific book is currently borrowed.
     *
     * @param bookId the book's ID
     * @return true if the book is currently borrowed, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean isBookCurrentlyBorrowed(Long bookId) {
        return borrowingRecordRepository.isBookCurrentlyBorrowed(bookId);
    }

    /**
     * Gets the count of books currently borrowed by a borrower.
     *
     * @param borrowerId the borrower's ID
     * @return count of books currently borrowed
     */
    @Transactional(readOnly = true)
    public long getActiveBorrowingCount(Long borrowerId) {
        return borrowingRecordRepository.countActiveBorrowingsByBorrowerId(borrowerId);
    }

    /**
     * Retrieves detailed information about who is currently borrowing a specific book.
     *
     * @param bookId the book's ID
     * @return Optional containing borrowing details if book is borrowed, empty otherwise
     */
    @Transactional(readOnly = true)
    public Optional<BorrowingResponse> getCurrentBorrowerForBook(Long bookId) {
        Optional<BorrowingRecord> activeBorrowing =
                borrowingRecordRepository.findActiveByBookId(bookId);

        return activeBorrowing.map(this::mapToResponse);
    }

    /**
     * Maps a BorrowingRecord entity to a BorrowingResponse DTO.
     *
     * @param borrowingRecord the borrowing record entity
     * @return the borrowing response DTO
     */
    private BorrowingResponse mapToResponse(BorrowingRecord borrowingRecord) {
        String status = borrowingRecord.isReturned() ? "RETURNED" : "ACTIVE";

        return new BorrowingResponse(
                borrowingRecord.getId(),
                borrowingRecord.getBorrower().getId(),
                borrowingRecord.getBorrower().getName(),
                borrowingRecord.getBook().getId(),
                borrowingRecord.getBook().getTitle(),
                borrowingRecord.getBook().getAuthor(),
                borrowingRecord.getBorrowedAt(),
                borrowingRecord.getReturnedAt(),
                status
        );
    }
}
