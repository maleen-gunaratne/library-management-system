package com.assigment.library_management_system.service;

import com.assigment.library_management_system.dto.BorrowerResponse;
import com.assigment.library_management_system.dto.CreateBorrowerRequest;
import com.assigment.library_management_system.entity.Borrower;
import com.assigment.library_management_system.exception.customExceptions.BorrowerNotFoundException;
import com.assigment.library_management_system.exception.customExceptions.DuplicateEmailException;
import com.assigment.library_management_system.repository.BorrowerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BorrowerService {

    private static final Logger logger = LoggerFactory.getLogger(BorrowerService.class);

    private final BorrowerRepository borrowerRepository;

    @Autowired
    public BorrowerService(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    /**
     * Registers a new borrower in the system.
     *
     * @param request the borrower registration request
     * @return the created borrower response
     * @throws DuplicateEmailException if email already exists
     */
    public BorrowerResponse registerBorrower(CreateBorrowerRequest request) {
        logger.info("Attempting to register new borrower with email: {}", request.getEmail());

        // Check if email already exists (case-insensitive)
        if (borrowerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            logger.warn("Registration failed - email already exists: {}", request.getEmail());
            throw new DuplicateEmailException(request.getEmail());
        }

        // Create and save new borrower
        Borrower borrower = new Borrower(request.getName(), request.getEmail());
        Borrower savedBorrower = borrowerRepository.save(borrower);

        logger.info("Successfully registered new borrower with ID: {} and email: {}",
                savedBorrower.getId(), savedBorrower.getEmail());

        return mapToResponse(savedBorrower);
    }

    /**
     * Retrieves a borrower by their ID.
     *
     * @param borrowerId the borrower's ID
     * @return the borrower response
     * @throws BorrowerNotFoundException if borrower not found
     */
    @Transactional(readOnly = true)
    public BorrowerResponse getBorrowerById(Long borrowerId) {
        logger.debug("Retrieving borrower with ID: {}", borrowerId);

        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> {
                    logger.warn("Borrower not found with ID: {}", borrowerId);
                    return new BorrowerNotFoundException(borrowerId);
                });

        return mapToResponse(borrower);
    }


    /**
     * Retrieves all borrowers in the system.
     *
     * @return list of all borrower responses
     */
    @Transactional(readOnly = true)
    public List<BorrowerResponse> getAllBorrowers() {
        logger.debug("Retrieving all borrowers");

        List<Borrower> borrowers = borrowerRepository.findAll();
        logger.debug("Found {} borrowers", borrowers.size());

        return borrowers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a borrower entity by ID (internal use).
     *
     * @param borrowerId the borrower's ID
     * @return the borrower entity
     * @throws BorrowerNotFoundException if borrower not found
     */
    @Transactional(readOnly = true)
    public Borrower findBorrowerById(Long borrowerId) {
        return borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new BorrowerNotFoundException(borrowerId));
    }

    /**
     * Updates an existing borrower's information.
     *
     * @param borrowerId the borrower's ID
     * @param request the update request
     * @return the updated borrower response
     * @throws BorrowerNotFoundException if borrower not found
     * @throws DuplicateEmailException if new email already exists
     */
    public BorrowerResponse updateBorrower(Long borrowerId,
                                                       CreateBorrowerRequest request) {
        logger.info("Updating borrower with ID: {}", borrowerId);

        Borrower existingBorrower = findBorrowerById(borrowerId);

        // Check if new email is different and already exists
        if (!existingBorrower.getEmail().equalsIgnoreCase(request.getEmail()) &&
                borrowerRepository.existsByEmailIgnoreCase(request.getEmail())) {
            logger.warn("Update failed - email already exists: {}", request.getEmail());
            throw new DuplicateEmailException(request.getEmail());
        }

        // Update borrower information
        existingBorrower.setName(request.getName());
        existingBorrower.setEmail(request.getEmail());

        Borrower updatedBorrower = borrowerRepository.save(existingBorrower);

        logger.info("Successfully updated borrower with ID: {}", borrowerId);

        return mapToResponse(updatedBorrower);
    }

    /**
     * Checks if a borrower exists by email.
     *
     * @param email the email to check
     * @return true if borrower exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return borrowerRepository.existsByEmailIgnoreCase(email);
    }

    /**
     * Maps a Borrower entity to a BorrowerResponse DTO.
     *
     * @param borrower the borrower entity
     * @return the borrower response DTO
     */
    private BorrowerResponse mapToResponse(Borrower borrower) {
        return new BorrowerResponse(
                borrower.getId(),
                borrower.getName(),
                borrower.getEmail(),
                borrower.getCreatedAt(),
                borrower.getUpdatedAt()
        );
    }
}
