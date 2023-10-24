package br.ufmg.dees.insane.materialmedia.materialdescription;

import java.util.ArrayList;
import java.util.ListIterator;

public class IndirectMethod extends PhaseData {

  private ArrayList<Double> aggregateDiameters;
  private ArrayList<Double> percentageOfAreaPerDiameter;
  
  public IndirectMethod() {
  }


  public ArrayList<Double> sizeGeneration() {
	
	ArrayList<Double> d1 = new ArrayList<Double>();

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
