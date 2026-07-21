package com.library.model;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a Library Branch
 *
 * Design Principles Applied:
 * - Encapsulation: Private fields with controlled access
 * - Single Responsibility: Only represents branch data
 * - Composition: Contains collection of book ISBNs
 *
 * Optional Extension: Multi-branch Support
 *
 * @author Sanu-Kumar
 */
public class LibraryBranch {
   private final String branchId; // Immutable unique identifier
   private String name;
   private String address;
   private String phone;
   private String email;
   private Set<String> bookIsbnCollection; // Books available at this branch
   private boolean isOpen;

   /**
    * Constructor for creating a new library branch
    *
    * @param branchId Unique branch identifier
    * @param name Branch name
    * @param address Branch physical address
    */
   public LibraryBranch(String branchId, String name, String address) {
      this.branchId = branchId;
      this.name = name;
      this.address = address;
      this.bookIsbnCollection = new HashSet<>();
      this.isOpen = true;
   }

   /**
    * Full constructor with all fields
    */
   public LibraryBranch(String branchId, String name, String address,
                        String phone, String email) {
      this(branchId, name, address);
      this.phone = phone;
      this.email = email;
   }

   // Getters
   public String getBranchId() {
      return branchId;
   }

   public String getName() {
      return name;
   }

   public String getAddress() {
      return address;
   }

   public String getPhone() {
      return phone;
   }

   public String getEmail() {
      return email;
   }

   /**
    * Returns a copy of book collection to maintain encapsulation
    */
   public Set<String> getBookIsbnCollection() {
      return new HashSet<>(bookIsbnCollection);
   }

   public boolean isOpen() {
      return isOpen;
   }

   // Setters
   public void setName(String name) {
      this.name = name;
   }

   public void setAddress(String address) {
      this.address = address;
   }

   public void setPhone(String phone) {
      this.phone = phone;
   }

   public void setEmail(String email) {
      this.email = email;
   }

   public void setOpen(boolean open) {
      isOpen = open;
   }

   /**
    * Adds a book to this branch's inventory
    *
    * @param isbn ISBN of the book to add
    * @return true if book was added, false if already existed
    */
   public boolean addBook(String isbn) {
      return bookIsbnCollection.add(isbn);
   }

   /**
    * Removes a book from this branch's inventory
    *
    * @param isbn ISBN of the book to remove
    * @return true if book was removed, false if didn't exist
    */
   public boolean removeBook(String isbn) {
      return bookIsbnCollection.remove(isbn);
   }

   /**
    * Checks if this branch has a specific book
    *
    * @param isbn ISBN to check
    * @return true if book exists in this branch
    */
   public boolean hasBook(String isbn) {
      return bookIsbnCollection.contains(isbn);
   }

   /**
    * Gets the total number of unique books at this branch
    *
    * @return Number of books
    */
   public int getTotalBooks() {
      return bookIsbnCollection.size();
   }

   /**
    * Transfers a book from this branch to another branch
    *
    * @param isbn ISBN of book to transfer
    * @param targetBranch Branch to transfer to
    * @return true if transfer successful
    */
   public boolean transferBookTo(String isbn, LibraryBranch targetBranch) {
      if (this.removeBook(isbn)) {
         targetBranch.addBook(isbn);
         return true;
      }
      return false;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      LibraryBranch that = (LibraryBranch) o;
      return Objects.equals(branchId, that.branchId);
   }

   @Override
   public int hashCode() {
      return Objects.hash(branchId);
   }

   @Override
   public String toString() {
      return "LibraryBranch{" +
              "branchId='" + branchId + '\'' +
              ", name='" + name + '\'' +
              ", address='" + address + '\'' +
              ", totalBooks=" + bookIsbnCollection.size() +
              ", isOpen=" + isOpen +
              '}';
   }
}