package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * An abstract class that represents the Geometric Crack Function of phase-field theory.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public abstract class GeometricCrackFunction {

  private HashMap<String, Double> geoCrackFuncValues;
  
  /**
   * @return the geoCrackFuncValues
   */
  public HashMap<String, Double> getGeoCrackFuncValues() {
    return geoCrackFuncValues;
  }

  /**
   * @param geoCrackFuncValues the geoCrackFuncValues to set
   */
  public void setGeoCrackFuncValues(HashMap<String, Double> geoCrackFuncValues) {
    this.geoCrackFuncValues = geoCrackFuncValues;
  }

  /**
   * Calculate function value.
   * @param fi A double that represents the phase-field value.
   * @return The energetic degradation function value.
   */
  public abstract double getFunctionValue(double fi);
  
  /**
   * Calculate first derivative function value.
   * @param fi A double that represents the phase-field value.
   * @return The first derivative of the energetic degradation function.
   */
  public abstract double getFirstDerivative(double fi);
  
  /**
   * Calculate second derivative function value.
   * @param fi A double that represents the phase-field value.
   * @return The second derivative of the energetic degradation function.
   */
  public abstract double getSecondDerivative(double fi);
  
  /**
   * This method is used to have the C0 value relative to used function.
   * @return C0 value.
   */
  public abstract double getC0();
  
  public final HashMap<String, Double> getParametersDefault() {
    //Current instances have no parameters, if your have, override this
    return new HashMap<String, Double>();
  }
  
  public final void setParameters(HashMap<String, Double> parameters) {
    //Current instances have no parameters, if your have, override this
  }
  
  /**
   * Creates a new Energetic Degradation Function.
   * @param description The description of the function to create.
   * @return EnergeticDegradationFunction object
   */
  public static GeometricCrackFunction createInstance(String description) {
    GeometricCrackFunction alpha = null;
    if (description.equals("AlessiQuadraticCrackFunction")) {
      alpha = new AlessiQuadraticCrackFunction();
    }
    if (description.equals("BourdinQuadraticCrackFunction")) {
      alpha = new BourdinQuadraticCrackFunction();
    }
    if (description.equals("KarmaQuarticCrackFunction")) {
      alpha = new KarmaQuarticCrackFunction();
    }
    if (description.equals("PhamLinearCrackFunction")) {
      alpha = new PhamLinearCrackFunction();
    }
    return alpha;
  }

  /**
   * Returns the description of the instance of GeometricCrackFunction.
   * @param alpha The instance of the GeometricCrackFunction whose the description is required.
   * @return The description of the GeometricCrackFunction.
   */
  public static String getDescription(GeometricCrackFunction alpha) {
    String description = alpha.getClass().getSimpleName();
    return description;
  }
  
public static ArrayList<GeometricCrackFunction> getInstanciablesClasses() {
    
    ArrayList<GeometricCrackFunction> instanciables = new ArrayList<>();
    instanciables.add(new AlessiQuadraticCrackFunction());
    instanciables.add(new BourdinQuadraticCrackFunction());
    instanciables.add(new KarmaQuarticCrackFunction());
    instanciables.add(new PhamLinearCrackFunction());
    
    return instanciables;
  }
  
  public static ArrayList<String> getInstanciables() {
    ArrayList<String> instanciables = new ArrayList<>();
    for(GeometricCrackFunction a : GeometricCrackFunction.getInstanciablesClasses()) {
      instanciables.add(GeometricCrackFunction.getDescription(a));
    }
    return instanciables;
  }
  
  public static HashMap<String, Double> getParameters(String description) {
    ArrayList<GeometricCrackFunction> instanciables = GeometricCrackFunction.getInstanciablesClasses();
    
    for(GeometricCrackFunction a : instanciables) {
      if(description.equals(GeometricCrackFunction.getDescription(a))) {
        return a.getParametersDefault();
      }
    }
    
    return new HashMap<String, Double>();
  }
  
  public static GeometricCrackFunction createInstance(String description, HashMap<String, Double> parameters) {
    ArrayList<GeometricCrackFunction> instanciables = getInstanciablesClasses();
    GeometricCrackFunction function = null;
    
    for(GeometricCrackFunction a : instanciables) {
      if(description.equals(GeometricCrackFunction.getDescription(a))) {
        a.setParameters(parameters);
        function = a;
        break;
      }
    }
    return function;
  }
  
}
