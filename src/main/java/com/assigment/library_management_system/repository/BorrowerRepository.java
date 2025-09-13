package com.assigment.library_management_system.repository;

//mport com.library.entity.Borrower;
import com.assigment.library_management_system.entity.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Borrower entities.
 *
 * Provides data access operations for borrower management.
 * Spring Data JPA automatically implements basic CRUD operations.
 */
@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    /**
     * Finds a borrower by their email address.
     *
     * @param email the borrower's email address
     * @return Optional containing the borrower if found, empty otherwise
     */
    Optional<Borrower> findByEmail(String email);

    /**
     * Checks if a borrower exists with the given email address.
     *
     * @param email the email address to check
     * @return true if a borrower with this email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a borrower by email (case-insensitive).
     *
     * @param email the borrower's email address
     * @return Optional containing the borrower if found, empty otherwise
     */
    @Query("SELECT b FROM Borrower b WHERE LOWER(b.email) = LOWER(:email)")
    Optional<Borrower> findByEmailIgnoreCase(@Param("email") String email);

    /**
     * Checks if a borrower exists with the given email address (case-insensitive).
     *
     * @param email the email address to check
     * @return true if a borrower with this email exists, false otherwise
     */
    @Query("SELECT COUNT(b) > 0 FROM Borrower b WHERE LOWER(b.email) = LOWER(:email)")
    boolean existsByEmailIgnoreCase(@Param("email") String email);
}
