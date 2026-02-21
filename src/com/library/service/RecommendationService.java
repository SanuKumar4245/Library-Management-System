package com.library.service;

import com.library.model.Book;
import com.library.model.BorrowingRecord;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import com.library.repository.BorrowingRecordRepository;
import com.library.config.LibraryConfig;
import com.library.constants.LibraryConstants;
import com.library.util.Logger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for book recommendation system
 * Analyzes borrowing history to generate personalized recommendations
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles recommendation logic
 * - Algorithm Encapsulation: Recommendation logic encapsulated
 * - Data-Driven: Uses actual borrowing patterns
 *
 * Optional Extension: Recommendation System
 *
 * Algorithm: Collaborative filtering based on genre preferences
 *
 * @author Sanu-Kumar
 */
public class RecommendationService {

   private final PatronRepository patronRepository;
   private final BookRepository bookRepository;
   private final BorrowingRecordRepository recordRepository;
   private final LibraryConfig config;

   /**
    * Constructor with dependency injection
    *
    * @param patronRepository Repository for patrons
    * @param bookRepository Repository for books
    * @param recordRepository Repository for borrowing records
    */
   public RecommendationService(PatronRepository patronRepository,
                                BookRepository bookRepository,
                                BorrowingRecordRepository recordRepository) {
      if (patronRepository == null) {
         throw new IllegalArgumentException("PatronRepository cannot be null");
      }
      if (bookRepository == null) {
         throw new IllegalArgumentException("BookRepository cannot be null");
      }
      if (recordRepository == null) {
         throw new IllegalArgumentException("BorrowingRecordRepository cannot be null");
      }

      this.patronRepository = patronRepository;
      this.bookRepository = bookRepository;
      this.recordRepository = recordRepository;
      this.config = LibraryConfig.getInstance();

      Logger.info("RecommendationService", "Service initialized");
   }

   /**
    * Gets book recommendations for a patron
    *
    * Algorithm:
    * 1. Analyze patron's borrowing history
    * 2. Calculate genre preferences
    * 3. Find books in preferred genres that patron hasn't borrowed
    * 4. Sort by relevance score
    * 5. Return top N recommendations
    *
    * @param patronId Patron ID
    * @return List of recommended books
    */
   public List<Book> getRecommendations(String patronId) {
      Logger.info("RecommendationService",
              "Generating recommendations for patron: " + patronId);

      // Check if feature is enabled
      if (!config.isRecommendationsEnabled()) {
         Logger.warning("RecommendationService", "Recommendation feature is disabled");
         return new ArrayList<>();
      }

      // Verify patron exists
      patronRepository.findById(patronId);

      // Get patron's borrowing history
      List<BorrowingRecord> history = recordRepository.findByPatronId(patronId);

      // Check minimum history requirement
      if (history.size() < LibraryConstants.MIN_HISTORY_FOR_RECOMMENDATIONS) {
         Logger.info("RecommendationService",
                 "Insufficient borrowing history for recommendations");
         return getPopularBooks(LibraryConstants.DEFAULT_RECOMMENDATION_COUNT);
      }

      // Get books patron has borrowed
      Set<String> borrowedIsbns = history.stream()
              .map(BorrowingRecord::getBookIsbn)
              .collect(Collectors.toSet());

      // Calculate genre preferences
      Map<String, Integer> genrePreferences = calculateGenrePreferences(history);

      // Calculate author preferences
      Map<String, Integer> authorPreferences = calculateAuthorPreferences(history);

      // Get all available books
      List<Book> allBooks = bookRepository.findAll();

      // Filter out already borrowed books
      List<Book> candidateBooks = allBooks.stream()
              .filter(book -> !borrowedIsbns.contains(book.getIsbn()))
              .collect(Collectors.toList());

      // Score and sort books
      List<ScoredBook> scoredBooks = candidateBooks.stream()
              .map(book -> new ScoredBook(book,
                      calculateRecommendationScore(book, genrePreferences, authorPreferences)))
              .sorted(Comparator.comparingDouble(ScoredBook::getScore).reversed())
              .collect(Collectors.toList());

      // Get top N recommendations
      int count = LibraryConstants.DEFAULT_RECOMMENDATION_COUNT;
      List<Book> recommendations = scoredBooks.stream()
              .limit(count)
              .map(ScoredBook::getBook)
              .collect(Collectors.toList());

      Logger.info("RecommendationService",
              "Generated " + recommendations.size() + " recommendations");

      return recommendations;
   }

   /**
    * Calculates genre preferences based on borrowing history
    *
    * @param history Borrowing history
    * @return Map of genre to preference count
    */
   private Map<String, Integer> calculateGenrePreferences(List<BorrowingRecord> history) {
      Map<String, Integer> preferences = new HashMap<>();

      for (BorrowingRecord record : history) {
         Book book = bookRepository.findByIsbn(record.getBookIsbn());
         String genre = book.getGenre();

         if (genre != null && !genre.trim().isEmpty()) {
            preferences.put(genre, preferences.getOrDefault(genre, 0) + 1);
         }
      }

      return preferences;
   }

   /**
    * Calculates author preferences based on borrowing history
    *
    * @param history Borrowing history
    * @return Map of author to preference count
    */
   private Map<String, Integer> calculateAuthorPreferences(List<BorrowingRecord> history) {
      Map<String, Integer> preferences = new HashMap<>();

      for (BorrowingRecord record : history) {
         Book book = bookRepository.findByIsbn(record.getBookIsbn());
         String author = book.getAuthor();

         if (author != null && !author.trim().isEmpty()) {
            preferences.put(author, preferences.getOrDefault(author, 0) + 1);
         }
      }

      return preferences;
   }

   /**
    * Calculates recommendation score for a book
    *
    * @param book Book to score
    * @param genrePreferences Genre preferences
    * @param authorPreferences Author preferences
    * @return Recommendation score (higher is better)
    */
   private double calculateRecommendationScore(Book book,
                                               Map<String, Integer> genrePreferences,
                                               Map<String, Integer> authorPreferences) {
      double score = 0.0;

      // Genre score (60% weight)
      String genre = book.getGenre();
      if (genre != null && genrePreferences.containsKey(genre)) {
         score += genrePreferences.get(genre) *
                 LibraryConstants.GENRE_RECOMMENDATION_WEIGHT;
      }

      // Author score (40% weight)
      String author = book.getAuthor();
      if (author != null && authorPreferences.containsKey(author)) {
         score += authorPreferences.get(author) *
                 LibraryConstants.AUTHOR_RECOMMENDATION_WEIGHT;
      }

      return score;
   }

   /**
    * Gets popular books (fallback when insufficient history)
    *
    * @param count Number of books to return
    * @return List of popular books
    */
   private List<Book> getPopularBooks(int count) {
      Logger.debug("RecommendationService", "Getting popular books");

      // Get all borrowing records
      List<BorrowingRecord> allRecords = recordRepository.findAll();

      // Count borrows per book
      Map<String, Long> borrowCounts = allRecords.stream()
              .collect(Collectors.groupingBy(
                      BorrowingRecord::getBookIsbn,
                      Collectors.counting()
              ));

      // Sort by borrow count and get top books
      List<String> popularIsbns = borrowCounts.entrySet().stream()
              .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
              .limit(count)
              .map(Map.Entry::getKey)
              .collect(Collectors.toList());

      // Get book objects
      List<Book> popularBooks = new ArrayList<>();
      for (String isbn : popularIsbns) {
         try {
            popularBooks.add(bookRepository.findByIsbn(isbn));
         } catch (Exception e) {
            Logger.warning("RecommendationService",
                    "Could not find book with ISBN: " + isbn);
         }
      }

      return popularBooks;
   }

   /**
    * Gets recommendations by genre
    *
    * @param genre Genre to recommend from
    * @param count Number of recommendations
    * @return List of books in the genre
    */
   public List<Book> getRecommendationsByGenre(String genre, int count) {
      Logger.debug("RecommendationService",
              "Getting recommendations for genre: " + genre);

      if (genre == null || genre.trim().isEmpty()) {
         throw new IllegalArgumentException("Genre cannot be null or empty");
      }

      return bookRepository.findByGenre(genre).stream()
              .limit(count)
              .collect(Collectors.toList());
   }

   /**
    * Inner class to hold book with recommendation score
    */
   private static class ScoredBook {
      private final Book book;
      private final double score;

      public ScoredBook(Book book, double score) {
         this.book = book;
         this.score = score;
      }

      public Book getBook() {
         return book;
      }

      public double getScore() {
         return score;
      }
   }
}