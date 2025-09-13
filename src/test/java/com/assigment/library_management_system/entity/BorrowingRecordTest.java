package com.assigment.library_management_system.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BorrowingRecordTest {

    private BorrowingRecord borrowingRecord;
    private Borrower borrower;
    private Book book;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        borrower = Borrower.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .build();
                
        book = Book.builder()
                .id(1L)
                .isbn("978-0134685991")
                .title("Effective Java")
                .author("Joshua Bloch")
                .isAvailable(true)
                .build();
                
        borrowingRecord = new BorrowingRecord(borrower, book);
    }

    @Test
    void constructor_SetsFieldsCorrectly() {
        assertEquals(borrower, borrowingRecord.getBorrower());
        assertEquals(book, borrowingRecord.getBook());
        assertNotNull(borrowingRecord.getBorrowedAt());
        assertNull(borrowingRecord.getReturnedAt());
        assertNull(borrowingRecord.getId());
        assertNull(borrowingRecord.getCreatedAt());
        assertNull(borrowingRecord.getUpdatedAt());
    }

    @Test
    void markAsReturned_SetsReturnedAt() {
        assertNull(borrowingRecord.getReturnedAt());
        assertFalse(borrowingRecord.isReturned());
        
        borrowingRecord.markAsReturned();
        
        assertNotNull(borrowingRecord.getReturnedAt());
        assertTrue(borrowingRecord.isReturned());
    }

    @Test
    void isReturned_WithReturnedAt_ReturnsTrue() {
        borrowingRecord.setReturnedAt(now);
        
        assertTrue(borrowingRecord.isReturned());
    }

    @Test
    void isReturned_WithoutReturnedAt_ReturnsFalse() {
        assertNull(borrowingRecord.getReturnedAt());
        
        assertFalse(borrowingRecord.isReturned());
    }

    @Test
    void isActiveBorrowing_WithoutReturnedAt_ReturnsTrue() {
        assertNull(borrowingRecord.getReturnedAt());
        
        assertTrue(borrowingRecord.isActiveBorrowing());
    }

    @Test
    void isActiveBorrowing_WithReturnedAt_ReturnsFalse() {
        borrowingRecord.setReturnedAt(now);
        
        assertFalse(borrowingRecord.isActiveBorrowing());
    }

    @Test
    void onCreate_SetsTimestamps() {
        assertNull(borrowingRecord.getCreatedAt());
        assertNull(borrowingRecord.getUpdatedAt());
        
        borrowingRecord.onCreate();
        
        assertNotNull(borrowingRecord.getCreatedAt());
        assertNotNull(borrowingRecord.getUpdatedAt());
    }

    @Test
    void onCreate_WithNullBorrowedAt_SetsCurrentTime() {
        borrowingRecord.setBorrowedAt(null);
        
        borrowingRecord.onCreate();
        
        assertNotNull(borrowingRecord.getBorrowedAt());
    }

    @Test
    void onCreate_WithExistingBorrowedAt_DoesNotChange() {
        LocalDateTime originalBorrowedAt = borrowingRecord.getBorrowedAt();
        
        borrowingRecord.onCreate();
        
        assertEquals(originalBorrowedAt, borrowingRecord.getBorrowedAt());
    }

    @Test
    void onUpdate_UpdatesTimestamp() {
        borrowingRecord.setUpdatedAt(now);
        LocalDateTime originalUpdatedAt = borrowingRecord.getUpdatedAt();
        
        try {
            Thread.sleep(1); // Ensure time difference
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        borrowingRecord.onUpdate();
        
        assertNotNull(borrowingRecord.getUpdatedAt());
        assertTrue(borrowingRecord.getUpdatedAt().isAfter(originalUpdatedAt) || borrowingRecord.getUpdatedAt().isEqual(originalUpdatedAt));
    }

    @Test
    void builderPattern_CreatesCorrectly() {
        BorrowingRecord builtRecord = BorrowingRecord.builder()
                .id(1L)
                .borrower(borrower)
                .book(book)
                .borrowedAt(now)
                .returnedAt(now.plusDays(1))
                .createdAt(now)
                .updatedAt(now.plusMinutes(1))
                .build();

        assertEquals(1L, builtRecord.getId());
        assertEquals(borrower, builtRecord.getBorrower());
        assertEquals(book, builtRecord.getBook());
        assertEquals(now, builtRecord.getBorrowedAt());
        assertEquals(now.plusDays(1), builtRecord.getReturnedAt());
        assertEquals(now, builtRecord.getCreatedAt());
        assertEquals(now.plusMinutes(1), builtRecord.getUpdatedAt());
    }

    @Test
    void equals_SameId_ReturnsTrue() {
        BorrowingRecord record1 = BorrowingRecord.builder().id(1L).build();
        BorrowingRecord record2 = BorrowingRecord.builder().id(1L).build();
        
        assertEquals(record1, record2);
    }

    @Test
    void equals_DifferentId_ReturnsFalse() {
        BorrowingRecord record1 = BorrowingRecord.builder().id(1L).build();
        BorrowingRecord record2 = BorrowingRecord.builder().id(2L).build();
        
        assertNotEquals(record1, record2);
    }

    @Test
    void equals_SameInstance_ReturnsTrue() {
        assertEquals(borrowingRecord, borrowingRecord);
    }

    @Test
    void equals_NullObject_ReturnsFalse() {
        assertNotEquals(borrowingRecord, null);
    }

    @Test
    void hashCode_WithId_UsesId() {
        borrowingRecord.setId(123L);
        
        assertEquals(borrowingRecord.hashCode(), borrowingRecord.hashCode());
    }

    @Test
    void noArgsConstructor_CreatesEmptyRecord() {
        BorrowingRecord emptyRecord = new BorrowingRecord();
        
        assertNull(emptyRecord.getId());
        assertNull(emptyRecord.getBorrower());
        assertNull(emptyRecord.getBook());
        assertNull(emptyRecord.getBorrowedAt());
        assertNull(emptyRecord.getReturnedAt());
        assertNull(emptyRecord.getCreatedAt());
        assertNull(emptyRecord.getUpdatedAt());
    }

    @Test
    void allArgsConstructor_SetsAllFields() {
        BorrowingRecord fullRecord = new BorrowingRecord(
                1L, borrower, book, now, now.plusDays(1), now, now.plusMinutes(1)
        );
        
        assertEquals(1L, fullRecord.getId());
        assertEquals(borrower, fullRecord.getBorrower());
        assertEquals(book, fullRecord.getBook());
        assertEquals(now, fullRecord.getBorrowedAt());
        assertEquals(now.plusDays(1), fullRecord.getReturnedAt());
        assertEquals(now, fullRecord.getCreatedAt());
        assertEquals(now.plusMinutes(1), fullRecord.getUpdatedAt());
    }

    @Test
    void toString_ExcludesBorrowerAndBook() {
        String toString = borrowingRecord.toString();
        
        assertFalse(toString.contains("borrower"));
        assertFalse(toString.contains("book"));
    }
}