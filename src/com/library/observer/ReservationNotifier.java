package com.library.observer;

import com.library.util.Logger;
import com.library.constants.ErrorMessages;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Concrete Subject implementation for reservation notifications
 * Notifies observers when reserved books become available
 *
 * Design Pattern: Observer Pattern - Concrete Subject
 *
 * Design Principles Applied:
 * - Single Responsibility: Only manages com.library.observer notification for reservations
 * - Open/Closed: Can work with any Observer implementation
 * - Thread-Safe: Uses CopyOnWriteArrayList for concurrent access
 *
 * Optional Extension: Reservation System
 *
 * @author Sanu-Kumar
 */
public class ReservationNotifier implements Subject {

   // Thread-safe list of observers
   private final List<Observer> observers;

   // Optional: Subject identifier
   private final String notifierId;

   /**
    * Default constructor
    */
   public ReservationNotifier() {
      this.observers = new CopyOnWriteArrayList<>();
      this.notifierId = "ReservationNotifier";
      Logger.info("ReservationNotifier", "Notifier initialized");
   }

   /**
    * Constructor with identifier
    *
    * @param notifierId Unique identifier for this notifier
    */
   public ReservationNotifier(String notifierId) {
      this.observers = new CopyOnWriteArrayList<>();
      this.notifierId = notifierId;
      Logger.info("ReservationNotifier", "Notifier initialized: " + notifierId);
   }

   /**
    * Attaches an com.library.observer to receive notifications
    *
    * @param observer Observer to attach
    */
   @Override
   public void attach(Observer observer) {
      if (observer == null) {
         throw new IllegalArgumentException(ErrorMessages.OBSERVER_NULL);
      }

      if (hasObserver(observer)) {
         Logger.warning("ReservationNotifier",
                 "Observer already attached: " + observer.getObserverId());
         return;
      }

      observers.add(observer);
      Logger.info("ReservationNotifier",
              String.format("Observer attached: %s (Total observers: %d)",
                      observer.getObserverId(), observers.size()));
   }

   /**
    * Detaches an com.library.observer from receiving notifications
    *
    * @param observer Observer to detach
    */
   @Override
   public void detach(Observer observer) {
      if (observer == null) {
         throw new IllegalArgumentException(ErrorMessages.OBSERVER_NULL);
      }

      boolean removed = observers.remove(observer);

      if (removed) {
         Logger.info("ReservationNotifier",
                 String.format("Observer detached: %s (Remaining observers: %d)",
                         observer.getObserverId(), observers.size()));
      } else {
         Logger.warning("ReservationNotifier",
                 "Observer not found: " + observer.getObserverId());
      }
   }

   /**
    * Notifies all attached observers with a message
    *
    * @param message Notification message
    */
   @Override
   public void notifyObservers(String message) {
      if (message == null || message.trim().isEmpty()) {
         Logger.warning("ReservationNotifier", "Empty notification message");
         return;
      }

      if (observers.isEmpty()) {
         Logger.debug("ReservationNotifier", "No observers to notify");
         return;
      }

      Logger.info("ReservationNotifier",
              String.format("Notifying %d observers: %s", observers.size(), message));

      int successCount = 0;
      int failureCount = 0;

      for (Observer observer : observers) {
         try {
            observer.update(message);
            successCount++;
         } catch (Exception e) {
            failureCount++;
            Logger.error("ReservationNotifier",
                    String.format("Failed to notify com.library.observer %s: %s",
                            observer.getObserverId(), e.getMessage()), e);
         }
      }

      Logger.info("ReservationNotifier",
              String.format("Notification complete: %d successful, %d failed",
                      successCount, failureCount));
   }

   /**
    * Notifies a specific com.library.observer
    *
    * @param observerId Observer ID to notify
    * @param message Notification message
    * @return true if com.library.observer was found and notified
    */
   public boolean notifyObserver(String observerId, String message) {
      if (observerId == null || message == null) {
         return false;
      }

      for (Observer observer : observers) {
         if (observer.getObserverId().equals(observerId)) {
            try {
               observer.update(message);
               Logger.info("ReservationNotifier",
                       "Notified com.library.observer: " + observerId);
               return true;
            } catch (Exception e) {
               Logger.error("ReservationNotifier",
                       "Failed to notify com.library.observer: " + observerId, e);
               return false;
            }
         }
      }

      Logger.warning("ReservationNotifier",
              "Observer not found: " + observerId);
      return false;
   }

   @Override
   public int getObserverCount() {
      return observers.size();
   }

   @Override
   public boolean hasObserver(Observer observer) {
      if (observer == null) {
         return false;
      }
      return observers.contains(observer);
   }

   /**
    * Checks if an com.library.observer with given ID is attached
    *
    * @param observerId Observer ID to check
    * @return true if com.library.observer exists
    */
   public boolean hasObserver(String observerId) {
      if (observerId == null) {
         return false;
      }

      return observers.stream()
              .anyMatch(observer -> observer.getObserverId().equals(observerId));
   }

   @Override
   public void detachAll() {
      int count = observers.size();
      observers.clear();
      Logger.info("ReservationNotifier",
              String.format("All observers detached (%d removed)", count));
   }

   /**
    * Gets a list of all com.library.observer IDs
    *
    * @return List of com.library.observer IDs
    */
   public List<String> getObserverIds() {
      List<String> ids = new ArrayList<>();
      for (Observer observer : observers) {
         ids.add(observer.getObserverId());
      }
      return ids;
   }

   /**
    * Gets the notifier ID
    *
    * @return Notifier identifier
    */
   public String getNotifierId() {
      return notifierId;
   }

   /**
    * Notifies observers about a book becoming available
    * Convenience method for common use case
    *
    * @param bookTitle Title of the available book
    * @param bookIsbn ISBN of the available book
    */
   public void notifyBookAvailable(String bookTitle, String bookIsbn) {
      String message = String.format(
              "Good news! The book '%s' (ISBN: %s) that you reserved is now available. " +
                      "Please pick it up within 48 hours.",
              bookTitle, bookIsbn
      );
      notifyObservers(message);
   }

   /**
    * Notifies observers about a reservation expiring soon
    *
    * @param bookTitle Title of the reserved book
    * @param hoursRemaining Hours until reservation expires
    */
   public void notifyReservationExpiringSoon(String bookTitle, int hoursRemaining) {
      String message = String.format(
              "Reminder: Your reservation for '%s' will expire in %d hours. " +
                      "Please pick up the book before it's released to others.",
              bookTitle, hoursRemaining
      );
      notifyObservers(message);
   }

   /**
    * Notifies observers about a reservation being cancelled
    *
    * @param bookTitle Title of the reserved book
    * @param reason Reason for cancellation
    */
   public void notifyReservationCancelled(String bookTitle, String reason) {
      String message = String.format(
              "Your reservation for '%s' has been cancelled. Reason: %s",
              bookTitle, reason
      );
      notifyObservers(message);
   }

   /**
    * Notifies observers about due date approaching
    *
    * @param bookTitle Title of borrowed book
    * @param daysUntilDue Days until due date
    */
   public void notifyDueDateApproaching(String bookTitle, int daysUntilDue) {
      String message = String.format(
              "Reminder: The book '%s' is due in %d day%s. " +
                      "Please return it on time to avoid fines.",
              bookTitle, daysUntilDue, daysUntilDue == 1 ? "" : "s"
      );
      notifyObservers(message);
   }

   /**
    * Notifies observers about overdue books
    *
    * @param bookTitle Title of overdue book
    * @param daysOverdue Days overdue
    * @param fineAmount Fine amount accrued
    */
   public void notifyOverdue(String bookTitle, int daysOverdue, double fineAmount) {
      String message = String.format(
              "Your borrowed book '%s' is %d day%s overdue. " +
                      "Current fine: $%.2f. Please return it as soon as possible.",
              bookTitle, daysOverdue, daysOverdue == 1 ? "" : "s", fineAmount
      );
      notifyObservers(message);
   }

   @Override
   public String toString() {
      return String.format("ReservationNotifier{id='%s', observers=%d}",
              notifierId, observers.size());
   }
}