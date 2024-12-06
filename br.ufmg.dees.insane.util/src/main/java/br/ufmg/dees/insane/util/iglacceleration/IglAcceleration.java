package br.ufmg.dees.insane.util.iglacceleration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * A class that defines the relaxation and acceleration techniques of the IGL-MEFGgl strategy.
 * @author Ana Clara Pedras Bueno
 * @since 17/08/2023
 */

public interface IglAcceleration {

	/**
	 * Instantiates the relaxation and acceleration techniques
	 * @param type type of technique
	 * @param coefficient relaxation coefficient
	 * @param u displacements
	 * @param globalInterfaceNodes nodes in interface of global model
	 * @return
	 */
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
	        iglAcc = new QNAcceleration(type, coefficient, u); ///// >>> não funciona corretamente ainda
	      break;
	      default:
	        System.out.print("No valid acceleration technique was selected: 'STATIC' (static relaxation), 'DYNAMIC' (dynamic relaxation) or 'QNA' (Quasi-Newton Acceleration).");      
	    }
	    
	    return iglAcc;
	}
  
	public void calculateCorrection(HashMap<String, double[]> u, HashMap<String, double[]> r, int numberOfMesoscale);
  
	public HashMap<String, double[]> relaxation(HashMap<String, double[]> u, HashMap<String, double[]> du, HashMap<String, double[]> r, int numberOfMesoscale);

	/**
	 * Create e return an array of double from a hashmap 
	 * @param hm hashmap
	 * @return
	 */
	public static double[] hashMapToArray(HashMap<String,double[]> hm) {
    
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
