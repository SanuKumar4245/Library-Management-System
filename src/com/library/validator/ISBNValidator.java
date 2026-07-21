package com.library.validator;

import com.library.constants.ErrorMessages;
import com.library.constants.LibraryConstants;
import com.library.exception.ValidationException;

/**
 * Validator for ISBN (International Standard Book Number)
 * Supports both ISBN-10 and ISBN-13 formats
 *
 * Design Principles Applied:
 * - Single Responsibility: Only validates ISBN
 * - Separation of Concerns: ISBN validation logic isolated
 * - DRY: Reusable validation logic
 *
 * ISBN-10 format: 10 digits with optional hyphens (last digit can be X)
 * ISBN-13 format: 13 digits with optional hyphens
 *
 * @author Sanu-Kumar
 */
public final class ISBNValidator {

   // Private constructor prevents instantiation
   private ISBNValidator() {
      throw new AssertionError("Cannot instantiate com.library.validator class");
   }

   /**
    * Validates ISBN format (both ISBN-10 and ISBN-13)
    *
    * @param isbn ISBN string to validate
    * @return true if valid, false otherwise
    */
   public static boolean isValid(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         return false;
      }

      // Remove hyphens, spaces, and normalize
      String cleanedISBN = cleanISBN(isbn);

      // Check length
      if (cleanedISBN.length() == LibraryConstants.ISBN_10_LENGTH) {
         return isValidISBN10(cleanedISBN);
      } else if (cleanedISBN.length() == LibraryConstants.ISBN_13_LENGTH) {
         return isValidISBN13(cleanedISBN);
      }

      return false;
   }

   /**
    * Validates ISBN and throws com.library.exception if invalid
    *
    * @param isbn ISBN string to validate
    * @throws ValidationException if ISBN is invalid
    */
   public static void validate(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.ISBN_REQUIRED);
      }

      if (!isValid(isbn)) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.INVALID_ISBN, isbn)
         );
      }
   }

   /**
    * Validates ISBN-10 format and checksum
    *
    * Algorithm:
    * - Multiply each of the first 9 digits by position (10, 9, 8, ..., 2)
    * - Sum all products
    * - Calculate check digit: (11 - (sum % 11)) % 11
    * - If check digit is 10, it's represented as 'X'
    *
    * @param isbn10 Cleaned ISBN-10 string (10 characters)
    * @return true if valid ISBN-10
    */
   private static boolean isValidISBN10(String isbn10) {
      if (isbn10.length() != LibraryConstants.ISBN_10_LENGTH) {
         return false;
      }

      try {
         int sum = 0;
         for (int i = 0; i < 9; i++) {
            char c = isbn10.charAt(i);
            if (!Character.isDigit(c)) {
               return false;
            }
            int digit = Character.getNumericValue(c);
            sum += digit * (10 - i);
         }

         // Check the last character (check digit)
         char checkChar = isbn10.charAt(9);
         int checkDigit;

         if (checkChar == 'X' || checkChar == 'x') {
            checkDigit = 10;
         } else if (Character.isDigit(checkChar)) {
            checkDigit = Character.getNumericValue(checkChar);
         } else {
            return false;
         }

         sum += checkDigit;

         // Valid if sum is divisible by 11
         return sum % 11 == 0;

      } catch (Exception e) {
         return false;
      }
   }

   /**
    * Validates ISBN-13 format and checksum
    *
    * Algorithm:
    * - Multiply each digit alternately by 1 and 3
    * - Sum all products
    * - Calculate check digit: (10 - (sum % 10)) % 10
    *
    * @param isbn13 Cleaned ISBN-13 string (13 digits)
    * @return true if valid ISBN-13
    */
   private static boolean isValidISBN13(String isbn13) {
      if (isbn13.length() != LibraryConstants.ISBN_13_LENGTH) {
         return false;
      }

      try {
         int sum = 0;
         for (int i = 0; i < 12; i++) {
            char c = isbn13.charAt(i);
            if (!Character.isDigit(c)) {
               return false;
            }
            int digit = Character.getNumericValue(c);
            // Multiply by 1 or 3 alternately
            sum += digit * (i % 2 == 0 ? 1 : 3);
         }

         // Check the last digit (check digit)
         char checkChar = isbn13.charAt(12);
         if (!Character.isDigit(checkChar)) {
            return false;
         }
         int checkDigit = Character.getNumericValue(checkChar);

         int calculatedCheck = (10 - (sum % 10)) % 10;

         return checkDigit == calculatedCheck;

      } catch (Exception e) {
         return false;
      }
   }

   /**
    * Cleans ISBN by removing hyphens, spaces, and converting to uppercase
    *
    * @param isbn Raw ISBN string
    * @return Cleaned ISBN string
    */
   public static String cleanISBN(String isbn) {
      if (isbn == null) {
         return "";
      }
      // Remove all non-alphanumeric characters except X
      return isbn.replaceAll("[^0-9Xx]", "").toUpperCase();
   }

   /**
    * Formats ISBN with standard hyphenation
    * ISBN-10: X-XXX-XXXXX-X
    * ISBN-13: XXX-X-XXX-XXXXX-X
    *
    * @param isbn ISBN string (cleaned or raw)
    * @return Formatted ISBN string
    */
   public static String formatISBN(String isbn) {
      String cleaned = cleanISBN(isbn);

      if (cleaned.length() == LibraryConstants.ISBN_10_LENGTH) {
         // Format: X-XXX-XXXXX-X
         return String.format("%s-%s-%s-%s",
                 cleaned.substring(0, 1),
                 cleaned.substring(1, 4),
                 cleaned.substring(4, 9),
                 cleaned.substring(9, 10)
         );
      } else if (cleaned.length() == LibraryConstants.ISBN_13_LENGTH) {
         // Format: XXX-X-XXX-XXXXX-X
         return String.format("%s-%s-%s-%s-%s",
                 cleaned.substring(0, 3),
                 cleaned.substring(3, 4),
                 cleaned.substring(4, 7),
                 cleaned.substring(7, 12),
                 cleaned.substring(12, 13)
         );
      }

      return isbn; // Return original if invalid length
   }

   /**
    * Checks if ISBN is ISBN-10 format
    *
    * @param isbn ISBN string
    * @return true if ISBN-10
    */
   public static boolean isISBN10(String isbn) {
      String cleaned = cleanISBN(isbn);
      return cleaned.length() == LibraryConstants.ISBN_10_LENGTH;
   }

   /**
    * Checks if ISBN is ISBN-13 format
    *
    * @param isbn ISBN string
    * @return true if ISBN-13
    */
   public static boolean isISBN13(String isbn) {
      String cleaned = cleanISBN(isbn);
      return cleaned.length() == LibraryConstants.ISBN_13_LENGTH;
   }

   /**
    * Converts ISBN-10 to ISBN-13
    * Adds 978 prefix and recalculates check digit
    *
    * @param isbn10 ISBN-10 string
    * @return ISBN-13 string
    * @throws ValidationException if input is not valid ISBN-10
    */
   public static String convertISBN10ToISBN13(String isbn10) {
      validate(isbn10);

      String cleaned = cleanISBN(isbn10);
      if (cleaned.length() != LibraryConstants.ISBN_10_LENGTH) {
         throw new ValidationException("Not a valid ISBN-10: " + isbn10);
      }

      // Add 978 prefix and remove check digit
      String isbn13Base = "978" + cleaned.substring(0, 9);

      // Calculate new check digit for ISBN-13
      int sum = 0;
      for (int i = 0; i < 12; i++) {
         int digit = Character.getNumericValue(isbn13Base.charAt(i));
         sum += digit * (i % 2 == 0 ? 1 : 3);
      }

      int checkDigit = (10 - (sum % 10)) % 10;

      return isbn13Base + checkDigit;
   }
}