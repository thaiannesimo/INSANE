package br.ufmg.dees.insane.assembler.coupledmeshfreefem;

import br.ufmg.dees.insane.assembler.FemAssembler;
import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.PhaseFieldFemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.PhaseFieldSmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class responsible to assembly the system of equations for coupled models 
 * that use meshfree and finite element methods.
 * 
 * @author Larissa Novelli
 * @since August 2021
 */
public class PhaseFieldCoupledSmoothedMeshfreeFemAssemblerSparse extends PhaseFieldSmoothedMeshfreeAssemblerSparse {
  
  private static final long serialVersionUID = 1L;
  
  private PhaseFieldFemAssemblerSparse femAssembler = new PhaseFieldFemAssemblerSparse(); 
  
  @Override
  public IMatrix getCuu() throws Exception {
    SparseMatrix cuu = (SparseMatrix) this.femAssembler.getCuu();
    cuu.add((SparseMatrix) super.getCuu());
    return cuu;
  }
  
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    SparseMatrix incCuu = (SparseMatrix) this.femAssembler.getIncrementalCuu();
    incCuu.add((SparseMatrix) super.getIncrementalCuu());
    return incCuu;
  }
  
  @Override
  public IMatrix getTotalCuu() throws Exception {
    SparseMatrix totalCuu = (SparseMatrix) this.femAssembler.getTotalCuu();
    totalCuu.add((SparseMatrix) super.getTotalCuu());
    return totalCuu;
  }
  
  @Override
  public IMatrix getPfIncrementalCuu() throws Exception {
    SparseMatrix incPfCuu = (SparseMatrix) this.femAssembler.getPfIncrementalCuu();
    incPfCuu.add((SparseMatrix) super.getPfIncrementalCuu());
    return incPfCuu;
  }
  
  @Override
  public IVector getFp() throws Exception {
    IVector fp = this.femAssembler.getFp();
    fp.add(super.getFp());
    return fp;
  }
  
  @Override
  public IVector getPfFp() throws Exception {
    IVector pFfp = this.femAssembler.getPfFp();
    pFfp.add(super.getPfFp());
    return pFfp;
  }
  
  /**
   * Sets the Sparse Data Structure (SDS).
   */
  public void setSparseDs() {

    // Auxiliary variables
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel())
        .getIntegrationDomains().listIterator();
    int n = this.getSizeOfXu(); // number of equations
    int[] equations;
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    int nnz = 0; // Number of non zeros
    Element e; // auxiliary
    int[] elmEqs; // Element's equation numbers

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    while (smoothingDomains.hasNext()) {
      SmoothingDomain smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      equations = this.getSupportDomainEquations(sd);
      nd = equations.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = equations[i];
        for (int j = 0; j < nd; j++) {
          b = equations[j];
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while

    ListIterator<Element> elements = this.getModel().getElementsList().listIterator();    
    // Loop over elements' DOF's
    while (elements.hasNext()) {
      e = elements.next();
      elmEqs = this.getElementEquations(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while
    
    super.setAi(new int[nnz]); // Row pointers of the sparse data structure
    super.setAp(new int[n + 1]); // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        super.getAi()[count] = graph.get(i).pollFirst();
        count++;
      }
      super.getAp()[i + 1] = count;
    }

    this.femAssembler.setAi(this.getAi());
    this.femAssembler.setAp(this.getAp());
    
    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    //System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    //System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    //System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    //System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    //System.out.printf("%6d\n\n", n);
    //System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    //System.out.printf("%6d\n\n", (n * n));
    //System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    //System.out.printf("%6d\n\n", nnz);
    //System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    //System.out.printf("%6.1f\n\n", ratio);
  }
  
  /**
   * Numbers the equations of an Element.
   * 
   * <p><b><i>Method numberNodeEquations() must have been previously
   * called.</i></b>
   * 
   * <p>Positive numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * @see #numberNodeEquations
   * @param e The element
   * @return The element's equations
   */
  protected int[] getElementEquations(Element e) {
    int[] equations = new int[e.getNumberOfDegreesOfFreedom()];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      int nDof = node.getDofLables().getSize();
      for (int j = 0; j < nDof; j++) {
        if (nDof == this.getModel().getGlobalAnalysisModel().getNumberOfDof(1)) {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(node.getGlobalDofIndexes().getIntPointValue(j));
        } else {
          equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
        }
      }
      i += nDof;
    }
    return equations;
  }
  
  /**
   * Sets the Sparse Data Structure (SDS).
   */
  public void setSparseDsPf() {

    // Auxiliary variables
    ListIterator<IntegrationDomain> smoothingDomains = ((MeshfreeModel) this.getModel())
        .getIntegrationDomains().listIterator();
    int n = this.getSizeOfXufi(); // number of equations
    int[] equations;
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    int nnz = 0; // Number of non zeros
    Element e; // auxiliary
    int[] elmEqs; // Element's equation numbers

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over elements' DOF's
    while (smoothingDomains.hasNext()) {
      SmoothingDomain smoothingDomain = (SmoothingDomain) smoothingDomains.next();
      SupportDomain sd = (SupportDomain) smoothingDomain.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
      equations = this.getPfSupportDomainEquations(sd);
      nd = equations.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = equations[i];
        for (int j = 0; j < nd; j++) {
          b = equations[j];
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while
    
    Iterator<Element> elements = this.getModel().getElementsList().iterator();
    
    // Loop over elements' DOF's
    while (elements.hasNext()) {
      e = elements.next();
      elmEqs = this.getPfElementEquations(e);
      nd = elmEqs.length;
      // Loop over element's equations
      for (int i = 0; i < nd; i++) {
        a = elmEqs[i];
        for (int j = 0; j < nd; j++) {
          b = elmEqs[j];
          if (a > 0 && b > 0) {
            if (graph.get(a - 1).add(b - 1)) { // equation a couples to unknown b (or vice-versa)
              nnz++; // counts only if it's a new coupling
            }
          } // end if
        } // end for j
      } // end for i
    } // end while

    super.setAiPf(new int[nnz]); // Row pointers of the sparse data structure
    super.setApPf(new int[n + 1]); // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        super.getAiPf()[count] = graph.get(i).pollFirst();
        count++;
      }
      super.getApPf()[i + 1] = count;
    }
    
    this.femAssembler.setAiPf(this.getAiPf());
    this.femAssembler.setApPf(this.getApPf());

    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    //System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    //System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    //System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    //System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    //System.out.printf("%6d\n\n", n);
    //System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    //System.out.printf("%6d\n\n", (n * n));
    //System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    //System.out.printf("%6d\n\n", nnz);
    //System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    //System.out.printf("%6.1f\n\n", ratio);

  }
  
  /**
   * Used to get the element equations referring to phase-field dof labels.
   * @param e Element
   * @return int array with phase-field element equations.
   */
  protected int[] getPfElementEquations(Element e) {
    int numberOfNodes = e.getIncidence().size();
    int[] equations = new int[numberOfNodes];
    ElementNode node;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      equations[i] = node.getNodeValues(Node.ADDITIONAL_EQUATIONS).getIntPointValue(0);
      i += 1;
    }
    return equations;
  }
  
  @Override
  public void init() {
    this.initAditionalKeys();
    this.getModel().init();
    this.numberEquations();
    this.femAssembler.setModel(this.getModel());
    this.femAssembler.setSizeOfX(this.getSizeOfX());
    this.femAssembler.setSizeOfXp(this.getSizeOfXp());
    this.femAssembler.setSizeOfXu(this.getSizeOfXu());
    this.femAssembler.setSizeOfXpfi(this.getSizeOfXpfi());
    this.femAssembler.setSizeOfXufi(this.getSizeOfXufi());
    this.setSparseDs();
    this.setSparseDsPf();
    this.initLoading();
  }
  
  public FemAssembler getFemAssembler() {
    return femAssembler;
  }

  public void setFemAssembler(PhaseFieldFemAssemblerSparse femAssembler) {
    this.femAssembler = femAssembler;
  }
  
  public IVector getPressureLoad() throws Exception {
    IVector pressureLoad = this.femAssembler.getPressureLoad();
    pressureLoad.add(super.getPressureLoad());
       
    //IVector pressureLoad = super.getPressureLoad();
    return pressureLoad;
  }
  
  public void setPressureLoadValue(Double value) throws Exception {
    this.femAssembler.setPressureLoadValue(value);
    ((PhaseFieldPhysicallyNonLinearSmoothedPimPressureLoad) this.getModel().getProblemDriver()).setPressureLoadValue(value);
  }
  
  public IVector getSelfWeight() throws Exception {
    IVector selfWeight = this.femAssembler.getSelfWeight();
    selfWeight.add(super.getSelfWeight());
       
    //IVector pressureLoad = super.getPressureLoad();
    return selfWeight;
  }

}
