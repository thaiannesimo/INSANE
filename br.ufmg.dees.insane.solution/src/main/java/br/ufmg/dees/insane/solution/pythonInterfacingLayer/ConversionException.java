package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

/**
 * Exception class for handling errors during data conversion processes.
 * 
 * @author Saulo Castro
 * @since 25/05/2025
 * @version 1.0
 */
@SuppressWarnings("serial")
public class ConversionException extends Exception {

  /**
   * Constructs a ConversionException with the specified detail message.
   *
   * @param message The detail message.
   */
  public ConversionException(String message) {
    super(message);
  }

  /**
   * Constructs a ConversionException with the specified detail message and
   * cause.
   *
   * @param message The detail message.
   * @param cause The cause (a throwable cause).
   */
  public ConversionException(String message, Throwable cause) {
    super(message, cause);
  }
}