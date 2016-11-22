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

import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class representing an assembler for potential analysis with the BEM.
 * 
 * @author Rodrigo Peixoto
 * @since November 2016
 */
public class BemAssemblerPotential extends BemAssembler {
   
  /**
   * Represents the matrix [A] in the system: [A]{x} = [B]{y} = {f},
   * derived from the potential boundary integral equation, after 
   * reorganization of system [H]{u} = [G]{q}, taking into account the
   * boundary prescribed values. Holds the coefficients associated to 
   * the UNKNOWN variables at the boundary of the model.
   */
  private IMatrix mCuu;

  /**
   * Represents the matrix [B] in the system: [A]{x} = [B]{y} = {f},
   * derived from the potential boundary integral equation, after 
   * reorganization of system [H]{u} = [G]{q}, taking into account the
   * boundary prescribed values. Holds the coefficients associated to 
   * the KNOWN variables at the boundary of the model.
   */
  private IMatrix mCup;

  /**
   * Represents the vector {x} in the system: [A]{x} = [B]{y} = {f},
   * derived from the potential boundary integral equation. May hold the 
   * calculated values of the UNKNOWN boundary variables after the solution
   * of this assembler.
   */
  private IVector vXu;
  
  @Override
  public IMatrix getCuu() {
    return mCuu;
  }

  @Override
  public IMatrix getCup() {
    return mCup;
  }

  @Override
  public IVector getXu() {
    return vXu;
  }
  
  @Override
  public void setCuu(IMatrix mCuu) {
    this.mCuu = mCuu;
  }

  @Override
  public void setCup(IMatrix mCup) {
    this.mCup = mCup;
  }

  @Override
  public void setXu(IVector vXu) {

    ((BemModel) getModel()).setBoundarySolutionOnNodes(vXu);
    this.vXu = vXu;

  }
  
  @Override
  public void numberEquations() {

    BemModel model = ((BemModel) getModel());

    int numBoundaryVar = 0;
    int numExpBoundaryVar = 0;

    int numInternalVar = 0;

    for (Node n : model.getNodesList()) {
      BemNode bn = (BemNode) n;

      if (bn.isActive()) {

        if (!bn.isInternal()) {
          numBoundaryVar++;
          bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(0, numBoundaryVar);
        }

        if (bn.isInternal()) {
          numInternalVar++;
          bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(0, numInternalVar);
        }

      }

    }

    ListIterator<Element> elements = getModel().getElementsList().listIterator();
    while (elements.hasNext()) {

      BemElement element = (BemElement) elements.next();

      if (element.isActive()) {

        for (int i = 0; i < element.getIncidence().size(); i++) {

          ElementNode elmnode = element.getIncidence().get(i);
          numExpBoundaryVar++;
          elmnode.getElementNodeValues(ElementNode.EQUATIONS)
            .setPointValueAsInt(0, numExpBoundaryVar);

        }
      }
    }

    IMatrix matA = new IMatrix(numBoundaryVar, numBoundaryVar);
    this.mCuu = matA;

    IMatrix matB = new IMatrix(numBoundaryVar, numExpBoundaryVar);
    this.mCup = matB;

    IVector vx = new IVector(numBoundaryVar);
    this.vXu = vx;

    setSizeOfXu(numBoundaryVar);

    setiSizeExpEqElementNodesDoF(numExpBoundaryVar);

  }
  
  @Override
  public void assembleMatricesRowsForGivenNode(HashMap<String, IMatrix> matrices, BemNode ccp) {

    BemModel model = ((BemModel) getModel());
    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

    // (* Direct calculation of free term c: *)
    getFirstBIEFormulation(ccp)
      .contributionForBoundaryDiagonalClassicalFreeTerm(mCuu, mCup, ccp, ccpElements);

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive()) {

        assembleFirstBie(ccp, element, ccpElements);

      }
    }

  }

  /**
   * Assemble the coefficients for a given boundary node and a given element.
   * 
   * @param ccp Current source point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   */
  private void assembleFirstBie(BemNode ccp, 
      BemElement element, ArrayList<BemElement> ccpElements) {

    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    element.getC(ccp, coefficients, BemElement.FIRST_BIE);

    if (!ccp.isInternal()) {
      
      // (* Constant potential technique: *)
      getFirstBIEFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), 
          mCuu, mCup, ccp, element, coefficients);

      assembleBieClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, mCuu, mCup, null, 
          ccp, element, ccpElements, coefficients, 1.0);

    }

  } 
  
  @Override
  public void evaluateVariables(double f1, double f2) {

    BemModel model = ((BemModel) getModel());

    // --------------------------------------------------------------------------------------
    // (* Evaluating and setting on model the potential at all internal nodes. *)

    if (model.getNumberOfActiveInternalNodes() != 0) {
      this.evaluateInternalPotential();
    }

  }

  /** Evaluate the potential at internal nodes. */
  public void evaluateInternalPotential() {

    startFirstTimer();

    final BemModel model = ((BemModel) getModel());
    final BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());

    for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
      final BemNode ccp = (BemNode) nl.next();

      String formulation = pd.getFirstBIEFormulationKey(ccp);

      if (ccp.isInternal() && ccp.isActive() 
          && formulation != null && !formulation.equals(BemProblemDriver.NONE)) {

        model.setSolutionOnNode(ccp, this.evaluateInternalPotential(ccp), Node.STATE_VARIABLE);
        print("CP: " + ccp.getLabel() + " ...[ok] \n");

      }
    }

    endFirstTimer("Internal potential evaluated in ");

  }
  
  /**
   * @param ccp A node.
   * @return A vector with the requested variable evaluated.
   */
  private IVector evaluateInternalPotential(BemNode ccp) {

    BemModel model = ((BemModel) getModel());

    IVector vecInternalPotential = new IVector(1);

    ListIterator<Element> elementslist = model.getElementsList().listIterator();
    while (elementslist.hasNext()) {
      BemElement element = (BemElement) elementslist.next();

      if (element.isActive()) {

        // (* Evaluating the boundary coefficients of the first integral equation. *)
        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE);

        if (!element.isInternal()) {

          vecInternalPotential.add(getBoundaryElementContribution(
              element, coefficients, BemElement.FIRST_BIE));

        }

        if (element.isInternal()) {

          vecInternalPotential.add(getInternalElementContribution(
              element, coefficients, BemElement.FIRST_BIE + BemElement.THIRD_KERNEL));

        }
      }
    }

    return vecInternalPotential;

  }


  /**
   * Gets the contribution of a (boundary) element.
   * 
   * @param e The internal element to be integrated.
   * @param coefficients A matrix to hold the coefficients with the collocation
   *          point at cp.
   * @param bieKey The current BIE key.
   * @return The contribution of this (internal) element.
   */
  private IVector getBoundaryElementContribution(BemElement be, 
      HashMap<String, IMatrix> coefficients, String bieKey) {

    IMatrix m1 = coefficients.get(bieKey + BemElement.FIRST_KERNEL);
    IMatrix m2 = coefficients.get(bieKey + BemElement.SECOND_KERNEL);
    IVector potential = new IVector(m1.getNumRow());

    for (int j = 0; j < be.getIncidence().size(); j++) {

      ElementNode cen = be.getIncidence().get(j);
      int cenDoF = cen.getNumberOfDegreesOfFreedom();

      for (int k = 0; k < cenDoF; k++) {
        for (int i = 0; i < m1.getNumRow(); i++) {

          double du = cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
          double dt = cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
          double dm1 = m1.getElement(i, (cenDoF * j) + k);
          double dm2 = m2.getElement(i, (cenDoF * j) + k);
          potential.addElement(i, dt * dm1 - du * dm2);

        }
      }
    }

    return potential;

  }

  /**
   * Gets the contribution of a (internal) element.
   * 
   * @param e The internal element to be integrated.
   * @param coefficients A matrix to hold the coefficients with the collocation
   *          point at cp.
   * @param matrixKey The current matrix key.
   * @return The contribution of this (internal) element.
   */
  private IVector getInternalElementContribution(BemElement be, 
      HashMap<String, IMatrix> coefficients, String matrixKey) {

    IMatrix m1 = coefficients.get(matrixKey);
    IVector potential = new IVector(m1.getNumRow());

    for (int j = 0; j < be.getIncidence().size(); j++) {

      ArrayList<Double> dpv = be.getElementNodeInternalElementField(be.getIncidence().get(j));

      if (dpv != null) {
        for (int k = 0; k < dpv.size(); k++) {
          for (int i = 0; i < m1.getNumRow(); i++) {
            double ds = dpv.get(k);
            double dfs = m1.getElement(i, (dpv.size() * j) + k);
            potential.addElement(i, ds * dfs);
          }
        }
      }
    }

    return potential;

  }
  
  @Override
  public IVector getNu() {

    IVector vnu = new IVector(getSizeOfXu());

    BemModel model = ((BemModel) getModel());

    if (model.hasConstantDomainLoad()) {
      IVector load = model.getConstantDomainLoadValue();
      for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
        final BemNode ccp = (BemNode) nl.next();
        ArrayList<Integer> ccpEquations = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue();
        if (!ccp.isInternal() && ccp.isActive()) {
          for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
            BemElement element = (BemElement) el.next();
            if (!element.isInternal() && element.isActive()) {
              HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
              element.getC(ccp, coefficients, BemElement.FIRST_BIE + BemElement.CDLTB_KERNEL);
              for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {
                IMatrix matP = coefficients
                    .get(BemElement.FIRST_BIE + BemElement.CDLTB_KERNEL)
                    .getMatrix(0, alpha * load.getSize(), load.getSize(), 
                        alpha * load.getSize() + load.getSize());
                IVector aux = matP.mul(load);
                vnu.add2(aux, ccpEquations.get(0) - 1);
              }
            }
          }
        }
      }
    }

    return vnu;

  }

  // ---------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------
  // ---------------------------------------------------------------------------------------

  @Override
  public HashMap<String, IMatrix> initMatrices() {
    // (* For now only implemented (used) for BemImplicit. *)
    return null;
  }

  @Override
  public void prepareMatrices(HashMap<String, IMatrix> matrices) {
    // (* For now only implemented (used) for BemImplicit. *)
  }

  @Override
  public int getNumberOfCollocationNodes() {
    return ((BemModel) getModel()).getNumberOfActiveBoundaryNodes();
  }

  @Override
  public boolean getCollocationPointCondition(BemNode ccp) {
    return (!ccp.isInternal() && ccp.isActive());
  }

}
