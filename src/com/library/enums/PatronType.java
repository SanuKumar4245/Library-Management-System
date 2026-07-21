package com.library.enums;

/**
 * Enum representing different types of library patrons
 * Each type has different privileges and borrowing limits
 *
 * Design Principles Applied:
 * - Type Safety: Prevents invalid patron types
 * - Strategy Pattern Support: Different types have different behaviors
 * - Single Responsibility: Defines patron categories and their privileges
 *
 * @author Sanu-Kumar
 */
public enum PatronType {
   /**
    * Regular patron with standard privileges
    */
   REGULAR("Regular", 5, 14, 0.0),

   /**
    * Student patron with extended borrowing period
    */
   STUDENT("Student", 7, 21, 0.5),

   /**
    * Premium patron with maximum privileges
    */
   PREMIUM("Premium", 10, 30, 0.0),

   /**
    * Faculty/Staff with professional privileges
    */
   FACULTY("Faculty", 15, 45, 0.0),

   /**
    * Senior citizen with extended privileges
    */
   SENIOR("Senior", 8, 21, 0.5),

   /**
    * Child patron with limited privileges
    */
   CHILD("Child", 3, 14, 0.0);

   private final String displayName;
   private final int maxBooksAllowed;
   private final int borrowingPeriodDays;
   private final double discountPercentage; // Discount on fines

   /**
    * Constructor for PatronType enum
    *
    * @param displayName Human-readable name
    * @param maxBooksAllowed Maximum books patron can borrow
    * @param borrowingPeriodDays Default borrowing period in days
    * @param discountPercentage Discount on late fees (0.0 to 1.0)
    */
   PatronType(String displayName, int maxBooksAllowed, int borrowingPeriodDays,
              double discountPercentage) {
      this.displayName = displayName;
      this.maxBooksAllowed = maxBooksAllowed;
      this.borrowingPeriodDays = borrowingPeriodDays;
      this.discountPercentage = discountPercentage;
   }

   /**
    * Gets the display name of the patron type
    *
    * @return Display name
    */
   public String getDisplayName() {
      return displayName;
   }

   /**
    * Gets the maximum number of books this patron type can borrow
    *
    * @return Maximum books allowed
    */
   public int getMaxBooksAllowed() {
      return maxBooksAllowed;
   }

   /**
    * Gets the default borrowing period for this patron type
    *
    * @return Borrowing period in days
    */
   public int getBorrowingPeriodDays() {
      return borrowingPeriodDays;
   }

   /**
    * Gets the discount percentage on fines for this patron type
    *
    * @return Discount percentage (0.0 to 1.0)
    */
   public double getDiscountPercentage() {
      return discountPercentage;
   }

   /**
    * Calculates fine amount with discount applied
    *
    * @param baseFine Base fine amount before discount
    * @return Fine amount after applying discount
    */
   public double calculateFineWithDiscount(double baseFine) {
      return baseFine * (1.0 - discountPercentage);
   }

   /**
    * Checks if this patron type has premium privileges
    *
    * @return true if patron is PREMIUM or FACULTY
    */
   public boolean isPremium() {
      return this == PREMIUM || this == FACULTY;
   }

   /**
    * Checks if this patron type is eligible for discounts
    *
    * @return true if discount percentage is greater than 0
    */
   public boolean hasDiscount() {
      return discountPercentage > 0.0;
   }

   /**
    * Compares privilege level of this type with another
    * Higher privilege = can borrow more books
    *
    * @param other PatronType to compare with
    * @return positive if this has higher privilege, negative if lower, 0 if equal
    */
   public int comparePrivilege(PatronType other) {
      return Integer.compare(this.maxBooksAllowed, other.maxBooksAllowed);
   }

   /**
    * Parses a string to PatronType enum
    * Case-insensitive matching
    *
    * @param type String representation of patron type
    * @return Corresponding PatronType enum
    * @throws IllegalArgumentException if type is invalid
    */
   public static PatronType fromString(String type) {
      if (type == null || type.trim().isEmpty()) {
         throw new IllegalArgumentException("Patron type cannot be null or empty");
      }

      for (PatronType patronType : PatronType.values()) {
         if (patronType.name().equalsIgnoreCase(type.trim()) ||
                 patronType.displayName.equalsIgnoreCase(type.trim())) {
            return patronType;
         }
      }

      throw new IllegalArgumentException("Unknown patron type: " + type);
   }

   /**
    * Gets the default patron type for new registrations
    *
    * @return Default PatronType (REGULAR)
    */
   public static PatronType getDefault() {
      return REGULAR;
   }

   @Override
   public String toString() {
      return displayName + " (Max: " + maxBooksAllowed + " books, " +
              borrowingPeriodDays + " days)";
   }
}