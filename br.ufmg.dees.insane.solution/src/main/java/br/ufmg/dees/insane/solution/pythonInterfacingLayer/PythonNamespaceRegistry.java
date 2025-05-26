package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import jep.SharedInterpreter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the registration of Python variable names within Python interpreter
 * sessions to prevent namespace collisions.
 *
 * <p>This class is implemented as a Singleton and provides thread-safe
 * operations for:
 * <ul>
 *   <li>Registering variable names in a Python interpreter session.</li>
 *   <li>Checking name availability within a given interpreter.</li>
 *   <li>Unregistering variables to release namespace usage.</li>
 * </ul>
 *
 * <p>This registry ensures that multiple Java components interacting with the
 * same Python interpreter do not accidentally overwrite each other's variables.
 *
 * <p>It does not manage the interpreter itself, nor does it delete variables
 * from the Python memory — that responsibility belongs to {@link PythonVariableBinder}.
 *
 * <p>Example usage:
 * <pre>{@code
 * PythonNamespaceRegistry registry = PythonNamespaceRegistry.getInstance();
 * if (registry.register(interpreter, "my_var")) {
 *     // Safe to use "my_var" in this interpreter
 * } else {
 *     throw new IllegalStateException("Variable already in use.");
 * }
 * }</pre>
 *
 * @author Saulo
 * @version 2.1
 */
public class PythonNamespaceRegistry {

    /** Singleton instance of the registry. */
    private static final PythonNamespaceRegistry INSTANCE = new PythonNamespaceRegistry();

    /**
     * Map associating each Python interpreter instance with a set of
     * variable names currently in use within that interpreter's namespace.
     */
    private final Map<SharedInterpreter, Set<String>> namespaceMap = new HashMap<>();

    /** Private constructor to enforce Singleton pattern. */
    private PythonNamespaceRegistry() {}

    /**
     * Returns the singleton instance of the registry.
     *
     * @return The {@code PythonNamespaceRegistry} singleton instance.
     */
    public static PythonNamespaceRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Registers a variable name in the specified Python interpreter's namespace.
     *
     * @param interpreter The {@code SharedInterpreter} instance.
     * @param variableName The name of the Python variable to register.
     * @return {@code true} if the name was successfully registered;
     *         {@code false} if the name is already in use.
     */
    public synchronized boolean register(SharedInterpreter interpreter, String variableName) {
        namespaceMap.computeIfAbsent(interpreter, k -> new HashSet<>());
        Set<String> variables = namespaceMap.get(interpreter);
        if (variables.contains(variableName)) {
            return false;
        }
        variables.add(variableName);
        return true;
    }

    /**
     * Unregisters a variable name from the specified Python interpreter's namespace.
     *
     * @param interpreter The {@code SharedInterpreter} instance.
     * @param variableName The name of the Python variable to unregister.
     * @return {@code true} if the name was successfully unregistered;
     *         {@code false} if the name was not previously registered.
     */
    public synchronized boolean unregister(SharedInterpreter interpreter, String variableName) {
        Set<String> variables = namespaceMap.get(interpreter);
        if (variables == null || !variables.contains(variableName)) {
            return false;
        }
        variables.remove(variableName);
        if (variables.isEmpty()) {
            namespaceMap.remove(interpreter);
        }
        return true;
    }

    /**
     * Checks whether a given variable name is available (i.e., not already
     * registered) in the specified Python interpreter's namespace.
     *
     * @param interpreter The {@code SharedInterpreter} instance.
     * @param variableName The variable name to check.
     * @return {@code true} if the name is available;
     *         {@code false} if it is already in use.
     */
    public synchronized boolean isNameAvailable(SharedInterpreter interpreter, String variableName) {
        Set<String> variables = namespaceMap.get(interpreter);
        return variables == null || !variables.contains(variableName);
    }

    /**
     * Clears all registered variable names associated with the specified interpreter.
     *
     * <p>This should typically be called when the interpreter is being closed
     * or disposed of.
     *
     * @param interpreter The {@code SharedInterpreter} instance to clear.
     */
    public synchronized void clear(SharedInterpreter interpreter) {
        namespaceMap.remove(interpreter);
    }

    /**
     * Clears all registrations from the registry.
     *
     * <p><strong>Warning:</strong> This affects all interpreters and should be
     * used with caution, typically only in shutdown hooks or testing environments.
     */
    public synchronized void clearAll() {
        namespaceMap.clear();
    }

    /**
     * Retrieves the set of registered variable names for a given interpreter.
     *
     * @param interpreter The {@code SharedInterpreter} instance.
     * @return A {@code Set<String>} of variable names currently registered;
     *         returns {@code null} if no variables are registered.
     */
    public synchronized Set<String> getRegisteredNames(SharedInterpreter interpreter) {
        return namespaceMap.get(interpreter);
    }
}
