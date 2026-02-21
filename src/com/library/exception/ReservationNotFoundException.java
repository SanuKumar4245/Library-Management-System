package com.library.exception;

/**
 * Exception thrown when a requested reservation cannot be found
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles reservation not found scenarios only
 * - Specific Exception Type: Allows targeted com.library.exception handling
 * - Clear Communication: Indicates exactly what was not found
 *
 * Optional Extension: Reservation System
 *
 * @author Sanu-Kumar
 */
public class ReservationNotFoundException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String reservationId;

   /**
    * Constructs a new ReservationNotFoundException with the specified message
    *
    * @param message Detailed error message
    */
   public ReservationNotFoundException(String message) {
      super(message);
   }

   /**
    * Constructs a new ReservationNotFoundException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public ReservationNotFoundException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new ReservationNotFoundException with reservation ID
    *
    * @param message Detailed error message
    * @param reservationId ID of the reservation that was not found
    */
   public ReservationNotFoundException(String message, String reservationId) {
      super(message);
      this.reservationId = reservationId;
   }

   /**
    * Gets the ID of the reservation that was not found
    *
    * @return Reservation ID, or null if not set
    */
   public String getReservationId() {
      return reservationId;
   }

   /**
    * Sets the reservation ID
    *
    * @param reservationId ID of the reservation
    */
   public void setReservationId(String reservationId) {
      this.reservationId = reservationId;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (reservationId != null) {
         sb.append(" [Reservation ID: ").append(reservationId).append("]");
      }

      return sb.toString();
   }
}