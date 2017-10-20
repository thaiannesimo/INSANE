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

package br.ufmg.dees.insane.assembler.meshfree;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.TreeSet;

/**
 * The class {@link MeshfreeAssemblerSparse} represents an assembler for meshfree methods 
 * that use a sparse representation of the matrices composing the system.
 * 
 * @author Lapo Gori
 * @since october 2017
 *
 */
public class MeshfreeAssemblerSparse extends MeshfreeAssembler {

  private static final long serialVersionUID = 1L;
  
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
  
  @Override
  public void init() {
    this.getModel().init();
    this.numberEquations();
    this.setSparseDs();
    this.initLoading();
  }
  


}
