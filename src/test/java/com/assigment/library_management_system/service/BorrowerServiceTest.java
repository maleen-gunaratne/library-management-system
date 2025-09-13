package com.assigment.library_management_system.service;

import com.assigment.library_management_system.dto.BorrowerResponse;
import com.assigment.library_management_system.dto.CreateBorrowerRequest;
import com.assigment.library_management_system.entity.Borrower;
import com.assigment.library_management_system.exception.customExceptions.BorrowerNotFoundException;
import com.assigment.library_management_system.exception.customExceptions.DuplicateEmailException;
import com.assigment.library_management_system.repository.BorrowerRepository;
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
class BorrowerServiceTest {

    @Mock
    private BorrowerRepository borrowerRepository;

    @InjectMocks
    private BorrowerService borrowerService;

    private Borrower testBorrower;
    private CreateBorrowerRequest createBorrowerRequest;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        testBorrower = Borrower.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .createdAt(now)
                .updatedAt(now)
                .build();

        createBorrowerRequest = CreateBorrowerRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .build();
    }

    @Test
    void registerBorrower_Success() {
        when(borrowerRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(false);
        when(borrowerRepository.save(any(Borrower.class))).thenReturn(testBorrower);

        BorrowerResponse result = borrowerService.registerBorrower(createBorrowerRequest);

        assertNotNull(result);
        assertEquals(testBorrower.getId(), result.getId());
        assertEquals(testBorrower.getName(), result.getName());
        assertEquals(testBorrower.getEmail(), result.getEmail());
        assertEquals(testBorrower.getCreatedAt(), result.getCreatedAt());
        assertEquals(testBorrower.getUpdatedAt(), result.getUpdatedAt());

        verify(borrowerRepository).existsByEmailIgnoreCase("john.doe@example.com");
        verify(borrowerRepository).save(any(Borrower.class));
    }

    @Test
    void registerBorrower_DuplicateEmail_ThrowsException() {
        when(borrowerRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> borrowerService.registerBorrower(createBorrowerRequest)
        );

        assertTrue(exception.getMessage().contains("john.doe@example.com"));
        verify(borrowerRepository).existsByEmailIgnoreCase("john.doe@example.com");
        verify(borrowerRepository, never()).save(any(Borrower.class));
    }

    @Test
    void registerBorrower_DuplicateEmailCaseInsensitive_ThrowsException() {
        CreateBorrowerRequest requestWithUppercaseEmail = CreateBorrowerRequest.builder()
                .name("John Doe")
                .email("JOHN.DOE@EXAMPLE.COM")
                .build();
        
        when(borrowerRepository.existsByEmailIgnoreCase("JOHN.DOE@EXAMPLE.COM")).thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> borrowerService.registerBorrower(requestWithUppercaseEmail)
        );

        verify(borrowerRepository).existsByEmailIgnoreCase("JOHN.DOE@EXAMPLE.COM");
        verify(borrowerRepository, never()).save(any(Borrower.class));
    }

    @Test
    void getBorrowerById_Success() {
        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(testBorrower));

        BorrowerResponse result = borrowerService.getBorrowerById(1L);

        assertNotNull(result);
        assertEquals(testBorrower.getId(), result.getId());
        assertEquals(testBorrower.getName(), result.getName());
        assertEquals(testBorrower.getEmail(), result.getEmail());
        verify(borrowerRepository).findById(1L);
    }

    @Test
    void getBorrowerById_NotFound_ThrowsException() {
        when(borrowerRepository.findById(999L)).thenReturn(Optional.empty());

        BorrowerNotFoundException exception = assertThrows(
                BorrowerNotFoundException.class,
                () -> borrowerService.getBorrowerById(999L)
        );

        verify(borrowerRepository).findById(999L);
    }

    @Test
    void getAllBorrowers_Success() {
        Borrower secondBorrower = Borrower.builder()
                .id(2L)
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .createdAt(now)
                .updatedAt(now)
                .build();

        List<Borrower> borrowers = Arrays.asList(testBorrower, secondBorrower);
        when(borrowerRepository.findAll()).thenReturn(borrowers);

        List<BorrowerResponse> result = borrowerService.getAllBorrowers();

        assertEquals(2, result.size());
        assertEquals(testBorrower.getId(), result.get(0).getId());
        assertEquals(secondBorrower.getId(), result.get(1).getId());
        verify(borrowerRepository).findAll();
    }

    @Test
    void getAllBorrowers_EmptyList() {
        when(borrowerRepository.findAll()).thenReturn(Collections.emptyList());

        List<BorrowerResponse> result = borrowerService.getAllBorrowers();

        assertTrue(result.isEmpty());
        verify(borrowerRepository).findAll();
    }

    @Test
    void findBorrowerById_Success() {
        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(testBorrower));

        Borrower result = borrowerService.findBorrowerById(1L);

        assertEquals(testBorrower, result);
        verify(borrowerRepository).findById(1L);
    }

    @Test
    void findBorrowerById_NotFound_ThrowsException() {
        when(borrowerRepository.findById(999L)).thenReturn(Optional.empty());

        BorrowerNotFoundException exception = assertThrows(
                BorrowerNotFoundException.class,
                () -> borrowerService.findBorrowerById(999L)
        );

        verify(borrowerRepository).findById(999L);
    }

    @Test
    void updateBorrower_Success() {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("john.updated@example.com")
                .build();

        Borrower updatedBorrower = Borrower.builder()
                .id(1L)
                .name("John Updated")
                .email("john.updated@example.com")
                .createdAt(now)
                .updatedAt(now.plusMinutes(1))
                .build();

        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(testBorrower));
        when(borrowerRepository.existsByEmailIgnoreCase("john.updated@example.com")).thenReturn(false);
        when(borrowerRepository.save(any(Borrower.class))).thenReturn(updatedBorrower);

        BorrowerResponse result = borrowerService.updateBorrower(1L, updateRequest);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John Updated", result.getName());
        assertEquals("john.updated@example.com", result.getEmail());

        verify(borrowerRepository).findById(1L);
        verify(borrowerRepository).existsByEmailIgnoreCase("john.updated@example.com");
        verify(borrowerRepository).save(any(Borrower.class));
    }

    @Test
    void updateBorrower_SameEmail_Success() {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("john.doe@example.com") // Same email
                .build();

        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(testBorrower));
        when(borrowerRepository.save(any(Borrower.class))).thenReturn(testBorrower);

        BorrowerResponse result = borrowerService.updateBorrower(1L, updateRequest);

        assertNotNull(result);
        verify(borrowerRepository).findById(1L);
        verify(borrowerRepository, never()).existsByEmailIgnoreCase(anyString());
        verify(borrowerRepository).save(any(Borrower.class));
    }

    @Test
    void updateBorrower_BorrowerNotFound_ThrowsException() {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("john.updated@example.com")
                .build();

        when(borrowerRepository.findById(999L)).thenReturn(Optional.empty());

        BorrowerNotFoundException exception = assertThrows(
                BorrowerNotFoundException.class,
                () -> borrowerService.updateBorrower(999L, updateRequest)
        );

        verify(borrowerRepository).findById(999L);
        verify(borrowerRepository, never()).save(any(Borrower.class));
    }

    @Test
    void updateBorrower_DuplicateEmail_ThrowsException() {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("existing@example.com")
                .build();

        when(borrowerRepository.findById(1L)).thenReturn(Optional.of(testBorrower));
        when(borrowerRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

        DuplicateEmailException exception = assertThrows(
                DuplicateEmailException.class,
                () -> borrowerService.updateBorrower(1L, updateRequest)
        );

        verify(borrowerRepository).findById(1L);
        verify(borrowerRepository).existsByEmailIgnoreCase("existing@example.com");
        verify(borrowerRepository, never()).save(any(Borrower.class));
    }

    @Test
    void existsByEmail_True() {
        when(borrowerRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(true);

        boolean result = borrowerService.existsByEmail("john.doe@example.com");

        assertTrue(result);
        verify(borrowerRepository).existsByEmailIgnoreCase("john.doe@example.com");
    }

    @Test
    void existsByEmail_False() {
        when(borrowerRepository.existsByEmailIgnoreCase("nonexistent@example.com")).thenReturn(false);

        boolean result = borrowerService.existsByEmail("nonexistent@example.com");

        assertFalse(result);
        verify(borrowerRepository).existsByEmailIgnoreCase("nonexistent@example.com");
    }
}