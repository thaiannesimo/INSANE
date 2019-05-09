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
  private double kappaInit = 0.0;
  
  /**
   * Historical variable from the last iteration.
   */
  private double kappaPrevious = 0.0;
  
  /**
   * The current load regime.
   */
  private int loadRegime;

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
  
  /** This method defining the load regime.
   * @return regime the load regime.
   */
  public int determinigLoadRegime() {
    
    /* 0 = ElasticBehavior
     * 1 = LoadingWithDamage
     * 2 = ElasticUnloading
     * 3 = Unloading
     * 4 = ElasticReloading
     * 5 = Reloading
     */
    double tolerance = 0.00000001;
    int regime = 1; //LoadingWithDamage
    if (this.getLoadFunction() <= 0.0 && this.getDeltaLoadFunction() >= 0.0 && Math.abs(this.getKappa() - this.getKappaInit()) <= tolerance && Math.abs(this.getDeltaKappa()) < tolerance) {
      regime = 0; //ElasticBehavior
    } else if (Math.abs(this.getLoadFunction()) < tolerance && Math.abs(this.getDeltaLoadFunction()) < tolerance && this.getDeltaKappa() >= 0.0 || Math.abs(this.getLoadFunction()) < tolerance && this.getDeltaLoadFunction() > 0.0 && this.getDeltaKappa() >= 0.0) {
      regime = 1; //LoadingWithDamage
    } else if (this.getLoadFunction() <= 0.0 && this.getDeltaLoadFunction() < 0.0 && Math.abs(this.getDeltaKappa()) < tolerance) {
      if (Math.abs(this.getKappa() - this.getKappaInit()) <= tolerance) {
        regime = 2; //ElasticUnloading;
      } else {
        regime = 3; //Unloading;
      }
    } else if (this.getLoadFunction() <= 0.0 && this.getDeltaLoadFunction() > 0.0 && Math.abs(this.getDeltaKappa()) < tolerance && Math.abs(this.getKappa() - this.getKappaInit()) > tolerance) {
      //if (Math.abs(this.getKappa() - this.getKappaInit()) <= tolerance) {
        regime = 4; //ElasticReloading;
      //} else {
        //regime = 5; //Reloading;
      //}
    }
    return regime;
  }
  
  /** This method updates the load function.
   * @param strain current strain.
   */
  public void updateLoadFunction(double strain) {
    this.setKappaPrevious(this.getKappa());
    this.setLoadFunctionPrevious(this.getLoadFunction());
    if (Math.abs(strain) >= Math.abs(this.getKappa())) {
      this.setKappa(Math.abs(strain));
    }
    this.loadFunction = this.calculatingLoadFunction(strain);
    this.deltaLoadFunction = this.calculatingDeltaLoadFunction();
    this.deltaKappa = this.calculatingDeltaKappa();
    this.loadRegime = this.determinigLoadRegime();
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

  public int getLoadRegime() {
    return loadRegime;
  }

  public void setLoadRegime(int loadRegime) {
    this.loadRegime = loadRegime;
  }
  
  
}
