package com.library.service;

import com.library.model.Patron;
import com.library.model.BorrowingRecord;
import com.library.repository.PatronRepository;
import com.library.repository.BorrowingRecordRepository;
import com.library.validator.PatronValidator;
import com.library.exception.PatronNotFoundException;
import com.library.exception.ValidationException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.util.List;

/**
 * Service for patron-related business logic
 * Handles patron registration, updates, and borrowing history
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles patron business logic
 * - Separation of Concerns: Business logic separated from data access
 * - Dependency Inversion: Depends on abstractions (repositories)
 *
 * @author Sanu-Kumar
 */
public class PatronService {

   private final PatronRepository patronRepository;
   private final BorrowingRecordRepository recordRepository;

   /**
    * Constructor with dependency injection
    *
    * @param patronRepository Repository for patron data access
    * @param recordRepository Repository for borrowing records
    */
   public PatronService(PatronRepository patronRepository,
                        BorrowingRecordRepository recordRepository) {
      if (patronRepository == null) {
         throw new IllegalArgumentException("PatronRepository cannot be null");
      }
      if (recordRepository == null) {
         throw new IllegalArgumentException("BorrowingRecordRepository cannot be null");
      }

      this.patronRepository = patronRepository;
      this.recordRepository = recordRepository;

      Logger.info("PatronService", "Service initialized");
   }

   /**
    * Registers a new patron
    *
    * @param patron Patron to register
    * @throws ValidationException if patron data is invalid
    */
   public void addPatron(Patron patron) {
      Logger.info("PatronService", "Adding patron: " +
              (patron != null ? patron.getPatronId() : "null"));

      // Validate patron
      PatronValidator.validate(patron);

      // Check if patron ID already exists
      if (patronRepository.exists(patron.getPatronId())) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.PATRON_ALREADY_EXISTS, patron.getPatronId())
         );
      }

      // Check if email already exists
      if (patronRepository.emailExists(patron.getEmail())) {
         throw new ValidationException(
                 "Email already registered: " + patron.getEmail()
         );
      }

      // Save patron
      patronRepository.save(patron);

      Logger.logOperation("PATRON_ADD",
              "Added patron: " + patron.getName() + " (ID: " + patron.getPatronId() + ")");
   }

   /**
    * Updates an existing patron
    *
    * @param patron Patron with updated information
    * @throws PatronNotFoundException if patron doesn't exist
    * @throws ValidationException if patron data is invalid
    */
   public void updatePatron(Patron patron) {
      Logger.info("PatronService", "Updating patron: " +
              (patron != null ? patron.getPatronId() : "null"));

      // Validate patron
      PatronValidator.validate(patron);

      // Check if patron exists
      if (!patronRepository.exists(patron.getPatronId())) {
         throw new PatronNotFoundException(
                 ErrorMessages.format(ErrorMessages.PATRON_NOT_FOUND, patron.getPatronId()),
                 patron.getPatronId()
         );
      }

      // Update patron
      patronRepository.update(patron);

      Logger.logOperation("PATRON_UPDATE",
              "Updated patron: " + patron.getName() + " (ID: " + patron.getPatronId() + ")");
   }

   /**
    * Gets a patron by ID
    *
    * @param patronId Patron ID
    * @return Patron object
    * @throws PatronNotFoundException if patron not found
    */
   public Patron getPatron(String patronId) {
      Logger.debug("PatronService", "Getting patron: " + patronId);

      PatronValidator.validatePatronId(patronId);
      return patronRepository.findById(patronId);
   }

   /**
    * Gets all patrons
    *
    * @return List of all patrons
    */
   public List<Patron> getAllPatrons() {
      Logger.debug("PatronService", "Getting all patrons");
      return patronRepository.findAll();
   }

   /**
    * Gets all active patrons
    *
    * @return List of active patrons
    */
   public List<Patron> getActivePatrons() {
      Logger.debug("PatronService", "Getting active patrons");
      return patronRepository.findAllActive();
   }

   /**
    * Gets borrowing history for a patron
    *
    * @param patronId Patron ID
    * @return List of borrowing records
    * @throws PatronNotFoundException if patron doesn't exist
    */
   public List<BorrowingRecord> getPatronBorrowingHistory(String patronId) {
      Logger.debug("PatronService", "Getting borrowing history for patron: " + patronId);

      // Verify patron exists
      patronRepository.findById(patronId);

      // Get borrowing records
      return recordRepository.findByPatronId(patronId);
   }

   /**
    * Gets active borrowing records for a patron
    *
    * @param patronId Patron ID
    * @return List of active borrowing records
    */
   public List<BorrowingRecord> getPatronActiveBorrowings(String patronId) {
      Logger.debug("PatronService",
              "Getting active borrowings for patron: " + patronId);

      // Verify patron exists
      patronRepository.findById(patronId);

      return recordRepository.findActiveByPatronId(patronId);
   }

   /**
    * Gets overdue records for a patron
    *
    * @param patronId Patron ID
    * @return List of overdue borrowing records
    */
   public List<BorrowingRecord> getPatronOverdueRecords(String patronId) {
      Logger.debug("PatronService",
              "Getting overdue records for patron: " + patronId);

      // Verify patron exists
      patronRepository.findById(patronId);

      return recordRepository.findOverdueByPatronId(patronId);
   }

   /**
    * Activates a patron account
    *
    * @param patronId Patron ID
    */
   public void activatePatron(String patronId) {
      Logger.info("PatronService", "Activating patron: " + patronId);

      Patron patron = patronRepository.findById(patronId);
      patron.setActive(true);
      patronRepository.update(patron);

      Logger.logOperation("PATRON_ACTIVATE", "Activated patron: " + patronId);
   }

   /**
    * Deactivates a patron account
    *
    * @param patronId Patron ID
    */
   public void deactivatePatron(String patronId) {
      Logger.info("PatronService", "Deactivating patron: " + patronId);

      Patron patron = patronRepository.findById(patronId);

      // Check if patron has active borrowings
      List<BorrowingRecord> activeRecords =
              recordRepository.findActiveByPatronId(patronId);

      if (!activeRecords.isEmpty()) {
         throw new ValidationException(
                 "Cannot deactivate patron with active borrowings. " +
                         "Patron has " + activeRecords.size() + " book(s) currently borrowed."
         );
      }

      patron.setActive(false);
      patronRepository.update(patron);

      Logger.logOperation("PATRON_DEACTIVATE", "Deactivated patron: " + patronId);
   }

   /**
    * Searches for patrons by name
    *
    * @param name Name or partial name
    * @return List of matching patrons
    */
   public List<Patron> searchPatronsByName(String name) {
      Logger.debug("PatronService", "Searching patrons by name: " + name);

      if (name == null || name.trim().isEmpty()) {
         throw new IllegalArgumentException("Name cannot be null or empty");
      }

      return patronRepository.findByName(name);
   }

   /**
    * Gets total patron count
    *
    * @return Total patron count
    */
   public long getTotalPatronCount() {
      return patronRepository.count();
   }

   /**
    * Gets active patron count
    *
    * @return Active patron count
    */
   public long getActivePatronCount() {
      return patronRepository.countActive();
   }

   /**
    * Checks if a patron exists
    *
    * @param patronId Patron ID
    * @return true if patron exists
    */
   public boolean patronExists(String patronId) {
      return patronRepository.exists(patronId);
   }

   /**
    * Checks if patron can borrow more books
    *
    * @param patronId Patron ID
    * @return true if patron can borrow more
    */
   public boolean canPatronBorrow(String patronId) {
      Patron patron = patronRepository.findById(patronId);
      return patron.canBorrowMoreBooks();
   }
}