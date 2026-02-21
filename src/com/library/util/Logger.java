package com.library.util;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

/**
 * Centralized logging utility for the Library Management System
 * Uses Java's built-in java.com.library.util.logging framework
 *
 * Design Principles Applied:
 * - Single Responsibility: Only handles logging operations
 * - Singleton Pattern: Ensures single logger instance across application
 * - Separation of Concerns: Isolates logging logic from business logic
 * - DRY: Centralized logging configuration and methods
 *
 * Features:
 * - Console and file logging
 * - Different log levels (INFO, WARNING, SEVERE)
 * - Automatic log rotation
 * - Formatted output with timestamps
 *
 * @author Sanu-Kumar
 */
public final class Logger {

   // The underlying Java logger
   private static final java.util.logging.Logger LOGGER =
           java.util.logging.Logger.getLogger("LibraryManagementSystem");

   // Logger configuration
   private static final String LOG_FILE_NAME = "library.log";
   private static final int MAX_LOG_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
   private static final int LOG_FILE_COUNT = 5; // Keep 5 log files

   // Formatter for timestamps
   private static final DateTimeFormatter DATE_TIME_FORMATTER =
           DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

   // Flag to track if logger has been initialized
   private static boolean initialized = false;

   // Private constructor prevents instantiation (Singleton pattern)
   private Logger() {
      throw new AssertionError("Cannot instantiate Logger utility class");
   }

   /**
    * Static initializer block - runs when class is loaded
    * Sets up the logger configuration
    */
   static {
      initialize();
   }

   /**
    * Initializes the logger with file and console handlers
    * This method is called automatically when the class is loaded
    */
   private static void initialize() {
      if (initialized) {
         return;
      }

      try {
         // Remove default handlers
         java.util.logging.Logger rootLogger = java.util.logging.Logger.getLogger("");
         Handler[] handlers = rootLogger.getHandlers();
         for (Handler handler : handlers) {
            rootLogger.removeHandler(handler);
         }

         // Create and configure file handler (with rotation)
         FileHandler fileHandler = new FileHandler(
                 LOG_FILE_NAME,
                 MAX_LOG_FILE_SIZE,
                 LOG_FILE_COUNT,
                 true // append mode
         );
         fileHandler.setFormatter(new CustomFormatter());
         fileHandler.setLevel(Level.ALL);

         // Create and configure console handler
         ConsoleHandler consoleHandler = new ConsoleHandler();
         consoleHandler.setFormatter(new CustomFormatter());
         consoleHandler.setLevel(Level.INFO); // Only INFO and above to console

         // Add handlers to logger
         LOGGER.addHandler(fileHandler);
         LOGGER.addHandler(consoleHandler);
         LOGGER.setLevel(Level.ALL);
         LOGGER.setUseParentHandlers(false);

         initialized = true;

         // Log initialization success
         LOGGER.info("Logger initialized successfully");

      } catch (IOException e) {
         System.err.println("Failed to initialize logger: " + e.getMessage());
         e.printStackTrace();

         // Fallback to console-only logging
         ConsoleHandler consoleHandler = new ConsoleHandler();
         consoleHandler.setFormatter(new CustomFormatter());
         LOGGER.addHandler(consoleHandler);
         LOGGER.setLevel(Level.ALL);

         initialized = true;
      }
   }

   /**
    * Logs an informational message
    * Use for general information about system operation
    *
    * @param message The message to log
    */
   public static void info(String message) {
      LOGGER.info(message);
   }

   /**
    * Logs an informational message with class context
    *
    * @param className Name of the class logging the message
    * @param message The message to log
    */
   public static void info(String className, String message) {
      LOGGER.info(formatMessage(className, message));
   }

   /**
    * Logs a warning message
    * Use for potentially harmful situations
    *
    * @param message The warning message to log
    */
   public static void warning(String message) {
      LOGGER.warning(message);
   }

   /**
    * Logs a warning message with class context
    *
    * @param className Name of the class logging the message
    * @param message The warning message to log
    */
   public static void warning(String className, String message) {
      LOGGER.warning(formatMessage(className, message));
   }

   /**
    * Logs an error message
    * Use for error events that might still allow the application to continue
    *
    * @param message The error message to log
    */
   public static void error(String message) {
      LOGGER.severe(message);
   }

   /**
    * Logs an error message with class context
    *
    * @param className Name of the class logging the message
    * @param message The error message to log
    */
   public static void error(String className, String message) {
      LOGGER.severe(formatMessage(className, message));
   }

   /**
    * Logs an error message with com.library.exception details
    *
    * @param message The error message to log
    * @param exception The com.library.exception that occurred
    */
   public static void error(String message, Throwable exception) {
      LOGGER.log(Level.SEVERE, message, exception);
   }

   /**
    * Logs an error message with class context and com.library.exception details
    *
    * @param className Name of the class logging the message
    * @param message The error message to log
    * @param exception The com.library.exception that occurred
    */
   public static void error(String className, String message, Throwable exception) {
      LOGGER.log(Level.SEVERE, formatMessage(className, message), exception);
   }

   /**
    * Logs a debug message (uses FINE level)
    * Use for detailed debugging information
    *
    * @param message The debug message to log
    */
   public static void debug(String message) {
      LOGGER.fine(message);
   }

   /**
    * Logs a debug message with class context
    *
    * @param className Name of the class logging the message
    * @param message The debug message to log
    */
   public static void debug(String className, String message) {
      LOGGER.fine(formatMessage(className, message));
   }

   /**
    * Logs method entry (for detailed tracing)
    *
    * @param className Name of the class
    * @param methodName Name of the method being entered
    */
   public static void entering(String className, String methodName) {
      LOGGER.entering(className, methodName);
   }

   /**
    * Logs method entry with parameters (for detailed tracing)
    *
    * @param className Name of the class
    * @param methodName Name of the method being entered
    * @param params Method parameters
    */
   public static void entering(String className, String methodName, Object[] params) {
      LOGGER.entering(className, methodName, params);
   }

   /**
    * Logs method exit (for detailed tracing)
    *
    * @param className Name of the class
    * @param methodName Name of the method being exited
    */
   public static void exiting(String className, String methodName) {
      LOGGER.exiting(className, methodName);
   }

   /**
    * Logs method exit with return value (for detailed tracing)
    *
    * @param className Name of the class
    * @param methodName Name of the method being exited
    * @param result The return value
    */
   public static void exiting(String className, String methodName, Object result) {
      LOGGER.exiting(className, methodName, result);
   }

   /**
    * Sets the logging level
    *
    * @param level The logging level (ALL, FINEST, FINER, FINE, CONFIG, INFO, WARNING, SEVERE, OFF)
    */
   public static void setLevel(Level level) {
      LOGGER.setLevel(level);
   }

   /**
    * Checks if a given log level is currently enabled
    *
    * @param level The level to check
    * @return true if the level is loggable
    */
   public static boolean isLoggable(Level level) {
      return LOGGER.isLoggable(level);
   }

   /**
    * Formats a message with class name prefix
    *
    * @param className Name of the class
    * @param message The message
    * @return Formatted message
    */
   private static String formatMessage(String className, String message) {
      return "[" + className + "] " + message;
   }

   /**
    * Custom formatter for log records
    * Formats: [TIMESTAMP] [LEVEL] MESSAGE
    */
   private static class CustomFormatter extends Formatter {

      @Override
      public String format(LogRecord record) {
         StringBuilder sb = new StringBuilder();

         // Timestamp
         sb.append("[");
         sb.append(LocalDateTime.now().format(DATE_TIME_FORMATTER));
         sb.append("] ");

         // Level
         sb.append("[");
         sb.append(record.getLevel().getName());
         sb.append("] ");

         // Source (class and method)
         if (record.getSourceClassName() != null) {
            sb.append("[");
            // Get simple class name (without package)
            String className = record.getSourceClassName();
            int lastDot = className.lastIndexOf('.');
            if (lastDot > 0) {
               className = className.substring(lastDot + 1);
            }
            sb.append(className);

            if (record.getSourceMethodName() != null) {
               sb.append(".");
               sb.append(record.getSourceMethodName());
            }
            sb.append("] ");
         }

         // Message
         sb.append(formatMessage(record));
         sb.append(System.lineSeparator());

         // Exception (if present)
         if (record.getThrown() != null) {
            sb.append("Exception: ");
            sb.append(record.getThrown().toString());
            sb.append(System.lineSeparator());

            // Stack trace
            for (StackTraceElement element : record.getThrown().getStackTrace()) {
               sb.append("    at ");
               sb.append(element.toString());
               sb.append(System.lineSeparator());
            }
         }

         return sb.toString();
      }
   }

   /**
    * Logs a business operation (custom method for tracking important events)
    *
    * @param operation Name of the operation (e.g., "BOOK_CHECKOUT", "BOOK_RETURN")
    * @param details Additional details about the operation
    */
   public static void logOperation(String operation, String details) {
      info(String.format("[OPERATION] %s - %s", operation, details));
   }

   /**
    * Logs a business operation with user context
    *
    * @param operation Name of the operation
    * @param userId ID of the user performing the operation
    * @param details Additional details
    */
   public static void logOperation(String operation, String userId, String details) {
      info(String.format("[OPERATION] %s by %s - %s", operation, userId, details));
   }

   /**
    * Logs system events (startup, shutdown, configuration changes)
    *
    * @param event Name of the system event
    * @param message Event details
    */
   public static void logSystemEvent(String event, String message) {
      info(String.format("[SYSTEM] %s - %s", event, message));
   }

   /**
    * Flushes all handlers (ensures all logs are written)
    * Useful before application shutdown
    */
   public static void flush() {
      for (Handler handler : LOGGER.getHandlers()) {
         handler.flush();
      }
   }

   /**
    * Closes all handlers (cleanup)
    * Should be called on application shutdown
    */
   public static void close() {
      for (Handler handler : LOGGER.getHandlers()) {
         handler.close();
      }
   }
}