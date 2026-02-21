package com.library.observer;

/**
 * Observer interface for the Observer Pattern
 * Defines the contract for objects that should be notified of changes
 *
 * Design Pattern: Observer Pattern
 * - Defines a one-to-many dependency between objects
 * - When one object changes state, all dependents are notified
 *
 * Design Principles Applied:
 * - Dependency Inversion: Depend on abstraction, not concrete classes
 * - Interface Segregation: Minimal, focused interface
 * - Open/Closed: Open for extension, closed for modification
 *
 * Use Case: Notify patrons when reserved books become available
 *
 * @author Sanu-Kumar
 */
public interface Observer {

   /**
    * Called when the observed subject's state changes
    *
    * @param message Notification message
    */
   void update(String message);

   /**
    * Gets the com.library.observer's unique identifier
    *
    * @return Observer ID (e.g., patron ID)
    */
   String getObserverId();

   /**
    * Gets the com.library.observer type for logging/debugging
    *
    * @return Observer type (e.g., "Patron", "System")
    */
   default String getObserverType() {
      return this.getClass().getSimpleName();
   }
}