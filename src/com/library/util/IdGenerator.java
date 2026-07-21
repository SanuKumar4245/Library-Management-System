package com.library.util;

import com.library.constants.LibraryConstants;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Utility class for generating unique IDs for library entities
 *
 * Design Principles Applied:
 * - Single Responsibility: Only generates IDs
 * - Thread-Safe: Uses AtomicLong for concurrent access
 * - Uniqueness: Combines timestamp, counter, and random elements
 *
 * ID Format: PREFIX-TIMESTAMP-COUNTER-RANDOM
 * Example: PAT-20260221-00001-A3F2
 *
 * @author Sanu-Kumar
 */
public final class IdGenerator {

   // Counter for sequential IDs (thread-safe)
   private static final AtomicLong counter = new AtomicLong(0);

   // Secure random for random component
   private static final SecureRandom random = new SecureRandom();

   // Date formatter for timestamp component
   private static final DateTimeFormatter DATE_FORMATTER =
           DateTimeFormatter.ofPattern("yyyyMMdd");

   // Hex characters for random component
   private static final char[] HEX_CHARS = "0123456789ABCDEF".toCharArray();

   // Private constructor prevents instantiation
   private IdGenerator() {
      throw new AssertionError("Cannot instantiate utility class");
   }

   /**
    * Generates a unique ID for a book
    * Format: BK-YYYYMMDD-NNNNN-RRRR
    *
    * @return Unique book ID
    */
   public static String generateBookId() {
      return generateId(LibraryConstants.BOOK_ID_PREFIX);
   }

   /**
    * Generates a unique ID for a patron
    * Format: PAT-YYYYMMDD-NNNNN-RRRR
    *
    * @return Unique patron ID
    */
   public static String generatePatronId() {
      return generateId(LibraryConstants.PATRON_ID_PREFIX);
   }

   /**
    * Generates a unique ID for a borrowing record
    * Format: REC-YYYYMMDD-NNNNN-RRRR
    *
    * @return Unique borrowing record ID
    */
   public static String generateRecordId() {
      return generateId(LibraryConstants.RECORD_ID_PREFIX);
   }

   /**
    * Generates a unique ID for a reservation
    * Format: RES-YYYYMMDD-NNNNN-RRRR
    *
    * @return Unique reservation ID
    */
   public static String generateReservationId() {
      return generateId(LibraryConstants.RESERVATION_ID_PREFIX);
   }

   /**
    * Generates a unique ID for a branch
    * Format: BR-YYYYMMDD-NNNNN-RRRR
    *
    * @return Unique branch ID
    */
   public static String generateBranchId() {
      return generateId(LibraryConstants.BRANCH_ID_PREFIX);
   }

   /**
    * Generates a unique ID with given prefix
    *
    * @param prefix ID prefix (e.g., "PAT", "BK")
    * @return Unique ID string
    */
   private static String generateId(String prefix) {
      // Get current date
      String datePart = LocalDateTime.now().format(DATE_FORMATTER);

      // Get sequential counter (wraps at 99999)
      long count = counter.incrementAndGet() % 100000;
      String counterPart = String.format("%05d", count);

      // Generate random component (4 hex characters)
      String randomPart = generateRandomHex(4);

      // Combine all parts
      return String.format("%s-%s-%s-%s", prefix, datePart, counterPart, randomPart);
   }

   /**
    * Generates a random hexadecimal string
    *
    * @param length Number of hex characters to generate
    * @return Random hex string
    */
   private static String generateRandomHex(int length) {
      StringBuilder sb = new StringBuilder(length);
      for (int i = 0; i < length; i++) {
         sb.append(HEX_CHARS[random.nextInt(HEX_CHARS.length)]);
      }
      return sb.toString();
   }

   /**
    * Generates a simple sequential ID (for testing purposes)
    *
    * @param prefix ID prefix
    * @return Sequential ID
    */
   public static String generateSimpleId(String prefix) {
      long count = counter.incrementAndGet();
      return String.format("%s%05d", prefix, count);
   }

   /**
    * Resets the counter (for testing purposes only)
    * WARNING: Should not be used in production code
    */
   public static void resetCounter() {
      counter.set(0);
   }

   /**
    * Gets the current counter value (for monitoring)
    *
    * @return Current counter value
    */
   public static long getCurrentCounter() {
      return counter.get();
   }
}