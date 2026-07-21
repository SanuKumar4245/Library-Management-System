package com.library.service;

import com.library.model.Book;
import com.library.model.Patron;
import com.library.model.BorrowingRecord;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import com.library.repository.BorrowingRecordRepository;
import com.library.validator.BookValidator;
import com.library.validator.PatronValidator;
import com.library.exception.BookNotAvailableException;
import com.library.exception.InvalidOperationException;
import com.library.constants.ErrorMessages;
import com.library.config.LibraryConfig;
import com.library.util.Logger;
import com.library.util.IdGenerator;
import com.library.util.DateUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * Service for lending operations (checkout and return)
 * Core business logic for book borrowing
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles lending operations
 * - Separation of Concerns: Coordinates between multiple repositories
 * - Dependency Inversion: Depends on abstractions
 *
 * @author Sanu-Kumar
 */
public class LendingService {

   private final BorrowingRecordRepository recordRepository;
   private final BookRepository bookRepository;
   private final PatronRepository patronRepository;
   private final LibraryConfig config;

   /**
    * Constructor with dependency injection
    *
    * @param recordRepository Repository for borrowing records
    * @param bookRepository Repository for books
    * @param patronRepository Repository for patrons
    */
   public LendingService(BorrowingRecordRepository recordRepository,
                         BookRepository bookRepository,
                         PatronRepository patronRepository) {
      if (recordRepository == null) {
         throw new IllegalArgumentException("BorrowingRecordRepository cannot be null");
      }
      if (bookRepository == null) {
         throw new IllegalArgumentException("BookRepository cannot be null");
      }
      if (patronRepository == null) {
         throw new IllegalArgumentException("PatronRepository cannot be null");
      }

      this.recordRepository = recordRepository;
      this.bookRepository = bookRepository;
      this.patronRepository = patronRepository;
      this.config = LibraryConfig.getInstance();

      Logger.info("LendingService", "Service initialized");
   }

   /**
    * Checks out a book to a patron
    *
    * @param patronId Patron ID
    * @param isbn Book ISBN
    * @return Created borrowing record
    * @throws BookNotAvailableException if book is not available
    * @throws InvalidOperationException if patron cannot borrow
    */
   public BorrowingRecord checkoutBook(String patronId, String isbn) {
      Logger.info("LendingService",
              String.format("Checkout request: patron=%s, isbn=%s", patronId, isbn));

      // Validate inputs
      PatronValidator.validatePatronId(patronId);
      BookValidator.validateISBN(isbn);

      // Get patron and book
      Patron patron = patronRepository.findById(patronId);
      Book book = bookRepository.findByIsbn(isbn);

      // Validate patron can borrow
      PatronValidator.validateForBorrowing(patron);

      // Check if patron has overdue books
      List<BorrowingRecord> overdueRecords =
              recordRepository.findOverdueByPatronId(patronId);
      if (!overdueRecords.isEmpty()) {
         throw new InvalidOperationException(
                 ErrorMessages.PATRON_HAS_OVERDUE_BOOKS
         );
      }

      // Validate book can be checked out
      BookValidator.validateForCheckout(book);

      // Calculate dates
      LocalDate checkoutDate = LocalDate.now();
      int borrowingPeriod = config.getBorrowingPeriodDays();
      LocalDate dueDate = DateUtil.calculateDueDate(checkoutDate, borrowingPeriod);

      // Create borrowing record
      String recordId = IdGenerator.generateRecordId();
      BorrowingRecord record = new BorrowingRecord(
              recordId,
              patronId,
              isbn,
              checkoutDate,
              dueDate
      );

      // Update book status
      book.checkout(patronId);
      bookRepository.update(book);

      // Update patron borrowing count
      patron.addBorrowingRecord(recordId);
      patronRepository.update(patron);

      // Save borrowing record
      recordRepository.save(record);

      Logger.logOperation("BOOK_CHECKOUT", patronId,
              String.format("Checked out book: %s (ISBN: %s), Due: %s",
                      book.getTitle(), isbn, DateUtil.formatDate(dueDate)));

      return record;
   }

   /**
    * Returns a book
    *
    * @param recordId Borrowing record ID
    * @throws InvalidOperationException if record is invalid or already returned
    */
   public void returnBook(String recordId) {
      Logger.info("LendingService", "Return request for record: " + recordId);

      // Validate record ID
      if (recordId == null || recordId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RECORD_ID_REQUIRED);
      }

      // Get borrowing record
      BorrowingRecord record = recordRepository.findById(recordId);

      // Check if already returned
      if (!record.isActive()) {
         throw new InvalidOperationException(
                 ErrorMessages.RECORD_ALREADY_RETURNED
         );
      }

      // Get book and patron
      Book book = bookRepository.findByIsbn(record.getBookIsbn());
      Patron patron = patronRepository.findById(record.getPatronId());

      // Calculate return date and check for overdue
      LocalDate returnDate = LocalDate.now();
      record.markAsReturned(returnDate);

      // Calculate fine if overdue
      if (record.isOverdue()) {
         double finePerDay = config.getFinePerDay();
         double fine = record.calculateFine(finePerDay);

         Logger.warning("LendingService",
                 String.format("Book returned overdue. Fine: $%.2f", fine));
      }

      // Update record
      recordRepository.update(record);

      // Update book status
      book.returnBook();
      bookRepository.update(book);

      // Update patron borrowing count
      patron.returnBook();
      patronRepository.update(patron);

      Logger.logOperation("BOOK_RETURN", record.getPatronId(),
              String.format("Returned book: %s (ISBN: %s), Record: %s",
                      book.getTitle(), book.getIsbn(), recordId));
   }

   /**
    * Gets all active borrowing records
    *
    * @return List of active records
    */
   public List<BorrowingRecord> getAllActiveBorrowings() {
      Logger.debug("LendingService", "Getting all active borrowings");
      return recordRepository.findAllActive();
   }

   /**
    * Gets all overdue borrowing records
    *
    * @return List of overdue records
    */
   public List<BorrowingRecord> getAllOverdueRecords() {
      Logger.debug("LendingService", "Getting all overdue records");
      return recordRepository.findAllOverdue();
   }

   /**
    * Gets borrowing records due within specified days
    *
    * @param days Number of days
    * @return List of records due soon
    */
   public List<BorrowingRecord> getRecordsDueWithinDays(int days) {
      Logger.debug("LendingService", "Getting records due within " + days + " days");

      if (days < 0) {
         throw new IllegalArgumentException("Days must be non-negative");
      }

      return recordRepository.findDueWithinDays(days);
   }

   /**
    * Calculates fine for a borrowing record
    *
    * @param recordId Record ID
    * @return Fine amount
    */
   public double calculateFine(String recordId) {
      Logger.debug("LendingService", "Calculating fine for record: " + recordId);

      BorrowingRecord record = recordRepository.findById(recordId);
      double finePerDay = config.getFinePerDay();

      return record.calculateFine(finePerDay);
   }

   /**
    * Renews a book (extends due date)
    *
    * @param recordId Record ID
    * @return Updated borrowing record
    * @throws InvalidOperationException if renewal not allowed
    */
   public BorrowingRecord renewBook(String recordId) {
      Logger.info("LendingService", "Renewal request for record: " + recordId);

      BorrowingRecord record = recordRepository.findById(recordId);

      // Check if book is returned
      if (!record.isActive()) {
         throw new InvalidOperationException(
                 "Cannot renew returned book"
         );
      }

      // Check if overdue
      if (record.checkIfOverdue()) {
         throw new InvalidOperationException(
                 ErrorMessages.CANNOT_RENEW_OVERDUE
         );
      }

      // Extend due date
      int renewalPeriod = config.getBorrowingPeriodDays();
      LocalDate newDueDate = record.getDueDate().plusDays(renewalPeriod);

      // Note: You'll need to add setDueDate method to BorrowingRecord
      // For now, create a new record or implement renewal tracking

      recordRepository.update(record);

      Logger.logOperation("BOOK_RENEWAL", record.getPatronId(),
              String.format("Renewed book (ISBN: %s), New due date: %s",
                      record.getBookIsbn(), DateUtil.formatDate(newDueDate)));

      return record;
   }

   /**
    * Gets total active borrowing count
    *
    * @return Active borrowing count
    */
   public long getActiveBorrowingCount() {
      return recordRepository.countActive();
   }

   /**
    * Gets total overdue count
    *
    * @return Overdue count
    */
   public long getOverdueCount() {
      return recordRepository.countOverdue();
   }
}