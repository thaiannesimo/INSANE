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
import br.ufmg.dees.insane.analysisModel.Beam;
import br.ufmg.dees.insane.analysisModel.Grid;
import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceFrame;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.loads.LoadCaseUtil;
import br.ufmg.dees.insane.util.loads.LoadCombinationUtil;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * A class to combine the numerical core classes resulting in a framed static
 * linear analysis.
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 22/07/2009
 */
public class FramedStaticLinearAnalysis extends Combinable implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Constructor default.
	 */
	public FramedStaticLinearAnalysis() {
		super.setMaterialsMap(new HashMap<String, Material>());
		super.setDegenerationsMap(new HashMap<String, Degeneration>());
		super.setProblemDriver(new Frame());
		super.setLoadings(new ArrayList<Loading>());
		super.setLoadCombinations(new ArrayList<LoadCombinationUtil>());
		super.setLoadCases(new ArrayList<LoadCaseUtil>());
		
	}
	
	/**
	 * @return the label of this class.
	 */
	public String getLabel() {
		return "Framed Static Linear Analysis";
	}

	/** {@inheritDoc} */
	protected ArrayList<AnalysisModel> getValidAnalysisModelsFromINSANE() {
		ArrayList<AnalysisModel> anlModelList = new ArrayList<AnalysisModel>();
		anlModelList.add(new PlaneFrame());
		anlModelList.add(new PlaneTruss());
		anlModelList.add(new Beam());
		anlModelList.add(new Grid());
		anlModelList.add(new SpaceFrame());
		anlModelList.add(new SpaceTruss());
		return anlModelList;
	}

	/** {@inheritDoc} */
	protected ArrayList<Material> getValidMaterialsFromINSANE() {
		ArrayList<Material> materialList = new ArrayList<Material>();
		materialList.add(new LinearElasticIsotropic());
		return materialList;
	}
		
	/** {@inheritDoc} */
	public void addMaterial(String label, String instance, HashMap<String, Double> map) {

		if (super.getValidMaterialTypes().contains(instance)) {

			if (instance.equals("LinearElasticIsotropic")) {
				LinearElasticIsotropic mat = new LinearElasticIsotropic();
				mat.setMaterialValues(map);
				super.getMaterialsMap().put(label, mat);
			}
		}
	}
	
	/** {@inheritDoc} */
	@Override
	protected ArrayList<Degeneration> getValidDegenerationsFromINSANE() {
		ArrayList<Degeneration> degenerationsList = new ArrayList<Degeneration>();
		degenerationsList.add(new CrossSection());
		degenerationsList.add(new PrescribedDegeneration());
		return degenerationsList;
	}
	
	/**
	 * @return the arraylist of degenerations.
	 */
	public ArrayList<String> getValidDegenerationTypes() {
		ArrayList<Degeneration> degenerationList = this.getValidDegenerationsFromINSANE();
		ArrayList<String> m = new ArrayList<String>();
		for (int i = 0; i < degenerationList.size(); i++) {
			
			if (degenerationList.get(i) instanceof CrossSection) {
				m.add("CrossSection");
							
			} else if (degenerationList.get(i) instanceof PrescribedDegeneration)  {
				m.add("PrescribedDegeneration");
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
		if (deg instanceof CrossSection) {
			values = deg.getMaterialPoints();
		} else {
			
			HashMap<Object, Object> map = new HashMap<Object, Object>(); 
					
			map.putAll(deg.getDegenerationValues());
			map.put("MATERIAL", null);
			values = map;
		}
		
				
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
			deg.setDegenerationValues((HashMap<String, Double>) values);
			this.getDegenerationsMap().put(label, deg);
		
		} 
		
		if (instance.equals("CrossSection")) {
			CrossSection css = new CrossSection();
			css.setOriginalLabel(label);
			
			ArrayList<MaterialPoint> matPoints = new ArrayList<MaterialPoint>();
			HalfEdgeDataStructure dataStructure = (HalfEdgeDataStructure) values;
			for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
				Face f = dataStructure.getFacesList().get(i);
				MaterialPoint matPoint = new MaterialPoint();
				matPoint.setMaterial(this.getMaterialsMap().get(f.getValue("material")));
				matPoint.setPoint((IPoint3d) f.getValue("point"));
				matPoint.setVolume((Double) f.getValue("dx"), (Double) f.getValue("dy"), (Double) f.getValue("dz"));
				matPoints.add(matPoint);
				//this.getUsedMaterialsList().add((String) f.getValue("material"));
			}
						
			css.setMaterialPoints(matPoints);
			this.getDegenerationsMap().put(label, css);
		}
	
	}
	
	/**
	 * This method returns an objetc with the existing degeneration values.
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
	
	/**
	 * Gets the material of a prescribed degeneration. 
	 */
	@Override
	public String getMaterialOfDegeneration(String deg) {
		Degeneration degeneretion = this.getDegenerationsMap().get(deg);
		String mat = "";
		if (degeneretion instanceof CrossSection) {
			
				mat = this.getMaterialKey(degeneretion.getMaterialPoints().get(0).getMaterial());
			
		} else if (degeneretion instanceof PrescribedDegeneration) {
			    
				mat = this.getMaterialKey(degeneretion.getMaterial());
			}
		
		return mat;
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<String> getUsedMaterialsList() {
		ArrayList<String> usedMat = new ArrayList<String>();
		for (int i = 0; i < this.getDegenerationsMap().size(); i++) {
			Degeneration deg = this.getDegenerationsMap().get(i);
			
			if (deg instanceof CrossSection) {
				for (int j = 0; j < deg.getMaterialPoints().size(); j++) {
					usedMat.add(this.getMaterialKey(deg.getMaterialPoints().get(j).getMaterial()));
				}
			} else if (deg instanceof PrescribedDegeneration) {
				    
					usedMat.add(this.getMaterialKey(deg.getMaterial()));
				}
		}		
		
		return usedMat;
	}

	@Override
	public FemModel buildFemModel(HalfEdgeDataStructure dataStructure) {
		String[] DOFLabels = super.getDualVariableLabels();
		
		FemModel model = new FemModel();
		
		// the FEM Model label
		model.setLabel(dataStructure.getId());
		
		// creating the nodes
		for (int i = 0; i < dataStructure.getVerticesList().size(); i++) {
			Vertex vertex = dataStructure.getVerticesList().get(i);
			Node node = new Node();
			
			node.setLabel(vertex.getId());
			node.setPoint(vertex.getCoords());

			BooleanPointValues restraints = new BooleanPointValues();
			restraints.setPoint(vertex.getCoords());
			
			DoublePointValues preDisplacements = new DoublePointValues();
			preDisplacements.setPoint(vertex.getCoords());
			
			ArrayList<Boolean> listR = new ArrayList<Boolean>();
			ArrayList<Double> listP = new ArrayList<Double>();
			
			for (int j = 0; j < DOFLabels.length; j++) {
				listR.add((Boolean) vertex.getValue("RESTRAINT-" + DOFLabels[j]));
				listP.add((Double) vertex.getValue("PREDISPLACEMENT-" + DOFLabels[j]));
			}
			
			restraints.setPointValueAsBoolean(listR);
			node.setNodeValues(Node.RESTRAINTS, restraints);
			
			preDisplacements.setPointValueAsDouble(listP);
			node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
			
			model.add(node);
		}
		
		// creating the elements
		for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
			Edge edge = dataStructure.getEdgesList().get(i);
			FrameElement element = new FrameElement();
			
			element.setLabel(edge.getId());
			element.setAnalysisModel(super.getAnalysisModel());
			element.setProblemDriver(super.getProblemDriver());
			//element.setShape(new LinearCubic1DCart());
			element.setConstitutiveModel(((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getMaterial().getConstitutiveModels().get(0));
			
			ArrayList<ElementNode> list = new ArrayList<ElementNode>();
			
			// initial incidence node
			ElementNode enStart = new ElementNode();
			enStart.setNode(model.getNode(edge.getVStart().getId()));
			
			BooleanPointValues releasesI = new BooleanPointValues();
			releasesI.setPoint(edge.getVStart().getCoords());
			
			ArrayList<Boolean> listRI = new ArrayList<Boolean>();
			for (int j = 0; j < DOFLabels.length; j++) {
				listRI.add((Boolean) edge.getValue("RELEASE-" + DOFLabels[j] + "-I"));
			}
			
			releasesI.setPointValueAsBoolean(listRI);
			enStart.setNodeValues(ElementNode.LIBERATIONS, releasesI);

			// final incidence node
			ElementNode enEnd = new ElementNode();
			enEnd.setNode(model.getNode(edge.getVEnd().getId()));
			
			BooleanPointValues releasesF = new BooleanPointValues();
			releasesF.setPoint(edge.getVEnd().getCoords());
			
			ArrayList<Boolean> listRF = new ArrayList<Boolean>();
			for (int j = 0; j < DOFLabels.length; j++) {
				listRF.add((Boolean) edge.getValue("RELEASE-" + DOFLabels[j] + "-F"));
			}
			
			releasesF.setPointValueAsBoolean(listRF);
			enStart.setNodeValues(ElementNode.LIBERATIONS, releasesF);
			
			element.setIncidence(list);
			
			model.add(element);
		}
		
		// setting the LoadCombinations list
		for (int i = 0; i < this.getLoadCombinations().size(); i++) {
			//model.add(this.getLoadCombinations().get(i));
		}
		
		return model;
	}
	
	public boolean verifyDataConsistency(HalfEdgeDataStructure dataStructure){
		boolean control = true;
		
		for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
			Edge edge = dataStructure.getEdgesList().get(i);
		
			try {
				((Degeneration) super.getDegenerationsMap().get(edge.getValue("DEGENERATION"))).getMaterial().getConstitutiveModels().get(0);
			} catch (NullPointerException e) {
				control = false;
			}
		}

		return control;
	}

}
