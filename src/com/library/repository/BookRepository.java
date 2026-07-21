package com.library.repository;


import com.library.model.Book;
import com.library.exception.BookNotFoundException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for Book entity - handles all data access operations for books
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles book data access
 * - Repository Pattern: Abstracts data storage implementation
 * - Separation of Concerns: Data access separated from business logic
 * - Thread-Safe: Uses ConcurrentHashMap for concurrent access
 *
 * This implementation uses in-memory storage (HashMap)
 * Can be easily replaced with database implementation later
 *
 * @author Sanu-Kumar
 */
public class BookRepository {

   // In-memory storage: ISBN -> Book
   // ConcurrentHashMap for thread-safety
   private final Map<String, Book> books;

   /**
    * Constructor - initializes the com.library.repository
    */
   public BookRepository() {
      this.books = new ConcurrentHashMap<>();
      Logger.info("BookRepository", "Repository initialized");
   }

   /**
    * Saves a book to the com.library.repository
    * If book with same ISBN exists, it will be replaced
    *
    * @param book Book to save
    * @throws IllegalArgumentException if book is null or ISBN is null
    */
   public void save(Book book) {
      if (book == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "book")
         );
      }

      if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.ISBN_REQUIRED);
      }

      books.put(book.getIsbn(), book);
      Logger.info("BookRepository", "Book saved: " + book.getIsbn());
   }

   /**
    * Finds a book by ISBN
    *
    * @param isbn ISBN to com.library.search for
    * @return Book object
    * @throws BookNotFoundException if book not found
    */
   public Book findByIsbn(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.ISBN_REQUIRED);
      }

      Book book = books.get(isbn);
      if (book == null) {
         Logger.warning("BookRepository", "Book not found: " + isbn);
         throw new BookNotFoundException(
                 ErrorMessages.format(ErrorMessages.BOOK_NOT_FOUND, isbn),
                 isbn
         );
      }

      return book;
   }

   /**
    * Finds a book by ISBN, returns Optional
    *
    * @param isbn ISBN to com.library.search for
    * @return Optional containing book if found, empty otherwise
    */
   public Optional<Book> findByIsbnOptional(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         return Optional.empty();
      }
      return Optional.ofNullable(books.get(isbn));
   }

   /**
    * Finds all books in the com.library.repository
    *
    * @return List of all books (defensive copy)
    */
   public List<Book> findAll() {
      return new ArrayList<>(books.values());
   }

   /**
    * Finds books by title (partial match, case-insensitive)
    *
    * @param title Title or partial title to com.library.search
    * @return List of matching books
    */
   public List<Book> findByTitle(String title) {
      if (title == null || title.trim().isEmpty()) {
         return new ArrayList<>();
      }

      String searchTerm = title.trim().toLowerCase();
      return books.values().stream()
              .filter(book -> book.getTitle().toLowerCase().contains(searchTerm))
              .collect(Collectors.toList());
   }

   /**
    * Finds books by author (partial match, case-insensitive)
    *
    * @param author Author name or partial name to com.library.search
    * @return List of matching books
    */
   public List<Book> findByAuthor(String author) {
      if (author == null || author.trim().isEmpty()) {
         return new ArrayList<>();
      }

      String searchTerm = author.trim().toLowerCase();
      return books.values().stream()
              .filter(book -> book.getAuthor().toLowerCase().contains(searchTerm))
              .collect(Collectors.toList());
   }

   /**
    * Finds books by genre (exact match, case-insensitive)
    *
    * @param genre Genre to com.library.search
    * @return List of matching books
    */
   public List<Book> findByGenre(String genre) {
      if (genre == null || genre.trim().isEmpty()) {
         return new ArrayList<>();
      }

      String searchTerm = genre.trim().toLowerCase();
      return books.values().stream()
              .filter(book -> book.getGenre() != null &&
                      book.getGenre().toLowerCase().equals(searchTerm))
              .collect(Collectors.toList());
   }

   /**
    * Finds books by publication year
    *
    * @param year Publication year
    * @return List of matching books
    */
   public List<Book> findByPublicationYear(int year) {
      return books.values().stream()
              .filter(book -> book.getPublicationYear() == year)
              .collect(Collectors.toList());
   }

   /**
    * Finds all available books
    *
    * @return List of available books
    */
   public List<Book> findAllAvailable() {
      return books.values().stream()
              .filter(Book::isAvailable)
              .collect(Collectors.toList());
   }

   /**
    * Finds all borrowed (unavailable) books
    *
    * @return List of borrowed books
    */
   public List<Book> findAllBorrowed() {
      return books.values().stream()
              .filter(book -> !book.isAvailable())
              .collect(Collectors.toList());
   }

   /**
    * Finds books by branch ID
    *
    * @param branchId Branch ID
    * @return List of books at the specified branch
    */
   public List<Book> findByBranchId(String branchId) {
      if (branchId == null || branchId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return books.values().stream()
              .filter(book -> branchId.equals(book.getBranchId()))
              .collect(Collectors.toList());
   }

   /**
    * Finds books currently borrowed by a specific patron
    *
    * @param patronId Patron ID
    * @return List of books borrowed by the patron
    */
   public List<Book> findByCurrentBorrowerId(String patronId) {
      if (patronId == null || patronId.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return books.values().stream()
              .filter(book -> patronId.equals(book.getCurrentBorrowerId()))
              .collect(Collectors.toList());
   }

   /**
    * Updates an existing book
    *
    * @param book Book with updated information
    * @throws BookNotFoundException if book doesn't exist
    */
   public void update(Book book) {
      if (book == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "book")
         );
      }

      if (!exists(book.getIsbn())) {
         throw new BookNotFoundException(
                 ErrorMessages.format(ErrorMessages.BOOK_NOT_FOUND, book.getIsbn()),
                 book.getIsbn()
         );
      }

      books.put(book.getIsbn(), book);
      Logger.info("BookRepository", "Book updated: " + book.getIsbn());
   }

   /**
    * Deletes a book by ISBN
    *
    * @param isbn ISBN of book to delete
    * @throws BookNotFoundException if book doesn't exist
    */
   public void delete(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.ISBN_REQUIRED);
      }

      if (!exists(isbn)) {
         throw new BookNotFoundException(
                 ErrorMessages.format(ErrorMessages.BOOK_NOT_FOUND, isbn),
                 isbn
         );
      }

      books.remove(isbn);
      Logger.info("BookRepository", "Book deleted: " + isbn);
   }

   /**
    * Deletes a book object
    *
    * @param book Book to delete
    */
   public void delete(Book book) {
      if (book == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "book")
         );
      }
      delete(book.getIsbn());
   }

   /**
    * Checks if a book exists by ISBN
    *
    * @param isbn ISBN to check
    * @return true if book exists
    */
   public boolean exists(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         return false;
      }
      return books.containsKey(isbn);
   }

   /**
    * Counts total number of books
    *
    * @return Total book count
    */
   public long count() {
      return books.size();
   }

   /**
    * Counts available books
    *
    * @return Available book count
    */
   public long countAvailable() {
      return books.values().stream()
              .filter(Book::isAvailable)
              .count();
   }

   /**
    * Counts borrowed books
    *
    * @return Borrowed book count
    */
   public long countBorrowed() {
      return books.values().stream()
              .filter(book -> !book.isAvailable())
              .count();
   }

   /**
    * Deletes all books (use with caution!)
    */
   public void deleteAll() {
      books.clear();
      Logger.warning("BookRepository", "All books deleted from com.library.repository");
   }

   /**
    * Checks if com.library.repository is empty
    *
    * @return true if no books in com.library.repository
    */
   public boolean isEmpty() {
      return books.isEmpty();
   }

   /**
    * Gets all unique genres in the com.library.repository
    *
    * @return Set of all genres
    */
   public Set<String> getAllGenres() {
      return books.values().stream()
              .map(Book::getGenre)
              .filter(genre -> genre != null && !genre.trim().isEmpty())
              .collect(Collectors.toSet());
   }

   /**
    * Gets all unique authors in the com.library.repository
    *
    * @return Set of all authors
    */
   public Set<String> getAllAuthors() {
      return books.values().stream()
              .map(Book::getAuthor)
              .filter(author -> author != null && !author.trim().isEmpty())
              .collect(Collectors.toSet());
   }
}