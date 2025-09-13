package com.assigment.library_management_system.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity representing a borrowing transaction.
 *
 * This entity tracks which books are borrowed by which borrowers
 * and maintains the borrowing history.
 */
@Entity
@Table(
        name = "borrowing_records",
        indexes = {
                @Index(name = "idx_borrower_id", columnList = "borrower_id"),
                @Index(name = "idx_book_id", columnList = "book_id"),
                @Index(name = "idx_returned_at", columnList = "returned_at")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"borrower", "book"})
public class BorrowingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "borrowed_at", nullable = false)
    private LocalDateTime borrowedAt;

    @Column(name = "returned_at")
    private LocalDateTime returnedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Custom constructor for creating a new borrowing record.
     */
    public BorrowingRecord(Borrower borrower, Book book) {
        this.borrower = borrower;
        this.book = book;
        this.borrowedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.borrowedAt == null) {
            this.borrowedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /** Marks the book as returned by setting the return timestamp. */
    public void markAsReturned() {
        this.returnedAt = LocalDateTime.now();
    }

    /** Checks if the book has been returned. */
    public boolean isReturned() {
        return this.returnedAt != null;
    }

    /** Checks if this is an active borrowing (book not yet returned). */
    public boolean isActiveBorrowing() {
        return this.returnedAt == null;
    }
}

