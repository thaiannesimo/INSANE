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

import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.fundamentalsolution.FundamentalSolution;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class representing an explicit assembler for a getModel(). Assemble first BIE as:
 * 
 * <p>| Cuu | Cup | |Xu| |--|<br>
 * |-------|-------| |--| = |--|<br>
 * | --- | --- | |Xp| |--|
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since June 2011
 */
public class BemExplicit extends BemAssembler {

  /**
   * Represents the matrix Cuu in the smaller equation: CuuXu + CupXp = 0, derived from the state variable boundary
   * integral equation. Holds the coefficients relatives to the UNKNOWN state variable and dual variable at the boundary
   * of the model for the boundary nodes.
   */
  private IMatrix mCuu;

  /**
   * Represents the matrix Cup in the smaller equation: CuuXu + CupXp = 0, derived from the state variable boundary
   * integral equation. Holds the coefficients relatives to the KNOWN state variable and dual variable at the boundary
   * of the model for the boundary nodes.
   */
  private IMatrix mCup;

  /**
   * Represents the vector Xu in the smaller equation: CpuXu + CppXp = 0, derived from the state variable boundary
   * integral equation. May hold the values of the UNKNOWN boundary values after the solution of this assembler for the
   * state variable and dual variable at the boundary of the model.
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
  public void evaluateVariables(double f1, double f2) {

    BemModel model = ((BemModel) getModel());

    // --------------------------------------------------------------------------------
    // (* Evaluating and setting on model the state variable at all internal
    // nodes. *)

    if (model.getNumberOfActiveInternalNodes() != 0) {
      this.evaluateInternalDisplacements();
    }

    // ---------------------------------------------------------------------------------------------
    // (* Evaluating and setting on model the internal and dual internal
    // variable for all nodes. *)

    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    if (pd.getSecondBieKey() != BemProblemDriver.NONE) {
      this.evaluateSecondBie();
      model.evaluateThirdBieUsingElasticRelationship(pd.getSecondBieKey());
    }

    // ---------------------------------------------------------------------------------------------
    // (* Extrapolating and setting on model the internal and dual internal
    // variable for boundary. *)
    // (* This method is only called if the second BIE boundary formulation is
    // equal to NONE. *)

    if (pd.getSecondBieKey() != BemProblemDriver.NONE
        && pd.getSecondBieBoundaryFormulationKey() == BemProblemDriver.NONE) {
      model.extrapolateToBoundaryNodesSecondAndThirdBie();
    }

  }

  /** Evaluate the displacements at internal nodes. */
  public void evaluateInternalDisplacements() {

    startFirstTimer();

    int numberOfThreads = getNumberOfThreads();

    final BemModel model = ((BemModel) getModel());
    final BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());
    int numNodes = model.getNumberOfActiveInternalNodes(); // (*D*)

    if (numberOfThreads == 1 || numNodes < numberOfThreads) {

      // (* Only one thread for all collocation nodes. *)

      for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
        final BemNode ccp = (BemNode) nl.next();

        String formulation = pd.getFirstBieFormulationKey(ccp); // (*D*)

        if (ccp.isInternal() && ccp.isActive() && formulation != null && !formulation.equals(BemProblemDriver.NONE)) { // (*D*)

          model.setSolutionOnNode(ccp, this.evaluateInternalDisplacements(ccp), Node.STATE_VARIABLE); // (*D*)
          print("CP: " + ccp.getLabel() + " ...[ok] \n");

        }
      }

    } else {

      // (* Multiple threads. *)

      int nodesPerThread = numNodes / numberOfThreads;
      int remainder = numNodes % numberOfThreads;

      Thread[] threads = new Thread[numberOfThreads];

      for (int n = 0; n < numberOfThreads; n++) {

        final int bLimit = n * nodesPerThread;

        final int uLimit;
        if (n == numberOfThreads - 1) {
          uLimit = bLimit + nodesPerThread + remainder - 1;
        } else {
          uLimit = bLimit + nodesPerThread - 1;
        }

        threads[n] = new Thread() {

          public void run() {
            int check = 0;
            for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
              final BemNode ccp = (BemNode) nl.next();

              String formulation = pd.getFirstBieFormulationKey(ccp); // (*D*)

              if (ccp.isInternal() && ccp.isActive() && formulation != null && !formulation.equals(BemProblemDriver.NONE)) { // (*D*)

                if (bLimit <= check && check <= uLimit) {

                  model.setSolutionOnNode(ccp, evaluateInternalDisplacements(ccp), Node.STATE_VARIABLE); // (*D*)
                  print("CP: " + ccp.getLabel() + " ...[ok] \n");

                }
                check++;
              }
            }
          }
        };
      }
      try {
        for (int i = 0; i < numberOfThreads; i++) {
          threads[i].start();
        }
        for (int i = 0; i < numberOfThreads; i++) {
          threads[i].join();
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    endFirstTimer("Internal displacements evaluated in ");

  }

  /**
   * evaluateInternalDisplacements.
   * @param ccp A node.
   * @return A vector with the requested variable evaluated.
   */
  private IVector evaluateInternalDisplacements(BemNode ccp) {

    BemModel model = ((BemModel) getModel());
    int iDoF = ccp.getNumberOfDegreesOfFreedom();

    IVector vInternalDisplacements = new IVector(iDoF);

    BemNode nearestBoundaryNode = model.getNearestBoundaryNode(ccp);

    getFirstBieFormulation(ccp).contributionForInternalDisplacementsInfiniteDomain(model, vInternalDisplacements, ccp, nearestBoundaryNode);

    ListIterator<Element> elementslist = model.getElementsList().listIterator();
    while (elementslist.hasNext()) {
      BemElement element = (BemElement) elementslist.next();

      if (element.isActive()) {

        // (* Evaluating the boundary coefficients of the first integral
        // equation. *)
        HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
        element.getC(ccp, coefficients, BemElement.FIRST_BIE);

        if (!element.isInternal()) {

          getFirstBieFormulation(ccp).contributionForInternalDisplacements(vInternalDisplacements, ccp, element, nearestBoundaryNode, coefficients);

          vInternalDisplacements.add(getBoundaryElementContribution(element, coefficients, BemElement.FIRST_BIE));

          getBoundaryElementContributionConstantDomainLoad(ccp, element, vInternalDisplacements, BemElement.FIRST_BIE);

        }

        if (element.isInternal()) {

          vInternalDisplacements.add(getInternalElementContribution(element, coefficients, BemElement.FIRST_BIE + BemElement.THIRD_KERNEL));

        }
      }
    }

    getFirstBieFormulation(ccp).contributionForInternalDisplacementsFreeTerm(vInternalDisplacements, nearestBoundaryNode);

    return vInternalDisplacements;

  }

  /**
   * Evaluate the second variable at all nodes through the use of the respective integral equation.
   */
  public void evaluateSecondBie() {

    startFirstTimer();

    int numberOfThreads = getNumberOfThreads();

    final BemModel model = ((BemModel) getModel());
    final BemProblemDriver pd = ((BemProblemDriver) model.getProblemDriver());
    int numNodes = model.getNumberOfActiveNodes(); // (*D*)

    if (numberOfThreads == 1 || numNodes < numberOfThreads) {

      // (* Only one thread for all collocation nodes. *)

      for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
        final BemNode ccp = (BemNode) nl.next();

        String formulation = pd.getSecondBieFormulationKey(ccp); // (*D*)

        if (ccp.isActive() && formulation != null && !formulation.equals(BemProblemDriver.NONE)) { // (*D*)

          model.setSolutionOnNodeDegenerationConstitutiveVariables(ccp, evaluateSecondBie(ccp), pd.getSecondBieVariableLabel()); // (*D*)
          print("CP: " + ccp.getLabel() + " ...[ok] \n");

        }
      }

    } else {

      // (* Multiple threads. *)

      int nodesPerThread = numNodes / numberOfThreads;
      int remainder = numNodes % numberOfThreads;

      Thread[] threads = new Thread[numberOfThreads];

      for (int n = 0; n < numberOfThreads; n++) {

        final int bLimit = n * nodesPerThread;

        final int uLimit;
        if (n == numberOfThreads - 1) {
          uLimit = bLimit + nodesPerThread + remainder - 1;
        } else {
          uLimit = bLimit + nodesPerThread - 1;
        }

        threads[n] = new Thread() {

          public void run() {
            int check = 0;
            for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
              final BemNode ccp = (BemNode) nl.next();

              String formulation = pd.getSecondBieFormulationKey(ccp); // (*D*)

              if (ccp.isActive() && formulation != null && !formulation.equals(BemProblemDriver.NONE)) { // (*D*)

                if (bLimit <= check && check <= uLimit) {

                  model.setSolutionOnNodeDegenerationConstitutiveVariables(ccp, evaluateSecondBie(ccp), pd.getSecondBieVariableLabel()); // (*D*)
                  print("CP: " + ccp.getLabel() + " ...[ok] \n");

                }
                check++;
              }
            }
          }
        };
      }
      try {
        for (int i = 0; i < numberOfThreads; i++) {
          threads[i].start();
        }
        for (int i = 0; i < numberOfThreads; i++) {
          threads[i].join();
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    endFirstTimer("SecondBIE evaluated in ");

  }

  /**
   * Evaluate the requested variable at given node.
   * @param ccp A node.
   * @return A vector with the requested variable evaluated.
   */
  private IVector evaluateSecondBie(BemNode ccp) {

    BemAnalysisModel am = (BemAnalysisModel) getModel().getGlobalAnalysisModel();
    BemProblemDriver pd = ((BemProblemDriver) getModel().getProblemDriver());

    String formulation = pd.getSecondBieFormulationKey(ccp);

    // (* nSBVar - number of second BIE variables. *)
    int nSbVar = am.getNumberOfDualInternalVariables();
    int nDoF = am.getDofLabels().getSize();

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    HashMap<String, IVector> boundaryNormal = new HashMap<String, IVector>();
    IVector vNormal = new IVector(am.getDominion());
    HashMap<String, IVector> nodalDisplacementGradient = new HashMap<String, IVector>();
    IVector dGrad = new IVector(nDoF * nDoF);
    BemNode nearestBoundaryNode = null;
    ArrayList<BemElement> nbnElements = null;

    if (formulation.equals(BemProblemDriver.SELFREGULAR) || formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY)) {

      nearestBoundaryNode = ((BemModel) getModel()).getNearestBoundaryNode(ccp);
      nbnElements = ((BemModel) getModel()).getNodeBoundaryElements(nearestBoundaryNode);

      for (int i = 0; i < nbnElements.size(); i++) {
        String eLabel = nbnElements.get(i).getLabel();

        boundaryNormal.put(eLabel, nbnElements.get(i).getNodeNormal(nearestBoundaryNode));
        vNormal.add(boundaryNormal.get(eLabel));

        nodalDisplacementGradient.put(eLabel, nbnElements.get(i).getDisplacementGradient(nearestBoundaryNode));
        dGrad.add(nodalDisplacementGradient.get(eLabel));
      }

      vNormal.scale(1.0 / vNormal.norm());
      boundaryNormal.put("AVERAGE", vNormal);
      dGrad.scale(1.0 / nbnElements.size());
      nodalDisplacementGradient.put("AVERAGE", dGrad);

    }

    IVector classic = new IVector(nSbVar);
    IVector selfreg = new IVector(nSbVar);

    if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {

      ListIterator<Element> elementslistC = getModel().getElementsList().listIterator();
      while (elementslistC.hasNext()) {

        BemElement element = (BemElement) elementslistC.next();

        if (element.isActive()) {

          // (* Evaluating the boundary coefficients of the second integral
          // equation. *)
          HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
          element.getC(ccp, coefficients, BemElement.SECOND_BIE);

          if (!element.isInternal()) {

            // ---------------------------------------------------------
            // ---------------------------------------------------------
            // SELF-REGULAR FORMULATION BOUNDARY INTEGRATION TERMS
            // ---------------------------------------------------------
            // ---------------------------------------------------------

            if (formulation.equals(BemProblemDriver.SELFREGULAR)) {

              IMatrix mT = am.getDisplacementGradientTStressMatrix(ccp.getDgn().getMaterial().getMaterialValues());

              dGrad = checkWhichDisplacementGradient(element, nbnElements, nodalDisplacementGradient);

              // EVALUATION OF - tkL(P,xi) DikSR(p,xi)
              IMatrix mDn = coefficients.get(BemElement.SR_NORMAL_SECOND_BIE_FIRST_KERNEL);
              selfreg.sub((mDn.mul2(mT)).mul(dGrad));

              // EVALUATION OF + Uk,m(P) Xm(xi) SikSR(p,xi)
              IMatrix mSx = coefficients.get(BemElement.SR_COORDINATE_SECOND_BIE_SECOND_KERNEL);
              selfreg.add(mSx.mul(dGrad));

              // EVALUATION OF - Uk,m(P) Xm(P) SikSR(p,xi)
              IMatrix mS = coefficients.get(BemElement.SR_SECOND_BIE_SECOND_KERNEL);
              IMatrix mXp = am.getDisplacementGradientXMatrix(nearestBoundaryNode.getPoint().getCoords());
              selfreg.sub((mS.mul2(mXp)).mul(dGrad));

              // EVALUATION OF + Uk(P) SikSR(p, xi)
              for (int i = 0; i < mS.getNumRow(); i++) {
                for (int k = 0; k < nDoF; k++) {
                  double duPk = nearestBoundaryNode.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
                  selfreg.addElement(i, duPk * mS.getElement(i, k));
                }
              }
            }

            // ---------------------------------------------------------
            // ---------------------------------------------------------
            // CLASSIC FORMULATION BOUNDARY INTEGRATION TERMS
            // ---------------------------------------------------------
            // ---------------------------------------------------------

            classic.add(getBoundaryElementContribution(element, coefficients, BemElement.SECOND_BIE));

            getBoundaryElementContributionConstantDomainLoad(ccp, element, classic, BemElement.SECOND_BIE);

          }

          if (element.isInternal()) {

            // ---------------------------------------------------------
            // ---------------------------------------------------------
            // CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
            // ---------------------------------------------------------
            // ---------------------------------------------------------

            classic.add(getInternalElementContribution(element, coefficients, BemElement.SECOND_BIE + BemElement.THIRD_KERNEL));

          }
        }
      }
    }

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // CLASSICAL FORMULATION DOMAIN FREE TERM - (WORKING FOR INTERNAL POINTS -
    // YET TO BE GENERALIZED)
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    IVector freeterm = new IVector(nSbVar);

    if (formulation.equals(BemProblemDriver.CLASSICAL) || formulation.equals(BemProblemDriver.SELFREGULAR)) {

      ArrayList<BemElement> cppInternalElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
      for (int j = 0; j < cppInternalElements.size(); j++) {
        BemElement e = cppInternalElements.get(j);
        if (e.isActive()) {

          if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

            double aux = 0.0;
            if (ccp.isInternal()) {
              aux = 1.0;
            } else {
              aux = 0.5;
            }

            ElementNode elmNode = e.getIncidence().get(e.coincidesWithWhichIncidence(ccp));
            ArrayList<Double> dpv = e.getElementNodeInternalElementField(elmNode);

            if (dpv != null) {

              FundamentalSolution fs = ((BemProblemDriver) getModel().getProblemDriver()).getFundamentalSolution();
              IMatrix mFreeTerm = fs.getSecondBieFreeTerm(e.getSecondBieInternalElementFreeTerm(), ccp.getDgn().getMaterial().getMaterialValues());

              // ------------------------------------------

              if (((BemProblemDriver) e.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
                if (mFreeTerm.getNumRow() == mFreeTerm.getNumCol()) {

                  if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
                    for (int q = 0; q < mFreeTerm.getNumRow(); q++) {
                      mFreeTerm.addElement(q, q, 1.0);
                    }
                  }
                  if (e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
                    IMatrix mE = am.getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
                    mFreeTerm.add(mE);
                  }
                }
              }

              // ------------------------------------------

              for (int k = 0; k < dpv.size(); k++) {
                for (int i = 0; i < mFreeTerm.getNumRow(); i++) {

                  double ds = dpv.get(k);
                  double dFijkl = aux * mFreeTerm.getElement(i, k);
                  freeterm.addElement(i, ds * dFijkl / cppInternalElements.size());

                }
              }
            }
          }
        }
      }
    }

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // BOUNDARY RECOVERY - BOUNDARY FIELD CONTRIBUTION
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    IVector recoveredBoundaryValues = new IVector(nSbVar);

    if (formulation.equals(BemProblemDriver.SELFREGULAR) || formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY)) {

      IMatrix mRecoveryT = ((BemProblemDriver) getModel().getProblemDriver()).getDisplacementGradientSecondBieTMatrix(ccp, am);
      recoveredBoundaryValues.add(mRecoveryT.mul(nodalDisplacementGradient.get("AVERAGE")));

      if (am instanceof BemPlateReissnerMindlin) {

        IVector load = ((BemModel) getModel()).getConstantDomainLoadValue();

        if (load != null) {
          IMatrix qContribution = ((BemPlateReissnerMindlin) am).getQContributionForBoundaryRecovery(ccp.getDgn().getMaterial().getMaterialValues());
          IMatrix qRotation = ((BemPlateReissnerMindlin) am).getQRotationForBoundaryRecovery(boundaryNormal.get("AVERAGE"));
          recoveredBoundaryValues.add(qContribution.mul(load));
          recoveredBoundaryValues.mul(qRotation, recoveredBoundaryValues);
        }

        IVector traction = new IVector(3);

        for (int i = 0; i < nbnElements.size(); i++) {
          traction.add(nbnElements.get(i).getNodeTraction(ccp));
        }

        traction.scale(1.0 / nbnElements.size());

        IMatrix tRotation = ((BemPlateReissnerMindlin) am).getTRotationForBoundaryRecovery(boundaryNormal.get("AVERAGE"));
        recoveredBoundaryValues.add(tRotation.mul(traction));

      }

    }

    // ---------------------------------------------------------
    // ---------------------------------------------------------
    // BOUNDARY RECOVERY - DOMAIN FIELD CONTRIBUTION
    // ---------------------------------------------------------
    // ---------------------------------------------------------

    IVector recoveredDomainField = new IVector(nSbVar);

    if (formulation.equals(BemProblemDriver.BOUNDARY_RECOVERY)) {

      ArrayList<BemElement> ccpDomainElements = ((BemModel) getModel()).getNodeInternalElements(ccp);
      for (int r = 0; r < ccpDomainElements.size(); r++) {
        BemElement e = ccpDomainElements.get(r);
        if (e.isActive()) {
          if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD) || e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {

            for (int en = 0; en < nbnElements.size(); en++) {
              String eLabel = nbnElements.get(en).getLabel();

              ArrayList<Double> dpv = e.getElementNodeInternalElementField(e.getIncidence().get(e.coincidesWithWhichIncidence(ccp)));
              IMatrix mCmn = e.getInternalElementContributionToRecoveryDueToInitialFieldTerms(ccp, boundaryNormal.get(eLabel));

              // ------------------------------------------

              if (((BemProblemDriver) e.getProblemDriver()).getSecondBieKey().equals(BemProblemDriver.DUAL_INTERNAL_VARIABLE)) {
                if (mCmn.getNumRow() == mCmn.getNumCol()) {
                  if (e.getFieldLabel().equals(BemElement.PRESCRIBED_DUAL_INTERNAL_VARIABLE_FIELD)) {
                    for (int q = 0; q < mCmn.getNumRow(); q++) {
                      mCmn.addElement(q, q, 1.0);
                    }
                  }
                  if (e.getFieldLabel().equals(BemElement.PRESCRIBED_INTERNAL_VARIABLE_FIELD)) {
                    IMatrix mE = am.getDualInternalVariablesOperator(ccp.getDgn().getMaterial().getPs());
                    mCmn.add(mE);
                  }
                }
              }

              // ------------------------------------------

              mCmn.scale(1.0 / nbnElements.size());

              for (int i = 0; i < mCmn.getNumRow(); i++) {
                for (int k = 0; k < dpv.size(); k++) {
                  double ds = dpv.get(k);
                  double dCmn = mCmn.getElement(i, k);
                  recoveredDomainField.addElement(i, ds * dCmn / ccpDomainElements.size());
                }
              }
            }
          }
        }
      }
    }

    // ---------------------------------------------------------
    // ---------------------------------------------------------

    IVector nodalValue = new IVector(nSbVar);
    nodalValue.add(classic);
    nodalValue.add(selfreg);
    nodalValue.add(freeterm);
    nodalValue.add(recoveredBoundaryValues);
    nodalValue.add(recoveredDomainField);

    return nodalValue;

  }

  /**
   * Gets the contribution of a (boundary) element.
   * @param e The internal element to be integrated.
   * @param coefficients A matrix to hold the coefficients with the collocation point at cp.
   * @param bieKey The current BIE key.
   * @return The contribution of this (internal) element.
   */
  private IVector getBoundaryElementContribution(BemElement e, HashMap<String, IMatrix> coefficients, String bieKey) {

    IMatrix m1 = coefficients.get(bieKey + BemElement.FIRST_KERNEL);
    IMatrix m2 = coefficients.get(bieKey + BemElement.SECOND_KERNEL);
    IVector v = new IVector(m1.getNumRow());

    for (int j = 0; j < e.getIncidence().size(); j++) {

      ElementNode cen = e.getIncidence().get(j);
      int cenDoF = cen.getNumberOfDegreesOfFreedom();

      for (int k = 0; k < cenDoF; k++) {
        for (int i = 0; i < m1.getNumRow(); i++) {

          double du = cen.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(k);
          double dt = cen.getElementNodeValues(ElementNode.DUAL_VARIABLE).getDoublePointValue(k);
          double dm1 = m1.getElement(i, (cenDoF * j) + k);
          double dm2 = m2.getElement(i, (cenDoF * j) + k);
          v.addElement(i, dt * dm1 - du * dm2);

        }
      }
    }

    return v;

  }

  /**
   * Gets the contribution of a (internal) element.
   * @param e The internal element to be integrated.
   * @param coefficients A matrix to hold the coefficients with the collocation point at cp.
   * @param matrixKey The current matrix key.
   * @return The contribution of this (internal) element.
   */
  private IVector getInternalElementContribution(BemElement e, HashMap<String, IMatrix> coefficients, String matrixKey) {

    IMatrix m = coefficients.get(matrixKey);
    IVector v = new IVector(m.getNumRow());

    for (int j = 0; j < e.getIncidence().size(); j++) {

      ArrayList<Double> dpv = e.getElementNodeInternalElementField(e.getIncidence().get(j));

      if (dpv != null) {
        for (int k = 0; k < dpv.size(); k++) {
          for (int i = 0; i < m.getNumRow(); i++) {
            double ds = dpv.get(k);
            double dFs = m.getElement(i, (dpv.size() * j) + k);
            v.addElement(i, ds * dFs);
          }
        }
      }
    }

    return v;

  }

  /**
   * Gets the contribution of a (boundary) element if a constant load is applied over all domain.
   * @param ccp The collocation point.
   * @param e The element to be integrated.
   * @param v A IVector.
   * @param bieKey The current matrix key.
   */
  private void getBoundaryElementContributionConstantDomainLoad(BemNode ccp, BemElement e, IVector v, String bieKey) {

    BemModel model = ((BemModel) getModel());

    if (model.hasConstantDomainLoad()) {

      IVector load = model.getConstantDomainLoadValue();
      HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
      e.getC(ccp, coefficients, bieKey + BemElement.CDLTB_KERNEL);
      IMatrix mP = coefficients.get(bieKey + BemElement.CDLTB_KERNEL);

      for (int alpha = 0; alpha < e.getIncidence().size(); alpha++) {
        IMatrix mPa = mP.getMatrix(0, alpha * load.getSize(), v.getSize(), alpha * load.getSize() + load.getSize());
        v.add(mPa.mul(load));
      }

    }

  }

  /**
   * Evaluate the requested variable at all nodes.
   * @param element A BemElement that is being integrated.
   * @param nbnElements An ArrayList with all the elements which share the current collocation point.
   * @param nodalDisplacementGradient A HashMap with the displacement gradient evaluated for each element which share
   *          the current collocation point and also the average.
   * @return A vector with the correct displacement gradient to be considered.
   */
  private IVector checkWhichDisplacementGradient(BemElement element, ArrayList<BemElement> nbnElements, HashMap<String, IVector> nodalDisplacementGradient) {
    IVector dGrad = null;
    boolean currentElement = false;
    for (int j = 0; j < nbnElements.size(); j++) {
      if (nbnElements.get(j).getLabel().equals(element.getLabel())) {
        dGrad = nodalDisplacementGradient.get(element.getLabel());
        currentElement = true;
      } else {
        if (!currentElement) {
          dGrad = nodalDisplacementGradient.get("AVERAGE");
        }
      }
    }
    return dGrad;
  }

  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------
  // -----------------------------------------------------------------------------------------------------------------------------------------------------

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
  public void assembleMatricesRowsForGivenNode(HashMap<String, IMatrix> matrices, BemNode ccp) {

    BemModel model = ((BemModel) getModel());
    ArrayList<BemElement> ccpElements = model.getNodeBoundaryElements(ccp);

    getFirstBieFormulation(ccp).contributionForBoundaryDiagonalClassicalFreeTerm(mCuu, mCup, ccp, ccpElements);
    getFirstBieFormulation(ccp).contributionForBoundaryDiagonalInfiniteDomain(model, mCuu, mCup, ccp, ccpElements);

    for (Iterator<Element> el = model.getElementsList().iterator(); el.hasNext();) {
      BemElement element = (BemElement) el.next();
      if (element.isActive()) {

        assembleFirstBie(ccp, element, ccpElements);

      }
    }

  }

  /**
   * Assemble the system matrices for a given boundary node.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   */
  private void assembleFirstBie(BemNode ccp, BemElement element, ArrayList<BemElement> ccpElements) {

    // (* Evaluating the boundary coefficients of the first integral equation.
    // *)
    HashMap<String, IMatrix> coefficients = new HashMap<String, IMatrix>();
    element.getC(ccp, coefficients, BemElement.FIRST_BIE);

    if (!ccp.isInternal()) {

      getFirstBieFormulation(ccp).contributionForDiagonalTerms((BemModel) getModel(), mCuu, mCup, ccp, element, coefficients);

      assembleBieClassicTerms(BemElement.FIRST_BIE, Node.EQUATIONS, mCuu, mCup, null, ccp, element, ccpElements,
          coefficients, 1.0);

    }

  }

  @Override
  public void numberEquations() {

    BemModel model = ((BemModel) getModel());

    int nunEqBoundaryDoF = 0;
    int nunExpEqElementNodesDoF = 0;

    int nunEqInternalDoF = 0;
    int nunBoundaryAndInternalDiv = 0;

    for (Node n : model.getNodesList()) {
      BemNode bn = (BemNode) n;

      if (bn.isActive()) {

        if (!bn.isInternal()) {
          for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
            nunEqBoundaryDoF++;
            bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqBoundaryDoF);
          }
        }

        if (bn.isInternal()) {
          for (int i = 0; i < bn.getNodeValues(Node.EQUATIONS).getSize(); i++) {
            nunEqInternalDoF++;
            bn.getNodeValues(Node.EQUATIONS).setPointValueAsInt(i, nunEqInternalDoF);
          }
        }

        if (model.nodeActiveInitialField(bn)) {
          for (int j = 0; j < bn.getNodeValues(Node.DIVEQUATIONS).getSize(); j++) {
            nunBoundaryAndInternalDiv++;
            bn.getNodeValues(Node.DIVEQUATIONS).setPointValueAsInt(j, nunBoundaryAndInternalDiv);
          }
        }

      }

    }

    ListIterator<Element> elements = getModel().getElementsList().listIterator();
    while (elements.hasNext()) {

      BemElement element = (BemElement) elements.next();

      if (element.isActive()) {

        for (int i = 0; i < element.getIncidence().size(); i++) {

          ElementNode elmnode = element.getIncidence().get(i);

          for (int j = 0; j < elmnode.getElementNodeValues(ElementNode.EQUATIONS).getSize(); j++) {
            nunExpEqElementNodesDoF++;
            elmnode.getElementNodeValues(ElementNode.EQUATIONS).setPointValueAsInt(j, nunExpEqElementNodesDoF);
          }
        }
      }
    }

    IMatrix mCuu = new IMatrix(nunEqBoundaryDoF, nunEqBoundaryDoF);
    this.mCuu = mCuu;

    IMatrix mCup = new IMatrix(nunEqBoundaryDoF, nunExpEqElementNodesDoF);
    this.mCup = mCup;

    IVector vXu = new IVector(nunEqBoundaryDoF);
    this.vXu = vXu;

    setSizeOfXu(nunEqBoundaryDoF);

    setiSizeExpEqElementNodesDoF(nunExpEqElementNodesDoF);

  }

  @Override
  public IVector getNu() {

    IVector vNu = new IVector(getSizeOfXu());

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
                IMatrix mP = coefficients.get(BemElement.FIRST_BIE + BemElement.CDLTB_KERNEL).getMatrix(0, alpha * load.getSize(), load.getSize(), alpha * load.getSize() + load.getSize());
                IVector aux = mP.mul(load);
                vNu.add2(aux, ccpEquations.get(0) - 1);
              }
            }
          }
        }
      }
    }

    return vNu;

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
