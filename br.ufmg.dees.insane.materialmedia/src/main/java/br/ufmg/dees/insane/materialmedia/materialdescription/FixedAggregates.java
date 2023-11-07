package br.ufmg.dees.insane.materialmedia.materialdescription;

import java.util.ArrayList;
import java.util.ListIterator;

public class FixedAggregates extends PhaseData {

  private ArrayList<Double> aggregateDiameters;
  private ArrayList<Double> percentageOfAreaPerDiameter;
  
  public FixedAggregates() {
  }


  public ArrayList<Double> sizeGeneration() {

	double aggregateArea = this.getAreaRegionHeterogeneity() * this.getPercentage();
	ArrayList<Double> dAggregate = new ArrayList<Double>(this.getAggregateDiameters());
	ArrayList<Double> dQuantity = new ArrayList<Double>();
	
	
	ListIterator<Double> itpercentageOfAreaPerDiameter = this.getPercentageOfAreaPerDiameter().listIterator();
	ListIterator<Double> itaggregateDiameters = this.getAggregateDiameters().listIterator();
	while (itpercentageOfAreaPerDiameter.hasNext()) {
		double percentage = itpercentageOfAreaPerDiameter.next();
		double diameter = itaggregateDiameters.next();
		double aux = percentage*aggregateArea;
		double aux2 = aux*Math.pow(diameter*diameter*Math.pow(4, -1)*Math.PI, -1);
		dQuantity.add(Math.floor(aux2));
	}
		
	
	ArrayList<Double> d1 = new ArrayList<Double>();

	int i = 0;
	ListIterator<Double> itdAggregate = dAggregate.listIterator();
	while (itdAggregate.hasNext()) {
		double diameter = itdAggregate.next();
		for (int j = 0; j < dQuantity.get(i); j++) {
			d1.add(diameter);
		}
		i++;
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
  
  public ArrayList<Double> getPercentageOfAreaPerDiameter() {
	return percentageOfAreaPerDiameter;
  }


  public void setPercentageOfAreaPerDiameter(ArrayList<Double> percentageOfAreaPerDiameter) {
	this.percentageOfAreaPerDiameter = percentageOfAreaPerDiameter;
	}

}
