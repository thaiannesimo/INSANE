package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

import br.ufmg.dees.insane.solution.pythonInterfacingLayer.PythonVariableBinder;
import br.ufmg.dees.insane.solution.pythonInterfacingLayer.PythonSessionManager;
import jep.SharedInterpreter;

import java.io.*;

/**
 * Engine for executing predictions using a machine learning pipeline implemented in Python.
 *
 * <p>This class loads a pipeline persisted via joblib, manages data exchange using variable binders,
 * and supports dependency loading from an associated .ins file containing Python import statements.
 *
 * <p>The engine is strongly typed with generic parameters for the input and output Java objects.
 *
 * <p>Typical usage:
 * <pre>{@code
 * MLPredictorEngine<double[], double[]> engine = new MLPredictorEngine<>(
 *     "models/pipeline.pkl", inputBinder, outputBinder);
 * engine.predict(inputArray, outputArray);
 * }</pre>
 *
 * @param <I> Java-side input type for the pipeline (e.g., double[], Map, etc.)
 * @param <O> Java-side output type for the result (e.g., double[], List, etc.)
 */
public class MLPredictorEngine<I, O> implements Closeable {

    /** Python interpreter instance associated with this engine. */
    private final SharedInterpreter interpreter;

    /** Binder for input variables passed to the pipeline. */
    private final PythonVariableBinder<I> inputBinder;

    /** Binder for output variables that will hold prediction results. */
    private final PythonVariableBinder<O> outputBinder;

    /** Python variable name where the pipeline is loaded. */
    private final String pipelineVariableName;

    /**
     * Constructs the predictor engine using a pipeline path and variable binders.
     * Automatically imports dependencies listed in a file with the same path as the pipeline,
     * suffixed with "_dep.ins".
     *
     * @param pipelinePath  Absolute path to the persisted Python pipeline (e.g., "model.pkl").
     * @param inputBinder   Binder responsible for pushing input data to the interpreter.
     * @param outputBinder  Binder responsible for retrieving output data from the interpreter.
     */
    public MLPredictorEngine(String pipelinePath,SharedInterpreter interpreter,
                             PythonVariableBinder<I> inputBinder,
                             PythonVariableBinder<O> outputBinder) {
        this.interpreter = interpreter;
        this.inputBinder = inputBinder;
        this.outputBinder = outputBinder;
        this.pipelineVariableName = "ml_pipeline";

        // Attempt to execute optional dependency file
        String dependencyFilePath = getDependencyFilePath(pipelinePath);
        executeDependencyFileIfExists(dependencyFilePath);

        // Load pipeline using joblib
        interpreter.exec("import joblib");
        
        String s = pipelinePath.replace("\\", "/");
        interpreter.exec(this.pipelineVariableName + " = joblib.load('" + pipelinePath.replace("\\", "/") + "')");
    }

    /**
     * Executes the prediction using the Python pipeline.
     *
     * @param inputData     Java-side data to be passed to Python.
     * @param outputTarget  Java-side object to receive prediction results from Python.
     * @throws ConversionException 
     */
    public void predict() throws ConversionException {

        String inputVar = inputBinder.getPythonVariableName();
        String outputVar = outputBinder.getPythonVariableName();
        interpreter.exec(outputVar + " = " + pipelineVariableName + ".predict(" + inputVar + ")");

    }

    /**
     * Releases all resources, including the interpreter and variable binders.
     */
    @Override
    public void close() throws IOException {
        inputBinder.close();
        outputBinder.close();

    }

    /**
     * Builds the path to the dependency file from the pipeline path.
     *
     * @param pipelinePath Path to the pipeline file.
     * @return Path to the corresponding .ins dependency file.
     */
    private String getDependencyFilePath(String pipelinePath) {
        int dotIndex = pipelinePath.lastIndexOf('.');
        if (dotIndex == -1) {
            return pipelinePath + "_dep.ins";
        }
        return pipelinePath.substring(0, dotIndex) + "_dep.ins";
    }

    /**
     * Reads and executes Python import commands from the dependency file.
     * If the file does not exist, the method silently proceeds.
     *
     * @param depPath Path to the dependency file.
     */
    private void executeDependencyFileIfExists(String depPath) {
        File file = new File(depPath);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String command = line.trim();
                if (!command.isEmpty() && !command.startsWith("#")) {
                    interpreter.exec(command);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to execute Python import dependencies from: " + depPath, e);
        }
    }
}