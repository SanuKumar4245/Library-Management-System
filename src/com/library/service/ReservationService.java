package com.library.service;

import com.library.model.Reservation;
import com.library.model.Book;
import com.library.model.Patron;
import com.library.repository.ReservationRepository;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import com.library.observer.ReservationNotifier;
import com.library.observer.PatronObserver;
import com.library.exception.InvalidOperationException;
import com.library.constants.ErrorMessages;
import com.library.config.LibraryConfig;
import com.library.util.Logger;
import com.library.util.IdGenerator;
import com.library.util.DateUtil;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for book reservation operations
 * Implements reservation queue and notifications
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles reservation logic
 * - Observer Pattern: Notifies patrons when books become available
 * - Separation of Concerns: Business logic separated from data access
 *
 * Optional Extension: Reservation System
 *
 * @author Sanu-Kumar
 */
public class ReservationService {

   private final ReservationRepository reservationRepository;
   private final BookRepository bookRepository;
   private final PatronRepository patronRepository;
   private final ReservationNotifier notifier;
   private final LibraryConfig config;

   /**
    * Constructor with dependency injection
    *
    * @param reservationRepository Repository for reservations
    * @param bookRepository Repository for books
    * @param patronRepository Repository for patrons
    */
   public ReservationService(ReservationRepository reservationRepository,
                             BookRepository bookRepository,
                             PatronRepository patronRepository) {
      if (reservationRepository == null) {
         throw new IllegalArgumentException("ReservationRepository cannot be null");
      }
      if (bookRepository == null) {
         throw new IllegalArgumentException("BookRepository cannot be null");
      }
      if (patronRepository == null) {
         throw new IllegalArgumentException("PatronRepository cannot be null");
      }

      this.reservationRepository = reservationRepository;
      this.bookRepository = bookRepository;
      this.patronRepository = patronRepository;
      this.notifier = new ReservationNotifier();
      this.config = LibraryConfig.getInstance();

      Logger.info("ReservationService", "Service initialized");
   }

   /**
    * Creates a reservation for a book
    *
    * @param patronId Patron ID
    * @param isbn Book ISBN
    * @return Created reservation
    * @throws InvalidOperationException if reservation cannot be created
    */
   public Reservation reserveBook(String patronId, String isbn) {
      Logger.info("ReservationService",
              String.format("Reservation request: patron=%s, isbn=%s", patronId, isbn));

      // Check if reservation feature is enabled
      if (!config.isReservationsEnabled()) {
         throw new InvalidOperationException(
                 "Reservation feature is currently disabled"
         );
      }

      // Validate inputs
      if (patronId == null || patronId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.PATRON_ID_REQUIRED);
      }
      if (isbn == null || isbn.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.ISBN_REQUIRED);
      }

      // Get patron and book
      Patron patron = patronRepository.findById(patronId);
      Book book = bookRepository.findByIsbn(isbn);

      // Check patron is active
      if (!patron.isActive()) {
         throw new InvalidOperationException(ErrorMessages.PATRON_INACTIVE);
      }

      // Check if book is available (can't reserve available books)
      if (book.isAvailable()) {
         throw new InvalidOperationException(
                 ErrorMessages.CANNOT_RESERVE_AVAILABLE_BOOK
         );
      }

      // Check patron's active reservation count
      List<Reservation> activeReservations =
              reservationRepository.findActiveByPatronId(patronId);

      int maxReservations = config.getMaxReservationsPerPatron();
      if (activeReservations.size() >= maxReservations) {
         throw new InvalidOperationException(
                 ErrorMessages.format(ErrorMessages.MAX_RESERVATIONS_REACHED, maxReservations)
         );
      }

      // Check if patron already has a reservation for this book
      boolean alreadyReserved = activeReservations.stream()
              .anyMatch(r -> r.getBookIsbn().equals(isbn));

      if (alreadyReserved) {
         throw new InvalidOperationException(
                 ErrorMessages.RESERVATION_ALREADY_EXISTS
         );
      }

      // Create reservation
      String reservationId = IdGenerator.generateReservationId();
      Reservation reservation = new Reservation(reservationId, patronId, isbn);

      // Save reservation
      reservationRepository.save(reservation);

      Logger.logOperation("RESERVATION_CREATE", patronId,
              String.format("Reserved book: %s (ISBN: %s)", book.getTitle(), isbn));

      return reservation;
   }

   /**
    * Fulfills a reservation (book is now available for pickup)
    * Notifies the patron using Observer pattern
    *
    * @param reservationId Reservation ID
    */
   public void fulfillReservation(String reservationId) {
      Logger.info("ReservationService", "Fulfilling reservation: " + reservationId);

      // Get reservation
      Reservation reservation = reservationRepository.findById(reservationId);

      // Check if already fulfilled
      if (!"PENDING".equals(reservation.getStatus())) {
         throw new InvalidOperationException(
                 "Reservation is not in PENDING status. Current status: " +
                         reservation.getStatus()
         );
      }

      // Get patron and book
      Patron patron = patronRepository.findById(reservation.getPatronId());
      Book book = bookRepository.findByIsbn(reservation.getBookIsbn());

      // Set expiration date
      int pickupHours = config.getReservationPickupHours();
      LocalDateTime expirationDate = DateUtil.addHours(LocalDateTime.now(), pickupHours);
      reservation.setExpirationDate(expirationDate);
      reservation.setStatus("READY");

      // Update reservation
      reservationRepository.update(reservation);

      // Notify patron using Observer pattern
      PatronObserver observer = new PatronObserver(
              patron.getPatronId(),
              patron.getName(),
              patron.getEmail()
      );

      notifier.attach(observer);
      notifier.notifyBookAvailable(book.getTitle(), book.getIsbn());

      Logger.logOperation("RESERVATION_FULFILL", reservation.getPatronId(),
              String.format("Fulfilled reservation for: %s (ISBN: %s)",
                      book.getTitle(), book.getIsbn()));
   }

   /**
    * Cancels a reservation
    *
    * @param reservationId Reservation ID
    * @param reason Reason for cancellation
    */
   public void cancelReservation(String reservationId, String reason) {
      Logger.info("ReservationService", "Cancelling reservation: " + reservationId);

      Reservation reservation = reservationRepository.findById(reservationId);

      // Check if can be cancelled
      if (!reservation.isActive()) {
         throw new InvalidOperationException(
                 ErrorMessages.CANNOT_CANCEL_FULFILLED_RESERVATION
         );
      }

      // Cancel reservation
      reservation.cancel(reason != null ? reason : "Cancelled by system");
      reservationRepository.update(reservation);

      // Notify patron
      Patron patron = patronRepository.findById(reservation.getPatronId());
      Book book = bookRepository.findByIsbn(reservation.getBookIsbn());

      PatronObserver observer = new PatronObserver(
              patron.getPatronId(),
              patron.getName(),
              patron.getEmail()
      );

      notifier.attach(observer);
      notifier.notifyReservationCancelled(book.getTitle(), reason);

      Logger.logOperation("RESERVATION_CANCEL", reservation.getPatronId(),
              String.format("Cancelled reservation for: %s", book.getTitle()));
   }

   /**
    * Gets all reservations for a patron
    *
    * @param patronId Patron ID
    * @return List of reservations
    */
   public List<Reservation> getPatronReservations(String patronId) {
      Logger.debug("ReservationService",
              "Getting reservations for patron: " + patronId);

      // Verify patron exists
      patronRepository.findById(patronId);

      return reservationRepository.findByPatronId(patronId);
   }

   /**
    * Gets all reservations for a book
    *
    * @param isbn Book ISBN
    * @return List of reservations
    */
   public List<Reservation> getBookReservations(String isbn) {
      Logger.debug("ReservationService",
              "Getting reservations for book: " + isbn);

      // Verify book exists
      bookRepository.findByIsbn(isbn);

      return reservationRepository.findByBookIsbn(isbn);
   }

   /**
    * Gets pending reservations for a book (in queue order)
    *
    * @param isbn Book ISBN
    * @return List of pending reservations (FIFO)
    */
   public List<Reservation> getPendingReservations(String isbn) {
      Logger.debug("ReservationService",
              "Getting pending reservations for book: " + isbn);

      return reservationRepository.findPendingByBookIsbn(isbn);
   }

   /**
    * Processes expired reservations
    * Should be called periodically (e.g., by a scheduler)
    *
    * @return Number of reservations expired
    */
   public int processExpiredReservations() {
      Logger.info("ReservationService", "Processing expired reservations");

      List<Reservation> expiredReservations = reservationRepository.findExpired();

      for (Reservation reservation : expiredReservations) {
         reservation.expire();
         reservationRepository.update(reservation);

         Logger.logOperation("RESERVATION_EXPIRED", reservation.getPatronId(),
                 "Reservation expired for book ISBN: " + reservation.getBookIsbn());
      }

      Logger.info("ReservationService",
              "Expired " + expiredReservations.size() + " reservations");

      return expiredReservations.size();
   }

   /**
    * Gets the next patron in queue for a book
    *
    * @param isbn Book ISBN
    * @return Patron ID of next in queue, or null if no pending reservations
    */
   public String getNextInQueue(String isbn) {
      List<Reservation> pending = getPendingReservations(isbn);

      if (pending.isEmpty()) {
         return null;
      }

      return pending.get(0).getPatronId();
   }

   /**
    * Gets total active reservation count
    *
    * @return Active reservation count
    */
   public long getActiveReservationCount() {
      return reservationRepository.countActive();
   }
}