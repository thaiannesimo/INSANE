package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

/**
 * Exception thrown when no Python interpreter is available within the specified timeout.
 *
 * <p>This exception is used in conjunction with the {@code PythonSessionManager} class
 * to signal that an interpreter could not be obtained from the pool within the defined
 * timeout period.
 *
 * <p>Typical usage example:
 *
 * <pre>{@code
 * try {
 *     SharedInterpreter interp = manager.getInterpreter(5, TimeUnit.SECONDS);
 *     // Use the interpreter
 * } catch (InterpreterUnavailableException e) {
 *     System.out.println("No interpreter available: " + e.getMessage());
 * }
 * }</pre>
 *
 * <p>This allows the system to gracefully handle situations where all interpreters
 * are currently busy, avoiding indefinite blocking and enabling fallback logic
 * such as retries, alternative processing, or user notifications.
 *
 * @see PythonSessionManager
 * @author Saulo
 * @since 25/05/2025
 * @version 1.0
 */
@SuppressWarnings("serial")
public class InterpreterUnavailableException extends Exception {

    /**
     * Constructs a new {@code InterpreterUnavailableException} with the specified detail message.
     *
     * @param message the detail message explaining the cause of the exception
     */
    public InterpreterUnavailableException(String message) {
        super(message);
    }

    /**
     * Constructs a new {@code InterpreterUnavailableException} with the specified detail message
     * and cause.
     *
     * @param message the detail message explaining the cause of the exception
     * @param cause   the cause (which is saved for later retrieval by the {@link #getCause()} method)
     */
    public InterpreterUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a new {@code InterpreterUnavailableException} with the specified cause.
     *
     * @param cause the cause (which is saved for later retrieval by the {@link #getCause()} method)
     */
    public InterpreterUnavailableException(Throwable cause) {
        super(cause);
    }
}
