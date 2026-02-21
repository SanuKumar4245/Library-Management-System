package com.library.exception;

/**
 * Exception thrown when a requested patron cannot be found
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles patron not found scenarios only
 * - Specific Exception Type: Allows targeted com.library.exception handling
 * - Clear Communication: Indicates exactly what was not found
 *
 * This com.library.exception is thrown by repositories and services when attempting to
 * access a patron that doesn't exist in the system.
 *
 * @author Sanu-Kumar
 */
public class PatronNotFoundException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String patronId;

   /**
    * Constructs a new PatronNotFoundException with the specified message
    *
    * @param message Detailed error message
    */
   public PatronNotFoundException(String message) {
      super(message);
   }

   /**
    * Constructs a new PatronNotFoundException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public PatronNotFoundException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new PatronNotFoundException with patron ID information
    *
    * @param message Detailed error message
    * @param patronId ID of the patron that was not found
    */
   public PatronNotFoundException(String message, String patronId) {
      super(message);
      this.patronId = patronId;
   }

   /**
    * Gets the ID of the patron that was not found
    *
    * @return Patron ID, or null if not set
    */
   public String getPatronId() {
      return patronId;
   }

   /**
    * Sets the patron ID
    *
    * @param patronId ID of the patron
    */
   public void setPatronId(String patronId) {
      this.patronId = patronId;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (patronId != null) {
         sb.append(" [Patron ID: ").append(patronId).append("]");
      }

      return sb.toString();
   }
}