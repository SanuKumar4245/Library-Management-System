package com.library.service;

import com.library.model.LibraryBranch;
import com.library.model.Book;
import com.library.repository.BranchRepository;
import com.library.repository.BookRepository;
import com.library.exception.BranchNotFoundException;
import com.library.exception.InvalidOperationException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.util.List;

/**
 * Service for multi-branch library operations
 * Handles branch management and inter-branch book transfers
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles branch operations
 * - Separation of Concerns: Branch logic separated from book/patron logic
 *
 * Optional Extension: Multi-branch Support
 *
 * @author Sanu-Kumar
 */
public class BranchService {

   private final BranchRepository branchRepository;
   private final BookRepository bookRepository;

   /**
    * Constructor with dependency injection
    *
    * @param branchRepository Repository for branch data
    * @param bookRepository Repository for book data
    */
   public BranchService(BranchRepository branchRepository,
                        BookRepository bookRepository) {
      if (branchRepository == null) {
         throw new IllegalArgumentException("BranchRepository cannot be null");
      }
      if (bookRepository == null) {
         throw new IllegalArgumentException("BookRepository cannot be null");
      }

      this.branchRepository = branchRepository;
      this.bookRepository = bookRepository;

      Logger.info("BranchService", "Service initialized");
   }

   /**
    * Adds a new library branch
    *
    * @param branch Branch to add
    */
   public void addBranch(LibraryBranch branch) {
      Logger.info("BranchService", "Adding branch: " +
              (branch != null ? branch.getBranchId() : "null"));

      // Validate branch
      if (branch == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "branch")
         );
      }

      if (branch.getBranchId() == null || branch.getBranchId().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.BRANCH_ID_REQUIRED);
      }

      if (branch.getName() == null || branch.getName().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.BRANCH_NAME_REQUIRED);
      }

      // Check if branch already exists
      if (branchRepository.exists(branch.getBranchId())) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.BRANCH_ALREADY_EXISTS, branch.getBranchId())
         );
      }

      // Save branch
      branchRepository.save(branch);

      Logger.logOperation("BRANCH_ADD",
              "Added branch: " + branch.getName() + " (ID: " + branch.getBranchId() + ")");
   }

   /**
    * Updates a branch
    *
    * @param branch Branch with updated information
    */
   public void updateBranch(LibraryBranch branch) {
      Logger.info("BranchService", "Updating branch: " +
              (branch != null ? branch.getBranchId() : "null"));

      if (branch == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "branch")
         );
      }

      // Check if branch exists
      if (!branchRepository.exists(branch.getBranchId())) {
         throw new BranchNotFoundException(
                 ErrorMessages.format(ErrorMessages.BRANCH_NOT_FOUND, branch.getBranchId()),
                 branch.getBranchId()
         );
      }

      // Update branch
      branchRepository.update(branch);

      Logger.logOperation("BRANCH_UPDATE",
              "Updated branch: " + branch.getName() + " (ID: " + branch.getBranchId() + ")");
   }

   /**
    * Gets a branch by ID
    *
    * @param branchId Branch ID
    * @return LibraryBranch object
    */
   public LibraryBranch getBranch(String branchId) {
      Logger.debug("BranchService", "Getting branch: " + branchId);

      if (branchId == null || branchId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.BRANCH_ID_REQUIRED);
      }

      return branchRepository.findById(branchId);
   }

   /**
    * Gets all branches
    *
    * @return List of all branches
    */
   public List<LibraryBranch> getAllBranches() {
      Logger.debug("BranchService", "Getting all branches");
      return branchRepository.findAll();
   }

   /**
    * Gets all open branches
    *
    * @return List of open branches
    */
   public List<LibraryBranch> getOpenBranches() {
      Logger.debug("BranchService", "Getting open branches");
      return branchRepository.findAllOpen();
   }

   /**
    * Gets books at a specific branch
    *
    * @param branchId Branch ID
    * @return List of books at the branch
    */
   public List<Book> getBranchInventory(String branchId) {
      Logger.debug("BranchService", "Getting inventory for branch: " + branchId);

      // Verify branch exists
      branchRepository.findById(branchId);

      return bookRepository.findByBranchId(branchId);
   }

   /**
    * Transfers a book from one branch to another
    *
    * @param isbn Book ISBN
    * @param fromBranchId Source branch ID
    * @param toBranchId Destination branch ID
    * @throws InvalidOperationException if transfer cannot be performed
    */
   public void transferBook(String isbn, String fromBranchId, String toBranchId) {
      Logger.info("BranchService",
              String.format("Transfer request: ISBN=%s, from=%s, to=%s",
                      isbn, fromBranchId, toBranchId));

      // Validate inputs
      if (isbn == null || isbn.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.ISBN_REQUIRED);
      }

      if (fromBranchId == null || fromBranchId.trim().isEmpty()) {
         throw new IllegalArgumentException("Source branch ID required");
      }

      if (toBranchId == null || toBranchId.trim().isEmpty()) {
         throw new IllegalArgumentException("Destination branch ID required");
      }

      // Check if same branch
      if (fromBranchId.equals(toBranchId)) {
         throw new InvalidOperationException(
                 ErrorMessages.TRANSFER_SAME_BRANCH
         );
      }

      // Get branches
      LibraryBranch fromBranch = branchRepository.findById(fromBranchId);
      LibraryBranch toBranch = branchRepository.findById(toBranchId);

      // Get book
      Book book = bookRepository.findByIsbn(isbn);

      // Check if book is at source branch
      if (!fromBranchId.equals(book.getBranchId())) {
         throw new InvalidOperationException(
                 ErrorMessages.format(ErrorMessages.BOOK_NOT_AT_BRANCH, fromBranch.getName())
         );
      }

      // Check if book is available (not borrowed)
      if (!book.isAvailable()) {
         throw new InvalidOperationException(
                 "Cannot transfer borrowed book. Book must be returned first."
         );
      }

      // Perform transfer
      fromBranch.removeBook(isbn);
      toBranch.addBook(isbn);
      book.setBranchId(toBranchId);

      // Update repositories
      branchRepository.update(fromBranch);
      branchRepository.update(toBranch);
      bookRepository.update(book);

      Logger.logOperation("BOOK_TRANSFER",
              String.format("Transferred book %s from %s to %s",
                      book.getTitle(), fromBranch.getName(), toBranch.getName()));
   }

   /**
    * Finds which branches have a specific book
    *
    * @param isbn Book ISBN
    * @return List of branches that have the book
    */
   public List<LibraryBranch> findBranchesWithBook(String isbn) {
      Logger.debug("BranchService", "Finding branches with book: " + isbn);

      if (isbn == null || isbn.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.ISBN_REQUIRED);
      }

      return branchRepository.findBranchesWithBook(isbn);
   }

   /**
    * Opens a branch
    *
    * @param branchId Branch ID
    */
   public void openBranch(String branchId) {
      Logger.info("BranchService", "Opening branch: " + branchId);

      LibraryBranch branch = branchRepository.findById(branchId);
      branch.setOpen(true);
      branchRepository.update(branch);

      Logger.logOperation("BRANCH_OPEN", "Opened branch: " + branch.getName());
   }

   /**
    * Closes a branch
    *
    * @param branchId Branch ID
    */
   public void closeBranch(String branchId) {
      Logger.info("BranchService", "Closing branch: " + branchId);

      LibraryBranch branch = branchRepository.findById(branchId);
      branch.setOpen(false);
      branchRepository.update(branch);

      Logger.logOperation("BRANCH_CLOSE", "Closed branch: " + branch.getName());
   }

   /**
    * Gets total branch count
    *
    * @return Total branch count
    */
   public long getTotalBranchCount() {
      return branchRepository.count();
   }

   /**
    * Gets open branch count
    *
    * @return Open branch count
    */
   public long getOpenBranchCount() {
      return branchRepository.countOpen();
   }
}