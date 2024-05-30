package br.ufmg.dees.insane.util.radialfunction;

/**
 * A class representing an trigonometric radial function, expressed by 
 * R = 1- sin(r)
 * 
 * @author Larissa Novelli
 * @since november 2022
 */
public class TrigonometricRf extends RadialFunction {

  /**
   * Default constructor.
   */
  public TrigonometricRf() {
  }

  @Override
  public double getRadialFunction(double radius) {
    double value = 1- Math.sin(Math.PI/2 * radius);
    return value;
  }

  @Override
  public double getDerivedRadialFunction(double radius) {
    return -Math.PI/2 * Math.cos(Math.PI/2 * radius);
  }
  
}
