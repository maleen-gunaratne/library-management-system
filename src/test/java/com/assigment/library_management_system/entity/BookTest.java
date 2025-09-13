package com.assigment.library_management_system.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    private Book book;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        book = new Book("978-0134685991", "Effective Java", "Joshua Bloch");
    }

    @Test
    void constructor_SetsFieldsCorrectly() {
        assertEquals("978-0134685991", book.getIsbn());
        assertEquals("Effective Java", book.getTitle());
        assertEquals("Joshua Bloch", book.getAuthor());
        assertTrue(book.getIsAvailable());
        assertNull(book.getId());
        assertNull(book.getCreatedAt());
        assertNull(book.getUpdatedAt());
    }

    @Test
    void markAsBorrowed_SetsAvailableToFalse() {
        assertTrue(book.getIsAvailable());
        
        book.markAsBorrowed();
        
        assertFalse(book.getIsAvailable());
    }

    @Test
    void markAsReturned_SetsAvailableToTrue() {
        book.markAsBorrowed();
        assertFalse(book.getIsAvailable());
        
        book.markAsReturned();
        
        assertTrue(book.getIsAvailable());
    }

    @Test
    void onCreate_SetsTimestamps() {
        assertNull(book.getCreatedAt());
        assertNull(book.getUpdatedAt());
        
        book.onCreate();
        
        assertNotNull(book.getCreatedAt());
        assertNotNull(book.getUpdatedAt());
        assertTrue(book.getIsAvailable());
    }

    @Test
    void onCreate_WithNullAvailability_SetsToTrue() {
        book.setIsAvailable(null);
        
        book.onCreate();
        
        assertTrue(book.getIsAvailable());
    }

    @Test
    void onCreate_WithExistingAvailability_DoesNotChange() {
        book.setIsAvailable(false);
        
        book.onCreate();
        
        assertFalse(book.getIsAvailable());
    }

    @Test
    void onUpdate_UpdatesTimestamp() {
        book.setUpdatedAt(now);
        LocalDateTime originalUpdatedAt = book.getUpdatedAt();
        
        try {
            Thread.sleep(1); // Ensure time difference
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        book.onUpdate();
        
        assertNotEquals(originalUpdatedAt, book.getUpdatedAt());
        assertTrue(book.getUpdatedAt().isAfter(originalUpdatedAt) || book.getUpdatedAt().isEqual(originalUpdatedAt));
    }

    @Test
    void equals_SameId_ReturnsTrue() {
        Book book1 = Book.builder().id(1L).isbn("123").title("Title").author("Author").build();
        Book book2 = Book.builder().id(1L).isbn("456").title("Other").author("Other").build();
        
        assertEquals(book1, book2);
    }

    @Test
    void equals_DifferentId_ReturnsFalse() {
        Book book1 = Book.builder().id(1L).isbn("123").title("Title").author("Author").build();
        Book book2 = Book.builder().id(2L).isbn("123").title("Title").author("Author").build();
        
        assertNotEquals(book1, book2);
    }

    @Test
    void equals_NullId_ReturnsFalse() {
        Book book1 = Book.builder().isbn("123").title("Title").author("Author").build();
        Book book2 = Book.builder().isbn("123").title("Title").author("Author").build();
        
        assertNotEquals(book1, book2);
    }

    @Test
    void equals_SameInstance_ReturnsTrue() {
        assertEquals(book, book);
    }

    @Test
    void equals_NullObject_ReturnsFalse() {
        assertNotEquals(book, null);
    }

    @Test
    void equals_DifferentClass_ReturnsFalse() {
        assertNotEquals(book, "not a book");
    }

    @Test
    void hashCode_WithId_ReturnsIdHashCode() {
        book.setId(123L);
        
        assertEquals(123L, book.hashCode());
    }

    @Test
    void hashCode_WithoutId_ReturnsZero() {
        assertEquals(0, book.hashCode());
    }

    @Test
    void builderPattern_CreatesBookCorrectly() {
        Book builtBook = Book.builder()
                .id(1L)
                .isbn("123456789")
                .title("Test Book")
                .author("Test Author")
                .isAvailable(false)
                .createdAt(now)
                .updatedAt(now)
                .build();

        assertEquals(1L, builtBook.getId());
        assertEquals("123456789", builtBook.getIsbn());
        assertEquals("Test Book", builtBook.getTitle());
        assertEquals("Test Author", builtBook.getAuthor());
        assertFalse(builtBook.getIsAvailable());
        assertEquals(now, builtBook.getCreatedAt());
        assertEquals(now, builtBook.getUpdatedAt());
    }
}