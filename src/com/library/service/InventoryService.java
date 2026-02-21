package com.library.service;

import com.library.model.Book;
import com.library.repository.BookRepository;
import com.library.util.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for inventory management and statistics
 * Tracks available and borrowed books
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles inventory tracking
 * - Separation of Concerns: Statistics and reporting separated from core operations
 *
 * @author Sanu-Kumar
 */
public class InventoryService {

   private final BookRepository bookRepository;

   /**
    * Constructor with dependency injection
    *
    * @param bookRepository Repository for book data access
    */
   public InventoryService(BookRepository bookRepository) {
      if (bookRepository == null) {
         throw new IllegalArgumentException("BookRepository cannot be null");
      }

      this.bookRepository = bookRepository;

      Logger.info("InventoryService", "Service initialized");
   }

   /**
    * Gets all available books
    *
    * @return List of available books
    */
   public List<Book> getAvailableBooks() {
      Logger.debug("InventoryService", "Getting available books");
      return bookRepository.findAllAvailable();
   }

   /**
    * Gets all borrowed books
    *
    * @return List of borrowed books
    */
   public List<Book> getBorrowedBooks() {
      Logger.debug("InventoryService", "Getting borrowed books");
      return bookRepository.findAllBorrowed();
   }

   /**
    * Gets total book count
    *
    * @return Total number of books
    */
   public long getTotalBooks() {
      return bookRepository.count();
   }

   /**
    * Gets available book count
    *
    * @return Number of available books
    */
   public long getAvailableBooksCount() {
      return bookRepository.countAvailable();
   }

   /**
    * Gets borrowed book count
    *
    * @return Number of borrowed books
    */
   public long getBorrowedBooksCount() {
      return bookRepository.countBorrowed();
   }

   /**
    * Gets inventory statistics
    *
    * @return Map with inventory statistics
    */
   public Map<String, Object> getInventoryStatistics() {
      Logger.info("InventoryService", "Generating inventory statistics");

      Map<String, Object> stats = new HashMap<>();

      long total = getTotalBooks();
      long available = getAvailableBooksCount();
      long borrowed = getBorrowedBooksCount();

      stats.put("totalBooks", total);
      stats.put("availableBooks", available);
      stats.put("borrowedBooks", borrowed);
      stats.put("utilizationRate", total > 0 ? (borrowed * 100.0 / total) : 0.0);

      return stats;
   }

   /**
    * Gets books grouped by genre with counts
    *
    * @return Map of genre to book count
    */
   public Map<String, Long> getBookCountByGenre() {
      Logger.debug("InventoryService", "Getting book count by genre");

      List<Book> allBooks = bookRepository.findAll();

      return allBooks.stream()
              .filter(book -> book.getGenre() != null)
              .collect(Collectors.groupingBy(
                      Book::getGenre,
                      Collectors.counting()
              ));
   }

   /**
    * Gets books grouped by author with counts
    *
    * @return Map of author to book count
    */
   public Map<String, Long> getBookCountByAuthor() {
      Logger.debug("InventoryService", "Getting book count by author");

      List<Book> allBooks = bookRepository.findAll();

      return allBooks.stream()
              .collect(Collectors.groupingBy(
                      Book::getAuthor,
                      Collectors.counting()
              ));
   }

   /**
    * Generates inventory report
    *
    * @return Formatted inventory report string
    */
   public String generateInventoryReport() {
      Logger.info("InventoryService", "Generating inventory report");

      StringBuilder report = new StringBuilder();
      report.append("═══════════════════════════════════════════════\n");
      report.append("         LIBRARY INVENTORY REPORT\n");
      report.append("═══════════════════════════════════════════════\n\n");

      Map<String, Object> stats = getInventoryStatistics();

      report.append(String.format("Total Books:      %d\n", stats.get("totalBooks")));
      report.append(String.format("Available Books:  %d\n", stats.get("availableBooks")));
      report.append(String.format("Borrowed Books:   %d\n", stats.get("borrowedBooks")));
      report.append(String.format("Utilization Rate: %.2f%%\n\n", stats.get("utilizationRate")));

      report.append("Books by Genre:\n");
      report.append("───────────────────────────────────────────────\n");
      Map<String, Long> byGenre = getBookCountByGenre();
      byGenre.forEach((genre, count) ->
              report.append(String.format("  %-30s: %d\n", genre, count))
      );

      report.append("\n═══════════════════════════════════════════════\n");

      return report.toString();
   }

   /**
    * Checks inventory health (books with low availability)
    *
    * @return List of genres with low availability
    */
   public List<String> checkLowAvailability() {
      Logger.info("InventoryService", "Checking for low availability");

      Map<String, Long> byGenre = getBookCountByGenre();
      List<Book> available = getAvailableBooks();

      Map<String, Long> availableByGenre = available.stream()
              .filter(book -> book.getGenre() != null)
              .collect(Collectors.groupingBy(
                      Book::getGenre,
                      Collectors.counting()
              ));

      // Find genres with less than 30% availability
      return byGenre.keySet().stream()
              .filter(genre -> {
                 long total = byGenre.get(genre);
                 long avail = availableByGenre.getOrDefault(genre, 0L);
                 return (avail * 100.0 / total) < 30.0;
              })
              .collect(Collectors.toList());
   }
}