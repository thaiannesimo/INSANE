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

package br.ufmg.dees.insane.assembler;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.meshfreemodel.MeshfreeModel;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.generalvalue.Values;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;

/**
 * A class representing an assembler for a meshfree model equation Ax" + Bx' + Cx = R - F
 * partitioned in the form
 * <br>
 * <br>
 * | Auu | Aup | |X"u| | Buu | Bup | |X'u| | Cuu | Cup | |Xu| |Rp| |Fp| <br>
 * |--------|-------| |---| + |-------|-------| |---| + |-------|-------| |--| =
 * |--| - |--| <br>
 * | Apu | App | |X"p| | Bpu | Bpp | |X'p| | Cpu | Cpp | |Xp| |Ru| |Fu| <br>
 * 
 * <p>or, when using the Lagrange Multipliers Constraint Imposition Method:
 * 
 * <p>| Cuu | G | | Xu | |Rp | |Fp| <br>
 * |-------|-------| |-------| = |---| - |--| <br>
 * | G^T | 0 | |Lambda | |Qlm| |0 | <br>.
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
   * The size of the vector Xu. It is the same of the number of unknown degrees
   * of freedom of the model.
   */
  private int sizeOfXu;

  /**
   * The size of the vector X. It is the same of the number of total degrees of
   * freedom of the model.
   */
  private int sizeOfX;

  /**
   * The size of the vector Xp. It is the same of the number of prescribed
   * degrees of freedom of the model.
   */
  private int sizeOfXp;
  
  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getModel()
   */
  @Override
  public Model getModel() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setModel(br.ufmg.dees.insane.model.Model)
   */
  @Override
  public void setModel(Model model) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getSizeOfX()
   */
  @Override
  public int getSizeOfX() {
    // TODO Auto-generated method stub
    return 0;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setSizeOfX(int)
   */
  @Override
  public void setSizeOfX(int a) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getSizeOfXu()
   */
  @Override
  public int getSizeOfXu() {
    // TODO Auto-generated method stub
    return 0;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setSizeOfXu(int)
   */
  @Override
  public void setSizeOfXu(int a) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getSizeOfXp()
   */
  @Override
  public int getSizeOfXp() {
    // TODO Auto-generated method stub
    return 0;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setSizeOfXp(int)
   */
  @Override
  public void setSizeOfXp(int a) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setSingular(boolean)
   */
  @Override
  public void setSingular(boolean a) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#isSingular()
   */
  @Override
  public boolean isSingular() {
    // TODO Auto-generated method stub
    return false;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getA()
   */
  @Override
  public IMatrix getA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getApu()
   */
  @Override
  public IMatrix getApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getAup()
   */
  @Override
  public IMatrix getAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getApp()
   */
  @Override
  public IMatrix getApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getAuu()
   */
  @Override
  public IMatrix getAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getB()
   */
  @Override
  public IMatrix getB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getBpu()
   */
  @Override
  public IMatrix getBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getBup()
   */
  @Override
  public IMatrix getBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getBpp()
   */
  @Override
  public IMatrix getBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getBuu()
   */
  @Override
  public IMatrix getBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getC()
   */
  @Override
  public IMatrix getC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getCpu()
   */
  @Override
  public IMatrix getCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getCup()
   */
  @Override
  public IMatrix getCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getCpp()
   */
  @Override
  public IMatrix getCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCuu() throws Exception {
    
    //Inizialization of the stiffness matrix
    IMatrix kr = new IMatrix(sizeOfXu, sizeOfXu);
    
    /*
     * Getting the contribution to the stiffness matrix of the support domains
     */
    //The list of quadrature domains.
    ListIterator<IntegrationDomain> integrationDomains = this.model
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

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getX()
   */
  @Override
  public IVector getX() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setXu(br.ufmg.dees.insane.util.linearalgebra.IVector)
   */
  @Override
  public void setXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getXu()
   */
  @Override
  public IVector getXu() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setXp()
   */
  @Override
  public void setXp() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getXp()
   */
  @Override
  public IVector getXp() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getDerivedX()
   */
  @Override
  public IVector getDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setDerivedXu(br.ufmg.dees.insane.util.linearalgebra.IVector)
   */
  @Override
  public void setDerivedXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getDerivedXu()
   */
  @Override
  public IVector getDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setDerivedXp()
   */
  @Override
  public void setDerivedXp() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getDerivedXp()
   */
  @Override
  public IVector getDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getSecondDerivedX()
   */
  @Override
  public IVector getSecondDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setSecondDerivedXu(br.ufmg.dees.insane.util.linearalgebra.IVector)
   */
  @Override
  public void setSecondDerivedXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getSecondDerivedXu()
   */
  @Override
  public IVector getSecondDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setSecondDerivedXp()
   */
  @Override
  public void setSecondDerivedXp() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getSecondDerivedXp()
   */
  @Override
  public IVector getSecondDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getN()
   */
  @Override
  public IVector getN() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getNp()
   */
  @Override
  public IVector getNp() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setNu(br.ufmg.dees.insane.util.linearalgebra.IVector)
   */
  @Override
  public void setNu(IVector ru) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getNu()
   */
  @Override
  public IVector getNu() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getE()
   */
  @Override
  public IVector getE() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getEp() {
    
    //Initialize the vector of nodal forces
    IVector fv = new IVector(this.sizeOfXu);
    
    //----------------------------------------------------
    //Getting the contributions of the applied loads
    
    //Loop over the list of values defining the loads
    ListIterator<Values> valuesList = this.model.getCurrentMeshfreeLoadings().listIterator();
    Values valuesSet;
    
    while (valuesList.hasNext()) {
      valuesSet = valuesList.next();
      
      //Loop over the lists of domain values contained in the Values object
      ListIterator<DomainValue> domainValues = valuesSet.getDomainValues();
      DomainValue domainValue;
      
      while (domainValues.hasNext()) {
        domainValue = domainValues.next();
        
        //Loop over the integration points/support domains of each domain value
        ListIterator<Degeneration> integrationPoints = domainValue.getIntegrationPoints()
            .listIterator();
        SupportDomain sd;
        int ipCounter = 0; //A counter for the integration points
        
        while (integrationPoints.hasNext()) {
          
          sd = (SupportDomain) integrationPoints.next().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
          
          //The vector of equivalent nodal forces associated to this support domain
          IVector sdEqNodalForces = sd.getE(domainValue, ipCounter);
          //The equations of the nodes of this support domain
          int[] equations = this.getSupportDomainEquations(sd);
          //Adding the contributions of this support domain to the global vector
          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
            int coeffA = equations[i];
            if (coeffA > 0) {
              fv.setElement(coeffA - 1, fv.getElement(coeffA - 1) + sdEqNodalForces.getElement(i));
            }
          } //End loop support domain degrees of freedom
        } //End loop over integration points of a domain value
        
        ipCounter++;
        
      } //End loop over the domain values of a set of values
    } //End loop over the sets of values of this load combination
    
    //----------------------------------------------------
    //Getting the contribution of the natural boundary
    //TODO
    //----------------------------------------------------
    
    return fv;
  }
  
//  @Override
//  public IVector getEp() {
//    
//    //Initialize the vector of nodal forces
//    IVector fv = new IVector(this.sizeOfXu);
//    
//    //---------------------------------------------------------
//    //Getting the contribution of the applied load
//    
//    /*
//     * Getting the list of integration domains interested by natural 
//     * boundary conditions. They can be both internal of boundary domains. 
//     */
//    ListIterator<IntegrationDomain> integrationDomains = this.model
//        .getNaturalIntegrationDomains().listIterator();
//    IntegrationDomain intDom;
//    
//    //Loop over the integration domains
//    while (integrationDomains.hasNext()) {
//      intDom = integrationDomains.next();
//      
//      //Loop over the integration cells of an integration domain
//      ListIterator<IntegrationCell> intCells = intDom.getIntegrationCells().listIterator();
//      IntegrationCell intCell;
//      while (intCells.hasNext()) {
//        intCell = intCells.next();
//        
//        //Loop over the support domains
//        ListIterator<Degeneration> degenerations = intCell.getDegenerations().listIterator();
//        SupportDomain sd;
//        while (degenerations.hasNext()) {
//          sd = (SupportDomain) degenerations.next().getMeshFreeValues()
//              .get(Degeneration.SUPPORT_DOMAIN);
//          
//          //The equations of the nodes of this support domain
//          int[] equations = this.getSupportDomainEquations(sd);
//          
//          //The vector of nodal forces of this support domain
//          IVector ep = sd.getE();
//          
//          //Adding the contributions of this support domain to the global vector
//          for (int i = 0; i < sd.getNumberOfDegreesOfFreedom(); i++) {
//            int coeffA = equations[i];
//            if (coeffA > 0) {
//              fv.setElement(coeffA - 1, fv.getElement(coeffA - 1) + ep.getElement(i));
//            }
//          } 
//        }
//      }
//    }
//    //---------------------------------------------------------
//    //Getting the contribution of the natural boundary
//    //TODO
//    
//    //---------------------------------------------------------
//    return fv;
//  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getEu()
   */
  @Override
  public IVector getEu() {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getFp()
   */
  @Override
  public IVector getFp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalC()
   */
  @Override
  public IMatrix getIncrementalC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalCpu()
   */
  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalCup()
   */
  @Override
  public IMatrix getIncrementalCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalCpp()
   */
  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalCuu()
   */
  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalC()
   */
  @Override
  public IMatrix getTotalC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalCpu()
   */
  @Override
  public IMatrix getTotalCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalCup()
   */
  @Override
  public IMatrix getTotalCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalCpp()
   */
  @Override
  public IMatrix getTotalCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalCuu()
   */
  @Override
  public IMatrix getTotalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalA()
   */
  @Override
  public IMatrix getIncrementalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalApu()
   */
  @Override
  public IMatrix getIncrementalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalAup()
   */
  @Override
  public IMatrix getIncrementalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalApp()
   */
  @Override
  public IMatrix getIncrementalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalAuu()
   */
  @Override
  public IMatrix getIncrementalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalA()
   */
  @Override
  public IMatrix getTotalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalApu()
   */
  @Override
  public IMatrix getTotalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalAup()
   */
  @Override
  public IMatrix getTotalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalApp()
   */
  @Override
  public IMatrix getTotalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalAuu()
   */
  @Override
  public IMatrix getTotalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalB()
   */
  @Override
  public IMatrix getIncrementalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBpu()
   */
  @Override
  public IMatrix getIncrementalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBup()
   */
  @Override
  public IMatrix getIncrementalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBpp()
   */
  @Override
  public IMatrix getIncrementalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getIncrementalBuu()
   */
  @Override
  public IMatrix getIncrementalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalB()
   */
  @Override
  public IMatrix getTotalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBpu()
   */
  @Override
  public IMatrix getTotalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBup()
   */
  @Override
  public IMatrix getTotalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBpp()
   */
  @Override
  public IMatrix getTotalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#getTotalBuu()
   */
  @Override
  public IMatrix getTotalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#numberEquations()
   */
  @Override
  public void numberEquations() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#initEquations()
   */
  @Override
  public void initEquations() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#init()
   */
  @Override
  public void init() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#init(br.ufmg.dees.insane.model.femmodel.node.Node)
   */
  @Override
  public void init(Node node) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#init(java.util.ArrayList)
   */
  @Override
  public void init(ArrayList<Node> nodesList) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#numberEquations(br.ufmg.dees.insane.model.femmodel.node.Node)
   */
  @Override
  public void numberEquations(Node node) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#numberEquations(java.util.ArrayList)
   */
  @Override
  public void numberEquations(ArrayList<Node> nodesList) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#assignInitialState()
   */
  @Override
  public void assignInitialState() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#initLoading()
   */
  @Override
  public void initLoading() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#addLoading(br.ufmg.dees.insane.util.loads.LoadCombination)
   */
  @Override
  public void addLoading(LoadCombination lc) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setLoading(br.ufmg.dees.insane.util.loads.LoadCase)
   */
  @Override
  public void setLoading(LoadCase lcase) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setProportionalLoad()
   */
  @Override
  public IVector setProportionalLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setConstantLoad()
   */
  @Override
  public IVector setConstantLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#addLoading(br.ufmg.dees.insane.util.loads.LoadCombination, double)
   */
  @Override
  public void addLoading(LoadCombination lc, double time) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setLoading(br.ufmg.dees.insane.util.loads.LoadCase, double)
   */
  @Override
  public void setLoading(LoadCase lcase, double time) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setProportionalLoad(double)
   */
  @Override
  public IVector setProportionalLoad(double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setConstantLoad(double)
   */
  @Override
  public IVector setConstantLoad(double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#update()
   */
  @Override
  public void update() throws Exception {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#clean()
   */
  @Override
  public void clean() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.assembler.Assembler#setIterationEnd()
   */
  @Override
  public void setIterationEnd() {
    // TODO Auto-generated method stub

  }
  
  private int[] getSupportDomainEquations(SupportDomain sd) {
    // TODO Auto-generated method stub
    return null;
  }

}
