package br.ufmg.dees.insane.model.modeldatamanager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.FemModel;

public class MaterialPropertiesDrawDataManager extends ModelDataManager implements Cloneable{

	Material material = null;
	private ArrayList<String> materiallabelList = new ArrayList<String>();
	
	private boolean materialPropertiesDrawIsEnable = false;

	  /** The values of the parameters and their maximum and minimum value*/
	  private ArrayList<HashMap<String, double[]>> parameterLimits = new ArrayList<HashMap<String, double[]>>();
	
	/**
	   * The constructor of this class..
	   */
	  public MaterialPropertiesDrawDataManager() {
	  }

	  /**
	   * The constructor of this class.
	   * @param model fem model.
	   */
	  public MaterialPropertiesDrawDataManager(FemModel model) {
	    this.setModel(model);
	  }

	  /**
	   * Initialize.
	   */
	  public void init() {
		  ListIterator<Material> materialList = this.getModel().getMaterialsList().listIterator();
		  int aux = 0;
		  while (materialList.hasNext()) {
			  Material mat = materialList.next();
			  HashMap<String, double[]> parameters = parameterLimits.get(aux); 
			  String[] keys = (String[]) parameters.keySet().toArray();
			  for(int i = 0; i < keys.length ;i++) {
				  String currentKey = keys[i];
				  double[] limits = parameters.get(currentKey);
				  double min = limits[0];
				  double max = limits[1];
				  double parameterDrawn = this.generateRandonNumbers(min, max);
				  mat.getMaterialValues().put(currentKey, parameterDrawn);			  
			  }
			  aux = aux +1;
		  }
	  }
	  
	  public double generateRandonNumbers(double min, double max) {
		  double random = (double)(Math.random() * (max - min) + min);
		  return random;
	  }
	  
	  public boolean isMaterialPropertiesDrawIsEnable() {
			return materialPropertiesDrawIsEnable;
		}

		public void setMaterialPropertiesDrawIsEnable(boolean materialPropertiesDrawIsEnable) {
			this.materialPropertiesDrawIsEnable = materialPropertiesDrawIsEnable;
		}

		public ArrayList<String> getMateriallabelList() {
			return materiallabelList;
		}

		public void setMateriallabelList(ArrayList<String> materiallabelList) {
			this.materiallabelList = materiallabelList;
		}

		public ArrayList<HashMap<String, double[]>> getParameterLimits() {
			return parameterLimits;
		}

		public void setParameterLimits(ArrayList<HashMap<String, double[]>> parameterLimits) {
			this.parameterLimits = parameterLimits;
		}
		  
	  
}
