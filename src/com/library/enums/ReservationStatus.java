package com.library.enums;

/**
 * Enum representing the status of a book reservation
 *
 * Design Principles Applied:
 * - Type Safety: Prevents invalid reservation status values
 * - Single Responsibility: Defines all possible reservation states
 * - State Management: Clear state transitions for reservation lifecycle
 *
 * @author Sanu-Kumar
 */
public enum ReservationStatus {
   /**
    * Reservation is active and waiting for book to become available
    */
   PENDING("Pending", "Waiting for book availability"),

   /**
    * Book is now available and patron has been notified
    */
   READY("Ready", "Book is available for pickup"),

   /**
    * Reservation has been fulfilled (patron checked out the book)
    */
   FULFILLED("Fulfilled", "Reservation completed successfully"),

   /**
    * Reservation was cancelled by patron or librarian
    */
   CANCELLED("Cancelled", "Reservation was cancelled"),

   /**
    * Reservation expired (patron didn't pick up book in time)
    */
   EXPIRED("Expired", "Reservation expired without fulfillment");

   private final String displayName;
   private final String description;

   /**
    * Constructor for ReservationStatus enum
    *
    * @param displayName Human-readable name
    * @param description Detailed description of the status
    */
   ReservationStatus(String displayName, String description) {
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
    * Checks if the reservation is still active
    *
    * @return true if status is PENDING or READY
    */
   public boolean isActive() {
      return this == PENDING || this == READY;
   }

   /**
    * Checks if the reservation can be cancelled
    *
    * @return true if status allows cancellation
    */
   public boolean canBeCancelled() {
      return this == PENDING || this == READY;
   }

   /**
    * Checks if the reservation is in a final state
    *
    * @return true if status is FULFILLED, CANCELLED, or EXPIRED
    */
   public boolean isFinal() {
      return this == FULFILLED || this == CANCELLED || this == EXPIRED;
   }

   /**
    * Gets the next valid statuses from current status
    * Defines valid state transitions
    *
    * @return Array of valid next statuses
    */
   public ReservationStatus[] getValidNextStatuses() {
      switch (this) {
         case PENDING:
            return new ReservationStatus[]{READY, CANCELLED, EXPIRED};
         case READY:
            return new ReservationStatus[]{FULFILLED, CANCELLED, EXPIRED};
         case FULFILLED:
         case CANCELLED:
         case EXPIRED:
            return new ReservationStatus[0]; // No transitions from final states
         default:
            return new ReservationStatus[0];
      }
   }

   /**
    * Validates if transition to new status is allowed
    *
    * @param newStatus The status to transition to
    * @return true if transition is valid
    */
   public boolean canTransitionTo(ReservationStatus newStatus) {
      for (ReservationStatus validStatus : getValidNextStatuses()) {
         if (validStatus == newStatus) {
            return true;
         }
      }
      return false;
   }

   /**
    * Parses a string to ReservationStatus enum
    * Case-insensitive matching
    *
    * @param status String representation of status
    * @return Corresponding ReservationStatus enum
    * @throws IllegalArgumentException if status is invalid
    */
   public static ReservationStatus fromString(String status) {
      if (status == null || status.trim().isEmpty()) {
         throw new IllegalArgumentException("Status cannot be null or empty");
      }

      for (ReservationStatus reservationStatus : ReservationStatus.values()) {
         if (reservationStatus.name().equalsIgnoreCase(status.trim()) ||
                 reservationStatus.displayName.equalsIgnoreCase(status.trim())) {
            return reservationStatus;
         }
      }

      throw new IllegalArgumentException("Unknown reservation status: " + status);
   }

   @Override
   public String toString() {
      return displayName;
   }
}