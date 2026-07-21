package com.library.repository;

import com.library.model.LibraryBranch;
import com.library.exception.BranchNotFoundException;
import com.library.constants.ErrorMessages;
import com.library.util.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Repository for LibraryBranch entity
 * Handles all data access operations for library branches
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles branch data access
 * - Repository Pattern: Abstracts data storage implementation
 * - Thread-Safe: Uses ConcurrentHashMap
 *
 * Optional Extension: Multi-branch Support
 *
 * @author Sanu-Kumar
 */
public class BranchRepository {

   // In-memory storage: BranchId -> LibraryBranch
   private final Map<String, LibraryBranch> branches;

   /**
    * Constructor - initializes the com.library.repository
    */
   public BranchRepository() {
      this.branches = new ConcurrentHashMap<>();
      Logger.info("BranchRepository", "Repository initialized");
   }

   /**
    * Saves a library branch
    *
    * @param branch Branch to save
    */
   public void save(LibraryBranch branch) {
      if (branch == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "branch")
         );
      }

      if (branch.getBranchId() == null || branch.getBranchId().trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.BRANCH_ID_REQUIRED);
      }

      branches.put(branch.getBranchId(), branch);
      Logger.info("BranchRepository", "Branch saved: " + branch.getBranchId());
   }

   /**
    * Finds a branch by ID
    *
    * @param branchId Branch ID
    * @return LibraryBranch object
    * @throws BranchNotFoundException if not found
    */
   public LibraryBranch findById(String branchId) {
      if (branchId == null || branchId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.BRANCH_ID_REQUIRED);
      }

      LibraryBranch branch = branches.get(branchId);
      if (branch == null) {
         throw new BranchNotFoundException(
                 ErrorMessages.format(ErrorMessages.BRANCH_NOT_FOUND, branchId),
                 branchId
         );
      }

      return branch;
   }

   /**
    * Finds a branch by ID, returns Optional
    *
    * @param branchId Branch ID
    * @return Optional containing branch if found
    */
   public Optional<LibraryBranch> findByIdOptional(String branchId) {
      if (branchId == null || branchId.trim().isEmpty()) {
         return Optional.empty();
      }
      return Optional.ofNullable(branches.get(branchId));
   }

   /**
    * Finds all branches
    *
    * @return List of all branches
    */
   public List<LibraryBranch> findAll() {
      return new ArrayList<>(branches.values());
   }

   /**
    * Finds branches by name (partial match, case-insensitive)
    *
    * @param name Name or partial name to com.library.search
    * @return List of matching branches
    */
   public List<LibraryBranch> findByName(String name) {
      if (name == null || name.trim().isEmpty()) {
         return new ArrayList<>();
      }

      String searchTerm = name.trim().toLowerCase();
      return branches.values().stream()
              .filter(branch -> branch.getName().toLowerCase().contains(searchTerm))
              .collect(Collectors.toList());
   }

   /**
    * Finds all open branches
    *
    * @return List of open branches
    */
   public List<LibraryBranch> findAllOpen() {
      return branches.values().stream()
              .filter(LibraryBranch::isOpen)
              .collect(Collectors.toList());
   }

   /**
    * Finds all closed branches
    *
    * @return List of closed branches
    */
   public List<LibraryBranch> findAllClosed() {
      return branches.values().stream()
              .filter(branch -> !branch.isOpen())
              .collect(Collectors.toList());
   }

   /**
    * Finds branches that have a specific book
    *
    * @param isbn Book ISBN
    * @return List of branches with the book
    */
   public List<LibraryBranch> findBranchesWithBook(String isbn) {
      if (isbn == null || isbn.trim().isEmpty()) {
         return new ArrayList<>();
      }

      return branches.values().stream()
              .filter(branch -> branch.hasBook(isbn))
              .collect(Collectors.toList());
   }

   /**
    * Updates a branch
    *
    * @param branch Branch with updated information
    */
   public void update(LibraryBranch branch) {
      if (branch == null) {
         throw new IllegalArgumentException(
                 ErrorMessages.format(ErrorMessages.NULL_ARGUMENT, "branch")
         );
      }

      if (!exists(branch.getBranchId())) {
         throw new BranchNotFoundException(
                 ErrorMessages.format(ErrorMessages.BRANCH_NOT_FOUND, branch.getBranchId()),
                 branch.getBranchId()
         );
      }

      branches.put(branch.getBranchId(), branch);
      Logger.info("BranchRepository", "Branch updated: " + branch.getBranchId());
   }

   /**
    * Deletes a branch
    *
    * @param branchId Branch ID
    */
   public void delete(String branchId) {
      if (branchId == null || branchId.trim().isEmpty()) {
         throw new IllegalArgumentException(ErrorMessages.BRANCH_ID_REQUIRED);
      }

      if (!exists(branchId)) {
         throw new BranchNotFoundException(
                 ErrorMessages.format(ErrorMessages.BRANCH_NOT_FOUND, branchId),
                 branchId
         );
      }

      branches.remove(branchId);
      Logger.info("BranchRepository", "Branch deleted: " + branchId);
   }

   /**
    * Checks if a branch exists
    *
    * @param branchId Branch ID
    * @return true if exists
    */
   public boolean exists(String branchId) {
      if (branchId == null || branchId.trim().isEmpty()) {
         return false;
      }
      return branches.containsKey(branchId);
   }

   /**
    * Counts total branches
    *
    * @return Total count
    */
   public long count() {
      return branches.size();
   }

   /**
    * Counts open branches
    *
    * @return Open branch count
    */
   public long countOpen() {
      return branches.values().stream()
              .filter(LibraryBranch::isOpen)
              .count();
   }

   /**
    * Deletes all branches
    */
   public void deleteAll() {
      branches.clear();
      Logger.warning("BranchRepository", "All branches deleted");
   }

   /**
    * Checks if com.library.repository is empty
    *
    * @return true if empty
    */
   public boolean isEmpty() {
      return branches.isEmpty();
   }
}