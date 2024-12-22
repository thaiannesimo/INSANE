package br.ufmg.dees.insane.util.iglacceleration;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import br.ufmg.dees.insane.util.io.ConsoleManager;
import br.ufmg.dees.insane.util.io.IConsole;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class DynamicRelax implements IglAcceleration{

	private String type;
	private double coefficient;
	private ArrayList<String> nodes;
	private ArrayList<HashMap<String, double[]>> uCorr = new ArrayList<HashMap<String, double[]>>();
	private ArrayList<HashMap<String, double[]>> uPrev = new ArrayList<HashMap<String, double[]>>();
	private HashMap<String, double[]> empty = new HashMap<String, double[]>();
	
 //Túlio
  
  NumberFormat formatter = new DecimalFormat("000");
	  
	public DynamicRelax(String type, double coefficient, HashMap<String, double[]> u, ArrayList<String> nodes) {
	    
		this.type = type;
		this.coefficient = coefficient;
	    this.nodes = nodes;
	    this.uCorr.add(0, u);
	    this.uCorr.add(1, empty);
	    this.uPrev.add(0, u);
	    this.uPrev.add(1, empty);
	}
	  
	public void updatePrev(HashMap<String, double[]> u) {
	    
		HashMap<String, double[]> uCopy = new HashMap<String, double[]>();
	    uCopy.putAll(u);
	    this.uPrev.set(1, this.uPrev.get(0));
	    this.uPrev.set(0, uCopy);
	}
	  
	public void updateCorr(HashMap<String, double[]> u) {
	    
	    HashMap<String, double[]> uCopy = new HashMap<String, double[]>();
	    uCopy.putAll(u);
	    this.uCorr.set(1, this.uCorr.get(0));
	    this.uCorr.set(0, uCopy);
	}
	  
	public void updateRelax () {
	    
		  HashMap<String, double[]> d_interf_prev0 = new HashMap<String, double[]>();
	    HashMap<String, double[]> d_interf_prev1 = new HashMap<String, double[]>();
	    HashMap<String, double[]> d_interf_corr0 = new HashMap<String, double[]>();
	    HashMap<String, double[]> d_interf_corr1 = new HashMap<String, double[]>();
	    
	    if(this.uCorr.get(1).isEmpty()) {
	      // TODO
	    }else {	      
	      // reconstruindo dicionarios somente com os nós da interface
	      
	      //dicionarios de soluções previstas
	      for(int i=0; i<uPrev.size(); i++) {
	        for(Map.Entry<String,double []> iter : uPrev.get(i).entrySet()) {
	          String key = iter.getKey();
	          double [] values = iter.getValue();
	          
	          Iterator<String> itIntGlobalNodes = this.nodes.iterator();
	          while(itIntGlobalNodes.hasNext()) {
	            String idNode = itIntGlobalNodes.next();	            
	            if(key.equals(idNode)) {
	              
	              if(i == 0) {
	                d_interf_prev0.put(key, values);
	              }else {
	                d_interf_prev1.put(key, values);
	              }
	            }
	          }
	        }  
	      }
	      
	      //dicionarios de soluções correntes
	      for(int i=0; i<uCorr.size(); i++) {
	        for(Map.Entry<String,double []> iter : uCorr.get(i).entrySet()) {
	          String key = iter.getKey();
	          double [] values = iter.getValue();
	          
	          Iterator<String> itIntGlobalNodes = this.nodes.iterator();
	          while(itIntGlobalNodes.hasNext()) {
	            String idNode = itIntGlobalNodes.next();	            
	            if(key.equals(idNode)) {             
	              if(i == 0) {
	                d_interf_corr0.put(key, values);
	              }else {
	                d_interf_corr1.put(key, values);
	              }
	            }
	          }
	        }  
	      }
	      
	      double [] aux;
	      //solução prevista corrente (n + 1)
	      aux = IglAcceleration.hashMapToArray(d_interf_prev0);
	      IVector dp0 = new IVector(aux);
	      //solução prevista do passo anterior (n)
	      aux = IglAcceleration.hashMapToArray(d_interf_prev1);
	      IVector dp1 = new IVector(aux);
	      //solução corrigida do passo anterior (n)
	      aux = IglAcceleration.hashMapToArray(d_interf_corr0);
	      IVector dc0 = new IVector(aux);
	      //solução corrigida do passo antes do anterior (n - 1)
	      aux = IglAcceleration.hashMapToArray(d_interf_corr1);
	      IVector dc1 = new IVector(aux);
	      
	      dc1.scale(-1);
	      IVector d1 = IVector.addReturn(dp1, dc1);
	      dc0.scale(-1);
	      IVector d0 = IVector.addReturn(dp0, dc0);
	      d1.scale(-1);
	      IVector dd = IVector.addReturn(d0, d1);
	      d1.scale(-1); //voltando o vector d1 aos valores originais
	      
	      double auxCoeff;
	      auxCoeff = (-1) * this.coefficient * ((d1.dot(dd))/(Math.pow(dd.norm(), 2)));
	      
	      this.coefficient = auxCoeff;
	    }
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
	    
	    if(this.uCorr.get(0).size() != 0) {
	      
	      for(Map.Entry<String,double []> iter : u.entrySet()) {
	        key = iter.getKey();
	        aux = new double[iter.getValue().length];
	        
	        for(int i=0; i<iter.getValue().length; i++) {
	          atualPrevisto = iter.getValue()[i];
	          anteriorCorrigido = this.uCorr.get(0).get(key)[i];
	          aux[i] = (this.coefficient * atualPrevisto) + ((1 - this.coefficient)*anteriorCorrigido);            
	        }      
	        iter.setValue(aux);
	      }     
	    }   
	}
	  
	public HashMap<String, double[]> relaxation(HashMap<String, double[]> u, HashMap<String, double[]> du, HashMap<String, double[]> r, int numberOfMesoscale){
	    
		this.updatePrev(u);
	    this.updateRelax();
	    this.calculateCorrection(u, r, numberOfMesoscale);
	    this.updateCorr(u);
	    
	    return u;
	}
}
