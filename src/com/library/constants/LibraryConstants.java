package com.library.constants;

/**
 * Central com.library.repository for all library-related com.library.constants
 *
 * Design Principles Applied:
 * - Single Responsibility: Centralized constant management
 * - DRY (Don't Repeat Yourself): Avoids magic numbers and strings throughout code
 * - Maintainability: Single place to update configuration values
 *
 * Note: This class cannot be instantiated or extended
 *
 * @author Sanu-Kumar
 */
public final class LibraryConstants {

   // Private constructor prevents instantiation
   private LibraryConstants() {
      throw new AssertionError("Cannot instantiate com.library.constants class");
   }

   // ==================== BORROWING CONSTANTS ====================

   /**
    * Default borrowing period in days
    */
   public static final int DEFAULT_BORROWING_PERIOD_DAYS = 14;

   /**
    * Maximum borrowing period in days
    */
   public static final int MAX_BORROWING_PERIOD_DAYS = 90;

   /**
    * Default maximum books a patron can borrow
    */
   public static final int DEFAULT_MAX_BOOKS_PER_PATRON = 5;

   /**
    * Grace period in days before fines start
    */
   public static final int GRACE_PERIOD_DAYS = 0;

   /**
    * Maximum number of times a book can be renewed
    */
   public static final int MAX_RENEWALS = 2;

   /**
    * Renewal period in days
    */
   public static final int RENEWAL_PERIOD_DAYS = 14;

   // ==================== FINE CONSTANTS ====================

   /**
    * Fine amount per day for overdue books (in dollars)
    */
   public static final double FINE_PER_DAY = 1.00;

   /**
    * Maximum fine amount for a single book (in dollars)
    */
   public static final double MAX_FINE_PER_BOOK = 50.00;

   /**
    * Fine multiplier for damaged books
    */
   public static final double DAMAGED_BOOK_FINE_MULTIPLIER = 2.0;

   /**
    * Fine for lost book (typically replacement cost)
    */
   public static final double LOST_BOOK_FINE = 75.00;

   /**
    * Maximum total fines before borrowing privileges suspended
    */
   public static final double MAX_OUTSTANDING_FINES = 100.00;

   // ==================== RESERVATION CONSTANTS ====================

   /**
    * Maximum number of active reservations per patron
    */
   public static final int MAX_RESERVATIONS_PER_PATRON = 3;

   /**
    * Hours a patron has to pick up a reserved book
    */
   public static final int RESERVATION_PICKUP_HOURS = 48;

   /**
    * Maximum days a reservation can be held in PENDING status
    */
   public static final int MAX_RESERVATION_PENDING_DAYS = 30;

   // ==================== PATRON CONSTANTS ====================

   /**
    * Minimum age to register as a patron
    */
   public static final int MIN_PATRON_AGE = 5;

   /**
    * Age threshold for senior patron status
    */
   public static final int SENIOR_AGE_THRESHOLD = 65;

   /**
    * Age threshold for child patron status
    */
   public static final int CHILD_AGE_THRESHOLD = 12;

   /**
    * Days before membership expiration to send reminder
    */
   public static final int MEMBERSHIP_EXPIRATION_REMINDER_DAYS = 30;

   /**
    * Default membership duration in years
    */
   public static final int DEFAULT_MEMBERSHIP_YEARS = 1;

   // ==================== BOOK CONSTANTS ====================

   /**
    * Minimum publication year (for validation)
    */
   public static final int MIN_PUBLICATION_YEAR = 1450; // Gutenberg's printing press

   /**
    * Maximum publication year (current year + 1 for pre-orders)
    */
   public static final int MAX_PUBLICATION_YEAR = 2027;

   /**
    * ISBN-10 length
    */
   public static final int ISBN_10_LENGTH = 10;

   /**
    * ISBN-13 length
    */
   public static final int ISBN_13_LENGTH = 13;

   /**
    * Maximum title length
    */
   public static final int MAX_TITLE_LENGTH = 255;

   /**
    * Maximum author name length
    */
   public static final int MAX_AUTHOR_LENGTH = 100;

   /**
    * Maximum genre name length
    */
   public static final int MAX_GENRE_LENGTH = 50;

   // ==================== BRANCH CONSTANTS ====================

   /**
    * Minimum number of books required to open a branch
    */
   public static final int MIN_BOOKS_PER_BRANCH = 100;

   /**
    * Maximum distance for inter-branch transfer (in km)
    */
   public static final double MAX_TRANSFER_DISTANCE_KM = 50.0;

   /**
    * Days required for inter-branch book transfer
    */
   public static final int TRANSFER_PROCESSING_DAYS = 3;

   // ==================== RECOMMENDATION CONSTANTS ====================

   /**
    * Number of recommendations to generate
    */
   public static final int DEFAULT_RECOMMENDATION_COUNT = 5;

   /**
    * Maximum recommendations to generate
    */
   public static final int MAX_RECOMMENDATION_COUNT = 20;

   /**
    * Minimum borrowing history required for recommendations
    */
   public static final int MIN_HISTORY_FOR_RECOMMENDATIONS = 3;

   /**
    * Weight for genre-based recommendations (0.0 to 1.0)
    */
   public static final double GENRE_RECOMMENDATION_WEIGHT = 0.6;

   /**
    * Weight for author-based recommendations (0.0 to 1.0)
    */
   public static final double AUTHOR_RECOMMENDATION_WEIGHT = 0.4;

   // ==================== VALIDATION CONSTANTS ====================

   /**
    * Minimum length for patron name
    */
   public static final int MIN_NAME_LENGTH = 2;

   /**
    * Maximum length for patron name
    */
   public static final int MAX_NAME_LENGTH = 100;

   /**
    * Phone number length (digits only)
    */
   public static final int PHONE_NUMBER_LENGTH = 10;

   /**
    * Maximum email length
    */
   public static final int MAX_EMAIL_LENGTH = 100;

   /**
    * Maximum address length
    */
   public static final int MAX_ADDRESS_LENGTH = 255;

   // ==================== SYSTEM CONSTANTS ====================

   /**
    * System name
    */
   public static final String SYSTEM_NAME = "Library Management System";

   /**
    * System version
    */
   public static final String SYSTEM_VERSION = "1.0.0";

   /**
    * Default date format
    */
   public static final String DATE_FORMAT = "yyyy-MM-dd";

   /**
    * Default datetime format
    */
   public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

   /**
    * Default timezone
    */
   public static final String DEFAULT_TIMEZONE = "UTC";

   /**
    * Currency symbol
    */
   public static final String CURRENCY_SYMBOL = "$";

   /**
    * Decimal places for currency
    */
   public static final int CURRENCY_DECIMAL_PLACES = 2;

   // ==================== LOGGING CONSTANTS ====================

   /**
    * Log file name
    */
   public static final String LOG_FILE_NAME = "library.log";

   /**
    * Maximum log file size in MB
    */
   public static final int MAX_LOG_FILE_SIZE_MB = 10;

   /**
    * Number of log files to keep
    */
   public static final int LOG_FILE_COUNT = 5;

   // ==================== SEARCH CONSTANTS ====================

   /**
    * Minimum com.library.search query length
    */
   public static final int MIN_SEARCH_QUERY_LENGTH = 1;

   /**
    * Maximum com.library.search results to return
    */
   public static final int MAX_SEARCH_RESULTS = 100;

   /**
    * Default number of com.library.search results per page
    */
   public static final int DEFAULT_RESULTS_PER_PAGE = 20;

   // ==================== ID GENERATION CONSTANTS ====================

   /**
    * Prefix for book ISBN (if generated internally)
    */
   public static final String BOOK_ID_PREFIX = "BK";

   /**
    * Prefix for patron IDs
    */
   public static final String PATRON_ID_PREFIX = "PAT";

   /**
    * Prefix for borrowing record IDs
    */
   public static final String RECORD_ID_PREFIX = "REC";

   /**
    * Prefix for reservation IDs
    */
   public static final String RESERVATION_ID_PREFIX = "RES";

   /**
    * Prefix for branch IDs
    */
   public static final String BRANCH_ID_PREFIX = "BR";

   /**
    * Length of generated ID (excluding prefix)
    */
   public static final int ID_LENGTH = 8;

   // ==================== NOTIFICATION CONSTANTS ====================

   /**
    * Days before due date to send reminder
    */
   public static final int DUE_DATE_REMINDER_DAYS = 2;

   /**
    * Days after overdue to send first notice
    */
   public static final int FIRST_OVERDUE_NOTICE_DAYS = 1;

   /**
    * Days after overdue to send second notice
    */
   public static final int SECOND_OVERDUE_NOTICE_DAYS = 7;

   /**
    * Days after overdue to send final notice
    */
   public static final int FINAL_OVERDUE_NOTICE_DAYS = 14;

   // ==================== HELPER METHODS ====================

   /**
    * Formats fine amount with currency symbol
    *
    * @param amount Fine amount
    * @return Formatted string (e.g., "$10.50")
    */
   public static String formatCurrency(double amount) {
      return String.format("%s%.2f", CURRENCY_SYMBOL, amount);
   }

   /**
    * Calculates fine amount for given days overdue
    *
    * @param daysOverdue Number of days overdue
    * @return Fine amount (capped at MAX_FINE_PER_BOOK)
    */
   public static double calculateFine(long daysOverdue) {
      if (daysOverdue <= GRACE_PERIOD_DAYS) {
         return 0.0;
      }

      double fine = (daysOverdue - GRACE_PERIOD_DAYS) * FINE_PER_DAY;
      return Math.min(fine, MAX_FINE_PER_BOOK);
   }

   /**
    * Checks if publication year is valid
    *
    * @param year Publication year
    * @return true if year is within valid range
    */
   public static boolean isValidPublicationYear(int year) {
      return year >= MIN_PUBLICATION_YEAR && year <= MAX_PUBLICATION_YEAR;
   }

   /**
    * Validates ISBN length
    *
    * @param isbn ISBN string
    * @return true if ISBN has valid length
    */
   public static boolean isValidISBNLength(String isbn) {
      if (isbn == null) {
         return false;
      }
      String cleaned = isbn.replaceAll("[^0-9X]", "");
      return cleaned.length() == ISBN_10_LENGTH || cleaned.length() == ISBN_13_LENGTH;
   }

   /**
    * Gets the current year
    *
    * @return Current year
    */
   public static int getCurrentYear() {
      return java.time.Year.now().getValue();
   }
}