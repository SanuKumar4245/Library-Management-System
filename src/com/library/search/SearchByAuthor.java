package com.library.search;

import com.library.model.Book;
import com.library.util.Logger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for searching books by author
 * Implements partial matching and case-insensitive com.library.search
 *
 * Design Pattern: Strategy Pattern Implementation
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles author-based com.library.search
 * - Open/Closed: Can be extended without modification
 *
 * @author Sanu-Kumar
 */
public class SearchByAuthor implements SearchStrategy {

   /**
    * Searches books by author (partial match, case-insensitive)
    *
    * Algorithm:
    * 1. Normalize query to lowercase
    * 2. Filter books where author name contains the query
    * 3. Return matching books
    *
    * @param books List of books to com.library.search
    * @param query Author name or partial name to com.library.search for
    * @return List of books by matching authors
    */
   @Override
   public List<Book> search(List<Book> books, String query) {
      // Validation
      if (books == null || books.isEmpty()) {
         Logger.debug("SearchByAuthor", "Empty book list provided");
         return new ArrayList<>();
      }

      if (!isValidQuery(query)) {
         Logger.warning("SearchByAuthor", "Invalid query provided");
         return new ArrayList<>();
      }

      // Normalize query
      String normalizedQuery = query.trim().toLowerCase();

      Logger.info("SearchByAuthor", "Searching for books by author: " + query);

      // Search using Stream API
      List<Book> results = books.stream()
              .filter(book -> book.getAuthor() != null)
              .filter(book -> book.getAuthor().toLowerCase().contains(normalizedQuery))
              .collect(Collectors.toList());

      Logger.info("SearchByAuthor", "Found " + results.size() + " matching books");

      return results;
   }

   @Override
   public String getStrategyName() {
      return "Author Search";
   }

   /**
    * Additional method: Exact author match com.library.search
    *
    * @param books List of books
    * @param author Exact author name to match
    * @return List of books by the exact author
    */
   public List<Book> searchExact(List<Book> books, String author) {
      if (books == null || !isValidQuery(author)) {
         return new ArrayList<>();
      }

      String normalizedAuthor = author.trim().toLowerCase();

      return books.stream()
              .filter(book -> book.getAuthor() != null)
              .filter(book -> book.getAuthor().toLowerCase().equals(normalizedAuthor))
              .collect(Collectors.toList());
   }

   /**
    * Searches for books by multiple authors
    * Useful for co-authored books or author series
    *
    * @param books List of books
    * @param authors List of author names
    * @return List of books by any of the specified authors
    */
   public List<Book> searchMultipleAuthors(List<Book> books, List<String> authors) {
      if (books == null || authors == null || authors.isEmpty()) {
         return new ArrayList<>();
      }

      // Normalize all author names
      List<String> normalizedAuthors = authors.stream()
              .map(String::toLowerCase)
              .collect(Collectors.toList());

      return books.stream()
              .filter(book -> book.getAuthor() != null)
              .filter(book -> {
                 String bookAuthor = book.getAuthor().toLowerCase();
                 return normalizedAuthors.stream()
                         .anyMatch(author -> bookAuthor.contains(author));
              })
              .collect(Collectors.toList());
   }
}