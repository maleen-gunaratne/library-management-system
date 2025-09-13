package com.assigment.library_management_system.repository;

import com.assigment.library_management_system.entity.Book;
import com.assigment.library_management_system.entity.Borrower;
import com.assigment.library_management_system.entity.BorrowingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BorrowingRecord entities.
 *
 * Provides data access operations for borrowing transaction management.
 */
@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    /**
     * Finds the active borrowing record for a specific book.
     * An active borrowing is one where the book hasn't been returned yet.
     *
     * @param book the book to check
     * @return Optional containing the active borrowing record if exists, empty otherwise
     */
    Optional<BorrowingRecord> findByBookAndReturnedAtIsNull(Book book);

    /**
     * Finds the active borrowing record for a specific book by book ID.
     *
     * @param bookId the book ID to check
     * @return Optional containing the active borrowing record if exists, empty otherwise
     */
    @Query("SELECT br FROM BorrowingRecord br WHERE br.book.id = :bookId AND br.returnedAt IS NULL")
    Optional<BorrowingRecord> findActiveByBookId(@Param("bookId") Long bookId);

    /**
     * Finds all active borrowing records for a specific borrower.
     *
     * @param borrower the borrower
     * @return list of active borrowing records
     */
    List<BorrowingRecord> findByBorrowerAndReturnedAtIsNull(Borrower borrower);

    /**
     * Finds all borrowing records (both active and returned) for a specific borrower.
     *
     * @param borrower the borrower
     * @return list of all borrowing records for the borrower
     */
    List<BorrowingRecord> findByBorrower(Borrower borrower);

    /**
     * Finds all active borrowing records in the system.
     *
     * @return list of all active borrowing records
     */
    List<BorrowingRecord> findByReturnedAtIsNull();

    /**
     * Finds all returned borrowing records in the system.
     *
     * @return list of all returned borrowing records
     */
    List<BorrowingRecord> findByReturnedAtIsNotNull();

    /**
     * Finds the active borrowing record for a specific borrower and book combination.
     *
     * @param borrower the borrower
     * @param book the book
     * @return Optional containing the active borrowing record if exists, empty otherwise
     */
    Optional<BorrowingRecord> findByBorrowerAndBookAndReturnedAtIsNull(Borrower borrower, Book book);

    /**
     * Checks if a book is currently being borrowed by any borrower.
     *
     * @param bookId the book ID to check
     * @return true if the book is currently borrowed, false otherwise
     */
    @Query("SELECT COUNT(br) > 0 FROM BorrowingRecord br WHERE br.book.id = :bookId AND br.returnedAt IS NULL")
    boolean isBookCurrentlyBorrowed(@Param("bookId") Long bookId);

    /**
     * Counts the total number of books currently borrowed by a borrower.
     *
     * @param borrowerId the borrower ID
     * @return count of books currently borrowed
     */
    @Query("SELECT COUNT(br) FROM BorrowingRecord br WHERE br.borrower.id = :borrowerId AND br.returnedAt IS NULL")
    long countActiveBorrowingsByBorrowerId(@Param("borrowerId") Long borrowerId);
}
