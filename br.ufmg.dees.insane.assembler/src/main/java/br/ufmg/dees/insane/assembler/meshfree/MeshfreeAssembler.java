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

import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.discretevalues.DiscreteValues;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.values.PointValue;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;

/**
 * A class representing an assembler for a meshfree model equation Ax" + Bx' + Cx = R - F partitioned in the form <br>
 * <br>
 * | Auu | Aup | |X"u| | Buu | Bup | |X'u| | Cuu | Cup | |Xu| |Rp| |Fp| <br>
 * |--------|-------| |---| + |-------|-------| |---| + |-------|-------| |--| = |--| - |--| <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * 
 * <p>or, when using the Lagrange Multipliers Constraint Imposition Method:
 * 
 * <p>| Cuu | G | | Xu | |Rp | |Fp| <br>
 * |-------|-------| |-------| = |---| - |--| <br>
 * | G^T | 0 | |Lambda | |Qlm| |0 | <br>
 * .
 *
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class MeshfreeAssembler implements Assembler, Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * The model associated to this assembler.
   */
  private MeshfreeModel model;

  /**
   * The size of the vector Xu. It is the same of the number of unknown degrees of freedom of the model.
   */
  private int sizeOfXu;

  /**
   * The size of the vector X. It is the same of the number of total degrees of freedom of the model.
   */
  private int sizeOfX;

  /**
   * The size of the vector Xp. It is the same of the number of prescribed degrees of freedom of the model.
   */
  private int sizeOfXp;

  /**
   * Indicates if the equation system is singular or not.
   */
  private boolean isSingular = false;

  @Override
  public Model getModel() {
    return this.model;
  }

  @Override
  public void setModel(Model model) {
    this.model = (MeshfreeModel) model;
  }

  @Override
  public int getSizeOfX() {
    return this.sizeOfX;
  }

  @Override
  public void setSizeOfX(int a) {
    this.sizeOfX = a;
  }

  @Override
  public int getSizeOfXu() {
    return this.sizeOfXu;
  }

  @Override
  public void setSizeOfXu(int a) {
    this.sizeOfXu = a;
  }

  @Override
  public int getSizeOfXp() {
    return this.sizeOfXp;
  }

  @Override
  public void setSizeOfXp(int a) {
    this.sizeOfXp = a;
  }

  @Override
  public void setSingular(boolean a) {
    this.isSingular = a;
  }

  @Override
  public boolean isSingular() {
    return this.isSingular;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getA()
   */
  @Override
  public IMatrix getA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getApu()
   */
  @Override
  public IMatrix getApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getAup()
   */
  @Override
  public IMatrix getAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getApp()
   */
  @Override
  public IMatrix getApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getAuu()
   */
  @Override
  public IMatrix getAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getB()
   */
  @Override
  public IMatrix getB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBpu()
   */
  @Override
  public IMatrix getBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBup()
   */
  @Override
  public IMatrix getBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBpp()
   */
  @Override
  public IMatrix getBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getBuu()
   */
  @Override
  public IMatrix getBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getC() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix cuu = this.getCuu();
    for (int i = 0; i < cuu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cuu.getNumCol(); j++) {
        k.setElement(row, col, cuu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cup = this.getCup();
    row = 0;
    for (int i = 0; i < cup.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cup.getNumCol(); j++) {
        k.setElement(row, col, cup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpu = this.getCpu();
    row = cuu.getNumRow();
    for (int i = 0; i < cpu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cpu.getNumCol(); j++) {
        k.setElement(row, col, cpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpp = this.getCpp();
    row = cuu.getNumRow();
    for (int i = 0; i < cpp.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cpp.getNumCol(); j++) {
        k.setElement(row, col, cpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (k);
  }

  @Override
  public IMatrix getCpu() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXp, sizeOfXu);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA < 0 && coeffB > 0) {
                kr.setElement((-coeffA) - 1, coeffB - 1, kr.getElement((-coeffA) - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getCup() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXp);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB < 0) {
                kr.setElement(coeffA - 1, (-coeffB) - 1, kr.getElement(coeffA - 1, (-coeffB) - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getCpp() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXp, sizeOfXp);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA < 0 && coeffB < 0) {
                kr.setElement((-coeffA) - 1, (-coeffB) - 1, kr.getElement((-coeffA) - 1, (-coeffB) - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getCuu() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXu);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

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
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    return kr;
  }

  @Override
  public IVector getX() {
    IVector aux = new IVector(this.getSizeOfX());
    aux.zero();
    int cont = 0;
    IVector xu = this.getXu();
    for (int i = 0; i < this.getSizeOfXu(); i++) {
      aux.setElement(cont, xu.getElement(i));
      cont++;
    }
    IVector xp = this.getXp();
    for (int i = 0; i < this.getSizeOfXp(); i++) {
      aux.setElement(cont, xp.getElement(i));
      cont++;
    }
    return aux;
  }

  @Override
  public void setXu(IVector xu) {
    ListIterator<Node> nodes = this.model.getNodesList().listIterator();
    MeshfreeNode node;
    while (nodes.hasNext()) {
      node = (MeshfreeNode) nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
          node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(i, xu.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1));
        }
      }
    }
  }

  @Override
  public IVector getXu() {

    IVector aux = new IVector(this.getSizeOfXu());
    aux.zero();
    ListIterator<Node> nodes = model.getNodesList().listIterator();
    int k;
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      if (node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          k = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          if (k > 0) {
            aux.setElement(k - 1, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return aux;
  }

  @Override
  public void setXp() {

    ListIterator<Node> nodes = model.getNodesList().listIterator();
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE) && node.nodeValuesContainsKey(Node.STATE_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          double value = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) + node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i);
          ((DoublePointValues) node.getNodeValues(Node.STATE_VARIABLE)).setPointValueAsDouble(i, value);
        }
      }
    }
  }

  @Override
  public IVector getXp() {

    IVector pdv = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      // Storing nodes' equivalent DualVariable vector to model's prescribed X
      // vector
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        int a = node.getNodeValues(Node.EQUATIONS).getIntPointValue(i);
        if (a < 0) {
          if (node.nodeValuesContainsKey(Node.PRE_STATE_VARIABLE)) {
            pdv.setElement(-a - 1, node.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(i));
          } else {
            pdv.setElement(-a - 1, 0.0);
          }
        }
      }
    }
    return pdv;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getDerivedX()
   */
  @Override
  public IVector getDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#setDerivedXu(br.ufmg.dees.insane.util.linearalgebra.IVector)
   */
  @Override
  public void setDerivedXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getDerivedXu()
   */
  @Override
  public IVector getDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#setDerivedXp()
   */
  @Override
  public void setDerivedXp() {
    // TODO Auto-generated method stub

  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getDerivedXp()
   */
  @Override
  public IVector getDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getSecondDerivedX()
   */
  @Override
  public IVector getSecondDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#setSecondDerivedXu(br.ufmg.dees.insane.util.linearalgebra.IVector)
   */
  @Override
  public void setSecondDerivedXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getSecondDerivedXu()
   */
  @Override
  public IVector getSecondDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#setSecondDerivedXp()
   */
  @Override
  public void setSecondDerivedXp() {
    // TODO Auto-generated method stub

  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getSecondDerivedXp()
   */
  @Override
  public IVector getSecondDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getN() {
    IVector n = new IVector(this.getSizeOfX());
    n.zero();

    IVector np = this.getNp();
    for (int i = 0; i < np.getSize(); i++) {
      n.setElement(i, np.getElement(i));
    }
    IVector nu = this.getNu();
    int cont = 0;
    for (int i = np.getSize(); i < n.getSize(); i++) {
      n.setElement(i - 1, nu.getElement(cont));
      cont++;
    }
    return n;
  }

  @Override
  public IVector getNp() {
    IVector pr = new IVector(this.getSizeOfXu());
    ListIterator<Node> nodes = this.getModel().getNodesList().listIterator();
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) > 0) {
            pr.setElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1,
                pr.getElement(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return pr;
  }

  @Override
  public void setNu(IVector ru) {

    MeshfreeNode node;
    ListIterator<Node> nodes = model.getNodesList().listIterator();
    while (nodes.hasNext()) {
      node = (MeshfreeNode) nodes.next();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
          node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, ru.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1));
        } else if (node.nodeValuesContainsKey(Node.COEFFICIENTS_C) && node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i) != 0) {
          double force = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i) * node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i);
          node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, -force);
        } else {
          node.getNodeValues(Node.UNKNOWN_DUAL_VARIABLE).setPointValueAsDouble(i, 0.0);
        }
      }
    }
  }

  @Override
  public IVector getNu() {

    if (this.getSizeOfXp() == 0) {
      IVector pr0 = new IVector(1);
      pr0.zero();
      return pr0;
    }

    IVector pr = new IVector(this.getSizeOfXp());
    ListIterator<Node> nodes = model.getNodesList().listIterator();
    while (nodes.hasNext()) {
      MeshfreeNode node = (MeshfreeNode) nodes.next();
      if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
        for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
          if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) < 0) {
            pr.setElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1,
                pr.getElement((-node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)) - 1) + node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
          }
        }
      }
    }
    return pr;
  }

  @Override
  public IVector getE() {
    IVector e = new IVector(this.getSizeOfX());
    e.zero();
    IVector ep = this.getEp();
    for (int i = 0; i < ep.getSize(); i++) {
      e.setElement(i, ep.getElement(i));
    }
    IVector eu = this.getEu();
    int cont = 0;
    for (int i = ep.getSize(); i < e.getSize(); i++) {
      e.setElement(i, eu.getElement(cont));
      cont++;
    }
    return (e);
  }

  @Override
  public IVector getEp() {

    // Initialize the vector of nodal forces
    IVector efv = new IVector(this.sizeOfXu);

    // ----------------------------------------------------
    // Getting the contributions of the applied loads

    // Loop over the list of values defining the loads
    ListIterator<DiscreteValues> valuesList = this.model.getCurrentMeshfreeLoadings().listIterator();
    DiscreteValues valuesSet;

    while (valuesList.hasNext()) {
      valuesSet = valuesList.next();

      // Loop over the lists of domain values contained in the Values object
      ListIterator<DiscreteDomainValue> domainValues = valuesSet.getDomainValues();
      DiscreteDomainValue domainValue;

      while (domainValues.hasNext()) {
        domainValue = domainValues.next();

        // Loop over the integration points/support domains of each domain value
        ListIterator<Degeneration> integrationPoints = domainValue.getIntegrationPoints().listIterator();
        SupportDomain sd;
        int ipCounter = 0; // A counter for the integration points

        while (integrationPoints.hasNext()) {

          sd = (SupportDomain) integrationPoints.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

          // The vector of equivalent nodal forces associated to this support domain
          IVector sdEqNodalForces = sd.getE(domainValue, ipCounter);
          // The equations of the nodes of this support domain
          int[] equations = this.getSupportDomainEquations(sd);
          // Adding the contributions of this support domain to the global vector
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = equations[i];
            if (coeffA > 0) {
              efv.setElement(coeffA - 1, efv.getElement(coeffA - 1) + sdEqNodalForces.getElement(i));
            }
          } // End loop support domain degrees of freedom
          ipCounter++;
        } // End loop over integration points of a domain value
      } // End loop over the domain values of a set of values
    } // End loop over the sets of values of this load combination

    System.out.println("Nodal dofs");
    for (Node node : this.getModel().getNodesList()) {
        IntPointValues ipv =  (IntPointValues) node.getNodeValues(Node.EQUATIONS);
        System.out.println("Node " + node.getLabel());
    	System.out.println(ipv.getIntPointValue(0));
    	System.out.println(ipv.getIntPointValue(1));
    }
    
    System.out.println("Nodal forces vector unknown dofs");
    System.out.println(efv.toString());
    
    return efv;
  }

  @Override
  public IVector getEu() {

    if (this.getSizeOfXp() == 0) {
      IVector refv0 = new IVector(1);
      refv0.zero();
      return refv0;
    }

    IVector refv = new IVector(this.getSizeOfXp());
    refv.zero();

    // ----------------------------------------------------
    // Getting the contributions of the applied loads

    // Loop over the list of values defining the loads
    ListIterator<DiscreteValues> valuesList = this.model.getCurrentMeshfreeLoadings().listIterator();
    DiscreteValues valuesSet;

    while (valuesList.hasNext()) {
      valuesSet = valuesList.next();
      // Loop over the lists of domain values contained in the Values object
      ListIterator<DiscreteDomainValue> domainValues = valuesSet.getDomainValues();
      DiscreteDomainValue domainValue;

      while (domainValues.hasNext()) {
        domainValue = domainValues.next();

        // Loop over the integration points/support domains of each domain value
        ListIterator<Degeneration> integrationPoints = domainValue.getIntegrationPoints().listIterator();
        SupportDomain sd;
        int ipCounter = 0; // A counter for the integration points

        while (integrationPoints.hasNext()) {
          sd = (SupportDomain) integrationPoints.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
          // The vector of equivalent nodal forces associated to this support domain
          IVector sdEqNodalForces = sd.getE(domainValue, ipCounter);
          // The equations of the nodes of this support domain
          int[] equations = this.getSupportDomainEquations(sd);
          // Adding the contributions of this support domain to the global vector
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = equations[i];
            if (coeffA < 0) {
              refv.setElement((-coeffA) - 1, refv.getElement((-coeffA) - 1) + sdEqNodalForces.getElement(i));
            }
          } // End loop support domain degrees of freedom

          ipCounter++;

        } // End loop over integration points of a domain value
      } // End loop over the domain values of a set of values
    } // End loop over the sets of values of this load combination

    System.out.println("Nodal forces vector prescribed dofs");
    System.out.println(refv.toString());
    
    return refv;
  }

  @Override
  public IVector getFp() throws Exception {

    // Initialization of the vector of residual forces
    IVector efv = new IVector(this.getSizeOfXu());

    // Auxiliary variables
    IntegrationDomain intDom;
    IntegrationCell intCell;
    SupportDomain sd;

    // Loop over the integration domains
    ListIterator<IntegrationDomain> intDoms = this.model.getIntegrationDomains().listIterator();
    while (intDoms.hasNext()) {
      // The current integration domain
      intDom = intDoms.next();
      // Loop over the integration cells composing the current integration domain
      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
      while (intCells.hasNext()) {
        // The current integration cell
        intCell = intCells.next();
        // Loop over the integration points/Support domains of the current integration cell
        ListIterator<Degeneration> dgs = intCell.getDegenerations().listIterator();
        while (dgs.hasNext()) {
          // The current support domain
          sd = (SupportDomain) dgs.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
          // The vector of residual force of this support domain
          IVector efvSupportDomain = sd.getF();
          // The equations of the nodes of this support domain
          int[] redEquations = this.getSupportDomainEquations(sd);
          // Mapping the components to the global vector
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int a = redEquations[i];
            if (a > 0) {
              efv.setElement(a - 1, efv.getElement(a - 1) + efvSupportDomain.getElement(i));
            }
          } // End mapping
        } // End loop over the support domains
      } // End loop over the integration cells
    } // End loop over the integration domains
    return efv;
  }

  @Override
  public IMatrix getIncrementalC() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix cuu = this.getIncrementalCuu();
    for (int i = 0; i < cuu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cuu.getNumCol(); j++) {
        k.setElement(row, col, cuu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cup = this.getIncrementalCup();
    row = 0;
    for (int i = 0; i < cup.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cup.getNumCol(); j++) {
        k.setElement(row, col, cup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpu = this.getIncrementalCpu();
    row = cuu.getNumRow();
    for (int i = 0; i < cpu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cpu.getNumCol(); j++) {
        k.setElement(row, col, cpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpp = this.getIncrementalCpp();
    row = cuu.getNumRow();
    for (int i = 0; i < cpp.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cpp.getNumCol(); j++) {
        k.setElement(row, col, cpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (k);
  }

  @Override
  public IMatrix getIncrementalCpu() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXp, sizeOfXu);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getIncrementalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA < 0 && coeffB > 0) {
                kr.setElement((-coeffA) - 1, coeffB - 1, kr.getElement((-coeffA) - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXp);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getIncrementalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB < 0) {
                kr.setElement(coeffA - 1, (-coeffB) - 1, kr.getElement(coeffA - 1, (-coeffB) - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXp, sizeOfXp);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getIncrementalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA < 0 && coeffB < 0) {
                kr.setElement((-coeffA) - 1, (-coeffB) - 1, kr.getElement((-coeffA) - 1, (-coeffB) - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXu);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getIncrementalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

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
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    return kr;
  }

  @Override
  public IMatrix getTotalC() throws Exception {
    IMatrix k = new IMatrix(this.getSizeOfX(), this.getSizeOfX());
    int row = 0;
    int col = 0;
    IMatrix cuu = this.getTotalCuu();
    for (int i = 0; i < cuu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cuu.getNumCol(); j++) {
        k.setElement(row, col, cuu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cup = this.getTotalCup();
    row = 0;
    for (int i = 0; i < cup.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cup.getNumCol(); j++) {
        k.setElement(row, col, cup.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpu = this.getTotalCpu();
    row = cuu.getNumRow();
    for (int i = 0; i < cpu.getNumRow(); i++) {
      col = 0;
      for (int j = 0; j < cpu.getNumCol(); j++) {
        k.setElement(row, col, cpu.getElement(i, j));
        col++;
      }
      row++;
    }
    IMatrix cpp = this.getTotalCpp();
    row = cuu.getNumRow();
    for (int i = 0; i < cpp.getNumRow(); i++) {
      col = cuu.getNumCol();
      for (int j = 0; j < cpp.getNumCol(); j++) {
        k.setElement(row, col, cpp.getElement(i, j));
        col++;
      }
      row++;
    }
    return (k);
  }

  @Override
  public IMatrix getTotalCpu() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXp, sizeOfXu);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getTotalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA < 0 && coeffB > 0) {
                kr.setElement((-coeffA) - 1, coeffB - 1, kr.getElement((-coeffA) - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getTotalCup() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXp);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getTotalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB < 0) {
                kr.setElement(coeffA - 1, (-coeffB) - 1, kr.getElement(coeffA - 1, (-coeffB) - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXp, sizeOfXp);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getTotalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA < 0 && coeffB < 0) {
                kr.setElement((-coeffA) - 1, (-coeffB) - 1, kr.getElement((-coeffA) - 1, (-coeffB) - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

    return kr;
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {

    // Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXu);

    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    // The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model.getIntegrationDomains().listIterator();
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
          int[] redEquations = this.getSupportDomainEquations(sd);
          // The stiffness matrix of this support domain
          IMatrix suppDomStiffness = sd.getTotalC();
          // Adding the support domain stiffness matrix to the model stiffness matrix
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = redEquations[i];
            for (int j = 0; j < sd.getNumberOfDegreesOfFreedom(); j++) {
              int coeffB = redEquations[j];
              if (coeffA > 0 && coeffB > 0) {
                kr.setElement(coeffA - 1, coeffB - 1, kr.getElement(coeffA - 1, coeffB - 1) + suppDomStiffness.getElement(i, j));
              }
            }
          }
        } // End degenerations loop
      } // End integration cells loop
    } // End quadrature domains loop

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
            kr.setElement(pos - 1, pos - 1, kr.getElement(pos - 1, pos - 1) + node.getNodeValues(Node.COEFFICIENTS_C).getDoublePointValue(i));
          }
        }
      }
    }

    return kr;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalA()
   */
  @Override
  public IMatrix getIncrementalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalApu()
   */
  @Override
  public IMatrix getIncrementalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalAup()
   */
  @Override
  public IMatrix getIncrementalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalApp()
   */
  @Override
  public IMatrix getIncrementalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalAuu()
   */
  @Override
  public IMatrix getIncrementalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalA()
   */
  @Override
  public IMatrix getTotalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalApu()
   */
  @Override
  public IMatrix getTotalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalAup()
   */
  @Override
  public IMatrix getTotalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalApp()
   */
  @Override
  public IMatrix getTotalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalAuu()
   */
  @Override
  public IMatrix getTotalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalB()
   */
  @Override
  public IMatrix getIncrementalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBpu()
   */
  @Override
  public IMatrix getIncrementalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBup()
   */
  @Override
  public IMatrix getIncrementalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBpp()
   */
  @Override
  public IMatrix getIncrementalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBuu()
   */
  @Override
  public IMatrix getIncrementalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalB()
   */
  @Override
  public IMatrix getTotalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBpu()
   */
  @Override
  public IMatrix getTotalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBup()
   */
  @Override
  public IMatrix getTotalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBpp()
   */
  @Override
  public IMatrix getTotalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBuu()
   */
  @Override
  public IMatrix getTotalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void numberEquations() {

    // Inits the node value for the equation at each node
    this.initEquations();

    Node node;
    ArrayList<Node> listNodes = this.getModel().getNodesList();
    // Loop over the nodes of the model
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of each node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        // Unconstrained dof
        if (!node.nodeValuesContainsKey(Node.RESTRAINTS) || !node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(i)) {
          /*
           * Check if the dof is slave. If so, it is not numbered. Its number is assigned outside the first loop over the nodes, when all the other
           * dofs have already been defined.
           */
          // TODO slave dofs are assumed to be externally unconstrained
          if (!node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF) || node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i).equals("false")) { // No
            this.setSizeOfXu(this.getSizeOfXu() + 1);
            node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, this.getSizeOfXu());
            this.setSizeOfX(this.getSizeOfX() + 1);
          }
          // Constrained dof
        } else {
          this.setSizeOfXp(this.getSizeOfXp() + 1);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, -this.getSizeOfXp());
          this.setSizeOfX(this.getSizeOfX() + 1);
        }
      }
    }
    
    /*
     * Slave dofs numbering. To each slave dof, the number of the correspondent master dof is assigned
     */
    for (int k = 0; k < listNodes.size(); k++) {
      node = listNodes.get(k);
      // Loop over the dofs of the selected node
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        if (node.getNodeValues(Node.EQUATIONS).getIntPointValue(i) == 0 && node.nodeValuesContainsKey(Node.MASTER_SLAVE_DOF)) {
          String masterLabel = node.getNodeValues(Node.MASTER_SLAVE_DOF).getStringPointValue(i);
          int masterEq = this.getModel().getNode(masterLabel).getNodeValues(Node.EQUATIONS).getIntPointValue(i);
          node.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, masterEq);
        }
      }
    }

  }

  @Override
  public void numberEquations(Node node) {
    throw new UnsupportedOperationException("Operation not supported");
  }
  
  @Override
  public void numberEquations(ArrayList<Node> nodesList) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public void initEquations() {

    this.setSizeOfX(0);
    this.setSizeOfXu(0);
    this.setSizeOfXp(0);
    Node node;
    ListIterator<Node> nodes = this.model.getNodesList().listIterator();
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
    this.model.init();
    this.numberEquations();
    this.initLoading();
  }

  @Override
  public void init(Node node) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public void init(ArrayList<Node> nodesList) {
    throw new UnsupportedOperationException("Operation not supported");
  }

  @Override
  public void assignInitialState() {

    Iterator<Node> iteratorNode = this.getModel().getNodesList().iterator();
    while (iteratorNode.hasNext()) {
      Node node = iteratorNode.next();
      node.assignInitialState();
    }
    ListIterator<IntegrationDomain> intDomains = this.model.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      intDomain.assignInitialState();
    }

  }

  @Override
  public void initLoading() {

    // Reset the nodal value DUAL_VARIABLE at each node
    Iterator<Node> iterator = this.getModel().getNodesList().iterator();
    while (iterator.hasNext()) {
      Node node = iterator.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }

    // Reset the list of current loadings
    this.model.getCurrentMeshfreeLoadings().clear();
    // this.model.setCurrentMeshfreeLoadings(new ArrayList<Values>());

  }

  @Override
  public void addLoading(LoadCombination lc) {

    this.addLoading(lc, 0.0);

  }

  @Override
  public void addLoading(LoadCombination lc, double time) {

    // Reset the current loads
    this.initLoading();

    // Loop over the load cases of the informed load combination
    ListIterator<LoadCase> loadCases = lc.getLoadCasesList().listIterator();
    LoadCase loadCase;
    while (loadCases.hasNext()) {

      // The current load case
      loadCase = loadCases.next();

      // The set of loadings of this load case
      DiscreteValues loading = this.model.getMeshFreeLoadings(loadCase.getLabel());

      // Setting the nodal loads
      HashMap<Node, PointValue> lmap = loading.getNodalValues();
      Set<Node> keys = lmap.keySet();
      Iterator<Node> iter = keys.iterator();
      while (iter.hasNext()) {
        Node node = iter.next();
        DoublePointValues dpv = new DoublePointValues(((PointValue) lmap.get(node)).getValues());
        dpv.scale(loadCase.getValue(time));
        node.addNodeValues(Node.DUAL_VARIABLE, dpv);
      }

      // Add the current loading the list of current meshfree loadings
      this.model.addCurrentMeshfreeLoading(loading);
    }

  }

  @Override
  public void setLoading(LoadCase lcase) {

    this.setLoading(lcase, 0.0);

  }

  @Override
  public void setLoading(LoadCase loadCase, double time) {

    // Reset the current loads
    this.initLoading();

    // The set of loadings of this load case
    DiscreteValues loading = this.model.getMeshFreeLoadings(loadCase.getLabel());

    // Setting the nodal loads
    HashMap<Node, PointValue> lmap = loading.getNodalValues();
    Set<Node> keys = lmap.keySet();
    Iterator<Node> iter = keys.iterator();
    while (iter.hasNext()) {
      Node node = iter.next();
      DoublePointValues dpv = new DoublePointValues(((PointValue) lmap.get(node)).getValues());
      dpv.scale(loadCase.getValue(time));
      node.addNodeValues(Node.DUAL_VARIABLE, dpv);
    }

    // Add the current loading the list of current meshfree loadings
    this.model.addCurrentMeshfreeLoading(loading);

  }

  /**
   * Returns the Cup*Xp of this Assembler FemModel.
   * 
   * <p>The data is stored in the same order of equations.<br>
   * Ex.: CupXp[0] is related to equation -1.
   * @return The Cup*Xp of this Assembler FemModel.
   * @throws Exception (Added by Luciana, 08/07/07, in order to not break the execution when runned by web Service - substitution of system.exit)
   */
  protected IVector getCupXp() throws Exception {
    IMatrix cup = this.getCup();
    IVector fed = new IVector(cup.getNumRow());
    fed.mul(cup, this.getXp());
    fed.negate();
    return (fed);
  }

  @Override
  public IVector setProportionalLoad() throws Exception {
    return this.setProportionalLoad(0.0);
  }
  
  @Override
  public IVector setProportionalLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
//        aux.sub(this.getNp(), this.getIncrementalCupXp());//TODO need to be fixed for nonlinear analyses
        aux.sub(this.getNp(), new IVector(this.getSizeOfXu()));
        /////////////////////////////////////////////////////////
        efv.add(aux);
      }
    }
    return efv;
  }

  @Override
  public IVector setConstantLoad() throws Exception {
    return this.setConstantLoad(0.0);
  }

  @Override
  public IVector setConstantLoad(double time) throws Exception {
    IVector efv = new IVector(this.getSizeOfXu());
    efv.zero();
    LoadCombination lcomb = this.getModel().getLoadCombinationsList().get(0);
    Iterator<LoadCase> ite = lcomb.getLoadCasesList().iterator();
    while (ite.hasNext()) {
      LoadCase lcase = ite.next();
      if (!lcase.isIncremental()) {
        this.setLoading(lcase, time);
        efv = this.getEp();
        IVector aux = new IVector(this.getSizeOfXu());
        aux.sub(this.getNp(), this.getCupXp());
        efv.add(aux);
      }
    }
    return efv;
  }
  
  @Override
  public void update() throws Exception {
    this.model.update();
  }

  @Override
  public void clean() {
    this.model.clean();
  }

  @Override
  public void setIterationEnd() {
    ListIterator<IntegrationDomain> intDomains = this.model.getIntegrationDomains().listIterator();
    while (intDomains.hasNext()) {
      IntegrationDomain intDomain = intDomains.next();
      intDomain.setIterationEnd();
    }
  }

  /**
   * Number the equations of a support domain, reading the equation numbers of its support nodes (the method numberNodeEquations() must have been
   * previously called)
   * 
   * <p>Positive numbers are related to possible displacements.<br>
   * Negative numbers are related to restraints to that displacement.<br>
   * Zero is related to invalid displacement to that type of AnalysisModel.
   * 
   * @param sd the support domain
   * @return the equation numbers of this support domain
   */
  protected int[] getSupportDomainEquations(SupportDomain sd) {

    // initialization of the array of equations
    int[] equations = new int[sd.getNumberOfDegreesOfFreedom()];
    // Loop over the nodes of the support domain
    ListIterator<MeshfreeNode> nodes = sd.getNodesList().listIterator();
    MeshfreeNode node;
    int i = 0;
    while (nodes.hasNext()) {
      node = nodes.next();
      // Loop over the degrees of freedom of the node
      int nDofs = node.getNumberOfDegreesOfFreedom();
      for (int j = 0; j < nDofs; j++) {
        equations[j + i] = node.getNodeValues(Node.EQUATIONS).getIntPointValue(j);
      }
      i += nDofs;
    }
    return equations;
  }

}
