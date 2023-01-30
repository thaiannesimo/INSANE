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

import br.ufmg.dees.insane.analysismodel.BemPlateReissnerMindlin;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterFlame;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterMukherjee;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.BemImplicitAdapterStandard;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.DiagonalTerms;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.DiagonalTermsClassical;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.DiagonalTermsIndirectCpvElasticity;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.DiagonalTermsIndirectCpvPlates;
import br.ufmg.dees.insane.assembler.bemdiagonalevaluation.DiagonalTermsSelfRegular;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.element.BemElement;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.bemmodel.problemdriver.BemProblemDriver;
import br.ufmg.dees.insane.model.femmodel.FemModel;
import br.ufmg.dees.insane.model.femmodel.NonLocalFemModel;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhaseFieldPhysicallyNonLinear;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
import br.ufmg.dees.insane.model.hpcloudmodel.model.HpCloudModel;
import br.ufmg.dees.insane.model.mfreemodel.MfreeModel;
import br.ufmg.dees.insane.model.xfemmodel.XFemModel;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.solver.BabuskaCholesky;
import br.ufmg.dees.insane.util.linearalgebra.solver.BabuskaCrout;
import br.ufmg.dees.insane.util.linearalgebra.solver.BabuskaPccgDiag;
import br.ufmg.dees.insane.util.linearalgebra.solver.BabuskaPccgIncompleteCholesky;
import br.ufmg.dees.insane.util.linearalgebra.solver.BabuskaSuiteSparse;
import br.ufmg.dees.insane.util.linearalgebra.solver.Cholesky;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtDenseBiConjugateGradient;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtDenseCholeskyDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtDenseConjugateGradient;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtDenseLuDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtDenseQrDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtSparseBiConjugateGradient;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtSparseCholeskyDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtSparseConjugateGradient;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtSparseLuDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.solver.ColtSparseQrDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.solver.Crout;
import br.ufmg.dees.insane.util.linearalgebra.solver.Flame;
import br.ufmg.dees.insane.util.linearalgebra.solver.Jeigen;
import br.ufmg.dees.insane.util.linearalgebra.solver.PreConditionedConjugateGradient;
import br.ufmg.dees.insane.util.linearalgebra.solver.PreConditionedConjugateGradientIncompleteCholesky;
import br.ufmg.dees.insane.util.linearalgebra.solver.SkylineLdlt;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver;
import br.ufmg.dees.insane.util.linearalgebra.solver.SuiteSparse;
import br.ufmg.dees.insane.util.linearalgebra.solver.Solver.SolverType;
import br.ufmg.dees.insane.util.loads.LoadCase;
import br.ufmg.dees.insane.util.loads.LoadCombination;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Set;

/**
 * A abstract class representing an assembler for a BemModel.
 * @author Filipe Emanuel, Tatiana Ribeiro, Roque Pitangueira
 * @since October 2012
 */
public abstract class BemAssembler implements Assembler {

  /** The BemModel of this Assembler. */
  protected BemModel bemmodel;

  /** The number of EqBoundaryDoF. */
  private int iSizeEqBoundaryDoF;

  /** The number of EqInternalDoF. */
  private int iSizeEqInternalDoF;

  /** The number of ExpEqBoundaryElementNodesDoF. */
  private int iSizeExpEqBoundaryElementNodesDoF;

  /** The size of the vector Xu. */
  private int sizeOfXu;

  /** The size of the vector Xp. */
  private int sizeOfXp;

  /** For multiThreading. */
  private int numberOfThreads = 3;

  /**
   * For the diagonal terms evaluation. It is defined and set in init() method.
   */
  private DiagonalTerms firstBieFormulationBoundary;

  /**
   * For the diagonal terms evaluation. It is defined and set in init() method.
   */
  private DiagonalTerms firstBieFormulationDomain;

  /** Temporary. For timing tests. */
  private boolean print = false;

  /** Temporary. For timing tests. */
  private long firstStartingTime;

  /** Temporary. For timing tests. */
  private long secondStartingTime;

  /** Indicates if the equation system is singular or not. */
  private boolean isSingular = false;

  /** The vector vXp. */
  private IVector vXp;

  private BemAssemblerType bemAssemblerType;

  @Override
  public boolean isSingular() {
    return isSingular;
  }

  @Override
  public int getSizeOfXu() {
    return sizeOfXu;
  }

  @Override
  public int getSizeOfXp() {
    return sizeOfXp;
  }

  @Override
  public void setSingular(boolean a) {
    isSingular = a;
  }

  @Override
  public void setSizeOfXu(int a) {
    sizeOfXu = a;
  }

  @Override
  public void setSizeOfXp(int a) {
    sizeOfXp = a;
  }

  @Override
  public void setModel(Model a) {
    bemmodel = (BemModel) a;
  }

  @Override
  public Model getModel() {
    return bemmodel;
  }

  @Override
  public IMatrix getCpu() {
    return null;
  }

  @Override
  public IMatrix getCpp() {
    return null;
  }

  @Override
  public IVector getEp() {
    return null;
  }

  @Override
  public IVector getNp() {
    return null;
  }

  @Override
  public IVector getEu() {
    return null;
  }

  @Override
  public void update() throws Exception {
    getModel().update();
  }

  /**
   * getiSizeEqBoundaryDoF.
   * @return The matrix iSizeEqBoundaryDoF.
   */
  public int getiSizeEqBoundaryDoF() {
    return iSizeEqBoundaryDoF;
  }

  /**
   * getiSizeEqInternalDoF.
   * @return The matrix iSizeEqInternalDoF.
   */
  public int getiSizeEqInternalDoF() {
    return iSizeEqInternalDoF;
  }

  /**
   * getiSizeExpEqElementNodesDoF.
   * @return The matrix iSizeExpEqBoundaryElementNodesDoF.
   */
  public int getiSizeExpEqElementNodesDoF() {
    return iSizeExpEqBoundaryElementNodesDoF;
  }

  /**
   * setiSizeEqBoundaryDoF.
   * @param iSizeEqBoundaryDoF The number of equations.
   */
  public void setiSizeEqBoundaryDoF(int iSizeEqBoundaryDoF) {
    this.iSizeEqBoundaryDoF = iSizeEqBoundaryDoF;
  }

  /**
   * setiSizeEqInternalDoF.
   * @param iSizeEqInternalDoF The number of equations.
   */
  public void setiSizeEqInternalDoF(int iSizeEqInternalDoF) {
    this.iSizeEqInternalDoF = iSizeEqInternalDoF;
  }

  /**
   * setiSizeExpEqElementNodesDoF.
   * @param iSizeExpEqBoundaryElementNodesDoF The number of equations.
   */
  public void setiSizeExpEqElementNodesDoF(int iSizeExpEqBoundaryElementNodesDoF) {
    this.iSizeExpEqBoundaryElementNodesDoF = iSizeExpEqBoundaryElementNodesDoF;
  }
  
  @Override
  public void init() {

    bemmodel.init();
    bemmodel.setInitialElastic(bemmodel.getDegenerationsList().get(0).getMaterial().getPs());
    this.numberEquations();
    setDiagonalTerms();
    assembleMatrices();

  }

  @Override
  public void init(Node node) {
    // TODO Auto-generated method stub
  }

  @Override
  public void init(ArrayList<Node> nodesList) {
    // TODO Auto-generated method stub
  }

  /** Assemble the matrix system. */
  public void assembleMatrices() {

    startFirstTimer();

//    final String filepath = "/home/ramon/insane/matrices.obj";  // google cloud
//    final String filepath = "/home/ramonpsilva/insane/matrices.obj";  // google cloud
//    final String filepath = "/home/ramon/Documents/peixoto/insane/matrices.obj";
//    final String filepath = "/home/ramon/Documents/insane/alisson/matrices.obj";
//    final String filepath = "C:/Insane/files/matrices.obj";
    final String filepath = "./matrices.obj";
    boolean assemble = true;
    File matObj = new File(filepath);
    if (matObj.exists()) {
      assemble = false;
    }
    
    if (assemble) {
      final HashMap<String, IMatrix> matrices = initMatrices();
      BemModel model = ((BemModel) getModel());
      int numCollocationNodes = getNumberOfCollocationNodes();
      if (numberOfThreads == 1 || numCollocationNodes < numberOfThreads) {
        // (* Only one thread for all collocation nodes. *)
        for (Iterator<Node> nl = model.getNodesList().iterator(); nl.hasNext();) {
          final BemNode ccp = (BemNode) nl.next();
          if (getCollocationPointCondition(ccp)) {
            assembleMatricesRowsForGivenNode(matrices, ccp);
            print("CP: " + ccp.getLabel() + " ...[ok] \n");
          }
        }
      } else {
        // (* Multiple threads. *)
        int nodesPerThread = numCollocationNodes / numberOfThreads;
        int remainder = numCollocationNodes % numberOfThreads;
        Thread[] threads = new Thread[numberOfThreads];
        for (int n = 0; n < numberOfThreads; n++) {
          final int bLimit = n * nodesPerThread;
          final int uLimit;
          if (n == numberOfThreads - 1) {
            uLimit = bLimit + nodesPerThread + remainder;// - 1;
          } else {
            uLimit = bLimit + nodesPerThread;// - 1;
          }
          threads[n] = new Thread() {
          public void run() {
            //int check = 0;
            //int iter = 1;
            ArrayList<Node> nl = BemAssembler.this.getModel().getNodesList();
            for (int node = bLimit; node < uLimit; node++) {
              //for (Iterator<Node> nl = BemAssembler.this.getModel().getNodesList().iterator(); nl.hasNext();) {
              //final BemNode ccp = (BemNode) nl.next();
              final BemNode ccp = (BemNode) nl.get(node);
              if (BemAssembler.this.getCollocationPointCondition(ccp)) {
                //if (bLimit <= check && check <= uLimit) {
                BemAssembler.this.assembleMatricesRowsForGivenNode(matrices, ccp);
                //BemAssembler.this.print("CP: " + ccp.getLabel() + " [ok]");
                BemAssembler.this.print("CP: " + ccp.getLabel() + " [ok] (" + Thread.currentThread().getName() + ")\n");
//              if (iter <= nodesPerThread) {
//                //int a = 100 - (100 * (uLimit + 1 - iter) / (nodesPerThread));
//                int a = 100 - (100 * (uLimit - iter) / (nodesPerThread));
//                BemAssembler.this.print(" <=> +-" + a + "% of 1st thread\n");
//              } else {
//                BemAssembler.this.print("\n");
//              }
//              }
//              check++;
//              iter++;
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
      // writes object 'matrices' to file
      try {
        FileOutputStream fo = new FileOutputStream(filepath);
        ObjectOutputStream oo = new ObjectOutputStream(fo);
        oo.writeObject(matrices);
        oo.close();
        System.out.println("\nThe Object (matrices) was succesfully written to file: matrices.obj");

      } catch (Exception ex) {
        ex.printStackTrace();
      }
      prepareMatrices(matrices);
    } 
    // Read 'matrices' from file
    else {
      HashMap<String, IMatrix> matricesObj = null;
      try {
        FileInputStream fi = new FileInputStream(filepath);
        ObjectInputStream oi = new ObjectInputStream(fi);
        matricesObj = (HashMap<String, IMatrix>) oi.readObject();
        oi.close();
        System.out.println("\nThe Object (matrices) was succesfully read from file");
      } catch (Exception ex) {
        ex.printStackTrace();
      }
      prepareMatrices(matricesObj);
    }
    endFirstTimer("Assembled in ");

  }

  /**
   * Inits Matrices.
   * @return A HashMap of String, IMatrix.
   */
  public abstract HashMap<String, IMatrix> initMatrices();

  /**
   * prepareMatrices.
   * @param matrices A map with the system matrices.
   */
  public abstract void prepareMatrices(HashMap<String, IMatrix> matrices);

  /**
   * getNumberOfCollocationNodes.
   * @return The number of collocation nodes.
   */
  public abstract int getNumberOfCollocationNodes();

  /**
   * getCollocationPointCondition.
   * @param ccp A BemNode.
   * @return A boolean.
   */
  public abstract boolean getCollocationPointCondition(BemNode ccp);

  /**
   * assembleMatricesRowsForGivenNode.
   * @param matrices A map with the system matrices.
   * @param ccp Current collocation point.
   */
  public abstract void assembleMatricesRowsForGivenNode(HashMap<String, IMatrix> matrices, BemNode ccp);

  /**
   * Assemble the matrix system of the first BIE for the boundary nodes.
   * @param bieKey The current BIE key.
   * @param eqs The eqs key.
   * @param matA A IMatrix.
   * @param matB A IMatrix.
   * @param matQ A IMatrix.
   * @param ccp Current collocation point.
   * @param element Current integration element.
   * @param ccpElements A list with all the boundary elements which share ccp.
   * @param coefficients A matrix which holds the coefficients with the collocation point at cp.
   * @param sign A double.
   */
  public void assembleBieClassicTerms(String bieKey, String eqs,
      IMatrix matA, IMatrix matB, IMatrix matQ, BemNode ccp, BemElement element,
      ArrayList<BemElement> ccpElements, HashMap<String, IMatrix> coefficients, double sign) {

    ArrayList<Integer> ccpEquations = ccp.getNodeValues(eqs).getIntPointValue();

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

        ArrayList<Integer> cenEquations = cen.getNode().getNodeValues(Node.EQUATIONS).getIntPointValue();
        ArrayList<Integer> cenExpEquations = cen.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();

        for (int k = 0; k < ccpEquations.size(); k++) {
          for (int r = 0; r < cenExpEquations.size(); r++) {

            // -----------------------------------------------------------------------------------------
            // (* Checking if the element node "alpha"'s node is restrained in the "r" DOF direction. *)

            // >> (* DISPLACEMENT PRESCRIBED. *)
            if (cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              matB.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1,
                  -matT.getElement(k, cenExpEquations.size() * alpha + r));
            }
            // >> (* DISPLACEMENT NOT PRESCRIBED. *)
            if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
              matA.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1,
                  sign * matT.getElement(k, cenExpEquations.size() * alpha + r));
            }

            // ---------------------------------------------------------------------------------------------
            // (* Checking if the element node "alpha" has tractions prescribed in the "r" DOF direction. *)

            // >> (* TRACTION PRESCRIBED. *)
            if (cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              if (!cen.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(r)) {
                matB.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1,
                    matU.getElement(k, cenExpEquations.size() * alpha + r));
              }
            }
            // >> (* TRACTION NOT PRESCRIBED. *)
            if (!cen.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(r)) {
              matA.addElement(ccpEquations.get(k) - 1, cenEquations.get(r) - 1,
                  sign * -matU.getElement(k, cenExpEquations.size() * alpha + r));
            }
          }
        }
      }

    } else {

      // ---------------------------------------------------------
      // ---------------------------------------------------------
      // CLASSIC FORMULATION DOMAIN INTEGRATION TERMS
      // ---------------------------------------------------------
      // ---------------------------------------------------------

      IMatrix matRijk = coefficients.get(bieKey + BemElement.THIRD_KERNEL);

      for (int i = 0; i < element.getIncidence().size(); i++) {
        for (int k = 0; k < ccpEquations.size(); k++) {

          // --------------------------------------------------------------------------------
          // (* Adding contribution of internal elements which approximate
          // prescribed conditions on the B matrices. *)

          if (!element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenExpEquations = element.getIncidence().get(i).getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue();
            for (int r = 0; r < cenExpEquations.size(); r++) {
              matB.addElement(ccpEquations.get(k) - 1, cenExpEquations.get(r) - 1,
                  matRijk.getElement(k, cenExpEquations.size() * i + r));
            }

          }

          // --------------------------------------------------------------------------------
          // (* Adding contribution of internal elements which approximate a
          // initial field on the Q matrices. *)

          if (element.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {

            ArrayList<Integer> cenDivEquations = element.getIncidence().get(i).getNode()
                .getNodeValues(Node.DIVEQUATIONS).getIntPointValue();
            for (int r = 0; r < cenDivEquations.size(); r++) {
              matQ.addElement(ccpEquations.get(k) - 1, cenDivEquations.get(r) - 1,
                  matRijk.getElement(k, cenDivEquations.size() * i + r));
            }

          }

        }
      }
    }
  }

  @Override
  public IVector getXp() {
    mountXp();
    return vXp;
  }

  /**
   * This method sets up the assembler Xp vector which holds all prescribed boundary and domain values.
   * 
   * <p>Also sets up:
   * 
   * <p>- the prescribed displacements values in the correspondent NODE'S map with the key "STATE VARIABLE".
   * 
   * <p>- the prescribed boundary tractions and body forces values in the correspondent ELEMENTNODE'S map with the key
   * "DUAL VARIABLE".
   * 
   * <p>OBS.: this procedure is done for the model unknowns values in the sister method setXu(), after the solving of the
   * system.
   */
  public void mountXp() {

    IVector vXp = new IVector(getiSizeExpEqElementNodesDoF());

    for (Element e : getModel().getElementsList()) {

      BemElement be = (BemElement) e;

      be.setElementPrescribedConditionsOnMapElementNodesMap();

      if (be.isActive()) {
        if (!be.isInternal()) {

          for (int i = 0; i < be.getIncidence().size(); i++) {
            ElementNode elmnode = be.getIncidence().get(i);
            BemNode node = (BemNode) elmnode.getNode();

            for (int j = 0; j < node.getNodeValues(Node.RESTRAINTS).getSize(); j++) {

              if (elmnode.getElementNodeValues(ElementNode.TRACTION_PRESCRIBED).getBooleanPointValue(j)) {
                double dt = ((DoublePointValues) elmnode.getElementNodeValues().get(ElementNode.DUAL_VARIABLE)).getDoublePointValue(j);
                int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
                vXp.setElement(tempRow - 1, dt);
              }

              if (node.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(j)) {
                double du = 0.0;
                if (node.getNodeValues().containsKey(Node.PRE_STATE_VARIABLE)) {
                  du = ((DoublePointValues) node.getNodeValues().get(Node.PRE_STATE_VARIABLE)).getDoublePointValue(j);
                }
                node.getNodeValues(Node.STATE_VARIABLE).setPointValueAsDouble(j, du);

                int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
                vXp.setElement(tempRow - 1, du);

              }
            }
          }

        } else {

          if (!be.getFieldLabel().equals(BemElement.INITIAL_FIELD)) {
            for (int i = 0; i < be.getIncidence().size(); i++) {
              ElementNode elmnode = be.getIncidence().get(i);
              ArrayList<Double> dpv = be.getElementNodeInternalElementField(elmnode);
              if (dpv != null) {
                for (int j = 0; j < dpv.size(); j++) {
                  int tempRow = elmnode.getElementNodeValues(ElementNode.EQUATIONS).getIntPointValue(j);
                  vXp.setElement(tempRow - 1, dpv.get(j));
                }
              }
            }
          }
        }
      }
    }

    this.vXp = vXp;

  }

  /**
   * getFirstBieFormulation.
   * @param n A BemNode.
   * @return The firstBIEformulationBoundary attribute.
   */
  public DiagonalTerms getFirstBieFormulation(BemNode n) {
    if (!n.isInternal()) {
      return firstBieFormulationBoundary;
    } else {
      return firstBieFormulationDomain;
    }
  }

  /**
   * setFirstBieFormulationBoundary.
   * @param firstBieFormulationBoundary The firstBIEformulationBoundary to be set as attribute.
   */
  public void setFirstBieFormulationBoundary(DiagonalTerms firstBieFormulationBoundary) {
    this.firstBieFormulationBoundary = firstBieFormulationBoundary;
  }

  /**
   * setFirstBieFormulationDomain.
   * @param firstBieFormulationDomain The firstBIEformulationDomain to be set as attribute.
   */
  public void setFirstBieFormulationDomain(DiagonalTerms firstBieFormulationDomain) {
    this.firstBieFormulationDomain = firstBieFormulationDomain;
  }

  /**
   * getPrintStatus.
   * @return The print variable current value.
   */
  public boolean getPrintStatus() {
    return print;
  }

  /**
   * getNumberOfThreads.
   * @return The numberOfThreads.
   */
  public int getNumberOfThreads() {
    return numberOfThreads;
  }

  /**
   * setPrint.
   * @param print The boolean to be set as attribute.
   */
  public void setPrint(boolean print) {
    this.print = print;
  }

  /**
   * setNumberOfThreads.
   * @param numberOfThreads The int to be set as attribute.
   */
  public void setNumberOfThreads(int numberOfThreads) {
    this.numberOfThreads = numberOfThreads;
  }

  /**
   * evaluateVariables.
   * @param f1 A double.
   * @param f2 A double.
   */
  public abstract void evaluateVariables(double f1, double f2);

  /** Instantiate the diagonal term of this assembler. */
  protected void setDiagonalTerms() {

    BemProblemDriver pd = (BemProblemDriver) bemmodel.getProblemDriver();

    if (pd.getFirstBieBoundaryFormulationKey().equals(BemProblemDriver.CLASSICAL)) {
      firstBieFormulationBoundary = new DiagonalTermsClassical();
    }

    if (pd.getFirstBieBoundaryFormulationKey().equals(BemProblemDriver.SELFREGULAR)) {
      firstBieFormulationBoundary = new DiagonalTermsSelfRegular();
    }

    if (pd.getFirstBieBoundaryFormulationKey().equals(BemProblemDriver.INDIRECTCPV)) {
      if (bemmodel.getGlobalAnalysisModel() instanceof BemPlateReissnerMindlin) {
        firstBieFormulationBoundary = new DiagonalTermsIndirectCpvPlates();
      } else {
        firstBieFormulationBoundary = new DiagonalTermsIndirectCpvElasticity();
      }
    }

    if (pd.getFirstBieDomainFormulationKey().equals(BemProblemDriver.CLASSICAL)) {
      firstBieFormulationDomain = new DiagonalTermsClassical();
    }

    if (pd.getFirstBieDomainFormulationKey().equals(BemProblemDriver.SELFREGULAR)) {
      firstBieFormulationDomain = new DiagonalTermsSelfRegular();
    }

  }

  /** Start timer (and print a heading if variable print is true). */
  public void startFirstTimer() {
    firstStartingTime = System.currentTimeMillis();
  }

  /**
   * End timer (and print the time spent (difference) if variable print is true).
   * @param s A string containing the header to be printed.
   */
  public void endFirstTimer(String s) {
    long end = System.currentTimeMillis();
    float seconds = (end - firstStartingTime) / 1000F;
    if (print) {
      //System.out.print(s + " [" + Float.toString(seconds) + " seconds]\n\n");
      //System.out.print(s + " [" + Float.toString(seconds) + " seconds = " + Float.toString(seconds / 60F) + " minutes]\n\n");
      System.out.print(s + " [" + String.valueOf(seconds) + " seconds = " + String.valueOf(seconds / 60F) + " minutes]\n\n");
      System.out.flush();
    }
  }

  /**
   * Start timer (and print a heading if variable print is true).
   * @param s A string containing the header to be printed.
   */
  public void startSecondTimer(String s) {
    secondStartingTime = System.currentTimeMillis();
    if (print) {
      System.out.print(s);
      System.out.flush();
    }
  }

  /**
   * End timer (and print the time spent (difference) if variable print is true).
   */
  public void endSecondTimer() {
    long end = System.currentTimeMillis();
    float seconds = (end - secondStartingTime) / 1000F;
    if (print) {
      // System.out.print(" [" + Float.toString(seconds) + " seconds]\n");
      System.out.print(" [" + String.valueOf(seconds) + " seconds]\n");
      System.out.flush();
    }
  }

  /**
   * Just to organize printing while verifying code.
   * @param s A string to be printed.
   */
  public void print(String s) {
    if (print) {
      System.out.print(s);
      System.out.flush();
    }
  }

  @Override
  public int getSizeOfX() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public void setSizeOfX(int a) {
    // TODO Auto-generated method stub
  }

  @Override
  public void setXp() {
    // TODO Auto-generated method stub
  }

  public void setCuu(IMatrix mCuu) {
    // TODO Auto-generated method stub
  }

  public void setCup(IMatrix mCup) {
    // TODO Auto-generated method stub
  }

  public void setCpu(IMatrix mCpu) {
    // TODO Auto-generated method stub
  }

  public void setCpp(IMatrix mCpp) {
    // TODO Auto-generated method stub
  }

  @Override
  public IMatrix getA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setNu(IVector ru) {
    // TODO Auto-generated method stub
  }

  @Override
  public IVector getX() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDerivedXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  @Override
  public IVector getDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setDerivedXp() {
    // TODO Auto-generated method stub

  }

  @Override
  public IVector getDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getSecondDerivedX() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setSecondDerivedXu(IVector xu) {
    // TODO Auto-generated method stub

  }

  @Override
  public IVector getSecondDerivedXu() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setSecondDerivedXp() {
    // TODO Auto-generated method stub
  }

  @Override
  public IVector getSecondDerivedXp() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getN() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getE() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getFp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalC() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalCuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalA() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalApu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalAup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalApp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalAuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalB() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBpu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBup() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBpp() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalBuu() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void initEquations() {
    // TODO Auto-generated method stub
  }

  @Override
  public void numberEquations(Node node) {
    // TODO Auto-generated method stub
  }

  @Override
  public void numberEquations(ArrayList<Node> nodesList) {
    // TODO Auto-generated method stub
  }

  @Override
  public void assignInitialState() {
    // TODO Auto-generated method stub
  }

  @Override
  public IVector setProportionalLoad(double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setProportionalLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setConstantLoad(double time) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector setConstantLoad() throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void clean() {
    // TODO Auto-generated method stub
  }

  @Override
  public void setIterationEnd() {
    // TODO Auto-generated method stub
  }

  @Override
  public void addLoading(LoadCombination lc) {
    this.addLoading(lc, 0.0);
  }

  @Override
  public void addLoading(LoadCombination lc, double time) {

    initLoading();

    Iterator<LoadCase> iterator = lc.getLoadCasesList().iterator();
    while (iterator.hasNext()) {
      LoadCase lcase = iterator.next();

      // Setting element line loads
      HashMap<Element, ArrayList<ElementLoad>> elmap = getModel().getLoading(lcase.getLabel()).getElmLineLoads();
      Set<Element> elmLineKeys = elmap.keySet();
      Iterator<Element> elmLineIter = elmLineKeys.iterator();
      while (elmLineIter.hasNext()) {
        Element elm = elmLineIter.next();
        ArrayList<ElementLoad> elList = elmap.get(elm);
        ListIterator<ElementLoad> elIter = elList.listIterator();
        ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
        while (elIter.hasNext()) {
          ElementLineLoad el = new ElementLineLoad(elIter.next());
          el.scale(lcase.getValue(time));
          elLineList.add(el);
        }
        elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
      }
    }
  }

  @Override
  public void setLoading(LoadCase lcase) {
    this.setLoading(lcase, 0.0);
  }

  @Override
  public void setLoading(LoadCase lcase, double time) {

    initLoading();

    // Setting element line loads
    HashMap<Element, ArrayList<ElementLoad>> elmap = getModel().getLoading(lcase.getLabel()).getElmLineLoads();
    Set<Element> elmLineKeys = elmap.keySet();
    Iterator<Element> elmLineIter = elmLineKeys.iterator();
    while (elmLineIter.hasNext()) {
      Element elm = elmLineIter.next();
      ArrayList<ElementLoad> elList = elmap.get(elm);
      ListIterator<ElementLoad> elIter = elList.listIterator();
      ArrayList<ElementLoad> elLineList = new ArrayList<ElementLoad>();
      while (elIter.hasNext()) {
        ElementLineLoad el = new ElementLineLoad(elIter.next());
        // el.setShape(this.getLineLoadFunction(el.getNumberOfLoads()));
        el.scale(lcase.getValue(time));
        elLineList.add(el);
      }
      elm.getElementValues().put(Element.LINE_DUAL_VARIABLE, elLineList);
    }

  }

  @Override
  public void initLoading() {
    Iterator<Node> iterator = getModel().getNodesList().iterator();
    while (iterator.hasNext()) {
      Node node = iterator.next();
      DoublePointValues dualVar = new DoublePointValues();
      for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
        dualVar.addPointValue(0.0);
      }
      node.setNodeValues(Node.DUAL_VARIABLE, dualVar);
    }

    Iterator<Element> iteratorElm = getModel().getElementsList().iterator();
    while (iteratorElm.hasNext()) {
      Element elm = iteratorElm.next();
      elm.getElementValues().remove(Element.POINT_DUAL_VARIABLE);
      elm.getElementValues().remove(Element.LINE_DUAL_VARIABLE);
    }
  }
  
  
  public void setBemAssemblerType(BemAssemblerType bemAssemblerType) {
    this.bemAssemblerType = bemAssemblerType;
  }
  
  public static BemAssemblerType getBemAssemblerType(String label) {
    BemAssemblerType bemAssemblerType = BemAssemblerType.getBemAssemblerTypeFromId(label);
    return bemAssemblerType;
  }
  public static BemAssemblerType getBemAssemblerType(int index) {
    return BemAssembler.BemAssemblerType.getBemAssemblerTypeFromNumber(index);
  }
  public static String getBemAssemblerTypeLabel(int index) {
    BemAssemblerType sT = BemAssemblerType.getBemAssemblerTypeFromNumber(index);
    return sT.label;
  }
   
  public static BemAssembler createInstance(BemAssemblerType bemAssemblerType) {
    switch (bemAssemblerType) {  
      case Potential:
        return new BemAssemblerPotential();
      case Explicit:
        return new BemExplicit();
      case Implicit:
        return new BemImplicit(new BemImplicitAdapterStandard());
      case Implicit_Flame:
        return new BemImplicit(new BemImplicitAdapterFlame());
      case ImplicitTR:
        return new BemImplicit(new BemImplicitAdapterMukherjee());
      case NonLocal_Implicit:
        return new NonLocalBemImplicit();
      default:
        return new BemImplicit(new BemImplicitAdapterStandard());
    }
  }
  /**
   * Enumeration for the different types of BemAssemblers, containing its number and label.
   */
  public enum BemAssemblerType {
    Potential(1, "Potential"),
    Explicit(2, "Explicit"),
    Implicit(4,"Implicit"),
    Implicit_Flame(5, "Implicit_Flame"),
    ImplicitTR(6, "ImplicitTR"),
    NonLocal_Implicit(7, "NonLocal_Implicit");
    
    private int index;
    private String label;
   
    
    private BemAssemblerType(int num, String name) {
      this.index = num;
      this.label = name;
    } 
    
    /**Method that returns a BemAssemblerType object represented by a integer value.
     * @param index integer value that represents a unique AssemblerType
     * @return BemAssemblerType
     */
    public static BemAssemblerType getBemAssemblerTypeFromNumber(int index) {
      for (int i = 0; i < BemAssemblerType.values().length; i++) {
        if (BemAssemblerType.values()[i].index == index) {
          return BemAssemblerType.values()[i];
        }
      }
      return BemAssemblerType.Implicit_Flame;
    }
      
    /**Method that returns a BemAssemblerType object represented by a String.
     * @param label string that represents a AssemblerType name
     * @return BemAssemblerType
     */
    public static BemAssemblerType getBemAssemblerTypeFromId(String label) {
      for (int i = 0; i < BemAssemblerType.values().length; i++) {
        if (BemAssemblerType.values()[i].label.equals(label)) {
          return BemAssemblerType.values()[i];
        }
      }
      return null;
    }
    
    public int getIndex() {
      return this.index;
      
    }
  }

}
