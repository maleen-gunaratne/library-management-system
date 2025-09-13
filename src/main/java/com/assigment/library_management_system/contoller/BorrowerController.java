package com.assigment.library_management_system.contoller;

import com.assigment.library_management_system.dto.BorrowerResponse;
import com.assigment.library_management_system.dto.CreateBorrowerRequest;
import com.assigment.library_management_system.service.BorrowerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for borrower management operations.
 *
 * This controller provides endpoints for:
 * - Registering new borrowers
 * - Retrieving borrower information
 * - Updating borrower details
 * - Listing all borrowers
 */
@RestController
@RequestMapping("/api/v1/borrowers")
public class BorrowerController {

    private static final Logger logger = LoggerFactory.getLogger(BorrowerController.class);

    private final BorrowerService borrowerService;

    @Autowired
    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }

    /**
     * Registers a new borrower in the library system.
     *
     * @param request the borrower registration request
     * @return the created borrower information
     */
    @PostMapping
    public ResponseEntity<BorrowerResponse> registerBorrower(
            @Valid @RequestBody CreateBorrowerRequest request) {

        logger.info("Received borrower registration request for email: {}", request.getEmail());

        BorrowerResponse response = borrowerService.registerBorrower(request);

        logger.info("Successfully registered borrower with ID: {}", response.getId());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieves a borrower by their unique ID.
     *
     * @param borrowerId the borrower's ID
     * @return the borrower information
     */
    @GetMapping("/{borrowerId}")
    public ResponseEntity<BorrowerResponse> getBorrowerById(
            @PathVariable Long borrowerId) {

        logger.debug("Received request to get borrower with ID: {}", borrowerId);

        BorrowerResponse response = borrowerService.getBorrowerById(borrowerId);

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves all borrowers in the system.
     *
     * @return list of all borrowers
     */
    @GetMapping
    public ResponseEntity<List<BorrowerResponse>> getAllBorrowers() {

        logger.debug("Received request to get all borrowers");

        List<BorrowerResponse> responses = borrowerService.getAllBorrowers();

        logger.debug("Returning {} borrowers", responses.size());

        return ResponseEntity.ok(responses);
    }


    /**
     * Updates an existing borrower's information.
     *
     * @param borrowerId the borrower's ID
     * @param request the update request
     * @return the updated borrower information
     */
    @PutMapping("/{borrowerId}")

    public ResponseEntity<BorrowerResponse> updateBorrower(
            @PathVariable Long borrowerId,
            @Valid @RequestBody CreateBorrowerRequest request) {

        logger.info("Received request to update borrower with ID: {}", borrowerId);

        BorrowerResponse response = borrowerService.updateBorrower(borrowerId, request);

        logger.info("Successfully updated borrower with ID: {}", borrowerId);

        return ResponseEntity.ok(response);
    }

    /**
     * Checks if a borrower exists with the given email address.
     *
     * @param email the email address to check
     * @return true if borrower exists, false otherwise
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> checkBorrowerExists(
            @RequestParam String email) {

        logger.debug("Checking if borrower exists with email: {}", email);

        boolean exists = borrowerService.existsByEmail(email);

        return ResponseEntity.ok(exists);
    }
}
