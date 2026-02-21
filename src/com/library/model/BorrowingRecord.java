package com.library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents a book borrowing transaction
 *
 * Design Principles Applied:
 * - Encapsulation: Private fields with controlled access
 * - Single Responsibility: Only represents borrowing transaction data
 * - Composition: Contains references to Book and Patron via IDs
 *
 * @author Sanu-Kumar
 */
public class BorrowingRecord {
   private final String recordId; // Immutable unique identifier
   private final String patronId; // References Patron
   private final String bookIsbn; // References Book
   private final LocalDate checkoutDate;
   private final LocalDate dueDate;
   private LocalDate returnDate;
   private boolean isOverdue;
   private double fineAmount;

   /**
    * Constructor for creating a new borrowing record
    *
    * @param recordId Unique record identifier
    * @param patronId ID of the patron borrowing the book
    * @param bookIsbn ISBN of the book being borrowed
    * @param checkoutDate Date the book was checked out
    * @param dueDate Date the book is due to be returned
    */
   public BorrowingRecord(String recordId, String patronId, String bookIsbn,
                          LocalDate checkoutDate, LocalDate dueDate) {
      this.recordId = recordId;
      this.patronId = patronId;
      this.bookIsbn = bookIsbn;
      this.checkoutDate = checkoutDate;
      this.dueDate = dueDate;
      this.returnDate = null; // Not yet returned
      this.isOverdue = false;
      this.fineAmount = 0.0;
   }

   // Getters
   public String getRecordId() {
      return recordId;
   }

   public String getPatronId() {
      return patronId;
   }

   public String getBookIsbn() {
      return bookIsbn;
   }

   public LocalDate getCheckoutDate() {
      return checkoutDate;
   }

   public LocalDate getDueDate() {
      return dueDate;
   }

   public LocalDate getReturnDate() {
      return returnDate;
   }

   public boolean isOverdue() {
      return isOverdue;
   }

   public double getFineAmount() {
      return fineAmount;
   }

   // Setters
   public void setReturnDate(LocalDate returnDate) {
      this.returnDate = returnDate;
   }

   public void setOverdue(boolean overdue) {
      isOverdue = overdue;
   }

   public void setFineAmount(double fineAmount) {
      this.fineAmount = fineAmount;
   }

   /**
    * Checks if the book is currently borrowed (not yet returned)
    *
    * @return true if book hasn't been returned
    */
   public boolean isActive() {
      return returnDate == null;
   }

   /**
    * Calculates the number of days the book has been borrowed
    *
    * @return Number of days from checkout to now (if not returned) or to return date
    */
   public long getDaysBorrowed() {
      LocalDate endDate = returnDate != null ? returnDate : LocalDate.now();
      return ChronoUnit.DAYS.between(checkoutDate, endDate);
   }

   /**
    * Calculates the number of days overdue
    *
    * @return Number of days past due date (0 if not overdue)
    */
   public long getDaysOverdue() {
      if (returnDate == null) {
         // Book not yet returned
         long days = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
         return days > 0 ? days : 0;
      } else {
         // Book returned
         long days = ChronoUnit.DAYS.between(dueDate, returnDate);
         return days > 0 ? days : 0;
      }
   }

   /**
    * Checks if this borrowing record is overdue
    *
    * @return true if current date is past due date and book not returned
    */
   public boolean checkIfOverdue() {
      if (returnDate == null && LocalDate.now().isAfter(dueDate)) {
         this.isOverdue = true;
         return true;
      }
      return false;
   }

   /**
    * Calculates fine amount based on days overdue
    * Uses a rate of $1 per day overdue (can be configured)
    *
    * @param finePerDay Fine amount per day overdue
    * @return Calculated fine amount
    */
   public double calculateFine(double finePerDay) {
      long daysOverdue = getDaysOverdue();
      this.fineAmount = daysOverdue * finePerDay;
      return this.fineAmount;
   }

   /**
    * Marks the book as returned
    *
    * @param returnDate Date the book was returned
    */
   public void markAsReturned(LocalDate returnDate) {
      this.returnDate = returnDate;
      if (returnDate.isAfter(dueDate)) {
         this.isOverdue = true;
      }
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      BorrowingRecord that = (BorrowingRecord) o;
      return Objects.equals(recordId, that.recordId);
   }

   @Override
   public int hashCode() {
      return Objects.hash(recordId);
   }

   @Override
   public String toString() {
      return "BorrowingRecord{" +
              "recordId='" + recordId + '\'' +
              ", patronId='" + patronId + '\'' +
              ", bookIsbn='" + bookIsbn + '\'' +
              ", checkoutDate=" + checkoutDate +
              ", dueDate=" + dueDate +
              ", returnDate=" + returnDate +
              ", isOverdue=" + isOverdue +
              ", fineAmount=" + fineAmount +
              '}';
   }
}