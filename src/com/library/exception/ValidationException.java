package com.library.exception;

/**
 * Exception thrown when data validation fails
 *
 * Design Principles Applied:
 * - Single Responsibility: Handles validation-related errors only
 * - Fail-Fast: Stops execution immediately when validation fails
 * - Clear Communication: Provides specific validation error messages
 *
 * This is a runtime com.library.exception (unchecked) to avoid cluttering code with try-catch blocks
 * for validation errors that should be prevented by proper input handling.
 *
 * @author Sanu-Kumar
 */
public class ValidationException extends RuntimeException {

   private static final long serialVersionUID = 1L;

   private String fieldName;
   private Object invalidValue;

   /**
    * Constructs a new ValidationException with the specified message
    *
    * @param message Detailed validation error message
    */
   public ValidationException(String message) {
      super(message);
   }

   /**
    * Constructs a new ValidationException with message and cause
    *
    * @param message Detailed validation error message
    * @param cause The underlying cause of the validation failure
    */
   public ValidationException(String message, Throwable cause) {
      super(message, cause);
   }

   /**
    * Constructs a new ValidationException with field information
    *
    * @param message Detailed validation error message
    * @param fieldName Name of the field that failed validation
    * @param invalidValue The invalid value that was provided
    */
   public ValidationException(String message, String fieldName, Object invalidValue) {
      super(message);
      this.fieldName = fieldName;
      this.invalidValue = invalidValue;
   }

   /**
    * Gets the name of the field that failed validation
    *
    * @return Field name, or null if not set
    */
   public String getFieldName() {
      return fieldName;
   }

   /**
    * Gets the invalid value that caused the validation failure
    *
    * @return Invalid value, or null if not set
    */
   public Object getInvalidValue() {
      return invalidValue;
   }

   /**
    * Sets the field name
    *
    * @param fieldName Name of the field
    */
   public void setFieldName(String fieldName) {
      this.fieldName = fieldName;
   }

   /**
    * Sets the invalid value
    *
    * @param invalidValue The invalid value
    */
   public void setInvalidValue(Object invalidValue) {
      this.invalidValue = invalidValue;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder(super.toString());

      if (fieldName != null) {
         sb.append(" [Field: ").append(fieldName);

         if (invalidValue != null) {
            sb.append(", Value: ").append(invalidValue);
         }

         sb.append("]");
      }

      return sb.toString();
   }
}