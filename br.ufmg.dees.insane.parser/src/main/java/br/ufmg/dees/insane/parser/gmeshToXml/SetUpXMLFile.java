package br.ufmg.dees.insane.parser.gmeshToXml;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.node.Node;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class SetUpXMLFile {
  
  private String solution;
  private int solverType;
  private String stepClass;
  private int numMaxSteps;
  private int numMaxIterations;
  private double tolerance;
  private double globalTolerance;
  private int convergenceType;
  private int equilibriumType;
  private String path;
  private String iterativeStrategy;
  private double loadFactor;
  private String nodeControl;
  private int directionControl;
  private String model;
  private String problemDriver;
  private ArrayList<Material> materials;
  private ArrayList<Degeneration> degenerations;
  private InsaneModel modelInsane;
  private ArrayList<Node> nodes;
  private String agregateDegLabel = "";
  private String matrixDegLabel = "";
  private String analysisModel;
  private String constitutiveModel;
  private String globalAnalysisModel;
  private Double nodeLoad;
  
  



  public SetUpXMLFile() {
    super();
    this.solverType = 200;
    this.numMaxSteps = 400;
    this.numMaxIterations = 400;
    this.tolerance = 1.0e-4;
    this.globalTolerance = 0.001;
    this.convergenceType = 2;
    this.equilibriumType = 1;
    this.iterativeStrategy="DisplacementControl";
    this.loadFactor = 1.5E-4;
    this.nodeControl="1";
    this.directionControl = 1;
    this.model = "FemModel";
    this.problemDriver = "PhaseFieldPhysicallyNonLinear";
    this.materials = new ArrayList<Material>();
    this.degenerations = new ArrayList<Degeneration>();
    this.constitutiveModel="StgPfIsotropicConstModel";
  }
  
 
  /**
   * @return the constitutiveModel
   */
  public String getConstitutiveModel() {
    return constitutiveModel;
  }


  /**
   * @param constitutiveModel the constitutiveModel to set
   */
  public void setConstitutiveModel(String constitutiveModel) {
    this.constitutiveModel = constitutiveModel;
  }


  /**
   * @return the solverType
   */
  public int getSolverType() {
    return solverType;
  }
  /**
   * @param solverType the solverType to set
   */
  public void setSolverType(int solverType) {
    this.solverType = solverType;
  }
  /**
   * @return the numMaxSteps
   */
  public int getNumMaxSteps() {
    return numMaxSteps;
  }
  /**
   * @param numMaxSteps the numMaxSteps to set
   */
  public void setNumMaxSteps(int numMaxSteps) {
    this.numMaxSteps = numMaxSteps;
  }
  /**
   * @return the numMaxIterations
   */
  public int getNumMaxIterations() {
    return numMaxIterations;
  }
  /**
   * @param numMaxIterations the numMaxIterations to set
   */
  public void setNumMaxIterations(int numMaxIterations) {
    this.numMaxIterations = numMaxIterations;
  }
  /**
   * @return the globalTolerance
   */
  public double getGlobalTolerance() {
    return globalTolerance;
  }
  /**
   * @param globalTolerance the globalTolerance to set
   */
  public void setGlobalTolerance(double globalTolerance) {
    this.globalTolerance = globalTolerance;
  }
  /**
   * @return the intConvergenceType
   */
  public int getIntConvergenceType() {
    return convergenceType;
  }
  /**
   * @param intConvergenceType the intConvergenceType to set
   */
  public void setIntConvergenceType(int intConvergenceType) {
    this.convergenceType = intConvergenceType;
  }
  /**
   * @return the intEquilibriumType
   */
  public int getIntEquilibriumType() {
    return equilibriumType;
  }
  /**
   * @param intEquilibriumType the intEquilibriumType to set
   */
  public void setIntEquilibriumType(int intEquilibriumType) {
    this.equilibriumType = intEquilibriumType;
  }

  private  ArrayList<Node> getInsaneNodesList() {
    
    Iterator<InsaneNode> ite = modelInsane.getNodeList().iterator();
    while (ite.hasNext()) {
      InsaneNode node_gmesh = ite.next();

    }
    return null;
  }
  
  
  public String getPath() {
    return path;
  }


  public void setPath(String path) {
    this.path = path;
  }


  /**
   * @return the solution
   */
  public String getSolution() {
    return solution;
  }


  /**
   * @param solution the solution to set
   */
  public void setSolution(String solution) {
    this.solution = solution;
  }


  /**
   * @return the spetClass
   */
  public String getStepClass() {
    return stepClass;
  }


  /**
   * @param spetClass the spetClass to set
   */
  public void setStepClass(String spetClass) {
    this.stepClass = spetClass;
  }


  /**
   * @return the tolerance
   */
  public double getTolerance() {
    return tolerance;
  }


  /**
   * @param tolerance the tolerance to set
   */
  public void setTolerance(double tolerance) {
    this.tolerance = tolerance;
  }


  /**
   * @return the iterativeStrategy
   */
  public String getIterativeStrategy() {
    return iterativeStrategy;
  }


  /**
   * @param iterativeStrategy the iterativeStrategy to set
   */
  public void setIterativeStrategy(String iterativeStrategy) {
    this.iterativeStrategy = iterativeStrategy;
  }


  /**
   * @return the convergenceType
   */
  public int getConvergenceType() {
    return convergenceType;
  }


  /**
   * @param convergenceType the convergenceType to set
   */
  public void setConvergenceType(int convergenceType) {
    this.convergenceType = convergenceType;
  }


  /**
   * @return the equilibriumType
   */
  public int getEquilibriumType() {
    return equilibriumType;
  }


  /**
   * @param equilibriumType the equilibriumType to set
   */
  public void setEquilibriumType(int equilibriumType) {
    this.equilibriumType = equilibriumType;
  }


  /**
   * @return the loadFactor
   */
  public double getLoadFactor() {
    return loadFactor;
  }


  /**
   * @param loadFactor the loadFactor to set
   */
  public void setLoadFactor(double loadFactor) {
    this.loadFactor = loadFactor;
  }


  /**
   * @return the nodeControl
   */
  public String getNodeControl() {
    return nodeControl;
  }


  /**
   * @param nodeControl the nodeControl to set
   */
  public void setNodeControl(String nodeControl) {
    this.nodeControl = nodeControl;
  }


  /**
   * @return the directionControl
   */
  public int getDirectionControl() {
    return directionControl;
  }


  /**
   * @param directionControl the directionControl to set
   */
  public void setDirectionControl(int directionControl) {
    this.directionControl = directionControl;
  }


  /**
   * @return the model
   */
  public String getModel() {
    return model;
  }


  /**
   * @param model the model to set
   */
  public void setModel(String model) {
    this.model = model;
  }


  /**
   * @return the problemDriver
   */
  public String getProblemDriver() {
    return problemDriver;
  }


  /**
   * @param problemDriver the problemDriver to set
   */
  public void setProblemDriver(String problemDriver) {
    this.problemDriver = problemDriver;
  }


  /**
   * @return the materials
   */
  public ArrayList<Material> getMaterials() {
    return materials;
  }


  /**
   * @param materials the materials to set
   */
  public void setMaterials(ArrayList<Material> materials) {
    this.materials = materials;
  }


  /**
   * @return the degenerations
   */
  public ArrayList<Degeneration> getDegenerations() {
    return degenerations;
  }


  /**
   * @param degenerations the degenerations to set
   */
  public void setDegenerations(ArrayList<Degeneration> degenerations) {
    this.degenerations = degenerations;
  }


  /**
   * @return the modelInsane
   */
  public InsaneModel getModelInsane() {
    return modelInsane;
  }


  /**
   * @param modelInsane the modelInsane to set
   */
  public void setModelInsane(InsaneModel modelInsane) {
    this.modelInsane = modelInsane;
  }




  public String getAgregateDegLabel() {
    // TODO Auto-generated method stub
    return agregateDegLabel;
  }


  /**
   * @return the matrixDegLabel
   */
  public String getMatrixDegLabel() {
    return matrixDegLabel;
  }


  /**
   * @param matrixDegLabel the matrixDegLabel to set
   */
  public void setMatrixDegLabel(String matrixDegLabel) {
    this.matrixDegLabel = matrixDegLabel;
  }


  /**
   * @param agregateDegLabel the agregateDegLabel to set
   */
  public void setAgregateDegLabel(String agregateDegLabel) {
    this.agregateDegLabel = agregateDegLabel;
  }


  public void setAnalysisModel(String analysisModel) {
    // TODO Auto-generated method stub
    this.analysisModel = analysisModel;
  }
  

  /**
   * @return the analysisModel
   */
  public String getAnalysisModel() {
    return analysisModel;
  }


  /**
   * @return the globalAnalysisModel
   */
  public String getGlobalAnalysisModel() {
    return globalAnalysisModel;
  }


  /**
   * @param globalAnalysisModel the globalAnalysisModel to set
   */
  public void setGlobalAnalysisModel(String globalAnalysisModel) {
    this.globalAnalysisModel = globalAnalysisModel;
  }

  /**
   * @return the nodeLoad
   */
  public Double getNodeLoad() {
    return nodeLoad;
  }

  /**
   * @param nodeLoad the nodeLoad to set
   */
  public void setNodeLoad(double nodeLoad) {
    this.nodeLoad = nodeLoad;
  }


}
