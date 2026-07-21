package com.library.validator;

import com.library.model.Book;
import com.library.constants.ErrorMessages;
import com.library.constants.LibraryConstants;
import com.library.exception.ValidationException;

import java.time.Year;

/**
 * Validator for Book entity
 *
 * Design Principles Applied:
 * - Single Responsibility: Only validates Book objects
 * - Separation of Concerns: Validation logic separated from business logic
 * - Open/Closed Principle: Easy to add new validation rules
 *
 * @author Sanu-Kumar
 */
public final class BookValidator {

   // Private constructor prevents instantiation
   private BookValidator() {
      throw new AssertionError("Cannot instantiate com.library.validator class");
   }

   /**
    * Validates all fields of a Book object
    *
    * @param book Book object to validate
    * @throws ValidationException if any validation fails
    */
   public static void validate(Book book) {
      if (book == null) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "book")
         );
      }

      validateISBN(book.getIsbn());
      validateTitle(book.getTitle());
      validateAuthor(book.getAuthor());
      validatePublicationYear(book.getPublicationYear());
      validateGenre(book.getGenre());
   }

   /**
    * Validates book ISBN
    *
    * @param isbn ISBN to validate
    * @throws ValidationException if ISBN is invalid
    */
   public static void validateISBN(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.ISBN_REQUIRED);
      }

      ISBNValidator.validate(isbn);
   }

   /**
    * Validates book title
    *
    * @param title Title to validate
    * @throws ValidationException if title is invalid
    */
   public static void validateTitle(String title) {
      if (title == null || title.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.TITLE_REQUIRED);
      }

      if (title.trim().length() > LibraryConstants.MAX_TITLE_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.TITLE_TOO_LONG,
                         LibraryConstants.MAX_TITLE_LENGTH
                 )
         );
      }
   }

   /**
    * Validates book author
    *
    * @param author Author name to validate
    * @throws ValidationException if author is invalid
    */
   public static void validateAuthor(String author) {
      if (author == null || author.trim().isEmpty()) {
         throw new ValidationException(ErrorMessages.AUTHOR_REQUIRED);
      }

      if (author.trim().length() > LibraryConstants.MAX_AUTHOR_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.AUTHOR_TOO_LONG,
                         LibraryConstants.MAX_AUTHOR_LENGTH
                 )
         );
      }
   }

   /**
    * Validates publication year
    *
    * @param year Publication year to validate
    * @throws ValidationException if year is invalid
    */
   public static void validatePublicationYear(int year) {
      int currentYear = Year.now().getValue();
      int maxYear = currentYear + 1; // Allow next year for pre-orders

      if (year < LibraryConstants.MIN_PUBLICATION_YEAR || year > maxYear) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.INVALID_PUBLICATION_YEAR,
                         year,
                         LibraryConstants.MIN_PUBLICATION_YEAR,
                         maxYear
                 )
         );
      }
   }

   /**
    * Validates book genre
    *
    * @param genre Genre to validate
    * @throws ValidationException if genre is invalid
    */
   public static void validateGenre(String genre) {
      if (genre != null && genre.trim().length() > LibraryConstants.MAX_GENRE_LENGTH) {
         throw new ValidationException(
                 ErrorMessages.format(
                         ErrorMessages.GENRE_TOO_LONG,
                         LibraryConstants.MAX_GENRE_LENGTH
                 )
         );
      }
   }

   /**
    * Validates book for checkout operation
    *
    * @param book Book to validate for checkout
    * @throws ValidationException if book cannot be checked out
    */
   public static void validateForCheckout(Book book) {
      if (book == null) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "book")
         );
      }

      if (!book.isAvailable()) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.BOOK_NOT_AVAILABLE, book.getTitle())
         );
      }
   }

   /**
    * Validates book for return operation
    *
    * @param book Book to validate for return
    * @throws ValidationException if book cannot be returned
    */
   public static void validateForReturn(Book book) {
      if (book == null) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "book")
         );
      }

      if (book.isAvailable()) {
         throw new ValidationException(ErrorMessages.BOOK_ALREADY_RETURNED);
      }
   }

   /**
    * Checks if a book is valid without throwing com.library.exception
    *
    * @param book Book to check
    * @return true if book is valid, false otherwise
    */
   public static boolean isValid(Book book) {
      try {
         validate(book);
         return true;
      } catch (ValidationException e) {
         return false;
      }
   }
}