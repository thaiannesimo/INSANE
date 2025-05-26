package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import jep.SharedInterpreter;

/**
 * Abstract class for binding Java data to a Python variable within a Python interpreter session.
 *
 * <p>This class manages:
 * <ul>
 *   <li>Automatic creation of a Python variable in the namespace.</li>
 *   <li>Safe updating of its content via the {@code update()} method.</li>
 *   <li>Automatic release of the variable from the namespace when closed.</li>
 * </ul>
 *
 * <p>Supports {@code try-with-resources} via {@code AutoCloseable}.
 *
 * @param <I> Input data type.
 */
public abstract class PythonVariableBinder<I> implements AutoCloseable {

    /** Python interpreter instance associated with this binder. */
    protected final SharedInterpreter interpreter;

    /** Name of the variable in the Python interpreter namespace. */
    protected final String variableName;

    /**
     * Constructs the binder with a user-defined Python variable name.
     *
     * @param interpreter  The Python interpreter instance.
     * @param variableName The desired name for the Python variable.
     * @throws IllegalStateException If the variable name is already in use.
     */
    protected PythonVariableBinder(SharedInterpreter interpreter, String variableName) {
        this.interpreter = interpreter;
        this.variableName = variableName;

        boolean registered = PythonNamespaceRegistry.getInstance().register(interpreter, variableName);
        if (!registered) {
            throw new IllegalStateException(
                    "Variable '" + variableName + "' is already in use in this interpreter.");
        }

        // Initialize an empty variable in Python
        try {
            interpreter.exec(String.format("%s = None", variableName));
        } catch (Exception e) {
            System.err.println("[WARNING] Failed to initialize Python variable '" + variableName + "' as None.");
            e.printStackTrace();
        }
    }

    /**
     * Constructs the binder with an automatically generated unique variable name.
     *
     * @param interpreter The Python interpreter instance.
     */
    protected PythonVariableBinder(SharedInterpreter interpreter) {
        this(interpreter, generateUniqueVariableName(interpreter));
    }

    /**
     * Generates a unique variable name for the interpreter namespace.
     */
    private static String generateUniqueVariableName(SharedInterpreter interpreter) {
        String name;
        do {
            name = "var_" + java.util.UUID.randomUUID().toString().replace("-", "_");
        } while (!PythonNamespaceRegistry.getInstance().isNameAvailable(interpreter, name));
        return name;
    }

    /**
     * Updates the content of the Python variable with new data.
     *
     * @param input The input data to send to the Python variable.
     * @throws ConversionException If the update fails.
     */
    public abstract void update(I input) throws ConversionException;

    /**
     * Retrieves the name of the Python variable.
     */
    public String getPythonVariableName() {
        return variableName;
    }

    /**
     * Retrieves the Python interpreter associated with this binder.
     */
    public SharedInterpreter getInterpreter() {
        return interpreter;
    }

    /**
     * Releases the Python variable from the namespace.
     * Does not close the interpreter itself.
     */
    public void release() {
        if (PythonNamespaceRegistry.getInstance().unregister(interpreter, variableName)) {
            try {
                interpreter.exec(String.format("if '%s' in locals(): del %s", variableName, variableName));
            } catch (Exception e) {
                System.err.println("[WARNING] Failed to delete Python variable '" + variableName + "'.");
                e.printStackTrace();
            }
        }
    }

    /**
     * Automatically releases the variable when the binder is closed.
     */
    @Override
    public void close() {
        release();
    }
}
