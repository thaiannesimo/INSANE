package br.ufmg.dees.insane.util.iglacceleration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * A class that defines the relaxation and acceleration techniques of the IGL-MEFGgl strategy.
 * @author Ana Clara Pedras Bueno
 * @since 12/06/2023
 */

public abstract class IglAcceleration {
  
  public static IglAcceleration factoryIglAcc(String type, double coefficient, HashMap<String, double[]> u, ArrayList<String> globalInterfaceNodes) {
	    
	    IglAcceleration iglAcc = null;
	    
	    switch(type) {
	      case("STATIC"):
	        iglAcc = new StaticRelax(type, coefficient, u);
	      break;
	      case("DYNAMIC"):
	        iglAcc = new DynamicRelax(type, coefficient, u, globalInterfaceNodes);
	      break;
	      case("QNA"):
	        iglAcc = new QNAcceleration(type, coefficient, u);
	      break;
	      default:
	        System.out.print("No valid acceleration technique was selected: 'STATIC' (static relaxation), 'DYNAMIC' (dynamic relaxation) or 'QNA' (Quasi-Newton Acceleration).");      
	    }
	    
	    return iglAcc;
	  }
  
  public abstract void calculateCorrection(HashMap<String, double[]> u, HashMap<String, double[]> r);
  
  public abstract HashMap<String, double[]> relaxation(HashMap<String, double[]> u, HashMap<String, double[]> du, HashMap<String, double[]> r);

  public double[] hashMapToArray(HashMap<String,double[]> hm) {
    
    ArrayList<Double> arrayList = new ArrayList<Double>();
    double aux;
    
    for(Map.Entry<String,double []> iter : hm.entrySet()) {
      for(int i=0; i<iter.getValue().length; i++) {
        aux = iter.getValue()[i];
        arrayList.add(aux);
      }
    }
    
    double [] array = new double[arrayList.size()];
    for(int j=0; j<array.length; j++) {
      array[j] = arrayList.get(j);
    }
    
    return array;
  }
  
}
