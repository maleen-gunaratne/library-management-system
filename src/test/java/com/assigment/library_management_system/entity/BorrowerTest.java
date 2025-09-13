package com.assigment.library_management_system.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BorrowerTest {

    private Borrower borrower;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        borrower = new Borrower("John Doe", "john.doe@example.com");
    }

    @Test
    void constructor_SetsFieldsCorrectly() {
        assertEquals("John Doe", borrower.getName());
        assertEquals("john.doe@example.com", borrower.getEmail());
        assertNull(borrower.getId());
        assertNull(borrower.getCreatedAt());
        assertNull(borrower.getUpdatedAt());
    }

    @Test
    void onCreate_SetsTimestamps() {
        assertNull(borrower.getCreatedAt());
        assertNull(borrower.getUpdatedAt());
        
        borrower.onCreate();
        
        assertNotNull(borrower.getCreatedAt());
        assertNotNull(borrower.getUpdatedAt());
    }

    @Test
    void onUpdate_UpdatesTimestamp() {
        borrower.setUpdatedAt(now);
        LocalDateTime originalUpdatedAt = borrower.getUpdatedAt();
        
        try {
            Thread.sleep(1); // Ensure time difference
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        borrower.onUpdate();
        
        assertNotNull(borrower.getUpdatedAt());
        assertTrue(borrower.getUpdatedAt().isAfter(originalUpdatedAt) || borrower.getUpdatedAt().isEqual(originalUpdatedAt));
    }

    @Test
    void builderPattern_CreatesCorrectly() {
        Borrower builtBorrower = Borrower.builder()
                .id(1L)
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .createdAt(now)
                .updatedAt(now)
                .build();

        assertEquals(1L, builtBorrower.getId());
        assertEquals("Jane Smith", builtBorrower.getName());
        assertEquals("jane.smith@example.com", builtBorrower.getEmail());
        assertEquals(now, builtBorrower.getCreatedAt());
        assertEquals(now, builtBorrower.getUpdatedAt());
    }

    @Test
    void settersAndGetters_WorkCorrectly() {
        borrower.setId(1L);
        borrower.setName("Updated Name");
        borrower.setEmail("updated@example.com");
        borrower.setCreatedAt(now);
        borrower.setUpdatedAt(now.plusMinutes(1));

        assertEquals(1L, borrower.getId());
        assertEquals("Updated Name", borrower.getName());
        assertEquals("updated@example.com", borrower.getEmail());
        assertEquals(now, borrower.getCreatedAt());
        assertEquals(now.plusMinutes(1), borrower.getUpdatedAt());
    }

    @Test
    void noArgsConstructor_CreatesEmptyBorrower() {
        Borrower emptyBorrower = new Borrower();
        
        assertNull(emptyBorrower.getId());
        assertNull(emptyBorrower.getName());
        assertNull(emptyBorrower.getEmail());
        assertNull(emptyBorrower.getCreatedAt());
        assertNull(emptyBorrower.getUpdatedAt());
    }

    @Test
    void allArgsConstructor_SetsAllFields() {
        Borrower fullBorrower = new Borrower(1L, "Test Name", "test@example.com", now, now.plusMinutes(1));
        
        assertEquals(1L, fullBorrower.getId());
        assertEquals("Test Name", fullBorrower.getName());
        assertEquals("test@example.com", fullBorrower.getEmail());
        assertEquals(now, fullBorrower.getCreatedAt());
        assertEquals(now.plusMinutes(1), fullBorrower.getUpdatedAt());
    }
}