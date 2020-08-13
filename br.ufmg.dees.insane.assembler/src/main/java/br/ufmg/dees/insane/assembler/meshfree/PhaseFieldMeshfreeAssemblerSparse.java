package br.ufmg.dees.insane.assembler.meshfree;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.TreeSet;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.problemdriver.PhaseFieldPhysicallyNonLinearMeshfree;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

/**
 * This class represents a Phase Field Meshfree Assembler using Suit Sparse solution.
 * @author Larissa Novelli
 * @since August, 2020
 *
 */
public class PhaseFieldMeshfreeAssemblerSparse extends PhaseFieldMeshfreeAssembler {
  
  /**
   * Row pointers of the sparse data structure.
   */
  private int[] ai;

  /**
   * Columns pointers of the sparse data structure.
   */
  private int[] ap;

  /**
   * The row pointers of the sparse data structure.
   * @return ai An int[nnz] vector.
   */
  public int[] getAi() {
    return ai;
  }

  /**
   * The row pointers of the sparse data structure.
   * @param ai An int[nnz] vector to set.
   */
  public void setAi(int[] ai) {
    this.ai = ai;
  }

  /**
   * The column pointers of the sparse data structure.
   * @return ap An int[n+1] vector.
   */
  public int[] getAp() {
    return ap;
  }

  /**
   * Sets the column pointers of the sparse data structure.
   * @param ap An int[n+1] vector to set.
   */
  public void setAp(int[] ap) {
    this.ap = ap;
  }
  
  /**
   * Row pointers of the sparse data structure.
   */
  private int[] aiPf;

  /**
   * Columns pointers of the sparse data structure.
   */
  private int[] apPf;

  /**
   * The row pointers of the sparse data structure.
   * @return ai AnPf int[nnz] vector.
   */
  public int[] getAiPf() {
    return aiPf;
  }

  /**
   * The row pointers of the sparse data structure.
   * @param ai AnPf int[nnz] vector to set.
   */
  public void setAiPf(int[] aiPf) {
    this.aiPf = aiPf;
  }

  /**
   * The column pointers of the sparse data structure.
   * @return ap AnPf int[n+1] vector.
   */
  public int[] getApPf() {
    return apPf;
  }

  /**
   * Sets the column pointers of the sparse data structure.
   * @param ap AnPf int[n+1] vector to set.
   */
  public void setApPf(int[] apPf) {
    this.apPf = apPf;
  }
  
  
  @Override
  public IMatrix getCuu() throws Exception {
    //Inizialization of the stiffness matrix
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    //The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel())
        .getIntegrationDomains().listIterator();
    IntegrationDomain intDom;

    //Loop over the quadrature domains
    while (integrationDomains.hasNext()) {
      intDom = integrationDomains.next();

      //The list of integration cells
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      IntegrationCell intCell;
      while (intCells.hasNext()) {
        intCell = intCells.next();

        //The list of integration points/support domains
        ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
        SupportDomain sd;
        while (degenerations.hasNext()) {
          sd = (SupportDomain) degenerations.next().getMeshFreeValues()
              .get(Degeneration.SUPPORT_DOMAIN);

          //The equations of the nodes of this support domain
          int[] redEquations = this.getSupportDomainEquations(sd);
          //The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getC();
          //Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) 
                    + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } //End degenerations loop
      } //End integration cells loop
    } //End quadrature domains loop

    /*
     * Getting the contribution to the stiffness matrix of the nodal stiffness
     */
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    Node node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) 
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    return kr;
  }
  
  
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
  
    //Inizialization of the stiffness matrix
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    //The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel())
        .getIntegrationDomains().listIterator();
    IntegrationDomain intDom;

    //Loop over the quadrature domains
    while (integrationDomains.hasNext()) {
      intDom = integrationDomains.next();

      //The list of integration cells
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      IntegrationCell intCell;
      while (intCells.hasNext()) {
        intCell = intCells.next();

        //The list of integration points/support domains
        ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
        SupportDomain sd;
        while (degenerations.hasNext()) {
          sd = (SupportDomain) degenerations.next().getMeshFreeValues()
              .get(Degeneration.SUPPORT_DOMAIN);

          //The equations of the nodes of this support domain
          int[] redEquations = this.getSupportDomainEquations(sd);
          //The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getIncrementalC();
          //Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) 
                    + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } //End degenerations loop
      } //End integration cells loop
    } //End quadrature domains loop

    /*
     * Getting the contribution to the stiffness matrix of the nodal stiffness
     */
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    Node node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) 
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    return kr;
  }
  
  
  @Override
  public IMatrix getTotalCuu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new SparseMatrix(this.getAp(), this.getAi());

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    //The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel())
        .getIntegrationDomains().listIterator();
    IntegrationDomain intDom;

    //Loop over the quadrature domains
    while (integrationDomains.hasNext()) {
      intDom = integrationDomains.next();

      //The list of integration cells
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      IntegrationCell intCell;
      while (intCells.hasNext()) {
        intCell = intCells.next();

        //The list of integration points/support domains
        ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
        SupportDomain sd;
        while (degenerations.hasNext()) {
          sd = (SupportDomain) degenerations.next().getMeshFreeValues()
              .get(Degeneration.SUPPORT_DOMAIN);

          //The equations of the nodes of this support domain
          int[] redEquations = this.getSupportDomainEquations(sd);
          //The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getTotalC();
          //Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) 
                    + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } //End degenerations loop
      } //End integration cells loop
    } //End quadrature domains loop

    /*
     * Getting the contribution to the stiffness matrix of the nodal stiffness
     */
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    Node node;
    while (nodes.hasNext()) {
      node = nodes.next();
      if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          int pos = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (pos > 0) {
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) 
                + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    return kr;
  }
  
  
  /**
   * Mounts the incremental phase field stiffness matrix for a staggered solver.
   * @return Phase-field incremental Cuu.
   * @throws Exception
   */
  public IMatrix getPfIncrementalCuu() throws Exception {
    
    
    // Inizialization of the stiffness matrix
    IMatrix kr = new SparseMatrix(this.getApPf(), this.getAiPf());

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    IntegrationDomain intDom;

    // Loop over the quadrature domains
    while (integrationDomains.hasNext()) {
      intDom = integrationDomains.next();

      // The list of integration cells
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      IntegrationCell intCell;
      while (intCells.hasNext()) {
        intCell = intCells.next();

        // The list of integration points/support domains
        ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
        SupportDomain sd;
        while (degenerations.hasNext()) {
          sd = (SupportDomain) degenerations.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

          // The equations of the nodes of this support domain
          int[] redEquations = this.getPfSupportDomainEquations(sd); 
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = ((PhaseFieldPhysicallyNonLinearMeshfree) sd.getProblemDriver()).getPfIncrementalC(sd, intCell);   
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < redEquations.length; i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < redEquations.length; j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop
    
    return kr;    
  }
  
  /**
   * Sets the Sparse Data Structure (SDS).
   */
  private void setSparseDs() {

    int n = this.getSizeOfXu(); // number of equations
    int[] equations;
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    int nnz = 0; // Number of non zeros

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over support domains DOFs
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    while (integrationDomains.hasNext()) {
      IntegrationDomain integrationDomain = integrationDomains.next();
      ListIterator<IntegrationCell> integrationCells = integrationDomain.getIntegrationCells().listIterator();
      while (integrationCells.hasNext()) {
        IntegrationCell integrationCell = integrationCells.next();
        ListIterator<Degeneration> degenerations = integrationCell.getDegenerations().listIterator();
        while (degenerations.hasNext()) {
          Degeneration degeneration = degenerations.next();
          SupportDomain supportDomain = (SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
          equations = this.getSupportDomainEquations(supportDomain);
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
        }
      }
    }

    ai = new int[nnz]; // Row pointers of the sparse data structure
    ap = new int[n + 1]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        ai[count] = graph.get(i).pollFirst();
        count++;
      }
      ap[i + 1] = count;
    }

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
   * Sets the Sparse Data Structure (SDS).
   */
  private void setSparseDsPf() {

    int n = this.getSizeOfXufi(); // number of equations
    int[] equations;
    int nd; // Number of equations
    int a;
    int b; // auxiliary variables holding equations numbers
    int nnz = 0; // Number of non zeros

    // An entry in this array list refers to a column, which stores the number
    // all equations related to it.
    ArrayList<TreeSet<Integer>> graph = new ArrayList<TreeSet<Integer>>(n);

    // Init each row with a new Tree Set. A tree is a dynamic data structure
    // which avoids inserting repeated elements.
    for (int i = 0; i < n; i++) {
      graph.add(i, new TreeSet<Integer>());
    }

    // Loop over support domains DOFs
    ListIterator<IntegrationDomain> integrationDomains = ((MeshfreeModel) this.getModel()).getIntegrationDomains().listIterator();
    while (integrationDomains.hasNext()) {
      IntegrationDomain integrationDomain = integrationDomains.next();
      ListIterator<IntegrationCell> integrationCells = integrationDomain.getIntegrationCells().listIterator();
      while (integrationCells.hasNext()) {
        IntegrationCell integrationCell = integrationCells.next();
        ListIterator<Degeneration> degenerations = integrationCell.getDegenerations().listIterator();
        while (degenerations.hasNext()) {
          Degeneration degeneration = degenerations.next();
          SupportDomain supportDomain = (SupportDomain) degeneration.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
          equations = this.getPfSupportDomainEquations(supportDomain);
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
        }
      }
    }

    aiPf = new int[nnz]; // Row pointers of the sparse data structure
    apPf = new int[n + 1]; // Column pointers of the sparse data structure

    int count = 0; // counter
    // Loop over equations to build vectors Ap and Ai of the SDS
    for (int i = 0; i < n; i++) {
      // Copy the list of unknowns coupled to equation i
      while (!graph.get(i).isEmpty()) {
        aiPf[count] = graph.get(i).pollFirst();
        count++;
      }
      apPf[i + 1] = count;
    }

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
   
  
  @Override
  public void initEquations() {
    this.setSizeOfX(0);
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    this.setSizeOfXufi(0);
    this.setSizeOfXpfi(0);
    Node node;
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      IntPointValues ipv = new IntPointValues();
      node = nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        ipv.addPointValue(0);
      }
      node.setNodeValues(Node.EQUATIONS, ipv);
    }
  }
  
  @Override
  public void init() {
    this.initAditionalKeys();
    this.getModel().init();
    this.numberEquations();
    this.setSparseDs();
    this.setSparseDsPf();
    this.initLoading();
  }
  

}
