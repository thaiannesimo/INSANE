package br.ufmg.dees.insane.simulationmanager;

import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldMacroscaleConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.simulationmanager.datamanager.MultiscaleDataManager;
import br.ufmg.dees.insane.simulationmanager.setuper.SinglePhysicsMultiscaleSetuper;
import br.ufmg.dees.insane.solution.Solution;
import br.ufmg.dees.insane.solution.StaticEquilibriumPath;
import br.ufmg.dees.insane.solution.step.PhaseFieldStandardNewtonRaphsonStaggeredSolver;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Observable;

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
        this.dataManager.setAssembler(this.getSolution(key).getAssembler());
        initHomogenizedVariables(dg, model,this.getSolution(key));
      }
    }   
  }
  
  private void initHomogenizedVariables(Degeneration dg, Model microModel, Solution microSolution) {
    try {
      HashMap<Object,Object> cv = dg.getRepresentation().getConstitutiveVariables();
      SinglePhysicsMultiscaleSetuper setuper = this.getSetuper();
      IMatrix c = setuper.getHomogenizedConstitutiveMatrix(microModel,microSolution);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.CONSTITUTIVE_MATRIX, c);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.STRESS, new IVector(microModel.getGlobalAnalysisModel().getNumberOfDualInternalVariables()));
      cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DNABLAPHI, 0.0);
      cv.put(PhaseFieldMacroscaleConstitutiveModel.DW_DPHI, 0.0);
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
  }
  
  private void downscale() {
    MultiscaleDataManager dm = this.getDataManager();
    SinglePhysicsMultiscaleSetuper stp = this.getSetuper();
    Model macroModel = dm.getModel();
    for(Element e : macroModel.getElementsList()) {
      for(Degeneration dg : e.getDegenerations()) {
        Model microModel = dm.getMicroscaleModel(dg.getLabel());
        
        stp.applyBoundaryConditions(macroModel, solution, null, SETUPER, DATA_MANAGER);
        
//        HashMap<Object, Object> cv = dg.getRepresentation().getConstitutiveVariables();
//        IVector def = (IVector)cv.get(PhaseFieldMacroscaleConstitutiveModel.STRAINS);
//        double phi = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI);
//        double phiX = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_X);
//        double phiY = (double) cv.get(PhaseFieldMacroscaleConstitutiveModel.PHI_Y);
//        IVector nablaPhi = new IVector(2);
//        nablaPhi.setElement(0, phiX);
//        nablaPhi.setElement(1, phiY);
//        IPoint3d center = dm.getModelCenter(dg.getLabel());
//        for(Node node : dm.getBoundaryNodes(dg.getLabel())) {
//          // Displacement
//          IVector displacement = stp.getBoundaryDisplacement(e.getAnalysisModel(), def, node.getPoint(), center);
//          PointValues nodeDisp = node.getNodeValues(Node.STATE_VARIABLE);
//          for(int i = 0; i < displacement.getSize(); i++) {
//            nodeDisp.setPointValueAsDouble(i, displacement.getElement(i));
//          }
//          
//          // Phase-Field
//          double nodePhi = stp.getBoundaryPhaseField(e.getAnalysisModel(), phi, nablaPhi, node, center);
//          PointValues nodePf = node.getNodeValues(Node.ADDITIONAL_STATE_VARIABLE);
//          nodePf.setPointValueAsDouble(0, nodePhi);
        //}
      }
    }
  }
  
  @Override
  public void update(Observable o, Object arg) {
    if (o instanceof Model) {
      if (fileSeq % filePrintInterval == 0) {
        generateOutput(dataManager.getModel(), solution, solution.getLoadCombination());
        fileSeq++;
      } else {
        fileSeq++;
      }
    } else if(o instanceof StaticEquilibriumPath && 
        ((PhaseFieldStandardNewtonRaphsonStaggeredSolver)(((StaticEquilibriumPath)o).getStep())).getBothConvergence()) {
      downscale();
      
        //setar deformações como deslocamentos no contorno do micromodelo
        //setar phase field e nabla_phi no contorno do micromodelo
        //rodar micromodelos
        //criar modelo da macroescala, estudar physically nonlinear, multiscale degeneration
        //setar os valores no modelo constitutivo da macroescala (tensão, Cuu, phase-field dual terms)

        //((SinglePhysicsMultiscaleSetuper) setuper).downscale();
        //IVector resp = ((SinglePhysicsMultiscaleSetuper) setuper).HomogenizeRVEVector(this.dataManager.getModel(), PhaseFieldStaggeredConstitutiveModel.STRAINS);
        //ArrayList<Node> boundary = ((SinglePhysicsMultiscaleSetuper) setuper).getBoundaryNodes(this.dataManager.getModel());
        System.out.println("Passar informações para microescala");
        System.out.println("Convergir modelo da microescala");
        System.out.println("Passando informações para a macroescala");
        System.out.println("Calculando residuo");
        System.out.println("Testando convergência global");
      }
    }

}
