package br.ufmg.dees.insane.util.movingleastsquaresmethod;

public abstract class WeightingFunction {
  protected double influencingRadius;
  protected double shapeParameter;
  
  public abstract double getWeightingFunction(Object unknown, Object known);

  public double getInfluencingRadius() {
    return influencingRadius;
  }

  public void setInfluencingRadius(double influencingRadius) {
    this.influencingRadius = influencingRadius;
  }

  public double getShapeParameter() {
    return shapeParameter;
  }

  public void setShapeParameter(double shapeParameter) {
    this.shapeParameter = shapeParameter;
  }
}
