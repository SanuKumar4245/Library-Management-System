package com.library.model;

import java.util.Objects;

/**
 * Represents a Book in the library system
 *
 * Design Principles Applied:
 * - Encapsulation: Private fields with public getters/setters
 * - Immutability: ISBN is final (unique identifier shouldn't change)
 * - Single Responsibility: Only represents book data
 *
 * @author Sanu-Kumar
 */
public class Book {
   private final String isbn; // Immutable unique identifier
   private String title;
   private String author;
   private int publicationYear;
   private String genre;
   private boolean isAvailable;
   private String currentBorrowerId; // null if available
   private String branchId; // For multi-branch support

   /**
    * Constructor for creating a new Book
    *
    * @param isbn Unique ISBN identifier
    * @param title Book title
    * @param author Book author
    * @param publicationYear Year of publication
    */
   public Book(String isbn, String title, String author, int publicationYear) {
      this.isbn = isbn;
      this.title = title;
      this.author = author;
      this.publicationYear = publicationYear;
      this.isAvailable = true; // New books are available by default
      this.currentBorrowerId = null;
      this.genre = "General"; // Default genre
   }

   /**
    * Full constructor with all fields
    */
   public Book(String isbn, String title, String author, int publicationYear,
               String genre, String branchId) {
      this.isbn = isbn;
      this.title = title;
      this.author = author;
      this.publicationYear = publicationYear;
      this.genre = genre;
      this.branchId = branchId;
      this.isAvailable = true;
      this.currentBorrowerId = null;
   }

   // Getters
   public String getIsbn() {
      return isbn;
   }

   public String getTitle() {
      return title;
   }

   public String getAuthor() {
      return author;
   }

   public int getPublicationYear() {
      return publicationYear;
   }

   public String getGenre() {
      return genre;
   }

   public boolean isAvailable() {
      return isAvailable;
   }

   public String getCurrentBorrowerId() {
      return currentBorrowerId;
   }

   public String getBranchId() {
      return branchId;
   }

   // Setters
   public void setTitle(String title) {
      this.title = title;
   }

   public void setAuthor(String author) {
      this.author = author;
   }

   public void setPublicationYear(int publicationYear) {
      this.publicationYear = publicationYear;
   }

   public void setGenre(String genre) {
      this.genre = genre;
   }

   public void setAvailable(boolean available) {
      isAvailable = available;
   }

   public void setCurrentBorrowerId(String currentBorrowerId) {
      this.currentBorrowerId = currentBorrowerId;
   }

   public void setBranchId(String branchId) {
      this.branchId = branchId;
   }

   /**
    * Business method to checkout this book
    * Encapsulates the logic for making a book unavailable
    *
    * @param borrowerId The ID of the patron borrowing the book
    */
   public void checkout(String borrowerId) {
      this.isAvailable = false;
      this.currentBorrowerId = borrowerId;
   }

   /**
    * Business method to return this book
    * Encapsulates the logic for making a book available
    */
   public void returnBook() {
      this.isAvailable = true;
      this.currentBorrowerId = null;
   }

   /**
    * Equals method based on ISBN (unique identifier)
    * Two books are equal if they have the same ISBN
    */
   @Override
   public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      Book book = (Book) o;
      return Objects.equals(isbn, book.isbn);
   }

   /**
    * HashCode based on ISBN
    * Ensures consistent hashing for use in HashMaps and HashSets
    */
   @Override
   public int hashCode() {
      return Objects.hash(isbn);
   }

   /**
    * String representation of the book
    * Useful for logging and debugging
    */
   @Override
   public String toString() {
      return "Book{" +
              "isbn='" + isbn + '\'' +
              ", title='" + title + '\'' +
              ", author='" + author + '\'' +
              ", publicationYear=" + publicationYear +
              ", genre='" + genre + '\'' +
              ", isAvailable=" + isAvailable +
              ", currentBorrowerId='" + currentBorrowerId + '\'' +
              ", branchId='" + branchId + '\'' +
              '}';
   }
}