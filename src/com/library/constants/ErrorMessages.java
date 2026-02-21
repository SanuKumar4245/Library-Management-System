package com.library.constants;
/**
 * Central com.library.repository for all error messages in the library system
 *
 * Design Principles Applied:
 * - Single Responsibility: Centralized error message management
 * - DRY: Avoids duplicate error message strings
 * - Maintainability: Easy to update messages and support internationalization
 * - Consistency: Ensures uniform error messages across the application
 *
 * Note: This class cannot be instantiated or extended
 *
 * @author Sanu-Kumar
 */
public final class ErrorMessages {

   // Private constructor prevents instantiation
   private ErrorMessages() {
      throw new AssertionError("Cannot instantiate error messages class");
   }

   // ==================== BOOK ERROR MESSAGES ====================

   public static final String BOOK_NOT_FOUND = "Book not found with ISBN: %s";
   public static final String BOOK_ALREADY_EXISTS = "Book with ISBN %s already exists";
   public static final String BOOK_NOT_AVAILABLE = "Book '%s' is currently not available";
   public static final String BOOK_ALREADY_BORROWED = "Book is already checked out by another patron";
   public static final String INVALID_ISBN = "Invalid ISBN format: %s";
   public static final String ISBN_REQUIRED = "ISBN is required and cannot be null or empty";
   public static final String TITLE_REQUIRED = "Book title is required and cannot be null or empty";
   public static final String AUTHOR_REQUIRED = "Book author is required and cannot be null or empty";
   public static final String INVALID_PUBLICATION_YEAR = "Invalid publication year: %d. Must be between %d and %d";
   public static final String TITLE_TOO_LONG = "Book title exceeds maximum length of %d characters";
   public static final String AUTHOR_TOO_LONG = "Author name exceeds maximum length of %d characters";
   public static final String GENRE_TOO_LONG = "Genre name exceeds maximum length of %d characters";
   public static final String BOOK_ALREADY_RETURNED = "Book has already been returned";
   public static final String BOOK_DAMAGED = "Book is marked as damaged and cannot be borrowed";
   public static final String BOOK_LOST = "Book is marked as lost";
   public static final String BOOK_WITHDRAWN = "Book has been withdrawn from circulation";

   // ==================== PATRON ERROR MESSAGES ====================

   public static final String PATRON_NOT_FOUND = "Patron not found with ID: %s";
   public static final String PATRON_ALREADY_EXISTS = "Patron with ID %s already exists";
   public static final String PATRON_ID_REQUIRED = "Patron ID is required and cannot be null or empty";
   public static final String PATRON_NAME_REQUIRED = "Patron name is required and cannot be null or empty";
   public static final String PATRON_EMAIL_REQUIRED = "Patron email is required and cannot be null or empty";
   public static final String PATRON_PHONE_REQUIRED = "Patron phone number is required";
   public static final String INVALID_EMAIL = "Invalid email format: %s";
   public static final String INVALID_PHONE = "Invalid phone number format: %s. Must be 10 digits";
   public static final String PATRON_NAME_TOO_SHORT = "Patron name must be at least %d characters";
   public static final String PATRON_NAME_TOO_LONG = "Patron name exceeds maximum length of %d characters";
   public static final String PATRON_INACTIVE = "Patron account is inactive. Please contact the library";
   public static final String PATRON_SUSPENDED = "Patron account is suspended due to outstanding fines";
   public static final String PATRON_MAX_BOOKS_REACHED = "Patron has reached the maximum borrowing limit of %d books";
   public static final String PATRON_HAS_OVERDUE_BOOKS = "Patron has overdue books and cannot borrow more";
   public static final String PATRON_OUTSTANDING_FINES = "Patron has outstanding fines of %s. Please pay to continue borrowing";
   public static final String PATRON_UNDERAGE = "Patron must be at least %d years old to register";

   // ==================== BORROWING RECORD ERROR MESSAGES ====================

   public static final String RECORD_NOT_FOUND = "Borrowing record not found with ID: %s";
   public static final String RECORD_ALREADY_EXISTS = "Borrowing record with ID %s already exists";
   public static final String RECORD_ID_REQUIRED = "Record ID is required and cannot be null or empty";
   public static final String INVALID_CHECKOUT_DATE = "Checkout date cannot be in the future";
   public static final String INVALID_DUE_DATE = "Due date must be after checkout date";
   public static final String INVALID_RETURN_DATE = "Return date cannot be before checkout date";
   public static final String RECORD_ALREADY_RETURNED = "This borrowing record has already been marked as returned";
   public static final String CANNOT_RENEW_OVERDUE = "Cannot renew overdue books. Please return first";
   public static final String MAX_RENEWALS_REACHED = "Maximum renewal limit of %d has been reached";
   public static final String RECORD_HAS_RESERVATION = "Cannot renew. Book has pending reservations";

   // ==================== RESERVATION ERROR MESSAGES ====================

   public static final String RESERVATION_NOT_FOUND = "Reservation not found with ID: %s";
   public static final String RESERVATION_ALREADY_EXISTS = "Active reservation already exists for this book";
   public static final String RESERVATION_ID_REQUIRED = "Reservation ID is required and cannot be null or empty";
   public static final String MAX_RESERVATIONS_REACHED = "Patron has reached maximum active reservations limit of %d";
   public static final String CANNOT_RESERVE_AVAILABLE_BOOK = "Cannot reserve a book that is currently available";
   public static final String RESERVATION_EXPIRED = "Reservation has expired";
   public static final String RESERVATION_CANCELLED = "Reservation has been cancelled";
   public static final String RESERVATION_ALREADY_FULFILLED = "Reservation has already been fulfilled";
   public static final String INVALID_RESERVATION_STATUS = "Invalid reservation status: %s";
   public static final String CANNOT_CANCEL_FULFILLED_RESERVATION = "Cannot cancel a fulfilled reservation";
   public static final String RESERVATION_NOT_READY = "Reserved book is not yet ready for pickup";

   // ==================== BRANCH ERROR MESSAGES ====================

   public static final String BRANCH_NOT_FOUND = "Library branch not found with ID: %s";
   public static final String BRANCH_ALREADY_EXISTS = "Branch with ID %s already exists";
   public static final String BRANCH_ID_REQUIRED = "Branch ID is required and cannot be null or empty";
   public static final String BRANCH_NAME_REQUIRED = "Branch name is required and cannot be null or empty";
   public static final String BRANCH_ADDRESS_REQUIRED = "Branch address is required and cannot be null or empty";
   public static final String BRANCH_CLOSED = "Branch is currently closed";
   public static final String BOOK_NOT_AT_BRANCH = "Book is not available at branch: %s";
   public static final String TRANSFER_SAME_BRANCH = "Cannot transfer book to the same branch";
   public static final String TRANSFER_DISTANCE_TOO_FAR = "Transfer distance exceeds maximum of %.1f km";
   public static final String INSUFFICIENT_BOOKS_FOR_BRANCH = "Branch requires minimum of %d books to operate";

   // ==================== SEARCH ERROR MESSAGES ====================

   public static final String INVALID_SEARCH_TYPE = "Invalid com.library.search type: %s";
   public static final String SEARCH_QUERY_REQUIRED = "Search query is required and cannot be null or empty";
   public static final String SEARCH_QUERY_TOO_SHORT = "Search query must be at least %d characters";
   public static final String NO_SEARCH_RESULTS = "No books found matching com.library.search criteria";
   public static final String SEARCH_STRATEGY_NOT_SET = "Search strategy has not been set";

   // ==================== VALIDATION ERROR MESSAGES ====================

   public static final String NULL_ARGUMENT = "Argument '%s' cannot be null";
   public static final String EMPTY_STRING = "Field '%s' cannot be empty";
   public static final String INVALID_ARGUMENT = "Invalid argument: %s";
   public static final String INVALID_OPERATION = "Invalid operation: %s";
   public static final String VALIDATION_FAILED = "Validation failed: %s";
   public static final String FIELD_REQUIRED = "Field '%s' is required";
   public static final String VALUE_OUT_OF_RANGE = "Value %s is out of valid range [%s, %s]";
   public static final String NEGATIVE_VALUE_NOT_ALLOWED = "Field '%s' cannot be negative";
   public static final String INVALID_DATE_FORMAT = "Invalid date format: %s. Expected format: %s";

   // ==================== SYSTEM ERROR MESSAGES ====================

   public static final String SYSTEM_ERROR = "An unexpected system error occurred: %s";
   public static final String DATABASE_ERROR = "Database operation failed: %s";
   public static final String IO_ERROR = "Input/Output error: %s";
   public static final String CONFIGURATION_ERROR = "Configuration error: %s";
   public static final String LOGGING_ERROR = "Failed to initialize logging: %s";
   public static final String INITIALIZATION_ERROR = "System initialization failed: %s";

   // ==================== FINE ERROR MESSAGES ====================

   public static final String NEGATIVE_FINE = "Fine amount cannot be negative";
   public static final String FINE_EXCEEDS_MAXIMUM = "Fine amount exceeds maximum allowed: %s";
   public static final String INVALID_FINE_CALCULATION = "Unable to calculate fine: %s";

   // ==================== OBSERVER PATTERN ERROR MESSAGES ====================

   public static final String OBSERVER_NULL = "Observer cannot be null";
   public static final String OBSERVER_ALREADY_ATTACHED = "Observer is already attached";
   public static final String OBSERVER_NOT_ATTACHED = "Observer is not attached";
   public static final String NOTIFICATION_FAILED = "Failed to notify com.library.observer: %s";

   // ==================== STRATEGY PATTERN ERROR MESSAGES ====================

   public static final String STRATEGY_NULL = "Strategy cannot be null";
   public static final String STRATEGY_NOT_INITIALIZED = "Strategy has not been initialized";

   // ==================== HELPER METHODS ====================

   /**
    * Formats error message with single parameter
    *
    * @param template Error message template
    * @param param Parameter to insert
    * @return Formatted error message
    */
   public static String format(String template, Object param) {
      return String.format(template, param);
   }

   /**
    * Formats error message with multiple parameters
    *
    * @param template Error message template
    * @param params Parameters to insert
    * @return Formatted error message
    */
   public static String format(String template, Object... params) {
      return String.format(template, params);
   }

   /**
    * Creates a not found error message
    *
    * @param entityType Type of entity (e.g., "Book", "Patron")
    * @param id ID of the entity
    * @return Formatted error message
    */
   public static String notFound(String entityType, String id) {
      return String.format("%s not found with ID: %s", entityType, id);
   }

   /**
    * Creates an already exists error message
    *
    * @param entityType Type of entity (e.g., "Book", "Patron")
    * @param id ID of the entity
    * @return Formatted error message
    */
   public static String alreadyExists(String entityType, String id) {
      return String.format("%s with ID %s already exists", entityType, id);
   }

   /**
    * Creates a required field error message
    *
    * @param fieldName Name of the required field
    * @return Formatted error message
    */
   public static String required(String fieldName) {
      return String.format("Field '%s' is required", fieldName);
   }

   /**
    * Creates an invalid format error message
    *
    * @param fieldName Name of the field
    * @param value Invalid value
    * @return Formatted error message
    */
   public static String invalidFormat(String fieldName, String value) {
      return String.format("Invalid %s format: %s", fieldName, value);
   }
}