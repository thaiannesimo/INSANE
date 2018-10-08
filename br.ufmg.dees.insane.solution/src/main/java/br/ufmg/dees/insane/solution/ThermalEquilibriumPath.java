package br.ufmg.dees.insane.solution;

import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;

public abstract class ThermalEquilibriumPath extends EquilibriumPath {

  protected static final long serialVersionUID = 1L;

  /** The assembler for this solution. */
  private Assembler assembler;

  /** The time step length of this solution. */
  private double timeStepLength;

  /** The current time step length of this solution. */
  private double actualDeltaTime;

  /** The time vector of this solution. */
  private double[] timeVector = new double[2];

  /** The end time of this solution. */
  private double endTime;
  
  /** The current load combination. */
  private LoadCombination loadCombination;
  
  /* The matrices and vectors used */
  private IMatrix buu;
  private IMatrix bup;
  private IMatrix bpu;
  private IMatrix bpp;
  private IMatrix cuu;
  private IMatrix cup;
  private IMatrix cpu;
  private IMatrix cpp;
  private IVector x;
  private IVector derivedX;
  private IMatrix forces;
 
  /**
   * Sets ThermalEquilibriumPath.
   * @param map map
   */
  public abstract void setThermalEquilibriumPath(HashMap<String, Object> map);

  /**
   * Returns the actualDeltaTime.
   * @return the actualDeltaTime
   */
  public double getActualDeltaTime() {
    return actualDeltaTime;
  }

  /**
   * Sets the actualDeltaTime.
   * @param actualDeltaTime the actualDeltaTime to set
   */
  public void setActualDeltaTime(double actualDeltaTime) {
    this.actualDeltaTime = actualDeltaTime;
  }

  /**
   * Returns the timeVector.
   * @return the timeVector
   */
  public double[] getTimeVector() {
    return timeVector;
  }

  /**
   * Sets the timeVector.
   * @param timeVector the timeVector to set
   */
  public void setTimeVector(double[] timeVector) {
    this.timeVector = timeVector;
  }

  @Override
  public Assembler getAssembler() {
    return assembler;
  }

  @Override
  public void setAssembler(Assembler assembler) {
    this.assembler = assembler;
    assembler.init();
  }

  @Override
  public void setAssemblerWithoutInit(Assembler assembler) {
    this.assembler = assembler;
  }
  
  /**
   * Returns the timeStepLength.
   * @return the timeStepLength
   */
  public double getTimeStepLength() {
    return timeStepLength;
  }

  /**
   * Sets the timeStepLength.
   * @param timeStepLength the timeStepLength to set
   */
  public void setTimeStepLength(double timeStepLength) {
    this.timeStepLength = timeStepLength;
  }

  /**
   * Returns the endTime.
   * @return the endTime
   */
  public double getEndTime() {
    return endTime;
  }

  /**
   * Sets the endTime.
   * @param endTime the endTime to set
   */
  public void setEndTime(double endTime) {
    this.endTime = endTime;
  }
  
  @Override
  public LoadCombination getLoadCombination() {
    return loadCombination;
  }

  @Override
  public void setLoadCombination(LoadCombination loadCombination) {
    this.getAssembler().getModel().setCurrentLoadCombination(loadCombination.getLabel());
    this.loadCombination = loadCombination;
  }

  /**
   * Returns Buu matrix.
   * @return the buu
   */
  public IMatrix getBuu() {
    return buu;
  }

  /**
   * Sets Buu matrix.
   * @param buu the buu to set
   */
  public void setBuu(IMatrix buu) {
    this.buu = buu;
  }
  
  /**
   * Returns Bup matrix.
   * @return the buu
   */
  public IMatrix getBup() {
    return bup;
  }

  /**
   * Sets Bup matrix.
   * @param bup the bup to set
   */
  public void setBup(IMatrix bup) {
    this.bup = bup;
  }
  
  /**
   * Returns Bpu matrix.
   * @return the bpu
   */
  public IMatrix getBpu() {
    return bpu;
  }

  /**
   * Sets Bpu matrix.
   * @param bpu the bpu to set
   */
  public void setBpu(IMatrix bpu) {
    this.bpu = bpu;
  }

  /**
   * Returns Bpp matrix.
   * @return the bpp
   */
  public IMatrix getBpp() {
    return bpp;
  }

  /**
   * Sets Bpp matrix.
   * @param bpp the bpp to set
   */
  public void setBpp(IMatrix bpp) {
    this.bpp = bpp;
  }
  

  /**
   * Returns Cuu matrix.
   * @return the cuu
   */
  public IMatrix getCuu() {
    return cuu;
  }

  /**
   * Sets Cuu matrix.
   * @param cuu the cuu to set
   */
  public void setCuu(IMatrix cuu) {
    this.cuu = cuu;
  }

  /**
   * Returns Cup matrix.
   * @return the cpu
   */
  public IMatrix getCup() {
    return cup;
  }

  /**
   * Sets Cup matrix.
   * @param cup the cup to set
   */
  public void setCup(IMatrix cup) {
    this.cup = cup;
  }

  /**
   * Returns Cpu matrix.
   * @return the cpu
   */
  public IMatrix getCpu() {
    return cpu;
  }

  /**
   * Sets Cpu matrix.
   * @param cpu the cpu to set
   */
  public void setCpu(IMatrix cpu) {
    this.cpu = cpu;
  }
  
  /**
   * Returns Cpp matrix.
   * @return the cpp
   */
  public IMatrix getCpp() {
    return cpp;
  }

  /**
   * Sets Cpp matrix.
   * @param cpp the cpp to set
   */
  public void setCpp(IMatrix cpp) {
    this.cpp = cpp;
  }
  
  /**
   * Return X vector.
   * @return the x
   */
  public IVector getX() {
    return x;
  }

  /**
   * Sets X vector.
   * @param x the x to set
   */
  public void setX(IVector x) {
    this.x = x;
  }

  /**
   * Return X' vector.
   * @return the derivedX
   */
  public IVector getDerivedX() {
    return derivedX;
  }

  /**
   * Set X' vector.
   * @param derivedX the derivedX to set
   */
  public void setDerivedX(IVector derivedX) {
    this.derivedX = derivedX;
  }

  /**
   * Returns forces matrix.
   * @return the forces
   */
  public IMatrix getForces() {
    return forces;
  }

  /**
   * Sets forces matrix.
   * @param forces the forces to set
   */
  public void setForces(IMatrix forces) {
    this.forces = forces;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransfer) {
      return true;
    }
    return false;
  }

  
}