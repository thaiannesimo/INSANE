package br.ufmg.dees.insane.simulationmanager;

import java.util.Iterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ThermoStructuralAm;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.BemExplicit;
import br.ufmg.dees.insane.assembler.BemImplicit;
import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.FemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.GFemAssembler;
import br.ufmg.dees.insane.assembler.GFemAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.GFemAssemblerSkyline;
import br.ufmg.dees.insane.assembler.GFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.HpCloudAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssembler;
import br.ufmg.dees.insane.assembler.MfreeAssemblerFlameMatrix;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSkyline;
import br.ufmg.dees.insane.assembler.MfreeAssemblerSparse;
import br.ufmg.dees.insane.assembler.NonLocalFemAssembler;
import br.ufmg.dees.insane.assembler.NonLocalFemAssemblerSparce;
import br.ufmg.dees.insane.assembler.XFemAssembler;
import br.ufmg.dees.insane.conditions.BoundaryConditionsSet;
import br.ufmg.dees.insane.conditions.CombinationSet;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.LinearThermoStructConstModel;
import br.ufmg.dees.insane.materialmedia.material.LinearThermoStructuralIsotropicMaterial;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.ProblemDriver;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.solution.BemSteadyState;
import br.ufmg.dees.insane.solution.GlobalLocal;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.ValueCombination;
import setuper.ThermoMechanicalSetuper;

public class ThermoMechanicalSimulationManager extends SimulationManager {

  @Override
  public void solve() {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void generateOutput(Model currentModel, Solution currentSolution, LoadCombination currentLc) {
    // TODO Auto-generated method stub
    
  }
  
  
//
//  private Solution solution;
//  private Assembler assembler;
//  private ThermoMechanicalSetuper setuper;
//  private TestDataManager dataManager;
//  private Model model;
//
//  private AnalysisModel mainAnalysisModel;
//  private AnalysisModel thermalAnalysisModel;
//  private AnalysisModel structuralAnalysisModel;
//  private ProblemDriver thermalProblemDriver;
//  private ProblemDriver structuralProblemDriver;
//
//  // Keys to change the active properties
//  public static boolean THERMAL = true;
//  public static boolean STRUCTURAL = false;
//
//  private boolean activePhysics;
//
//  /**
//   * Check whether the thermal is the active physics.
//   * 
//   * @return The verification whether the thermal is the active physics.
//   */
//  public boolean isActivePhysicsTermal() {
//    if (activePhysics == THERMAL) {
//      return true;
//    } else {
//      return false;
//    }
//  }
//
//  /**
//   * Auxiliary method for creating the instances of temperature variation loads.
//   * 
//   * @return A FemLoading containing the instances of TemperatureVariationLoad.
//   */
//  private FemLoading createElementTempVariationLoads() {
//    // Loop through the elements
//    FemLoading loading = new FemLoading();
//    Element auxElement;
//    ElementNode auxNode;
//    Node node;
//    Iterator<ElementNode> incidenceIterator;
//    int elementGeometricDominion;
//    Iterator<Element> elementListIterator = model.getElementsList().iterator();
//    while (elementListIterator.hasNext()) {
//      auxElement = elementListIterator.next();
//      elementGeometricDominion = auxElement.getAnalysisModel().getDominion();
//      ElementLoad elementLoad = null;
//      switch (elementGeometricDominion) {
//      case (1):
//        elementLoad = new ElementLineTemperatureVariationLoad();
//        break;
//      case (2):
//        elementLoad = new ElementAreaTemperatureVariationLoad();
//        break;
//      case (3):
//        elementLoad = new ElementVolumeTemperatureVariationLoad();
//        break;
//      default:
//        break;
//      }
//      // Fill the element load with its values
//      incidenceIterator = auxElement.getIncidence().iterator();
//      while (incidenceIterator.hasNext()) {
//        auxNode = incidenceIterator.next();
//        node = auxNode.getNode();
//        PointLoad ptLoad = new PointLoad();
//        ptLoad.setCoord(auxNode.getPoint());
//        DoublePointValues dpv = new DoublePointValues();
//        PointValues nodeValues = node.getNodeValues(ElementNode.STATE_VARIABLE);
//        double temperatureVariation = nodeValues.getDoublePointValue().get(0);
//        dpv.addPointValue(temperatureVariation);
//        dpv.setPoint(node.getPoint());
//        ptLoad.setLoad(dpv);
//        elementLoad.add(ptLoad);
//      }
//      elementLoad.initShape();
//
//      switch (elementGeometricDominion) {
//      case (1):
//        loading.addLineTempVarLoad(auxElement, elementLoad);
//        break;
//      case (2):
//        loading.addAreaTempVarLoad(auxElement, elementLoad);
//        break;
//      case (3):
//        loading.addVolumeTempVarLoad(auxElement, elementLoad);
//        break;
//      default:
//        break;
//      }
//    }
//    return loading;
//  }
//
//  /**
//   * Set the active physics. Use one of the static variables of this class as the
//   * parameter.
//   * 
//   * @param activePhysics
//   *          The physics to be activated.
//   */
//  private void setPhysics(boolean key) {
//    if (key == THERMAL) {
//      this.activePhysics = THERMAL;
//      model.setProblemDriver(thermalProblemDriver);
//      setProblemDriverOnElements(thermalProblemDriver);
//      setGlobalAnalysisModelOnElements(thermalAnalysisModel);
//    } else {
//      this.activePhysics = STRUCTURAL;
//      model.setProblemDriver(structuralProblemDriver);
//      setProblemDriverOnElements(structuralProblemDriver);
//      setGlobalAnalysisModelOnElements(structuralAnalysisModel);
//    }
//    setPhysicsOnMaterials(key);
//    setPhysicsOnConstitutiveModels(key);
//    setPhysicsOnAnalysisModels(key);
//  }
//
//  private void setGlobalAnalysisModelOnElements(AnalysisModel am) {
//    Iterator<Element> elemIterator = model.getElementsList().iterator();
//    Element aux;
//    while (elemIterator.hasNext()) {
//      aux = elemIterator.next();
//      aux.setGlobalAnalysisModel(am);
//    }
//  }
//
//  /**
//   * Auxiliary method to set the ProblemDriver into the elements.
//   * 
//   * @param pd
//   *          The Problem Driver to be set.
//   */
//  private void setProblemDriverOnElements(ProblemDriver pd) {
//    Iterator<Element> elemIterator = model.getElementsList().iterator();
//    Element aux;
//    while (elemIterator.hasNext()) {
//      aux = elemIterator.next();
//      aux.setProblemDriver(pd);
//    }
//  }
//
//  /**
//   * Auxiliary method to set the physics into the multi-physics analysis models.
//   * 
//   * @param key
//   *          The physics to be set.
//   */
//  private void setPhysicsOnAnalysisModels(boolean key) {
//    AnalysisModel aux;
//    Iterator<AnalysisModel> analysisModelsListIerator = model.getAnalysisModelsList().iterator();
//    while (analysisModelsListIerator.hasNext()) {
//      aux = analysisModelsListIerator.next();
//      if (aux instanceof ThermoStructuralAm) {
//        if (key == THERMAL) {
//          ((ThermoStructuralAm) aux).setActivePhysics(ThermoStructuralAm.THERMAL);
//        } else {
//          ((ThermoStructuralAm) aux).setActivePhysics(ThermoStructuralAm.STRUCTURAL);
//        }
//      }
//    }
//  }
//
//  /**
//   * Auxiliary method to set the physics into the multi-physics constitutive
//   * models.
//   * 
//   * @param key
//   *          The physics to be set.
//   */
//  private void setPhysicsOnConstitutiveModels(boolean key) {
//    ConstitutiveModel aux;
//    Iterator<ConstitutiveModel> constModelListIerator = model.getConstitutiveModelsList().iterator();
//    while (constModelListIerator.hasNext()) {
//      aux = constModelListIerator.next();
//      if (aux instanceof LinearThermoStructConstModel) {
//        if (key == THERMAL) {
//          ((LinearThermoStructConstModel) aux).setActivePhysics(LinearThermoStructConstModel.THERMAL);
//        } else {
//          ((LinearThermoStructConstModel) aux).setActivePhysics(LinearThermoStructConstModel.STRUCTURAL);
//        }
//      }
//    }
//  }
//
//  /**
//   * Auxiliary method to set the physics into the multi-physics materials.
//   * 
//   * @param key
//   *          The physics to be set.
//   */
//  private void setPhysicsOnMaterials(boolean key) {
//    Material aux;
//    Iterator<Material> materialListIerator = model.getMaterialsList().iterator();
//    while (materialListIerator.hasNext()) {
//      aux = materialListIerator.next();
//      if (aux instanceof LinearThermoStructuralIsotropicMaterial) {
//        if (key == THERMAL) {
//          ((LinearThermoStructuralIsotropicMaterial) aux)
//              .setActivePhysics(LinearThermoStructuralIsotropicMaterial.THERMAL);
//        } else {
//          ((LinearThermoStructuralIsotropicMaterial) aux)
//              .setActivePhysics(LinearThermoStructuralIsotropicMaterial.STRUCTURAL);
//        }
//      }
//    }
//  }
//
//  public ThermoMechanicalSimulationManager() {
//    super();
//  }
//
//  public boolean isAutoFilled() {
//    return false;
//  }
//
//  public String getDualVarBcId() {
//    String bcSetId = activeCombSet.getBoundaryConditionSetId();
//    BoundaryConditionsSet bcSetAux = conditions.getBoundaryconditionSet(bcSetId);
//    return bcSetAux.getDualVarBcId();
//  }
//
//  public LoadCombination getDualVarBc(int q) {
//    return dataManager.getModel().getLoadCombinationsList().get(q);
//  }
//
//  public TestDataManager getDataManager() {
//    return dataManager;
//  }
//
//  /**
//   * Solve the modeled problem for its various combinations.
//   */
//  public void solve() {
//    init();
//    this.loopThroughCombinationsAndSolve();
//  }
//
//  /**
//   * Auxiliary method for looping through the combinations solving each one.
//   */
//  protected void loopThroughCombinationsAndSolve() {
//    if (conditions != null) {
//      Iterator<CombinationSet> combSetsListIterator = conditions.getCombinationsSetsList().iterator();
//      while (combSetsListIterator.hasNext()) {
//        this.activeCombSet = combSetsListIterator.next();
//        solveforBcsCombinationsSet(activeCombSet);
//        if (combSetsListIterator.hasNext()) {
//          setuper.resetValues(this);
//        }
//      }
//    }
//    Iterator<LoadCombination> it = dataManager.getModel().getLoadCombinationsList().iterator();
//    while (it.hasNext()) {
//      LoadCombination loadCombination = it.next();
//      this.getSolution().setLoadCombination(loadCombination);
//      // applying penalty method (only in GFemModel)
//      if ((dataManager.getModel() instanceof GFemModel)
//          && (!((GFemModel) assembler.getModel()).getRestraintCombinationsList().isEmpty())) {
//        Iterator<ValueCombination> ite = ((GFemModel) assembler.getModel()).getRestraintCombinationsList().iterator();
//        ValueCombination restraintCombination = ite.next();
//        this.getSolution().setRestraintCombination(restraintCombination);
//      }
//      try {
//        this.getSolution().execute();
//      } catch (Exception e) {
//        e.printStackTrace();
//      }
//    }
//  }
//
//  /**
//   * Set the assembler before solving.
//   */
//  protected void init() {
//    setModelOnAssembler();
//    setAssemblerOnSolution();
//  }
//
//  /**
//   * Solves the model for a specific set of boundary conditions
//   * 
//   * @param bcSet
//   *          The Boundary conditions set.
//   */
//  protected void solveforBcsCombinationsSet(CombinationSet combSet) {
//    String bcSetId = combSet.getBoundaryConditionSetId();
//    BoundaryConditionsSet bcSet = conditions.getBoundaryconditionSet(bcSetId);
//    this.setuper.applyBoundaryConditions(this, bcSet.getStateVarBcId(), bcSet.getDualVarBcId());
//    try {
//      solution.getAssembler().numberEquations();
//      solution.execute();
//    } catch (Exception e) {
//      e.printStackTrace();
//    }
//  }
//
//  /**
//   * Auxiliary method for setting the Assembler on the Solution.
//   */
//  protected void setAssemblerOnSolution() {
//    solution.setAssembler(assembler);
//
//  }
//
//  /**
//   * Auxiliary method for initializing the Assembler.
//   */
//  protected void setModelOnAssembler() {
//    Model model = this.dataManager.getModel();
//    this.assembler = null;
//    if (model instanceof XFemModel) {
//      assembler = new XFemAssembler();
//    } else if (model instanceof NonLocalFemModel) {
//      if (solution.getSolverType() == 200) {
//        assembler = new NonLocalFemAssemblerSparce();
//      } else {
//        assembler = new NonLocalFemAssembler();
//      }
//    } else if (model instanceof GFemModel) {
//      if (solution instanceof GlobalLocal) {
//        if (solution.getGlobalSolverType() == 200 || solution.getGlobalSolverType() == 201
//            || solution.getLocalSolverType() == 200 || solution.getLocalSolverType() == 201
//            || solution.getGlobalLocalSolverType() == 200 || solution.getGlobalLocalSolverType() == 201) {
//          assembler = new GFemAssemblerSparse();
//        } else {
//          assembler = new GFemAssembler();
//        }
//      } else {
//        if (solution.getSolverType() == 100) {
//          assembler = new GFemAssemblerFlameMatrix();
//        } else if (solution.getSolverType() == 9) {
//          assembler = new GFemAssemblerSkyline();
//        } else if (solution.getSolverType() == 200 || solution.getSolverType() == 201) {
//          assembler = new GFemAssemblerSparse();
//        } else {
//          assembler = new GFemAssembler();
//        }
//      }
//    } else if (model instanceof HpCloudModel) {
//      assembler = new HpCloudAssembler();
//    } else if (model instanceof MfreeModel) {
//      if (solution.getSolverType() == 9) {
//        assembler = new MfreeAssemblerSkyline();
//      } else if (solution.getSolverType() == 100) {
//        assembler = new MfreeAssemblerFlameMatrix();
//      } else if (solution.getSolverType() == 200) {
//        assembler = new MfreeAssemblerSparse();
//      } else {
//        assembler = new MfreeAssembler();
//      }
//    } else if (model instanceof BemModel) {
//      if (solution instanceof BemSteadyState) {
//        assembler = new BemExplicit();
//      } else {
//        assembler = new BemImplicit();
//      }
//    } else if (model instanceof FemModel) {
//      if (solution.getSolverType() == 9) {
//        assembler = new FemAssemblerSkyline();
//      } else if (solution.getSolverType() == 100) {
//        assembler = new FemAssemblerFlameMatrix();
//      } else if (solution.getSolverType() == 200) {
//        assembler = new FemAssemblerSparse();
//      } else {
//        assembler = new FemAssembler();
//      }
//    }
//    assembler.setModel(model);
//  }
//
//  public Model getModel() {
//    return dataManager.getModel();
//  }
//
//  public void setModel(Model model) {
//    dataManager.setModel(model);
//  }
//
//  public Solution getSolution() {
//    return solution;
//  }
//
//  public void setSolution(Solution solution) {
//
//    this.solution = solution;
//  }
//
//  public Assembler getAssembler() {
//    return assembler;
//  }
//
//  public void setAssembler(Assembler assembler) {
//    this.assembler = assembler;
//  }
//
//  public Conditions getConditions() {
//    return conditions;
//  }
//
//  public void setConditions(Conditions conditions) {
//    this.conditions = conditions;
//  }
//
//  public AnalysisModel getMainAnalysisModel() {
//    return mainAnalysisModel;
//  }
//
//  public void setMainAnalysisModel(AnalysisModel mainAnalysisModel) {
//    this.mainAnalysisModel = mainAnalysisModel;
//  }
//
//  public AnalysisModel getThermalAnalysisModel() {
//    return thermalAnalysisModel;
//  }
//
//  public void setThermalAnalysisModel(AnalysisModel thermalAnalysisModel) {
//    this.thermalAnalysisModel = thermalAnalysisModel;
//  }
//
//  public AnalysisModel getStructuralAnalysisModel() {
//    return structuralAnalysisModel;
//  }
//
//  public void setStructuralAnalysisModel(AnalysisModel structuralAnalysisModel) {
//    this.structuralAnalysisModel = structuralAnalysisModel;
//  }
//
//  public ProblemDriver getThermalProblemDriver() {
//    return thermalProblemDriver;
//  }
//
//  public void setThermalProblemDriver(ProblemDriver thermalProblemDriver) {
//    this.thermalProblemDriver = thermalProblemDriver;
//  }
//
//  public ProblemDriver getStructuralProblemDriver() {
//    return structuralProblemDriver;
//  }
//
//  public void setStructuralProblemDriver(ProblemDriver structuralProblemDriver) {
//    this.structuralProblemDriver = structuralProblemDriver;
//  }

}
