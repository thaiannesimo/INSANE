package br.ufmg.dees.insane.util.iglacceleration;

import java.util.HashMap;
import java.util.Map;

import br.ufmg.dees.insane.util.io.IConsole;

public class StaticRelax implements IglAcceleration {

	private String type;
	private double coefficient;
	private HashMap<String, double[]> uCorr;
	  
	public StaticRelax(String type, double coefficient, HashMap<String, double[]> u) {
	    
		this.type = type;
	    this.coefficient = coefficient;
	    uCorr = u;
	}

	public void calculateCorrection(HashMap<String, double[]> u, HashMap<String, double[]> r) {
	   
	    String txt, key;
	    double atualPrevisto, anteriorCorrigido;
	    double [] aux;
	    txt = String.format("Relaxation coefficient: %1.3f", this.coefficient);
	    IConsole.println(txt);
	    IConsole.setShow(true);
	    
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
	  
	public HashMap<String, double[]> relaxation(HashMap<String, double[]> u, HashMap<String, double[]> du, HashMap<String, double[]> r){
	    
		this.calculateCorrection(u, r);
	    this.updateU(u);
	    
	    return u;
	}
}
