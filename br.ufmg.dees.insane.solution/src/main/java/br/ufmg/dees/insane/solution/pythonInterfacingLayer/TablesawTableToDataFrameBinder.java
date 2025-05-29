package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import jep.SharedInterpreter;
import tech.tablesaw.api.ColumnType;
import tech.tablesaw.api.Table;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Binds a pandas DataFrame variable in the Python interpreter to the Java environment.
 * <p>
 * This binder is responsible for creating and updating a pandas DataFrame in Python
 * using data provided from a Tablesaw Table instance. It does not retain the Table
 * instance internally, preserving the single responsibility of managing the Python
 * variable only.
 * <p>
 * The update process is performed on demand by passing the Table instance to the
 * update method.
 * 
 * <p>Example usage:
 * <pre>
 * {@code
 * SharedInterpreter interpreter = PythonSessionManager.getInstance().getInterpreter();
 * TablesawTableToDataFrameBinder binder = new TablesawTableToDataFrameBinder(interpreter, "df");
 * 
 * Table table = Table.read().csv("data.csv");
 * binder.update(table);
 * }
 * </pre>
 * 
 * @author 
 */
public class TablesawTableToDataFrameBinder extends PythonVariableBinder<Object> {

    /**
     * Constructs a new binder that creates an empty pandas DataFrame in the Python interpreter.
     *
     * @param interpreter The SharedInterpreter instance managing the Python session.
     * @param variableName The name of the variable in the Python namespace.
     */
    public TablesawTableToDataFrameBinder(SharedInterpreter interpreter, String variableName) {
        super(interpreter, variableName);
        createEmptyDataFrame();
    }

    /**
     * Creates an empty pandas DataFrame variable in the Python interpreter.
     */
    private void createEmptyDataFrame() {
        getInterpreter().exec("import pandas as pd");
        getInterpreter().exec(getPythonVariableName() + " = pd.DataFrame()");
    }

    /**
     * Updates the pandas DataFrame in Python with the data from the provided Tablesaw Table.
     * This method replaces the content of the existing DataFrame in Python.
     *
     * @param table The Tablesaw Table instance whose data will populate the DataFrame.
     */
    public void update(Table table) {
        Map<String, List<Object>> data = convertTableToMap(table);

        getInterpreter().set("data_dict", data);
        // Convert from Jep's Java HashMap proxy to native Python dict
        interpreter.exec("data_dict = dict(data_dict)");
        getInterpreter().exec(getPythonVariableName() + " = pd.DataFrame.from_dict(data_dict)");
    }

    /**
     * Converts a Tablesaw Table into a Map structure suitable for pandas DataFrame creation.
     *
     * @param table The Tablesaw Table instance to convert.
     * @return A Map where keys are column names and values are lists of column data.
     */
    private Map<String, List<Object>> convertTableToMap(Table table) {
        Map<String, List<Object>> data = new HashMap<>();

        table.columns().forEach(column -> {
            List<Object> values = new ArrayList<>();
            for (int i = 0; i < column.size(); i++) {
                Object value = column.get(i);
                if (value == null || isMissingValue(column.type(), value)) {
                    values.add(null);
                } else {
                    values.add(value);
                }
            }
            data.put(column.name(), values);
        });

        return data;
    }

    /**
     * Checks whether a value should be considered missing based on its column type.
     *
     * @param type  The Tablesaw column type.
     * @param value The value to be checked.
     * @return True if the value is considered missing; otherwise, false.
     */
    private boolean isMissingValue(ColumnType type, Object value) {
        if (type.name().equalsIgnoreCase("STRING")) {
            return "".equals(value);
        }
        return false;
    }

	@Override
	public void update(Object input) throws ConversionException {
		// TODO Auto-generated method stub
		
	}
}