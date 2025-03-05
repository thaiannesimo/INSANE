package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.simulationmanager.vtkwriter.VtkWriter;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.SteadyState;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.statevarboundaryconditions.NodalStateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryCondition;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCase;
import br.ufmg.dees.insane.statevarboundaryconditions.StateVariableBoundaryConditionCombination;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.io.File;
import java.io.FileWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Observable;

public class MultiscaleSimulationManager extends SinglePhysicsSimulationManager {
  
  private String MicroModelOutputPath = "C:\\temp\\MicroModels";
  private final String NEW_LINE_SEPARATOR = "\n";
  private final String COMMA_DELIMITER = ",";
  private HashMap<String, VtkWriter> vtkWriters = new HashMap<String, VtkWriter>();
  
  /**
   * Constructor.
   */
  public MultiscaleSimulationManager() {
    super();
  }
  
  public MultiscaleDataManager getDataManager() {
    return (MultiscaleDataManager) dataManager;
  }

  public void setDataManager(MultiscaleDataManager dataManager) {
    this.dataManager = dataManager;
    super.addDataManager(DATA_MANAGER, dataManager);
  }
  
  /**
   * Instantiate a default data manager for multiscale problems.
   */
  protected void initDataManager() {
    // Instantiate the data manager
    this.dataManager = new MultiscaleDataManager();
    this.addDataManager(DATA_MANAGER, dataManager);
  }
  
  /**
   * Get the setuper on this simulation manager object
   * 
   * @param setuper
   */
  
  public SinglePhysicsMultiscaleSetuper getSetuper() {
    return  (SinglePhysicsMultiscaleSetuper) setuper;
  }
  
  public void setUpMicro() {
    for (Element element : dataManager.getModel().getElementsList()) {
      for (Degeneration dg : element.getDegenerations()) {
        String key = dg.getLabel();
        Model model = dataManager.getModel(key);
        this.setuper.setUpAssembler(model, this.getSolution(key));
        ((MultiscaleDataManager) this.dataManager).setMicroscaleAssembler(key,this.getSolution(key).getAssembler());
        initHomogenizationFlag(model);
        initHomogenizedVariables(dg, model,this.getSolution(key));
        initNodeKeys(model);
      }
    }
  }
  
  private void initHomogenizationFlag(Model microModel) {
    for(Element e : microModel.getElementsList()) {
      e.setHomogenizationFlag(true);
    }
  }
  
  private void initHomogenizedVariables(Degeneration dg, Model microModel, Solution microSolution) {
    try {
      HashMap<Object,Object> cv = dg.getRepresentation().getConstitutiveVariables();
      SinglePhysicsMultiscaleSetuper setuper = this.getSetuper();
      IMatrix c = setuper.getHomogenizedConstitutiveMatrix(microModel,microSolution);
      IMatrix cPf = setuper.getHomogenizedPfConstitutiveMatrix(microModel,microSolution);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, cPf);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, new IVector(microModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables()));
      cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, new IVector(microModel.getGlobalAnalysisModel().getDominion()));
      cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, 0.0);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  private void initNodeKeys(Model model) {
    for(Node node : model.getNodesList()) {
      DoublePointValues pv = new DoublePointValues();
      pv.addPointValue(0.0);
      DoublePointValues pv2 = new DoublePointValues();
      pv2.addPointValue(0.0);
      pv2.addPointValue(0.0);
      node.setNodeValues(Node.EQUILIBRIUM_ADDITIONAL_STATE_VARIABLE, pv);
      node.setNodeValues(Node.EQUILIBRIUM_STATE_VARIABLE, pv2);
    }
  }
  
  private void downscaleDisplacements() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for(Element e : macroModel.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        IVector def = e.getPointInternalVariables(dg);
        
        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());
        //Reset
        stp.resetDpToDefaultValues(microModel);
        for(Node node : boundary) {
          // Displacement
          IVector displacement = stp.getBoundaryDisplacement(e.getAnalysisModel(), def, node.getPoint(), center);
          
          DoublePointValues dpv = new DoublePointValues();
          for(int i = 0; i < displacement.getSize(); i++) {
            dpv.addPointValue(displacement.getElement(i));
          }
          node.setNodeValues(Node.STATE_VARIABLE, dpv);
        }
      } //end of macromodel degenerations (each dg has an associated micromodel)
    } //end of macromodel elements
  }
  
  private void downscalePhaseField() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for(Element e : macroModel.getElementsList()) {
      ((PhaseFieldPhysicallyNonLinear) e.getProblemDriver()).updatePfConstitutiveVariables(e);
      for(Degeneration dg : e.getDegenerations()) {
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
        
        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());

        //Reset
        //stp.resetToDefaultValues(microModel); 
        stp.resetPfToDefaultValues(microModel);
        
        for(Node node : boundary) {
          // Phase-Field
          double phi = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI);
          double phiX = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_X);
          double phiY = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_Y);
          IVector nablaPhi = new IVector(2);
          nablaPhi.setElement(0, phiX);
          nablaPhi.setElement(1, phiY);
          double nodePhi = stp.getBoundaryPhaseField(e.getAnalysisModel(), phi, nablaPhi, node, center);
          
          nodePhi = checkBoundedness(nodePhi);
          nodePhi = checkIrreversibility(nodePhi,node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE));
          
          BooleanPointValues bpv = new BooleanPointValues();
          bpv.addPointValue(true);
          
          DoublePointValues dpv = new DoublePointValues();
          dpv.addPointValue(nodePhi);
          
          node.setNodeValues(Node.ADDITIONAL_RESTRAINTS, bpv);
          node.setNodeValues(Node.ADDITIONAL_PRE_STATE_VARIABLE, dpv);
          node.setNodeValues(Node.ADDITIONAL_STATE_VARIABLE, dpv);
          
        }
            
      } //end of macromodel degenerations (each dg has an associated micromodel)
    } //end of macromodel elements
  }
  
  private double checkBoundedness(Double phi) {
    
    if (phi < 0) {
      return 0;
    } else if (phi > 1) {
      return 1;
    } else {
      return phi;
    }
  }
  
  private double checkIrreversibility(Double phi, PointValues equilibriumPhi) {
    
    if (phi < equilibriumPhi.getDoublePointValue(0)) {
      return equilibriumPhi.getDoublePointValue(0);
    } else {
      return phi;
    }
    
  }
  
  private void runMicroscaleModels(String variable) {
    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();
    for(Element e : model.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        String key = dg.getLabel();
        StaticEquilibriumPath solution = (StaticEquilibriumPath) this.getSolution(key);
        if (variable.equals("Displacements")) {
          solveDisplacements(solution);
        } else if (variable.equals("PhaseField")){
          solvePhaseField(solution);
        } 
      }
    }
  }
  
  private void solveDisplacements(StaticEquilibriumPath solution) {
    try {
      var step = solution.getStep();
      step.setProportionalLoad(new IVector(step.getAssembler().getSizeOfXu()));
      step.setConstantLoad(new IVector(step.getAssembler().getSizeOfXu()));
      step.setIterativeStrategy(new LoadControl());
      var st = ((StaticEquilibriumPath)this.getSolution()).getStep().getSolverType();
      step.setSolverType(st);
      step.getAssembler().setXp();
      
      System.out.println("Solving model: " + step.getAssembler().getModel().getLabel());
      initStepBeforeSolveDisplacements((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step);

      //Converge displacement
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).convergeDisplacements();
      
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  private void initStepBeforeSolveDisplacements(PhaseFieldStandardNewtonRaphsonStaggeredSolver step) throws Exception {
    step.init();
    step.setCuu();
    step.residue();
    step.getXpAndXq();
    
    step.setDx(step.getDxq());
  }
  
  private void solvePhaseField(StaticEquilibriumPath solution) {
    try {
      var step = solution.getStep();

      System.out.println("Solving model: " + step.getAssembler().getModel().getLabel());
      
      //Converge phase-field

      if(step instanceof PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver) {
        ((PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver) step).setStageXFi(((PhaseFieldAssembler)step.getAssembler()).getXufi());
      }
      
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).convergePhaseField();
      
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  private boolean verifyMicroscaleConvergence() {
    
    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();
    
    BooleanPointValues bpv = new BooleanPointValues();
    
    for(Element e : model.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        String key = dg.getLabel();
        StaticEquilibriumPath solution = (StaticEquilibriumPath) this.getSolution(key);
        boolean globalConvergence = verifyGlobalConvergence(solution);
        bpv.addPointValue(globalConvergence);
      }
    }
    
    for (int size = 0; size < bpv.getSize() - 1; size++) {
      if(!bpv.getBooleanPointValue(size)) {
        return false;
      }
    }
   
    return true;
    
  }
  
  private boolean verifyGlobalConvergence(StaticEquilibriumPath solution) {
    
    var step = solution.getStep();
    try {
      
      System.out.println("Checking global convergence of model: " + step.getAssembler().getModel().getLabel());
      
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).residue();
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).getXpAndXq();
      step.assignStepState(step.getIterativeStrategy().getCorrector());
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).setBothConvergence();
      
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    return ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).getBothConvergence();
    
  }
   
  private void upscaleDisplacements() {
    try {
      MultiscaleDataManager dm = this.getDataManager();
      SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
      Model macroModel = dm.getModel();
      for(Element e : macroModel.getElementsList()) {
        for(Degeneration dg : e.getDegenerations()) {
          String key = dg.getLabel();
          Model microModel = dm.getMicroscaleModel(key);
          
          //início do teste
          for (Element microElement : microModel.getElementsList()) {
            ListIterator<Degeneration> gns = microElement.getDegenerations().listIterator();
            AnalysisModel analysisModel = microElement.getAnalysisModel();
            while (gns.hasNext()) {
              Degeneration degeneration = gns.next(); 
              IVector def = ((PhaseFieldPhysicallyNonLinear) microElement.getProblemDriver()).calculatesPfGradients(microElement, degeneration, analysisModel);
              Representation repr = degeneration.getRepresentation();
              Material mat = degeneration.getMaterial();
              HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
              HashMap<Object, Object> previous = degeneration.getRepresentation().getPreviousVariables();
              ((PhaseFieldConstitutiveModel) repr.getCm()).updatePfDualInternalVariable(def, analysisModel, mat, cv, previous);
            }  
          }
          //final do teste

          Solution solution = this.getSolution(key);
          HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
          
          // Getting homogenized values
          IMatrix c = stp.getHomogenizedConstitutiveMatrix(microModel, solution);
          IMatrix pfC = stp.getHomogenizedPfConstitutiveMatrix(microModel, solution);
          IVector stress = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.STRESS);
          double dwdphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DPHI);
          
          IPoint3d center = this.getDataManager().getModelCenter(key);
          IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRveDwDnablaPhiVector(microModel, center);
          
          IVector gama = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI);
          IVector q = SinglePhysicsMultiscaleSetuper.getHomogenizedQVector(microModel, center);
          double phiHom = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.PHI);
          
          cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, stress);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.GAMA_NORM, gama.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.Q_NORM, q.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI_NORM, dwdnablaphi.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PHI_HOM, phiHom);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  private void upscalePhaseField() {
    try {
      MultiscaleDataManager dm = this.getDataManager();
      SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
      Model macroModel = dm.getModel();
      for(Element e : macroModel.getElementsList()) {
        for(Degeneration dg : e.getDegenerations()) {
          String key = dg.getLabel();
          Model microModel = dm.getMicroscaleModel(key);
          Solution solution = this.getSolution(key);
          HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
          // Getting homogenized values
          IMatrix pfC = stp.getHomogenizedPfConstitutiveMatrix(microModel, solution);
          double dwdphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DPHI);
          
          IPoint3d center = this.getDataManager().getModelCenter(key);
          IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRveDwDnablaPhiVector(microModel, center);
         
          IVector gama = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI);
          IVector q = SinglePhysicsMultiscaleSetuper.getHomogenizedQVector(microModel, center);
          double phiHom = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.PHI);
          
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.GAMA_NORM, gama.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.Q_NORM, q.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI_NORM, dwdnablaphi.norm());
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PHI_HOM, phiHom);

        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
  
  @Override
  public void update(Observable o, Object arg) {
    System.out.println("Received arg: " + arg);
    if (arg == "StepConverged" || (o instanceof StaticEquilibriumPath && ((StaticEquilibriumPath)o).getCurrentStep() == 0)) {
      setLastEquilibriumPfValues();
      setLastEquilibriumDpValues();
      updateMicroscaleModels();
      setModelsForHomogenization();
      generateOutput(dataManager.getModel(), solution, solution.getLoadCombination());
      generateMicroModelsOutputFile(((StaticEquilibriumPath)o).getCurrentStep());
    }
    else if(o instanceof StaticEquilibriumPath && arg == "VerifyMicro") {
      boolean microGlobalConvergence = verifyMicroscaleConvergence();
      PhaseFieldStandardNewtonRaphsonStaggeredSolver step = (PhaseFieldStandardNewtonRaphsonStaggeredSolver)((StaticEquilibriumPath)o).getStep();
      step.setBothConvergence(microGlobalConvergence);
    }
    else if(o instanceof StaticEquilibriumPath && arg == "DisplacementResidue") {
      downscaleDisplacements();
      runMicroscaleModels("Displacements");
      upscaleDisplacements();
    }
    else if(o instanceof StaticEquilibriumPath && arg == "PhaseFieldResidue") {
      downscalePhaseField();
      runMicroscaleModels("PhaseField");
      upscalePhaseField();
    }
  }
  
  protected void updateMicroscaleModels() {
    MultiscaleDataManager dm = this.getDataManager();
    Model model = dm.getModel();
    for(Element e : model.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {

        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        try {
          microModel.update();
        } catch (Exception e1) {
          // TODO Auto-generated catch block
          e1.printStackTrace();
        }
        
      }
    }
    
  }
  
  protected void setLastEquilibriumPfValues() {
    Model macro = this.getDataManager().getModel();
    for(Element e : macro.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        for(Node node : micro.getNodesList()) {
          DoublePointValues dpv =  (DoublePointValues) node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE);
          node.setNodeValues(Node.EQUILIBRIUM_ADDITIONAL_STATE_VARIABLE, new DoublePointValues(dpv));
        }
      } 
    }
  }
  
  protected void setLastEquilibriumDpValues() {
    Model macro = this.getDataManager().getModel();
    for(Element e : macro.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        for(Node node : micro.getNodesList()) {
          DoublePointValues dpv =  (DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE);
          node.setNodeValues(Node.EQUILIBRIUM_STATE_VARIABLE, new DoublePointValues(dpv));
        }
      } 
    }
  }
  
  protected void setModelsForHomogenization() {
    Model macro = this.getDataManager().getModel();
    for(Element e : macro.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        SinglePhysicsMultiscaleSetuper.setModelForHomogenization(micro);
      } 
    }
  }
  
  // Região de testes - INICIO
  protected void generateMicroModelsOutputFile(int step) {
    Model macro = this.getDataManager().getModel();
    for(Element e : macro.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        createDirectories(micro.getLabel());
        fillCsvNodesListFromOutputData(micro, step);
        fillCsvIntegrationPointsListFromOutputData(micro, step);
        
        if(step == 0) {
          initVtkWriter(micro);
        }
        
        writeVtkFiles(micro);
      }
    }
  }
  
  private void fillCsvNodesListFromOutputData(Model model, int currentStep) {

    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    FileWriter fileWriter;

    String csvPath = getModelPath(model.getLabel()) + File.separator + model.getLabel() + "-nodesresults.csv";
    
    File csvOutputFile = new File(csvPath);
    
    if (currentStep == 0) {
         
      try {

        // Initialization of the file writer
        fileWriter = new FileWriter(csvOutputFile, false);

        // Setting the header of the file
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        header += "node" + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        StringPointValues spv = model.getGlobalAnalysisModel().getDofLabels();
        ListIterator<String> dofsLabelsList = spv.getStringPointValue().listIterator();
        while (dofsLabelsList.hasNext()) {
          header += dofsLabelsList.next() + this.COMMA_DELIMITER;
        }
        
        //Phase Field
        if (model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModel) model.getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          header += additionalDofLabel + this.COMMA_DELIMITER;
        }
        
        header = header.substring(0, header.length() - 1);
        header += this.NEW_LINE_SEPARATOR;

        // Append the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }

    } // End of existence check

    try {

      // Setting the file writer
      fileWriter = new FileWriter(csvOutputFile, true);

      // Auxiliary variables
      Node node;
      String step = "0";
      String loadFactor = "1";

      // Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal());
      }

      // Loop over the nodes
      ListIterator<Node> nodesList = model.getNodesList().listIterator();
      while (nodesList.hasNext()) {
        // This node
        node = nodesList.next();

        // Appending the step
        fileWriter.append(step);
        fileWriter.append(this.COMMA_DELIMITER);

        // Appending the load factor
        fileWriter.append(loadFactor);
        fileWriter.append(this.COMMA_DELIMITER);

        // The node name
        fileWriter.append(node.getLabel());
        fileWriter.append(this.COMMA_DELIMITER);

        // Reading the coordinates
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getX())));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getY())));
        fileWriter.append(this.COMMA_DELIMITER);
        fileWriter.append(String.valueOf(fmt.format(node.getPoint().getZ())));
        fileWriter.append(this.COMMA_DELIMITER);

        // Reading the state variables
        ArrayList<Double> stateVariables = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue();
        for (int i = 0; i < stateVariables.size() - 1; i++) {
          fileWriter.append(String.valueOf(fmt.format(stateVariables.get(i))));
          fileWriter.append(this.COMMA_DELIMITER);
        }
        fileWriter.append(String.valueOf(fmt.format(stateVariables.get(stateVariables.size() - 1))));
        
      //Phase Field
        if ((model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel)) {
          fileWriter.append(this.COMMA_DELIMITER);
          double addStateVariables = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE).getDoublePointValue(0);
          fileWriter.append(String.valueOf(fmt.format(addStateVariables)));
        } 
        fileWriter.append(this.NEW_LINE_SEPARATOR);

      } // End loop over the nodes

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  
  /**
   * Creates the directories necessary to save the csv files.
   */
  private void createDirectories(String modelLabel) {
    File csvDirectory = new File(MicroModelOutputPath);
    csvDirectory.mkdir();
    String modelPath = getModelPath(modelLabel);
    File csvFilesDirectory = new File(modelPath);
    csvFilesDirectory.mkdir();
  }
  
  private String getModelPath(String modelLabel) {
    
    return MicroModelOutputPath + File.separator + modelLabel;
  }
  
  public void fillCsvIntegrationPointsListFromOutputData(Model model, int currentStep) {

    DecimalFormat fmt = new DecimalFormat();
    DecimalFormatSymbols fsym = new DecimalFormatSymbols();
    fsym.setDecimalSeparator('.');
    fmt.setDecimalFormatSymbols(fsym);
    fmt.applyPattern("0.00000000000000E00");

    FileWriter fileWriter;

    String csvPath = getModelPath(model.getLabel()) + File.separator + model.getLabel() + "-integrationpointsresults.csv";
    
    File csvOutputFile = new File(csvPath);
    
    if (currentStep == 0) {
      try {

        // Initialization of the file writer
        fileWriter = new FileWriter(csvPath, false);

        // Setting the header
        String header = "";
        header += "step" + this.COMMA_DELIMITER;
        header += "load-factor" + this.COMMA_DELIMITER;
        header += "element" + this.COMMA_DELIMITER;
        header += "ip-label" + this.COMMA_DELIMITER;
        header += "x" + this.COMMA_DELIMITER;
        header += "y" + this.COMMA_DELIMITER;
        header += "z" + this.COMMA_DELIMITER;

        String[] spv;
        spv = model.getGlobalAnalysisModel().getInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }
        
      //Phase Field
        if (model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
          StringPointValues spv1 = ((PhaseFieldStaggeredAnalysisModel) model.getGlobalAnalysisModel()).getAdditionalDofLabels();
          String additionalDofLabel = spv1.getStringPointValue(0);
          header += additionalDofLabel + this.COMMA_DELIMITER;
        }

        spv = model.getGlobalAnalysisModel().getDualInternalVariablesLabels();
        for (int i = 0; i < spv.length; i++) {
          header += spv[i] + this.COMMA_DELIMITER;
        }

        header += "Constitutive variables labels" + this.COMMA_DELIMITER;
        header += "Constitutive variables values" + this.NEW_LINE_SEPARATOR;

        // Appending the header
        fileWriter.append(header);

        fileWriter.flush();
        fileWriter.close();

      } catch (Exception e) {
        // TODO: handle exception
      }
    } // End of existence check

    try {

      // Setting the file writer
      fileWriter = new FileWriter(csvPath, true);

      // Auxiliary variables
      String step = "0";
      String constVarLabels = "";
      String constVarValues = "";
      String loadFactor = "";

      // Setting the step
      if (this.getSolution() instanceof SteadyState) {
        step = "0";
        loadFactor = "1";
      } else if (this.getSolution() instanceof StaticEquilibriumPath) {
        step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
        loadFactor = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLoadFactorTotal());
      }

      // Loop over the elements
      ListIterator<Element> elements = model.getElementsList().listIterator();
      while (elements.hasNext()) {
        // This integration domain
        Element element = elements.next();

        ListIterator<Degeneration> degenerations = element.getDegenerations().listIterator();
        while (degenerations.hasNext()) {
          Degeneration dg = degenerations.next();

          // Appending the step
          fileWriter.append(step);
          fileWriter.append(COMMA_DELIMITER);

          // Appending the load factor
          fileWriter.append(loadFactor);
          fileWriter.append(this.COMMA_DELIMITER);
          
          //Appending the element label
          fileWriter.append(element.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);
          
          //Appending the integration point label
          fileWriter.append(dg.getLabel());
          fileWriter.append(this.COMMA_DELIMITER);

          // Appending the coordinates
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getX())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getY())));
          fileWriter.append(this.COMMA_DELIMITER);
          fileWriter.append(String.valueOf(fmt.format(dg.getRepresentation().getCartesianCoords().getZ())));
          fileWriter.append(this.COMMA_DELIMITER);

          // Appending the internal and dual-internal variables

          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {
            IVector defVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.IVAR);

            // Appending the components
            for (int i = 0; i < defVector.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(defVector.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

            IVector stressVector = (IVector) dg.getRepresentation().getConstitutiveVariables().get(Degeneration.DIVAR);
            
            // Appending the components
            for (int i = 0; i < stressVector.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(stressVector.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

          } else {
            // Appending the internal variables
            IVector intVar = element.getPointInternalVariables(dg);
            for (int i = 0; i < intVar.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(intVar.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }
          //Phase Field
            if (model.getGlobalAnalysisModel() instanceof PhaseFieldStaggeredAnalysisModel) {
              double addIntVariable = (double) dg.getRepresentation().
                  getConstitutiveVariables(PhaseFieldStaggeredConstitutiveModel.PHI);
              fileWriter.append(String.valueOf(fmt.format(addIntVariable)));
              fileWriter.append(this.COMMA_DELIMITER);
            } 

            // Appending the dual internal variables
            IVector dualIntVar = dg.mountDualInternalVariableVector(intVar);
            for (int i = 0; i < dualIntVar.getSize(); i++) {
              fileWriter.append(String.valueOf(fmt.format(dualIntVar.getElement(i))));
              fileWriter.append(COMMA_DELIMITER);
            }

          }

          // Appending the constitutive variables
          if (dg.getRepresentation().getCm() instanceof UnifiedConstitutiveModel) {

            // The constitutive variables labels
            String[] cvLabels = dg.getRepresentation().getCm().getConstitutiveVariablesLabels();
            // Setting the field "Constitutive variables labels"
            constVarLabels = "";
            for (int i = 0; i < cvLabels.length; i++) {
              constVarLabels += cvLabels[i] + " ";
            }
            constVarLabels = constVarLabels.trim();

            // Appending the labels
            fileWriter.append(constVarLabels);
            fileWriter.append(this.COMMA_DELIMITER);

            // The constitutive variables
            constVarValues = "";
            for (int i = 0; i < cvLabels.length; i++) {
              double value = (double) dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              constVarValues += fmt.format(value) + " ";
            }
            fileWriter.append(constVarValues);
            fileWriter.append(this.NEW_LINE_SEPARATOR);

          } else if (dg.getRepresentation().getCm() instanceof PhaseFieldStaggeredConstitutiveModel) {
            // The constitutive variables labels
            String[] cvLabels = new String[] { PhaseFieldStaggeredConstitutiveModel.Y, PhaseFieldStaggeredConstitutiveModel.Y_MAX, PhaseFieldStaggeredConstitutiveModel.DW_DPHI, PhaseFieldStaggeredConstitutiveModel.DW_DNABLAPHI, PhaseFieldStaggeredConstitutiveModel.SHAO, PhaseFieldStaggeredConstitutiveModel.AVERAGE_SHAO, PhaseFieldStaggeredConstitutiveModel.YP };
            // Setting the field "Constitutive variables labels"
            constVarLabels = "";
            for (int i = 0; i < cvLabels.length; i++) {
              constVarLabels += cvLabels[i] + ",";
            }
            constVarLabels = constVarLabels.trim();
            constVarLabels = constVarLabels.substring(0, constVarLabels.length() - 1);

            // Appending the labels
            fileWriter.append(constVarLabels);
            fileWriter.append(this.COMMA_DELIMITER);

            // The constitutive variables
            constVarValues = "";
            for (int i = 0; i < cvLabels.length; i++) {
              Object value = dg.getRepresentation().getConstitutiveVariables().get(cvLabels[i]);
              constVarValues += value.toString() + ",";
            }
            constVarValues = constVarValues.trim();
            constVarValues = constVarValues.substring(0, constVarValues.length() - 1);
            
            fileWriter.append(constVarValues);
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          } else {
            fileWriter.append("none");
            fileWriter.append(this.COMMA_DELIMITER);
            fileWriter.append("none");
            fileWriter.append(this.NEW_LINE_SEPARATOR);
          }
        }
      }

      fileWriter.flush();
      fileWriter.close();

    } catch (Exception e) {
      // TODO: handle exception
    }

  }
  
  /**
   * Initializes the VtkWriter
   */
  public void initVtkWriter(Model microModel) {
    VtkWriter vtkWriter = new VtkWriter();
    VtkWriter vtkWriterHe = new VtkWriter();
    
    String csvPath = getModelPath(microModel.getLabel());
    vtkWriter = new VtkWriter(csvPath, "vtk-files");
    vtkWriterHe = new VtkWriter(csvPath, "vtk-files-he");
    
    vtkWriter.SetNodesList(microModel.getNodesList());
    vtkWriter.setFiniteElementsList(microModel.getElementsList());
    
    vtkWriterHe.SetNodesList(microModel.getNodesList());
    vtkWriterHe.setFiniteElementsList(microModel.getElementsList());
    
    vtkWriters.put(microModel.getLabel(), vtkWriter);
    vtkWriters.put(microModel.getLabel() + "-he", vtkWriter);
  }
  
  /**
  * Write a vtk file.
   * @throws Exception 
  */
  private void writeVtkFiles(Model microModel) {
    String step = String.valueOf(((StaticEquilibriumPath) this.getSolution()).getStep().getLabel());
    
    for(var node : microModel.getNodesList()) {
      node.getNodeValues().remove("Contorno");
    }
    
    var center = SinglePhysicsMultiscaleSetuper.getSelectiveHomogenizationModelCenter(microModel);
    
    for(var elm : microModel.getElementsList()) {
      var polygon = elm.getVertices2();
      if(ComputationalGeometry.isPointInPolygon(polygon, center)) {
        elm.getElementValues().put("CentroDeMassa", true);
      } else {
        elm.getElementValues().remove("CentroDeMassa");
      }
    }
    
    var nodes = SinglePhysicsMultiscaleSetuper.getSelectiveHomogenizationBoundaryNodes(microModel);
    for(var node : nodes) {
      node.getNodeValues().put("Contorno", true);
    }
        
    ArrayList<Node> nodesList = microModel.getNodesList();
    ArrayList<Element> elementsList = microModel.getElementsList();
    AnalysisModel am = microModel.getGlobalAnalysisModel();
    
    VtkWriter vtkWriter = vtkWriters.get(microModel.getLabel());
    vtkWriter.fillFemNodalResults(nodesList, elementsList, am, step);
  }
  
  private void writeVtkHeFiles(String dispPf) {
    Model macro = this.getDataManager().getModel();
    for(Element e : macro.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        Model micro = this.getDataManager().getMicroscaleModel(dg.getLabel());
        writeVtkHeFiles(micro, dispPf);
      } 
    }
  }
  
  /**
  * Write a vtk file-he.
   * @throws Exception 
  */
  private void writeVtkHeFiles(Model microModel, String dispPf) {
    StaticEquilibriumPath s = (StaticEquilibriumPath) this.getSolution();
    PhaseFieldStandardNewtonRaphsonStaggeredSolver step = (PhaseFieldStandardNewtonRaphsonStaggeredSolver) s.getStep();
    
    String stepString = String.valueOf(step.getLabel());
    String iteration = String.valueOf(step.getCurrentGlobalIteration());
    String fileName =  dispPf + "-" + stepString + "-" + iteration; 
    
    ArrayList<Node> nodesList = microModel.getNodesList();
    ArrayList<Element> elementsList = microModel.getElementsList();
    AnalysisModel am = microModel.getGlobalAnalysisModel();
    
    VtkWriter vtkWriter = vtkWriters.get(microModel.getLabel() + "-he");
    vtkWriter.fillElementsToHomogenize(nodesList, elementsList, am, fileName);
  }
  
  //Região de testes - FIM

}