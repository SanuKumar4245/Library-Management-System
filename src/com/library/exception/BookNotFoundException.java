package com.library.exception;

/**
 * Exception thrown when a requested book cannot be found
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles book not found scenarios only
 * - Specific Exception Type: Allows targeted com.library.exception handling
 * - Clear Communication: Indicates exactly what was not found
 *
 * This com.library.exception is thrown by repositories and services when attempting to
 * access a book that doesn't exist in the system.
 *
 * @author Sanu-Kumar
 */
public class BookNotFoundException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String isbn;

   /**
    * Constructs a new BookNotFoundException with the specified message
    *
    * @param message Detailed error message
    */
   public BookNotFoundException(String message) {
      super(message);
   }

   /**
    * Constructs a new BookNotFoundException with message and cause
    *
    * @param message Detailed error message
    * @param cause The underlying cause
    */
   public BookNotFoundException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new BookNotFoundException with ISBN information
    *
    * @param message Detailed error message
    * @param isbn ISBN of the book that was not found
    */
   public BookNotFoundException(String message, String isbn) {
      super(message);
      this.isbn = isbn;
   }

   /**
    * Gets the ISBN of the book that was not found
    *
    * @return ISBN, or null if not set
    */
   public String getIsbn() {
      return isbn;
   }

   /**
    * Sets the ISBN
    *
    * @param isbn ISBN of the book
    */
   public void setIsbn(String isbn) {
      this.isbn = isbn;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (isbn != null) {
         sb.append(" [ISBN: ").append(isbn).append("]");
      }

      return sb.toString();
   }
}