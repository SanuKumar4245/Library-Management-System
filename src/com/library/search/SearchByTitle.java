package com.library.search;

import com.library.model.Book;
import com.library.util.Logger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Concrete strategy for searching books by title
 * Implements partial matching and case-insensitive com.library.search
 *
 * Design Pattern: Strategy Pattern Implementation
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles title-based com.library.search
 * - Open/Closed: Can be extended without modification
 *
 * @author Sanu-Kumar
 */
public class SearchByTitle implements SearchStrategy {

   /**
    * Searches books by title (partial match, case-insensitive)
    *
    * Algorithm:
    * 1. Normalize query to lowercase
    * 2. Filter books where title contains the query
    * 3. Return matching books
    *
    * @param books List of books to com.library.search
    * @param query Title or partial title to com.library.search for
    * @return List of books with matching titles
    */
   @Override
   public List<Book> search(List<Book> books, String query) {
      // Validation
      if (books == null || books.isEmpty()) {
         Logger.debug("SearchByTitle", "Empty book list provided");
         return new ArrayList<>();
      }

      if (!isValidQuery(query)) {
         Logger.warning("SearchByTitle", "Invalid query provided");
         return new ArrayList<>();
      }

      // Normalize query
      String normalizedQuery = query.trim().toLowerCase();

      Logger.info("SearchByTitle", "Searching for books with title containing: " + query);

      // Search using Stream API
      List<Book> results = books.stream()
              .filter(book -> book.getTitle() != null)
              .filter(book -> book.getTitle().toLowerCase().contains(normalizedQuery))
              .collect(Collectors.toList());

      Logger.info("SearchByTitle", "Found " + results.size() + " matching books");

      return results;
   }

   @Override
   public String getStrategyName() {
      return "Title Search";
   }

   /**
    * Additional method: Exact title match com.library.search
    *
    * @param books List of books
    * @param title Exact title to match
    * @return List of books with exact title match
    */
   public List<Book> searchExact(List<Book> books, String title) {
      if (books == null || !isValidQuery(title)) {
         return new ArrayList<>();
      }

      String normalizedTitle = title.trim().toLowerCase();

      return books.stream()
              .filter(book -> book.getTitle() != null)
              .filter(book -> book.getTitle().toLowerCase().equals(normalizedTitle))
              .collect(Collectors.toList());
   }
}