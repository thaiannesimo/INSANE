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

import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.DiagonalTermsClassical;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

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
   * Represents the matrix [H] in the system: [H]{u} = [G]{q},
   * derived from the potential boundary integral equation and
   * holding the coefficients associated to potential boundary
   * values.
   * After reorganization, taking into account the boundary
   * conditions, it represents the matrix [A] in the
   * system: [A]{x} = [B]{y} = {f}, holding the coefficients
   * associated to the UNKNOWN variables at the boundary.
   */
  private IMatrix matCuu;

  /**
   * Represents the matrix [G] in the system: [H]{u} = [G]{q},
   * derived from the potential boundary integral equation and
   * holding the coefficients associated to potential derivatives
   * boundary values.
   * After reorganization, taking into account the boundary
   * conditions, it represents the matrix [B] in the
   * system: [A]{x} = [B]{y} = {f}, holding the coefficients
   * associated to the KNOWN variables at the boundary.
   */
  private IMatrix matCup;

  /**
   * Represents the vector {x} in the system: [A]{x} = [B]{y} = {f},
   * derived from the potential boundary integral equation. May hold the 
   * calculated values of the UNKNOWN boundary variables after the solution
   * of this assembler.
   */
  private IVector vecXu;
  
  @Override
  public IMatrix getCuu() {
    return matCuu;
  }

  @Override
  public IMatrix getCup() {
    return matCup;
  }

  @Override
  public IVector getXu() {
    return vecXu;
  }
  
  @Override
  public void setCuu(IMatrix matCuu) {
    this.matCuu = matCuu;
  }

  @Override
  public void setCup(IMatrix matCup) {
    this.matCup = matCup;
  }

  @Override
  public void setXu(IVector vecXu) {

    ((BemModel) getModel()).setBoundarySolutionOnNodes(vecXu);
    this.vecXu = vecXu;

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

    this.matCuu = new IMatrix(numBoundaryVar, numBoundaryVar);

    this.matCup = new IMatrix(numBoundaryVar, numExpBoundaryVar);

    IVector vx = new IVector(numBoundaryVar);
    this.vecXu = vx;

    setSizeOfXu(numBoundaryVar);

    setiSizeExpEqElementNodesDoF(numExpBoundaryVar);

  }
  
  @Override
  public void assembleMatricesRowsForGivenNode(HashMap<String, IMatrix> matrices, BemNode ccp) {

    BemModel model = ((BemModel) getModel());
    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);
    
    int ccpEq = ccp.getNodeValues(Node.EQUATIONS).getIntPointValue().get(0);

    // (* Direct calculation of free term c: *)
    if (getFirstBieFormulation(ccp) instanceof DiagonalTermsClassical) {
      
      IMatrix matFreeTerm = ((DiagonalTermsClassical) getFirstBieFormulation(ccp))
          .getFreeTermCij(ccp, ccpElements);     
      
      this.matCuu.addElement(ccpEq - 1, ccpEq - 1, matFreeTerm.getElement(0, 0));
      
    }

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive()) {

        assembleFirstBie(ccp, element, ccpElements);

      }
      
    }
    
    reorganizeRowMatricesForBoundaryConditions(ccpEq - 1);
         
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
      
      // TODO
      // (* Constant potential technique: *)
      // getFirstBIEFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), 
      //    matCuu, matCup, ccp, element, coefficients);

      assembleBieClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, ccp, element,
          ccpElements, coefficients);

    }

  }
  
  /**
   * Assemble the matrix system of the potential BIE for the boundary nodes.
   * 
   * @param bieKey The current BIE key.
   * @param eqs The eqs key.

   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the
   *          collocation point at cp.
   */
  public void assembleBieClassicTerms(String bieKey, String eqs, BemNode ccp, BemElement element,
      ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients) {

    int ccpEquation = ccp.getNodeValues(eqs).getIntPointValue().get(0);

    if (!element.isInternal()) {

      // ---------------------------------------------------------
      // ---------------------------------------------------------
      // CLASSIC FORMULATION BOUNDARY INTEGRATION TERMS
      // ---------------------------------------------------------
      // ---------------------------------------------------------

      IMatrix matU = coefficients.get(bieKey + BemElement.FIRST_KERNEL);
      IMatrix matT = coefficients.get(bieKey + BemElement.SECOND_KERNEL);

      for (int alpha = 0; alpha < element.getIncidence().size(); alpha++) {

        // (* 'cen' = current element node. *)
        ElementNode cen = element.getIncidence().get(alpha);

        int cenEquation = cen.getNode().getNodeValues(Node.EQUATIONS)
            .getIntPointValue().get(0);
        
        int cenExpEquation = cen.getElementNodeValues(ElementNode.EQUATIONS)
            .getIntPointValue().get(0);
        
        this.matCuu.addElement(ccpEquation - 1, cenEquation - 1, matT.getElement(0, alpha));
        
        this.matCup.addElement(ccpEquation - 1, cenExpEquation - 1, matU.getElement(0, alpha));
              
      }

    } else {

      // ---------------------------------------------------------
      // ---------------------------------------------------------
      // CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
      // ---------------------------------------------------------
      // ---------------------------------------------------------
      
      // TODO
      
    }
  }
  
  /**
   * Reorganizes rows of matrices Cuu and Cup to change Cuu from [H] to [A]
   * and Cpu from [G] to [B].
   * @param row A integer with the number of row which is being reorganized.
   */
  private void reorganizeRowMatricesForBoundaryConditions(int row) {
    
    // Case 1 - Known: flux before and after ccp, unknown: potential on ccp.
    // Case 2 - Known: potential on ccp and flux before ccp, unknown: flux after ccp.
    // Case 3 - Known: potential on ccp and flux after ccp, unknown: flux before ccp.
    // Case 4 - Known: potential on ccp, unknown: flux before and after ccp.
    
    BemModel model = ((BemModel) getModel());
    
    for (Iterator<Node> nodes = model.getNodesList().iterator(); nodes.hasNext();) {
      
      BemNode bn = (BemNode) nodes.next();
      if (bn.isActive() && !bn.isInternal()) {
        
        int bnEq = bn.getNodeValues(Node.EQUATIONS).getIntPointValue().get(0);
        
        ArrayList<BemElement> bnElements = model.getNodeBoundaryElements(bn);
        
        if (bnElements.size() > 1) {
        
          ElementNode en1 = bnElements.get(0).getIncidence()
              .get(bnElements.get(0).coincidesWithWhichIncidence(bn));
          
          int en1ExpEq = en1.getElementNodeValues(ElementNode.EQUATIONS)
                .getIntPointValue().get(0);
          
          ElementNode en2 = bnElements.get(1).getIncidence()
              .get(bnElements.get(1).coincidesWithWhichIncidence(bn));
          
          int en2ExpEq = en2.getElementNodeValues(ElementNode.EQUATIONS)
              .getIntPointValue().get(0);
        
          if (bn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0)) {
          
            double aux = this.matCuu.getElement(row, bnEq - 1);
            
            if (!en1.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(0)
                && en2.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED)
                .getBooleanPointValue(0)) {
                       
              this.matCuu.setElement(row, bnEq - 1,
                  -1.0 * this.matCup.getElement(row, en1ExpEq - 1));
              this.matCup.setElement(row, en1ExpEq - 1, -1.0 * aux);
              
            }
            
            if (en1.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(0)
                && !en2.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED)
                .getBooleanPointValue(0)) {
                       
              this.matCuu.setElement(row, bnEq - 1,
                  -1.0 * this.matCup.getElement(row, en2ExpEq - 1));
              this.matCup.setElement(row, en2ExpEq - 1, -1.0 * aux);
              
            }
            
            if (!en1.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(0)
                && !en2.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED)
                .getBooleanPointValue(0)) {
                       
              this.matCuu.setElement(row, bnEq - 1,
                  -1.0 * this.matCup.getElement(row, en1ExpEq - 1));
              this.matCuu.addElement(row, bnEq - 1,
                  -1.0 * this.matCup.getElement(row, en2ExpEq - 1));
              this.matCup.setElement(row, en1ExpEq - 1, -1.0 * aux);
              this.matCup.setElement(row, en2ExpEq - 1, 0.0);
              
            }

          } else {
            
            if (!en1.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(0)
                || !en2.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED)
                .getBooleanPointValue(0)) {
              
              print("\n * Undefined b. c.: potential and flux before or after CP " + bn.getLabel() 
                  + " unknown.\n");
              
            }
            
          }
        
        } else if (bnElements.size() == 1) {
          
          if (bn.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0)) {
            
            ElementNode en = bnElements.get(0).getIncidence()
                .get(bnElements.get(0).coincidesWithWhichIncidence(bn));
            
            int enExpEq = en.getElementNodeValues(ElementNode.EQUATIONS)
                  .getIntPointValue().get(0);
            
            double aux = this.matCuu.getElement(row, bnEq - 1);
            this.matCuu.setElement(row, bnEq - 1,
                -1.0 * this.matCup.getElement(row, enExpEq - 1));
            this.matCup.setElement(row, enExpEq - 1, -1.0 * aux);
            
          }
          
        }
        
      }
      
    }  
    
  }
  
  @Override
  public IVector getXp() {

    IVector vecXp = new IVector(getiSizeExpEqElementNodesDoF());

    for (Element e : getModel().getElementsList()) {

      BemElement be = (BemElement) e;

      // For discontinuous elements (not checked):
      // be.setElementPrescribedConditionsOnMapElementNodesMap();

      if (be.isActive()) {
        if (!be.isInternal()) {

          for (int i = 0; i < be.getIncidence().size(); i++) {
            ElementNode elmnode = be.getIncidence().get(i);
            BemNode node = (BemNode) elmnode.getNode();
            
            int row = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(0) - 1;

            if (elmnode
                .getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(0)) {
              
              double dq = ((DoublePointValues) elmnode.getElementNodeValues()
                  .get(ElementNode.DUAL_VARIABLE)).getDoublePointValue(0);
              
              vecXp.setElement(row, dq);
              
            } else if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(0)) {
              
              double du = 0.0;
              
              if (node.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {
                du = ((DoublePointValues) node.getNodeValues()
                    .get(Node.PRE_STATE_VARIABLE)).getDoublePointValue(0);
              }
              
              node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(0, du);

              vecXp.setElement(row, du);

            }

          }

        } else {

          // TODO
          
        }
      }
    }

    return vecXp;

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

      String formulation = pd.getFirstBieFormulationKey(ccp);

      if (ccp.isInternal() && ccp.isActive() 
          && formulation != null && !formulation.equals(BemProblemDriver.NONE)) {

        model.setSolutionOnNode(ccp, this.evaluateInternalPotential(ccp), Node.STATE_VARIABLE);
        print("CP: " + ccp.getLabel() + " ...[ok] \n");

      }
    }

    endFirstTimer("Internal potential evaluated in ");

  }
  
  /**
   * evaluateInternalPotential.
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

          // TODO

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
   * @return The contribution of this boundary element.
   */
  private IVector getBoundaryElementContribution(BemElement be, 
      HashMap<String, IMatrix> coefficients, String bieKey) {

    IMatrix m1 = coefficients.get(bieKey + BemElement.FIRST_KERNEL);
    IMatrix m2 = coefficients.get(bieKey + BemElement.SECOND_KERNEL);
    IVector potential = new IVector(1);

    for (int j = 0; j < be.getIncidence().size(); j++) {

      ElementNode cen = be.getIncidence().get(j);

      double du = cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(0);
      double dt = cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(0);
      double dm1 = m1.getElement(0, j);
      double dm2 = m2.getElement(0, j);
      potential.addElement(0, dt * dm1 - du * dm2);

    }

    return potential;

  }
  
  @Override
  public IVector getNu() {

    IVector vnu = new IVector(getSizeOfXu());

    return vnu;

  }
  
  @Override
  public void update() throws Exception {

    // -------------------------------------------------------------------------
    // (* Extrapolating potential values to geometric nodes *)

    BemModel model = ((BemModel) getModel());
    if (model.getGeometricNodesList().size() != 0) {
      model.extrapolateToGeometricNodesStateVariables();
    }

    // -------------------------------------------------------------------------

    getModel().update();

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

  @Override
  public IVector setProportionalLoad(LoadCombination lcomb, double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setConstantLoad(LoadCombination lcomb, double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getH() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getHu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getHp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public double getStrainEnergy() throws Exception {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setTempVarLoading(LoadCombination loadCombination, double actualLoadFactor, double previousLoadFactor, IVector propTempVarLd, IVector constTempVarLd) {
    // TODO Auto-generated method stub
    
  }

}
