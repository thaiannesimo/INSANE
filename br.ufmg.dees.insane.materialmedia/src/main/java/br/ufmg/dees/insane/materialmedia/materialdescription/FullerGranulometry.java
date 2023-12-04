package br.ufmg.dees.insane.materialmedia.materialdescription;

import java.util.ArrayList;

public class FullerGranulometry extends PhaseData {

  private ArrayList<Double> aggregateDiameters;
  private double fullerNumber;
  
  public FullerGranulometry() {
  }


  public ArrayList<Double> sizeGeneration() {

    double aggregateArea = this.getAreaRegionHeterogeneity() * this.getPercentage();
    ArrayList<Double> dAggregate = new ArrayList<Double>(this.getAggregateDiameters());
    double dmax = dAggregate.get(dAggregate.size() - 1);
    ArrayList<Double> d1 = new ArrayList<Double>();
    double areaTotal1 = 0;
    double alpha = this.getFullerNumber();
    double previousContribution = 1;
    double contribution;
    double dArea = 0;
    double checkArea = aggregateArea;

    for (int i = (dAggregate.size() - 1); i > 0; i--) {

      if (i == 1) {
        contribution = previousContribution;
      } else {
        contribution = 1 - Math.pow(dAggregate.get(i - 1), alpha) * Math.pow(dmax, -alpha);
      }

      checkArea = aggregateArea - contribution * aggregateArea;
      while (aggregateArea - areaTotal1 > checkArea) {
        double valor = Math.round((Math.random() * (dAggregate.get(i) - dAggregate.get(i - 1)) + dAggregate.get(i - 1)) * 100) * Math.pow(100, -1);
        d1.add(valor);
        dArea = valor;
        if(this.getShapePhase() instanceof ShapePhaseSphere) {
        	areaTotal1 = areaTotal1 + 4* Math.pow(3, -1)* dArea * dArea * dArea  * Math.PI * Math.pow(8, -1);
        }
        else {
        	areaTotal1 = areaTotal1 + dArea * dArea * Math.PI * Math.pow(4, -1);
        }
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

}
