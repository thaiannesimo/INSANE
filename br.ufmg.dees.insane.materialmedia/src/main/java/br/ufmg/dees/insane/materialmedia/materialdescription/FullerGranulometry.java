package br.ufmg.dees.insane.materialmedia.materialdescription;

import java.util.ArrayList;

public class FullerGranulometry extends PhaseData {

  private ArrayList<Double> aggregateDiameters;
  private double fullerNumber;
  private String shapePhase;
  
  public FullerGranulometry() {
  }


  public ArrayList<Double> sizeGeneration() {

    double areaAgregado = this.getAreaBasedSection() * this.getPercentage();
    ArrayList<Double> dminan = new ArrayList<Double>(this.getAggregateDiameters());
    double dmax = dminan.get(dminan.size() - 1);
    ArrayList<Double> d1 = new ArrayList<Double>();
    double areaTotal1 = 0;
    double alpha = this.getFullerNumber();
    double contribuicaoAnterior = 1;
    double contribuicao;
    double dArea = 0;
    double areaVerificacao = areaAgregado;

    for (int i = (dminan.size() - 1); i > 0; i--) {

      if (i == 1) {
        contribuicao = contribuicaoAnterior;
      } else {
        contribuicao = 1 - Math.pow(dminan.get(i - 1), alpha) * Math.pow(dmax, -alpha);
      }

      areaVerificacao = areaAgregado - contribuicao * areaAgregado;
      while (areaAgregado - areaTotal1 > areaVerificacao) {
        double valor = Math.round((Math.random() * (dminan.get(i) - dminan.get(i - 1)) + dminan.get(i - 1)) * 100) * Math.pow(100, -1);
        d1.add(valor);
        dArea = valor;
        areaTotal1 = areaTotal1 + dArea * dArea * Math.PI * Math.pow(4, -1);
      }
    }

    d1.add(0.0);

    return d1;

  }


  public ArrayList<Double> getAggregateDiameters() {
    return aggregateDiameters;
  }


  public void setAggregateDiameters(ArrayList<Double> aggregateDiameters) {
    this.aggregateDiameters = aggregateDiameters;
  }


  public double getFullerNumber() {
    return fullerNumber;
  }


  public void setFullerNumber(double fullerNumber) {
    this.fullerNumber = fullerNumber;
  }


  public String getShapePhase() {
    return shapePhase;
  }


  public void setShapePhase(String shapePhase) {
    this.shapePhase = shapePhase;
  }

}
