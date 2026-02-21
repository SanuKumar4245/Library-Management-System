package com.library.repository;

import com.library.model.BorrowingRecord;
import com.library.exception.BorrowingRecordNotFoundException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for BorrowingRecord entity
 * Handles all data access operations for borrowing records
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles borrowing record data access
 * - Repository Pattern: Abstracts data storage implementation
 * - Thread-Safe: Uses ConcurrentHashMap
 *
 * @author Sanu-Kumar
 */
public class BorrowingRecordRepository {

   // In-memory storage: RecordId -> BorrowingRecord
   private final Map<String, BorrowingRecord> records;

   /**
    * Constructor - initializes the com.library.repository
    */
   public BorrowingRecordRepository() {
      this.records = new ConcurrentHashMap<>();
      Logger.info("BorrowingRecordRepository", "Repository initialized");
   }

   /**
    * Saves a borrowing record
    *
    * @param record Borrowing record to save
    */
   public void save(BorrowingRecord record) {
      if (record == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "record")
         );
      }

      if (record.getRecordId() == null || record.getRecordId().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RECORD_ID_REQUIRED);
      }

      records.put(record.getRecordId(), record);
      Logger.info("BorrowingRecordRepository", "Record saved: " + record.getRecordId());
   }

   /**
    * Finds a borrowing record by ID
    *
    * @param recordId Record ID
    * @return BorrowingRecord object
    * @throws BorrowingRecordNotFoundException if not found
    */
   public BorrowingRecord findById(String recordId) {
      if (recordId == null || recordId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RECORD_ID_REQUIRED);
      }

      BorrowingRecord record = records.get(recordId);
      if (record == null) {
         throw new BorrowingRecordNotFoundException(
                 ErrorMessages.format(ErrorMessages.RECORD_NOT_FOUND, recordId),
                 recordId
         );
      }

      return record;
   }

   /**
    * Finds a record by ID, returns Optional
    *
    * @param recordId Record ID
    * @return Optional containing record if found
    */
   public Optional<BorrowingRecord> findByIdOptional(String recordId) {
      if (recordId == null || recordId.trim().isEmpty()) {
         return Optional.empty();
      }
      return Optional.ofNullable(records.get(recordId));
   }

   /**
    * Finds all borrowing records
    *
    * @return List of all records
    */
   public List<BorrowingRecord> findAll() {
      return new ArrayList<>(records.values());
   }

   /**
    * Finds all records for a specific patron
    *
    * @param patronId Patron ID
    * @return List of borrowing records
    */
   public List<BorrowingRecord> findByPatronId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return records.values().stream()
              .filter(record -> patronId.equals(record.getPatronId()))
              .sorted(Comparator.comparing(BorrowingRecord::getCheckoutDate).reversed())
              .collect(Collectors.toList());
   }

   /**
    * Finds all records for a specific book
    *
    * @param bookIsbn Book ISBN
    * @return List of borrowing records
    */
   public List<BorrowingRecord> findByBookIsbn(String bookIsbn) {
      if (bookIsbn == null || bookIsbn.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return records.values().stream()
              .filter(record -> bookIsbn.equals(record.getBookIsbn()))
              .sorted(Comparator.comparing(BorrowingRecord::getCheckoutDate).reversed())
              .collect(Collectors.toList());
   }

   /**
    * Finds all active (not returned) borrowing records
    *
    * @return List of active records
    */
   public List<BorrowingRecord> findAllActive() {
      return records.values().stream()
              .filter(BorrowingRecord::isActive)
              .collect(Collectors.toList());
   }

   /**
    * Finds active borrowing records for a patron
    *
    * @param patronId Patron ID
    * @return List of active records
    */
   public List<BorrowingRecord> findActiveByPatronId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return records.values().stream()
              .filter(record -> patronId.equals(record.getPatronId()))
              .filter(BorrowingRecord::isActive)
              .collect(Collectors.toList());
   }

   /**
    * Finds the active borrowing record for a specific book
    *
    * @param bookIsbn Book ISBN
    * @return Optional containing active record if exists
    */
   public Optional<BorrowingRecord> findActiveByBookIsbn(String bookIsbn) {
      if (bookIsbn == null || bookIsbn.trim().isEmpty()) {
         return Optional.empty();
      }

      return records.values().stream()
              .filter(record -> bookIsbn.equals(record.getBookIsbn()))
              .filter(BorrowingRecord::isActive)
              .findFirst();
   }

   /**
    * Finds all overdue records
    *
    * @return List of overdue records
    */
   public List<BorrowingRecord> findAllOverdue() {
      LocalDate today = LocalDate.now();
      return records.values().stream()
              .filter(BorrowingRecord::isActive)
              .filter(record -> today.isAfter(record.getDueDate()))
              .collect(Collectors.toList());
   }

   /**
    * Finds overdue records for a specific patron
    *
    * @param patronId Patron ID
    * @return List of overdue records
    */
   public List<BorrowingRecord> findOverdueByPatronId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      LocalDate today = LocalDate.now();
      return records.values().stream()
              .filter(record -> patronId.equals(record.getPatronId()))
              .filter(BorrowingRecord::isActive)
              .filter(record -> today.isAfter(record.getDueDate()))
              .collect(Collectors.toList());
   }

   /**
    * Finds records due within specified days
    *
    * @param days Number of days
    * @return List of records due soon
    */
   public List<BorrowingRecord> findDueWithinDays(int days) {
      LocalDate targetDate = LocalDate.now().plusDays(days);
      return records.values().stream()
              .filter(BorrowingRecord::isActive)
              .filter(record -> !record.getDueDate().isAfter(targetDate))
              .collect(Collectors.toList());
   }

   /**
    * Finds records checked out on a specific date
    *
    * @param date Checkout date
    * @return List of records
    */
   public List<BorrowingRecord> findByCheckoutDate(LocalDate date) {
      if (date == null) {
         return new ArrayList<>();
      }

      return records.values().stream()
              .filter(record -> date.equals(record.getCheckoutDate()))
              .collect(Collectors.toList());
   }

   /**
    * Finds records returned on a specific date
    *
    * @param date Return date
    * @return List of records
    */
   public List<BorrowingRecord> findByReturnDate(LocalDate date) {
      if (date == null) {
         return new ArrayList<>();
      }

      return records.values().stream()
              .filter(record -> date.equals(record.getReturnDate()))
              .collect(Collectors.toList());
   }

   /**
    * Updates a borrowing record
    *
    * @param record Record with updated information
    */
   public void update(BorrowingRecord record) {
      if (record == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "record")
         );
      }

      if (!exists(record.getRecordId())) {
         throw new BorrowingRecordNotFoundException(
                 ErrorMessages.format(ErrorMessages.RECORD_NOT_FOUND, record.getRecordId()),
                 record.getRecordId()
         );
      }

      records.put(record.getRecordId(), record);
      Logger.info("BorrowingRecordRepository", "Record updated: " + record.getRecordId());
   }

   /**
    * Deletes a borrowing record
    *
    * @param recordId Record ID
    */
   public void delete(String recordId) {
      if (recordId == null || recordId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RECORD_ID_REQUIRED);
      }

      if (!exists(recordId)) {
         throw new BorrowingRecordNotFoundException(
                 ErrorMessages.format(ErrorMessages.RECORD_NOT_FOUND, recordId),
                 recordId
         );
      }

      records.remove(recordId);
      Logger.info("BorrowingRecordRepository", "Record deleted: " + recordId);
   }

   /**
    * Checks if a record exists
    *
    * @param recordId Record ID
    * @return true if exists
    */
   public boolean exists(String recordId) {
      if (recordId == null || recordId.trim().isEmpty()) {
         return false;
      }
      return records.containsKey(recordId);
   }

   /**
    * Counts total records
    *
    * @return Total count
    */
   public long count() {
      return records.size();
   }

   /**
    * Counts active records
    *
    * @return Active record count
    */
   public long countActive() {
      return records.values().stream()
              .filter(BorrowingRecord::isActive)
              .count();
   }

   /**
    * Counts overdue records
    *
    * @return Overdue record count
    */
   public long countOverdue() {
      LocalDate today = LocalDate.now();
      return records.values().stream()
              .filter(BorrowingRecord::isActive)
              .filter(record -> today.isAfter(record.getDueDate()))
              .count();
   }

   /**
    * Deletes all records
    */
   public void deleteAll() {
      records.clear();
      Logger.warning("BorrowingRecordRepository", "All records deleted");
   }

   /**
    * Checks if com.library.repository is empty
    *
    * @return true if empty
    */
   public boolean isEmpty() {
      return records.isEmpty();
   }
}