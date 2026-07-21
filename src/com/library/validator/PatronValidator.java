package com.library.validator;

import com.library.model.Patron;
import com.library.constants.ErrorMessages;
import com.library.constants.LibraryConstants;
import com.library.exception.ValidationException;

import java.util.regex.Pattern;

/**
 * Validator for Patron entity
 *
 * Design Principles Applied:
 * - Single Responsibility: Only validates Patron objects
 * - Separation of Concerns: Validation logic separated from business logic
 * - Reusability: Common validation methods can be used across the application
 *
 * @author Sanu-Kumar
 */
public final class PatronValidator {

   // Regular expression patterns for validation
   private static final Pattern EMAIL_PATTERN = Pattern.compile(
           "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
   );

   private static final Pattern PHONE_PATTERN = Pattern.compile(
           "^\\d{10}$" // Exactly 10 digits
   );

   private static final Pattern NAME_PATTERN = Pattern.compile(
           "^[a-zA-Z\\s'-]+$" // Letters, spaces, hyphens, apostrophes
   );

   // Private constructor prevents instantiation
   private PatronValidator() {
      throw new AssertionError("Cannot instantiate com.library.validator class");
   }

   /**
    * Validates all fields of a Patron object
    *
    * @param patron Patron object to validate
    * @throws ValidationException if any validation fails
    */
   public static void validate(Patron patron) {
      if (patron == null) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "patron")
         );
      }

      validatePatronId(patron.getPatronId());
      validateName(patron.getName());
      validateEmail(patron.getEmail());
      validatePhone(patron.getPhone());

      // Optional fields
      if (patron.getAddress() != null && !patron.getAddress().trim().isEmpty()) {
         validateAddress(patron.getAddress());
      }
   }

   /**
    * Validates patron ID
    *
    * @param patronId Patron ID to validate
    * @throws ValidationException if patron ID is invalid
    */
   public static void validatePatronId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.PATRON_ID_REQUIRED);
      }
   }

   /**
    * Validates patron name
    *
    * @param name Name to validate
    * @throws ValidationException if name is invalid
    */
   public static void validateName(String name) {
      if (name == null || name.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.PATRON_NAME_REQUIRED);
      }

      String trimmedName = name.trim();

      if (trimmedName.length() < LibraryConstants.MIN_NAME_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.PATRON_NAME_TOO_SHORT,
                         LibraryConstants.MIN_NAME_LENGTH
                 )
         );
      }

      if (trimmedName.length() > LibraryConstants.MAX_NAME_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.PATRON_NAME_TOO_LONG,
                         LibraryConstants.MAX_NAME_LENGTH
                 )
         );
      }

      if (!NAME_PATTERN.matcher(trimmedName).matches()) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.INVALID_ARGUMENT, "name")
         );
      }
   }

   /**
    * Validates email address
    *
    * @param email Email to validate
    * @throws ValidationException if email is invalid
    */
   public static void validateEmail(String email) {
      if (email == null || email.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.PATRON_EMAIL_REQUIRED);
      }

      String trimmedEmail = email.trim();

      if (trimmedEmail.length() > LibraryConstants.MAX_EMAIL_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.INVALID_EMAIL, email)
         );
      }

      if (!EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.INVALID_EMAIL, email)
         );
      }
   }

   /**
    * Validates phone number
    *
    * @param phone Phone number to validate
    * @throws ValidationException if phone is invalid
    */
   public static void validatePhone(String phone) {
      if (phone == null || phone.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.PATRON_PHONE_REQUIRED);
      }

      // Remove common formatting characters
      String cleanedPhone = phone.replaceAll("[\\s()-]", "");

      if (!PHONE_PATTERN.matcher(cleanedPhone).matches()) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.INVALID_PHONE, phone)
         );
      }
   }

   /**
    * Validates address
    *
    * @param address Address to validate
    * @throws ValidationException if address is invalid
    */
   public static void validateAddress(String address) {
      if (address != null && address.length() > LibraryConstants.MAX_ADDRESS_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(
                         "Address exceeds maximum length of %d characters",
                         LibraryConstants.MAX_ADDRESS_LENGTH
                 )
         );
      }
   }

   /**
    * Validates patron for borrowing operation
    *
    * @param patron Patron to validate
    * @throws ValidationException if patron cannot borrow
    */
   public static void validateForBorrowing(Patron patron) {
      if (patron == null) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "patron")
         );
      }

      if (!patron.isActive()) {
         throw new ValidationException(ErrorMessages.PATRON_INACTIVE);
      }

      if (!patron.canBorrowMoreBooks()) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.PATRON_MAX_BOOKS_REACHED,
                         patron.getMaxBooksAllowed()
                 )
         );
      }
   }

   /**
    * Cleans and formats phone number
    * Removes all formatting and returns digits only
    *
    * @param phone Phone number to clean
    * @return Cleaned phone number (digits only)
    */
   public static String cleanPhone(String phone) {
      if (phone == null) {
         return "";
      }
      return phone.replaceAll("[^0-9]", "");
   }

   /**
    * Formats phone number to standard format: (XXX) XXX-XXXX
    *
    * @param phone Phone number to format
    * @return Formatted phone number
    */
   public static String formatPhone(String phone) {
      String cleaned = cleanPhone(phone);

      if (cleaned.length() == LibraryConstants.PHONE_NUMBER_LENGTH) {
         return String.format("(%s) %s-%s",
                 cleaned.substring(0, 3),
                 cleaned.substring(3, 6),
                 cleaned.substring(6, 10)
         );
      }

      return phone; // Return original if invalid length
   }

   /**
    * Validates email format without throwing com.library.exception
    *
    * @param email Email to validate
    * @return true if email is valid, false otherwise
    */
   public static boolean isValidEmail(String email) {
      if (email == null || email.trim().isEmpty()) {
         return false;
      }
      return EMAIL_PATTERN.matcher(email.trim()).matches();
   }

   /**
    * Validates phone format without throwing com.library.exception
    *
    * @param phone Phone to validate
    * @return true if phone is valid, false otherwise
    */
   public static boolean isValidPhone(String phone) {
      if (phone == null || phone.trim().isEmpty()) {
         return false;
      }
      String cleaned = cleanPhone(phone);
      return PHONE_PATTERN.matcher(cleaned).matches();
   }

   /**
    * Checks if a patron is valid without throwing com.library.exception
    *
    * @param patron Patron to check
    * @return true if patron is valid, false otherwise
    */
   public static boolean isValid(Patron patron) {
      try {
         validate(patron);
         return true;
      } catch (ValidationException e) {
         return false;
      }
   }
}