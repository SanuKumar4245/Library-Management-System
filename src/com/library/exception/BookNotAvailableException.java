package com.library.exception;

/**
 * Exception thrown when attempting to checkout a book that is not available
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles book availability issues only
 * - Specific Exception Type: Distinguishes between "not found" and "not available"
 * - Business Rule Enforcement: Prevents invalid checkout operations
 *
 * This com.library.exception is thrown when a book exists in the system but cannot be
 * borrowed because it's already checked out, reserved, damaged, or in processing.
 *
 * @author Sanu-Kumar
 */
public class BookNotAvailableException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String isbn;
   private String currentStatus;
   private String currentBorrowerId;

   /**
    * Constructs a new BookNotAvailableException with the specified message
    *
    * @param message Detailed error message
    */
   public BookNotAvailableException(String message) {
      super(message);
   }

   /**
    * Constructs a new BookNotAvailableException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public BookNotAvailableException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new BookNotAvailableException with detailed information
    *
    * @param message Detailed error message
    * @param isbn ISBN of the unavailable book
    * @param currentStatus Current status of the book
    */
   public BookNotAvailableException(String message, String isbn, String currentStatus) {
      super(message);
      this.isbn = isbn;
      this.currentStatus = currentStatus;
   }

   /**
    * Constructs a new BookNotAvailableException with full details
    *
    * @param message Detailed error message
    * @param isbn ISBN of the unavailable book
    * @param currentStatus Current status of the book
    * @param currentBorrowerId ID of patron who currently has the book
    */
   public BookNotAvailableException(String message, String isbn,
                                    String currentStatus, String currentBorrowerId) {
      super(message);
      this.isbn = isbn;
      this.currentStatus = currentStatus;
      this.currentBorrowerId = currentBorrowerId;
   }

   /**
    * Gets the ISBN of the book
    *
    * @return ISBN, or null if not set
    */
   public String getIsbn() {
      return isbn;
   }

   /**
    * Gets the current status of the book
    *
    * @return Current status, or null if not set
    */
   public String getCurrentStatus() {
      return currentStatus;
   }

   /**
    * Gets the ID of the patron who currently has the book
    *
    * @return Borrower ID, or null if not set
    */
   public String getCurrentBorrowerId() {
      return currentBorrowerId;
   }

   /**
    * Sets the ISBN
    *
    * @param isbn ISBN of the book
    */
   public void setIsbn(String isbn) {
      this.isbn = isbn;
   }

   /**
    * Sets the current status
    *
    * @param currentStatus Current status of the book
    */
   public void setCurrentStatus(String currentStatus) {
      this.currentStatus = currentStatus;
   }

   /**
    * Sets the current borrower ID
    *
    * @param currentBorrowerId ID of current borrower
    */
   public void setCurrentBorrowerId(String currentBorrowerId) {
      this.currentBorrowerId = currentBorrowerId;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (isbn != null) {
         sb.append(" [ISBN: ").append(isbn);

         if (currentStatus != null) {
            sb.append(", Status: ").append(currentStatus);
         }

         if (currentBorrowerId != null) {
            sb.append(", Current Borrower: ").append(currentBorrowerId);
         }

         sb.append("]");
      }

      return sb.toString();
   }
}