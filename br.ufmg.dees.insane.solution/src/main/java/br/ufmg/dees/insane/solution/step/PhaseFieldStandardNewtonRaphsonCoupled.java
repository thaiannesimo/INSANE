package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.Iterator;

/**
 * A class defining a Standard Newton-Raphson for coupled meshfree-fem with localization analysis and phase-field models.
 * @author Larissa Novelli
 * @since November 2021
 */
public class PhaseFieldStandardNewtonRaphsonCoupled extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {
  
  private static final long serialVersionUID = 1L;
  
  public PhaseFieldStandardNewtonRaphsonCoupled() {
    this.globalTolerance = -1;
    PhaseFieldStaggeredConstitutiveModel.historicSolver = true;
  }
  
  @Override
  public void execute() throws Exception {
    
    this.updateNewNodes();
    
    this.init();
    this.setPredictorState();
    currentGlobalIteration = 1;
    
    for (int i = 0; i < numMaxIterations; i++) {
      //Converge displacement
      this.convergeDisplacements();
      if (!convResultDisp) {
        convResult = false;
        break;
      }
      
      //Converge phase-field
      this.convergePhaseField();
      if (!convResultFi) {
        convResult = false;
        break;
      }
      
      //Verify the global convergence
      this.residue();
      this.getXpAndXq();
      this.assignStepState(is.getCorrector());
      this.setBothConvergence();
      currentGlobalIteration++;
      if (bothConvergence) {
        convResult = true;
        currentGlobalIteration = 1;
        return;
      }
    }
    if (!bothConvergence) {
      convResult = false;
    }
  }
  
  /**
   * Update the equation values of the new nodes
   */
  private void updateNewNodes() {
    if (((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isSubstitutionRealized() 
        && ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isConvertIntegrationPoint() 
        || ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isRefined()) {
      
      // Total number of new equations
      int numberOfNewEquations = 0;
      
      // Total number of equations Xu
      int eqValueXu = this.assembler.getSizeOfXu();
      Iterator<Node> nodeIterator = ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).getNewNodesList().iterator();
      while (nodeIterator.hasNext()) {
        Node node = (Node) nodeIterator.next();
        IntPointValues equations = new IntPointValues();
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          eqValueXu ++;
          equations.addPointValue(eqValueXu);
          numberOfNewEquations ++;
        }
        node.setNodeValues(Node.EQUATIONS, equations);
      }
      this.assembler.setSizeOfXu(eqValueXu);
      
      // Total number of equations XuFi
      int eqValueXuFi = ((PhaseFieldSmoothedMeshfreeAssembler) this.assembler).getSizeOfXufi();
      Iterator<Node> nodeIteratorPf = ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).getNewNodesList().iterator();
      while (nodeIteratorPf.hasNext()) {
        Node node = (Node) nodeIteratorPf.next();        
        eqValueXuFi ++;       
        numberOfNewEquations ++;
        node.getNodeValues(Node.ADDITIONAL_EQUATIONS).setPointValueAsInt(0, eqValueXuFi);
      }
      ((PhaseFieldSmoothedMeshfreeAssembler) this.assembler).setSizeOfXufi(eqValueXuFi);
      
      this.assembler.setSizeOfX(this.assembler.getSizeOfX() + numberOfNewEquations);
      
      if (this.assembler instanceof PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) {
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).getFemAssembler().setSizeOfX(this.assembler.getSizeOfX());
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).getFemAssembler().setSizeOfXu(this.assembler.getSizeOfXu());
        ((PhaseFieldFemAssemblerSparse) ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).getFemAssembler()).setSizeOfXufi(((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).getSizeOfXufi());
      } 
      
      IVector currentP = this.getProportionalLoad();
      IVector newP = new IVector(this.assembler.getSizeOfXu());
      newP.add2(currentP, 0);
      this.setProportionalLoad(newP);
      
      if (this.assembler instanceof PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) {
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDs();
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDsPf();
      }
    }
  }
  
  
}
