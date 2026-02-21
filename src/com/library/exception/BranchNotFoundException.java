package com.library.exception;


/**
 * Exception thrown when a requested library branch cannot be found
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles branch not found scenarios only
 * - Specific Exception Type: Allows targeted com.library.exception handling
 * - Clear Communication: Indicates exactly what was not found
 *
 * Optional Extension: Multi-branch Support
 *
 * @author Sanu-Kumar
 */
public class BranchNotFoundException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String branchId;

   /**
    * Constructs a new BranchNotFoundException with the specified message
    *
    * @param message Detailed error message
    */
   public BranchNotFoundException(String message) {
      super(message);
   }

   /**
    * Constructs a new BranchNotFoundException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public BranchNotFoundException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new BranchNotFoundException with branch ID
    *
    * @param message Detailed error message
    * @param branchId ID of the branch that was not found
    */
   public BranchNotFoundException(String message, String branchId) {
      super(message);
      this.branchId = branchId;
   }

   /**
    * Gets the ID of the branch that was not found
    *
    * @return Branch ID, or null if not set
    */
   public String getBranchId() {
      return branchId;
   }

   /**
    * Sets the branch ID
    *
    * @param branchId ID of the branch
    */
   public void setBranchId(String branchId) {
      this.branchId = branchId;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (branchId != null) {
         sb.append(" [Branch ID: ").append(branchId).append("]");
      }

      return sb.toString();
   }
}