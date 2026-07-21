package com.library.repository;

import com.library.model.Patron;
import com.library.exception.PatronNotFoundException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for Patron entity - handles all data access operations for patrons
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles patron data access
 * - Repository Pattern: Abstracts data storage implementation
 * - Separation of Concerns: Data access separated from business logic
 * - Thread-Safe: Uses ConcurrentHashMap for concurrent access
 *
 * @author Sanu-Kumar
 */
public class PatronRepository {

   // In-memory storage: PatronId -> Patron
   private final Map<String, Patron> patrons;

   /**
    * Constructor - initializes the com.library.repository
    */
   public PatronRepository() {
      this.patrons = new ConcurrentHashMap<>();
      Logger.info("PatronRepository", "Repository initialized");
   }

   /**
    * Saves a patron to the com.library.repository
    *
    * @param patron Patron to save
    * @throws IllegalArgumentException if patron is null
    */
   public void save(Patron patron) {
      if (patron == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "patron")
         );
      }

      if (patron.getPatronId() == null || patron.getPatronId().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.PATRON_ID_REQUIRED);
      }

      patrons.put(patron.getPatronId(), patron);
      Logger.info("PatronRepository", "Patron saved: " + patron.getPatronId());
   }

   /**
    * Finds a patron by ID
    *
    * @param patronId Patron ID to com.library.search for
    * @return Patron object
    * @throws PatronNotFoundException if patron not found
    */
   public Patron findById(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.PATRON_ID_REQUIRED);
      }

      Patron patron = patrons.get(patronId);
      if (patron == null) {
         Logger.warning("PatronRepository", "Patron not found: " + patronId);
         throw new PatronNotFoundException(
                 ErrorMessages.format(ErrorMessages.PATRON_NOT_FOUND, patronId),
                 patronId
         );
      }

      return patron;
   }

   /**
    * Finds a patron by ID, returns Optional
    *
    * @param patronId Patron ID to com.library.search for
    * @return Optional containing patron if found
    */
   public Optional<Patron> findByIdOptional(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return Optional.empty();
      }
      return Optional.ofNullable(patrons.get(patronId));
   }

   /**
    * Finds all patrons in the com.library.repository
    *
    * @return List of all patrons
    */
   public List<Patron> findAll() {
      return new ArrayList<>(patrons.values());
   }

   /**
    * Finds patrons by name (partial match, case-insensitive)
    *
    * @param name Name or partial name to com.library.search
    * @return List of matching patrons
    */
   public List<Patron> findByName(String name) {
      if (name == null || name.trim().isEmpty()) {
         return new ArrayList<>();
      }

      String searchTerm = name.trim().toLowerCase();
      return patrons.values().stream()
              .filter(patron -> patron.getName().toLowerCase().contains(searchTerm))
              .collect(Collectors.toList());
   }

   /**
    * Finds a patron by email (exact match, case-insensitive)
    *
    * @param email Email to com.library.search
    * @return Optional containing patron if found
    */
   public Optional<Patron> findByEmail(String email) {
      if (email == null || email.trim().isEmpty()) {
         return Optional.empty();
      }

      String searchEmail = email.trim().toLowerCase();
      return patrons.values().stream()
              .filter(patron -> patron.getEmail().toLowerCase().equals(searchEmail))
              .findFirst();
   }

   /**
    * Finds a patron by phone number
    *
    * @param phone Phone number to com.library.search
    * @return Optional containing patron if found
    */
   public Optional<Patron> findByPhone(String phone) {
      if (phone == null || phone.trim().isEmpty()) {
         return Optional.empty();
      }

      String searchPhone = phone.replaceAll("[^0-9]", "");
      return patrons.values().stream()
              .filter(patron -> {
                 String patronPhone = patron.getPhone().replaceAll("[^0-9]", "");
                 return patronPhone.equals(searchPhone);
              })
              .findFirst();
   }

   /**
    * Finds all active patrons
    *
    * @return List of active patrons
    */
   public List<Patron> findAllActive() {
      return patrons.values().stream()
              .filter(Patron::isActive)
              .collect(Collectors.toList());
   }

   /**
    * Finds all inactive patrons
    *
    * @return List of inactive patrons
    */
   public List<Patron> findAllInactive() {
      return patrons.values().stream()
              .filter(patron -> !patron.isActive())
              .collect(Collectors.toList());
   }

   /**
    * Finds patrons who have borrowed books currently
    *
    * @return List of patrons with active borrowings
    */
   public List<Patron> findPatronsWithActiveBorrowings() {
      return patrons.values().stream()
              .filter(patron -> patron.getCurrentBorrowedBooksCount() > 0)
              .collect(Collectors.toList());
   }

   /**
    * Finds patrons who have reached their borrowing limit
    *
    * @return List of patrons at max capacity
    */
   public List<Patron> findPatronsAtMaxCapacity() {
      return patrons.values().stream()
              .filter(patron -> !patron.canBorrowMoreBooks())
              .collect(Collectors.toList());
   }

   /**
    * Updates an existing patron
    *
    * @param patron Patron with updated information
    * @throws PatronNotFoundException if patron doesn't exist
    */
   public void update(Patron patron) {
      if (patron == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "patron")
         );
      }

      if (!exists(patron.getPatronId())) {
         throw new PatronNotFoundException(
                 ErrorMessages.format(ErrorMessages.PATRON_NOT_FOUND, patron.getPatronId()),
                 patron.getPatronId()
         );
      }

      patrons.put(patron.getPatronId(), patron);
      Logger.info("PatronRepository", "Patron updated: " + patron.getPatronId());
   }

   /**
    * Deletes a patron by ID
    *
    * @param patronId ID of patron to delete
    * @throws PatronNotFoundException if patron doesn't exist
    */
   public void delete(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.PATRON_ID_REQUIRED);
      }

      if (!exists(patronId)) {
         throw new PatronNotFoundException(
                 ErrorMessages.format(ErrorMessages.PATRON_NOT_FOUND, patronId),
                 patronId
         );
      }

      patrons.remove(patronId);
      Logger.info("PatronRepository", "Patron deleted: " + patronId);
   }

   /**
    * Deletes a patron object
    *
    * @param patron Patron to delete
    */
   public void delete(Patron patron) {
      if (patron == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "patron")
         );
      }
      delete(patron.getPatronId());
   }

   /**
    * Checks if a patron exists by ID
    *
    * @param patronId Patron ID to check
    * @return true if patron exists
    */
   public boolean exists(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return false;
      }
      return patrons.containsKey(patronId);
   }

   /**
    * Checks if an email is already registered
    *
    * @param email Email to check
    * @return true if email exists
    */
   public boolean emailExists(String email) {
      return findByEmail(email).isPresent();
   }

   /**
    * Checks if a phone number is already registered
    *
    * @param phone Phone to check
    * @return true if phone exists
    */
   public boolean phoneExists(String phone) {
      return findByPhone(phone).isPresent();
   }

   /**
    * Counts total number of patrons
    *
    * @return Total patron count
    */
   public long count() {
      return patrons.size();
   }

   /**
    * Counts active patrons
    *
    * @return Active patron count
    */
   public long countActive() {
      return patrons.values().stream()
              .filter(Patron::isActive)
              .count();
   }

   /**
    * Counts inactive patrons
    *
    * @return Inactive patron count
    */
   public long countInactive() {
      return patrons.values().stream()
              .filter(patron -> !patron.isActive())
              .count();
   }

   /**
    * Deletes all patrons (use with caution!)
    */
   public void deleteAll() {
      patrons.clear();
      Logger.warning("PatronRepository", "All patrons deleted from com.library.repository");
   }

   /**
    * Checks if com.library.repository is empty
    *
    * @return true if no patrons in com.library.repository
    */
   public boolean isEmpty() {
      return patrons.isEmpty();
   }
}