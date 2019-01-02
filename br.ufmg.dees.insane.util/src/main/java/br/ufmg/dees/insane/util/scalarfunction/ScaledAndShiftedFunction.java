package br.ufmg.dees.insane.util.scalarfunction;

public class ScaledAndShiftedFunction extends ScalarFunction {
  
  private static final long serialVersionUID = 1L;
  
  private double scalingFactor;
  private double timeShift;
  private ScalarFunction scalarFunction;
  
  
  public ScaledAndShiftedFunction() {    
  }
  
  @Override
  public double getValue(double time) {
    return scalingFactor*scalarFunction.getValue(time - timeShift);
  }


  public void setScalingFactor(double scalingFactor) {
    this.scalingFactor = scalingFactor;
  }


  public void setTimeShift(double timeShift) {
    this.timeShift = timeShift;
  }


  public void setScalarFunction(ScalarFunction scalarFunction) {
    this.scalarFunction = scalarFunction;
    this.setLabel(scalarFunction.getLabel());
  }

}
