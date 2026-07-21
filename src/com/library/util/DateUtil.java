package com.library.util;

import com.library.constants.LibraryConstants;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time operations
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles date/time operations
 * - DRY: Centralized date formatting and parsing
 * - Consistency: Ensures uniform date handling across application
 *
 * @author Sanu-Kumar
 */
public final class DateUtil {

   // Date formatters
   private static final DateTimeFormatter DATE_FORMATTER =
           DateTimeFormatter.ofPattern(LibraryConstants.DATE_FORMAT);

   private static final DateTimeFormatter DATETIME_FORMATTER =
           DateTimeFormatter.ofPattern(LibraryConstants.DATETIME_FORMAT);

   // Private constructor prevents instantiation
   private DateUtil() {
      throw new AssertionError("Cannot instantiate utility class");
   }

   /**
    * Gets the current date
    *
    * @return Current date
    */
   public static LocalDate getCurrentDate() {
      return LocalDate.now();
   }

   /**
    * Gets the current date and time
    *
    * @return Current date and time
    */
   public static LocalDateTime getCurrentDateTime() {
      return LocalDateTime.now();
   }

   /**
    * Formats a date as a string
    *
    * @param date Date to format
    * @return Formatted date string (yyyy-MM-dd)
    */
   public static String formatDate(LocalDate date) {
      if (date == null) {
         return "";
      }
      return date.format(DATE_FORMATTER);
   }

   /**
    * Formats a date-time as a string
    *
    * @param dateTime DateTime to format
    * @return Formatted datetime string (yyyy-MM-dd HH:mm:ss)
    */
   public static String formatDateTime(LocalDateTime dateTime) {
      if (dateTime == null) {
         return "";
      }
      return dateTime.format(DATETIME_FORMATTER);
   }

   /**
    * Parses a date string
    *
    * @param dateString Date string in format yyyy-MM-dd
    * @return Parsed LocalDate
    * @throws DateTimeParseException if string cannot be parsed
    */
   public static LocalDate parseDate(String dateString) {
      if (dateString == null || dateString.trim().isEmpty()) {
         throw new IllegalArgumentException("Date string cannot be null or empty");
      }
      return LocalDate.parse(dateString, DATE_FORMATTER);
   }

   /**
    * Parses a datetime string
    *
    * @param dateTimeString DateTime string in format yyyy-MM-dd HH:mm:ss
    * @return Parsed LocalDateTime
    * @throws DateTimeParseException if string cannot be parsed
    */
   public static LocalDateTime parseDateTime(String dateTimeString) {
      if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
         throw new IllegalArgumentException("DateTime string cannot be null or empty");
      }
      return LocalDateTime.parse(dateTimeString, DATETIME_FORMATTER);
   }

   /**
    * Calculates due date based on checkout date and borrowing period
    *
    * @param checkoutDate Date book was checked out
    * @param borrowingPeriodDays Number of days for borrowing period
    * @return Due date
    */
   public static LocalDate calculateDueDate(LocalDate checkoutDate, int borrowingPeriodDays) {
      if (checkoutDate == null) {
         throw new IllegalArgumentException("Checkout date cannot be null");
      }
      if (borrowingPeriodDays <= 0) {
         throw new IllegalArgumentException("Borrowing period must be positive");
      }
      return checkoutDate.plusDays(borrowingPeriodDays);
   }

   /**
    * Calculates the number of days between two dates
    *
    * @param startDate Start date
    * @param endDate End date
    * @return Number of days between dates
    */
   public static long daysBetween(LocalDate startDate, LocalDate endDate) {
      if (startDate == null || endDate == null) {
         throw new IllegalArgumentException("Dates cannot be null");
      }
      return ChronoUnit.DAYS.between(startDate, endDate);
   }

   /**
    * Checks if a date is in the past
    *
    * @param date Date to check
    * @return true if date is before today
    */
   public static boolean isInPast(LocalDate date) {
      if (date == null) {
         return false;
      }
      return date.isBefore(LocalDate.now());
   }

   /**
    * Checks if a date is in the future
    *
    * @param date Date to check
    * @return true if date is after today
    */
   public static boolean isInFuture(LocalDate date) {
      if (date == null) {
         return false;
      }
      return date.isAfter(LocalDate.now());
   }

   /**
    * Checks if a date is today
    *
    * @param date Date to check
    * @return true if date is today
    */
   public static boolean isToday(LocalDate date) {
      if (date == null) {
         return false;
      }
      return date.isEqual(LocalDate.now());
   }

   /**
    * Checks if a book is overdue
    *
    * @param dueDate Due date of the book
    * @return true if book is overdue (due date has passed)
    */
   public static boolean isOverdue(LocalDate dueDate) {
      if (dueDate == null) {
         return false;
      }
      return LocalDate.now().isAfter(dueDate);
   }

   /**
    * Calculates days overdue
    *
    * @param dueDate Due date
    * @return Number of days overdue (0 if not overdue)
    */
   public static long calculateDaysOverdue(LocalDate dueDate) {
      if (dueDate == null) {
         return 0;
      }
      long days = daysBetween(dueDate, LocalDate.now());
      return days > 0 ? days : 0;
   }

   /**
    * Adds days to a date
    *
    * @param date Starting date
    * @param days Number of days to add
    * @return New date
    */
   public static LocalDate addDays(LocalDate date, int days) {
      if (date == null) {
         throw new IllegalArgumentException("Date cannot be null");
      }
      return date.plusDays(days);
   }

   /**
    * Adds hours to a datetime
    *
    * @param dateTime Starting datetime
    * @param hours Number of hours to add
    * @return New datetime
    */
   public static LocalDateTime addHours(LocalDateTime dateTime, int hours) {
      if (dateTime == null) {
         throw new IllegalArgumentException("DateTime cannot be null");
      }
      return dateTime.plusHours(hours);
   }

   /**
    * Checks if a datetime has expired (is in the past)
    *
    * @param expirationDateTime Expiration datetime
    * @return true if expired
    */
   public static boolean hasExpired(LocalDateTime expirationDateTime) {
      if (expirationDateTime == null) {
         return false;
      }
      return LocalDateTime.now().isAfter(expirationDateTime);
   }
}