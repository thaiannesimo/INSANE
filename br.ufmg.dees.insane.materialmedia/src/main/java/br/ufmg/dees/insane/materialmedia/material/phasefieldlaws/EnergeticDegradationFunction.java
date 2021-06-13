package br.ufmg.dees.insane.materialmedia.material.phasefieldlaws;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import javax.naming.OperationNotSupportedException;

/**
 * An abstract class that represents the Energetic Degradation Function of phase-field theory.
 * @author Hugo Mouro Leão and Rafael Gollner Bayao
 * @since May, 2020
 *
 */
public abstract class EnergeticDegradationFunction {
  
  private HashMap<String, Double> energDegFuncValues;  
  

  /**
   * @return the energDegFuncValues
   */
  public HashMap<String, Double> getEnergDegFuncValues() {
    return energDegFuncValues;
  }

  /**
   * @param energDegFuncValues the energDegFuncValues to set
   */
  public void setEnergDegFuncValues(HashMap<String, Double> energDegFuncValues) {
    this.energDegFuncValues = energDegFuncValues;
  }

  public static final double ZERO = 0.00000000001;
  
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
  
  public HashMap<String, Double> getParametersDefault() {
    //Current instances have no parameters, if your have, override this
    return new HashMap<String, Double>();
  }
  
  /**
   * Creates a new Energetic Degradation Function.
   * @param description The description of the function to create.
   * @return EnergeticDegradationFunction object
   */
  public static EnergeticDegradationFunction createInstance(String description) {
    EnergeticDegradationFunction g = null;
    if (description.equals("BourdinQuadraticEnergeticFunction")) {
      g = new BourdinQuadraticEnergeticFunction();
    }
    if (description.equals("KarmaCubicEnergeticFunction")) {
      g = new KarmaCubicEnergeticFunction();
    }
    if (description.equals("KuhnQuarticEnergeticFunction")) {
      g = new KuhnQuarticEnergeticFunction();
    }
    if (description.equals("Wu2017GeneralEnergeticFunction")) {
      g = new Wu2017GeneralEnergeticFunction();
    }
    if (description.equals("Wu2017LinearEnergeticFunction")) {
      g = new Wu2017LinearEnergeticFunction();
    }
    if (description.equals("Wu2017ExponentialEnergeticFunction")) {
      g = new Wu2017ExponentialEnergeticFunction();
    }
    if (description.equals("Wu2017CornelissensEnergeticFunction")) {
      g = new Wu2017CornelissensEnergeticFunction();
    }
    if (description.equals("Wu2017HyperbolicEnergeticFunction")) {
      g = new Wu2017HyperbolicEnergeticFunction();
    }
    return g;
  }
  
  public static ArrayList<EnergeticDegradationFunction> getInstanciablesClasses() {
    
    ArrayList<EnergeticDegradationFunction> instanciables = new ArrayList<>();
    instanciables.add(new BourdinQuadraticEnergeticFunction());
    instanciables.add(new KarmaCubicEnergeticFunction());
    instanciables.add(new KuhnQuarticEnergeticFunction());
    instanciables.add(new Wu2017GeneralEnergeticFunction());
    instanciables.add(new Wu2017ExponentialEnergeticFunction());
    instanciables.add(new Wu2017LinearEnergeticFunction());
    instanciables.add(new Wu2017CornelissensEnergeticFunction());
    instanciables.add(new Wu2017HyperbolicEnergeticFunction());
    
    return instanciables;
  }
  
  public static ArrayList<String> getInstanciables() {
    ArrayList<String> instanciables = new ArrayList<>();
    for(EnergeticDegradationFunction a : EnergeticDegradationFunction.getInstanciablesClasses()) {
      instanciables.add(EnergeticDegradationFunction.getDescription(a));
    }
    return instanciables;
  }
  /**
   * Returns the description of the instance of EnergeticDegradationFunction.
   * @param g The instance of the EnergeticDegradationFunction whose the description is required.
   * @return The description of the EnergeticDegradationFunction.
   */
  public static String getDescription(EnergeticDegradationFunction g) {
    String description = g.getClass().getSimpleName();
    return description;
  }

  public static HashMap<String, Double> getParameters(String description) {
    ArrayList<EnergeticDegradationFunction> instanciables = getInstanciablesClasses();
    
    for(EnergeticDegradationFunction a : instanciables) {
      if(description.equals(EnergeticDegradationFunction.getDescription(a))) {
        return a.getParametersDefault();
      }
    }
    
    return new HashMap<String, Double>();
  }

  public static EnergeticDegradationFunction createInstance(String description, HashMap<String, Double> parameters) {
    ArrayList<EnergeticDegradationFunction> instanciables = getInstanciablesClasses();
    EnergeticDegradationFunction function = null;
    
    for(EnergeticDegradationFunction a : instanciables) {
      if(description.equals(EnergeticDegradationFunction.getDescription(a))) {
        a.setEnergDegFuncValues(parameters);
        function = a;
        break;
      }
    }
    return function;
  }
  
  public boolean requiresMatProperties() {
    return false;
  }
  
  public HashMap<String, Double> getMaterialProperties() throws OperationNotSupportedException {
    throw new OperationNotSupportedException("This Energetic Degradation function requires no materials properties");
  }

  public void setMaterialProperties(HashMap<String, Double> materialProperties) throws OperationNotSupportedException {
    throw new OperationNotSupportedException("This Energetic Degradation function requires no materials properties");
  }
  
  public boolean requiresGeoCrackProperties() {
    return false;
  }
  
  public HashMap<String, Double> getGeoCrackProperties() throws OperationNotSupportedException {
    throw new OperationNotSupportedException("This Energetic Degradation function requires no materials properties");
  }

  public void setGeoCrackProperties(HashMap<String, Double> materialProperties) throws OperationNotSupportedException {
    throw new OperationNotSupportedException("This Energetic Degradation function requires no materials properties");
  }
  
  public void initVariables() {
    //Override this method
  }

}
