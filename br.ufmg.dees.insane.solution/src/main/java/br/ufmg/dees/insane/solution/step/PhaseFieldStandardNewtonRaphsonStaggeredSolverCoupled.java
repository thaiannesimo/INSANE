package br.ufmg.dees.insane.solution.step;

import br.ufmg.dees.insane.assembler.PhaseFieldAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssembler;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.CoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssembler;
import br.ufmg.dees.insane.assembler.coupledmeshfreefem.PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssembler;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.PhaseFieldStaggeredConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmFixedScPlaneStressFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.coupledmodel.CoupledSmoothedPimMeshfreeFemModel;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

import java.util.HashMap;
import java.util.Iterator;

/**
 * A class defining a Standard Newton-Raphson for coupled meshfree-fem with localization analysis and phase-field models.
 * @author Larissa Novelli
 * @since November 2021
 */
public class PhaseFieldStandardNewtonRaphsonStaggeredSolverCoupled extends PhaseFieldStandardNewtonRaphsonStaggeredSolver {
  
  private static final long serialVersionUID = 1L;
    
  /**
     * Constructor method.
     */
  public PhaseFieldStandardNewtonRaphsonStaggeredSolverCoupled() {
    this.globalTolerance = -1;
    PhaseFieldStaggeredConstitutiveModel.historicSolver = true;
  }
    
  @Override
  public void execute() throws Exception {
      
    this.init();
    this.setPredictorState();
    currentGlobalIteration = 1;
      
    boolean aux1 = false;
    boolean aux2 = false;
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
      if (!bothConvergence) {
        currentGlobalIteration++;
      } else {
    
        // verify if model will be changed. This verification is performed one time in the step
        if (!this.checkModelChange() && !aux1) {
          ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).updateCoupledSmoothedModel();
          aux2 = true;
        }
        
        // verify if need a new refinement
        if (aux1) {
          // verification
          // metodo que analisa se irá precisar de um novo refinamento retorna variavel booleana true
          boolean refine = true;
          
          if (refine) {
            ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).updateCoupledSmoothedModel();
            aux2 = true;
          }
        }
    
        // update nodes equations and resizes vectors if new nodes are added
        if (this.checkModelChange() && aux2) {
          if (this.addedNewNodesInTheModel()) {
            this.updateEquationsAndResizeVectorsDueNewNodes();
          } else if (this.assembler instanceof PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) {
            ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDs();
            ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDsPf();
          }
          aux1 = true;
          aux2 = false;
          currentGlobalIteration++;
          this.convResult = false;
          this.adjustingConstitutiveVariables();
        } else {
          convResult = true;
          //currentGlobalIteration = 1;
          return;
        }
      }
    }
    if (!bothConvergence) {
      convResult = false;
    }
  }
  
  
  private boolean checkModelChange() {
    return ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isSubstitutionRealized() || ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isRefined();
  }
  
  private boolean addedNewNodesInTheModel() {
    return ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isConvertIntegrationPoint() || ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).isRefined();
  }
    
  /**
   * Update the equation values of the new nodes
   */
  private void updateEquationsAndResizeVectorsDueNewNodes() {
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
      } else {
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssembler) this.assembler).getFemAssembler().setSizeOfX(this.assembler.getSizeOfX());
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssembler) this.assembler).getFemAssembler().setSizeOfXu(this.assembler.getSizeOfXu());
        ((PhaseFieldFemAssembler) ((PhaseFieldCoupledSmoothedMeshfreeFemAssembler) this.assembler).getFemAssembler()).setSizeOfXufi(((PhaseFieldCoupledSmoothedMeshfreeFemAssembler) this.assembler).getSizeOfXufi());
      }  
        
      IVector currentP = this.getProportionalLoad();
      IVector newP = new IVector(this.assembler.getSizeOfXu());
      newP.add2(currentP, 0);
      this.setProportionalLoad(newP);
    
      x = this.assembler.getXu();
      initialX = x;
    
      IVector currentDx = this.getDx();
      IVector newDx = new IVector(this.assembler.getSizeOfXu());
      newDx.add2(currentDx, 0);
      this.setDx(newDx);
    
      IVector currentDxp = this.getDxp();
      IVector newDxp = new IVector(this.assembler.getSizeOfXu());
      newDxp.add2(currentDxp, 0);
      this.setDxp(newDxp);
    
      IVector currentDxq = this.getDxq();
      IVector newDxq = new IVector(this.assembler.getSizeOfXu());
      newDxq.add2(currentDxq, 0);
      this.setDxq(newDxq);
    
      IVector currentR = this.getR();
      IVector newR = new IVector(this.assembler.getSizeOfXu());
      newR.add2(currentR, 0);
      this.setR(newR);
    
      IVector currentF = this.getF();
      IVector newF = new IVector(this.assembler.getSizeOfXu());
      newF.add2(currentF, 0);
      this.setF(newF);
    
      IVector currentQ = this.getQ();
      IVector newQ = new IVector(this.assembler.getSizeOfXu());
      newQ.add2(currentQ, 0);
      this.setQ(newQ);
      
      xFi = ((PhaseFieldAssembler) assembler).getXufi();
      initialXFi = xFi;
        
      if (this.assembler instanceof PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) {
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDs();
        ((PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse) this.assembler).setSparseDsPf();
      }
    }
  }
  
  /**
   * This method adjust the constitutive variables based on larger damage between mapped and computed constitutive variables.
   */
  @SuppressWarnings("unchecked")
  private void adjustingConstitutiveVariables() {
    // Vector of string with the damage variable label    
    String[] pFKey = {PhaseFieldStaggeredConstitutiveModel.PHI};
        
    for (IntegrationDomain intDom : ((CoupledSmoothedPimMeshfreeFemModel) this.assembler.getModel()).getIntegrationDomains()) {
      Representation rep = ((SmoothingDomain) intDom).getDg().getRepresentation();
      HashMap<Object, Object> computed = rep.getConstitutiveVariables();
      HashMap<Object, Object> mapped = rep.getMappedConstitutiveVariables();
      boolean aux = false;
      for (String pF : pFKey) {
        if (rep.constitutiveContainsKey(pF)) {
          rep.setConstitutiveVariables((HashMap<Object, Object>) mapped.clone());
          mapped.clear();
          aux = true;
          break;
        } 
        
        if (!aux) {
          System.out.println("Necessary to include the damage variable for the respective constitutive model!!!");
        }
      }
    }
  }

  
}
