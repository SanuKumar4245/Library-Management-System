package com.library.search;

import com.library.model.Book;
import java.util.List;

/**
 * Strategy interface for book com.library.search operations
 *
 * Design Pattern: Strategy Pattern
 * - Defines a family of com.library.search algorithms
 * - Encapsulates each algorithm
 * - Makes them interchangeable
 *
 * Design Principles Applied:
 * - Open/Closed Principle: Open for extension (new com.library.search strategies), closed for modification
 * - Dependency Inversion: Clients depend on abstraction, not concrete implementations
 * - Interface Segregation: Single focused interface for com.library.search
 * - Single Responsibility: Only defines com.library.search contract
 *
 * SOLID Principles:
 * - S: Single responsibility - only com.library.search behavior
 * - O: Open/Closed - can add new com.library.search strategies without modifying existing code
 * - L: Liskov Substitution - all implementations can substitute this interface
 * - I: Interface Segregation - minimal, focused interface
 * - D: Dependency Inversion - depend on abstraction
 *
 * @author Sanu-Kumar
 */
public interface SearchStrategy {

   /**
    * Searches for books based on the strategy's criteria
    *
    * @param books List of books to com.library.search through
    * @param query Search query string
    * @return List of books matching the com.library.search criteria
    */
   List<Book> search(List<Book> books, String query);

   /**
    * Gets the name of this com.library.search strategy
    *
    * @return Strategy name (e.g., "Title Search", "Author Search")
    */
   default String getStrategyName() {
      return this.getClass().getSimpleName();
   }

   /**
    * Validates if the query is valid for this strategy
    *
    * @param query Search query
    * @return true if query is valid
    */
   default boolean isValidQuery(String query) {
      return query != null && !query.trim().isEmpty();
   }
}