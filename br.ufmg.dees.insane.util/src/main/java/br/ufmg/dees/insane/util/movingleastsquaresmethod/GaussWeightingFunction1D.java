package br.ufmg.dees.insane.util.movingleastsquaresmethod;

public class GaussWeightingFunction1D extends WeightingFunction {

  @Override
  public double getWeightingFunction(Object unknown, Object known) {
    double x = (Double) unknown;
    double xI = (Double) known;
    double dmi = this.getInfluencingRadius();
    double beta = this.getShapeParameter();
    double r = Math.abs((x - xI)) / dmi;
    double w = 0;
    if (r <= 1) {
      w = (Math.exp(-Math.pow(r, 2) * Math.pow(beta, 2)) - Math.exp(-Math.pow(beta, 2))) / 
          (1.0 - Math.exp(-Math.pow(beta, 2)));
    }
    // TODO Auto-generated method stub
    return w;
  }

  
}
