package com.library.search;

import com.library.model.Book;
import com.library.util.Logger;
import com.library.validator.ISBNValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for searching books by ISBN
 * Implements exact matching (ISBNs must match exactly)
 *
 * Design Pattern: Strategy Pattern Implementation
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles ISBN-based com.library.search
 * - Open/Closed: Can be extended without modification
 *
 * @author Sanu-Kumar
 */
public class SearchByISBN implements SearchStrategy {

   /**
    * Searches books by ISBN (exact match)
    *
    * Algorithm:
    * 1. Clean and normalize ISBN
    * 2. Filter books where ISBN matches exactly
    * 3. Return matching book(s)
    *
    * Note: ISBN com.library.search should return at most 1 book since ISBNs are unique
    *
    * @param books List of books to com.library.search
    * @param query ISBN to com.library.search for
    * @return List containing the book with matching ISBN (or empty list)
    */
   @Override
   public List<Book> search(List<Book> books, String query) {
      // Validation
      if (books == null || books.isEmpty()) {
         Logger.debug("SearchByISBN", "Empty book list provided");
         return new ArrayList<>();
      }

      if (!isValidQuery(query)) {
         Logger.warning("SearchByISBN", "Invalid query provided");
         return new ArrayList<>();
      }

      // Clean ISBN (remove hyphens, spaces)
      String cleanedQuery = ISBNValidator.cleanISBN(query);

      Logger.info("SearchByISBN", "Searching for book with ISBN: " + query);

      // Search using Stream API
      List<Book> results = books.stream()
              .filter(book -> book.getIsbn() != null)
              .filter(book -> {
                 String cleanedBookISBN = ISBNValidator.cleanISBN(book.getIsbn());
                 return cleanedBookISBN.equals(cleanedQuery);
              })
              .collect(Collectors.toList());

      Logger.info("SearchByISBN",
              results.isEmpty() ? "No book found" : "Book found with ISBN: " + query);

      return results;
   }

   @Override
   public String getStrategyName() {
      return "ISBN Search";
   }

   @Override
   public boolean isValidQuery(String query) {
      // For ISBN com.library.search, query must be a valid ISBN format
      return query != null &&
              !query.trim().isEmpty() &&
              ISBNValidator.isValid(query);
   }

   /**
    * Searches for a single book by ISBN
    * More efficient than com.library.search() when you know ISBN is unique
    *
    * @param books List of books
    * @param isbn ISBN to com.library.search for
    * @return The book with matching ISBN, or null
    */
   public Book findByISBN(List<Book> books, String isbn) {
      List<Book> results = search(books, isbn);
      return results.isEmpty() ? null : results.get(0);
   }

   /**
    * Searches for books by multiple ISBNs
    * Useful for batch lookups
    *
    * @param books List of books
    * @param isbns List of ISBNs to com.library.search for
    * @return List of books matching any of the ISBNs
    */
   public List<Book> searchMultipleISBNs(List<Book> books, List<String> isbns) {
      if (books == null || isbns == null || isbns.isEmpty()) {
         return new ArrayList<>();
      }

      // Clean all ISBNs
      List<String> cleanedISBNs = isbns.stream()
              .map(ISBNValidator::cleanISBN)
              .collect(Collectors.toList());

      return books.stream()
              .filter(book -> book.getIsbn() != null)
              .filter(book -> {
                 String cleanedBookISBN = ISBNValidator.cleanISBN(book.getIsbn());
                 return cleanedISBNs.contains(cleanedBookISBN);
              })
              .collect(Collectors.toList());
   }
}