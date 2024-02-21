package br.ufmg.dees.insane.materialmedia.material;

public class MaterialParameters {
	
	private String Label = null;
	private double min = 0.0;
	private double max = 0.0;
	
	/**
	   * Empty constructor 
	   */
	  public MaterialParameters() {
		  
	  }
	  
		/**
	   * Constructor with input 
	   * parameters
	   */
	  public MaterialParameters(String label, double min, double max) {
		  this.setLabel(label);
		  this.setMin(min);
		  this.setMax(max);
	  }

	public String getLabel() {
		return Label;
	}

	public void setLabel(String label) {
		Label = label;
	}

	public double getMin() {
		return min;
	}

	public void setMin(double min) {
		this.min = min;
	}

	public double getMax() {
		return max;
	}

	public void setMax(double max) {
		this.max = max;
	}
	  
	  

}
