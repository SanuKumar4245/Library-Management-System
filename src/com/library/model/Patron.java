package com.library.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Library Patron (Member)
 *
 * Design Principles Applied:
 * - Encapsulation: Private fields with controlled access
 * - Single Responsibility: Only represents patron data and basic operations
 * - Information Hiding: Borrowing history is encapsulated
 *
 * @author Sanu-Kumar
 */
public class Patron {
   private final String patronId; // Immutable unique identifier
   private String name;
   private String email;
   private String phone;
   private String address;
   private List<String> borrowingHistory; // List of BorrowingRecord IDs
   private int currentBorrowedBooksCount;
   private boolean isActive;

   // Borrowing limits (can be overridden in subclasses if needed)
   private static final int DEFAULT_MAX_BOOKS = 5;
   private static final int DEFAULT_BORROWING_PERIOD_DAYS = 14;

   /**
    * Constructor for creating a new Patron
    *
    * @param patronId Unique patron identifier
    * @param name Patron's full name
    * @param email Patron's email address
    * @param phone Patron's phone number
    */
   public Patron(String patronId, String name, String email, String phone) {
      this.patronId = patronId;
      this.name = name;
      this.email = email;
      this.phone = phone;
      this.borrowingHistory = new ArrayList<>();
      this.currentBorrowedBooksCount = 0;
      this.isActive = true;
   }

   /**
    * Full constructor with all fields
    */
   public Patron(String patronId, String name, String email, String phone, String address) {
      this(patronId, name, email, phone);
      this.address = address;
   }

   // Getters
   public String getPatronId() {
      return patronId;
   }

   public String getName() {
      return name;
   }

   public String getEmail() {
      return email;
   }

   public String getPhone() {
      return phone;
   }

   public String getAddress() {
      return address;
   }

   /**
    * Returns a copy of borrowing history to maintain encapsulation
    * Prevents external modification of internal list
    */
   public List<String> getBorrowingHistory() {
      return new ArrayList<>(borrowingHistory);
   }

   public int getCurrentBorrowedBooksCount() {
      return currentBorrowedBooksCount;
   }

   public boolean isActive() {
      return isActive;
   }

   public int getMaxBooksAllowed() {
      return DEFAULT_MAX_BOOKS;
   }

   public int getBorrowingPeriodDays() {
      return DEFAULT_BORROWING_PERIOD_DAYS;
   }

   // Setters
   public void setName(String name) {
      this.name = name;
   }

   public void setEmail(String email) {
      this.email = email;
   }

   public void setPhone(String phone) {
      this.phone = phone;
   }

   public void setAddress(String address) {
      this.address = address;
   }

   public void setActive(boolean active) {
      isActive = active;
   }

   /**
    * Business method to add a borrowing record to history
    * Encapsulates the logic of tracking borrowing history
    *
    * @param recordId The ID of the borrowing record
    */
   public void addBorrowingRecord(String recordId) {
      borrowingHistory.add(recordId);
      currentBorrowedBooksCount++;
   }

   /**
    * Business method to mark a book as returned
    * Decrements the count of currently borrowed books
    */
   public void returnBook() {
      if (currentBorrowedBooksCount > 0) {
         currentBorrowedBooksCount--;
      }
   }

   /**
    * Checks if patron can borrow more books
    *
    * @return true if patron hasn't reached borrowing limit
    */
   public boolean canBorrowMoreBooks() {
      return isActive && currentBorrowedBooksCount < getMaxBooksAllowed();
   }

   /**
    * Gets the number of books patron can still borrow
    *
    * @return Available borrowing capacity
    */
   public int getRemainingBorrowingCapacity() {
      return getMaxBooksAllowed() - currentBorrowedBooksCount;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) return true;
      if (o == null || getClass() != o.getClass()) return false;
      Patron patron = (Patron) o;
      return Objects.equals(patronId, patron.patronId);
   }

   @Override
   public int hashCode() {
      return Objects.hash(patronId);
   }

   @Override
   public String toString() {
      return "Patron{" +
              "patronId='" + patronId + '\'' +
              ", name='" + name + '\'' +
              ", email='" + email + '\'' +
              ", phone='" + phone + '\'' +
              ", currentBorrowedBooksCount=" + currentBorrowedBooksCount +
              ", isActive=" + isActive +
              ", maxBooksAllowed=" + getMaxBooksAllowed() +
              '}';
   }
}