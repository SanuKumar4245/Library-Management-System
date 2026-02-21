package com.library.search;

import com.library.model.Book;
import com.library.enums.SearchType;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.util.List;

/**
 * Context class for the Strategy Pattern
 * Manages com.library.search strategy selection and execution
 *
 * Design Pattern: Strategy Pattern - Context
 * - Maintains a reference to a Strategy object
 * - Delegates com.library.search operations to the strategy
 * - Can switch strategies at runtime
 *
 * Design Principles Applied:
 * - Single Responsibility: Only manages strategy selection and delegation
 * - Open/Closed: Can work with any SearchStrategy implementation
 * - Dependency Inversion: Depends on SearchStrategy abstraction, not concrete classes
 * - Composition over Inheritance: Uses composition to delegate behavior
 *
 * SOLID Principles:
 * - S: Single responsibility - coordinates com.library.search operations
 * - O: Open for new strategies, closed for modification
 * - L: Can substitute any SearchStrategy implementation
 * - I: Depends only on SearchStrategy interface
 * - D: Depends on abstraction (SearchStrategy), not concrete implementations
 *
 * @author Sanu-Kumar
 */
public class BookSearchContext {

   // Current com.library.search strategy
   private SearchStrategy strategy;

   /**
    * Default constructor - no strategy set initially
    */
   public BookSearchContext() {
      this.strategy = null;
      Logger.debug("BookSearchContext", "Search context created");
   }

   /**
    * Constructor with initial strategy
    *
    * @param strategy Initial com.library.search strategy
    */
   public BookSearchContext(SearchStrategy strategy) {
      this.strategy = strategy;
      Logger.debug("BookSearchContext",
              "Search context created with strategy: " + strategy.getStrategyName());
   }

   /**
    * Sets the com.library.search strategy
    * Allows runtime strategy switching
    *
    * @param strategy Search strategy to use
    */
   public void setStrategy(SearchStrategy strategy) {
      if (strategy == null) {
         throw new IllegalArgumentException(ErrorMessages.STRATEGY_NULL);
      }

      this.strategy = strategy;
      Logger.debug("BookSearchContext",
              "Strategy changed to: " + strategy.getStrategyName());
   }

   /**
    * Gets the current com.library.search strategy
    *
    * @return Current strategy
    */
   public SearchStrategy getStrategy() {
      return strategy;
   }

   /**
    * Executes com.library.search using the current strategy
    *
    * @param books List of books to com.library.search
    * @param query Search query
    * @return List of matching books
    * @throws IllegalStateException if no strategy is set
    */
   public List<Book> executeSearch(List<Book> books, String query) {
      if (strategy == null) {
         Logger.error("BookSearchContext", "No com.library.search strategy set");
         throw new IllegalStateException(ErrorMessages.SEARCH_STRATEGY_NOT_SET);
      }

      Logger.info("BookSearchContext",
              "Executing com.library.search with strategy: " + strategy.getStrategyName() +
                      ", Query: " + query);

      long startTime = System.currentTimeMillis();

      // Delegate to strategy
      List<Book> results = strategy.search(books, query);

      long endTime = System.currentTimeMillis();
      long duration = endTime - startTime;

      Logger.info("BookSearchContext",
              String.format("Search completed in %d ms. Found %d results.",
                      duration, results.size()));

      return results;
   }

   /**
    * Sets strategy based on SearchType enum
    * Factory method for strategy creation
    *
    * @param searchType Type of com.library.search to perform
    */
   public void setStrategyByType(SearchType searchType) {
      if (searchType == null) {
         throw new IllegalArgumentException("Search type cannot be null");
      }

      SearchStrategy newStrategy;

      switch (searchType) {
         case TITLE:
            newStrategy = new SearchByTitle();
            break;
         case AUTHOR:
            newStrategy = new SearchByAuthor();
            break;
         case ISBN:
            newStrategy = new SearchByISBN();
            break;
         default:
            throw new IllegalArgumentException(
                    ErrorMessages.format(ErrorMessages.INVALID_SEARCH_TYPE, searchType)
            );
      }

      setStrategy(newStrategy);
   }

   /**
    * Sets strategy based on string type
    * Convenience method for string-based strategy selection
    *
    * @param searchType Type of com.library.search ("title", "author", "isbn")
    */
   public void setStrategyByType(String searchType) {
      if (searchType == null || searchType.trim().isEmpty()) {
         throw new IllegalArgumentException("Search type cannot be null or empty");
      }

      SearchType type = SearchType.fromString(searchType);
      setStrategyByType(type);
   }

   /**
    * Convenience method: Search by title
    *
    * @param books List of books
    * @param title Title to com.library.search for
    * @return List of matching books
    */
   public List<Book> searchByTitle(List<Book> books, String title) {
      setStrategy(new SearchByTitle());
      return executeSearch(books, title);
   }

   /**
    * Convenience method: Search by author
    *
    * @param books List of books
    * @param author Author to com.library.search for
    * @return List of matching books
    */
   public List<Book> searchByAuthor(List<Book> books, String author) {
      setStrategy(new SearchByAuthor());
      return executeSearch(books, author);
   }

   /**
    * Convenience method: Search by ISBN
    *
    * @param books List of books
    * @param isbn ISBN to com.library.search for
    * @return List of matching books
    */
   public List<Book> searchByISBN(List<Book> books, String isbn) {
      setStrategy(new SearchByISBN());
      return executeSearch(books, isbn);
   }

   /**
    * Checks if a strategy is currently set
    *
    * @return true if strategy is set
    */
   public boolean hasStrategy() {
      return strategy != null;
   }

   /**
    * Gets the name of the current strategy
    *
    * @return Strategy name, or "No Strategy" if not set
    */
   public String getCurrentStrategyName() {
      return strategy != null ? strategy.getStrategyName() : "No Strategy";
   }

   /**
    * Clears the current strategy
    */
   public void clearStrategy() {
      this.strategy = null;
      Logger.debug("BookSearchContext", "Strategy cleared");
   }
}