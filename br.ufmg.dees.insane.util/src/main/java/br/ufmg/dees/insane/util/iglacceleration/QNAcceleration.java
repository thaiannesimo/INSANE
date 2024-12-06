package br.ufmg.dees.insane.util.iglacceleration;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class QNAcceleration implements IglAcceleration {

	private String type;
	private double coefficient;
	private ArrayList<HashMap<String, double []>> duList;
	private ArrayList<HashMap<String, double []>> rList;
	private ArrayList<HashMap<String, double []>> krList;
	private HashMap<String, double[]> empty = new HashMap<String, double[]>();
	private HashMap<String, double[]> du = new HashMap<String, double[]>();
	private int n;
	
 //Túlio
  
  NumberFormat formatter = new DecimalFormat("000");
	  
	public QNAcceleration(String type, double coefficient, HashMap<String, double []> u) {
	    
	    this.type = type;
	    this.coefficient = coefficient;
	    this.rList = new ArrayList<HashMap<String, double []>>();
	    this.duList = new ArrayList<HashMap<String, double []>>();
	    this.duList.add(u);
	    this.krList = new ArrayList<HashMap<String, double []>>();
	    this.krList.add(empty);
	}

	public void calculateCorrection(HashMap<String, double[]> du, HashMap<String, double[]> r, int numberOfMesoscale) {
	    
	    double scalar;   
	    this.rList.add(r);
	    
	    for(Map.Entry<String,double []> iter : du.entrySet()) {
	      String key = iter.getKey();
	      double [] value = new double[iter.getValue().length];

	      if(!(r.containsKey(key))){
	        r.put(key, value);
	      }    
	    }
	    
	    if(this.n == 0)
	      this.duList.add(du);
	    else {
	      
	    	for(int i=1; i<this.n; i++) {
	        double [] aux1;
	        aux1 = IglAcceleration.hashMapToArray(rList.get(i)); //transformando o hashmap na posição i de rList em array de doubles
	        IVector rVec1 = new IVector(aux1); //criando um obj IVector a partir do array anterior
	        
	        aux1 = IglAcceleration.hashMapToArray(du); //transformando o hashmap du em array de doubles
	        IVector duVec1 = new IVector(aux1); //criando um obj IVector a partir do array anterior
	        
	        aux1 = IglAcceleration.hashMapToArray(this.getLinearCombFromHashMap(1.0, this.duList.get(i), 1.0, this.krList.get(i))); //transformando o hashmap resultante da combinação linear em array de doubles
	        IVector linearCombVec1 = new IVector(aux1); //criando um obj IVector a partir do array anterior
	        
	        scalar = (-1)*(rVec1.dot(duVec1)/rVec1.dot(linearCombVec1)); //calculando scalar a partir do produto interno do vetor rVec1 e duVec1 dividido pelo produto interno de rVec1 e linearCombVec
	        du = this.getLinearCombFromHashMap(1.0, du, scalar, this.krList.get(i));
	      }
	      
	      this.krList.add(du);
	      double [] aux2;
	      aux2 = IglAcceleration.hashMapToArray(rList.get(this.n));
	      IVector rVec2 = new IVector(aux2);
	      
	      aux2 = IglAcceleration.hashMapToArray(du);
	      IVector duVec2 = new IVector(aux2);
	      
	      aux2 = IglAcceleration.hashMapToArray(this.getLinearCombFromHashMap(1.0, this.duList.get(this.n), 1.0, du));
	      IVector linearCombVec2 = new IVector(aux2);
	      
	      this.duList.add(this.getLinearCombFromHashMap(-1.0, du, (rVec2.dot(duVec2)/rVec2.dot(linearCombVec2)), du));     
	    }
	    
	    this.n++;
	    du = this.duList.get((duList.size())-1);//armazena em du o último hashmap da lista duList
	}
	  
	public HashMap<String, double[]> relaxation(HashMap<String, double[]> u, HashMap<String, double[]> du, HashMap<String, double[]> r, int numberOfMesoscale){
	    
		if(!(du.isEmpty())) {
	      this.du = this.negativeHashMap(du);
	      this.calculateCorrection(this.du, r, numberOfMesoscale);
	      u = this.getLinearCombFromHashMap(1.0, u, this.coefficient, this.du);
		}
	    
		return u;
	}
	  
	private HashMap<String, double[]> negativeHashMap(HashMap<String, double[]> hm){
	    
	    HashMap<String, double[]> result = new HashMap<String, double[]>();
	    String key;
	    double [] vAux;
	    
	    for(Map.Entry<String,double []> iter : hm.entrySet()) {
	      key = iter.getKey();
	      vAux = new double[iter.getValue().length];
	      for(int i=0; i<iter.getValue().length; i++) {

	        vAux[i] = (-1)*(hm.get(key)[i]);
	      }    
	      result.put(key,vAux);    
	    }
	    
	    return result;	    
	}
	  
	private HashMap<String,double[]> getLinearCombFromHashMap(double s1, HashMap<String, double[]> hm1, double s2, HashMap<String, double[]> hm2){
	    
	    HashMap<String, double[]> result = new HashMap<String, double[]>();
	    String key;
	    double [] vAux;
	    
	    for(Map.Entry<String,double []> iter : hm1.entrySet()) {
	      key = iter.getKey();
	      vAux = new double[iter.getValue().length];
	      for(int i=0; i<iter.getValue().length; i++) {

	        vAux[i] = (s1*hm1.get(key)[i]) + (s2*hm2.get(key)[i]);
	      }    
	      result.put(key,vAux);    
	    }
	    
	    return result;
	}
}
