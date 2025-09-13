package com.assigment.library_management_system.contoller;

import com.assigment.library_management_system.dto.BorrowBookRequest;
import com.assigment.library_management_system.dto.BorrowingResponse;
import com.assigment.library_management_system.dto.ReturnBookRequest;
import com.assigment.library_management_system.service.BorrowingService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for borrowing and returning operations.
 *
 * This controller provides endpoints for:
 * - Borrowing books on behalf of borrowers
 * - Returning borrowed books
 * - Viewing borrowing history and current borrowings
 * - Administrative operations for managing borrowings
 */


@RestController
@RequestMapping("/api/v1/borrowings")
public class BorrowingController {

    private static final Logger logger = LoggerFactory.getLogger(BorrowingController.class);

    private final BorrowingService borrowingService;

    @Autowired
    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    /**
     * Processes a book borrowing request on behalf of a borrower.
     *
     * @param request the borrow book request containing borrower ID and book ID
     * @return the borrowing transaction details
     */

    @PostMapping("/borrow")
    public ResponseEntity<BorrowingResponse> borrowBook(
            @Valid @RequestBody BorrowBookRequest request) {

        logger.info("Received borrow request from borrower {} for book {}",
                request.getBorrowerId(), request.getBookId());

        BorrowingResponse response = borrowingService.borrowBook(request);

        logger.info("Successfully processed borrow request - Record ID: {}",
                response.getBorrowingRecordId());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Processes a book return request on behalf of a borrower.
     *
     * @param request the return book request containing borrower ID and book ID
     * @return the updated borrowing transaction details
     */
    @PostMapping("/return")
    public ResponseEntity<BorrowingResponse> returnBook(
            @Valid @RequestBody ReturnBookRequest request) {

        logger.info("Received return request from borrower {} for book {}",
                request.getBorrowerId(), request.getBookId());

        BorrowingResponse response = borrowingService.returnBook(request);

        logger.info("Successfully processed return request - Record ID: {}",
                response.getBorrowingRecordId());

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the complete borrowing history for a specific borrower.
     *
     * @param borrowerId the borrower's ID
     * @return list of all borrowing records for the borrower
     */
    @GetMapping("/borrower/{borrowerId}/history")
    public ResponseEntity<List<BorrowingResponse>> getBorrowingHistory(
            @PathVariable Long borrowerId) {

        logger.debug("Received request for borrowing history of borrower {}", borrowerId);

        List<BorrowingResponse> history =
                borrowingService.getBorrowingHistoryForBorrower(borrowerId);

        logger.debug("Returning {} borrowing records for borrower {}", history.size(), borrowerId);

        return ResponseEntity.ok(history);
    }

    /**
     * Retrieves current active borrowings for a specific borrower.
     *
     * @param borrowerId the borrower's ID
     * @return list of active borrowing records for the borrower
     */
    @GetMapping("/borrower/{borrowerId}/current")
    public ResponseEntity<List<BorrowingResponse>> getCurrentBorrowings(
            @PathVariable Long borrowerId) {

        logger.debug("Received request for current borrowings of borrower {}", borrowerId);

        List<BorrowingResponse> currentBorrowings =
                borrowingService.getActiveBorrowingsForBorrower(borrowerId);

        logger.debug("Returning {} current borrowings for borrower {}",
                currentBorrowings.size(), borrowerId);

        return ResponseEntity.ok(currentBorrowings);
    }

    /**
     * Retrieves all active borrowings in the system (administrative endpoint).
     *
     * @return list of all active borrowing records
     */
    @GetMapping("/active")
    public ResponseEntity<List<BorrowingResponse>> getAllActiveBorrowings() {

        logger.debug("Received request for all active borrowings");

        List<BorrowingResponse> activeBorrowings =
                borrowingService.getAllActiveBorrowings();

        logger.debug("Returning {} active borrowings", activeBorrowings.size());

        return ResponseEntity.ok(activeBorrowings);
    }

    /**
     * Checks if a specific book is currently borrowed.
     *
     * @param bookId the book's ID
     * @return true if the book is currently borrowed, false otherwise
     */
    @GetMapping("/book/{bookId}/status")
    public ResponseEntity<Boolean> isBookCurrentlyBorrowed(
            @PathVariable Long bookId) {

        logger.debug("Checking borrowing status for book {}", bookId);

        boolean isBorrowed = borrowingService.isBookCurrentlyBorrowed(bookId);

        return ResponseEntity.ok(isBorrowed);
    }

    /**
     * Retrieves detailed information about who is currently borrowing a specific book.
     *
     * @param bookId the book's ID
     * @return borrowing details if book is borrowed, empty response if available
     */
    @GetMapping("/book/{bookId}/current-borrower")

    public ResponseEntity<BorrowingResponse> getCurrentBorrowerForBook(
            @PathVariable Long bookId) {

        logger.debug("Getting current borrower information for book {}", bookId);

        Optional<BorrowingResponse> currentBorrower =
                borrowingService.getCurrentBorrowerForBook(bookId);

        if (currentBorrower.isPresent()) {
            return ResponseEntity.ok(currentBorrower.get());
        } else {
            logger.debug("Book {} is not currently borrowed", bookId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Gets the count of books currently borrowed by a specific borrower.
     *
     * @param borrowerId the borrower's ID
     * @return count of books currently borrowed
     */
    @GetMapping("/borrower/{borrowerId}/count")
    public ResponseEntity<Long> getActiveBorrowingCount(
            @PathVariable Long borrowerId) {

        logger.debug("Getting active borrowing count for borrower {}", borrowerId);

        long count = borrowingService.getActiveBorrowingCount(borrowerId);

        return ResponseEntity.ok(count);
    }

    /**
     * Alternative endpoint for borrowing a book using path parameters.
     *
     * @param borrowerId the borrower's ID
     * @param bookId the book's ID
     * @return the borrowing transaction details
     */
    @PostMapping("/borrower/{borrowerId}/borrow/{bookId}")

    public ResponseEntity<BorrowingResponse> borrowBookAlternative(
            @PathVariable Long borrowerId,
            @PathVariable Long bookId) {

        BorrowBookRequest request = new BorrowBookRequest(borrowerId, bookId);
        return borrowBook(request);
    }

    /**
     * Alternative endpoint for returning a book using path parameters.
     *
     * @param borrowerId the borrower's ID
     * @param bookId the book's ID
     * @return the updated borrowing transaction details
     */
    @PostMapping("/borrower/{borrowerId}/return/{bookId}")
    public ResponseEntity<BorrowingResponse> returnBookAlternative(
            @PathVariable Long borrowerId,
            @PathVariable Long bookId) {

        ReturnBookRequest request = new ReturnBookRequest(borrowerId, bookId);
        return returnBook(request);
    }
}