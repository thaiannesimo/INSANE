package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import jep.SharedInterpreter;
import java.util.List;
import java.util.Map;

/**
 * Binds a Java {@code HashMap<String, List<?>>} to a Pandas DataFrame variable
 * inside a Python interpreter session.
 *
 * <p>This class is a concrete implementation of {@code PythonVariableBinder}, providing
 * functionality to map Java hash maps (where keys represent column names and values are
 * lists of data) into Pandas DataFrame objects within the Python environment.
 *
 * <p>The lifecycle of the DataFrame variable is fully managed:
 * <ul>
 *   <li>Variable is created upon instantiation (empty DataFrame or null by default).</li>
 *   <li>Variable is updated with the {@code update()} method.</li>
 *   <li>Variable is automatically released with {@code close()} or explicitly with {@code release()}.</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>{@code
 * try (HashMapToDataFrameBinder binder = new HashMapToDataFrameBinder(interpreter, "df_data")) {
 *     binder.update(myHashMap);
 *     String variableName = binder.getPythonVariableName();
 *     System.out.println("DataFrame created in Python as: " + variableName);
 * }
 * }</pre>
 *
 * @author Saulo Castro
 * @since 25/05/2025
 */
public class HashMapToDataFrameBinder extends PythonVariableBinder<Map<String, List<?>>> {

    /**
     * Constructs the binder with automatic variable naming.
     *
     * @param interpreter The {@code SharedInterpreter} instance associated with this binder.
     */
    public HashMapToDataFrameBinder(SharedInterpreter interpreter) {
        super(interpreter);
    }

    /**
     * Constructs the binder with a user-defined Python variable name.
     *
     * @param interpreter   The {@code SharedInterpreter} instance.
     * @param dataframeName The desired name for the DataFrame variable in the Python namespace.
     * @throws IllegalStateException If the variable name is already in use within the interpreter.
     */
    public HashMapToDataFrameBinder(SharedInterpreter interpreter, String dataframeName) {
        super(interpreter, dataframeName);
    }

    /**
     * Updates the DataFrame variable in the Python interpreter with data from the provided HashMap.
     *
     * <p>The input HashMap must have:
     * <ul>
     *   <li>Keys as column names (type {@code String}).</li>
     *   <li>Values as {@code List<?>}, each representing the column data.</li>
     *   <li>All lists must be non-null and of the same length.</li>
     * </ul>
     *
     * @param input The input HashMap representing the DataFrame structure.
     * @throws ConversionException If validation fails or the conversion process encounters an error.
     */
    @Override
    public void update(Map<String, List<?>> input) throws ConversionException {
        try {
            validateInput(input);

            // Pass the Java HashMap to Python
            interpreter.set("data_dict", input);

            // Convert from Jep's Java HashMap proxy to native Python dict
            interpreter.exec("data_dict = dict(data_dict)");

            // Create or update the DataFrame variable in Python
            interpreter.exec(String.format(
                    "%s = pd.DataFrame.from_dict(data_dict, orient='columns')", variableName));

        } catch (Exception e) {
            throw new ConversionException("Failed to convert HashMap to Pandas DataFrame.", e);
        }
    }

    /**
     * Validates the input HashMap to ensure it is a valid representation of a DataFrame.
     *
     * <p>Checks performed:
     * <ul>
     *   <li>The map is not null or empty.</li>
     *   <li>All value lists are non-null.</li>
     *   <li>All lists have the same length (consistent number of rows).</li>
     * </ul>
     *
     * @param input The input HashMap to validate.
     * @throws ConversionException If any validation rule fails.
     */
    private void validateInput(Map<String, List<?>> input) throws ConversionException {
        if (input == null || input.isEmpty()) {
            throw new ConversionException("Input HashMap is null or empty.");
        }

        // Check for the first non-null column to determine expected size
        long expectedSize = input.values().stream().findFirst()
                .orElseThrow(() -> new ConversionException("Input HashMap has no data."))
                .size();

        boolean valid = input.values().stream().allMatch(list -> {
            if (list == null) return false;
            return list.size() == expectedSize;
        });

        if (!valid) {
            throw new ConversionException("All columns (lists) must be non-null and have the same length.");
        }
    }
}