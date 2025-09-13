package com.assigment.library_management_system.controller;

import com.assigment.library_management_system.contoller.BorrowerController;
import com.assigment.library_management_system.dto.BorrowerResponse;
import com.assigment.library_management_system.dto.CreateBorrowerRequest;
import com.assigment.library_management_system.exception.customExceptions.BorrowerNotFoundException;
import com.assigment.library_management_system.exception.customExceptions.DuplicateEmailException;
import com.assigment.library_management_system.service.BorrowerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BorrowerController.class)
class BorrowerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BorrowerService borrowerService;

    @Autowired
    private ObjectMapper objectMapper;

    private BorrowerResponse borrowerResponse;
    private CreateBorrowerRequest createBorrowerRequest;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        
        borrowerResponse = new BorrowerResponse(
                1L,
                "John Doe",
                "john.doe@example.com",
                now,
                now
        );

        createBorrowerRequest = CreateBorrowerRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .build();
    }

    @Test
    void registerBorrower_Success() throws Exception {
        when(borrowerService.registerBorrower(any(CreateBorrowerRequest.class))).thenReturn(borrowerResponse);

        mockMvc.perform(post("/api/v1/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBorrowerRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    void registerBorrower_InvalidRequest_BadRequest() throws Exception {
        CreateBorrowerRequest invalidRequest = new CreateBorrowerRequest();
        // Missing required fields

        mockMvc.perform(post("/api/v1/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registerBorrower_DuplicateEmail_Conflict() throws Exception {
        when(borrowerService.registerBorrower(any(CreateBorrowerRequest.class)))
                .thenThrow(new DuplicateEmailException("john.doe@example.com"));

        mockMvc.perform(post("/api/v1/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBorrowerRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void getBorrowerById_Success() throws Exception {
        when(borrowerService.getBorrowerById(1L)).thenReturn(borrowerResponse);

        mockMvc.perform(get("/api/v1/borrowers/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    void getBorrowerById_NotFound() throws Exception {
        when(borrowerService.getBorrowerById(999L)).thenThrow(new BorrowerNotFoundException(999L));

        mockMvc.perform(get("/api/v1/borrowers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllBorrowers_Success() throws Exception {
        BorrowerResponse secondBorrower = new BorrowerResponse(
                2L, "Jane Smith", "jane.smith@example.com", now, now
        );
        List<BorrowerResponse> borrowers = Arrays.asList(borrowerResponse, secondBorrower);

        when(borrowerService.getAllBorrowers()).thenReturn(borrowers);

        mockMvc.perform(get("/api/v1/borrowers"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[1].id").value(2L));
    }

    @Test
    void getAllBorrowers_EmptyList() throws Exception {
        when(borrowerService.getAllBorrowers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/borrowers"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void updateBorrower_Success() throws Exception {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("john.updated@example.com")
                .build();

        BorrowerResponse updatedResponse = new BorrowerResponse(
                1L, "John Updated", "john.updated@example.com", now, now.plusMinutes(1)
        );

        when(borrowerService.updateBorrower(eq(1L), any(CreateBorrowerRequest.class)))
                .thenReturn(updatedResponse);

        mockMvc.perform(put("/api/v1/borrowers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.email").value("john.updated@example.com"));
    }

    @Test
    void updateBorrower_NotFound() throws Exception {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("john.updated@example.com")
                .build();

        when(borrowerService.updateBorrower(eq(999L), any(CreateBorrowerRequest.class)))
                .thenThrow(new BorrowerNotFoundException(999L));

        mockMvc.perform(put("/api/v1/borrowers/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBorrower_DuplicateEmail_Conflict() throws Exception {
        CreateBorrowerRequest updateRequest = CreateBorrowerRequest.builder()
                .name("John Updated")
                .email("existing@example.com")
                .build();

        when(borrowerService.updateBorrower(eq(1L), any(CreateBorrowerRequest.class)))
                .thenThrow(new DuplicateEmailException("existing@example.com"));

        mockMvc.perform(put("/api/v1/borrowers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void checkBorrowerExists_True() throws Exception {
        when(borrowerService.existsByEmail("john.doe@example.com")).thenReturn(true);

        mockMvc.perform(get("/api/v1/borrowers/exists")
                        .param("email", "john.doe@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("true"));
    }

    @Test
    void checkBorrowerExists_False() throws Exception {
        when(borrowerService.existsByEmail("nonexistent@example.com")).thenReturn(false);

        mockMvc.perform(get("/api/v1/borrowers/exists")
                        .param("email", "nonexistent@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("false"));
    }
}