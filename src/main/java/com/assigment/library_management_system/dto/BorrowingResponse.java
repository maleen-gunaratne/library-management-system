package com.assigment.library_management_system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowingResponse {

    private Long borrowingRecordId;
    private Long borrowerId;
    private String borrowerName;
    private Long bookId;
    private String bookTitle;
    private String bookAuthor;
    private LocalDateTime borrowedAt;
    private LocalDateTime returnedAt;
    private String status; // "ACTIVE" or "RETURNED"
}
