package com.library.observer;

/**
 * Subject interface for the Observer Pattern
 * Defines the contract for objects that can be observed
 *
 * Design Pattern: Observer Pattern
 * - Maintains a list of observers
 * - Provides methods to attach/detach observers
 * - Notifies all observers when state changes
 *
 * Design Principles Applied:
 * - Dependency Inversion: Depend on Observer abstraction
 * - Single Responsibility: Only manages com.library.observer registration and notification
 * - Open/Closed: Can work with any Observer implementation
 *
 * @author Sanu-Kumar
 */
public interface Subject {

   /**
    * Attaches an com.library.observer to this subject
    * Observer will be notified of all future changes
    *
    * @param observer Observer to attach
    */
   void attach(Observer observer);

   /**
    * Detaches an com.library.observer from this subject
    * Observer will no longer receive notifications
    *
    * @param observer Observer to detach
    */
   void detach(Observer observer);

   /**
    * Notifies all attached observers with a message
    *
    * @param message Notification message
    */
   void notifyObservers(String message);

   /**
    * Gets the number of currently attached observers
    *
    * @return Observer count
    */
   int getObserverCount();

   /**
    * Checks if an com.library.observer is attached
    *
    * @param observer Observer to check
    * @return true if com.library.observer is attached
    */
   boolean hasObserver(Observer observer);

   /**
    * Detaches all observers
    */
   void detachAll();
}