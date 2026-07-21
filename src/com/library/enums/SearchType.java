package com.library.enums;

/**
 * Enum representing different types of book com.library.search criteria
 *
 * Design Principles Applied:
 * - Type Safety: Prevents invalid com.library.search types
 * - Strategy Pattern Support: Each type corresponds to a com.library.search strategy
 * - Single Responsibility: Defines all available com.library.search options
 *
 * @author Sanu-Kumar
 */
public enum SearchType {
   /**
    * Search books by title
    */
   TITLE("Title", "Search by book title"),

   /**
    * Search books by author name
    */
   AUTHOR("Author", "Search by author name"),

   /**
    * Search books by ISBN
    */
   ISBN("ISBN", "Search by ISBN number"),

   /**
    * Search books by genre/category
    */
   GENRE("Genre", "Search by genre or category"),

   /**
    * Search books by publication year
    */
   YEAR("Year", "Search by publication year"),

   /**
    * Search books by keywords (title + author)
    */
   KEYWORD("Keyword", "Search by keywords in title or author"),

   /**
    * Search available books only
    */
   AVAILABLE("Available", "Search only available books");

   private final String displayName;
   private final String description;

   /**
    * Constructor for SearchType enum
    *
    * @param displayName Human-readable name
    * @param description Description of the com.library.search type
    */
   SearchType(String displayName, String description) {
      this.displayName = displayName;
      this.description = description;
   }

   /**
    * Gets the display name of the com.library.search type
    *
    * @return Display name
    */
   public String getDisplayName() {
      return displayName;
   }

   /**
    * Gets the description of the com.library.search type
    *
    * @return Description
    */
   public String getDescription() {
      return description;
   }

   /**
    * Checks if this com.library.search type requires exact matching
    *
    * @return true if exact match required (ISBN)
    */
   public boolean requiresExactMatch() {
      return this == ISBN;
   }

   /**
    * Checks if this com.library.search type supports partial matching
    *
    * @return true if partial match is allowed
    */
   public boolean supportsPartialMatch() {
      return this == TITLE || this == AUTHOR || this == KEYWORD;
   }

   /**
    * Checks if this com.library.search type is case-sensitive
    *
    * @return true if case-sensitive (ISBN)
    */
   public boolean isCaseSensitive() {
      return this == ISBN;
   }

   /**
    * Gets validation pattern for this com.library.search type
    *
    * @return Regex pattern for validation, or null if no specific pattern
    */
   public String getValidationPattern() {
      switch (this) {
         case ISBN:
            return "^(?:ISBN(?:-1[03])?:? )?(?=[0-9X]{10}$|(?=(?:[0-9]+[- ]){3})" +
                    "[- 0-9X]{13}$|97[89][0-9]{10}$|(?=(?:[0-9]+[- ]){4})[- 0-9]{17}$)" +
                    "(?:97[89][- ]?)?[0-9]{1,5}[- ]?[0-9]+[- ]?[0-9]+[- ]?[0-9X]$";
         case YEAR:
            return "^(19|20)\\d{2}$"; // Years from 1900-2099
         default:
            return null;
      }
   }

   /**
    * Parses a string to SearchType enum
    * Case-insensitive matching
    *
    * @param type String representation of com.library.search type
    * @return Corresponding SearchType enum
    * @throws IllegalArgumentException if type is invalid
    */
   public static SearchType fromString(String type) {
      if (type == null || type.trim().isEmpty()) {
         throw new IllegalArgumentException("Search type cannot be null or empty");
      }

      for (SearchType searchType : SearchType.values()) {
         if (searchType.name().equalsIgnoreCase(type.trim()) ||
                 searchType.displayName.equalsIgnoreCase(type.trim())) {
            return searchType;
         }
      }

      throw new IllegalArgumentException("Unknown com.library.search type: " + type);
   }

   /**
    * Gets all com.library.search types that support text-based queries
    *
    * @return Array of text-searchable types
    */
   public static SearchType[] getTextSearchTypes() {
      return new SearchType[]{TITLE, AUTHOR, KEYWORD, GENRE};
   }

   /**
    * Gets the default com.library.search type
    *
    * @return Default SearchType (TITLE)
    */
   public static SearchType getDefault() {
      return TITLE;
   }

   @Override
   public String toString() {
      return displayName;
   }
}