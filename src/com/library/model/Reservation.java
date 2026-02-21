package com.library.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a book reservation
 *
 * Design Principles Applied:
 * - Encapsulation: Private fields with controlled access
 * - Single Responsibility: Only represents reservation data
 * - State Management: Tracks reservation status
 *
 * Optional Extension: Reservation System
 *
 * @author Sanu-Kumar
 */
public class Reservation {
   private final String reservationId; // Immutable unique identifier
   private final String patronId; // Patron who made the reservation
   private final String bookIsbn; // Book being reserved
   private final LocalDateTime reservationDate; // When reservation was made
   private LocalDateTime expirationDate; // When reservation expires
   private String status; // PENDING, FULFILLED, CANCELLED, EXPIRED
   private LocalDateTime fulfilledDate; // When reservation was fulfilled
   private String notes;

   // Reservation expiration period (e.g., 48 hours after book becomes available)
   private static final int DEFAULT_EXPIRATION_HOURS = 48;

   /**
    * Constructor for creating a new reservation
    *
    * @param reservationId Unique reservation identifier
    * @param patronId ID of patron making reservation
    * @param bookIsbn ISBN of book being reserved
    */
   public Reservation(String reservationId, String patronId, String bookIsbn) {
      this.reservationId = reservationId;
      this.patronId = patronId;
      this.bookIsbn = bookIsbn;
      this.reservationDate = LocalDateTime.now();
      this.status = "PENDING";
      this.expirationDate = null; // Set when book becomes available
   }

   /**
    * Full constructor with all fields
    */
   public Reservation(String reservationId, String patronId, String bookIsbn,
                      LocalDateTime reservationDate, String status) {
      this.reservationId = reservationId;
      this.patronId = patronId;
      this.bookIsbn = bookIsbn;
      this.reservationDate = reservationDate;
      this.status = status;
   }

   // Getters
   public String getReservationId() {
      return reservationId;
   }

   public String getPatronId() {
      return patronId;
   }

   public String getBookIsbn() {
      return bookIsbn;
   }

   public LocalDateTime getReservationDate() {
      return reservationDate;
   }

   public LocalDateTime getExpirationDate() {
      return expirationDate;
   }

   public String getStatus() {
      return status;
   }

   public LocalDateTime getFulfilledDate() {
      return fulfilledDate;
   }

   public String getNotes() {
      return notes;
   }

   // Setters
   public void setExpirationDate(LocalDateTime expirationDate) {
      this.expirationDate = expirationDate;
   }

   public void setStatus(String status) {
      this.status = status;
   }

   public void setFulfilledDate(LocalDateTime fulfilledDate) {
      this.fulfilledDate = fulfilledDate;
   }

   public void setNotes(String notes) {
      this.notes = notes;
   }

   /**
    * Checks if reservation is currently active (PENDING status)
    *
    * @return true if reservation is pending
    */
   public boolean isActive() {
      return "PENDING".equals(status);
   }

   /**
    * Checks if reservation has expired
    *
    * @return true if current time is past expiration date
    */
   public boolean isExpired() {
      if (expirationDate == null) {
         return false;
      }
      return LocalDateTime.now().isAfter(expirationDate);
   }

   /**
    * Marks the reservation as fulfilled
    * Called when patron checks out the reserved book
    */
   public void fulfill() {
      this.status = "FULFILLED";
      this.fulfilledDate = LocalDateTime.now();
   }

   /**
    * Cancels the reservation
    *
    * @param reason Reason for cancellation
    */
   public void cancel(String reason) {
      this.status = "CANCELLED";
      this.notes = reason;
   }

   /**
    * Marks reservation as expired
    * Called when expiration date passes without fulfillment
    */
   public void expire() {
      this.status = "EXPIRED";
   }

   /**
    * Sets the expiration date for this reservation
    * Called when reserved book becomes available
    */
   public void setExpirationFromNow() {
      this.expirationDate = LocalDateTime.now().plusHours(DEFAULT_EXPIRATION_HOURS);
   }

   /**
    * Gets priority score for this reservation
    * Earlier reservations have higher priority
    *
    * @return Priority score (higher = more priority)
    */
   public long getPriorityScore() {
      // Earlier reservations have higher priority
      // Returns negative of hours since reservation (so earlier = higher number)
      return -reservationDate.getHour();
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      Reservation that = (Reservation) o;
      return Objects.equals(reservationId, that.reservationId);
   }

   @Override
   public int hashCode() {
      return Objects.hash(reservationId);
   }

   @Override
   public String toString() {
      return "Reservation{" +
              "reservationId='" + reservationId + '\'' +
              ", patronId='" + patronId + '\'' +
              ", bookIsbn='" + bookIsbn + '\'' +
              ", reservationDate=" + reservationDate +
              ", expirationDate=" + expirationDate +
              ", status='" + status + '\'' +
              '}';
   }
}