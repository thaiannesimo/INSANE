package br.ufmg.dees.insane.util.iglacceleration;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Map;

import br.ufmg.dees.insane.util.io.ConsoleManager;
import br.ufmg.dees.insane.util.io.IConsole;

public class StaticRelax implements IglAcceleration {

	private String type;
	private double coefficient;
	private HashMap<String, double[]> uCorr;
	
	//Túlio
	
	NumberFormat formatter = new DecimalFormat("000");
	  
	public StaticRelax(String type, double coefficient, HashMap<String, double[]> u) {
	    
		this.type = type;
	    this.coefficient = coefficient;
	    uCorr = u;
	}

	public void calculateCorrection(HashMap<String, double[]> u, HashMap<String, double[]> r, int numberOfMesoscale) {
	   
	    String txt, key;
	    double atualPrevisto, anteriorCorrigido;
	    double [] aux;
	    txt = String.format("Relaxation coefficient: %1.3f", this.coefficient);
	    
	    for(int j = 0; j < numberOfMesoscale; j++) {      
	      
	      String title = "Meso" + formatter.format(j+1);
	      
	      ConsoleManager console = ConsoleManager.getConsole(title);
	      console.println(txt);      
	            
	    }	    
	    
	    
	    if(this.uCorr.size() != 0) {
	      
	      for(Map.Entry<String,double []> iter : u.entrySet()) {
	        key = iter.getKey();
	        aux = new double [iter.getValue().length];
	        
	        for(int i=0; i<iter.getValue().length; i++) {
	          atualPrevisto = iter.getValue()[i];
	          anteriorCorrigido = this.uCorr.get(key)[i];
	          aux[i] = (this.coefficient * atualPrevisto) + ((1 - this.coefficient)*anteriorCorrigido);        
	        }
	        iter.setValue(aux);
	      }     
	    }   
	}
	  
	public void updateU(HashMap<String, double[]> u) {
		uCorr.putAll(u);
	}
	  
	public HashMap<String, double[]> relaxation(HashMap<String, double[]> u, HashMap<String, double[]> du, HashMap<String, double[]> r, int numberOfMesoscale){
	    
		this.calculateCorrection(u, r, numberOfMesoscale);
	    this.updateU(u);
	    
	    return u;
	}
}
