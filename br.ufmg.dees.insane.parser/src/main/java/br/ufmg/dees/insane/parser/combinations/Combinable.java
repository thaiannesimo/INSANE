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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.GFemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssemblerSparce;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearElasticConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.femmodel.shape.CcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.NcsHexahedral;
import br.ufmg.dees.insane.model.femmodel.shape.NcsQuadrilateral;
import br.ufmg.dees.insane.model.femmodel.shape.NcsTetrahedral;
import br.ufmg.dees.insane.model.femmodel.shape.NcsTriangular;
import br.ufmg.dees.insane.model.femmodel.shape.NcsUnidimensional;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.solution.EquilibriumPath;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.iterativestrategy.IterativeStrategy;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.loads.DomainLoad;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.Loading;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * A class to represent a general combination between the classes of the fem
 * model, analysis model, materials and constitutive models.
 * 
 * @author Samuel Penna & Roque Pitangueira & Debora Cordeiro & Carlos Belem &
 *         Leandro Lopes
 * @since 14/07/2009
 * @version 06/06/2015
 */
public abstract class Combinable implements Serializable {

  private static final long serialVersionUID = 1L;

  private AnalysisModel analysisModel;

  private ProblemDriver problemDriver;

  private ConstitutiveModel constitutiveModel;
  private String constitutiveModelLabel;

  private Shape shape;
  private CcsUnidimensional ccsUnidimensionalShape;
  private NcsUnidimensional ncsUnidimensionalShape;
  private NcsTriangular ncsTriangularShape;
  private NcsQuadrilateral ncsQuadrilateralShape;
  private NcsTetrahedral ncsTetrahedralShape;
  private NcsHexahedral ncsHexahedralShape;

  private HashMap<String, Material> materialsMap;
  private HashMap<String, Degeneration> degenerationsMap;
  private HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap;
  private HashMap<String, EnrichmentType> enrichmentMap;
  private HashMap<String, LinkedList<Vertex>> discontinuityMap;
  private HashMap<String, Double> functionsMap;

  private HashMap<String, Object> solutionMap;

  protected ArrayList<Loading> loadings;
  private ArrayList<LoadCase> loadCases;
  private ArrayList<LoadCombination> loadCombinations;

  /**
   * Returns the analysis type list.
   * 
   * @return the analysis type list
   */
  protected abstract ArrayList<AnalysisModel> getValidAnalysisModelsFromInsane();

  /**
   * returnS the analysis type list.
   * 
   * @return the analysis type list
   */
  protected ArrayList<Shape> getValidShapesFromInsane() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @SuppressWarnings("rawtypes")
  protected ArrayList getValidSolverTypesFromInsane() {
    ArrayList<String> solverTypesId = new ArrayList<>();
    solverTypesId.add("Sparse");
    solverTypesId.add("Flame");
    solverTypesId.add("SkyLine");
    solverTypesId.add("Cholesky");
    solverTypesId.add("Crout");
    return solverTypesId;
  }

  /**
   * Returns the analysis type list.
   * 
   * @return the analysis type list
   */
  @SuppressWarnings("rawtypes")
  protected ArrayList getValidIterativeStrategyFromInsane() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the valid functions from Insane.
   * 
   * @return the valid functions from Insane
   */
  @SuppressWarnings("rawtypes")
  protected ArrayList getValidFunctionsFromInsane() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the DistributionMapKeys.
   * 
   * @return the DistributionMapKeys
   */
  public ArrayList<String> getDistributionFunctionsKeys() {
    ArrayList<String> list = new ArrayList<String>();
    list.addAll(functionsMap.keySet());
    return list;
  }

  /**
   * Returns ValidStepsFromInsane.
   * 
   * @return the ValidStepsFromInsane
   */
  public String[] getValidStepsFromInsane() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the step.
   * 
   * @param key key
   * @return the step
   */
  protected Object getStep(String key) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Solution Values.
   * 
   * @return the Solution Values
   */
  public String[] getSolutionValues() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Return the analysis type list.
   * 
   * @return the analysis type list
   */
  public Solution getSolution() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the Solution Name.
   * 
   * @return the Solution Name
   */
  public String getSolutionName() {
    throw new UnsupportedOperationException("Operation not supported");
  }

  /**
   * Returns the array list of materials.
   * 
   * @return the array list of materials
   */
  protected ArrayList<Material> getValidMaterialsFromInsane() {
    ArrayList<Material> materialList = Material.getCombinables(this.getConstitutiveModel(), this.getAnalysisModel());
    return materialList;
  }

  /**
   * Returns the array list of degenerations.
   * 
   * @return the array list of degenerations
   */
  protected abstract ArrayList<Degeneration> getValidDegenerationsFromInsane();

  /**
   * Returns a String array list with the instanciable material classes.
   * 
   * @return m the string array list
   */
  public ArrayList<String> getValidMaterialTypes() {
    ArrayList<Material> materialList = this.getValidMaterialsFromInsane();
    ArrayList<String> m = new ArrayList<String>();
    for (int i = 0; i < materialList.size(); i++) {
      m.add(materialList.get(i).getLabel());
    }
    return m;
  }

  /**
   * Returns a hash map with the necessary keys for a given instance.
   * 
   * @param s the instance name
   * @return the material values
   */
  public HashMap<String, Double> getValidMaterialMap(String s) {
    ArrayList<Material> materialList = this.getValidMaterialsFromInsane();
    Material mat = null;
    for (int i = 0; i < materialList.size(); i++) {
      if (materialList.get(i).getLabel().equals(s)) {
        mat = materialList.get(i);
        i = materialList.size();
      }
    }
    if (this instanceof FramedStaticLinearAnalysis || (this instanceof PlaneStaticAnalysis && this.getConstitutiveModel() instanceof LinearElasticConstModel)
        || this instanceof PlateStaticLinearAnalysis) {
      return mat.getMaterialValues(analysisModel);
    } else {
      return mat.getMaterialValues();
    }
  }

  /**
   * Returns the label of the materials that are being actually used.
   * 
   * @return the usedMaterialslist
   */
  public abstract ArrayList<String> getUsedMaterialsList();

  /**
   * Allows the material creation.
   * 
   * @param label the material's label.
   * @param instance the material's instance.
   * @param map the material value's map.
   */
  public void addMaterial(String label, String instance, HashMap<String, Double> map) {
    Material mat = Material.createInstance(instance);
    mat.setMaterialValues(map);
    mat.setLabel(label);
    this.getMaterialsMap().put(label, mat);
  }

  /**
   * The method removes the material of the materials map.
   * 
   * @param s the label of the material
   */
  public void removeMaterial(String s) {
    materialsMap.remove(s);
  }

  /**
   * A method that gets the valid.
   * 
   * @return the array list of materials.
   */
  public abstract ArrayList<String> getValidDegenerationTypes();

  /**
   * Allows the degeneration creation.
   * 
   * @param label the degeneration's label.
   * @param instance the degeneration's instance.
   * @param values the degeneration's values.
   */
  public abstract void addDegeneration(String label, String instance, Object values);

  /**
   * Sets the material at a prescribed degeneration.
   * 
   * @param label the degeneration label
   * @param instance the kind of degeneration
   * @param mat the material to set
   */
  public abstract void setMaterialAtDegeneration(String label, String instance, String mat);

  /**
   * Returns a hash map with the necessary values for a given instance.
   * 
   * @param s the instance name
   * @return the material values
   */
  public abstract Object getValidDegenerationMap(String s);

  /**
   * Allows the enrichment creation.
   * 
   * @param label the enrichment's label.
   * @param instance the enrichment's instance.
   */
  public void addEnrichment(String label, String instance) {
    EnrichmentType enr = EnrichmentType.createInstance(instance);
    enr.setLabel(label);
    this.enrichmentMap.put(label, enr);
  }

  /**
   * The method removes the enrichment of the enrichments map.
   * 
   * @param s the label of the enrichment
   */
  public void removeEnrichment(String s) {
    enrichmentMap.remove(s);
  }

  /**
   * Allows the discontinuity creation.
   * 
   * @param label the discontinuity's label.
   * @param instance the discontinuity's instance.
   */
  public void addDiscontinuity(String label, String instance) {
    LinkedList<Vertex> vertices = new LinkedList<Vertex>();
    Vertex firstPoint = new Vertex("FirstPoint", new IPoint3d());
    Vertex lastPoint = new Vertex("LastPoint", new IPoint3d());
    vertices.add(firstPoint);
    vertices.add(lastPoint);
    this.discontinuityMap.put(label, vertices);
  }

  /**
   * The method removes the discontinuity of the discontinuities map.
   * 
   * @param s the label of the discontinuity
   */
  public void removeDiscontinuity(String s) {
    discontinuityMap.remove(s);
  }

  /**
   * A method to get an array of the DOF labels of the analysis model.
   * 
   * @return an array of the DOF labels of the analysis model
   */
  public StringPointValues getAnalysisModelDofLabels() {
    return analysisModel.getDofLabels();
  }

  /**
   * A method to get an array of the DOF labels of the analysis model,
   * transformed to labels of forces.
   * 
   * @return an array of the DOF labels of the analysis model, transformed to
   *         labels of forces.
   */
  public String[] getDualVariableLabels() {
    String[] labels = new String[analysisModel.getDofLabels().getSize()];

    for (int i = 0; i < labels.length; i++) {
      String s = analysisModel.getDofLabels().getPointValue(i);
      labels[i] = "" + this.problemDriver.getDualVariableLabel() + "-" + s;
    }
    return labels;
  }

  /**
   * A method to get the problem driver.
   * 
   * @return the ProblemDriver
   */
  public ProblemDriver getProblemDriver() {
    return problemDriver;
  }

  /**
   * A method to set the problem driver.
   * 
   * @param problemDriver the ProblemDriver to set
   */
  public void setProblemDriver(ProblemDriver problemDriver) {
    this.problemDriver = problemDriver;
  }

  /**
   * A method to get the analysis model label.
   * 
   * @return the analysis model label
   */
  public String getAnalysisModelLabel() {
    return analysisModel.getLabel();
  }

  /**
   * A method to get the analysis model.
   * 
   * @return the AnalysisModel
   */
  public AnalysisModel getAnalysisModel() {
    return analysisModel;
  }

  /**
   * The method gets the specified Analysis Model.
   * 
   * @param s the name of the Analysis Model to get
   * @return the AnalysisModel
   */
  private AnalysisModel getAnalysisModel(String s) {
    AnalysisModel an = null;
    for (int i = 0; i < this.getAnalysisModelTypes().length; i++) {
      if (this.getAnalysisModelTypes()[i].equals(s)) {
        an = this.getValidAnalysisModelsFromInsane().get(i);
      }
    }
    return an;
  }

  /**
   * A method to set the analysis model.
   * 
   * @param s the AnalysisModel label
   */
  public void setAnalysisModel(String s) {
    this.analysisModel = this.getAnalysisModel(s);
  }

  /**
   * The method gets all the analysis model types available for the Combinable.
   * 
   * @return a list of all ananylsis model types
   */
  public String[] getAnalysisModelTypes() {
    String[] types = new String[getValidAnalysisModelsFromInsane().size()];
    for (int i = 0; i < types.length; i++) {
      types[i] = this.getValidAnalysisModelsFromInsane().get(i).getLabel();
    }
    return types;
  }

  /**
   * The method gets all types of constitutive models available for the
   * Combinable.
   * 
   * @return a list of labels of all types of constitutive models
   */
  public String[] getConstitutiveModelTypes() {
    String[] types = new String[0];
    return types;
  }

  /**
   * The method gets all types of constitutive models available for the
   * Combinable.
   * 
   * @return a list of labels of all types of constitutive models
   */
  public String[] getStaticDistributionfunctionLabel() {
    String[] functionslabels = DistributionFunction.getArrayfunctionsName();
    return functionslabels;
  }

  /**
   * The method creates an instance of a specified class.
   * 
   * @param s the label of the "instanciable" class
   * @return a "combinable" object.
   */
  public static Combinable getInstance(String s) {
    if (s.equals("Framed Static Linear Analysis")) {
      return new FramedStaticLinearAnalysis();
    } else if (s.equals("Framed Static Phisically Non-Linear Analysis")) {
      return new FramedStaticPhisicallyNonLinearAnalysis();
    } else if (s.equals("Framed Static Geometrically Non-Linear Analysis")) {
      return new FramedStaticGeometricallyNonLinearAnalysis();
    } else if (s.equals("Framed Dynamic Linear Modal Analysis")) {
      return new FramedDynamicLinearModalAnalysis();
    } else if (s.equals("Plane Static Analysis")) {
      return new PlaneStaticAnalysis();
    } else if (s.equals("Plate Static Linear Analysis")) {
      return new PlateStaticLinearAnalysis();
    } else if (s.equals("Non Local Static Analysis")) {
      return new NonLocalStaticAnalysis();
    }
    return null;
  }

  /**
   * The method creates an instance of a specified class and assigns the chosen
   * analysis model.
   * 
   * @param combinableLabel the label of the "instanciable" class
   * @param analysisModelLabel the label of the chosen analysis model
   * @return a "combinable" object.
   */
  public static Combinable getInstance(String combinableLabel, String analysisModelLabel) {
    if (combinableLabel.equals("Framed Static Linear Analysis")) {
      return new FramedStaticLinearAnalysis(analysisModelLabel);
    } else if (combinableLabel.equals("Framed Static Phisically Non-Linear Analysis")) {
      return new FramedStaticPhisicallyNonLinearAnalysis(analysisModelLabel);
    } else if (combinableLabel.equals("Framed Static Geometrically Non-Linear Analysis")) {
      return new FramedStaticGeometricallyNonLinearAnalysis(analysisModelLabel);
    } else if (combinableLabel.equals("Framed Dynamic Linear Modal Analysis")) {
      return new FramedDynamicLinearModalAnalysis(analysisModelLabel);
    } else if (combinableLabel.equals("Plane Static Analysis")) {
      return new PlaneStaticAnalysis(analysisModelLabel);
    } else if (combinableLabel.equals("Plate Static Linear Analysis")) {
      return new PlateStaticLinearAnalysis(analysisModelLabel);
    } else if (combinableLabel.equals("Non Local Static Analysis")) {
      return new NonLocalStaticAnalysis(analysisModelLabel);
    }
    return null;
  }

  /**
   * Returns an instance of a unidimensional analysis.
   * 
   * @return an instance of a unidimensional analysis
   */
  public static ArrayList<String> getInstanciables() {
    ArrayList<String> s = new ArrayList<String>();
    s.add("Framed Static Linear Analysis");
    s.add("Framed Static Phisically Non-Linear Analysis");
    s.add("Framed Static Geometrically Non-Linear Analysis");
    s.add("Framed Dynamic Linear Modal Analysis");
    s.add("Framed Dynamic Linear Time History Analysis by Modal Superposition");
    s.add("Framed Dynamic Non-Linear Analysis");
    return s;
  }

  /**
   * Returns an instance of a plane analysis.
   * 
   * @return an instance of a plane analysis
   */
  public static ArrayList<String> getInstanciablesPlane() {
    ArrayList<String> s = new ArrayList<String>();
    s.add("Plane Static Analysis");
    s.add("Plate Static Linear Analysis");
    s.add("Non Local Static Analysis");
    return s;
  }

  /**
   * Returns the materialsMap.
   * 
   * @return the materialsMap
   */
  public HashMap<String, Material> getMaterialsMap() {
    return materialsMap;
  }

  /**
   * Sets Materials Map.
   * 
   * @param materialsMap the materialsMap to set
   */
  public void setMaterialsMap(HashMap<String, Material> materialsMap) {
    this.materialsMap = materialsMap;
  }

  /**
   * Returns the materialsMapKeys.
   * 
   * @return the materialsMapKeys
   */
  public ArrayList<String> getMaterialsKeys() {
    ArrayList<String> list = new ArrayList<String>();
    list.addAll(materialsMap.keySet());

    return list;
  }

  /**
   * Returns the degenerationsMap.
   * 
   * @return the degenerationsMap
   */
  public HashMap<String, Degeneration> getDegenerationsMap() {
    return degenerationsMap;
  }

  /**
   * Sets the degenerationsMap.
   * 
   * @param degenerationsMap the degenerationsMap to set
   */
  public void setDegenerationsMap(HashMap<String, Degeneration> degenerationsMap) {
    this.degenerationsMap = degenerationsMap;
  }

  /**
   * Returns the degenerationsMapKey.
   * 
   * @return the degenerationsMapKey
   */
  public ArrayList<String> getDegenerationsKeys() {
    ArrayList<String> list = new ArrayList<String>();
    list.addAll(degenerationsMap.keySet());

    return list;
  }

  /**
   * Returns the enrichmentMap.
   * 
   * @return the enrichmentMap
   */
  public HashMap<String, EnrichmentType> getEnrichmentMap() {
    return enrichmentMap;
  }

  /**
   * Sets the enrichmentMap.
   * 
   * @param enrichmentMap the enrichmentMap to set
   */
  public void setEnrichmentMap(HashMap<String, EnrichmentType> enrichmentMap) {
    this.enrichmentMap = enrichmentMap;
  }

  /**
   * Returns the EnrichmentMapKey.
   * 
   * @return the EnrichmentMapKey
   */
  public ArrayList<String> getEnrichmentsKeys() {
    ArrayList<String> list = new ArrayList<String>();
    list.addAll(enrichmentMap.keySet());

    return list;
  }

  /**
   * Returns the discontinuityMap.
   * 
   * @return the discontinuityMap
   */
  public HashMap<String, LinkedList<Vertex>> getDiscontinuityMap() {
    return discontinuityMap;
  }

  /**
   * Sets the discontinuityMap.
   * 
   * @param discontinuityMap the discontinuityMap to set
   */
  public void setDiscontinuityMap(HashMap<String, LinkedList<Vertex>> discontinuityMap) {
    this.discontinuityMap = discontinuityMap;
  }

  /**
   * Returns the DiscontinuityMapKey.
   * 
   * @return the DiscontinuityMapKey
   */
  public ArrayList<String> getDiscontinuitiesKeys() {
    ArrayList<String> list = new ArrayList<String>();
    try {
      list.addAll(discontinuityMap.keySet());
    } catch (NullPointerException e) {
      // does nothing
    }
    return list;
  }

  /**
   * Returns the label of the given material.
   * 
   * @param obj the object
   * @return the usedMaterialslist
   */
  public String getMaterialKey(Material obj) {
    ArrayList<String> aux = new ArrayList<String>();
    aux.addAll(this.getMaterialsMap().keySet());
    String key = null;
    for (int i = 0; i < aux.size(); i++) {
      if (this.getMaterialsMap().get(aux.get(i)).equals(obj)) {
        key = aux.get(i);
      }
    }
    return key;

  }

  /**
   * Returns a Hash Map with the existing materials values.
   * 
   * @param key the material's name
   * @return the map with the materials values
   */
  public HashMap<String, Double> getMaterialValues(String key) {
    return materialsMap.get(key).getMaterialValues();
  }

  /**
   * Returns the material of a degeneration.
   * 
   * @param deg the degeneration name
   * @return the material name
   */
  public abstract String getMaterialOfDegeneration(String deg);

  /**
   * Returns a double with the existing degeneration values.
   * 
   * @param key the degeneration name
   * @return the map with the degeneration values
   */
  public abstract HashMap<String, Double> getDegenerationValues(String key);

  /**
   * Sets a value of a degeneration.
   * 
   * @param label the degeneration type
   * @param key the degeneration name
   * @param value the value
   */
  public abstract void setDegenerationValues(String label, String key, double value);

  /**
   * Sets the material values.
   * 
   * @param label the degeneration type
   * @param key the degeneration name
   * @param value the value
   */
  public abstract void setMaterialValues(String label, String key, double value);

  /**
   * Adds a nodal load.
   * 
   * @param loadingId the loading id
   * @param nodeId the node name
   * @param pointValues the values
   */
  public void addNodalLoad(String loadingId, String nodeId, DoublePointValues pointValues) {
    Loading loading = this.getLoading(loadingId);
    loading.getNodalLoads().put(nodeId, pointValues);
  }

  /**
   * This method adds a element load.
   * 
   * @param loadingId the loading id
   * @param elementId the element name
   * @param domainLoads the array of loads
   */
  public void addElementLoad(String loadingId, String elementId, ArrayList<DomainLoad> domainLoads) {
    Loading loading = this.getLoading(loadingId);
    if (loading.getElementLoads().get(elementId) == null) {
      loading.getElementLoads().put(elementId, domainLoads);
    } else {
      loading.getElementLoads().get(elementId).addAll(domainLoads);
    }

  }

  /**
   * This method adds a load combination.
   * 
   * @param combinationId the combination id
   * @param loadCaseIds the load cases names
   */
  public void addLoadCombination(String combinationId, String[] loadCaseIds) {

    LoadCombination loadCombination = new LoadCombination();
    loadCombination.setLabel(combinationId);

    for (int i = 0; i < loadCaseIds.length; i++) {
      loadCombination.add(this.getLoadCase(loadCaseIds[i]));
    }

    this.getLoadCombinations().add(loadCombination);
  }

  /**
   * Returns the loadings.
   * 
   * @return the loadings
   */
  public ArrayList<Loading> getLoadings() {
    return loadings;
  }

  /**
   * Returns the loadings labels.
   * 
   * @return the loadings labels
   */
  public ArrayList<String> getLoadingsLabels() {
    ArrayList<String> loadingsLabel = new ArrayList<String>();
    for (int i = 0; i < this.getLoadings().size(); i++) {
      loadingsLabel.add(this.getLoadings().get(i).getId());
    }
    return loadingsLabel;
  }

  /**
   * Returns the combinations labels.
   * 
   * @return the combinations labels
   */
  public ArrayList<String> getLoadCombinationsLabels() {
    ArrayList<String> combinationsLabel = new ArrayList<String>();
    for (int i = 0; i < this.getLoadCombinations().size(); i++) {
      combinationsLabel.add(this.getLoadCombinations().get(i).getLabel());
    }
    return combinationsLabel;
  }

  /**
   * Returns the load cases labels.
   * 
   * @return the load cases labels
   */
  public ArrayList<String> getLoadCasesLabels() {
    ArrayList<String> loadCasesLabel = new ArrayList<String>();
    for (int i = 0; i < this.getLoadCases().size(); i++) {
      loadCasesLabel.add(this.getLoadCases().get(i).getLabel());
    }
    return loadCasesLabel;
  }

  /**
   * Returns the loading.
   * 
   * @param id the id to search
   * @return the loading
   */
  public Loading getLoading(String id) {
    Loading load = null;
    for (int i = 0; i < this.loadings.size(); i++) {
      String label = this.loadings.get(i).getId();
      if (label.equals(id)) {
        load = this.loadings.get(i);
      }
    }
    return load;
  }

  /**
   * Returns the load case.
   * 
   * @param id the id to search
   * @return the load case
   */
  public LoadCase getLoadCase(String id) {
    LoadCase lc;
    ListIterator<LoadCase> lcs = loadCases.listIterator();
    while (lcs.hasNext()) {
      lc = lcs.next();
      if (lc.getLabel().equals(id)) {
        return (lc);
      }
    }
    return null;
  }

  /**
   * Returns the load combination.
   * 
   * @param id the id to search
   * @return the load combination
   */
  public LoadCombination getLoadCombination(String id) {
    LoadCombination load = null;
    for (int i = 0; i < this.loadCombinations.size(); i++) {
      String label = this.loadCombinations.get(i).getLabel();
      if (label.equals(id)) {
        load = this.loadCombinations.get(i);
      }
    }
    return load;
  }

  /**
   * Sets Loadings.
   * 
   * @param loadings the loadings to set
   */
  public void setLoadings(ArrayList<Loading> loadings) {
    this.loadings = loadings;
  }

  /**
   * Returns the loadCases.
   * 
   * @return the loadCases
   */
  public ArrayList<LoadCase> getLoadCases() {
    return loadCases;
  }

  /**
   * Sets the loadCases.
   * 
   * @param loadCases the loadCases to set
   */
  public void setLoadCases(ArrayList<LoadCase> loadCases) {
    this.loadCases = loadCases;
  }

  /**
   * Returns the loadCombinations.
   * 
   * @return the loadCombinations
   */
  public ArrayList<LoadCombination> getLoadCombinations() {
    return loadCombinations;
  }

  /**
   * Sets the loadCombinations.
   * 
   * @param loadCombinations the loadCombinations to set
   */
  public void setLoadCombinations(ArrayList<LoadCombination> loadCombinations) {
    this.loadCombinations = loadCombinations;
  }

  /**
   * Returns the rotation matrix.
   * 
   * @param cN the matrix
   * @return the rotation matrix
   */
  public IMatrix getRotationMatrix(IMatrix cN) {
    return this.getAnalysisModel().getRotationMatrix(null, cN);
  }

  /**
   * Returns the double angles.
   * 
   * @param cN the matrix
   * @return the double angles
   */
  public double[] getRotationAngles(IMatrix cN) {
    return this.getAnalysisModel().getSpaceAngles(null, cN);
  }

  /**
   * Builds the FEM model.
   * 
   * @param dataStructure the data structure
   * @return the FemModel
   */
  public abstract FemModel buildFemModel(HalfEdgeDataStructure dataStructure);

  /**
   * Verifies the consistency of the model.
   * 
   * @param dataStructure the data structure
   * @return the message
   */
  public abstract String verifyDataConsistency(HalfEdgeDataStructure dataStructure);

  /**
   * Returns the constitutive model.
   * 
   * @return constitutive model
   */
  public ConstitutiveModel getConstitutiveModel() {
    return constitutiveModel;
  }

  /**
   * Sets the constitutive model.
   * 
   * @param constitutiveModel constitutive model
   */
  public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }

  /**
   * Returns the shape.
   * 
   * @return the shape
   */
  public Shape getShape() {
    return shape;
  }

  /**
   * Returns the ccsUnidimensionalShape.
   * 
   * @return the ccsUnidimensionalShape
   */
  public CcsUnidimensional getCcsUnidimensionalShape() {
    return ccsUnidimensionalShape;
  }

  /**
   * Returns the ncsUnidimensionalShape.
   * 
   * @return the ncsUnidimensionalShape
   */
  public NcsUnidimensional getNcsUnidimensionalShape() {
    return ncsUnidimensionalShape;
  }

  /**
   * Returns the ncsTriangularShape.
   * 
   * @return the ncsTriangularShape
   */
  public NcsTriangular getNcsTriangularShape() {
    return ncsTriangularShape;
  }

  /**
   * Returns the ncsQuadrilateralShape.
   * 
   * @return the ncsQuadrilateralShape
   */
  public NcsQuadrilateral getNcsQuadrilateralShape() {
    return ncsQuadrilateralShape;
  }

  /**
   * Returns the ncsTetrahedralShape.
   * 
   * @return the ncsTetrahedralShape
   */
  public NcsTetrahedral getNcsTetrahedralShape() {
    return ncsTetrahedralShape;
  }

  /**
   * Returns the ncsHexahedralShape.
   * 
   * @return the ncsHexahedralShape
   */
  public NcsHexahedral getNcsHexahedralShape() {
    return ncsHexahedralShape;
  }

  /**
   * Sets shape.
   * 
   * @param shape the shape to set
   */
  public void setShape(Shape shape) {
    this.shape = shape;
  }

  /**
   * Sets shape list.
   * 
   * @param shapesList the list of shapes to set
   */
  public void setShapeList(ArrayList<Shape> shapesList) {
    for (int i = 0; i < shapesList.size(); i++) {
      if (shapesList.get(i) instanceof CcsUnidimensional) {
        ccsUnidimensionalShape = (CcsUnidimensional) shapesList.get(i);
      } else if (shapesList.get(i) instanceof NcsUnidimensional) {
        ncsUnidimensionalShape = (NcsUnidimensional) shapesList.get(i);
      } else if (shapesList.get(i) instanceof NcsTriangular) {
        ncsTriangularShape = (NcsTriangular) shapesList.get(i);
      } else if (shapesList.get(i) instanceof NcsQuadrilateral) {
        ncsQuadrilateralShape = (NcsQuadrilateral) shapesList.get(i);
      } else if (shapesList.get(i) instanceof NcsTetrahedral) {
        ncsTetrahedralShape = (NcsTetrahedral) shapesList.get(i);
      } else if (shapesList.get(i) instanceof NcsHexahedral) {
        ncsHexahedralShape = (NcsHexahedral) shapesList.get(i);
      }
    }
  }

  /**
   * Returns the degenerationsDataStructureMap.
   * 
   * @return the degenerationsDataStructureMap
   */
  public HashMap<String, HalfEdgeDataStructure> getDegenerationsDataStructureMap() {
    return degenerationsDataStructureMap;
  }

  /**
   * Sets the degenerationsDataStructureMap.
   * 
   * @param degenerationsDataStructureMap the degenerationsDataStructureMap to
   *          set
   */
  public void setDegenerationsDataStructureMap(HashMap<String, HalfEdgeDataStructure> degenerationsDataStructureMap) {
    this.degenerationsDataStructureMap = degenerationsDataStructureMap;
  }

  /**
   * Returns a String array list with the equilibrium types possibilities.
   * 
   * @return m the string array list
   */
  public ArrayList<String> getValidEquilibriumTypes() {
    return EquilibriumPath.getValidEquilibriumTypesFromInsane();
  }

  /**
   * Returns a String array list with the specified equilibrium type.
   * 
   * @return m the string array list
   */
  public int getEquilibriumType(String label) {
    return EquilibriumPath.getEquilibriumType(label);
  }

  /**
   * Returns a String array list with the solver types possibilities.
   * 
   * @return m the string array list
   */
  public ArrayList<String> getValidSolverTypes() {
    return LinearEquationSystems.getValidSolverTypesFromInsane();
  }

  /**
   * Returns a String array list with the solver types possibilities.
   * 
   * @return m the string array list
   */
  public int getSolverType(String label) {
    return LinearEquationSystems.getSolverType(label);
  }

  /**
   * Returns a String array list with the solver types possibilities.
   * 
   * @return m the string array list
   */
  public String getSolverType(int index) {
    return LinearEquationSystems.getSolverTypeLabel(index);
  }

  /**
   * Returns a String array list with the solver types possibilities.
   * 
   * @return m the string array list
   */
  public FemAssembler initAssembler(FemModel femModel, String solverType) {
    FemAssembler femAssembler;
    if (femModel instanceof XFemModel) {
      femAssembler = new XFemAssembler();
    } else if (femModel instanceof NonLocalFemModel) {
      if (solverType.equals("Sparse")) {
        femAssembler = new NonLocalFemAssemblerSparce();
      } else if (solverType.equals("Flame")) {
        femAssembler = new NonLocalFemAssemblerSparce();
      } else if (solverType.equals("Skyline")) {
        femAssembler = new NonLocalFemAssemblerSparce();
      } else {
        femAssembler = new NonLocalFemAssembler();
      }
    } else if (femModel instanceof GFemModel) {
      if (solverType.equals("Sparse")) {
        femAssembler = new GFemAssemblerSparse();
      } else if (solverType.equals("Flame")) {
        femAssembler = new GFemAssemblerFlameMatrix();
      } else if (solverType.equals("Skyline")) {
        femAssembler = new GFemAssemblerSkyline();
      } else {
        femAssembler = new GFemAssembler();
      }

    } else if (femModel instanceof FemModel) {
      if (solverType.equals("Sparse")) {
        femAssembler = new FemAssemblerSparse();
      } else if (solverType.equals("Flame")) {
        femAssembler = new FemAssemblerFlameMatrix();
      } else if (solverType.equals("Skyline")) {
        femAssembler = new FemAssemblerSkyline();
      } else {
        femAssembler = new FemAssembler();
      }

    } else {
      femAssembler = new FemAssembler();
    }

    return femAssembler;
  }

  /**
   * Returns a Hash Map with the existing materials values.
   * 
   * @param key the material's name
   * @return the map with the materials values
   */
  @SuppressWarnings("unchecked")
  public String[] getIterativeStrategyKeys(String key) {
    ArrayList<IterativeStrategy> visl = this.getValidIterativeStrategyFromInsane();
    for (int i = 0; i < visl.size(); i++) {
      String aux = visl.get(i).getClass().getName().substring(47);
      if (aux.equals(key)) {
        IterativeStrategy is = visl.get(i);
        return is.getKeys();
      }
    }
    return null;
  }

  /**
   * Returns the map with the materials values.
   * 
   * @param key the material's name
   * @return the map with the materials values
   */
  @SuppressWarnings("unchecked")
  public IterativeStrategy getIterativeStrategy(String key) {
    ArrayList<IterativeStrategy> visl = this.getValidIterativeStrategyFromInsane();
    for (int i = 0; i < visl.size(); i++) {
      String aux = visl.get(i).getClass().getName().substring(47);
      if (aux.equals(key)) {
        IterativeStrategy is = visl.get(i);
        return is;
      }
    }
    return null;
  }

  /**
   * Returns a String array list with the instanciable material classes.
   * 
   * @return m the string array list
   */
  @SuppressWarnings("unchecked")
  public ArrayList<String> getValidIterativeStrategyTypes() {
    ArrayList<IterativeStrategy> isList = this.getValidIterativeStrategyFromInsane();
    ArrayList<String> m = new ArrayList<String>();
    for (int i = 0; i < isList.size(); i++) {
      String name = isList.get(i).getClass().getName();
      m.add(name.substring(47));
    }
    return m;
  }

  /**
   * Returns solution map.
   * 
   * @return map
   */
  public HashMap<String, Object> getSolutionMap() {
    return solutionMap;
  }

  /**
   * Sets solution map.
   * 
   * @param solutionMap map
   */
  public void setSolutionMap(HashMap<String, Object> solutionMap) {
    this.solutionMap = solutionMap;
  }

  /**
   * Returns the label of this class.
   * 
   * @return the label of this class
   */
  public abstract String getLabel();

  /**
   * Returns the constitutiveModelLabel.
   * 
   * @return the constitutiveModelLabel
   */
  public String getConstitutiveModelLabel() {
    return constitutiveModelLabel;
  }

  /**
   * Sets ConstitutiveModelLabel.
   * 
   * @param constitutiveModelLabel the constitutiveModelLabel to set
   */
  public void setConstitutiveModelLabel(String constitutiveModelLabel) {
    this.constitutiveModelLabel = constitutiveModelLabel;
  }

  /**
   * Returns a String array list with the instanciable Inelastic Law classes.
   * 
   * @return InelasticLaw.getInstanciables() the string array list
   */
  public ArrayList<String> getValidInelasticLawTypes() {
    return InelasticLaw.getInstanciables();
  }

  /**
   * Returns the parameters of the instance of InelasticLaw according with its
   * description.
   * 
   * @param description The string description of the inelasticLaw whose the
   *          parameters are required
   * @return A HashMap with the parameters of the instance of Inelastic Law
   *         according with its description
   */
  public HashMap<String, Double> getInelasticLawParametersDefault(String description) {
    return InelasticLaw.getParameters(description);
  }

  /**
   * Creates a instance of Inelastic Law according with its description.
   * 
   * @param description The string description of the Inelastic Law to be
   *          created
   * @param parameters The parameters of the Inelastic Law to be created
   * @return A instance of Inelastic Law according with its description
   */
  public InelasticLaw createInelasticLaw(String description, HashMap<String, Double> parameters) {
    return InelasticLaw.createInstance(description, parameters);
  }

}