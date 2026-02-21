package com.library;

import com.library.model.*;
import com.library.repository.*;
import com.library.service.*;
import com.library.config.LibraryConfig;
import com.library.util.Logger;
import com.library.util.IdGenerator;
import com.library.exception.*;

import java.util.List;
import java.util.Scanner;

/**
 * com.library.Main entry point for the Library Management System
 * Demonstrates all features and functionality
 *
 * Design Principles Applied:
 * - Dependency Injection: All dependencies injected into services
 * - Separation of Concerns: com.library.Main only coordinates, doesn't contain business logic
 * - Single Responsibility: Only handles application startup and demonstration
 *
 * Features Demonstrated:
 * 1. Book Management (Add, Update, Remove, Search)
 * 2. Patron Management (Add, Update, View History)
 * 3. Lending Operations (Checkout, Return)
 * 4. Inventory Tracking
 * 5. Multi-branch Support (Optional)
 * 6. Reservation System (Optional)
 * 7. Book Recommendations (Optional)
 * 8. Observer Pattern (Notifications)
 * 9. Strategy Pattern (Search)
 *
 * @author Sanu-Kumar
 */
public class Main {

   // Repositories
   private static BookRepository bookRepository;
   private static PatronRepository patronRepository;
   private static BorrowingRecordRepository recordRepository;
   private static ReservationRepository reservationRepository;
   private static BranchRepository branchRepository;

   // Services
   private static BookService bookService;
   private static PatronService patronService;
   private static LendingService lendingService;
   private static InventoryService inventoryService;
   private static BranchService branchService;
   private static ReservationService reservationService;
   private static RecommendationService recommendationService;

   // Configuration
   private static LibraryConfig config;

   // Scanner for user input
   private static Scanner scanner;

   /**
    * com.library.Main method - Application entry point
    */
   public static void main(String[] args) {
      scanner = new Scanner(System.in);

      try {
         // Initialize system
         initializeSystem();

         // Display welcome message
         displayWelcomeMessage();

         // Load sample data
         loadSampleData();

         // Run interactive menu
         runInteractiveMenu();

      } catch (Exception e) {
         Logger.error("com.library.Main", "Application error", e);
         System.err.println("An error occurred: " + e.getMessage());
         e.printStackTrace();
      } finally {
         // Cleanup
         if (scanner != null) {
            scanner.close();
         }
         shutdown();
      }
   }

   /**
    * Initializes all repositories and services
    */
   private static void initializeSystem() {
      Logger.logSystemEvent("STARTUP", "Initializing Library Management System");

      // Load configuration
      config = LibraryConfig.getInstance();

      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║     LIBRARY MANAGEMENT SYSTEM - INITIALIZATION             ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();

      // Initialize repositories
      System.out.println("→ Initializing repositories...");
      bookRepository = new BookRepository();
      patronRepository = new PatronRepository();
      recordRepository = new BorrowingRecordRepository();
      reservationRepository = new ReservationRepository();
      branchRepository = new BranchRepository();
      System.out.println("✓ Repositories initialized");

      // Initialize core services
      System.out.println("→ Initializing core services...");
      bookService = new BookService(bookRepository);
      patronService = new PatronService(patronRepository, recordRepository);
      lendingService = new LendingService(recordRepository, bookRepository, patronRepository);
      inventoryService = new InventoryService(bookRepository);
      System.out.println("✓ Core services initialized");

      // Initialize optional services
      System.out.println("→ Initializing optional services...");
      branchService = new BranchService(branchRepository, bookRepository);
      reservationService = new ReservationService(reservationRepository, bookRepository, patronRepository);
      recommendationService = new RecommendationService(patronRepository, bookRepository, recordRepository);
      System.out.println("✓ Optional services initialized");

      System.out.println();
      Logger.logSystemEvent("STARTUP", "System initialization completed");
   }

   /**
    * Displays welcome message and system information
    */
   private static void displayWelcomeMessage() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║          WELCOME TO LIBRARY MANAGEMENT SYSTEM              ║");
      System.out.println("║                    Version 1.0.0                           ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("System Name: " + config.getSystemName());
      System.out.println("Max Books per Patron: " + config.getMaxBooksPerPatron());
      System.out.println("Borrowing Period: " + config.getBorrowingPeriodDays() + " days");
      System.out.println("Fine per Day: $" + config.getFinePerDay());
      System.out.println();
      System.out.println("Features Enabled:");
      System.out.println("  ✓ Book Management");
      System.out.println("  ✓ Patron Management");
      System.out.println("  ✓ Lending Operations");
      System.out.println("  ✓ Inventory Tracking");
      System.out.println("  " + (config.isMultiBranchEnabled() ? "✓" : "✗") + " Multi-branch Support");
      System.out.println("  " + (config.isReservationsEnabled() ? "✓" : "✗") + " Reservation System");
      System.out.println("  " + (config.isRecommendationsEnabled() ? "✓" : "✗") + " Book Recommendations");
      System.out.println();
   }

   /**
    * Loads sample data for demonstration
    */
   private static void loadSampleData() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                  LOADING SAMPLE DATA                       ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();

      // Add books
      System.out.println("→ Adding books...");
      addSampleBooks();
      System.out.println("✓ Books added: " + bookService.getTotalBookCount());

      // Add patrons
      System.out.println("→ Adding patrons...");
      addSamplePatrons();
      System.out.println("✓ Patrons added: " + patronService.getTotalPatronCount());

      // Add branches (optional)
      if (config.isMultiBranchEnabled()) {
         System.out.println("→ Adding library branches...");
         addSampleBranches();
         System.out.println("✓ Branches added: " + branchService.getTotalBranchCount());
      }

      System.out.println();
   }

   /**
    * Adds sample books to the library
    * Using well-known, verified ISBNs from real books
    */
   private static void addSampleBooks() {
      try {
         // Java/Programming books
         bookService.addBook(new Book(
                 "978-0-134-68599-1",
                 "Effective Java",
                 "Joshua Bloch",
                 2018,
                 "Programming",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-132-35088-4",
                 "Clean Code",
                 "Robert C. Martin",
                 2008,
                 "Programming",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-201-63361-0",
                 "Design Patterns",
                 "Gang of Four",
                 1994,
                 "Programming",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-13-235088-4",
                 "The Pragmatic Programmer",
                 "Andrew Hunt",
                 1999,
                 "Programming",
                 null
         ));

         // Fiction books
         bookService.addBook(new Book(
                 "978-0-06-112008-4",
                 "To Kill a Mockingbird",
                 "Harper Lee",
                 1960,
                 "Fiction",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-452-28423-4",
                 "1984",
                 "George Orwell",
                 1949,
                 "Fiction",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-7432-7356-5",
                 "The Great Gatsby",
                 "F. Scott Fitzgerald",
                 1925,
                 "Fiction",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-06-093546-7",
                 "Brave New World",
                 "Aldous Huxley",
                 1932,
                 "Fiction",
                 null
         ));

         // Science books
         bookService.addBook(new Book(
                 "978-0-553-10953-5",
                 "A Brief History of Time",
                 "Stephen Hawking",
                 1988,
                 "Science",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-14-303622-0",
                 "The Origin of Species",
                 "Charles Darwin",
                 1859,
                 "Science",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-465-02656-2",
                 "What Is Life",
                 "Erwin Schrodinger",
                 1944,
                 "Science",
                 null
         ));

         // Business books
         bookService.addBook(new Book(
                 "978-0-06-231500-7",
                 "Thinking, Fast and Slow",
                 "Daniel Kahneman",
                 2011,
                 "Business",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-307-88789-4",
                 "The Lean Startup",
                 "Eric Ries",
                 2011,
                 "Business",
                 null
         ));

         bookService.addBook(new Book(
                 "978-0-06-177682-3",
                 "The Power of Habit",
                 "Charles Duhigg",
                 2012,
                 "Business",
                 null
         ));

         bookService.addBook(new Book(
                 "978-1-59184-280-2",
                 "The 4-Hour Workweek",
                 "Timothy Ferriss",
                 2007,
                 "Business",
                 null
         ));

      } catch (ValidationException e) {
         Logger.error("com.library.Main", "Failed to add book: " + e.getMessage());
         // Don't throw - continue with books that were added successfully
      }
   }

   /**
    * Adds sample patrons to the library
    */
   private static void addSamplePatrons() {
      patronService.addPatron(new Patron("PAT001", "John Doe", "john.doe@example.com", "1234567890"));
      patronService.addPatron(new Patron("PAT002", "Jane Smith", "jane.smith@example.com", "2345678901"));
      patronService.addPatron(new Patron("PAT003", "Alice Johnson", "alice.j@example.com", "3456789012"));
      patronService.addPatron(new Patron("PAT004", "Bob Williams", "bob.w@example.com", "4567890123"));
      patronService.addPatron(new Patron("PAT005", "Charlie Brown", "charlie.b@example.com", "5678901234"));
   }

   /**
    * Adds sample library branches
    */
   private static void addSampleBranches() {
      branchService.addBranch(new LibraryBranch("BR001", "com.library.Main Library", "123 com.library.Main St", "555-0001", "main@library.com"));
      branchService.addBranch(new LibraryBranch("BR002", "Downtown Branch", "456 Downtown Ave", "555-0002", "downtown@library.com"));
      branchService.addBranch(new LibraryBranch("BR003", "North Branch", "789 North Rd", "555-0003", "north@library.com"));
   }

   // ============================================================
   //                   INTERACTIVE MENU SYSTEM
   // ============================================================

   /**
    * Runs the interactive menu system
    */
   private static void runInteractiveMenu() {
      boolean running = true;

      while (running) {
         displayMainMenu();

         try {
            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // Consume newline

            System.out.println();

            switch (choice) {
               case 1:
                  bookManagementMenu();
                  break;
               case 2:
                  patronManagementMenu();
                  break;
               case 3:
                  lendingMenu();
                  break;
               case 4:
                  searchMenu();
                  break;
               case 5:
                  inventoryMenu();
                  break;
               case 6:
                  if (config.isReservationsEnabled()) {
                     reservationMenu();
                  } else {
                     System.out.println("❌ Reservation feature is disabled.");
                  }
                  break;
               case 7:
                  if (config.isMultiBranchEnabled()) {
                     branchMenu();
                  } else {
                     System.out.println("❌ Multi-branch feature is disabled.");
                  }
                  break;
               case 8:
                  if (config.isRecommendationsEnabled()) {
                     recommendationMenu();
                  } else {
                     System.out.println("❌ Recommendation feature is disabled.");
                  }
                  break;
               case 9:
                  displayStatistics();
                  break;
               case 0:
                  System.out.println("👋 Exiting Library Management System...");
                  running = false;
                  break;
               default:
                  System.out.println("❌ Invalid choice. Please try again.");
            }

            if (running && choice != 0) {
               pressEnterToContinue();
            }

         } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            scanner.nextLine(); // Clear buffer
            pressEnterToContinue();
         }
      }
   }

   /**
    * Displays the main menu
    */
   private static void displayMainMenu() {
      System.out.println("\n╔════════════════════════════════════════════════════════════╗");
      System.out.println("║              LIBRARY MANAGEMENT SYSTEM - MAIN MENU         ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. 📚 Book Management");
      System.out.println("  2. 👥 Patron Management");
      System.out.println("  3. 📖 Lending Operations (Checkout/Return)");
      System.out.println("  4. 🔍 Search Books");
      System.out.println("  5. 📊 Inventory & Reports");
      System.out.println("  6. 🔖 Reservations" + (config.isReservationsEnabled() ? "" : " (Disabled)"));
      System.out.println("  7. 🏢 Branch Management" + (config.isMultiBranchEnabled() ? "" : " (Disabled)"));
      System.out.println("  8. 💡 Book Recommendations" + (config.isRecommendationsEnabled() ? "" : " (Disabled)"));
      System.out.println("  9. 📈 System Statistics");
      System.out.println("  0. 🚪 Exit");
      System.out.println();
   }

   /**
    * Book Management Menu
    */
   private static void bookManagementMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                    BOOK MANAGEMENT                         ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. Add New Book");
      System.out.println("  2. View All Books");
      System.out.println("  3. View Available Books");
      System.out.println("  4. View Borrowed Books");
      System.out.println("  5. Update Book Information");
      System.out.println("  6. Remove Book");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine(); // Consume newline
      System.out.println();

      switch (choice) {
         case 1:
            addNewBook();
            break;
         case 2:
            viewAllBooks();
            break;
         case 3:
            viewAvailableBooks();
            break;
         case 4:
            viewBorrowedBooks();
            break;
         case 5:
            updateBookInfo();
            break;
         case 6:
            removeBook();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Patron Management Menu
    */
   private static void patronManagementMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                   PATRON MANAGEMENT                        ║");
      System.out.println("╚═══════════════════════════════════════════════════════���════╝");
      System.out.println();
      System.out.println("  1. Register New Patron");
      System.out.println("  2. View All Patrons");
      System.out.println("  3. Search Patron");
      System.out.println("  4. View Patron Borrowing History");
      System.out.println("  5. View Patron Active Borrowings");
      System.out.println("  6. Activate/Deactivate Patron");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine();
      System.out.println();

      switch (choice) {
         case 1:
            registerNewPatron();
            break;
         case 2:
            viewAllPatrons();
            break;
         case 3:
            searchPatron();
            break;
         case 4:
            viewPatronHistory();
            break;
         case 5:
            viewPatronActiveBorrowings();
            break;
         case 6:
            togglePatronStatus();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Lending Operations Menu
    */
   private static void lendingMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                  LENDING OPERATIONS                        ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. Checkout Book");
      System.out.println("  2. Return Book");
      System.out.println("  3. View All Active Borrowings");
      System.out.println("  4. View Overdue Books");
      System.out.println("  5. Calculate Fine");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine();
      System.out.println();

      switch (choice) {
         case 1:
            checkoutBook();
            break;
         case 2:
            returnBook();
            break;
         case 3:
            viewActiveBorrowings();
            break;
         case 4:
            viewOverdueBooks();
            break;
         case 5:
            calculateFine();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Search Menu
    */
   private static void searchMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                     SEARCH BOOKS                           ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. Search by Title");
      System.out.println("  2. Search by Author");
      System.out.println("  3. Search by ISBN");
      System.out.println("  4. Search by Genre");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine();
      System.out.println();

      switch (choice) {
         case 1:
            searchByTitle();
            break;
         case 2:
            searchByAuthor();
            break;
         case 3:
            searchByISBN();
            break;
         case 4:
            searchByGenre();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Inventory Menu
    */
   private static void inventoryMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                  INVENTORY & REPORTS                       ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. Generate Inventory Report");
      System.out.println("  2. View Books by Genre");
      System.out.println("  3. View Books by Author");
      System.out.println("  4. Check Low Availability");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine();
      System.out.println();

      switch (choice) {
         case 1:
            System.out.println(inventoryService.generateInventoryReport());
            break;
         case 2:
            viewBooksByGenre();
            break;
         case 3:
            viewBooksByAuthor();
            break;
         case 4:
            checkLowAvailability();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Reservation Menu
    */
   private static void reservationMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                    RESERVATIONS                            ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. Reserve a Book");
      System.out.println("  2. Cancel Reservation");
      System.out.println("  3. View My Reservations");
      System.out.println("  4. View Book Reservations");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine();
      System.out.println();

      switch (choice) {
         case 1:
            reserveBook();
            break;
         case 2:
            cancelReservation();
            break;
         case 3:
            viewMyReservations();
            break;
         case 4:
            viewBookReservations();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Branch Menu
    */
   private static void branchMenu() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                  BRANCH MANAGEMENT                         ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.println("  1. View All Branches");
      System.out.println("  2. View Branch Inventory");
      System.out.println("  3. Transfer Book Between Branches");
      System.out.println("  0. Back to com.library.Main Menu");
      System.out.println();
      System.out.print("Enter your choice: ");

      int choice = scanner.nextInt();
      scanner.nextLine();
      System.out.println();

      switch (choice) {
         case 1:
            viewAllBranches();
            break;
         case 2:
            viewBranchInventory();
            break;
         case 3:
            transferBook();
            break;
         case 0:
            return;
         default:
            System.out.println("❌ Invalid choice.");
      }
   }

   /**
    * Recommendation Menu
    */
   private static void recommendationMenu() {
      System.out.println("╔════════════════════════��═══════════════════════════════════╗");
      System.out.println("║                 BOOK RECOMMENDATIONS                       ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();
      System.out.print("Enter Patron ID: ");
      String patronId = scanner.nextLine();

      try {
         List<Book> recommendations = recommendationService.getRecommendations(patronId);

         if (recommendations.isEmpty()) {
            System.out.println("\n📚 Showing popular books (insufficient history for personalized recommendations):");
            recommendations = bookService.getAvailableBooks();
            recommendations = recommendations.subList(0, Math.min(5, recommendations.size()));
         } else {
            System.out.println("\n💡 Personalized recommendations for you:");
         }

         displayBookList(recommendations);

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   // ============================================================
   //                   BOOK OPERATIONS
   // ============================================================

   private static void addNewBook() {
      try {
         System.out.println("─── ADD NEW BOOK ───");
         System.out.print("ISBN: ");
         String isbn = scanner.nextLine();

         System.out.print("Title: ");
         String title = scanner.nextLine();

         System.out.print("Author: ");
         String author = scanner.nextLine();

         System.out.print("Publication Year: ");
         int year = scanner.nextInt();
         scanner.nextLine();

         System.out.print("Genre: ");
         String genre = scanner.nextLine();

         Book book = new Book(isbn, title, author, year, genre, null);
         bookService.addBook(book);

         System.out.println("\n✅ Book added successfully!");
         System.out.println("   " + title + " by " + author);

      } catch (Exception e) {
         System.out.println("❌ Failed to add book: " + e.getMessage());
      }
   }

   private static void viewAllBooks() {
      System.out.println("─── ALL BOOKS ───\n");
      List<Book> books = bookService.getAllBooks();
      displayBookList(books);
      System.out.println("\nTotal: " + books.size() + " books");
   }

   private static void viewAvailableBooks() {
      System.out.println("─── AVAILABLE BOOKS ───\n");
      List<Book> books = bookService.getAvailableBooks();
      displayBookList(books);
      System.out.println("\nTotal: " + books.size() + " available books");
   }

   private static void viewBorrowedBooks() {
      System.out.println("─── BORROWED BOOKS ───\n");
      List<Book> books = bookService.getBorrowedBooks();
      displayBookList(books);
      System.out.println("\nTotal: " + books.size() + " borrowed books");
   }

   private static void updateBookInfo() {
      System.out.print("Enter ISBN of book to update: ");
      String isbn = scanner.nextLine();

      try {
         Book book = bookService.getBookByISBN(isbn);
         System.out.println("\nCurrent Info:");
         System.out.println("  Title: " + book.getTitle());
         System.out.println("  Author: " + book.getAuthor());
         System.out.println("  Year: " + book.getPublicationYear());
         System.out.println("  Genre: " + book.getGenre());

         System.out.print("\nNew Title (press Enter to keep current): ");
         String title = scanner.nextLine();
         if (!title.isEmpty()) book.setTitle(title);

         System.out.print("New Author (press Enter to keep current): ");
         String author = scanner.nextLine();
         if (!author.isEmpty()) book.setAuthor(author);

         bookService.updateBook(book);
         System.out.println("\n✅ Book updated successfully!");

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   private static void removeBook() {
      System.out.print("Enter ISBN of book to remove: ");
      String isbn = scanner.nextLine();

      try {
         Book book = bookService.getBookByISBN(isbn);
         System.out.println("\nBook to remove: " + book.getTitle() + " by " + book.getAuthor());
         System.out.print("Are you sure? (yes/no): ");
         String confirm = scanner.nextLine();

         if (confirm.equalsIgnoreCase("yes")) {
            bookService.removeBook(isbn);
            System.out.println("✅ Book removed successfully!");
         } else {
            System.out.println("❌ Operation cancelled.");
         }

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   // ============================================================
   //                   PATRON OPERATIONS
   // ============================================================

   private static void registerNewPatron() {
      try {
         System.out.println("─── REGISTER NEW PATRON ───");

         String patronId = IdGenerator.generatePatronId();
         System.out.println("Generated Patron ID: " + patronId);

         System.out.print("Name: ");
         String name = scanner.nextLine();

         System.out.print("Email: ");
         String email = scanner.nextLine();

         System.out.print("Phone (10 digits): ");
         String phone = scanner.nextLine();

         Patron patron = new Patron(patronId, name, email, phone);
         patronService.addPatron(patron);

         System.out.println("\n✅ Patron registered successfully!");
         System.out.println("   Patron ID: " + patronId);
         System.out.println("   Name: " + name);

      } catch (Exception e) {
         System.out.println("❌ Failed to register patron: " + e.getMessage());
      }
   }

   private static void viewAllPatrons() {
      System.out.println("─── ALL PATRONS ───\n");
      List<Patron> patrons = patronService.getAllPatrons();

      for (Patron patron : patrons) {
         System.out.println("  • " + patron.getName() + " (ID: " + patron.getPatronId() + ")");
         System.out.println("    Email: " + patron.getEmail() + " | Phone: " + patron.getPhone());
         System.out.println("    Status: " + (patron.isActive() ? "Active" : "Inactive"));
         System.out.println("    Books Borrowed: " + patron.getCurrentBorrowedBooksCount() + "/" + patron.getMaxBooksAllowed());
         System.out.println();
      }

      System.out.println("Total: " + patrons.size() + " patrons");
   }

   private static void searchPatron() {
      System.out.print("Enter patron name to com.library.search: ");
      String name = scanner.nextLine();

      List<Patron> patrons = patronService.searchPatronsByName(name);

      if (patrons.isEmpty()) {
         System.out.println("❌ No patrons found.");
      } else {
         System.out.println("\n✅ Found " + patrons.size() + " patron(s):\n");
         for (Patron patron : patrons) {
            System.out.println("  • " + patron.getName() + " (ID: " + patron.getPatronId() + ")");
            System.out.println("    Email: " + patron.getEmail());
         }
      }
   }

   private static void viewPatronHistory() {
      System.out.print("Enter Patron ID: ");
      String patronId = scanner.nextLine();

      try {
         Patron patron = patronService.getPatron(patronId);
         System.out.println("\n─── BORROWING HISTORY FOR " + patron.getName() + " ───\n");

         List<BorrowingRecord> history = patronService.getPatronBorrowingHistory(patronId);

         if (history.isEmpty()) {
            System.out.println("  No borrowing history.");
         } else {
            for (BorrowingRecord record : history) {
               Book book = bookService.getBookByISBN(record.getBookIsbn());
               System.out.println("  • " + book.getTitle());
               System.out.println("    Checked out: " + record.getCheckoutDate());
               System.out.println("    Due: " + record.getDueDate());
               System.out.println("    Status: " + (record.isActive() ? "Active" : "Returned"));
               if (!record.isActive() && record.getReturnDate() != null) {
                  System.out.println("    Returned: " + record.getReturnDate());
               }
               System.out.println();
            }
         }

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   private static void viewPatronActiveBorrowings() {
      System.out.print("Enter Patron ID: ");
      String patronId = scanner.nextLine();

      try {
         List<BorrowingRecord> activeRecords = patronService.getPatronActiveBorrowings(patronId);

         System.out.println("\n─── ACTIVE BORROWINGS ───\n");

         if (activeRecords.isEmpty()) {
            System.out.println("  No active borrowings.");
         } else {
            for (BorrowingRecord record : activeRecords) {
               Book book = bookService.getBookByISBN(record.getBookIsbn());
               System.out.println("  • " + book.getTitle() + " by " + book.getAuthor());
               System.out.println("    Record ID: " + record.getRecordId());
               System.out.println("    Due: " + record.getDueDate());
               if (record.checkIfOverdue()) {
                  System.out.println("    ⚠️ OVERDUE by " + record.getDaysOverdue() + " days");
               }
               System.out.println();
            }
         }

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   private static void togglePatronStatus() {
      System.out.print("Enter Patron ID: ");
      String patronId = scanner.nextLine();

      try {
         Patron patron = patronService.getPatron(patronId);
         System.out.println("\nPatron: " + patron.getName());
         System.out.println("Current Status: " + (patron.isActive() ? "Active" : "Inactive"));

         if (patron.isActive()) {
            patronService.deactivatePatron(patronId);
            System.out.println("✅ Patron deactivated.");
         } else {
            patronService.activatePatron(patronId);
            System.out.println("✅ Patron activated.");
         }

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   // ============================================================
   //                   LENDING OPERATIONS
   // ============================================================

   private static void checkoutBook() {
      try {
         System.out.println("─── CHECKOUT BOOK ───");

         System.out.print("Patron ID: ");
         String patronId = scanner.nextLine();

         System.out.print("Book ISBN: ");
         String isbn = scanner.nextLine();

         BorrowingRecord record = lendingService.checkoutBook(patronId, isbn);
         Book book = bookService.getBookByISBN(isbn);
         Patron patron = patronService.getPatron(patronId);

         System.out.println("\n✅ Checkout successful!");
         System.out.println("   Patron: " + patron.getName());
         System.out.println("   Book: " + book.getTitle());
         System.out.println("   Due Date: " + record.getDueDate());
         System.out.println("   Record ID: " + record.getRecordId());

      } catch (Exception e) {
         System.out.println("❌ Checkout failed: " + e.getMessage());
      }
   }

   private static void returnBook() {
      try {
         System.out.println("─── RETURN BOOK ───");

         System.out.print("Enter Record ID (or leave blank to com.library.search by Patron ID): ");
         String input = scanner.nextLine();

         if (input.isEmpty()) {
            System.out.print("Patron ID: ");
            String patronId = scanner.nextLine();

            List<BorrowingRecord> activeRecords = patronService.getPatronActiveBorrowings(patronId);

            if (activeRecords.isEmpty()) {
               System.out.println("❌ No active borrowings found.");
               return;
            }

            System.out.println("\nActive Borrowings:");
            for (int i = 0; i < activeRecords.size(); i++) {
               BorrowingRecord record = activeRecords.get(i);
               Book book = bookService.getBookByISBN(record.getBookIsbn());
               System.out.println("  " + (i + 1) + ". " + book.getTitle() + " (Record: " + record.getRecordId() + ")");
            }

            System.out.print("\nSelect book to return (1-" + activeRecords.size() + "): ");
            int selection = scanner.nextInt();
            scanner.nextLine();

            if (selection < 1 || selection > activeRecords.size()) {
               System.out.println("❌ Invalid selection.");
               return;
            }

            input = activeRecords.get(selection - 1).getRecordId();
         }

         String finalInput = input;
         BorrowingRecord record = lendingService.getAllActiveBorrowings().stream()
                 .filter(r -> r.getRecordId().equals(finalInput))
                 .findFirst()
                 .orElse(null);

         if (record == null) {
            System.out.println("❌ Record not found or already returned.");
            return;
         }

         Book book = bookService.getBookByISBN(record.getBookIsbn());

         lendingService.returnBook(input);

         System.out.println("\n✅ Book returned successfully!");
         System.out.println("   Book: " + book.getTitle());

         if (record.isOverdue()) {
            double fine = config.getFinePerDay() * record.getDaysOverdue();
            System.out.println("   ⚠️ Book was " + record.getDaysOverdue() + " days overdue");
            System.out.println("   💰 Fine: $" + String.format("%.2f", fine));
         }

      } catch (Exception e) {
         System.out.println("❌ Return failed: " + e.getMessage());
      }
   }

   private static void viewActiveBorrowings() {
      System.out.println("─── ALL ACTIVE BORROWINGS ───\n");
      List<BorrowingRecord> activeRecords = lendingService.getAllActiveBorrowings();

      if (activeRecords.isEmpty()) {
         System.out.println("  No active borrowings.");
      } else {
         for (BorrowingRecord record : activeRecords) {
            try {
               Book book = bookService.getBookByISBN(record.getBookIsbn());
               Patron patron = patronService.getPatron(record.getPatronId());

               System.out.println("  • " + book.getTitle());
               System.out.println("    Borrowed by: " + patron.getName() + " (" + record.getPatronId() + ")");
               System.out.println("    Due: " + record.getDueDate());
               if (record.checkIfOverdue()) {
                  System.out.println("    ⚠️ OVERDUE by " + record.getDaysOverdue() + " days");
               }
               System.out.println();
            } catch (Exception e) {
               System.out.println("    ❌ Error loading details");
            }
         }
      }

      System.out.println("Total: " + activeRecords.size() + " active borrowings");
   }

   private static void viewOverdueBooks() {
      System.out.println("─── OVERDUE BOOKS ───\n");
      List<BorrowingRecord> overdueRecords = lendingService.getAllOverdueRecords();

      if (overdueRecords.isEmpty()) {
         System.out.println("  ✅ No overdue books!");
      } else {
         for (BorrowingRecord record : overdueRecords) {
            try {
               Book book = bookService.getBookByISBN(record.getBookIsbn());
               Patron patron = patronService.getPatron(record.getPatronId());
               double fine = config.getFinePerDay() * record.getDaysOverdue();

               System.out.println("  • " + book.getTitle());
               System.out.println("    Borrowed by: " + patron.getName());
               System.out.println("    Days Overdue: " + record.getDaysOverdue());
               System.out.println("    Fine: $" + String.format("%.2f", fine));
               System.out.println();
            } catch (Exception e) {
               System.out.println("    ❌ Error loading details");
            }
         }
      }

      System.out.println("Total: " + overdueRecords.size() + " overdue books");
   }

   private static void calculateFine() {
      System.out.print("Enter Record ID: ");
      String recordId = scanner.nextLine();

      try {
         double fine = lendingService.calculateFine(recordId);
         System.out.println("\n💰 Fine Amount: $" + String.format("%.2f", fine));

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   // ============================================================
   //                   SEARCH OPERATIONS
   // ============================================================

   private static void searchByTitle() {
      System.out.print("Enter title to com.library.search: ");
      String title = scanner.nextLine();

      List<Book> results = bookService.searchBooks("title", title);
      System.out.println("\n✅ Found " + results.size() + " book(s):\n");
      displayBookList(results);
   }

   private static void searchByAuthor() {
      System.out.print("Enter author name: ");
      String author = scanner.nextLine();

      List<Book> results = bookService.searchBooks("author", author);
      System.out.println("\n✅ Found " + results.size() + " book(s):\n");
      displayBookList(results);
   }

   private static void searchByISBN() {
      System.out.print("Enter ISBN: ");
      String isbn = scanner.nextLine();

      try {
         List<Book> results = bookService.searchBooks("isbn", isbn);
         System.out.println("\n✅ Book found:\n");
         displayBookList(results);
      } catch (Exception e) {
         System.out.println("❌ Book not found.");
      }
   }

   private static void searchByGenre() {
      System.out.print("Enter genre: ");
      String genre = scanner.nextLine();

      List<Book> results = bookService.getBooksByGenre(genre);
      System.out.println("\n✅ Found " + results.size() + " book(s):\n");
      displayBookList(results);
   }

   // ============================================================
   //                   INVENTORY OPERATIONS
   // ============================================================

   private static void viewBooksByGenre() {
      System.out.println("\n📚 Books by Genre:\n");
      inventoryService.getBookCountByGenre().forEach((genre, count) ->
              System.out.println("  " + genre + ": " + count + " books")
      );
   }

   private static void viewBooksByAuthor() {
      System.out.println("\n👤 Books by Author:\n");
      inventoryService.getBookCountByAuthor().forEach((author, count) ->
              System.out.println("  " + author + ": " + count + " books")
      );
   }

   private static void checkLowAvailability() {
      List<String> lowAvail = inventoryService.checkLowAvailability();

      if (lowAvail.isEmpty()) {
         System.out.println("✅ All genres have good availability!");
      } else {
         System.out.println("⚠️ Genres with low availability (< 30%):");
         lowAvail.forEach(genre -> System.out.println("  • " + genre));
      }
   }

   // ============================================================
   //                   RESERVATION OPERATIONS
   // ============================================================

   private static void reserveBook() {
      try {
         System.out.print("Patron ID: ");
         String patronId = scanner.nextLine();

         System.out.print("Book ISBN: ");
         String isbn = scanner.nextLine();

         Reservation reservation = reservationService.reserveBook(patronId, isbn);
         Book book = bookService.getBookByISBN(isbn);

         System.out.println("\n✅ Reservation created!");
         System.out.println("   Book: " + book.getTitle());
         System.out.println("   Reservation ID: " + reservation.getReservationId());
         System.out.println("   Status: " + reservation.getStatus());

      } catch (Exception e) {
         System.out.println("❌ Reservation failed: " + e.getMessage());
      }
   }

   private static void cancelReservation() {
      System.out.print("Enter Reservation ID: ");
      String reservationId = scanner.nextLine();

      System.out.print("Reason for cancellation: ");
      String reason = scanner.nextLine();

      try {
         reservationService.cancelReservation(reservationId, reason);
         System.out.println("✅ Reservation cancelled.");

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   private static void viewMyReservations() {
      System.out.print("Enter Patron ID: ");
      String patronId = scanner.nextLine();

      try {
         List<Reservation> reservations = reservationService.getPatronReservations(patronId);

         System.out.println("\n─── YOUR RESERVATIONS ───\n");

         if (reservations.isEmpty()) {
            System.out.println("  No reservations.");
         } else {
            for (Reservation res : reservations) {
               Book book = bookService.getBookByISBN(res.getBookIsbn());
               System.out.println("  • " + book.getTitle());
               System.out.println("    Reservation ID: " + res.getReservationId());
               System.out.println("    Status: " + res.getStatus());
               System.out.println("    Reserved on: " + res.getReservationDate());
               System.out.println();
            }
         }

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   private static void viewBookReservations() {
      System.out.print("Enter Book ISBN: ");
      String isbn = scanner.nextLine();

      try {
         List<Reservation> reservations = reservationService.getBookReservations(isbn);
         Book book = bookService.getBookByISBN(isbn);

         System.out.println("\n─── RESERVATIONS FOR: " + book.getTitle() + " ───\n");

         if (reservations.isEmpty()) {
            System.out.println("  No reservations for this book.");
         } else {
            for (int i = 0; i < reservations.size(); i++) {
               Reservation res = reservations.get(i);
               Patron patron = patronService.getPatron(res.getPatronId());
               System.out.println("  " + (i + 1) + ". " + patron.getName());
               System.out.println("     Status: " + res.getStatus());
               System.out.println();
            }
         }

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   // ============================================================
   //                   BRANCH OPERATIONS
   // ============================================================

   private static void viewAllBranches() {
      System.out.println("─── ALL BRANCHES ───\n");
      List<LibraryBranch> branches = branchService.getAllBranches();

      for (LibraryBranch branch : branches) {
         System.out.println("  • " + branch.getName() + " (" + branch.getBranchId() + ")");
         System.out.println("    Address: " + branch.getAddress());
         System.out.println("    Status: " + (branch.isOpen() ? "Open" : "Closed"));
         System.out.println("    Books: " + branch.getTotalBooks());
         System.out.println();
      }
   }

   private static void viewBranchInventory() {
      System.out.print("Enter Branch ID: ");
      String branchId = scanner.nextLine();

      try {
         List<Book> books = branchService.getBranchInventory(branchId);
         LibraryBranch branch = branchService.getBranch(branchId);

         System.out.println("\n─── INVENTORY FOR " + branch.getName() + " ───\n");
         displayBookList(books);
         System.out.println("\nTotal: " + books.size() + " books");

      } catch (Exception e) {
         System.out.println("❌ Error: " + e.getMessage());
      }
   }

   private static void transferBook() {
      try {
         System.out.print("Book ISBN: ");
         String isbn = scanner.nextLine();

         System.out.print("From Branch ID: ");
         String fromBranch = scanner.nextLine();

         System.out.print("To Branch ID: ");
         String toBranch = scanner.nextLine();

         branchService.transferBook(isbn, fromBranch, toBranch);

         System.out.println("✅ Book transferred successfully!");

      } catch (Exception e) {
         System.out.println("❌ Transfer failed: " + e.getMessage());
      }
   }

   // ============================================================
   //                   HELPER METHODS
   // ============================================================

   /**
    * Helper method to display a list of books
    */
   private static void displayBookList(List<Book> books) {
      if (books.isEmpty()) {
         System.out.println("  No books found");
         return;
      }

      for (Book book : books) {
         System.out.println("  • " + book.getTitle() + " by " + book.getAuthor() +
                 " (" + book.getPublicationYear() + ") - " +
                 (book.isAvailable() ? "✅ Available" : "❌ Borrowed") +
                 " [ISBN: " + book.getIsbn() + "]");
      }
   }

   /**
    * Displays final system statistics
    */
   private static void displayStatistics() {
      System.out.println("╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                 SYSTEM STATISTICS                          ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();

      System.out.println("📚 BOOKS:");
      System.out.println("   Total Books:          " + bookService.getTotalBookCount());
      System.out.println("   Available Books:      " + bookService.getAvailableBookCount());
      System.out.println("   Borrowed Books:       " + bookService.getBorrowedBookCount());
      System.out.println();

      System.out.println("👥 PATRONS:");
      System.out.println("   Total Patrons:        " + patronService.getTotalPatronCount());
      System.out.println("   Active Patrons:       " + patronService.getActivePatronCount());
      System.out.println();

      System.out.println("📖 LENDING:");
      System.out.println("   Active Borrowings:    " + lendingService.getActiveBorrowingCount());
      System.out.println("   Overdue Books:        " + lendingService.getOverdueCount());

      if (config.isReservationsEnabled()) {
         System.out.println();
         System.out.println("🔖 RESERVATIONS:");
         System.out.println("   Active Reservations:  " + reservationService.getActiveReservationCount());
      }

      if (config.isMultiBranchEnabled()) {
         System.out.println();
         System.out.println("🏢 BRANCHES:");
         System.out.println("   Total Branches:       " + branchService.getTotalBranchCount());
         System.out.println("   Open Branches:        " + branchService.getOpenBranchCount());
      }

      System.out.println();
   }

   /**
    * Press enter to continue helper
    */
   private static void pressEnterToContinue() {
      System.out.println("\nPress Enter to continue...");
      scanner.nextLine();
   }

   /**
    * Cleanup and shutdown
    */
   private static void shutdown() {
      System.out.println("\n╔════════════════════════════════════════════════════════════╗");
      System.out.println("║                   SYSTEM SHUTDOWN                          ║");
      System.out.println("╚════════════════════════════════════════════════════════════╝");
      System.out.println();

      Logger.logSystemEvent("SHUTDOWN", "Library Management System shutting down");
      Logger.flush();
      Logger.close();

      System.out.println("Thank you for using Library Management System!");
      System.out.println("Goodbye!");
   }
}