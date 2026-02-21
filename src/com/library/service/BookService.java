package com.library.service;

import com.library.model.Book;
import com.library.repository.BookRepository;
import com.library.search.BookSearchContext;
import com.library.search.SearchByTitle;
import com.library.search.SearchByAuthor;
import com.library.search.SearchByISBN;
import com.library.validator.BookValidator;
import com.library.exception.BookNotFoundException;
import com.library.exception.ValidationException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.util.List;
import java.util.Set;

/**
 * Service for book-related business logic
 * Handles all book operations: add, update, remove, com.library.search
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles book business logic
 * - Separation of Concerns: Business logic separated from data access
 * - Dependency Inversion: Depends on abstractions (repositories)
 * - Strategy Pattern: Uses BookSearchContext for flexible searching
 *
 * @author Sanu-Kumar
 */
public class BookService {

   private final BookRepository bookRepository;
   private final BookSearchContext searchContext;

   /**
    * Constructor with dependency injection
    *
    * @param bookRepository Repository for book data access
    */
   public BookService(BookRepository bookRepository) {
      if (bookRepository == null) {
         throw new IllegalArgumentException("BookRepository cannot be null");
      }

      this.bookRepository = bookRepository;
      this.searchContext = new BookSearchContext();

      Logger.info("BookService", "Service initialized");
   }

   /**
    * Adds a new book to the library
    *
    * @param book Book to add
    * @throws ValidationException if book data is invalid
    */
   public void addBook(Book book) {
      Logger.info("BookService", "Adding book: " +
              (book != null ? book.getIsbn() : "null"));

      // Validate book
      BookValidator.validate(book);

      // Check if book already exists
      if (bookRepository.exists(book.getIsbn())) {
         throw new ValidationException(
                 ErrorMessages.format(ErrorMessages.BOOK_ALREADY_EXISTS, book.getIsbn())
         );
      }

      // Save book
      bookRepository.save(book);

      Logger.logOperation("BOOK_ADD",
              "Added book: " + book.getTitle() + " (ISBN: " + book.getIsbn() + ")");
   }

   /**
    * Updates an existing book
    *
    * @param book Book with updated information
    * @throws BookNotFoundException if book doesn't exist
    * @throws ValidationException if book data is invalid
    */
   public void updateBook(Book book) {
      Logger.info("BookService", "Updating book: " +
              (book != null ? book.getIsbn() : "null"));

      // Validate book
      BookValidator.validate(book);

      // Check if book exists
      if (!bookRepository.exists(book.getIsbn())) {
         throw new BookNotFoundException(
                 ErrorMessages.format(ErrorMessages.BOOK_NOT_FOUND, book.getIsbn()),
                 book.getIsbn()
         );
      }

      // Update book
      bookRepository.update(book);

      Logger.logOperation("BOOK_UPDATE",
              "Updated book: " + book.getTitle() + " (ISBN: " + book.getIsbn() + ")");
   }

   /**
    * Removes a book from the library
    *
    * @param isbn ISBN of book to remove
    * @throws BookNotFoundException if book doesn't exist
    */
   public void removeBook(String isbn) {
      Logger.info("BookService", "Removing book: " + isbn);

      // Validate ISBN
      BookValidator.validateISBN(isbn);

      // Get book (will throw com.library.exception if not found)
      Book book = bookRepository.findByIsbn(isbn);

      // Check if book is currently borrowed
      if (!book.isAvailable()) {
         throw new ValidationException(
                 "Cannot remove book that is currently borrowed. ISBN: " + isbn
         );
      }

      // Delete book
      bookRepository.delete(isbn);

      Logger.logOperation("BOOK_REMOVE",
              "Removed book: " + book.getTitle() + " (ISBN: " + isbn + ")");
   }

   /**
    * Gets a book by ISBN
    *
    * @param isbn ISBN to com.library.search for
    * @return Book object
    * @throws BookNotFoundException if book not found
    */
   public Book getBookByISBN(String isbn) {
      Logger.debug("BookService", "Getting book by ISBN: " + isbn);

      BookValidator.validateISBN(isbn);
      return bookRepository.findByIsbn(isbn);
   }

   /**
    * Searches for books using specified com.library.search type and query
    *
    * @param searchType Type of com.library.search ("title", "author", "isbn")
    * @param query Search query
    * @return List of matching books
    */
   public List<Book> searchBooks(String searchType, String query) {
      Logger.info("BookService",
              String.format("Searching books: type=%s, query=%s", searchType, query));

      // Validate inputs
      if (searchType == null || searchType.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.INVALID_SEARCH_TYPE);
      }

      if (query == null || query.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.SEARCH_QUERY_REQUIRED);
      }

      // Set strategy based on com.library.search type
      switch (searchType.toLowerCase()) {
         case "title":
            searchContext.setStrategy(new SearchByTitle());
            break;
         case "author":
            searchContext.setStrategy(new SearchByAuthor());
            break;
         case "isbn":
            searchContext.setStrategy(new SearchByISBN());
            break;
         default:
            throw new IllegalArgumentException(
                    ErrorMessages.format(ErrorMessages.INVALID_SEARCH_TYPE, searchType)
            );
      }

      // Get all books and execute com.library.search
      List<Book> allBooks = bookRepository.findAll();
      List<Book> results = searchContext.executeSearch(allBooks, query);

      Logger.info("BookService", "Search completed. Found " + results.size() + " books");

      return results;
   }

   /**
    * Gets all books in the library
    *
    * @return List of all books
    */
   public List<Book> getAllBooks() {
      Logger.debug("BookService", "Getting all books");
      return bookRepository.findAll();
   }

   /**
    * Gets all available books
    *
    * @return List of available books
    */
   public List<Book> getAvailableBooks() {
      Logger.debug("BookService", "Getting available books");
      return bookRepository.findAllAvailable();
   }

   /**
    * Gets all borrowed books
    *
    * @return List of borrowed books
    */
   public List<Book> getBorrowedBooks() {
      Logger.debug("BookService", "Getting borrowed books");
      return bookRepository.findAllBorrowed();
   }

   /**
    * Gets books by genre
    *
    * @param genre Genre to com.library.search for
    * @return List of books in the genre
    */
   public List<Book> getBooksByGenre(String genre) {
      Logger.debug("BookService", "Getting books by genre: " + genre);

      if (genre == null || genre.trim().isEmpty()) {
         throw new IllegalArgumentException("Genre cannot be null or empty");
      }

      return bookRepository.findByGenre(genre);
   }

   /**
    * Gets books by publication year
    *
    * @param year Publication year
    * @return List of books published in the year
    */
   public List<Book> getBooksByYear(int year) {
      Logger.debug("BookService", "Getting books by year: " + year);

      BookValidator.validatePublicationYear(year);
      return bookRepository.findByPublicationYear(year);
   }

   /**
    * Gets all unique genres in the library
    *
    * @return Set of all genres
    */
   public Set<String> getAllGenres() {
      Logger.debug("BookService", "Getting all genres");
      return bookRepository.getAllGenres();
   }

   /**
    * Gets all unique authors in the library
    *
    * @return Set of all authors
    */
   public Set<String> getAllAuthors() {
      Logger.debug("BookService", "Getting all authors");
      return bookRepository.getAllAuthors();
   }

   /**
    * Gets total count of books
    *
    * @return Total book count
    */
   public long getTotalBookCount() {
      return bookRepository.count();
   }

   /**
    * Gets count of available books
    *
    * @return Available book count
    */
   public long getAvailableBookCount() {
      return bookRepository.countAvailable();
   }

   /**
    * Gets count of borrowed books
    *
    * @return Borrowed book count
    */
   public long getBorrowedBookCount() {
      return bookRepository.countBorrowed();
   }

   /**
    * Checks if a book exists
    *
    * @param isbn ISBN to check
    * @return true if book exists
    */
   public boolean bookExists(String isbn) {
      return bookRepository.exists(isbn);
   }
}