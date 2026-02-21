package com.library.exception;

/**
 * Exception thrown when an invalid or illegal operation is attempted
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles invalid business operations
 * - Business Rule Enforcement: Prevents operations that violate business logic
 * - Clear Communication: Explains why the operation is invalid
 *
 * Examples:
 * - Returning a book that hasn't been checked out
 * - Renewing a book that has reached maximum renewals
 * - Cancelling a reservation that's already fulfilled
 * - Transferring a book to the same branch
 *
 * @author Sanu-Kumar
 */
public class InvalidOperationException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String operation;
   private String reason;

   /**
    * Constructs a new InvalidOperationException with the specified message
    *
    * @param message Detailed error message
    */
   public InvalidOperationException(String message) {
      super(message);
   }

   /**
    * Constructs a new InvalidOperationException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public InvalidOperationException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new InvalidOperationException with operation details
    *
    * @param message Detailed error message
    * @param operation The operation that was attempted
    * @param reason The reason why it's invalid
    */
   public InvalidOperationException(String message, String operation, String reason) {
      super(message);
      this.operation = operation;
      this.reason = reason;
   }

   /**
    * Gets the operation that was attempted
    *
    * @return Operation name, or null if not set
    */
   public String getOperation() {
      return operation;
   }

   /**
    * Gets the reason why the operation is invalid
    *
    * @return Reason, or null if not set
    */
   public String getReason() {
      return reason;
   }

   /**
    * Sets the operation
    *
    * @param operation Name of the operation
    */
   public void setOperation(String operation) {
      this.operation = operation;
   }

   /**
    * Sets the reason
    *
    * @param reason Reason for invalidity
    */
   public void setReason(String reason) {
      this.reason = reason;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (operation != null) {
         sb.append(" [Operation: ").append(operation);

         if (reason != null) {
            sb.append(", Reason: ").append(reason);
         }

         sb.append("]");
      }

      return sb.toString();
   }
}