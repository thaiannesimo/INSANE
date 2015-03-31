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
import br.ufmg.dees.insane.analysisModel.Plane;
import br.ufmg.dees.insane.analysisModel.PlaneStrain;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Edge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Face;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdge;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.DamageLawContinuumPolynomial;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.HardeningLawLinear;
import br.ufmg.dees.insane.materialMedia.material.inelasticLaw.InelasticLaw;
import br.ufmg.dees.insane.model.femModel.FemModel;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.element.Triangular;
import br.ufmg.dees.insane.model.femModel.load.ElementAreaLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.load.FEMLoading;
import br.ufmg.dees.insane.model.femModel.load.InitialEquivalentNodalLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femModel.shape.Q4;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.femModel.shape.T3;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativeStrategy.CilindricalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.GeneralizedDisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.InitialOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativeStrategy.LoadControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.OrthogonalResidueControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.UpdateOrthogonalArcLengthControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.WorkControl;
import br.ufmg.dees.insane.solution.solverAdapter.FEMSolverAdapter;
import br.ufmg.dees.insane.solution.step.ModifiedNewtonRaphson;
import br.ufmg.dees.insane.solution.step.StandardNewtonRaphson;
import br.ufmg.dees.insane.solution.step.Step;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.DomainAreaLoad;
import br.ufmg.dees.insane.util.loads.DomainLineLoad;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.DomainPontualLoad;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class to combine the numerical core classes resulting in a plane static phically
 * non-linear analysis by isotropic damage.
 * @author Samuel Penna & Roque Pitangueira & Carlos Belem & Debora Cordeiro.
 * @since 22/07/2009
 */
public class PlaneStaticPhysicallyNonLinearAnalysis extends Combinable implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap;
	
	/* The keys of the applicable constitutive models */
	
	private static final String FIXED_SMEARED_CRACKING = "Smeared Cracking - Fixed smeared crack";
	private static final String ROTATING_SMEARED_CRACKING = "Smeared Cracking - Rotating smeared crack";
	private static final String SLFICM_MAZARS = "Isotropic Damage - SLFICM_Mazars";
	private static final String SLFICM_SI_DAMAGE_DEVREE = "Isotropic Damage - SLFICM_SIDamage_DeVree";
	private static final String SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE = "Isotropic Damage - SLFICM_SIDamage_LemaitreChaboche";
	private static final String SLFICM_MAZARS_LEMAITRE = "Isotropic Damage - SLFICM_MazarsLemaitre";
	private static final String SLFICM_SIMO_JU = "Isotropic Damage - SLFICM_SimoJu";
	private static final String SLFICM_IFI_DAMAGE = "Isotropic Damage - SLFICM_IFIDamage";
	private static final String SLFICM_JU = "Isotropic Damage - SLFICM_Ju";
	private static final String SLFICM_SI_DAMAGE_MAZARS = "Isotropic Damage - SLFICM_SIDamage_Mazars";
	private static final String SLFEPCM_VON_MISES = "ELastoplastic Model - SLFECMVonMises";
	private static final String SLFEPCM_VON_MISES_MIX_HARDENING = "ELastoplastic Model - SLFECMVMisesMixHardening";
	private static final String SLFEPCM_DRUCKER_PRAGER = "ELastoplastic Model - SLFECMDruckerPrager";

	/**
	 * Constructor default.
	 */
	public PlaneStaticPhysicallyNonLinearAnalysis() {
		
	}
	
	/**
	 * Constructs a Plane Static Physically Non-Linear Analysis By Isotropic Damage and assigns the chosen analysis model.
	 * @param analysisModelLabel the label of the chosen analysis model
	 */
	public PlaneStaticPhysicallyNonLinearAnalysis(String analysisModelLabel) {
		this.setAnalysisModel(analysisModelLabel);
		
		this.setConstitutiveModel(null);
		this.setDegenerationsDataStructureMap(new HashMap<String, HalfEdgeDataStructure>());
		super.setMaterialsMap(new HashMap<String, Material>());
		super.setDegenerationsMap(new HashMap<String, Degeneration>());
		
		//Setting the defaut Degeneration
		this.addDegeneration("PrescribedDegeneration", "PrescribedDegeneration", this.getValidDegenerationMap("PrescribedDegeneration"));	
		
		//setting problemDriver
		super.setProblemDriver(new PhysicallyNonLinear());
		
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
		return "Plane Static Physically Non-Linear Analysis";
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
	public String[] getConstitutiveModelTypes() {
		String[] types = new String[13];
		types[0] = PlaneStaticPhysicallyNonLinearAnalysis.FIXED_SMEARED_CRACKING;
		types[1] = PlaneStaticPhysicallyNonLinearAnalysis.ROTATING_SMEARED_CRACKING;
		types[2] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_MAZARS;
		types[3] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_DEVREE;
		types[4] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE;
		types[5] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_MAZARS_LEMAITRE;
		types[6] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SIMO_JU;
		types[7] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_IFI_DAMAGE;
		types[8] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_JU;
		types[9] = PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_MAZARS;
		types[10] = PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_VON_MISES;
		types[11] = PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_VON_MISES_MIX_HARDENING;
		types[12] = PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_DRUCKER_PRAGER;
		return types;
	}
	
	/**
	 * @return the valid iterative strategy list.
	 */
	protected ArrayList<IterativeStrategy> getValidIterativeStrategyFromINSANE() {
		ArrayList<IterativeStrategy> iteStratList = new ArrayList<IterativeStrategy>();
		iteStratList.add(new LoadControl());
		iteStratList.add(new DisplacementControl());
		iteStratList.add(new GeneralizedDisplacementControl());
		iteStratList.add(new CilindricalArcLengthControl());
		iteStratList.add(new UpdateOrthogonalArcLengthControl());
		iteStratList.add(new InitialOrthogonalArcLengthControl());
		iteStratList.add(new OrthogonalResidueControl());
		iteStratList.add(new WorkControl());
		return iteStratList;
	}

	/**
	 * @return the valid steps list.
	 */
	public String[] getValidStepsFromINSANE() {
		String[] keys = new String[2];
		keys[0] = "StandardNewtonRaphson";
		keys[1] = "ModifiedNewtonRaphson";
		return keys;
	}
	
	/**(non-Javadoc).
	 * @see br.ufmg.dees.insane.parser.combinations.Combinable#getStep(java.lang.String)
	 * @param key string
	 * @return step
	 */
	protected Step getStep(String key) {
		if (key.equals("StandardNewtonRaphson")) {
			return new StandardNewtonRaphson();
		}
		if (key.equals("ModifiedNewtonRaphson")) {
			return new ModifiedNewtonRaphson();
		}
		return null;
	}

	/**
	 * @return the solution values.
	 */
	public String[] getSolutionValues() {
		StaticEquilibriumPath sol = new StaticEquilibriumPath();
		return sol.getKeys();
	}

	/**
	 * @return the analysis type list.
	 */
	public Solution getSolution() {
		IterativeStrategy[] is = new IterativeStrategy[1];
		is[0] = this.getIterativeStrategy((String) this.getSolutionMap().get(StaticEquilibriumPath.ITERATIVE_STRATEGY));

		this.getSolutionMap().put(LoadControl.LOAD_FACTOR, Double.parseDouble((String) (this.getSolutionMap().get(LoadControl.LOAD_FACTOR))));

		if (is[0] instanceof DisplacementControl) {
			this.getSolutionMap().put(DisplacementControl.DIRECTION_CONTROL, Integer.parseInt((String) (this.getSolutionMap().get(DisplacementControl.DIRECTION_CONTROL))));
		}

		is[0].setIterativeStrategy(this.getSolutionMap());

		this.getSolutionMap().put(StaticEquilibriumPath.ITERATIVE_STRATEGY, is);

		Step step = this.getStep((String) this.getSolutionMap().get("STEP"));
		step.setSolverAdapter(new FEMSolverAdapter());
		this.getSolutionMap().put(StaticEquilibriumPath.STEP, step);

		this.getSolutionMap().put(StaticEquilibriumPath.NUM_MAX_ITERATIONS, Integer.parseInt((String) (this.getSolutionMap().get(StaticEquilibriumPath.NUM_MAX_ITERATIONS))));
		this.getSolutionMap().put(StaticEquilibriumPath.NUM_MAX_STEPS, Integer.parseInt((String) (this.getSolutionMap().get(StaticEquilibriumPath.NUM_MAX_STEPS))));
		this.getSolutionMap().put(StaticEquilibriumPath.CONVERGENCE_TYPE, Byte.parseByte((String) (this.getSolutionMap().get(StaticEquilibriumPath.CONVERGENCE_TYPE))));
		this.getSolutionMap().put(StaticEquilibriumPath.TOLERANCE, Double.parseDouble((String) (this.getSolutionMap().get(StaticEquilibriumPath.TOLERANCE))));

		StaticEquilibriumPath sep = new StaticEquilibriumPath();
		sep.setStaticEquilibriumPath(this.getSolutionMap());
		return sep;
	}

	/**
	 * @return the analysis type list.
	 */
	public String getSolutionName() {
		return "StaticEquilibriumPath";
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
			if (degenerationList.get(i) instanceof UnifiedMicroplaneDegeneration) {
				m.add("UnifiedMicroplaneDegeneration");
			} else if (degenerationList.get(i) instanceof MicroplaneDegenerationLeukartVree) {
				m.add("MicroplaneDegLeukartVree");
			} else if (degenerationList.get(i) instanceof MicroplaneDegenerationLeukartSimo) {
				m.add("MicroplaneDegLeukartSimo");
			} else if (degenerationList.get(i) instanceof MicroplaneDegenerationOzbolt) {
				m.add("MicroplaneDegOzbolt");				
			} else if (degenerationList.get(i) instanceof PrescribedDegeneration) {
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
		if (deg instanceof PrescribedDegeneration) {
			map.putAll(deg.getDegenerationValues(this.getAnalysisModel()));				
		} else {
			map.putAll(deg.getDegenerationValues());				
		}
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
		ArrayList<String> keysDegenerations = new ArrayList<String>();
		keysDegenerations.addAll(this.getDegenerationsMap().keySet());
		ArrayList<String> usedMat = new ArrayList<String>();
		for (int i = 0; i < keysDegenerations.size(); i++) {
			Degeneration deg = this.getDegenerationsMap().get(keysDegenerations.get(i));
			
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
	 * Builder of the finite element model. 
	 * @param dataStructure the data structure
	 * @return femModel 
	 */
	public FemModel buildFemModel(HalfEdgeDataStructure dataStructure) {
		String text = null;		
		
		if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.FIXED_SMEARED_CRACKING)) {
			text = "MLFOCM_SCM_FD";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.ROTATING_SMEARED_CRACKING)) {
			text = "MLFOCM_SCM_RD";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_MAZARS)) {
			text = "SLFICM_Mazars";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_DEVREE)) {
			text = "SLFICM_SIDamage_DeVree";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE)) {
			text = "SLFICM_SIDamage_LemaitreChaboche";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_MAZARS_LEMAITRE)) {
			text = "SLFICM_MazarsLemaitre";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SIMO_JU)) {
			text = "SLFICM_SimoJu";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_IFI_DAMAGE)) {
			text = "SLFICM_IFIDamage";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_JU)) {
			text = "SLFICM_Ju";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_MAZARS)) {
			text = "SLFICM_SIDamage_Mazars";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_VON_MISES)) {
			text = "SLFOCM_Plasticity_VonMises";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_VON_MISES_MIX_HARDENING)) {
			text = "SLFEPCM_Mix_Hardening_VonMises";
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_DRUCKER_PRAGER)) {
			text = "SLFEPCM_DruckerPrager";
		}
		
		
		this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
		
		ArrayList<String> dOFLabels = super.getAnalysisModelDOFLabels().getPointValue();
		
		FemModel model = new FemModel();
		
		// the FEM Model label
		model.setLabel(dataStructure.getId());
		
		// the analysis model
		model.setGlobalAnalysisModel(this.getAnalysisModel());
		model.add(this.getAnalysisModel());
		
		// the problem driver
		model.setProblemDriver(this.getProblemDriver());
		
		// the materials
		
		// the degeneration
		
		// the constitutive models
		
		// the shapes
		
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
			
			DoublePointValues mass = new DoublePointValues();
			mass.setPoint(vertex.getCoords());
			
			DoublePointValues springs = new DoublePointValues();
			springs.setPoint(vertex.getCoords());
			
			for (int j = 0; j < dOFLabels.size(); j++) {
				try {
					restraints.addPointValue((Boolean) vertex.getValue("RESTRAINTS-" + dOFLabels.get(j)));
				} catch (NullPointerException e) {
					restraints.addPointValue(false);
				}
				
				try {
					preDisplacements.addPointValue((Double) vertex.getValue("PREDISPLACEMENT-" + dOFLabels.get(j)));
				} catch (NullPointerException e) {
					preDisplacements.addPointValue(0.0);
				}
				
				try {
					mass.addPointValue((Double) vertex.getValue("MASS-" + dOFLabels.get(j)));
				} catch (NullPointerException e) {
					mass.addPointValue(0.0);
				}
				
				try {
					springs.addPointValue((Double) vertex.getValue("SPRING-" + dOFLabels.get(j)));
				} catch (NullPointerException e) {
					springs.addPointValue(0.0);
				}
			}
			
			node.setNodeValues(Node.RESTRAINTS, restraints);
			node.setNodeValues(Node.PRE_STATE_VARIABLE, preDisplacements);
			node.setNodeValues(Node.COEFFICIENTS_C, springs);
			node.setNodeValues(Node.COEFFICIENTS_A, mass);
			
			/*****************************************/
			node.setAngle(0.0);
			/*****************************************/
			
			model.add(node);
		}
	
		// creating the elements
		for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
			Face face = dataStructure.getFacesList().get(i);
			ParametricElement element = null;

			if (dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size() == 3) {
				element = new Triangular();
			} else {
				element = new Quadrilateral();
			}			
			
			element.setLabel(face.getId());
			element.setAnalysisModel(super.getAnalysisModel());
			element.setProblemDriver(super.getProblemDriver());
			/*****************************************/
			if (element instanceof Triangular) {
				element.setShape(new T3());				
			} else {
				element.setShape(new Q4());
			}
			/*****************************************/
			element.setConstitutiveModel(super.getConstitutiveModel());
			element.addDegeneration((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));
			
			/*****************************************/
			if (!model.getDegenerationsList().contains((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")))) {
				model.add((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")));				
			}
			
			if (!model.getMaterialsList().contains(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial())) {
				model.add(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial());
			}
			
			if (!model.getConstitutiveModelsList().contains(super.getConstitutiveModel())) {
				model.add(super.getConstitutiveModel());
			}
			/*****************************************/
			
			ArrayList<ElementNode> list = new ArrayList<ElementNode>();
			
			for (int j = 0; j < dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size(); j++) {
				HalfEdge halfEdge = dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().get(j);
			
				ElementNode elementNode = new ElementNode();
				elementNode.setNode(model.getNode(halfEdge.getVertex().getId()));
				
				DoublePointValues preDisplacements = new DoublePointValues();
				preDisplacements.setPoint(halfEdge.getVertex().getCoords());
				
				for (int k = 0; k < dOFLabels.size(); k++) {
					
					try {
						preDisplacements.addPointValue((Double) halfEdge.getVertex().getValue("PREDISPLACEMENT-" + dOFLabels.get(k)));
					} catch (NullPointerException e) {
						preDisplacements.addPointValue(0.0);
					}
				}
				
				elementNode.setNodeValues(ElementNode.ELEMENT_PRE_STATE_VARIABLE, preDisplacements);

				/*****************************************/
				elementNode.setAngle(0.0);
				/*****************************************/			

				list.add(elementNode);
				
			}
		
			element.setIncidence(list);
			model.add(element);
		}
		
		// setting the Loadings list
		for (int i = 0; i < this.getLoadings().size(); i++) {
			Loading loading = this.getLoadings().get(i);
			FEMLoading newLoading = new FEMLoading();
					
			newLoading.setLabel(loading.getId());
					
			// the nodal loads
			ArrayList<String> keysNodal = new ArrayList<String>();
			keysNodal.addAll(loading.getNodalLoads().keySet());
			HashMap<Node, PointValues> mapNodal = new HashMap<Node, PointValues>();
			for (int j = 0; j < loading.getNodalLoads().keySet().size(); j++) {
				mapNodal.put(model.getNode(keysNodal.get(j)), loading.getNodalLoads().get(keysNodal.get(j)));
			}
			newLoading.setNodalValues(mapNodal);
			
			// the point loads and line loads on the edges of the element and the area loads on the face of the element
			ArrayList<String> keysPLoad = new ArrayList<String>();
			keysPLoad.addAll(loading.getElementLoads().keySet());
			HashMap<Element, ArrayList<PointLoad>> mapPLoad = new HashMap<Element, ArrayList<PointLoad>>();
			HashMap<Element, ArrayList<ElementLoad>> mapLLoad = new HashMap<Element, ArrayList<ElementLoad>>();
			HashMap<Element, ArrayList<ElementLoad>> mapALoad = new HashMap<Element, ArrayList<ElementLoad>>();
		
			for (int j = 0; j < keysPLoad.size(); j++) {
				
				if (!(keysPLoad.get(j).startsWith("E"))) {
					
					Edge edge = null;
					
					for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
						if (keysPLoad.get(j).equals(dataStructure.getEdgesList().get(k).getId())) {
							edge = dataStructure.getEdgesList().get(k);
						}
					}
					
					double[][] m = { { edge.getVStart().getCoords().getX(), edge.getVStart().getCoords().getY(), edge.getVStart().getCoords().getZ() }, { edge.getVEnd().getCoords().getX(), edge.getVEnd().getCoords().getY(), edge.getVEnd().getCoords().getZ() } };
					IMatrix matrix = new IMatrix(m);
					IMatrix rot = this.getEdgeRotationMatrix(matrix);
					IMatrix rotation = new IMatrix(rot.getMatrix());
					rotation.transpose();			
							
					ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));
					
					ArrayList<PointLoad> pointLoads = new ArrayList<PointLoad>();
					ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();
					
					for (int k = 0; k < domainLoads.size(); k++) {
						if (domainLoads.get(k) instanceof DomainPontualLoad) {					
							IPoint3d p = domainLoads.get(k).getList().get(0).getCoord();
							IVector pVector = p.toVector();
							IVector temp = new IVector(pVector.getSize());
							temp.mul(rotation, pVector);						
			
							PointLoad pl = new PointLoad();
							pl.setCoord(edge.getVStart().getCoords().getX() + temp.getElement(0), edge.getVStart().getCoords().getY() + temp.getElement(1), edge.getVStart().getCoords().getZ() + temp.getElement(2));
							pl.setLoad(domainLoads.get(k).getList().get(0).getLoads());
							
							pointLoads.add(pl);
						} else if (domainLoads.get(k) instanceof DomainLineLoad) {
							IPoint3d p1 = domainLoads.get(k).getList().get(0).getCoord();
							IVector p1Vector = p1.toVector();
							IVector temp1 = new IVector(p1Vector.getSize());
							temp1.mul(rotation, p1Vector);						
							
							IPoint3d p2 = domainLoads.get(k).getList().get(1).getCoord();
							IVector p2Vector = p2.toVector();
							IVector temp2 = new IVector(p2Vector.getSize());
							temp2.mul(rotation, p2Vector);							
												
							ElementLoad el = new ElementLineLoad();
							
							PointLoad pl1 = new PointLoad();
							pl1.setCoord(edge.getVStart().getCoords().getX() + temp1.getElement(0), edge.getVStart().getCoords().getY() + temp1.getElement(1), edge.getVStart().getCoords().getZ() + temp1.getElement(2));
							pl1.setLoad(domainLoads.get(k).getList().get(0).getLoads());
							
							PointLoad pl2 = new PointLoad();
							pl2.setCoord(edge.getVStart().getCoords().getX() + temp2.getElement(0), edge.getVStart().getCoords().getY() + temp2.getElement(1), edge.getVStart().getCoords().getZ() + temp2.getElement(2));
							pl2.setLoad(domainLoads.get(k).getList().get(1).getLoads());
							
							((ElementLineLoad) el).add(pl1);
							((ElementLineLoad) el).add(pl2);
							((ElementLineLoad) el).initShape();
							
							elementLoads.add(el);						
						}
					}
										
					String key = "";
					boolean found = false;
					
					for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
						for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().size(); l++) {
							if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getEdge().getId().equals(keysPLoad.get(j))) {
								key = dataStructure.getFacesList().get(k).getId();
								found = true;
								break;
							}
						}
						if (found) {
							break;
						}
					}
					
					if (!found) {
						key = keysPLoad.get(j);
					}			
					
					if (!mapPLoad.containsKey(model.getElement(key))) {
						mapPLoad.put(model.getElement(key), pointLoads);				
					} else {
						for (int k = 0; k < pointLoads.size(); k++) {
							mapPLoad.get(model.getElement(key)).add(pointLoads.get(k));
						}
					}
					if (!mapLLoad.containsKey(model.getElement(key))) {
						mapLLoad.put(model.getElement(key), elementLoads);					
					} else {
						for (int k = 0; k < elementLoads.size(); k++) {
							mapLLoad.get(model.getElement(key)).add(elementLoads.get(k));
						}					
					}					
				} else {
					ArrayList<DomainLoad> domainLoads = loading.getElementLoads().get(keysPLoad.get(j));

					ArrayList<ElementLoad> elementLoads = new ArrayList<ElementLoad>();
					
					for (int k = 0; k < domainLoads.size(); k++) {
						if (domainLoads.get(k) instanceof DomainAreaLoad) {
							ElementLoad el = new ElementAreaLoad();						
							
							for (int m = 0; m < domainLoads.get(k).getList().size(); m++) {
								PointLoad pli = new PointLoad();
								pli.setCoord(domainLoads.get(k).getList().get(m).getCoord());
								pli.setLoad(domainLoads.get(k).getList().get(m).getLoads());							
								((ElementAreaLoad) el).add(pli);
							}
							
							((ElementAreaLoad) el).initShape();						
							
							elementLoads.add(el);
						} 
					}
					mapALoad.put(model.getElement(keysPLoad.get(j)), elementLoads);					
				}

			}
			
			newLoading.setElmPointLoads(mapPLoad);
			newLoading.setElmLineLoads(mapLLoad);
			newLoading.setElmAreaLoads(mapALoad);	
			
			// adding the Initial Equivalent Nodal Forces
			ArrayList<String> keysIniEq = new ArrayList<String>();
			keysIniEq.addAll(loading.getInitialEquivalentNodalLoads().keySet());
			ArrayList<InitialEquivalentNodalLoad> arrayIniEq = new ArrayList<InitialEquivalentNodalLoad>();
			
			for (int j = 0; j < loading.getInitialEquivalentNodalLoads().keySet().size(); j++) {

				if (keysIniEq.get(j).split("-")[1].trim().equals("I")) {
					
					InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();

					String key = "";
					boolean found = false;
					
					for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
						for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().size(); l++) {
							if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getEdge().getId().equals(keysIniEq.get(j).split("-")[0].trim())) {
								key = dataStructure.getFacesList().get(k).getId();
								found = true;
								break;
							}
						}
						if (found) {
							break;
						}
					}
					
					if (!found) {
						key = keysIniEq.get(j).split("-")[0].trim();
					}
					
					Edge edge = null;
					
					for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
						if (keysIniEq.get(j).split("-")[0].trim().equals(dataStructure.getEdgesList().get(k).getId())) {
							edge = dataStructure.getEdgesList().get(k);
						}
					}				
							
					iniEqLoad.setElement(model.getElement(key));
					iniEqLoad.setNodeLabel(edge.getVStart().getId());
					iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));

					arrayIniEq.add(iniEqLoad);
					
				} else if (keysIniEq.get(j).split("-")[1].trim().equals("F")) {
					
					InitialEquivalentNodalLoad iniEqLoad = new InitialEquivalentNodalLoad();
					
					String key = "";
					boolean found = false;
					
					for (int k = 0; k < dataStructure.getFacesList().size(); k++) {
						for (int l = 0; l < dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().size(); l++) {
							if (dataStructure.getFacesList().get(k).getLoopList().get(0).getHalfEdgeList().get(l).getEdge().getId().equals(keysIniEq.get(j).split("-")[0].trim())) {
								key = dataStructure.getFacesList().get(k).getId();
								found = true;
								break;
							}
						}
						if (found) {
							break;
						}
					}
					
					if (!found) {
						key = keysIniEq.get(j).split("-")[0].trim();
					}
					
					Edge edge = null;
					
					for (int k = 0; k < dataStructure.getEdgesList().size(); k++) {
						if (keysIniEq.get(j).split("-")[0].trim().equals(dataStructure.getEdgesList().get(k).getId())) {
							edge = dataStructure.getEdgesList().get(k);
						}
					}					
					
					iniEqLoad.setElement(model.getElement(key));
					iniEqLoad.setNodeLabel(edge.getVEnd().getId());
					iniEqLoad.setLoad(loading.getInitialEquivalentNodalLoads().get(keysIniEq.get(j)));
					
					arrayIniEq.add(iniEqLoad);
					
				}
			}
			newLoading.setIniEqNodalLoad(arrayIniEq);
			
			
			// adding the temperature loads
			ArrayList<String> keysTemp = new ArrayList<String>();
			keysTemp.addAll(loading.getTemperature().keySet());
			
			for (int j = 0; j < loading.getTemperature().keySet().size(); j++) {
									
					DoublePointValues tempLoad = new DoublePointValues(loading.getTemperature().get(keysTemp.get(j)));
										
					newLoading.setElmThermalLoad(model.getElement(keysTemp.get(j)), tempLoad);
							
			}
					
			model.add(newLoading);
		}
		
			
		// setting the LoadCombinations list
		for (int i = 0; i < this.getLoadCombinations().size(); i++) {
			LoadCombination loadComb = this.getLoadCombinations().get(i);
			LoadCombination newLoadComb = new LoadCombination();
			
			newLoadComb.setLabel(loadComb.getLabel());
			
			for (int j = 0; j < loadComb.getLoadCasesList().size(); j++) {
				LoadCase loadCase = loadComb.getLoadCasesList().get(j);
				LoadCase newLoadCase = new LoadCase();
				
				newLoadCase.setLabel(loadCase.getLoading().getId());
				newLoadCase.setIsIncremental(loadCase.isIncremental());
				newLoadCase.setScalarFunction(loadCase.getScalarFunction());
				
				model.add(loadCase.getScalarFunction());
				
				newLoadComb.add(newLoadCase);
			}
				
			model.add(newLoadComb);
		}
		
		return model;
	}
	
	/**
	 * Verifies if everything is ok with the model information. 
	 * a) Element without section
	 * b) Section without material
	 * c) Section with null thickness
	 * d) No load combinations 
	 * e) Load combination without load cases
	 * f) There is an element that is not triangular or quadrilateral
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
		int h = 0;
		
		for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
			Face face = dataStructure.getFacesList().get(i);
		
			if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))) == null) {
				a++;
			} else {
				if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial() == null) {
					b++;
				} else if ((Material.requiresDamageLaw(((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial())) && (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getMaterial().getDamageLaw() == null)) {
					h++;
				}
				if ((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION")) instanceof PrescribedDegeneration) {
					if (((Degeneration) super.getDegenerationsMap().get(face.getValue("DEGENERATION"))).getDegenerationValues().get(Degeneration.THICKNESS) == 0.0) {
						c++;
					}				
				}
			}
		}
		
		if (super.getLoadCombinations().size() == 0) {
			d++;
		} else {
			for (int i = 0; i < super.getLoadCombinations().size(); i++) {
				if (super.getLoadCombinations().get(i).getLoadCasesList().size() == 0) {
					e++;
				}
			}
		}
		
		for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
			if (dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size() < 3 || dataStructure.getFacesList().get(i).getLoopList().get(0).getHalfEdgeList().size() > 4) {
				f++;
			}	
		}
		
		for (int i = 0; i < dataStructure.getEdgesList().size(); i++) {
			if (dataStructure.getEdgesList().get(i).getRightHalfEdge().getLoop() == null && dataStructure.getEdgesList().get(i).getLeftHalfEdge().getLoop() == null) {
				f++;
			}
		}
		
		if (this.getConstitutiveModelLabel() == null) {
			g++;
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
			msg += "There is a cross section with a null thickness.\n";
		} else if (c > 1) {
			msg += "There are cross sections with null thickness.\n";
		}
		
		if (d != 0) {
			msg += "There are no load combinations to analyse.\n";
		}
		
		if (e == 1) {
			msg += "There is a load combination without load cases.\n";
		} else if (e > 1) {
			msg += "There are load combinations without load cases.\n";
		}
		
		if (f == 1) {
			msg += "There is an element that is not triangular or quadrilateral.\n";
		} else if (f > 1) {
			msg += "There are elements that are not triangular or quadrilateral.\n";			
		}
		
		if (g != 0) {
			msg += "The constitutive model wasn't chosen.\n";
		}
		
		if (h == 1) {
			msg += "The inelastic law for a material is null (and it is necessary).\n";
		} else if (h > 1) {
			msg += "The inelastic law for some materials are null (and they are necessary).\n";
		}
		
		return msg;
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

	/**
	 * @param cN the matrix
	 * @return the matrix
	 */
	public IMatrix getEdgeRotationMatrix(IMatrix cN) {
		return ((Plane) this.getAnalysisModel()).getEdgeRotationMatrix(cN);
	}
	
	/** {@inheritDoc} */
	public void setConstitutiveModelLabel(String constitutiveModelLabel) {
		super.setConstitutiveModelLabel(constitutiveModelLabel);
		
		this.getMaterialsMap().clear();
		
		ArrayList<String> aux = new ArrayList<String>();
		
		aux = this.getDegenerationsKeys();
		
		for (int i = 0; i < aux.size(); i++) {
			if (this.getDegenerationsMap().get(aux.get(i)) instanceof PrescribedDegeneration) {
				((PrescribedDegeneration) this.getDegenerationsMap().get(aux.get(i))).setMaterial(null);				
			}
		}	
		
		String text = null;	
		
		if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.FIXED_SMEARED_CRACKING)) {
			text = "MLFOCM_SCM_FD";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "FMBMCarreiraIngraffea", this.getValidMaterialMap("FMBMCarreiraIngraffea"));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.ROTATING_SMEARED_CRACKING)) {
			text = "MLFOCM_SCM_RD";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "FMBMCarreiraIngraffea", this.getValidMaterialMap("FMBMCarreiraIngraffea"));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_MAZARS)) {
			text = "SLFICM_Mazars";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "MazarsDamage", this.getValidMaterialMap("MazarsDamage"));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_DEVREE)) {
			text = "SLFICM_SIDamage_DeVree";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "DeVreeMaterial", this.getValidMaterialMap("DeVreeMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_LEMAITRE_CHABOCHE)) {
			text = "SLFICM_SIDamage_LemaitreChaboche";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "LemaitreChabocheMaterial", this.getValidMaterialMap("LemaitreChabocheMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_MAZARS_LEMAITRE)) {
			text = "SLFICM_MazarsLemaitre";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "MazarsLemaitreMaterial", this.getValidMaterialMap("MazarsLemaitreMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SIMO_JU)) {
			text = "SLFICM_SimoJu";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "SimoJuMaterial", this.getValidMaterialMap("SimoJuMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_IFI_DAMAGE)) {
			text = "SLFICM_IFIDamage";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "IFIMaterial", this.getValidMaterialMap("IFIMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_JU)) {
			text = "SLFICM_Ju";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "JuMaterial", this.getValidMaterialMap("JuMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFICM_SI_DAMAGE_MAZARS)) {
			text = "SLFICM_SIDamage_Mazars";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "MazarsMaterial", this.getValidMaterialMap("MazarsMaterial"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(DamageLawContinuumPolynomial.DESCRIPTION, InelasticLaw.getParameters(DamageLawContinuumPolynomial.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
			
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_VON_MISES)) {
			text = "SLFOCM_Plasticity_VonMises";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "VonMises", this.getValidMaterialMap("VonMises"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");		
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_VON_MISES_MIX_HARDENING)) {
			text = "SLFEPCM_Mix_Hardening_VonMises";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "VonMises", this.getValidMaterialMap("VonMises"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");	
		} else if (this.getConstitutiveModelLabel().equals(PlaneStaticPhysicallyNonLinearAnalysis.SLFEPCM_DRUCKER_PRAGER)) {
			text = "SLFEPCM_DruckerPrager";
			
			this.setConstitutiveModel(ConstitutiveModel.createInstance(text, this.getAnalysisModelLabel()));
			
			//setting the defaut Material
			this.addMaterial("Material", "DruckerPrager", this.getValidMaterialMap("DruckerPrager"));
			this.getMaterialsMap().get("Material").setDamageLaw(InelasticLaw.createInstance(HardeningLawLinear.DESCRIPTION, InelasticLaw.getParameters(HardeningLawLinear.DESCRIPTION)));
			
			//setting the default Material at default Degeneration
			this.setMaterialAtDegeneration("PrescribedDegeneration", "PrescribedDegeneration", "Material");	
		}
	}
}
