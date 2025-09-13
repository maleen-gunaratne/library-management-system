package com.assigment.library_management_system.service;

import com.assigment.library_management_system.dto.BorrowBookRequest;
import com.assigment.library_management_system.dto.BorrowingResponse;
import com.assigment.library_management_system.dto.ReturnBookRequest;
import com.assigment.library_management_system.entity.Book;
import com.assigment.library_management_system.entity.Borrower;
import com.assigment.library_management_system.entity.BorrowingRecord;
import com.assigment.library_management_system.exception.customExceptions.*;
import com.assigment.library_management_system.repository.BorrowingRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceTest {

    @Mock
    private BorrowingRecordRepository borrowingRecordRepository;

    @Mock
    private BorrowerService borrowerService;

    @Mock
    private BookService bookService;

    @InjectMocks
    private BorrowingService borrowingService;

    private Book testBook;
    private Borrower testBorrower;
    private BorrowingRecord testBorrowingRecord;
    private BorrowBookRequest borrowBookRequest;
    private ReturnBookRequest returnBookRequest;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();

        testBook = Book.builder()
                .id(1L)
                .isbn("978-0134685991")
                .title("Effective Java")
                .author("Joshua Bloch")
                .isAvailable(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        testBorrower = Borrower.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .createdAt(now)
                .updatedAt(now)
                .build();

        testBorrowingRecord = BorrowingRecord.builder()
                .id(1L)
                .borrower(testBorrower)
                .book(testBook)
                .borrowedAt(now)
                .returnedAt(null)
                .createdAt(now)
                .updatedAt(now)
                .build();

        borrowBookRequest = new BorrowBookRequest();
        borrowBookRequest.setBorrowerId(1L);
        borrowBookRequest.setBookId(1L);

        returnBookRequest = new ReturnBookRequest();
        returnBookRequest.setBorrowerId(1L);
        returnBookRequest.setBookId(1L);
    }

    @Test
    void borrowBook_Success() {
        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(1L)).thenReturn(testBook);
        when(borrowingRecordRepository.findByBookAndReturnedAtIsNull(testBook)).thenReturn(Optional.empty());
        when(borrowingRecordRepository.save(any(BorrowingRecord.class))).thenReturn(testBorrowingRecord);

        BorrowingResponse result = borrowingService.borrowBook(borrowBookRequest);

        assertNotNull(result);
        assertEquals(testBorrower.getId(), result.getBorrowerId());
        assertEquals(testBorrower.getName(), result.getBorrowerName());
        assertEquals(testBook.getId(), result.getBookId());
        assertEquals(testBook.getTitle(), result.getBookTitle());
        assertEquals("ACTIVE", result.getStatus());

        verify(borrowerService).findBorrowerById(1L);
        verify(bookService).findBookById(1L);
        verify(borrowingRecordRepository).findByBookAndReturnedAtIsNull(testBook);
        verify(borrowingRecordRepository).save(any(BorrowingRecord.class));
        // Note: We can't verify method calls on non-mock objects
    }

    @Test
    void borrowBook_BookNotAvailable_ThrowsException() {
        Book unavailableBook = Book.builder()
                .id(1L)
                .isbn("978-0134685991")
                .title("Effective Java")
                .author("Joshua Bloch")
                .isAvailable(false)
                .build();

        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(1L)).thenReturn(unavailableBook);

        BookNotAvailableException exception = assertThrows(
                BookNotAvailableException.class,
                () -> borrowingService.borrowBook(borrowBookRequest)
        );

        verify(borrowerService).findBorrowerById(1L);
        verify(bookService).findBookById(1L);
        verify(borrowingRecordRepository, never()).save(any(BorrowingRecord.class));
    }

    @Test
    void borrowBook_BookAlreadyBorrowed_ThrowsException() {
        BorrowingRecord existingBorrowing = BorrowingRecord.builder()
                .id(2L)
                .borrower(testBorrower)
                .book(testBook)
                .borrowedAt(now.minusDays(1))
                .returnedAt(null)
                .build();

        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(1L)).thenReturn(testBook);
        when(borrowingRecordRepository.findByBookAndReturnedAtIsNull(testBook))
                .thenReturn(Optional.of(existingBorrowing));

        BookAlreadyBorrowedException exception = assertThrows(
                BookAlreadyBorrowedException.class,
                () -> borrowingService.borrowBook(borrowBookRequest)
        );

        verify(borrowingRecordRepository, never()).save(any(BorrowingRecord.class));
    }

    @Test
    void borrowBook_BorrowerNotFound_ThrowsException() {
        when(borrowerService.findBorrowerById(999L)).thenThrow(new BorrowerNotFoundException(999L));

        BorrowBookRequest invalidRequest = new BorrowBookRequest();
        invalidRequest.setBorrowerId(999L);
        invalidRequest.setBookId(1L);

        BorrowerNotFoundException exception = assertThrows(
                BorrowerNotFoundException.class,
                () -> borrowingService.borrowBook(invalidRequest)
        );

        verify(borrowerService).findBorrowerById(999L);
        verify(bookService, never()).findBookById(anyLong());
    }

    @Test
    void borrowBook_BookNotFound_ThrowsException() {
        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(999L)).thenThrow(new BookNotFoundException(999L));

        BorrowBookRequest invalidRequest = new BorrowBookRequest();
        invalidRequest.setBorrowerId(1L);
        invalidRequest.setBookId(999L);

        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> borrowingService.borrowBook(invalidRequest)
        );

        verify(borrowerService).findBorrowerById(1L);
        verify(bookService).findBookById(999L);
    }

    @Test
    void returnBook_Success() {
        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(1L)).thenReturn(testBook);
        when(borrowingRecordRepository.findByBorrowerAndBookAndReturnedAtIsNull(testBorrower, testBook))
                .thenReturn(Optional.of(testBorrowingRecord));
        when(borrowingRecordRepository.save(any(BorrowingRecord.class))).thenReturn(testBorrowingRecord);

        BorrowingResponse result = borrowingService.returnBook(returnBookRequest);

        assertNotNull(result);
        assertEquals(testBorrower.getId(), result.getBorrowerId());
        assertEquals(testBook.getId(), result.getBookId());

        verify(borrowerService).findBorrowerById(1L);
        verify(bookService).findBookById(1L);
        verify(borrowingRecordRepository).findByBorrowerAndBookAndReturnedAtIsNull(testBorrower, testBook);
        verify(borrowingRecordRepository).save(any(BorrowingRecord.class));
        // Note: We can't verify method calls on non-mock objects
        // Instead, we verify the service interaction with mocked repositories
    }

    @Test
    void returnBook_BookNotBorrowedByBorrower_ThrowsException() {
        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(1L)).thenReturn(testBook);
        when(borrowingRecordRepository.findByBorrowerAndBookAndReturnedAtIsNull(testBorrower, testBook))
                .thenReturn(Optional.empty());

        BookNotBorrowedByBorrowerException exception = assertThrows(
                BookNotBorrowedByBorrowerException.class,
                () -> borrowingService.returnBook(returnBookRequest)
        );

        verify(borrowingRecordRepository, never()).save(any(BorrowingRecord.class));
    }

    @Test
    void returnBook_BookAlreadyReturned_ThrowsException() {
        BorrowingRecord returnedRecord = BorrowingRecord.builder()
                .id(1L)
                .borrower(testBorrower)
                .book(testBook)
                .borrowedAt(now.minusDays(1))
                .returnedAt(now.minusHours(1))
                .build();

        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(bookService.findBookById(1L)).thenReturn(testBook);
        when(borrowingRecordRepository.findByBorrowerAndBookAndReturnedAtIsNull(testBorrower, testBook))
                .thenReturn(Optional.of(returnedRecord));

        BookAlreadyReturnedException exception = assertThrows(
                BookAlreadyReturnedException.class,
                () -> borrowingService.returnBook(returnBookRequest)
        );

        verify(borrowingRecordRepository, never()).save(any(BorrowingRecord.class));
    }

    @Test
    void getBorrowingHistoryForBorrower_Success() {
        BorrowingRecord secondRecord = BorrowingRecord.builder()
                .id(2L)
                .borrower(testBorrower)
                .book(testBook)
                .borrowedAt(now.minusDays(2))
                .returnedAt(now.minusDays(1))
                .build();

        List<BorrowingRecord> history = Arrays.asList(testBorrowingRecord, secondRecord);

        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(borrowingRecordRepository.findByBorrower(testBorrower)).thenReturn(history);

        List<BorrowingResponse> result = borrowingService.getBorrowingHistoryForBorrower(1L);

        assertEquals(2, result.size());
        verify(borrowerService).findBorrowerById(1L);
        verify(borrowingRecordRepository).findByBorrower(testBorrower);
    }

    @Test
    void getActiveBorrowingsForBorrower_Success() {
        List<BorrowingRecord> activeBorrowings = Collections.singletonList(testBorrowingRecord);

        when(borrowerService.findBorrowerById(1L)).thenReturn(testBorrower);
        when(borrowingRecordRepository.findByBorrowerAndReturnedAtIsNull(testBorrower))
                .thenReturn(activeBorrowings);

        List<BorrowingResponse> result = borrowingService.getActiveBorrowingsForBorrower(1L);

        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0).getStatus());
        verify(borrowerService).findBorrowerById(1L);
        verify(borrowingRecordRepository).findByBorrowerAndReturnedAtIsNull(testBorrower);
    }

    @Test
    void getAllActiveBorrowings_Success() {
        List<BorrowingRecord> activeBorrowings = Collections.singletonList(testBorrowingRecord);

        when(borrowingRecordRepository.findByReturnedAtIsNull()).thenReturn(activeBorrowings);

        List<BorrowingResponse> result = borrowingService.getAllActiveBorrowings();

        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0).getStatus());
        verify(borrowingRecordRepository).findByReturnedAtIsNull();
    }

    @Test
    void getAllActiveBorrowings_EmptyList() {
        when(borrowingRecordRepository.findByReturnedAtIsNull()).thenReturn(Collections.emptyList());

        List<BorrowingResponse> result = borrowingService.getAllActiveBorrowings();

        assertTrue(result.isEmpty());
        verify(borrowingRecordRepository).findByReturnedAtIsNull();
    }

    @Test
    void isBookCurrentlyBorrowed_True() {
        when(borrowingRecordRepository.isBookCurrentlyBorrowed(1L)).thenReturn(true);

        boolean result = borrowingService.isBookCurrentlyBorrowed(1L);

        assertTrue(result);
        verify(borrowingRecordRepository).isBookCurrentlyBorrowed(1L);
    }

    @Test
    void isBookCurrentlyBorrowed_False() {
        when(borrowingRecordRepository.isBookCurrentlyBorrowed(1L)).thenReturn(false);

        boolean result = borrowingService.isBookCurrentlyBorrowed(1L);

        assertFalse(result);
        verify(borrowingRecordRepository).isBookCurrentlyBorrowed(1L);
    }

    @Test
    void getActiveBorrowingCount_ReturnsCount() {
        when(borrowingRecordRepository.countActiveBorrowingsByBorrowerId(1L)).thenReturn(3L);

        long result = borrowingService.getActiveBorrowingCount(1L);

        assertEquals(3L, result);
        verify(borrowingRecordRepository).countActiveBorrowingsByBorrowerId(1L);
    }

    @Test
    void getActiveBorrowingCount_ReturnsZero() {
        when(borrowingRecordRepository.countActiveBorrowingsByBorrowerId(1L)).thenReturn(0L);

        long result = borrowingService.getActiveBorrowingCount(1L);

        assertEquals(0L, result);
        verify(borrowingRecordRepository).countActiveBorrowingsByBorrowerId(1L);
    }

    @Test
    void getCurrentBorrowerForBook_BookIsBorrowed() {
        when(borrowingRecordRepository.findActiveByBookId(1L)).thenReturn(Optional.of(testBorrowingRecord));

        Optional<BorrowingResponse> result = borrowingService.getCurrentBorrowerForBook(1L);

        assertTrue(result.isPresent());
        assertEquals(testBorrower.getId(), result.get().getBorrowerId());
        assertEquals(testBook.getId(), result.get().getBookId());
        verify(borrowingRecordRepository).findActiveByBookId(1L);
    }

    @Test
    void getCurrentBorrowerForBook_BookNotBorrowed() {
        when(borrowingRecordRepository.findActiveByBookId(1L)).thenReturn(Optional.empty());

        Optional<BorrowingResponse> result = borrowingService.getCurrentBorrowerForBook(1L);

        assertFalse(result.isPresent());
        verify(borrowingRecordRepository).findActiveByBookId(1L);
    }
}