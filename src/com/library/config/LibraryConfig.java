package com.library.config;

import com.library.constants.LibraryConstants;
import com.library.util.Logger;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * Configuration manager for the Library Management System
 * Handles loading, saving, and accessing configuration library.properties
 *
 * Design Principles Applied:
 * - Single Responsibility: Only manages configuration
 * - Singleton Pattern: Single configuration instance
 * - Separation of Concerns: Configuration separated from business logic
 * - Open/Closed: Easy to add new configuration library.properties
 *
 * Features:
 * - Load configuration from library.properties file
 * - Save configuration to library.properties file
 * - Default configuration values
 * - Runtime configuration updates
 *
 * @author Sanu-Kumar
 */
public final class LibraryConfig {

   // Singleton instance
   private static LibraryConfig instance;

   // Properties object to hold configuration
   private Properties properties;

   // Configuration file name
   private static final String CONFIG_FILE = "library.library.properties";

   // Configuration keys
   public static final String KEY_MAX_BOOKS_PER_PATRON = "library.patron.max.books";
   public static final String KEY_BORROWING_PERIOD_DAYS = "library.borrowing.period.days";
   public static final String KEY_FINE_PER_DAY = "library.fine.per.day";
   public static final String KEY_MAX_FINE_PER_BOOK = "library.fine.max.per.book";
   public static final String KEY_GRACE_PERIOD_DAYS = "library.grace.period.days";
   public static final String KEY_MAX_RENEWALS = "library.max.renewals";
   public static final String KEY_RESERVATION_PICKUP_HOURS = "library.reservation.pickup.hours";
   public static final String KEY_MAX_RESERVATIONS_PER_PATRON = "library.reservation.max.per.patron";
   public static final String KEY_SYSTEM_NAME = "library.system.name";
   public static final String KEY_LOG_LEVEL = "library.log.level";
   public static final String KEY_ENABLE_RESERVATIONS = "library.feature.reservations.enabled";
   public static final String KEY_ENABLE_MULTI_BRANCH = "library.feature.multibranch.enabled";
   public static final String KEY_ENABLE_RECOMMENDATIONS = "library.feature.recommendations.enabled";

   /**
    * Private constructor (Singleton pattern)
    * Initializes configuration with default values
    */
   private LibraryConfig() {
      properties = new Properties();
      loadDefaultConfiguration();
      loadConfigurationFromFile();
   }

   /**
    * Gets the singleton instance of LibraryConfig
    *
    * @return LibraryConfig instance
    */
   public static synchronized LibraryConfig getInstance() {
      if (instance == null) {
         instance = new LibraryConfig();
      }
      return instance;
   }

   /**
    * Loads default configuration values
    * These are used if no configuration file exists or library.properties are missing
    */
   private void loadDefaultConfiguration() {
      // Borrowing settings
      properties.setProperty(KEY_MAX_BOOKS_PER_PATRON,
              String.valueOf(LibraryConstants.DEFAULT_MAX_BOOKS_PER_PATRON));
      properties.setProperty(KEY_BORROWING_PERIOD_DAYS,
              String.valueOf(LibraryConstants.DEFAULT_BORROWING_PERIOD_DAYS));

      // Fine settings
      properties.setProperty(KEY_FINE_PER_DAY,
              String.valueOf(LibraryConstants.FINE_PER_DAY));
      properties.setProperty(KEY_MAX_FINE_PER_BOOK,
              String.valueOf(LibraryConstants.MAX_FINE_PER_BOOK));
      properties.setProperty(KEY_GRACE_PERIOD_DAYS,
              String.valueOf(LibraryConstants.GRACE_PERIOD_DAYS));

      // Renewal settings
      properties.setProperty(KEY_MAX_RENEWALS,
              String.valueOf(LibraryConstants.MAX_RENEWALS));

      // Reservation settings
      properties.setProperty(KEY_RESERVATION_PICKUP_HOURS,
              String.valueOf(LibraryConstants.RESERVATION_PICKUP_HOURS));
      properties.setProperty(KEY_MAX_RESERVATIONS_PER_PATRON,
              String.valueOf(LibraryConstants.MAX_RESERVATIONS_PER_PATRON));

      // System settings
      properties.setProperty(KEY_SYSTEM_NAME, LibraryConstants.SYSTEM_NAME);
      properties.setProperty(KEY_LOG_LEVEL, "INFO");

      // Feature flags
      properties.setProperty(KEY_ENABLE_RESERVATIONS, "true");
      properties.setProperty(KEY_ENABLE_MULTI_BRANCH, "true");
      properties.setProperty(KEY_ENABLE_RECOMMENDATIONS, "true");

      Logger.info("LibraryConfig", "Default configuration loaded");
   }

   /**
    * Loads configuration from library.properties file
    * If file doesn't exist, uses default configuration
    */
   private void loadConfigurationFromFile() {
      try (InputStream input = new FileInputStream(CONFIG_FILE)) {
         properties.load(input);
         Logger.info("LibraryConfig", "Configuration loaded from file: " + CONFIG_FILE);
      } catch (IOException e) {
         Logger.warning("LibraryConfig",
                 "Configuration file not found. Using default configuration. " +
                         "File: " + CONFIG_FILE);
         // Save default configuration to file
         saveConfiguration();
      }
   }

   /**
    * Saves current configuration to library.properties file
    *
    * @return true if save successful, false otherwise
    */
   public boolean saveConfiguration() {
      try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
         properties.store(output, "Library Management System Configuration");
         Logger.info("LibraryConfig", "Configuration saved to file: " + CONFIG_FILE);
         return true;
      } catch (IOException e) {
         Logger.error("LibraryConfig", "Failed to save configuration", e);
         return false;
      }
   }

   /**
    * Gets a string property value
    *
    * @param key Property key
    * @return Property value, or null if not found
    */
   public String getString(String key) {
      return properties.getProperty(key);
   }

   /**
    * Gets a string property value with default
    *
    * @param key Property key
    * @param defaultValue Default value if property not found
    * @return Property value or default
    */
   public String getString(String key, String defaultValue) {
      return properties.getProperty(key, defaultValue);
   }

   /**
    * Gets an integer property value
    *
    * @param key Property key
    * @return Property value as integer
    * @throws NumberFormatException if value cannot be parsed as integer
    */
   public int getInt(String key) {
      String value = properties.getProperty(key);
      if (value == null) {
         throw new IllegalArgumentException("Property not found: " + key);
      }
      return Integer.parseInt(value);
   }

   /**
    * Gets an integer property value with default
    *
    * @param key Property key
    * @param defaultValue Default value if property not found or invalid
    * @return Property value as integer or default
    */
   public int getInt(String key, int defaultValue) {
      try {
         String value = properties.getProperty(key);
         return value != null ? Integer.parseInt(value) : defaultValue;
      } catch (NumberFormatException e) {
         Logger.warning("LibraryConfig",
                 "Invalid integer value for key: " + key + ". Using default: " + defaultValue);
         return defaultValue;
      }
   }

   /**
    * Gets a double property value
    *
    * @param key Property key
    * @return Property value as double
    * @throws NumberFormatException if value cannot be parsed as double
    */
   public double getDouble(String key) {
      String value = properties.getProperty(key);
      if (value == null) {
         throw new IllegalArgumentException("Property not found: " + key);
      }
      return Double.parseDouble(value);
   }

   /**
    * Gets a double property value with default
    *
    * @param key Property key
    * @param defaultValue Default value if property not found or invalid
    * @return Property value as double or default
    */
   public double getDouble(String key, double defaultValue) {
      try {
         String value = properties.getProperty(key);
         return value != null ? Double.parseDouble(value) : defaultValue;
      } catch (NumberFormatException e) {
         Logger.warning("LibraryConfig",
                 "Invalid double value for key: " + key + ". Using default: " + defaultValue);
         return defaultValue;
      }
   }

   /**
    * Gets a boolean property value
    *
    * @param key Property key
    * @return Property value as boolean (true if "true", ignoring case)
    */
   public boolean getBoolean(String key) {
      String value = properties.getProperty(key);
      return Boolean.parseBoolean(value);
   }

   /**
    * Gets a boolean property value with default
    *
    * @param key Property key
    * @param defaultValue Default value if property not found
    * @return Property value as boolean or default
    */
   public boolean getBoolean(String key, boolean defaultValue) {
      String value = properties.getProperty(key);
      return value != null ? Boolean.parseBoolean(value) : defaultValue;
   }

   /**
    * Sets a property value
    *
    * @param key Property key
    * @param value Property value
    */
   public void setProperty(String key, String value) {
      properties.setProperty(key, value);
      Logger.debug("LibraryConfig", "Property set: " + key + " = " + value);
   }

   /**
    * Sets an integer property value
    *
    * @param key Property key
    * @param value Property value
    */
   public void setProperty(String key, int value) {
      setProperty(key, String.valueOf(value));
   }

   /**
    * Sets a double property value
    *
    * @param key Property key
    * @param value Property value
    */
   public void setProperty(String key, double value) {
      setProperty(key, String.valueOf(value));
   }

   /**
    * Sets a boolean property value
    *
    * @param key Property key
    * @param value Property value
    */
   public void setProperty(String key, boolean value) {
      setProperty(key, String.valueOf(value));
   }

   /**
    * Checks if a property exists
    *
    * @param key Property key
    * @return true if property exists
    */
   public boolean hasProperty(String key) {
      return properties.containsKey(key);
   }

   /**
    * Removes a property
    *
    * @param key Property key
    * @return Previous value associated with key, or null
    */
   public String removeProperty(String key) {
      Object value = properties.remove(key);
      Logger.debug("LibraryConfig", "Property removed: " + key);
      return value != null ? value.toString() : null;
   }

   /**
    * Reloads configuration from file
    * Discards any unsaved changes
    */
   public void reload() {
      properties.clear();
      loadDefaultConfiguration();
      loadConfigurationFromFile();
      Logger.info("LibraryConfig", "Configuration reloaded");
   }

   /**
    * Resets configuration to defaults
    * Discards all custom settings
    */
   public void resetToDefaults() {
      properties.clear();
      loadDefaultConfiguration();
      Logger.info("LibraryConfig", "Configuration reset to defaults");
   }

   // ==================== CONVENIENCE METHODS ====================

   /**
    * Gets maximum books a patron can borrow
    *
    * @return Max books per patron
    */
   public int getMaxBooksPerPatron() {
      return getInt(KEY_MAX_BOOKS_PER_PATRON,
              LibraryConstants.DEFAULT_MAX_BOOKS_PER_PATRON);
   }

   /**
    * Gets borrowing period in days
    *
    * @return Borrowing period
    */
   public int getBorrowingPeriodDays() {
      return getInt(KEY_BORROWING_PERIOD_DAYS,
              LibraryConstants.DEFAULT_BORROWING_PERIOD_DAYS);
   }

   /**
    * Gets fine amount per day
    *
    * @return Fine per day
    */
   public double getFinePerDay() {
      return getDouble(KEY_FINE_PER_DAY, LibraryConstants.FINE_PER_DAY);
   }

   /**
    * Gets maximum fine per book
    *
    * @return Max fine per book
    */
   public double getMaxFinePerBook() {
      return getDouble(KEY_MAX_FINE_PER_BOOK, LibraryConstants.MAX_FINE_PER_BOOK);
   }

   /**
    * Gets grace period in days before fines start
    *
    * @return Grace period days
    */
   public int getGracePeriodDays() {
      return getInt(KEY_GRACE_PERIOD_DAYS, LibraryConstants.GRACE_PERIOD_DAYS);
   }

   /**
    * Gets maximum number of renewals allowed
    *
    * @return Max renewals
    */
   public int getMaxRenewals() {
      return getInt(KEY_MAX_RENEWALS, LibraryConstants.MAX_RENEWALS);
   }

   /**
    * Gets reservation pickup time limit in hours
    *
    * @return Pickup hours
    */
   public int getReservationPickupHours() {
      return getInt(KEY_RESERVATION_PICKUP_HOURS,
              LibraryConstants.RESERVATION_PICKUP_HOURS);
   }

   /**
    * Gets maximum reservations per patron
    *
    * @return Max reservations per patron
    */
   public int getMaxReservationsPerPatron() {
      return getInt(KEY_MAX_RESERVATIONS_PER_PATRON,
              LibraryConstants.MAX_RESERVATIONS_PER_PATRON);
   }

   /**
    * Gets system name
    *
    * @return System name
    */
   public String getSystemName() {
      return getString(KEY_SYSTEM_NAME, LibraryConstants.SYSTEM_NAME);
   }

   /**
    * Checks if reservation feature is enabled
    *
    * @return true if enabled
    */
   public boolean isReservationsEnabled() {
      return getBoolean(KEY_ENABLE_RESERVATIONS, true);
   }

   /**
    * Checks if multi-branch feature is enabled
    *
    * @return true if enabled
    */
   public boolean isMultiBranchEnabled() {
      return getBoolean(KEY_ENABLE_MULTI_BRANCH, true);
   }

   /**
    * Checks if recommendations feature is enabled
    *
    * @return true if enabled
    */
   public boolean isRecommendationsEnabled() {
      return getBoolean(KEY_ENABLE_RECOMMENDATIONS, true);
   }

   /**
    * Prints all configuration library.properties to console (for debugging)
    */
   public void printConfiguration() {
      System.out.println("=== Library Configuration ===");
      properties.forEach((key, value) ->
              System.out.println(key + " = " + value)
      );
      System.out.println("============================");
   }

   /**
    * Gets all library.properties as a Properties object (copy)
    *
    * @return Copy of library.properties
    */
   public Properties getAllProperties() {
      Properties copy = new Properties();
      copy.putAll(properties);
      return copy;
   }
}