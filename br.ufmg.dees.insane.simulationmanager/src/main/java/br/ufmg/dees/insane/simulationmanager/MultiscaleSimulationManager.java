package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.conditions.Conditions;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.iterativestrategy.LoadControl;
import br.ufmg.dees.insane.solution.step.PhaseFieldBoundConstrainedNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.solution.step.Step;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;
import java.util.Observable;

import org.apache.commons.math3.ml.clustering.DoublePoint;



public class MultiscaleSimulationManager extends SinglePhysicsSimulationManager {
  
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
        initHomogenizedVariables(dg, model,this.getSolution(key));
        initNodeKeys(model);
      }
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
  
  private void downscale() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for(Element e : macroModel.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
        IVector def = e.getPointInternalVariables(dg);
        
        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());
        // Conditions
        Conditions conditions = new Conditions();
        //Reset (conferir, acho que deve voltar para último ponto de equilíbrio)
        stp.resetToDefaultValues(microModel); 
        
        int aux = 1;
        
        for(Node node : boundary) {
          // NodalStateVariableBoundaryCondition
          NodalStateVariableBoundaryCondition bc = new NodalStateVariableBoundaryCondition();
          
          bc.setLabel(Integer.toString(aux));
          StringPointValues nd = new StringPointValues();
          nd.addPointValue(node.getLabel());
          bc.setEntitiesList(nd);
   
          BooleanPointValues bpv = new BooleanPointValues();
          bpv.addPointValue(true);
          bpv.addPointValue(true);
          bpv.addPointValue(false);
          
          // Displacement
          IVector displacement = stp.getBoundaryDisplacement(e.getAnalysisModel(), def, node.getPoint(), center);
          DoublePointValues dpv = new DoublePointValues();
          for(int i = 0; i < displacement.getSize(); i++) {
            dpv.addPointValue(displacement.getElement(i));
          }
          
          // Phase-Field
          double phi = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI);
          double phiX = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_X);
          double phiY = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_Y);
          IVector nablaPhi = new IVector(2);
          nablaPhi.setElement(0, phiX);
          nablaPhi.setElement(1, phiY);
          double nodePhi = stp.getBoundaryPhaseField(e.getAnalysisModel(), phi, nablaPhi, node, center);
          
          dpv.addPointValue(nodePhi);
          
          bc.setPrescribedValues(dpv);
          bc.setAffectedDofs(bpv);
          
          conditions.addStateVarBc(bc);
          
          aux = aux + 1 ;
        }
        
        // StateVariableBoundaryConditionCombination
        StateVariableBoundaryConditionCombination stateVarBcComb = new StateVariableBoundaryConditionCombination();
        stateVarBcComb.setLabel("1");
        stateVarBcComb.setConfictSolutionStrategy("REPLACE_STRATEGY");
        
        StateVariableBoundaryCondition stateVarBc;
        
        ListIterator<StateVariableBoundaryCondition> bcs = conditions.getStateVarBcs().listIterator();
        
        while(bcs.hasNext()) {
          stateVarBc = bcs.next();
          // StateVariableBoundaryConditionCase
          StateVariableBoundaryConditionCase stateVarBcCase = new StateVariableBoundaryConditionCase();
          stateVarBcCase.setStateVariableBoundaryCondition(stateVarBc);
          stateVarBcCase.setIsIncremental(false);
          stateVarBcCase.setScalarFunction(this.getDataManager().getModel().getScalarFunction("Function-1.0"));
          stateVarBcComb.add(stateVarBcCase);
        }
        
        conditions.addStateVarBcCombination(stateVarBcComb);

        // Criar todas as condições de contorno e setar no modelo por essa função
        //stp.applyBoundaryConditions(microModel, solution, null, SETUPER, DATA_MANAGER);
        
        stp.applyStateVarBoundaryCondition(microModel, stateVarBcComb);
        
      } //end of macromodel degenerations (each dg has an associated micromodel)
    } //end of macromodel elements
  }
  
  private void downscaleDisplacements() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for(Element e : macroModel.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
        IVector def = e.getPointInternalVariables(dg);
        
        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        ArrayList<Node> boundary = dm.getBoundaryNodes(dg.getLabel());
        IPoint3d center = dm.getModelCenter(dg.getLabel());
        // Conditions
        Conditions conditions = new Conditions();
        //Reset (conferir, acho que deve voltar para último ponto de equilíbrio)
        //stp.resetToDefaultValues(microModel); 
        stp.resetDpToDefaultValues(microModel);
        
        int aux = 1;
        
        for(Node node : boundary) {
          // NodalStateVariableBoundaryCondition
          NodalStateVariableBoundaryCondition bc = new NodalStateVariableBoundaryCondition();
          
          bc.setLabel(Integer.toString(aux));
          StringPointValues nd = new StringPointValues();
          nd.addPointValue(node.getLabel());
          bc.setEntitiesList(nd);
   
          BooleanPointValues bpv = new BooleanPointValues();
          bpv.addPointValue(true);
          bpv.addPointValue(true);
          
          // Displacement
          IVector displacement = stp.getBoundaryDisplacement(e.getAnalysisModel(), def, node.getPoint(), center);
          
//          PointValues stateVar = node.getNodeValues(Node.STATE_VARIABLE);
//          displacement.setElement(0, displacement.getElement(0)-stateVar.getDoublePointValue(0));
//          displacement.setElement(1, displacement.getElement(1)-stateVar.getDoublePointValue(1));
          
          DoublePointValues dpv = new DoublePointValues();
          for(int i = 0; i < displacement.getSize(); i++) {
            dpv.addPointValue(displacement.getElement(i));
          }
          
          bc.setPrescribedValues(dpv);
          bc.setAffectedDofs(bpv);
          
          conditions.addStateVarBc(bc);
          
          aux = aux + 1 ;
        }
        
        // StateVariableBoundaryConditionCombination
        StateVariableBoundaryConditionCombination stateVarBcComb = new StateVariableBoundaryConditionCombination();
        stateVarBcComb.setLabel("1");
        stateVarBcComb.setConfictSolutionStrategy("REPLACE_STRATEGY");
        
        StateVariableBoundaryCondition stateVarBc;
        
        ListIterator<StateVariableBoundaryCondition> bcs = conditions.getStateVarBcs().listIterator();
        
        while(bcs.hasNext()) {
          stateVarBc = bcs.next();
          // StateVariableBoundaryConditionCase
          StateVariableBoundaryConditionCase stateVarBcCase = new StateVariableBoundaryConditionCase();
          stateVarBcCase.setStateVariableBoundaryCondition(stateVarBc);
          stateVarBcCase.setIsIncremental(false);
          stateVarBcCase.setScalarFunction(this.getDataManager().getModel().getScalarFunction("Function-1.0"));
          stateVarBcComb.add(stateVarBcCase);
        }
        
        conditions.addStateVarBcCombination(stateVarBcComb);
        
        stp.applyStateVarBoundaryCondition(microModel, stateVarBcComb);
        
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

        //Reset (conferir, acho que deve voltar para último ponto de equilíbrio)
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
  
//  private void runMicroscaleModels() {
//    MultiscaleDataManager dm = this.getDataManager();
//    Model model = dm.getModel();
//    for(Element e : model.getElementsList()) {
//      for(Degeneration dg : e.getDegenerations()) {
//        String key = dg.getLabel();
//        StaticEquilibriumPath solution = (StaticEquilibriumPath) this.getSolution(key);
//        solveModel(solution);
//      }
//    }
//  }
  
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
  
  private void solveModel(StaticEquilibriumPath solution) {
    try {
      var step = solution.getStep();
      step.setProportionalLoad(new IVector(step.getAssembler().getSizeOfXu()));
      step.setConstantLoad(new IVector(step.getAssembler().getSizeOfXu()));
      step.setIterativeStrategy(new LoadControl());
      var st = ((StaticEquilibriumPath)this.getSolution()).getStep().getSolverType();
      step.setSolverType(st);
      step.getAssembler().setXp();
      //step.setConvType((byte)2);
      step.execute();
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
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
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).init();
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).residue();

      //Converge displacement
      ((PhaseFieldStandardNewtonRaphsonStaggeredSolver) step).convergeDisplacements();
      
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  private void solvePhaseField(StaticEquilibriumPath solution) {
    try {
      var step = solution.getStep();
      //step.setProportionalLoad(new IVector(step.getAssembler().getSizeOfXu()));
      //step.setConstantLoad(new IVector(step.getAssembler().getSizeOfXu()));
      //step.setIterativeStrategy(new LoadControl());
      //var st = ((StaticEquilibriumPath)this.getSolution()).getStep().getSolverType();
      //step.setSolverType(st);
      //step.getAssembler().setXp();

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
  
  private void upscale() {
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
          IMatrix c = stp.getHomogenizedConstitutiveMatrix(microModel, solution);
          IMatrix pfC = stp.getHomogenizedPfConstitutiveMatrix(microModel, solution);
          IVector stress = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldStaggeredConstitutiveModel.STRESS);
          double dwdphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEScalar(microModel, PhaseFieldStaggeredConstitutiveModel.DW_DPHI);
          
          IPoint3d center = this.getDataManager().getModelCenter(key);
          IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRveDwDnablaPhiVector(microModel, center);
                    
          cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, stress);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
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
          //IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI);
          
          cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, stress);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);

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
          //IVector dwdnablaphi = SinglePhysicsMultiscaleSetuper.getHomogenizedRVEVector(microModel, PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI);
         
          cv.put(PhaseFieldMacroscaleConstitutiveModel.PF_CONSTITUTIVE_MATRIX, pfC);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, dwdphi);
          cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, dwdnablaphi);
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
      generateOutput(dataManager.getModel(), solution, solution.getLoadCombination()); 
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
  
  private void updateMicroscaleModels() {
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
  
  private void setLastEquilibriumPfValues() {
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
  
  private void setLastEquilibriumDpValues() {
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

}