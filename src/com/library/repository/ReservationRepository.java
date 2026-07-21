package com.library.repository;

import com.library.model.Reservation;
import com.library.exception.ReservationNotFoundException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for Reservation entity
 * Handles all data access operations for reservations
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles reservation data access
 * - Repository Pattern: Abstracts data storage implementation
 * - Thread-Safe: Uses ConcurrentHashMap
 *
 * Optional Extension: Reservation System
 *
 * @author Sanu-Kumar
 */
public class ReservationRepository {

   // In-memory storage: ReservationId -> Reservation
   private final Map<String, Reservation> reservations;

   /**
    * Constructor - initializes the com.library.repository
    */
   public ReservationRepository() {
      this.reservations = new ConcurrentHashMap<>();
      Logger.info("ReservationRepository", "Repository initialized");
   }

   /**
    * Saves a reservation
    *
    * @param reservation Reservation to save
    */
   public void save(Reservation reservation) {
      if (reservation == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "reservation")
         );
      }

      if (reservation.getReservationId() == null ||
              reservation.getReservationId().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RESERVATION_ID_REQUIRED);
      }

      reservations.put(reservation.getReservationId(), reservation);
      Logger.info("ReservationRepository", "Reservation saved: " + reservation.getReservationId());
   }

   /**
    * Finds a reservation by ID
    *
    * @param reservationId Reservation ID
    * @return Reservation object
    * @throws ReservationNotFoundException if not found
    */
   public Reservation findById(String reservationId) {
      if (reservationId == null || reservationId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RESERVATION_ID_REQUIRED);
      }

      Reservation reservation = reservations.get(reservationId);
      if (reservation == null) {
         throw new ReservationNotFoundException(
                 ErrorMessages.format(ErrorMessages.RESERVATION_NOT_FOUND, reservationId),
                 reservationId
         );
      }

      return reservation;
   }

   /**
    * Finds a reservation by ID, returns Optional
    *
    * @param reservationId Reservation ID
    * @return Optional containing reservation if found
    */
   public Optional<Reservation> findByIdOptional(String reservationId) {
      if (reservationId == null || reservationId.trim().isEmpty()) {
         return Optional.empty();
      }
      return Optional.ofNullable(reservations.get(reservationId));
   }

   /**
    * Finds all reservations
    *
    * @return List of all reservations
    */
   public List<Reservation> findAll() {
      return new ArrayList<>(reservations.values());
   }

   /**
    * Finds all reservations for a specific patron
    *
    * @param patronId Patron ID
    * @return List of reservations
    */
   public List<Reservation> findByPatronId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return reservations.values().stream()
              .filter(reservation -> patronId.equals(reservation.getPatronId()))
              .sorted(Comparator.comparing(Reservation::getReservationDate).reversed())
              .collect(Collectors.toList());
   }

   /**
    * Finds all reservations for a specific book
    *
    * @param bookIsbn Book ISBN
    * @return List of reservations
    */
   public List<Reservation> findByBookIsbn(String bookIsbn) {
      if (bookIsbn == null || bookIsbn.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return reservations.values().stream()
              .filter(reservation -> bookIsbn.equals(reservation.getBookIsbn()))
              .sorted(Comparator.comparing(Reservation::getReservationDate))
              .collect(Collectors.toList());
   }

   /**
    * Finds pending reservations for a book (ordered by reservation date)
    *
    * @param bookIsbn Book ISBN
    * @return List of pending reservations (FIFO order)
    */
   public List<Reservation> findPendingByBookIsbn(String bookIsbn) {
      if (bookIsbn == null || bookIsbn.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return reservations.values().stream()
              .filter(reservation -> bookIsbn.equals(reservation.getBookIsbn()))
              .filter(reservation -> "PENDING".equals(reservation.getStatus()))
              .sorted(Comparator.comparing(Reservation::getReservationDate))
              .collect(Collectors.toList());
   }

   /**
    * Finds active reservations for a patron (PENDING or READY status)
    *
    * @param patronId Patron ID
    * @return List of active reservations
    */
   public List<Reservation> findActiveByPatronId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return reservations.values().stream()
              .filter(reservation -> patronId.equals(reservation.getPatronId()))
              .filter(Reservation::isActive)
              .collect(Collectors.toList());
   }

   /**
    * Finds all reservations by status
    *
    * @param status Reservation status
    * @return List of reservations with given status
    */
   public List<Reservation> findByStatus(String status) {
      if (status == null || status.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return reservations.values().stream()
              .filter(reservation -> status.equalsIgnoreCase(reservation.getStatus()))
              .collect(Collectors.toList());
   }

   /**
    * Finds expired reservations that need to be updated
    *
    * @return List of expired reservations
    */
   public List<Reservation> findExpired() {
      LocalDateTime now = LocalDateTime.now();
      return reservations.values().stream()
              .filter(Reservation::isActive)
              .filter(reservation -> reservation.getExpirationDate() != null)
              .filter(reservation -> now.isAfter(reservation.getExpirationDate()))
              .collect(Collectors.toList());
   }

   /**
    * Updates a reservation
    *
    * @param reservation Reservation with updated information
    */
   public void update(Reservation reservation) {
      if (reservation == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "reservation")
         );
      }

      if (!exists(reservation.getReservationId())) {
         throw new ReservationNotFoundException(
                 ErrorMessages.format(ErrorMessages.RESERVATION_NOT_FOUND,
                         reservation.getReservationId()),
                 reservation.getReservationId()
         );
      }

      reservations.put(reservation.getReservationId(), reservation);
      Logger.info("ReservationRepository",
              "Reservation updated: " + reservation.getReservationId());
   }

   /**
    * Deletes a reservation
    *
    * @param reservationId Reservation ID
    */
   public void delete(String reservationId) {
      if (reservationId == null || reservationId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.RESERVATION_ID_REQUIRED);
      }

      if (!exists(reservationId)) {
         throw new ReservationNotFoundException(
                 ErrorMessages.format(ErrorMessages.RESERVATION_NOT_FOUND, reservationId),
                 reservationId
         );
      }

      reservations.remove(reservationId);
      Logger.info("ReservationRepository", "Reservation deleted: " + reservationId);
   }

   /**
    * Checks if a reservation exists
    *
    * @param reservationId Reservation ID
    * @return true if exists
    */
   public boolean exists(String reservationId) {
      if (reservationId == null || reservationId.trim().isEmpty()) {
         return false;
      }
      return reservations.containsKey(reservationId);
   }

   /**
    * Counts total reservations
    *
    * @return Total count
    */
   public long count() {
      return reservations.size();
   }

   /**
    * Counts active reservations
    *
    * @return Active reservation count
    */
   public long countActive() {
      return reservations.values().stream()
              .filter(Reservation::isActive)
              .count();
   }

   /**
    * Counts pending reservations for a book
    *
    * @param bookIsbn Book ISBN
    * @return Pending reservation count
    */
   public long countPendingByBookIsbn(String bookIsbn) {
      if (bookIsbn == null || bookIsbn.trim().isEmpty()) {
         return 0;
      }

      return reservations.values().stream()
              .filter(reservation -> bookIsbn.equals(reservation.getBookIsbn()))
              .filter(reservation -> "PENDING".equals(reservation.getStatus()))
              .count();
   }

   /**
    * Deletes all reservations
    */
   public void deleteAll() {
      reservations.clear();
      Logger.warning("ReservationRepository", "All reservations deleted");
   }

   /**
    * Checks if com.library.repository is empty
    *
    * @return true if empty
    */
   public boolean isEmpty() {
      return reservations.isEmpty();
   }
}