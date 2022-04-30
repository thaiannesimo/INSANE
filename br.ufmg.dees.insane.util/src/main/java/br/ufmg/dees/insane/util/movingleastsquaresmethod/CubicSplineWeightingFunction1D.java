package br.ufmg.dees.insane.util.movingleastsquaresmethod;

public class CubicSplineWeightingFunction1D extends WeightingFunction {

  @Override
  public double getWeightingFunction(Object unknown, Object known) {
    // TODO Auto-generated method stub
    double x = (Double) unknown;
    double xI = (Double) known;
    double dmi = this.getInfluencingRadius();
    double r = Math.abs((x - xI)) / dmi;
    double w = 0;
    if (r <= 0.5) {
      w = (2.0 / 3.0) - (4.0 * Math.pow(r, 2)) + (4.0 * Math.pow(r, 3));
    } else if (0.5 < r && r <= 1.0) {
      w = (4.0 / 3.0) - (4.0 * Math.pow(r, 1)) + (4.0 * Math.pow(r, 2)) - ((4.0 / 3.0) * Math.pow(r, 3));
    }
    return w;
  }

}
