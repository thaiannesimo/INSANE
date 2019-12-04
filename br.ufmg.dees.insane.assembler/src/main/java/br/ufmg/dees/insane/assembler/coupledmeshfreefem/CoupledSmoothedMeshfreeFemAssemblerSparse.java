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

package br.ufmg.dees.insane.assembler.coupledmeshfreefem;

import br.ufmg.dees.insane.assembler.FemAssemblerSparse;
import br.ufmg.dees.insane.assembler.meshfree.SmoothedMeshfreeAssemblerSparse;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * A class responsible to assembly the system of equations for coupled models 
 * that use meshfree and finite element methods.
 * 
 * @author Samir Silva Saliba
 * @since December 2019
 */

public class CoupledSmoothedMeshfreeFemAssemblerSparse  extends SmoothedMeshfreeAssemblerSparse {
  
  private static final long serialVersionUID = 1L;
  
  private FemAssemblerSparse fas = new FemAssemblerSparse();
  
  @Override
  public IMatrix getCuu() throws Exception {
    SparseMatrix cuu = (SparseMatrix) this.fas.getCuu();
    cuu.add((SparseMatrix) super.getCuu());
    return cuu;
  }
  
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    SparseMatrix incCuu = (SparseMatrix) this.fas.getIncrementalCuu();
    incCuu.add((SparseMatrix) super.getIncrementalCuu());
    return incCuu;
  }
  
  @Override
  public IMatrix getTotalCuu() throws Exception {
    SparseMatrix totalCuu = (SparseMatrix) this.fas.getTotalCuu();
    totalCuu.add((SparseMatrix) super.getTotalCuu());
    return totalCuu;
  }

  @Override
  public IVector getFp() throws Exception {
    IVector fp = this.fas.getFp();
    fp.add(super.getFp());
    return fp;
  }
  
  /**
   * Sets the Sparse Data Structure (SDS).
   */
  private void setSparseDs() {

    int n = this.getSizeOfXu(); // number of equations
    int[] equations;
    Element e; // auxiliary
    int[] elmEqs; // Element's equation numbers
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

    double ratio = (n + 1.0) * 4.0 + nnz * 12.0;
    ratio = ratio / (n * n * 8.0) * 100.0;
    System.out.printf("\n\n T O T A L   S Y S T E M   D A T A\n\n");
    System.out.printf("     NUMBER OF NODES . . . . . . . . . . . . . . . . (N) = ");
    System.out.printf("%6d\n\n", this.getModel().getNumberOfNodes());
    System.out.printf("     NUMBER OF EQUATIONS . . . . . . . . . . . . . (NEQ) = ");
    System.out.printf("%6d\n\n", n);
    System.out.printf("     FULL STORAGE. . . . . . . . . . . . . . (NEQ x NEQ) = ");
    System.out.printf("%6d\n\n", (n * n));
    System.out.printf("     NUMBER OF NON ZERO MATRIX ELEMENTS  . . . . . (NNZ) = ");
    System.out.printf("%6d\n\n", nnz);
    System.out.printf("     STORAGE RATIO . . . . . . . . . . . . . . . . . (%%) = ");
    System.out.printf("%6.1f\n\n", ratio);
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
  
  @Override
  public void init() {
    this.getModel().init();
    this.numberEquations();
    this.initLoading();
    this.fas.setModel(this.getModel());
    this.fas.setSizeOfX(this.getSizeOfX());
    this.fas.setSizeOfXp(this.getSizeOfXp());
    this.fas.setSizeOfXu(this.getSizeOfXu());
    this.setSparseDs();
    this.fas.setAi(this.getAi());
    this.fas.setAp(this.getAp());
  }
}
