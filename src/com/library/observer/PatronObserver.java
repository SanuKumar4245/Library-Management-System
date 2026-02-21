package com.library.observer;

import com.library.util.Logger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete Observer implementation for library patrons
 * Receives notifications about book availability, due dates, etc.
 *
 * Design Pattern: Observer Pattern - Concrete Observer
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles patron notifications
 * - Encapsulation: Manages notification history internally
 *
 * @author Sanu-Kumar
 */
public class PatronObserver implements Observer {

   private final String patronId;
   private final String patronName;
   private final String patronEmail;
   private final List<String> notificationHistory;
   private boolean enabled;

   // Formatter for timestamps
   private static final DateTimeFormatter TIME_FORMATTER =
           DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

   /**
    * Constructor for PatronObserver
    *
    * @param patronId Unique patron identifier
    * @param patronName Patron's name
    * @param patronEmail Patron's email address
    */
   public PatronObserver(String patronId, String patronName, String patronEmail) {
      if (patronId == null || patronId.trim().isEmpty()) {
         throw new IllegalArgumentException("Patron ID cannot be null or empty");
      }
      if (patronEmail == null || patronEmail.trim().isEmpty()) {
         throw new IllegalArgumentException("Patron email cannot be null or empty");
      }

      this.patronId = patronId;
      this.patronName = patronName;
      this.patronEmail = patronEmail;
      this.notificationHistory = new ArrayList<>();
      this.enabled = true;

      Logger.info("PatronObserver", "Observer created for patron: " + patronId);
   }

   /**
    * Receives update notification from subject
    *
    * @param message Notification message
    */
   @Override
   public void update(String message) {
      if (!enabled) {
         Logger.debug("PatronObserver",
                 "Notifications disabled for patron: " + patronId);
         return;
      }

      String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
      String formattedMessage = String.format("[%s] %s", timestamp, message);

      // Store in history
      notificationHistory.add(formattedMessage);

      // Log notification
      Logger.info("PatronObserver",
              String.format("Notification sent to %s (%s): %s",
                      patronName, patronEmail, message));

      // In a real system, this would send an email/SMS
      sendNotification(formattedMessage);
   }

   /**
    * Simulates sending a notification to the patron
    * In a real system, this would integrate with email/SMS com.library.service
    *
    * @param message Message to send
    */
   private void sendNotification(String message) {
      // Simulated notification
      System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
      System.out.println("📧 EMAIL NOTIFICATION");
      System.out.println("To: " + patronEmail);
      System.out.println("Subject: Library Notification");
      System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
      System.out.println(message);
      System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");

      // In real implementation:
      // emailService.send(patronEmail, "Library Notification", message);
      // smsService.send(patronPhone, message);
   }

   @Override
   public String getObserverId() {
      return patronId;
   }

   @Override
   public String getObserverType() {
      return "PatronObserver";
   }

   /**
    * Gets patron name
    *
    * @return Patron name
    */
   public String getPatronName() {
      return patronName;
   }

   /**
    * Gets patron email
    *
    * @return Patron email
    */
   public String getPatronEmail() {
      return patronEmail;
   }

   /**
    * Gets notification history for this patron
    *
    * @return List of all notifications received (defensive copy)
    */
   public List<String> getNotificationHistory() {
      return new ArrayList<>(notificationHistory);
   }

   /**
    * Gets the number of notifications received
    *
    * @return Notification count
    */
   public int getNotificationCount() {
      return notificationHistory.size();
   }

   /**
    * Clears notification history
    */
   public void clearHistory() {
      notificationHistory.clear();
      Logger.debug("PatronObserver",
              "Notification history cleared for patron: " + patronId);
   }

   /**
    * Enables notifications for this patron
    */
   public void enableNotifications() {
      this.enabled = true;
      Logger.info("PatronObserver",
              "Notifications enabled for patron: " + patronId);
   }

   /**
    * Disables notifications for this patron
    */
   public void disableNotifications() {
      this.enabled = false;
      Logger.info("PatronObserver",
              "Notifications disabled for patron: " + patronId);
   }

   /**
    * Checks if notifications are enabled
    *
    * @return true if enabled
    */
   public boolean isEnabled() {
      return enabled;
   }

   /**
    * Gets the last notification received
    *
    * @return Last notification, or null if no notifications
    */
   public String getLastNotification() {
      if (notificationHistory.isEmpty()) {
         return null;
      }
      return notificationHistory.get(notificationHistory.size() - 1);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      PatronObserver that = (PatronObserver) o;
      return patronId.equals(that.patronId);
   }

   @Override
   public int hashCode() {
      return patronId.hashCode();
   }

   @Override
   public String toString() {
      return String.format("PatronObserver{id='%s', name='%s', email='%s', enabled=%s, notifications=%d}",
              patronId, patronName, patronEmail, enabled, notificationHistory.size());
   }
}