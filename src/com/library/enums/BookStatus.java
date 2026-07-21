package com.library.enums;

/**
 * Enum representing the status of a book in the library
 *
 * Design Principles Applied:
 * - Type Safety: Prevents invalid status values
 * - Single Responsibility: Defines all possible book states
 * - Open/Closed Principle: New statuses can be added without modifying existing code
 *
 * @author Sanu-Kumar
 */
public enum BookStatus {
   /**
    * Book is available for checkout
    */
   AVAILABLE("Available", "Book is available for checkout"),

   /**
    * Book is currently checked out by a patron
    */
   CHECKED_OUT("Checked Out", "Book is currently borrowed"),

   /**
    * Book is reserved by a patron
    */
   RESERVED("Reserved", "Book is reserved for a patron"),

   /**
    * Book is being processed (cataloging, repairs, etc.)
    */
   IN_PROCESSING("In Processing", "Book is being processed"),

   /**
    * Book is lost or missing
    */
   LOST("Lost", "Book is reported as lost"),

   /**
    * Book is damaged and under repair
    */
   DAMAGED("Damaged", "Book is damaged and under repair"),

   /**
    * Book has been withdrawn from circulation
    */
   WITHDRAWN("Withdrawn", "Book has been removed from circulation");

   private final String displayName;
   private final String description;

   /**
    * Constructor for BookStatus enum
    *
    * @param displayName Human-readable name
    * @param description Detailed description of the status
    */
   BookStatus(String displayName, String description) {
      this.displayName = displayName;
      this.description = description;
   }

   /**
    * Gets the display name of the status
    *
    * @return Display name
    */
   public String getDisplayName() {
      return displayName;
   }

   /**
    * Gets the description of the status
    *
    * @return Description
    */
   public String getDescription() {
      return description;
   }

   /**
    * Checks if the book is available for checkout
    *
    * @return true if status is AVAILABLE
    */
   public boolean isAvailable() {
      return this == AVAILABLE;
   }

   /**
    * Checks if the book is currently with a patron
    *
    * @return true if status is CHECKED_OUT
    */
   public boolean isCheckedOut() {
      return this == CHECKED_OUT;
   }

   /**
    * Checks if the book can be reserved
    *
    * @return true if status allows reservation
    */
   public boolean canBeReserved() {
      return this == CHECKED_OUT || this == RESERVED;
   }

   /**
    * Parses a string to BookStatus enum
    * Case-insensitive matching
    *
    * @param status String representation of status
    * @return Corresponding BookStatus enum
    * @throws IllegalArgumentException if status is invalid
    */
   public static BookStatus fromString(String status) {
      if (status == null || status.trim().isEmpty()) {
         throw new IllegalArgumentException("Status cannot be null or empty");
      }

      for (BookStatus bookStatus : BookStatus.values()) {
         if (bookStatus.name().equalsIgnoreCase(status.trim()) ||
                 bookStatus.displayName.equalsIgnoreCase(status.trim())) {
            return bookStatus;
         }
      }

      throw new IllegalArgumentException("Unknown book status: " + status);
   }

   @Override
   public String toString() {
      return displayName;
   }
}