package com.library.exception;

/**
 * Exception thrown when a requested borrowing record cannot be found
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles borrowing record not found scenarios only
 * - Specific Exception Type: Allows targeted com.library.exception handling
 * - Clear Communication: Indicates exactly what was not found
 *
 * @author Sanu-Kumar
 */
public class BorrowingRecordNotFoundException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String recordId;

   /**
    * Constructs a new BorrowingRecordNotFoundException with the specified message
    *
    * @param message Detailed error message
    */
   public BorrowingRecordNotFoundException(String message) {
      super(message);
   }

   /**
    * Constructs a new BorrowingRecordNotFoundException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public BorrowingRecordNotFoundException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new BorrowingRecordNotFoundException with record ID
    *
    * @param message Detailed error message
    * @param recordId ID of the record that was not found
    */
   public BorrowingRecordNotFoundException(String message, String recordId) {
      super(message);
      this.recordId = recordId;
   }

   /**
    * Gets the ID of the record that was not found
    *
    * @return Record ID, or null if not set
    */
   public String getRecordId() {
      return recordId;
   }

   /**
    * Sets the record ID
    *
    * @param recordId ID of the borrowing record
    */
   public void setRecordId(String recordId) {
      this.recordId = recordId;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (recordId != null) {
         sb.append(" [Record ID: ").append(recordId).append("]");
      }

      return sb.toString();
   }
}