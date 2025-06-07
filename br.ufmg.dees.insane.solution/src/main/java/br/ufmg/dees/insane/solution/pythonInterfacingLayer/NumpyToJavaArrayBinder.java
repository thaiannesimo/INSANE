package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import jep.NDArray;
import jep.SharedInterpreter;

/**
 * Generic binder that maps a numpy.ndarray from the Python interpreter
 * into a native Java array of the expected type.
 *
 * <p>The Python variable must already exist and must point to a numpy ndarray.
 * This class supports generic array types such as double[], int[][], float[], etc.
 *
 * <p>This binder does not store the converted array internally. The {@code update()} method
 * performs the conversion and returns a new reference on each call.
 *
 * <p>Example usage:
 * <pre>{@code
 * SharedInterpreter interpreter = PythonSessionManager.getInstance().getInterpreter();
 * NumpyToJavaArrayBinder<double[]> binder = new NumpyToJavaArrayBinder<>(interpreter, "stress_np", double[].class);
 * double[] stressArray = binder.update();
 * }</pre>
 *
 * @param <T> The expected Java array type.
 */
public class NumpyToJavaArrayBinder<T> extends PythonVariableBinder<T> {

    /** The expected class of the resulting Java array (e.g., double[].class). */
    private final Class<T> arrayType;

    /**
     * Constructs the binder with a reference to the Python interpreter and target variable.
     *
     * @param interpreter  The Python interpreter instance.
     * @param variableName The name of the numpy array variable in Python.
     * @param arrayType    The expected Java class of the result (e.g., double[].class).
     */
    public NumpyToJavaArrayBinder(SharedInterpreter interpreter, String variableName, Class<T> arrayType) {
        super(interpreter, variableName);
        this.arrayType = arrayType;
    }

    /**
     * Retrieves the numpy array from the Python interpreter and converts it to a Java array.
     *
     * @return A Java array of the type specified in the constructor.
     * @throws IllegalStateException If the variable is not a numpy.ndarray or if the type is incompatible.
     */

    public T getPythonValue() {
        Object obj = getInterpreter().getValue(getPythonVariableName());

        if (!(obj instanceof NDArray<?>)) {
            throw new IllegalStateException("Variable '" + getPythonVariableName() + "' is not a numpy NDArray.");
        }

        Object raw = ((NDArray<?>) obj).getData();

        if (!arrayType.isInstance(raw)) {
            throw new IllegalStateException(
                "Expected array of type " + arrayType.getName() +
                ", but got: " + raw.getClass().getName()
            );
        }

        return arrayType.cast(raw);
    }

	@Override
	public void update(T input) throws ConversionException {
		// TODO Auto-generated method stub
		
	}
}
