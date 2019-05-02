package br.ufmg.dees.insane.materialmedia.constitutivemodel.loadconditions;

/**
 * This class represents a load function.
 * @author Lívia Ramos Santos Pereira
 * @since 02/05/2019
 */
public class LoadFunction {

  /** Constructs the Load Function. */
  public LoadFunction() {
    
  }
  
  /** Constructs the Load Function. 
  * @param kappa historical variable.
  */
  public LoadFunction(double kappa) {
    this.setKappa(Math.abs(kappa));
    this.setKappaPrevious(Math.abs(kappa));
    this.setKappaInit(Math.abs(kappa));
    this.setLoadFunction(0.0 - Math.abs(kappa));
  }
  
  /**
   * Load function.
   */
  private double loadFunction;
  
  /**
   * Load function variation.
   */
  private double deltaLoadFunction  = 0.0;
  
  /**
   * Load function from the last iteration.
   */
  private double loadFunctionPrevious = 0.0;
  
  /**
   * Historical variable.
   */
  private double kappa;
  
  /**
   * Historical variable variation.
   */
  private double deltaKappa;
  
  /**
   * Historical variable in the begning of the nonlinear analysis.
   */
  private double kappaInit;
  
  /**
   * Historical variable from the last iteration.
   */
  private double kappaPrevious;
  
  /**
   * The current load regime.
   */
  private String loadRegime;

  /** Method that calculates the current load function.
   * @param strain current strain
   * @return loadFunction
   */
  public double calculatingLoadFunction(double strain) {
    double loadFunction = Math.abs(strain) - Math.abs(this.getKappa());
    return loadFunction;
  }
  
  /** Method that calculates the load function variation between two iterations.
   * @return deltaLoadFunction
   */
  public double calculatingDeltaLoadFunction() {
    double deltaLoadFunction = this.getLoadFunction() - this.getLoadFunctionPrevious();
    return deltaLoadFunction;
    
  }
  
  /** Method that calculates the historical variable variation between two iterations.
   * @return deltaKappa
   */
  public double calculatingDeltaKappa() {
    double deltaKappa = this.getKappa() - this.getKappaPrevious();
    return deltaKappa;
    
  }
  
  public String determinigLoadRegime() {
    
    double tolerance = Math.pow(10.0, -10.0);
    String regime = "DegradationLoading";
    //PAREI AQUI
    //if(this.getLoadFunction() <= )
    return regime;
  }
  
  public double getLoadFunction() {
    return loadFunction;
  }

  public void setLoadFunction(double loadFunction) {
    this.loadFunction = loadFunction;
  }

  public double getDeltaLoadFunction() {
    return deltaLoadFunction;
  }

  public void setDeltaLoadFunction(double deltaLoadFunction) {
    this.deltaLoadFunction = deltaLoadFunction;
  }

  public double getLoadFunctionPrevious() {
    return loadFunctionPrevious;
  }

  public void setLoadFunctionPrevious(double loadFunctionPrevious) {
    this.loadFunctionPrevious = loadFunctionPrevious;
  }

  public double getKappa() {
    return kappa;
  }

  public void setKappa(double kappa) {
    this.kappa = kappa;
  }

  public double getDeltaKappa() {
    return deltaKappa;
  }

  public void setDeltaKappa(double deltaKappa) {
    this.deltaKappa = deltaKappa;
  }

  public double getKappaInit() {
    return kappaInit;
  }

  public void setKappaInit(double kappaInit) {
    this.kappaInit = kappaInit;
  }

  public double getKappaPrevious() {
    return kappaPrevious;
  }

  public void setKappaPrevious(double kappaPrevious) {
    this.kappaPrevious = kappaPrevious;
  }

  public String getLoadRegime() {
    return loadRegime;
  }

  public void setLoadRegime(String loadRegime) {
    this.loadRegime = loadRegime;
  }
  
  
}
