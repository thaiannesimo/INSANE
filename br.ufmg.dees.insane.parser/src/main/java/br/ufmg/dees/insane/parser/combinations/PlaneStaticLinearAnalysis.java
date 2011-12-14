/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2007
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.insane.dees.ufmg.br
 * 
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU General Public License
 * as published by the Free Software Foundation; either version 2
 * of the License, or any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 */

package br.ufmg.dees.insane.parser.combinations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.model.femModel.problemDriver.Parametric;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;

/**
 * A class to combine the numerical core classes resulting in a framed static
 * linear analysis.
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 22/07/2009
 */
public class PlaneStaticLinearAnalysis extends Combinable implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap;
	
	/**
	 * Constructor default.
	 */
	public PlaneStaticLinearAnalysis() {
		this.setConstitutiveModel(new LinearElasticConstModel());
		this.setDegenerationsDataStructureMap(new HashMap<String, HalfEdgeDataStructure>());
		super.setMaterialsMap(new HashMap<String, Material>());
		super.setDegenerationsMap(new HashMap<String, Degeneration>());
		
		//Setting the defaut Degeneration
		this.addDegeneration("PrescribedDegeneration", "PrescribedDegeneration", this.getValidDegenerationMap("PrescribedDegeneration"));
		this.setDegenerationValues("PrescribedDegeneration", "Thickness", 1.0);
		
		//setting the defaut Material
		this.addMaterial("Material", "LinearElasticIsotropic", this.getValidMaterialMap("LinearElasticIsotropic"));
		this.setMaterialValues("Material", Material.ELASTICITY , 2.0e8);
		this.setMaterialValues("Material", Material.POISSON , 0.2);
		this.setMaterialValues("Material", Material.SHEAR_MODULUS , 8.3333333e7);
		this.setMaterialValues("Material", Material.SHEAR_FACTOR , 1.0);
		this.setMaterialValues("Material", Material.THERMAL_COEFF , 0.0);
		
		//setting problemDriver
		super.setProblemDriver(new Parametric());
		
		//setting loading
		super.setLoadings(new ArrayList<Loading>());
		ArrayList<LoadCombination> combinationList = new ArrayList<LoadCombination>();
		LoadCombination loadCombination = new LoadCombination("LoadCombination1");
		combinationList.add(loadCombination);
		super.setLoadCombinations(combinationList);
		super.setLoadCases(new ArrayList<LoadCase>());
	}
	
	/**
	 * @return the label of this class.
	 */
	public String getLabel() {
		return "Plane Static Linear Analysis";
	}

	/** {@inheritDoc} */
	protected ArrayList<AnalysisModel> getValidAnalysisModelsFromINSANE() {
		ArrayList<AnalysisModel> anlModelList = new ArrayList<AnalysisModel>();
		anlModelList.add(new PlaneStress());
		anlModelList.add(new PlaneStrain());
		anlModelList.add(new Axisymmetric());
		return anlModelList;
	}

	/** {@inheritDoc} */
	@Override
	protected ArrayList<Degeneration> getValidDegenerationsFromINSANE() {
		ArrayList<Degeneration> degenerationsList = Degeneration.getCombinables(this.getAnalysisModel());
		return degenerationsList;
	}
	
	/**
	 * @return the arraylist of degenerations.
	 */
	public ArrayList<String> getValidDegenerationTypes() {
		ArrayList<Degeneration> degenerationList = this.getValidDegenerationsFromINSANE();
		ArrayList<String> m = new ArrayList<String>();
		for (int i = 0; i < degenerationList.size(); i++) {
			
			if (degenerationList.get(i) instanceof PrescribedDegeneration) {
				m.add("PrescribedDegeneration");
							
			} else if (degenerationList.get(i) instanceof Thickness)  {
				m.add("Thickness");
			}
		}
		return m;
	}	
	
	/**
	 * This method returns a hash map with the necessary values for a given
	 * instance.
	 * @param s the instance name
	 * @return the material values
	 */
	public Object getValidDegenerationMap(String s) {
		ArrayList<String> degenerationsList = this.getValidDegenerationTypes();
		Degeneration deg = null;
		for (int i = 0; i < degenerationsList.size(); i++) {
			if (degenerationsList.get(i).equals(s)) {
				deg = this.getValidDegenerationsFromINSANE().get(i);
				i = degenerationsList.size();
			}
		}
		
		Object values = null;
			HashMap<Object, Object> map = new HashMap<Object, Object>(); 
			map.putAll(deg.getDegenerationValues());
			map.put("MATERIAL", null);
			values = map;
				
		return  values;
	}
	
	
	/**
	 * Allows the degeneration creation. 
	 * @param label the degeneration's label.
	 * @param instance the type.
	 * @param values the degeneration's value.
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void addDegeneration(String label, String instance, Object values) {
		if (instance.equals("PrescribedDegeneration")) {
			PrescribedDegeneration deg = new PrescribedDegeneration();
			deg.setOriginalLabel(label);
			deg.setMaterial(this.getMaterialsMap().get(((HashMap<String, Object>) values).get("MATERIAL")));
									
			((HashMap<String, Object>) values).remove("MATERIAL");	
			((HashMap<String, Object>) values).remove("DiscreteDataStructure");	
			
			deg.setDegenerationValues2((HashMap<String, Double>) values);
			this.getDegenerationsMap().put(label, deg);
		} 
	}
		
	/**
	 * This method returns an object with the existing degeneration values.
	 * @param key the material's name  
	 * @return the map with the materials values
	 */
	public HashMap<String, Double> getDegenerationValues(String key) {
		HashMap<String, Double> map = new HashMap<String, Double>();
		if (this.getDegenerationsMap().keySet().contains(key)) {
			if (this.getDegenerationsMap().get(key) instanceof PrescribedDegeneration) {
				map = this.getDegenerationsMap().get(key).getDegenerationValues();
				
			} else {
				map = new HashMap<String, Double>();
				map.put("MATERIAL_POINTS", Double.parseDouble("" + this.getDegenerationsMap().get(key).getMaterialPoints().size()));
			}
		}
		
		return map;
	}
	
	/**
	 * This method sets a degeneration value by receiving the degeneration's label, the value's key and the value itself.
	 * @param key the values's name
	 * @param label the degeneration's label
	 * @param value the value
	 */
	public void setDegenerationValues(String label, String key, double value) {
		((PrescribedDegeneration) this.getDegenerationsMap().get(label)).setDegenerationValues2(key, value);
	}
	
	/**
	 * This method sets a material value by receiving the material's label, the value's key and the value itself.
	 * @param key the values's name
	 * @param label the degeneration's label
	 * @param value the value
	 */
	public void setMaterialValues(String label, String key, double value) {
		this.getMaterialsMap().get(label).setMaterialValues(key, value);
	}

	/**
	 * Sets a material at a prescribed degeneration. 
	 * @param label the degeneration's label.
	 * @param instance the type.
	 * @param mat the degeneration's material.
	 */
	@Override
	public void setMaterialAtDegeneration(String label, String instance, String mat) {
		if (instance.equals("PrescribedDegeneration")) {
			((PrescribedDegeneration) this.getDegenerationsMap().get(label)).setMaterial(this.getMaterialsMap().get(mat));		
		}		
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<String> getUsedMaterialsList() {
		ArrayList<String> usedMat = new ArrayList<String>();
		for (int i = 0; i < this.getDegenerationsMap().size(); i++) {
			Degeneration deg = this.getDegenerationsMap().get(i);
			
			 if (deg instanceof PrescribedDegeneration) {
					usedMat.add(this.getMaterialKey(deg.getMaterial()));
			}
		}		
		
		return usedMat;
	}

	/**
	 * Gets the material of a prescribed degeneration. 
	 * @param deg the degeneration's label
	 * @return mat the material's label
	 */
	@Override
	public String getMaterialOfDegeneration(String deg) {
		Degeneration degeneretion = this.getDegenerationsMap().get(deg);
		String mat = "";
		if (degeneretion instanceof PrescribedDegeneration) {
				mat = this.getMaterialKey(degeneretion.getMaterial());
		}
		
		return mat;
	}

	
	/**
	 * Gets the material of a prescribed degeneration. 
	 * @param dataStructure the data structure
	 * @return femModel 
	 */
	public FemModel buildFemModel(HalfEdgeDataStructure dataStructure) {

		return null;
	}
	
	/**
	 * Verifies if everything is ok with the model information. 
	 * a) Element without section
	 * b) Section without material
	 * c) Section with null inertia
	 * d) Section without alpha (if there is a temperature change)
	 * e) Section without height (if there is a temperature change)
	 * f) Load combination without load cases
	 * g) No load combinations 
	 * @param dataStructure the Half Edge Data Structure to verify
	 * @return message The error message.
	 */
	public String verifyDataConsistency(HalfEdgeDataStructure dataStructure) {
		int a = 0;
		int b = 0;
		int c = 0;
		int d = 0;
		int e = 0;
		int f = 0;
		int g = 0;

		ArrayList<String> edgesWithTemp = new ArrayList<String>();

		for (int j = 0; j < this.getLoadings().size(); j++) {
			Loading l = this.getLoadings().get(j);
			ArrayList<String> list = new ArrayList<String>();
			list.addAll(l.getTemperature().keySet());
			for (int k = 0; k < list.size(); k++) {
				if ((l.getTemperature().get(list.get(k)).getDoublePointValue(0) != 0.0) || (l.getTemperature().get(list.get(k)).getDoublePointValue(0) != 0.0) || (l.getTemperature().get(list.get(k)).getDoublePointValue(0) != 0.0)) {

					edgesWithTemp.add(list.get(k));

				}
			}
		}
		
		
		for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
			Edge edge = dataStructure.getEdgesList().get(i);
		
			if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))) == null) {
				a++;
			} else {
				if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getMaterial() == null) {
					b++;
				}
				
				if (this.getAnalysisModel() instanceof PlaneFrame || this.getAnalysisModel() instanceof PlaneTruss || this.getAnalysisModel() instanceof Beam) {
					if ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")) instanceof PrescribedDegeneration) {
						if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.INERTIA_Z) == 0.0) {
							c++;
						}
					}
				} else if (this.getAnalysisModel() instanceof SpaceFrame || this.getAnalysisModel() instanceof SpaceTruss) {
					if ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")) instanceof PrescribedDegeneration) {
						if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.INERTIA_X) == 0.0
								|| ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.INERTIA_Y) == 0.0
								|| ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.INERTIA_Z) == 0.0) {
							c++;
						}
					}
					
				} else if (this.getAnalysisModel() instanceof Grid) {
					if ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")) instanceof PrescribedDegeneration) {
						if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.INERTIA_X) == 0.0
								|| ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.INERTIA_Y) == 0.0) {
							c++;
						}
					}
				}		
				
				
				
				if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getMaterial().getMaterialValues(Material.THERMAL_COEFF) == 0.0
						&& (edgesWithTemp.contains(edge.getId()))) {
					d++;
				}
				
				if ((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION")) instanceof PrescribedDegeneration) {
					if (((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.HEIGHT) == 0.0
							&& (edgesWithTemp.contains(edge.getId()))) {
						e++;
					}
				}
			}
		}
		
		if (super.getLoadCombinations().size() == 0) {
			g++;
		} else {
			for (int i = 0; i < super.getLoadCombinations().size(); i++) {
				if (super.getLoadCombinations().get(i).getLoadCasesList().size() == 0) {
					f++;
				}
			}
		}

		String msg = "";
		
		if (a == 1) {
			msg += "There is an element without a cross section.\n";
		} else if (a > 1) {
			msg += "There are elements without cross section.\n";
		}
		
		if (b == 1) {
			msg += "There is a cross section without a material.\n";
		} else if (b > 1) {
			msg += "There are cross sections without material.\n";
		}
		
		if (c == 1) {
			msg += "There is a cross section with a null inertia.\n";
		} else if (c > 1) {
			msg += "There are cross sections with null inertia.\n";
		}
		
		if (d == 1) {
			msg += "The thermal coefficient for a material is null (and it is necessary).\n";
		} else if (d > 1) {
			msg += "The thermal coefficients for some materials are null (and they are necessary).\n";
		}
		
		if (e == 1) {
			msg += "The height of a cross section is null (and it is necessary).\n";
		} else if (e > 1) {
			msg += "The heights of some cross sections are null (and they are necessary).\n";
		}
		
		if (f == 1) {
			msg += "There is a load combination without load cases.\n";
		} else if (f > 1) {
			msg += "There are load combinations without load cases.\n";
		}
		
		if (g != 0) {
			msg += "There are no load combinations to analyse.\n";
		}
		
		return msg;
	}

	/**
	 * This method returns a String array list with the instanciable material
	 * classes.
	 * 
	 * @return m the string array list
	 */
	public ArrayList<String> getValidIterativeStrategyTypes() {
		ArrayList<String> m = new ArrayList<String>();
		m.add("Not Supported");
		return m;
	}
	
	/**
	 * @return the analysis type list.
	 */
	protected ArrayList<IterativeStrategy> getValidIterativeStrategyFromINSANE() {
		return null;
	}
	
	/**
	 * This method returns a Hash Map with the existing materials values.
	 * @param key the material's name  
	 * @return the map with the materials values
	 */
	public String[] getIterativeStrategyKeys(String key) {
		String[] isKeys = new String[1];
		isKeys[0] = "Not Supported";
		return isKeys;
	}
	
	/**
	 * @return the analysis type list.
	 */
	public String getSolutionName() {
		return "SteadyState";
	}
	/**
	 * @return the analysis type list.
	 */
	public String[] getValidStepsFromINSANE() {
		String[] keys = new String[1];
		keys[0] = "Not Supported";
		return keys;
	}  
	
	/**
	 * @return the analysis type list.
	 */
	public String[] getSolutionValues() {
		SteadyState sol = new SteadyState();
		return sol.getKeys();
	}
	
	/**
	 * @return the analysis type list.
	 */
	public Solution getSolution() {
		SteadyState sep = new SteadyState();
		return sep;
	}
	
	/**
	 * @return the degenerationsDataStructureMap
	 */
	public HashMap<String, HalfEdgeDataStructure> getDegenerationsDataStructureMap() {
		return degenerationsDataStructureMap;
	}

	/**
	 * @param degenerationsDataStructureMap the degenerationsDataStructureMap to set
	 */
	public void setDegenerationsDataStructureMap(HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap) {
		this.degenerationsDataStructureMap = degenerationsDataStructureMap;
	}

	@Override
	protected ArrayList<Shape> getValidShapesFromINSANE() {
		// TODO Auto-generated method stub
		return null;
	}



}
