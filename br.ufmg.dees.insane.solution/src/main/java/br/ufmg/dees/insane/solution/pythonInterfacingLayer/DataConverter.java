package br.ufmg.dees.insane.solution.pythonInterfacingLayer;

/**
 * Generic interface for data converters that transform input data of type I
 * into output data of type O.
 *
 * @param <I> Input data type.
 * @param <O> Output data type.
 * @author Saulo Castro
 * @since 25/05/2025
 * @version 1.0
 */
public interface DataConverter<I, O> {

  /**
   * Converts the input data into an output object.
   *
   * @param input The input data.
   * @return The converted output.
   * @throws ConversionException If the conversion fails.
   */
  O convert(I input) throws ConversionException;
}
