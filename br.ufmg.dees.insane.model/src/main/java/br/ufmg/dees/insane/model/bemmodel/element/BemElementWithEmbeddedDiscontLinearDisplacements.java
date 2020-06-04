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

package br.ufmg.dees.insane.model.bemmodel.element;

import java.util.ArrayList;
import java.util.Random;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.BemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.BemPlaneStress;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UnifiedConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMOliver;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFICMSimoJu;
import br.ufmg.dees.insane.materialmedia.degeneration.BemDegenerationForCsda;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.model.bemmodel.BemModel;
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other2;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other3;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other4;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;

/**
 * A class representing a BemElement with embedded strong discontinuity.
 * 
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BemElementWithEmbeddedDiscontLinearDisplacements extends BemConstantElement2 {

  private static final long serialVersionUID = 1L;

  // --------------------------------------------------------------------

  /** The geometric incidences affected by displacement jump. */
  private ArrayList<ElementNode> geomIncAffectedByDispJump = new ArrayList<ElementNode>(); 

  /** The geometric incidences that define the edge where the discontinuity surface initiates. */
  private ArrayList<ElementNode> geomIncOfDiscontInitialEdge = new ArrayList<ElementNode>();

  /** The geometric incidences that define the edge where the discontinuity surface finishes. */
  private ArrayList<ElementNode> geomIncOfDiscontFinalEdge = new ArrayList<ElementNode>();

  /** 1D-coordinate that defines the initial position of the discontinuity:
   *  0 for the first edge node, 1 for final edge node.  */
  private double initDiscontPos;

  /** 1D-coordinate that defines the final position of the discontinuity:
   *  0 for the first edge node, 1 for final edge node.  */
  private double finalDiscontPos;

  // --------------------------------------------------------------------
  
  private IMatrix matrixNc;
  
  private IMatrix mbNcT;
  
  private IPoint3d initDiscontPoint;
  
  private IPoint3d finalDiscontPoint;
  
  private boolean isFirstElement = false;
  
  private boolean fillAssemblerForNewIncidences = false;
  
  private int numberOfNewIncidences = 2;

  private boolean discontActive = false;
  
  private IVector geometGradVectorPoint1;
  
  private IVector geometGradVectorPoint2;
  
  private IMatrix geometGradMatrixPoint1;
  
  private IMatrix geometGradMatrixPoint2;
  
  private IMatrix jMatrix;
  
  private IMatrix mMatrixPoint1;
  
  private IMatrix mMatrixPoint2;
  
  private double mFunctionPoint1;
  
  private double mFunctionPoint2;
  
  private IVector prevDiscontNormal = new IVector(2);
  
  private IVector discontNormal = new IVector(2);
  
  private double discontBandwidth;
  
  private double discontBandwidthForFirstNode;
  
  private double discontBandwidthForSecondNode;
  
  private IVector displJump = new IVector(4);
  
  private IVector displJump1 = new IVector(2);
  
  private IVector displJump2 = new IVector(2);
  
  private IVector displJump3 = new IVector(2);
  
  private IVector displJump4 = new IVector(2);
  
  private int maxIter = 1000; 
  
  private double tolerance = 0.0001; 
  
  private final double zero = 1e-10;
  
  private double m1;
  
  private double m2;
  
  private boolean conv = false;
  
  private ArrayList<Integer> nunEqInternalDoF;
  
  private ArrayList<Integer> nunBoundaryAndInternalDiv;
  
  private int auxCalcMFunction; 
  
  private boolean auxCount = true; 
  
  public void setNunEqInternalDoF(ArrayList<Integer> nunEqInternalDoF) {
    this.nunEqInternalDoF = nunEqInternalDoF;
  }
  
  public ArrayList<Integer> getNunEqInternalDoF() {
    return this.nunEqInternalDoF;
  }
  
  public void setNunBoundaryAndInternalDiv(ArrayList<Integer> nunBoundaryAndInternalDiv) {
    this.nunBoundaryAndInternalDiv = nunBoundaryAndInternalDiv;
  }
  
  public ArrayList<Integer> getNunBoundaryAndInternalDiv() {
    return this.nunBoundaryAndInternalDiv;
  }
  
  public void setMbNcT(IMatrix mbNcT) {
    this.mbNcT = mbNcT;
  }
  
  public IMatrix getMbNcT() {
    return this.mbNcT;
  }
  
  public void setMatrixNc(IMatrix matrixNc) {
    this.matrixNc = matrixNc;
  }
  
  public IMatrix getMatrixNc() {
    return this.matrixNc;
  }
  
  public void setInitDiscontPoint(IPoint3d initDiscontPoint) {
    this.initDiscontPoint = initDiscontPoint;
  }
  
  public IPoint3d getInitDiscontPoint() {
    return this.initDiscontPoint;
  }
  
  public void setFinalDiscontPoint(IPoint3d finalDiscontPoint) {
    this.finalDiscontPoint = finalDiscontPoint;
  }
  
  public IPoint3d getFinalDiscontPoint() {
    return this.finalDiscontPoint;
  }
  
  public void setIsFirstElement(boolean isFirstElement) {
    this.isFirstElement = isFirstElement;
  }
  
  public boolean getIsFirstElement() {
    return this.isFirstElement;
  }
  
  public void setNumberOfNewIncidences(int numberOfNewIncidences) {
    this.numberOfNewIncidences = numberOfNewIncidences;
  }
  
  public int getNumberOfNewIncidences() {
    return this.numberOfNewIncidences;
  }
  
  public void setFillAssemblerForNewIncidences(boolean fillAssemblerForNewIncidences) {
    this.fillAssemblerForNewIncidences = fillAssemblerForNewIncidences;
  }
  
  public boolean getFillAssemblerForNewIncidences() {
    return this.fillAssemblerForNewIncidences;
  }
  
  public void setGeometGradMatrixPoint1(IMatrix geometGradMatrixPoint1) {
    this.geometGradMatrixPoint1 = geometGradMatrixPoint1;
  }
  
  public IMatrix getGeometGradMatrixPoint1() {
    return this.geometGradMatrixPoint1;
  }
  
  public void setGeometGradMatrixPoint2(IMatrix geometGradMatrixPoint2) {
    this.geometGradMatrixPoint2 = geometGradMatrixPoint2;
  }
  
  public IMatrix getGeometGradMatrixPoint2() {
    return this.geometGradMatrixPoint2;
  }
  
  public void setGeometGradVectorPoint1(IVector geometGradVectorPoint1) {
    this.geometGradVectorPoint1 = geometGradVectorPoint1;
  }
  
  public IVector getGeometGradVectorPoint1() {
    return this.geometGradVectorPoint1;
  }
  
  public void setGeometGradVectorPoint2(IVector geometGradVectorPoint2) {
    this.geometGradVectorPoint2 = geometGradVectorPoint2;
  }
  
  public IVector getGeometGradVectorPoint2() {
    return this.geometGradVectorPoint2;
  }
  
  public void setMmatrixPoint1(IMatrix mMatrixPoint1) {
    this.mMatrixPoint1 = mMatrixPoint1;
  }
  
  public IMatrix getMmatrixPoint1() {
    return this.mMatrixPoint1;
  }
  
  public void setMmatrixPoint2(IMatrix mMatrixPoint2) {
    this.mMatrixPoint2 = mMatrixPoint2;
  }
  
  public IMatrix getMmatrixPoint2() {
    return this.mMatrixPoint2;
  }
  
  public void setMfunctionPoint1(double mFunctionPoint1) {
    this.mFunctionPoint1 = mFunctionPoint1;
  }
  
  public double getMfunctionPoint1() {
    return this.mFunctionPoint1;
  }
  
  public void setMfunctionPoint2(double mFunctionPoint2) {
    this.mFunctionPoint2 = mFunctionPoint2;
  }
  
  public double getMfunctionPoint2() {
    return this.mFunctionPoint2;
  }
  
  public void setJmatrix(IMatrix jMatrix) {
    this.jMatrix = jMatrix;
  }
  
  public IMatrix getJmatrix() {
    return this.jMatrix;
  }
  
  /**
   * Set the discontActive status.
   * @param active A boolean.
   */
  public void setDiscontActive(boolean active) {
    discontActive = active;
  }

  /**
   * Get the discontActive status.
   * @return discontActive A boolean.
   */
  public boolean getDiscontActive() {
    return discontActive;
  }
  
  /** Set the previous normal vector to the discontinuity surface.
   *  @param normal An IVector. */
  public void setPrevDiscontinuityNormalVector(IVector normal) {
    prevDiscontNormal.setSize(normal.getSize());
    prevDiscontNormal.set(normal);
  }

  /** Get the previous normal vector to the discontinuity surface.
   *  @return prevDiscontNormal An IVector. */
  public IVector getPrevDiscontinuityNormalVector() {
    return prevDiscontNormal;
  }
  
  /** Set the normal vector to the discontinuity surface.
   *  @param normal An IVector. */
  public void setDiscontinuityNormalVector(IVector normal) {
    discontNormal.setSize(normal.getSize());
    discontNormal.set(normal);
  }

  /** Get the normal vector to the discontinuity surface.
   *  @return discontNormal An IVector. */
  public IVector getDiscontinuityNormalVector() {
    return discontNormal;
  }
  
  /** Set the discontinuity bandwidth where the dissipative effects are distributed.
   *  @param k A double. */
  public void setDiscontinuityBandwidth(double k) {
    discontBandwidth = k;
  }

  /** Get the discontinuity bandwidth where the dissipative effects are distributed.
   *  @return discontBandwidth A double. */
  public double getDiscontinuityBandwidth() {
    return discontBandwidth;
  }
  
  /** Set the discontinuity bandwidth where the dissipative effects are distributed.
   *  @param k A double. */
  public void setDiscontinuityBandwidthForFirstNode(double k) {
    discontBandwidthForFirstNode = k;
  }

  /** Get the discontinuity bandwidth where the dissipative effects are distributed.
   *  @return discontBandwidth A double. */
  public double getDiscontinuityBandwidthForFirstNode() {
    return discontBandwidthForFirstNode;
  }
  
  /** Set the discontinuity bandwidth where the dissipative effects are distributed.
   *  @param k A double. */
  public void setDiscontinuityBandwidthForSecondNode(double k) {
    discontBandwidthForSecondNode = k;
  }

  /** Get the discontinuity bandwidth where the dissipative effects are distributed.
   *  @return discontBandwidth A double. */
  public double getDiscontinuityBandwidthForSecondNode() {
    return discontBandwidthForSecondNode;
  }
  
  /** Set the displacement jump vector.
   *  @param ujump An IVector. */
  public void setDisplacementJumpVector(IVector ujump) {
    displJump.setSize(ujump.getSize());
    displJump.set(ujump);
  }

  /** Get the displacement jump vector.
   *  @return displJump An IVector. */
  public IVector getDisplacementJumpVector() {
    return displJump;
  }
  
  /** Set the maximum number of iterations for displacement jump evaluation.
   *  @param iter An integer. */
  public void setMaximumNumberOfIterations(int iter) {
    maxIter = iter;
  }

  /** Get the maximum number of iterations for displacement jump evaluation.
   *  @return maxIter An integer. */
  public int getMaximumNumberOfIterations() {
    return maxIter;
  }
  
  /** Set the tolerance for displacement jump evaluation.
   *  @param tol A double. */
  public void setTolerance(double tol) {
    tolerance = tol;
  }

  /** Get the tolerance for displacement jump evaluation.
   *  @return tolerance A double. */
  public double getTolerance() {
    return tolerance;
  }
  
  /** Set the convergence status for displacement jump evaluation.
   *  @param convergence A boolean. */
  public void setConvergence(boolean convergence) {
    conv = convergence;
  }

  /** Get the convergence status for displacement jump evaluation.
   *  @return conv A boolean. */
  public boolean getConvergence() {
    return conv;
  }
  
  //------------------------------------------------------------------------------------------------------------------------------------- \\ For Constant Cell
  // (* Methods to evaluate the displacement jump. *)

  /**
   * A method to evaluates the displacement jump components using Newton's iterative method.
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
/*  public void updateDisplacementJump() throws Exception {
    
    IVector e = new IVector((IVector) ((BemNode) this.getIncidence().get(0).getNode()).getDgn()
        .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));

    int j = 0;
    IVector duJump = new IVector(displJump.getSize());
    this.setConvergence(false);

    do {
      j++;
      if (j > maxIter) {
        System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
        break;
      }

      IVector f = this.getResidualDiscontEquilibriumVector(e);
      f.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
      displJump.add(duJump);

      if (displJump.norm() > zero) {
        if ((duJump.norm() / displJump.norm()) < tolerance) {
          this.setConvergence(true);
        }
      } else {
        if ((duJump.norm() / zero) < tolerance) {
          this.setConvergence(true);
        }
      }
    } while (!conv);

  }*/
  
  /**
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
/*  public IVector getResidualDiscontEquilibriumVector(IVector regStrain) throws Exception {

    Representation repr = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mdPhi = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
    
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    mbNcT.transpose();

    IVector vdPhiJumpU = mdPhi.mul(displJump);

    IVector interfaceStrain = new IVector(regStrain);
    interfaceStrain.add(vdPhiJumpU.scale2(-1.0));
    interfaceStrain.add((matrixNc.mul(displJump)).scale2(1.0 / discontBandwidth));

    IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
        ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
        ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getGeometricProperties());

    IVector resid = new IVector(interfaceStress.scale2(-1.0));
    IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getPs());
    resid.add(matrixEo.mul(regStrain));
    resid.add((matrixEo.mul(vdPhiJumpU)).scale2(-1.0));

    IVector resDiscontEqVector = mbNcT.mul(resid);

    return resDiscontEqVector;

  }*/
  
  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
/*  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception {

    Representation repr = ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    IMatrix mdPhi = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
    
    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
    
    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
    mbNcT.transpose();

    IMatrix matrixInterfaceEt = repr.getCm()
        .mountCt(am, ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial(), repr.getConstitutiveVariables());
    matrixInterfaceEt = am
        .modifyDualInternalVariablesOperator(matrixInterfaceEt, ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getGeometricProperties());

    IMatrix matrixAux1 = mdPhi.scale2(-1.0);
    matrixAux1.add(matrixNc.scale2(1.0 / discontBandwidth));
    IMatrix matrixAux2 = new IMatrix(matrixInterfaceEt.mul2(matrixAux1));
    matrixAux2.scale(-1.0);
    IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getPs());
    IMatrix matrixAux3 = new IMatrix(matrixEo.mul2(mdPhi));
    matrixAux3.scale(-1.0);
    matrixAux3.add(matrixAux2);

    return mbNcT.mul2(matrixAux3);

  }*/
  
  //------------------------------------------------------------------------------------------------------------------------------------- \\ For Constant Cell
  
  //------------------------------------------------------------------------------------------------------------------------------------- \\ Test
//  public void updateDisplacementJump() throws Exception {
//    
//    this.setShape(new BQ4());
//    
//    ElementNode elementNode = getIncidence().get(0);
//    
//    IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
//    
//    IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
//    
//    setShape(new BQ1Other2());
//    
//    IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
//    
//    this.setGeometricGradientVector(graPhiVector);
//    
//    for(int i=0; i<getIncidence().size(); i++){
//      
//      int j = 0;
//      IVector duJump = new IVector(2);
//      this.setConvergence(false);
//      
//      ElementNode en = getIncidence().get(i);
//      BemDegenerationForCsda dgn = ((BemDegenerationForCsda) ((BemNode) en.getNode()).getDgn());
//      
//      do {
//        j++;
//        if (j > maxIter) {
//          System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
//          break;
//        }
//
//        IVector f = this.getResidualDiscontEquilibriumVector(dgn, i);
//        f.scale(-1.0);
//        IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation(dgn);
//        duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
//        
//        
//        if(i==0){
//          
//          displJump1.add(duJump);
//
//          if (displJump1.norm() > zero) {
//            if ((duJump.norm() / displJump1.norm()) < tolerance) {
//              this.setConvergence(true);
//            }
//          } else {
//            if ((duJump.norm() / zero) < tolerance) {
//              this.setConvergence(true);
//            }
//          }
//          
//        }else if(i==1){
//          
//          displJump2.add(duJump);
//
//          if (displJump2.norm() > zero) {
//            if ((duJump.norm() / displJump2.norm()) < tolerance) {
//              this.setConvergence(true);
//            }
//          } else {
//            if ((duJump.norm() / zero) < tolerance) {
//              this.setConvergence(true);
//            }
//          }
//        }
//        
//      } while (!conv);
//
//    }
//    
//    displJump.setElement(0, displJump1.getElement(0));
//    displJump.setElement(1, displJump1.getElement(1));
//    displJump.setElement(2, displJump2.getElement(0));
//    displJump.setElement(3, displJump2.getElement(1));
//
//  }

  /**
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
//  public IVector getResidualDiscontEquilibriumVector(BemDegenerationForCsda dgn, int i) throws Exception {
//
//    Representation repr = dgn.getRepresentation();
//    AnalysisModel am = repr.getAnalysisModel();
//
//    IMatrix mdPhi = ((BemAnalysisModel) am)
//        .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
//    
//    IMatrix matrixNc = ((BemAnalysisModel) am)
//        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//    
//    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//    mbNcT.transpose();
//    
//    IVector interfaceStrain = new IVector(3);
//    IVector regStrain = new IVector(3);
//    IVector vdPhiJumpU = new IVector(3);
//    
//    if(i==0){
//      
//      vdPhiJumpU = mdPhi.mul(displJump1);
//      
//      regStrain = new IVector((IVector) dgn.getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
//
//      interfaceStrain = new IVector(regStrain);
//      interfaceStrain.add(vdPhiJumpU.scale2(-1.0));
//      interfaceStrain.add((matrixNc.mul(displJump1)).scale2(1.0 / discontBandwidth));
//      
//    }else if(i==1){
//      
//      vdPhiJumpU = mdPhi.mul(displJump2);
//      
//      regStrain = new IVector((IVector) dgn.getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
//
//      interfaceStrain = new IVector(regStrain);
//      interfaceStrain.add(vdPhiJumpU.scale2(-1.0));
//      interfaceStrain.add((matrixNc.mul(displJump2)).scale2(1.0 / discontBandwidth));
//      
//    }
//
//    IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
//        dgn.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
//    interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
//        dgn.getGeometricProperties());
//
//    IVector resid = new IVector(interfaceStress.scale2(-1.0));
//    IMatrix matrixEo = am.getDualInternalVariablesOperator(dgn.getMaterial().getPs());
//    resid.add(matrixEo.mul(regStrain));
//    resid.add((matrixEo.mul(vdPhiJumpU)).scale2(-1.0));
//
//    IVector resDiscontEqVector = mbNcT.mul(resid);
//
//    return resDiscontEqVector;
//
//  }

  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
//  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation(BemDegenerationForCsda dgn) throws Exception {
//
//    Representation repr = dgn.getRepresentation();
//    AnalysisModel am = repr.getAnalysisModel();
//
//    IMatrix mdPhi = ((BemAnalysisModel) am)
//        .getSymmetricPartOfAGradientVectorAsMatrix(geometricGradientVector);
//    
//    IMatrix matrixNc = ((BemAnalysisModel) am)
//        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//    
//    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//    mbNcT.transpose();
//
//    IMatrix matrixInterfaceEt = repr.getCm()
//        .mountCt(am, dgn.getMaterial(), repr.getConstitutiveVariables());
//    matrixInterfaceEt = am
//        .modifyDualInternalVariablesOperator(matrixInterfaceEt, dgn.getGeometricProperties());
//
//    IMatrix matrixAux1 = mdPhi.scale2(-1.0);
//    matrixAux1.add(matrixNc.scale2(1.0 / discontBandwidth));
//    IMatrix matrixAux2 = new IMatrix(matrixInterfaceEt.mul2(matrixAux1));
//    matrixAux2.scale(-1.0);
//    IMatrix matrixEo = am.getDualInternalVariablesOperator(dgn.getMaterial().getPs());
//    IMatrix matrixAux3 = new IMatrix(matrixEo.mul2(mdPhi));
//    matrixAux3.scale(-1.0);
//    matrixAux3.add(matrixAux2);
//
//    return mbNcT.mul2(matrixAux3);
//
//  }
  //------------------------------------------------------------------------------------------------------------------------------------- \\ Test
  
  //--------------------------------------------------------------------------------- \\ Original - 2 Points
  /**
   * A method to evaluate the displacement jump components using Newton's iterative method.
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
  public void updateDisplacementJump() throws Exception { //Original

    int j = 0;
    IVector duJump = new IVector(displJump.getSize());
    this.setConvergence(false);

    do {
      j++;
      if (j > maxIter) {
        System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
        break;
      }

      IVector f = this.getResidualDiscontEquilibriumVector();
      f.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
      displJump.add(duJump);

      if (displJump.norm() > zero) {
        if ((duJump.norm() / displJump.norm()) < tolerance) {
          this.setConvergence(true);
        }
      } else {
        if ((duJump.norm() / zero) < tolerance) {
          this.setConvergence(true);
        }
      }
    } while (!conv);

  }
  
    /**
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.
   */
//   public IVector getResidualDiscontEquilibriumVector() throws Exception { //Original
//    
//    IVector akVectorTotal = new IVector(4);
//    
//    IVector stressVectorTotal = new IVector(6);
//    
//    IMatrix ckMatrixTotal = new IMatrix(4,4);
//    
//    IMatrix mbNcTmatrixTotal = new IMatrix(4,6);
//    
//    this.setShape(new BQ4());
//
//    for(int i=0; i<numberOfNewIncidences; i++){
//      
//      ElementNode elementNode = this.getIncidence().get(i);
//      
//      Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation();
//      
//      AnalysisModel am = repr.getAnalysisModel(); 
//      
//      IMatrix matrixNc = ((BemAnalysisModel) am)
//          .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//      
//      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//      mbNcT.transpose();
//      
//      IVector regStrain = new IVector((IVector) ((BemNode) elementNode.getNode()).getDgn()
//          .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
//      
//      IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
//      
//      IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
//      
//      IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
//      
//      double mFunctionValue = calcMfunction(incidPointNatCoord);
//      
//      if(i==0) {
//        mFunctionValue = 0.0;
//      }else {
//        mFunctionValue = -0.0;
//      }
//      
//      IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
//    
//    //-----------------------------------------------------------------------------------
//      
//      IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
//          .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
//    
//      IMatrix mMatrix = this.calcMmatrix(incidPointCartCoord);
//    
//      IMatrix jMatrix = this.calcJmatrix();
//    
//    //-----------------------------------------------------------------------------------
//      
//      IMatrix initialStrainAux1 = gradPhiMatrix.mul2(mMatrix);
//      
//      IMatrix initialStrainAux2 = jMatrix.scale2(mFunctionValue);
//      
//      initialStrainAux2.scale(-1.0);
//      
//      IMatrix initialStrainAux3 = initialStrainAux1.add2(initialStrainAux2);
//      
//      IVector initialStrain = initialStrainAux3.mul(displJump);
//      
//      initialStrain.scale(-1.0);
//
//    //-----------------------------------------------------------------------------------
//    
//      IVector interfaceStrain = new IVector(regStrain);
//      
//      interfaceStrain.add(initialStrain);
//      
//      IMatrix interfaceStrainAux1 = matrixNc.mul2(mMatrix);
//      
//      IVector interfaceStrainAux2 = interfaceStrainAux1.mul(displJump);
//      
//      IVector interfaceStrainAux3 = interfaceStrainAux2.scale2(1/discontBandwidth);
//    
//      interfaceStrain.add(interfaceStrainAux3);
//    
//      IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
//        ((BemNode) elementNode.getNode()).getDgn().getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
//    
//      interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
//        ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());
//    
//    //-----------------------------------------------------------------------------------
//      
//      IVector akVector = (mbNcT.mul2(matrixEo)).mul(regStrain);
//      
//      IMatrix akMatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
//      
//      IMatrix bkMatrix = ((mbNcT.mul2(matrixEo)).mul2(jMatrix)).scale2(mFunctionValue);
//      
//      akMatrix.scale(-1.0);
//      
//      IMatrix ckMatrix = bkMatrix.add2(akMatrix);
//      
//    //-----------------------------------------------------------------------------------
//    
//      akVectorTotal.setElement(2*i, akVector.getElement(0));
//      akVectorTotal.setElement((2*i)+1, akVector.getElement(1));
//      
//      stressVectorTotal.setElement(3*i, interfaceStress.getElement(0));
//      stressVectorTotal.setElement((3*i)+1, interfaceStress.getElement(1));
//      stressVectorTotal.setElement((3*i)+2, interfaceStress.getElement(2));
//      
//      for(int j=0; j<4; j++){
//        ckMatrixTotal.setElement(2*i, j, ckMatrix.getElement(0, j));
//        ckMatrixTotal.setElement((2*i)+1, j, ckMatrix.getElement(1, j));
//      }
//      
//      mbNcTmatrixTotal.setElement(2*i, 3*i, mbNcT.getElement(0, 0));
//      mbNcTmatrixTotal.setElement(2*i, (3*i)+1, mbNcT.getElement(0, 1));
//      mbNcTmatrixTotal.setElement(2*i, (3*i)+2, mbNcT.getElement(0, 2));
//      
//      mbNcTmatrixTotal.setElement((2*i)+1, 3*i, mbNcT.getElement(1, 0));
//      mbNcTmatrixTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
//      mbNcTmatrixTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));
//
//    }
//    
//    setShape(new BQ1Other2());
//    
//    IVector fTotalAux1 = ckMatrixTotal.mul(displJump);
//    
//    IVector fTotalAux2 = mbNcTmatrixTotal.mul(stressVectorTotal);
//    
//    fTotalAux2.scale(-1.0);
//
//    IVector fTotal = new IVector(akVectorTotal);
//    
//    fTotal.add(fTotalAux1);
//    
//    fTotal.add(fTotalAux2);
//    
//    return fTotal;
//
//  }
  
  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
//  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { //Original
//    
//    IMatrix derivedStressMatrixTotal = new IMatrix(6,6);
//    
//    IMatrix gammaMatrixTotal = new IMatrix(6,4);
//    
//    IMatrix ckMatrixTotal = new IMatrix(4,4);
//    
//    IMatrix mbNcTmatrixTotal = new IMatrix(4,6);
//    
//    this.setShape(new BQ4());
//
//    //-----------------------------------------------------------------------------------
//
//    for(int i=0; i<numberOfNewIncidences; i++){
//      
//      ElementNode elementNode = this.getIncidence().get(i);
//      
//      Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation(); 
//      
//      AnalysisModel am = repr.getAnalysisModel(); 
//      
//      IMatrix matrixNc = ((BemAnalysisModel) am)
//          .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
//      
//      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
//      mbNcT.transpose();
//
//      IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
//      
//      IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
//      
//      IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
//      
//      double mFunctionValue = calcMfunction(incidPointNatCoord);
//      
//      if(i==0) {
//        mFunctionValue = 0.0;
//      }else {
//        mFunctionValue = -0.0;
//      }
//      
//      IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
//    
//     //-----------------------------------------------------------------------------------
//        
//     IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
//        .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
//    
//     IMatrix mMatrix = this.calcMmatrix(incidPointCartCoord);
//    
//     IMatrix jMatrix = this.calcJmatrix();
//     
//     //-----------------------------------------------------------------------------------
//    
//    IMatrix residualDerivedStressAux1 = jMatrix.scale2(mFunctionValue);
//    
//    IMatrix residualDerivedStressAux2 = matrixNc.mul2(mMatrix);
//    
//    IMatrix residualDerivedStressAux3 = residualDerivedStressAux2.scale2(1/discontBandwidth);
//    
//    IMatrix residualDerivedStressAux4 = gradPhiMatrix.mul2(mMatrix);
//    
//    residualDerivedStressAux4.scale(-1.0);
//    
//    IMatrix residualDerivedStress = residualDerivedStressAux1.add2(residualDerivedStressAux3);
//    
//    residualDerivedStress.add(residualDerivedStressAux4);
//
//    //------------------------------------------------------------------------------- 
//    
//    IMatrix matrixInterfaceEt = repr.getCm()
//        .mountCt(am, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getMaterial(), repr.getConstitutiveVariables()); 
//    
//    matrixInterfaceEt = am.modifyDualInternalVariablesOperator(matrixInterfaceEt, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getGeometricProperties());
//
//    //------------------------------------------------------------------------------- 
//    
//    IMatrix akMatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
//    
//    IMatrix bkMatrix = ((mbNcT.mul2(matrixEo)).mul2(jMatrix)).scale2(mFunctionValue);
//    
//    akMatrix.scale(-1.0);
//    
//    IMatrix ckMatrix = bkMatrix.add2(akMatrix);
//    
//  //-----------------------------------------------------------------------------------
//
//    derivedStressMatrixTotal.setElement(3*i, 3*i, matrixInterfaceEt.getElement(0, 0));
//    derivedStressMatrixTotal.setElement(3*i, (3*i)+1, matrixInterfaceEt.getElement(0, 1));
//    derivedStressMatrixTotal.setElement(3*i, (3*i)+2, matrixInterfaceEt.getElement(0, 2));
//    
//    derivedStressMatrixTotal.setElement((3*i)+1, 3*i, matrixInterfaceEt.getElement(1, 0));
//    derivedStressMatrixTotal.setElement((3*i)+1, (3*i)+1, matrixInterfaceEt.getElement(1, 1));
//    derivedStressMatrixTotal.setElement((3*i)+1, (3*i)+2, matrixInterfaceEt.getElement(1, 2));
//    
//    derivedStressMatrixTotal.setElement((3*i)+2, 3*i, matrixInterfaceEt.getElement(2, 0));
//    derivedStressMatrixTotal.setElement((3*i)+2, (3*i)+1, matrixInterfaceEt.getElement(2, 1));
//    derivedStressMatrixTotal.setElement((3*i)+2, (3*i)+2, matrixInterfaceEt.getElement(2, 2));
//    
//    for(int j=0; j<4; j++){
//      ckMatrixTotal.setElement(2*i, j, ckMatrix.getElement(0, j));
//      ckMatrixTotal.setElement((2*i)+1, j, ckMatrix.getElement(1, j));
//    }
//    
//    for(int j=0; j<4; j++){
//      gammaMatrixTotal.setElement(3*i, j, residualDerivedStress.getElement(0, j));
//      gammaMatrixTotal.setElement((3*i)+1, j, residualDerivedStress.getElement(1, j));
//      gammaMatrixTotal.setElement((3*i)+2, j, residualDerivedStress.getElement(2, j));
//    }
//    
//    mbNcTmatrixTotal.setElement(2*i, 3*i, mbNcT.getElement(0, 0));
//    mbNcTmatrixTotal.setElement(2*i, (3*i)+1, mbNcT.getElement(0, 1));
//    mbNcTmatrixTotal.setElement(2*i, (3*i)+2, mbNcT.getElement(0, 2));
//    mbNcTmatrixTotal.setElement((2*i)+1, 3*i, mbNcT.getElement(1, 0));
//    mbNcTmatrixTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
//    mbNcTmatrixTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));
//
//    }
//    
//    setShape(new BQ1Other2());
//    
//    IMatrix dfduTotalAux1 = (mbNcTmatrixTotal.mul2(derivedStressMatrixTotal)).mul2(gammaMatrixTotal);
//    
//    dfduTotalAux1.scale(-1.0);
//    
//    IMatrix dfduTotal = new IMatrix(ckMatrixTotal);
//    
//    dfduTotal.add(dfduTotalAux1);
//    
//    return dfduTotal;
//
//  }
  
    public IVector getResidualDiscontEquilibriumVector() throws Exception { 

      IVector f1 = new IVector(2);

      IVector f2 = new IVector(2);

      IVector fTotal = new IVector(4);

      double mFunctionValue;

      IMatrix gradPhiMatrix;

      IMatrix mMatrix;

      for(int i=0; i<getIncidence().size(); i++){
        
        //
        if(((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(i).getNode()).getDgn().getMaterial()
            .getDamageLaw()).getDirectStrongDiscontRegime() == false) {
          
          if(i == 0) {
            discontBandwidth = discontBandwidthForFirstNode;
          } else {
            discontBandwidth = discontBandwidthForSecondNode;
          }
          
        }
        //

        ElementNode elementNode = this.getIncidence().get(i);

        IVector regStrain = new IVector((IVector) ((BemNode) elementNode.getNode()).getDgn()
            .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));

        Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation();

        AnalysisModel am = repr.getAnalysisModel(); 

        IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());

        if(i == 0){

          mFunctionValue = mFunctionPoint1;

          gradPhiMatrix = geometGradMatrixPoint1;

          mMatrix = mMatrixPoint1;

        } else {

          mFunctionValue = mFunctionPoint2;

          gradPhiMatrix = geometGradMatrixPoint2;

          mMatrix = mMatrixPoint2;

        }

        //-----------------------------------------------------------------------------------

        IMatrix totalStrainAux1 = gradPhiMatrix.mul2(mMatrix);

        IMatrix totalStrainAux2 = jMatrix.scale2(mFunctionValue);

        totalStrainAux2.scale(-1.0);

        IMatrix totalStrainAux3 = totalStrainAux1.add2(totalStrainAux2);

        IVector totalStrainAux4 = totalStrainAux3.mul(displJump);

        totalStrainAux4.scale(-1.0);

        IVector totalStrain = regStrain.add2(totalStrainAux4);

        //-----------------------------------------------------------------------------------

        IMatrix interfaceStrainAux1 = matrixNc.mul2(mMatrix);

        IVector interfaceStrainAux2 = interfaceStrainAux1.mul(displJump);

        interfaceStrainAux2.scale(1/discontBandwidth);

        IVector interfaceStrain = totalStrain.add2(interfaceStrainAux2); 

        IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
            ((BemNode) elementNode.getNode()).getDgn().getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());

        interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
            ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());

        //-----------------------------------------------------------------------------------

        if(i==0){

          IVector aux1 = matrixEo.mul(totalStrain);

          interfaceStress.scale(-1.0);

          IVector aux2 = aux1.add2(interfaceStress);

          f1 = mbNcT.mul(aux2);

        } else if(i==1){

          IVector aux1 = matrixEo.mul(totalStrain);

          interfaceStress.scale(-1.0);

          IVector aux2 = aux1.add2(interfaceStress);

          f2 = mbNcT.mul(aux2);

        }

      }

      fTotal.setElement(0, f1.getElement(0));
      fTotal.setElement(1, f1.getElement(1));
      fTotal.setElement(2, f2.getElement(0));
      fTotal.setElement(3, f2.getElement(1));

      return fTotal;

    }
  
    public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { //Original

      IMatrix dfdu_1 = new IMatrix(2,4);

      IMatrix dfdu_2 = new IMatrix(2,4);

      IMatrix dfdu_Total = new IMatrix(4,4);

      double mFunctionValue;

      IMatrix gradPhiMatrix;

      IMatrix mMatrix;

      //-----------------------------------------------------------------------------------

      for(int i=0; i<getIncidence().size(); i++){
        
        //
        if(((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(i).getNode()).getDgn().getMaterial()
            .getDamageLaw()).getDirectStrongDiscontRegime() == false) {
          
          if(i == 0) {
            discontBandwidth = discontBandwidthForFirstNode;
          } else {
            discontBandwidth = discontBandwidthForSecondNode;
          }
          
        }
        //

        ElementNode elementNode = this.getIncidence().get(i);

        Representation repr = ((BemNode) getIncidence().get(i).getNode()).getDgn().getRepresentation();

        AnalysisModel am = repr.getAnalysisModel(); 

        IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());

        if(i == 0){

          mFunctionValue = mFunctionPoint1;

          gradPhiMatrix = geometGradMatrixPoint1;

          mMatrix = mMatrixPoint1;

        } else {

          mFunctionValue = mFunctionPoint2;

          gradPhiMatrix = geometGradMatrixPoint2;

          mMatrix = mMatrixPoint2;

        }

        //-----------------------------------------------------------------------------------

        IMatrix resTotalStrainAux1 = gradPhiMatrix.mul2(mMatrix);

        resTotalStrainAux1.scale(-1.0);

        IMatrix resTotalStrainAux2 = jMatrix.scale2(mFunctionValue);

        IMatrix resTotalStrain = resTotalStrainAux1.add2(resTotalStrainAux2);

        //-----------------------------------------------------------------------------------

        IMatrix resInterfaceStrainAux = matrixNc.mul2(mMatrix);

        resInterfaceStrainAux.scale(1/discontBandwidth);

        IMatrix resInterfaceStrain = resTotalStrain.add2(resInterfaceStrainAux);

        IMatrix matrixInterfaceEt = repr.getCm()
            .mountCt(am, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getMaterial(), repr.getConstitutiveVariables()); 

        matrixInterfaceEt = am.modifyDualInternalVariablesOperator(matrixInterfaceEt, 
            ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getGeometricProperties());

        //------------------------------------------------------------------------------- 

        if(i==0){

          IMatrix aux1 = matrixEo.mul2(resTotalStrain);

          matrixInterfaceEt.scale(-1.0);

          IMatrix aux2 = matrixInterfaceEt.mul2(resInterfaceStrain);

          IMatrix aux3 = aux1.add2(aux2);

          dfdu_1 = mbNcT.mul2(aux3);

        } else if(i==1){

          IMatrix aux1 = matrixEo.mul2(resTotalStrain);

          matrixInterfaceEt.scale(-1.0);

          IMatrix aux2 = matrixInterfaceEt.mul2(resInterfaceStrain);

          IMatrix aux3 = aux1.add2(aux2);

          dfdu_2 = mbNcT.mul2(aux3);

        }

      }

      dfdu_Total.setElement(0, 0, dfdu_1.getElement(0, 0));
      dfdu_Total.setElement(0, 1, dfdu_1.getElement(0, 1));
      dfdu_Total.setElement(0, 2, dfdu_1.getElement(0, 2));
      dfdu_Total.setElement(0, 3, dfdu_1.getElement(0, 3));

      dfdu_Total.setElement(1, 0, dfdu_1.getElement(1, 0));
      dfdu_Total.setElement(1, 1, dfdu_1.getElement(1, 1));
      dfdu_Total.setElement(1, 2, dfdu_1.getElement(1, 2));
      dfdu_Total.setElement(1, 3, dfdu_1.getElement(1, 3));

      dfdu_Total.setElement(2, 0, dfdu_2.getElement(0, 0));
      dfdu_Total.setElement(2, 1, dfdu_2.getElement(0, 1));
      dfdu_Total.setElement(2, 2, dfdu_2.getElement(0, 2));
      dfdu_Total.setElement(2, 3, dfdu_2.getElement(0, 3));

      dfdu_Total.setElement(3, 0, dfdu_2.getElement(1, 0));
      dfdu_Total.setElement(3, 1, dfdu_2.getElement(1, 1));
      dfdu_Total.setElement(3, 2, dfdu_2.getElement(1, 2));
      dfdu_Total.setElement(3, 3, dfdu_2.getElement(1, 3));

      return dfdu_Total;

    }
  
    public IMatrix calcMmatrix(IPoint3d pCartCoord){

      double e, m1, m2;

      e = (aCoefficient*pCartCoord.getX()) + (bCoefficient*pCartCoord.getY()) + cCoefficient;

      if(e < 0.0) {
        e = -1.0;
      } else {
        e = 1.0;
      }

      m1 = (1-e)/2;
      m2 = (1+e)/2;

      IMatrix mMatrix = new IMatrix(2,4);

      mMatrix.setElement(0, 0, m1);
      mMatrix.setElement(1, 1, m1);
      mMatrix.setElement(0, 2, m2);
      mMatrix.setElement(1, 3, m2);

      return mMatrix;

    }
  
  public IMatrix calcMmatrix(double e){

    double m1, m2;

    m1 = (1-e)/2;
    m2 = (1+e)/2;

    IMatrix mMatrix = new IMatrix(2,4);

    mMatrix.setElement(0, 0, m1);
    mMatrix.setElement(1, 1, m1);
    mMatrix.setElement(0, 2, m2);
    mMatrix.setElement(1, 3, m2);

    return mMatrix;

  }
  
  public IMatrix calcJmatrix(){

    IMatrix jMatrix = new IMatrix(3,4);

    jMatrix.setElement(0, 0, -0.5*aCoefficient);
    jMatrix.setElement(0, 2, +0.5*aCoefficient);
    jMatrix.setElement(1, 1, -0.5*bCoefficient);
    jMatrix.setElement(1, 3, +0.5*bCoefficient);
    jMatrix.setElement(2, 0, -0.25*bCoefficient);
    jMatrix.setElement(2, 1, -0.25*aCoefficient);
    jMatrix.setElement(2, 2, +0.25*bCoefficient);
    jMatrix.setElement(2, 3, +0.25*aCoefficient);

    return jMatrix;

  }
 
  //--------------------------------------------------------------------------------- \\ Original - 2 Points
  
  //---------------------------------------------------------------------------------- \\ Test - 4 Points
  
  /**
   * A method to evaluates the displacement jump components using Newton's iterative method.
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
/*    public void updateDisplacementJump() throws Exception { //Original

    int j = 0;
    IVector duJump = new IVector(displJump.getSize());
    this.setConvergence(false);

    do {
      j++;
      if (j > maxIter) {
        System.out.print("\n Non-convergence during displacement jump evaluation. \n\n");
        break;
      }

      IVector f = this.getResidualDiscontEquilibriumVector();
      f.scale(-1.0);
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
      displJump.add(duJump);

      if (displJump.norm() > zero) {
        if ((duJump.norm() / displJump.norm()) < tolerance) {
          this.setConvergence(true);
        }
      } else {
        if ((duJump.norm() / zero) < tolerance) {
          this.setConvergence(true);
        }
      }
    } while (!conv);

  }*/
  
    /**
     * A method to evaluates the residual equilibrium vector in the discontinuity surface.
     * @param regStrain An IVector with the regular and continuous part of the strain.
     * @return resDiscontEqVector An IVector with the residual vector.
     * @throws Exception An Exception can be thrown.
     */
 /*   public IVector getResidualDiscontEquilibriumVector() throws Exception { // Verified in 27/06/2018

      //-----------------------------------------------------------------------------------

      IVector aVectorTotal = new IVector(8);
      
      IMatrix cMatrixTotal = new IMatrix(8,8);
      
      IVector stressTotal = new IVector(12);

      IMatrix mbNctTotal = new IMatrix(8,12);
      
      //-----------------------------------------------------------------------------------
      
      for(int i=0; i<getIncidence().size(); i++){
        
        
        ElementNode elementNode = this.getIncidence().get(i);
        
        Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation(); 
        
        AnalysisModel am = repr.getAnalysisModel(); 
        
        IMatrix matrixNc = ((BemAnalysisModel) am)
            .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
        
        IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
        mbNcT.transpose();
        
        IMatrix matrixEo = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel().
            getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
        
        IVector regStrain = new IVector((IVector) ((BemNode) elementNode.getNode()).getDgn()
            .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
        
        IVector aKvector = (mbNcT.mul2(matrixEo)).mul(regStrain);
        
        this.setShape(new BQ4());
        
        IPoint3d incidencePoint = this.getNaturalCoords(elementNode.getNode().getPoint());
        
        this.setShape(new BQ1Other4());
        
        double mFunctionValue = this.calcMfunction(incidencePoint);
        
        IVector graPhiVector = this.getGradPhiVector(incidencePoint);
      
      //-----------------------------------------------------------------------------------
          
        IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
            .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
      
        IMatrix mMatrix = this.calcMmatrix(incidencePoint);
      
        IMatrix mGradMatrix = this.calcMgradMatrix(incidencePoint);
      
        IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(incidencePoint);
      
      //-----------------------------------------------------------------------------------
      
        IMatrix aKmatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
      
        IMatrix bKmatrix = (((mbNcT.mul2(matrixEo)).mul2(natCoordGradMatrix)).mul2(mGradMatrix)).scale2(mFunctionValue);
      
        IMatrix cKmatrix = bKmatrix.add2(aKmatrix.scale2(-1.0));
      
      //-----------------------------------------------------------------------------------
      
        IVector interfaceStrain = new IVector(regStrain);
      
        interfaceStrain.add(((gradPhiMatrix.mul2(mMatrix)).mul(displJump)).scale2(-1.0));
      
        interfaceStrain.add(((natCoordGradMatrix.mul2(mGradMatrix)).mul(this.displJump)).scale2(mFunctionValue));
      
        interfaceStrain.add(((matrixNc.mul2(mMatrix)).mul(this.displJump)).scale2(1/this.discontBandwidth));
      
        IVector interfaceStress = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getCm().mountDualInternalVariableVector(interfaceStrain, 
          ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel(),
          ((BemNode) elementNode.getNode()).getDgn().getMaterial(), 
          ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getConstitutiveVariables(), 
          ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getPreviousVariables());
      
        interfaceStress = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel().
          modifyDualInternalVariablesVector(interfaceStress,
          ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());
      
      //-----------------------------------------------------------------------------------
      
        aVectorTotal.setElement(2*i, aKvector.getElement(0));
        aVectorTotal.setElement((2*i)+1, aKvector.getElement(1));
      
        for(int j=0; j<8; j++){
          cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
          cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
        }
      
        stressTotal.setElement(3*i,     interfaceStress.getElement(0));
        stressTotal.setElement((3*i)+1, interfaceStress.getElement(1));
        stressTotal.setElement((3*i)+2, interfaceStress.getElement(2));
      
        mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
        mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
        mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
        mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
        mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
        mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));

      }
      
      IVector resDiscontEqVector = new IVector(aVectorTotal);
      
      resDiscontEqVector.add(cMatrixTotal.mul(displJump));
      
      resDiscontEqVector.add((mbNctTotal.mul(stressTotal)).scale2(-1.0));

      return resDiscontEqVector;

    }*/
    
    /**
     * A method to evaluates the tangential operator for linearization of the
     * discontinuity surface equilibrium equation, used in Newton's method.
     * @return An IMatrix.
     * @throws Exception An Exception can be thrown.
     */
/*    public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { // Verified in 27/06/2018
      
      IMatrix cMatrixTotal = new IMatrix(8,8);

      IMatrix mbNctTotal = new IMatrix(8,12);
      
      IMatrix residualDerivedStressTotal = new IMatrix(12,8);
      
      IMatrix derivedStressTotal = new IMatrix(12,12);
      
      //-----------------------------------------------------------------------------------
      
      for(int i=0; i< getIncidence().size(); i++){
        
        ElementNode elementNode = this.getIncidence().get(i);
        
        Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation(); 
        
        AnalysisModel am = repr.getAnalysisModel(); 
        
        IMatrix matrixNc = ((BemAnalysisModel) am)
            .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);
        
        IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
        mbNcT.transpose();
        
        IMatrix matrixEo = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel().
            getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
        
        this.setShape(new BQ4());
        
        IPoint3d incidencePoint = this.getNaturalCoords(elementNode.getNode().getPoint());
        
        this.setShape(new BQ1Other4());
        
        double mFunctionValue = this.calcMfunction(incidencePoint);
        
        IVector graPhiVector = this.getGradPhiVector(incidencePoint);
      
      //-----------------------------------------------------------------------------------
          
      IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
      
      IMatrix mMatrix = this.calcMmatrix(incidencePoint);
      
      IMatrix mGradMatrix = this.calcMgradMatrix(incidencePoint);
      
      IMatrix natCoordGradMatrix = this.calcNatCoordGradMatrix(incidencePoint);
      
      //-----------------------------------------------------------------------------------
      
      IMatrix aKmatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
      
      IMatrix bKmatrix = (((mbNcT.mul2(matrixEo)).mul2(natCoordGradMatrix)).mul2(mGradMatrix)).scale2(mFunctionValue);
      
      IMatrix cKmatrix = bKmatrix.add2(aKmatrix.scale2(-1.0));
      
      //-----------------------------------------------------------------------------------
      
      for(int j=0; j<8; j++){
        cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
        cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
      }
      
      //-----------------------------------------------------------------------------------
      
      IMatrix residualDerivedStress = (natCoordGradMatrix.mul2(mGradMatrix)).scale2(mFunctionValue);
      
      residualDerivedStress.add((matrixNc.mul2(mMatrix)).scale2(1/discontBandwidth));
      
      residualDerivedStress.add((gradPhiMatrix.mul2(mMatrix)).scale2(-1.0));
      
      //------------------------------------------------------------------------------- 
      
      for(int j=0; j<8; j++){
        residualDerivedStressTotal.setElement(3*i, j,     residualDerivedStress.getElement(0, j));
        residualDerivedStressTotal.setElement((3*i)+1, j, residualDerivedStress.getElement(1, j));
        residualDerivedStressTotal.setElement((3*i)+2, j, residualDerivedStress.getElement(2, j));
      }
      
      //------------------------------------------------------------------------------- 
      IMatrix matrixInterfaceEt = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getCm()
          .mountCt(((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel(), 
                   ((BemNode) elementNode.getNode()).getDgn().getMaterial(),   
                   ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getConstitutiveVariables()); 
      
      matrixInterfaceEt = ((BemNode) elementNode.getNode()).getDgn().getRepresentation().getAnalysisModel()
          .modifyDualInternalVariablesOperator(matrixInterfaceEt, ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());

      derivedStressTotal.setElement(3*i, 3*i,     matrixInterfaceEt.getElement(0, 0)); 
      derivedStressTotal.setElement(3*i, (3*i)+1, matrixInterfaceEt.getElement(0, 1));
      derivedStressTotal.setElement(3*i, (3*i)+2, matrixInterfaceEt.getElement(0, 2));
      derivedStressTotal.setElement((3*i)+1, 3*i,     matrixInterfaceEt.getElement(1, 0));
      derivedStressTotal.setElement((3*i)+1, (3*i)+1, matrixInterfaceEt.getElement(1, 1));
      derivedStressTotal.setElement((3*i)+1, (3*i)+2, matrixInterfaceEt.getElement(1, 2));
      derivedStressTotal.setElement((3*i)+2, 3*i,     matrixInterfaceEt.getElement(2, 0));
      derivedStressTotal.setElement((3*i)+2, (3*i)+1, matrixInterfaceEt.getElement(2, 1));
      derivedStressTotal.setElement((3*i)+2, (3*i)+2, matrixInterfaceEt.getElement(2, 2));
      
      //------------------------------------------------------------------------------- 
      
      mbNctTotal.setElement(2*i,      3*i,    mbNcT.getElement(0, 0));
      mbNctTotal.setElement(2*i,     (3*i)+1, mbNcT.getElement(0, 1));
      mbNctTotal.setElement(2*i,     (3*i)+2, mbNcT.getElement(0, 2));
      mbNctTotal.setElement((2*i)+1,  3*i,    mbNcT.getElement(1, 0));
      mbNctTotal.setElement((2*i)+1, (3*i)+1, mbNcT.getElement(1, 1));
      mbNctTotal.setElement((2*i)+1, (3*i)+2, mbNcT.getElement(1, 2));
      
      }
      
      IMatrix tangOpFinal = new IMatrix(cMatrixTotal);
      
      tangOpFinal.add(((mbNctTotal.mul2(derivedStressTotal)).mul2(residualDerivedStressTotal)).scale2(-1.0));
      
      return tangOpFinal;

    }*/
  
/*      public IMatrix calcMmatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
        
        double m1, m2, m3, m4, e, n;
        
        e = pNatCoord.getX();
        n = pNatCoord.getY();
        
        m1 = (0.25)*(1-e)*(1-n);
        m2 = (0.25)*(1+e)*(1-n);
        m3 = (0.25)*(1+e)*(1+n);
        m4 = (0.25)*(1-e)*(1+n);
        
        IMatrix mMatrix = new IMatrix(2,8);
        
        mMatrix.setElement(0, 0, m1);
        mMatrix.setElement(1, 1, m1);
        mMatrix.setElement(0, 2, m2);
        mMatrix.setElement(1, 3, m2);
        mMatrix.setElement(0, 4, m3);
        mMatrix.setElement(1, 5, m3);
        mMatrix.setElement(0, 6, m4);
        mMatrix.setElement(1, 7, m4);
        
        return mMatrix;
        
      }*/
      
/*      public IMatrix calcMgradMatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
        
        double dM1dE, dM1dN, dM2dE, dM2dN, 
               dM3dE, dM3dN, dM4dE, dM4dN, e, n;
        
        e = pNatCoord.getX();
        n = pNatCoord.getY();
        
        dM1dE = (0.25)*(-1+n);
        dM1dN = (0.25)*(-1+e);   
        
        dM2dE = (0.25)*(1-n);
        dM2dN = (0.25)*(-1-e);
        
        dM3dE = (0.25)*(1+n);
        dM3dN = (0.25)*(1+e);
      
        dM4dE = (0.25)*(-1-n);
        dM4dN = (0.25)*(1-e);
        
        IMatrix mGradMatrix = new IMatrix(4,8);
        
        mGradMatrix.setElement(0, 0, dM1dE);
        mGradMatrix.setElement(1, 1, dM1dE);
        mGradMatrix.setElement(0, 2, dM2dE);
        mGradMatrix.setElement(1, 3, dM2dE);
        mGradMatrix.setElement(0, 4, dM3dE);
        mGradMatrix.setElement(1, 5, dM3dE);
        mGradMatrix.setElement(0, 6, dM4dE);
        mGradMatrix.setElement(1, 7, dM4dE);
        mGradMatrix.setElement(2, 0, dM1dN);
        mGradMatrix.setElement(3, 1, dM1dN);
        mGradMatrix.setElement(2, 2, dM2dN);
        mGradMatrix.setElement(3, 3, dM2dN);
        mGradMatrix.setElement(2, 4, dM3dN);
        mGradMatrix.setElement(3, 5, dM3dN);
        mGradMatrix.setElement(2, 6, dM4dN);
        mGradMatrix.setElement(3, 7, dM4dN);
        
        return mGradMatrix;
        
      }*/
      
/*      public IMatrix calcNatCoordGradMatrix(IPoint3d pNatCoord){ // Verified 20/06/2018
        
        double dM1dE, dM1dN, dM2dE, dM2dN, 
        dM3dE, dM3dN, dM4dE, dM4dN, e, n;
        
        e = pNatCoord.getX();
        n = pNatCoord.getY();
        
        dM1dE = (0.25)*(-1+n);
        dM1dN = (0.25)*(-1+e);
        
        dM2dE = (0.25)*(1-n);
        dM2dN = (0.25)*(-1-e);
        
        dM3dE = (0.25)*(1+n);
        dM3dN = (0.25)*(1+e);
        
        dM4dE = (0.25)*(-1-n);
        dM4dN = (0.25)*(1-e);
        
        IMatrix shapeFunctionMatrix = new IMatrix(2,4);
        
        shapeFunctionMatrix.setElement(0, 0, dM1dE);
        shapeFunctionMatrix.setElement(0, 1, dM2dE);
        shapeFunctionMatrix.setElement(0, 2, dM3dE);
        shapeFunctionMatrix.setElement(0, 3, dM4dE);
        shapeFunctionMatrix.setElement(1, 0, dM1dN);
        shapeFunctionMatrix.setElement(1, 1, dM2dN);
        shapeFunctionMatrix.setElement(1, 2, dM3dN);
        shapeFunctionMatrix.setElement(1, 3, dM4dN);
        
        IMatrix jacobian = shapeFunctionMatrix.mul2(this.getCartesianNodalCoordsMatrix());
        IMatrix invJacobian = jacobian.inverse();
        
        double dEdX, dEdY, dNdX, dNdY;
        
        dEdX = invJacobian.getElement(0, 0);
        dEdY = invJacobian.getElement(1, 0);
        dNdX = invJacobian.getElement(0, 1);
        dNdY = invJacobian.getElement(1, 1);
        
        IMatrix natCoordGrad = new IMatrix(3,4);
        
        natCoordGrad.setElement(0, 0, dEdX);
        natCoordGrad.setElement(2, 1, (0.5)*dEdX);
        natCoordGrad.setElement(0, 2, dNdX);
        natCoordGrad.setElement(2, 3, (0.5)*dNdX);
        natCoordGrad.setElement(1, 1, dEdY);
        natCoordGrad.setElement(2, 0, (0.5)*dEdY);
        natCoordGrad.setElement(1, 3, dNdY);
        natCoordGrad.setElement(2, 2, (0.5)*dNdY);

        return natCoordGrad;

      }*/
  
  //---------------------------------------------------------------------------------- \\ Test - 4 Points
  
/*  public void initDiscontParametersOfNewIncidenceForConstantCell(){
    
    for(int j = 0; j < getIncidence().size(); j++){
      
      ElementNode nAux = getIncidence().get(j);
      
      BemNode bnAux = (BemNode) nAux.getNode();
     
      ((BemDegenerationForCsda) bnAux.getDgn()).setDiscontActiveStatus(true);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).
      setDiscontinuityNormalVector(getDiscontinuityNormalVector()); 
    
      IPoint3d pCartCoord = bnAux.getPoint();
    
      setShape(new BQ4());
    
      IPoint3d pNatCoord = getNaturalCoords(pCartCoord);
      
      setShape(new BQ1Other());
    
      IVector geomGradVector = getGradPhiVector(pNatCoord);
      
      this.setGeometricGradientVector(geomGradVector);
    
      ((BemDegenerationForCsda) bnAux.getDgn()).setGeometricGradientVector(geomGradVector);
    
    }

  }*/
  
  public void initDiscontParametersOfNewIncidences(){

    Representation repr = ((BemNode) getIncidence().get(0).getNode()).getDgn().getRepresentation();

    AnalysisModel am = repr.getAnalysisModel(); 

    IMatrix matrixNc = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal);

    IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);

    mbNcT.transpose();

    setMatrixNc(matrixNc);

    setMbNcT(mbNcT);

    super.calculateCoefficients();

    setShape(new BQ4()); 

    this.setJmatrix(calcJmatrix());

    for(int j = 0; j < getIncidence().size(); j++){

      ElementNode nAux = getIncidence().get(j);

      BemNode bnAux = (BemNode) nAux.getNode();

      ((BemDegenerationForCsda) bnAux.getDgn()).setDiscontActiveStatus(true);

      IVector discontVector = getDiscontinuityNormalVector();

      ((BemDegenerationForCsda) bnAux.getDgn()).
      setDiscontinuityNormalVector(discontVector);

      IPoint3d pCartCoord = bnAux.getPoint();

      IPoint3d pNatCoord = getNaturalCoords(pCartCoord);

      IVector gradPhiVector = getGradPhiVector(pNatCoord);

      IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(gradPhiVector);

      IMatrix mMatrix = calcMmatrix(pCartCoord);

      double mFunction = calcMfunction(pNatCoord);

      if(j == 0){

        setMmatrixPoint1(mMatrix);

        setGeometGradMatrixPoint1(gradPhiMatrix);

        setMfunctionPoint1(mFunction);

      }else if(j == 1) {

        setMmatrixPoint2(mMatrix);

        setGeometGradMatrixPoint2(gradPhiMatrix);

        setMfunctionPoint2(mFunction);

      }

      ((BemDegenerationForCsda) bnAux.getDgn()).setGeometricGradientMatrix(gradPhiMatrix);

      ((BemDegenerationForCsda) bnAux.getDgn()).setMmatrix(mMatrix);

      ((BemDegenerationForCsda) bnAux.getDgn()).setJmatrix(jMatrix);

      ((BemDegenerationForCsda) bnAux.getDgn()).setMfunction(mFunction);

    }

    setShape(new BQ1Other2(aCoefficient, bCoefficient, cCoefficient, getCartesianNodalCoordsMatrix()));

  }
  
  public double calcMfunction(IPoint3d pNatCoord){

    double mFunction;
    double phiFunction = 0.0;

    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
      for (int j = 0; j < geomIncAffectedByDispJump.size(); j++) {
        if (((BemNode) this.getGeometricIncidences().get(i).getNode())
            .coincides((BemNode) geomIncAffectedByDispJump.get(j).getNode())) {
          if(i == 0){
            phiFunction = phiFunction + (0.25*(1-pNatCoord.getX())*(1-pNatCoord.getY()));
          }else if(i == 1){
            phiFunction = phiFunction + (0.25*(1+pNatCoord.getX())*(1-pNatCoord.getY()));
          }else if(i == 2){
            phiFunction = phiFunction + (0.25*(1+pNatCoord.getX())*(1+pNatCoord.getY()));
          }else if(i == 3){
            phiFunction = phiFunction + (0.25*(1-pNatCoord.getX())*(1+pNatCoord.getY()));
          }
        }
      }
    } 
 
// Alternado
//    String cellLabel = this.getLabel();
//    
//    String cellLabelModified = cellLabel.substring(1, 4);
//    
//    System.out.println(cellLabelModified);
//    
//    int i = Integer.parseInt(cellLabelModified);
//    
//    int aux;
//    
//    if(i % 2 == 0) {
//      aux = 0;
//    } else {
//      aux = 1;
//    }
//    
//    mFunction = aux - phiFunction;
    
// Aleatorio
//    if(auxCount) {
//      Random gerador = new Random();
//      auxCalcMFunction = gerador.nextInt(2);
//      auxCount = false;
//    }
//
//    System.out.println(auxCalcMFunction);
//    
//    mFunction = auxCalcMFunction - phiFunction; 
    
    //mFunction = 0.5 - phiFunction; 
    
//    if((this.getIncidence().get(0).getY() > 66.5 && this.getIncidence().get(0).getX() > 30.0) ||
//       (this.getIncidence().get(0).getY() > 53.5 && this.getIncidence().get(0).getX() < 30.0)) {
//      
//      mFunction = 0.0 - phiFunction;
//      
//    } else {
//      
//      mFunction = 1.0 - phiFunction;
//      
//    }
    
//    if(this.getIncidence().get(0).getX() > 400.0){
//
//      mFunction = 1.0 - phiFunction;
//
//    } else {
//
//      mFunction = 0.0 - phiFunction;
//
//    }
    
//    double l = 200;
//    double w = l/10;
//    double y = this.getIncidence().get(0).getY();
//    
//    if((y < w)
//        || ((y > 2*w) && (y <3*w))
//        || ((y > 4*w) && (y <5*w))
//        || ((y > 6*w) && (y <7*w))
//        || ((y > 8*w) && (y <9*w))) {
//      mFunction = 1.0 - phiFunction;
//    }else {
//      mFunction = 0.0 - phiFunction;
//    }
    
    mFunction = 1.0 - phiFunction;
    
    return mFunction;

  }
  

  
  /**
   * A method to evaluate the normal vector to the discontinuity surface.
   * @param firstPrincipalStrainDir An IVector with the
   *        first principal strain direction at the bifurcation time.
   * @param theta A double with the angle (in rad) between the
   *        first principal strain direction and the normal vector
   */
  public void evaluateDiscontNormalOrientation(IVector firstPrincipalStrainDir, double theta, BemNode bn) {

    Representation repr = bn.getDgn().getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    double n1 = (firstPrincipalStrainDir.getElement(0) * Math.cos(theta)) 
        - (firstPrincipalStrainDir.getElement(1) * Math.sin(theta));

    double n2 = (firstPrincipalStrainDir.getElement(1) * Math.cos(theta)) 
        + (firstPrincipalStrainDir.getElement(0) * Math.sin(theta));

    IVector normal = new IVector(am.getDominion());
//    normal.setElement(0, n1);
//    normal.setElement(1, n2);
    //---------------------------------
    normal.setElement(0, +1.0);  
    normal.setElement(1, 0.0);
    //---------------------------------
    normal.scale(1.0 / normal.norm());
    
//    System.out.printf("nx = %2f  ", normal.getElement(0));
//    System.out.printf("ny = %2f  ", normal.getElement(1));
    

    this.setDiscontinuityNormalVector(normal);

  }

  /**
   * A method to update the bandwidth from the inelastic law.
   */
  public void updateBandwidthFromInelasticLaw(BemNode bn) {

    Material mat = bn.getDgn().getMaterial();

    if (mat instanceof SimoJuMaterial
        && mat.getDamageLaw() instanceof DamageLawExponentialForCsda) {
      
      this.setDiscontinuityBandwidth(((DamageLawExponentialForCsda) mat.getDamageLaw()).getH());
      
    }

  }
  
  public void checkDiscontinuityRegimeForBifurcationAnalysis() {
    
    if(((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getDamageLaw()).getStrongDiscontRegime() == true && 
        ((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(1).getNode()).getDgn().getMaterial().getDamageLaw()).getStrongDiscontRegime() == false) {
      
      ((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(1).getNode()).getDgn().getMaterial()
          .getDamageLaw()).setStrongDiscontRegime(true);
      
    } else if (((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial().getDamageLaw()).getStrongDiscontRegime() == false && 
        ((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(1).getNode()).getDgn().getMaterial().getDamageLaw()).getStrongDiscontRegime() == true) {
      
      ((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial()
          .getDamageLaw()).setStrongDiscontRegime(true);
      
    }

    if(((DamageLawExponentialForCsda) ((BemNode) this.getIncidence().get(0).getNode()).getDgn().getMaterial()
        .getDamageLaw()).getDirectStrongDiscontRegime() == false) {

      this.updateBandwidthFromInelasticLaw(((BemNode) this.getIncidence().get(0).getNode()));
      discontBandwidthForFirstNode = discontBandwidth;
      this.updateBandwidthFromInelasticLaw(((BemNode) this.getIncidence().get(1).getNode()));
      discontBandwidthForSecondNode = discontBandwidth;

    }   
    
  }
  
  /**
   * A method that verifies if the discontinuity initiation condition was achieved.
   * If true, the discontinuity is activated.
   * @throws Exception An Exception can be thrown.
   */
  public void checkAndActivateDiscontinuity(BemNode bn) throws Exception {

    Representation repr = bn.getDgn().getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();

    if (repr.getCm() instanceof UnifiedConstitutiveModel) {
      if (((UnifiedConstitutiveModel) repr.getCm())
          .getFilter() instanceof IsotropicConstitutiveModelFilter) {

        double dam = (Double) repr
            .getConstitutiveVariables(IsotropicConstitutiveModelFilter.SDAMAGE);

        if (dam != 0.0) {

          double ddamagedr = (Double) repr
              .getConstitutiveVariables(IsotropicConstitutiveModelFilter.TDAMAGE);
          
          double r = (Double) repr.getConstitutiveVariables(IsotropicConstitutiveModelFilter.KAPPA);
          IVector strain = (IVector) repr.getConstitutiveVariables().get(Degeneration.IVAR);
          IVector stress = (IVector) repr.getConstitutiveVariables().get(Degeneration.DIVAR);

          if (((DamageLawExponentialForCsda) bn.getDgn().getMaterial()
              .getDamageLaw()).getDirectStrongDiscontRegime()) {

            IMatrix aux = am.getActiveDualInternalVariablesTensor(stress);
            IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
            IMatrix eigenvectors = new IMatrix(ievd.getV());
            IMatrix eigenvalues = new IMatrix(ievd.getD());

            int maxEingevaluePos = 0;
            if (eigenvalues.getElement(0, 0) < eigenvalues.getElement(1, 1)) {
              maxEingevaluePos = 1;
            }

            IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
            firstPrincipalDir.setSize(am.getDominion());
            firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

            this.setDiscontActive(true);
            this.evaluateDiscontNormalOrientation(firstPrincipalDir, 0.0, bn);
            this.updateBandwidthFromInelasticLaw(bn);

          } else {

            if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SLFICMOliver) {

              IMatrix aux = am.getActiveInternalVariablesTensor(strain);
              IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
              IMatrix eigenvalues = new IMatrix(ievd.getD());

              // e1 > e2: principal strains.
              int maxEingevaluePos = 0;
              double e1 = 0.0;
              double e2 = 0.0;
              if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
                e1 = eigenvalues.getElement(0, 0);
                e2 = eigenvalues.getElement(1, 1);
              } else {
                maxEingevaluePos = 1;
                e1 = eigenvalues.getElement(1, 1);
                e2 = eigenvalues.getElement(0, 0);
              }

              // e1p = <e1>, e2p = <e2>.
              double e1p = 0.0;
              if (e1 > 0.0) {
                e1p = e1;
              }
              double e2p = 0.0;
              if (e2 > 0.0) {
                e2p = e2;
              }
              
              IMatrix eigenvectors = new IMatrix(ievd.getV());

              IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
              firstPrincipalDir.setSize(am.getDominion());
              firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

              double sin2Theta = -1.0 * ((e2 * (e1p - e2p)) 
                  + (e2p * (e1 - e2))) / (2.0 * (e1 - e2) * (e1p - e2p));
              double theta = 0.0;
              if (sin2Theta > 1.0) {
                theta = 1.0;
              } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
                double sinTheta = Math.sqrt(sin2Theta);
                theta = Math.asin(sinTheta);
                if (prevDiscontNormal.norm() > 1e-3) {
                  double alpha = Math
                      .atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                  if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                    theta = Math.PI - theta;
                  }
                  if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                    theta = -1.0 * theta;
                  }
                  if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                    theta = theta - Math.PI;
                  }
                }
              }

              double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

              double ettp = (e1p - e2p) * Math.sin(theta) * Math.sin(theta) + e2p;

              double gamma = 0.0;
              if (am instanceof BemPlaneStress) {
                gamma = bn.getDgn().getMaterial().getMaterialValues(Material.ELASTICITY);
              } else if (am instanceof BemPlaneStrain) {
                double nu = bn.getDgn().getMaterial().getMaterialValues(Material.POISSON);
                gamma = bn.getDgn().getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
              }
              
              double h = 1.0 - dam - (r * ddamagedr);

              double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ettp)));

              if (hcrit >= h) {
                // Bifurcation condition achieved.
                ((DamageLawExponentialForCsda) bn.getDgn().getMaterial()
                    .getDamageLaw()).setBifurcation(hcrit, r);
                this.setDiscontActive(true);
                this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta, bn);
                this.updateBandwidthFromInelasticLaw(bn);
              }

            }

            if (((UnifiedConstitutiveModel) repr.getCm()).getFilter() instanceof SLFICMSimoJu) {

              IMatrix aux = am.getActiveInternalVariablesTensor(strain);
              IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
              IMatrix eigenvectors = new IMatrix(ievd.getV());
              IMatrix eigenvalues = new IMatrix(ievd.getD());

              int maxEingevaluePos = 0;
              double e1 = 0.0;
              double e2 = 0.0;
              if (eigenvalues.getElement(0, 0) > eigenvalues.getElement(1, 1)) {
                e1 = eigenvalues.getElement(0, 0);
                e2 = eigenvalues.getElement(1, 1);
              } else {
                maxEingevaluePos = 1;
                e1 = eigenvalues.getElement(1, 1);
                e2 = eigenvalues.getElement(0, 0);
              }

              IVector firstPrincipalDir = new IVector(eigenvectors.getColumn(maxEingevaluePos));
              firstPrincipalDir.setSize(am.getDominion());
              firstPrincipalDir.scale(1.0 / firstPrincipalDir.norm());

              double sin2Theta = -1.0 * e2 / (e1 - e2);
              double theta = 0.0;
              if (sin2Theta > 1.0) {
                theta = 1.0;
              } else if (sin2Theta >= 0.0 && sin2Theta <= 1.0) {
                double sinTheta = Math.sqrt(sin2Theta);
                theta = Math.asin(sinTheta);
                if (prevDiscontNormal.norm() > 1e-3) {
                  double alpha = Math
                      .atan2(prevDiscontNormal.getElement(1), prevDiscontNormal.getElement(0));
                  if (alpha > 0.5 * Math.PI && alpha < Math.PI) {
                    theta = Math.PI - theta;
                  }
                  if (alpha < 0.0 && alpha > -0.5 * Math.PI) {
                    theta = -1.0 * theta;
                  }
                  if (alpha < -0.5 * Math.PI && alpha > -1.0 * Math.PI) {
                    theta = theta - Math.PI;
                  }
                }
              }

              double ett = (e1 - e2) * Math.sin(theta) * Math.sin(theta) + e2;

              double gamma = 0.0;
              if (am instanceof BemPlaneStress) {
                gamma = bn.getDgn().getMaterial().getMaterialValues(Material.ELASTICITY);
              } else if (am instanceof BemPlaneStrain) {
                double nu = bn.getDgn().getMaterial().getMaterialValues(Material.POISSON);
                gamma = bn.getDgn().getMaterial().getMaterialValues(Material.ELASTICITY) / (1.0 - nu * nu);
              }
              
              double h = 1.0 - dam - (r * ddamagedr);

              double hcrit = (1.0 - dam) * (1.0 - (r * r / (r * r - gamma * ett * ett)));

              if (hcrit >= h) {
                // Bifurcation condition achieved.
                ((DamageLawExponentialForCsda) bn.getDgn().getMaterial()
                    .getDamageLaw()).setBifurcation(hcrit, r);
                this.setDiscontActive(true);
                this.evaluateDiscontNormalOrientation(firstPrincipalDir, theta, bn);
                this.updateBandwidthFromInelasticLaw(bn);
              }

            }

          }

        }

      }
    }

  }
  
  // --------------------------------------------------------------------
  
  /**
   * A method to set the array of node elements affected by displacement jump,
   * given the initial point of the discontinuity surface and its normal orientation.
   * Until now, valid only for 2D elements.
   * @param pinit An IPoint3d, the initial point
   * @param normal An IVector the normal to the discontinuity surface
   */
  public void setGeomIncAffectedByDispJump(IPoint3d pinit, IVector normal) {

    geomIncAffectedByDispJump.clear();

    IVector tang = new IVector(this.getAnalysisModel().getDominion());
    tang.setElement(0, normal.getElement(1));
    tang.setElement(1, -1.0 * normal.getElement(0));

    IVector vectorInit = new IVector(this.getAnalysisModel().getDominion());
    vectorInit.setElement(0,
        geomIncOfDiscontInitialEdge.get(1).getNode().getPoint().getX() - pinit.getX());
    vectorInit.setElement(1,
        geomIncOfDiscontInitialEdge.get(1).getNode().getPoint().getY() - pinit.getY());
    vectorInit.scale(1.0 / vectorInit.norm());

    double thetaInit = Math.atan2(vectorInit.getElement(1), vectorInit.getElement(0));
    double thetaTang = Math.atan2(tang.getElement(1), tang.getElement(0));

    if (thetaTang == thetaInit || thetaTang == (thetaInit + Math.PI) 
        || thetaTang == (thetaInit - Math.PI)) {
      System.out.print("\n Discontinuity surface coincident with the initial element edge. \n\n");
      throw new UnsupportedOperationException();
    }

    if ((thetaInit <= 0.0 && thetaTang > thetaInit && thetaTang < (thetaInit + Math.PI))
        || (thetaInit > 0.0 && (thetaTang > thetaInit || thetaTang < (thetaInit - Math.PI)))) {

      // (* Tangent pointing inside the element. *)

      for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

        ElementNode node = this.getGeometricIncidences().get(i);

        if (!geomIncOfDiscontInitialEdge.contains(node)) {

          IVector vectorAux = new IVector(this.getAnalysisModel().getDominion());
          vectorAux.setElement(0, 
              this.getGeometricIncidences().get(i).getNode().getX() - pinit.getX());
          vectorAux.setElement(1, 
              this.getGeometricIncidences().get(i).getNode().getY() - pinit.getY());
          vectorAux.scale(1.0 / vectorAux.norm());

          double thetaAux = Math.atan2(vectorAux.getElement(1), vectorAux.getElement(0));

          if (thetaAux == thetaTang) {
            System.out.print("\n Discontinuity surface intercepting an element node. \n\n");
            throw new UnsupportedOperationException();
          }

          if ((thetaInit <= 0.0 && thetaAux > thetaTang) 
              || (thetaInit > 0.0 && thetaTang > 0.0 
                  && (thetaAux > thetaTang || thetaAux < (thetaInit - Math.PI))) 
              || (thetaInit > 0.0 && thetaTang < 0.0 
                  && (thetaAux > thetaTang && thetaAux < (thetaInit - Math.PI)))) {
            geomIncAffectedByDispJump.add(node);
          }

        }

      }

      geomIncAffectedByDispJump.add(geomIncOfDiscontInitialEdge.get(0));

    } else if ((thetaInit <= 0.0 && (thetaTang < thetaInit || thetaTang > (thetaInit + Math.PI)))
        || (thetaInit > 0.0 && thetaTang < thetaInit && thetaTang > (thetaInit - Math.PI))) {

      // (* tangent pointing outside the element. *)

      for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

        ElementNode node = this.getGeometricIncidences().get(i);

        if (!geomIncOfDiscontInitialEdge.contains(node)) {

          IVector vectorAux = new IVector(this.getAnalysisModel().getDominion());
          vectorAux.setElement(0, 
              this.getGeometricIncidences().get(i).getNode().getX() - pinit.getX());
          vectorAux.setElement(1, 
              this.getGeometricIncidences().get(i).getNode().getY() - pinit.getY());
          vectorAux.scale(1.0 / vectorAux.norm());

          double thetaAux = Math.atan2(vectorAux.getElement(1), vectorAux.getElement(0));

          double thetaTangNeg = Math.atan2(-1.0 * tang.getElement(1), -1.0 * tang.getElement(0));

          if (thetaAux == thetaTang) {
            System.out.print("\n Discontinuity surface intercepting an element node. \n\n");
            throw new UnsupportedOperationException();
          }

          if ((thetaInit <= 0.0 && thetaAux < thetaTangNeg)
              || (thetaInit > 0.0 && thetaTangNeg > 0.0 
                  && thetaAux < thetaTangNeg && thetaAux > thetaInit)
              || (thetaInit > 0.0 && thetaTangNeg < 0.0 
                  && (thetaAux < thetaTangNeg || thetaAux > thetaInit))) {
            geomIncAffectedByDispJump.add(node);
          }

        }

      }

      geomIncAffectedByDispJump.add(geomIncOfDiscontInitialEdge.get(1));

    } else {
      
      System.out.print(
          "\n Error during determining element side affected by displacment jump. \n\n");
      throw new UnsupportedOperationException();
      
    }

  }

  /** Set the geometric incidences affected by the displacement jump.
   *  @param affIncidences The ArrayList with the affected incidences. */
  public void setGeomIncAffectedByDispJump(ArrayList<ElementNode> affIncidences) {
    for (int i = 0; i < affIncidences.size(); i++) {
      geomIncAffectedByDispJump.add(i, affIncidences.get(i));
    }
  }

  /** Get the geometric incidences affected by the displacement jump.
   *  @return geomIncAffectedByDispJump The ArrayList with the affected incidences. */
  public ArrayList<ElementNode> getGeomIncAffectedByDispJump() {
    return geomIncAffectedByDispJump;
  }

  /** Set the geometric incidences that define the initial element edge
   *  crossed by the discontinuity surface.
   *  @param initIncidences The ArrayList with the incidences. */
  public void setGeomIncOfDiscontInitialEdge(ArrayList<ElementNode> initIncidences) {
    for (int i = 0; i < initIncidences.size(); i++) {
      geomIncOfDiscontInitialEdge.add(i, initIncidences.get(i));
    }
  }

  /** Get the geometric incidences that define the initial element edge
   *  crossed by the discontinuity surface.
   *  @return geomIncOfDiscontInitialEdge The ArrayList with the incidences. */
  public ArrayList<ElementNode> getGeomIncOfDiscontInitialEdge() {
    return geomIncOfDiscontInitialEdge;
  }
  
  /**
   * A method to set geomIncOfDiscontFinalEdge,
   * the array of element nodes defining the element's edge
   * which is intercepted by the final point of the discontinuity segment, after the definition of
   * the element nodes affected by displacement jump.
   */
  private void setGeomIncOfDiscontFinalEdge() {

    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {

      int jj = i + 1;
      if (i == (this.getGeometricIncidences().size() - 1)) {
        jj = 0;
      }

      if (!geomIncOfDiscontInitialEdge.contains(this.getGeometricIncidences().get(i))
          || !geomIncOfDiscontInitialEdge.contains(this.getGeometricIncidences().get(jj))) {

        int count = 0;
        if (geomIncAffectedByDispJump.contains(this.getGeometricIncidences().get(i))) {
          count++;
        }
        if (geomIncAffectedByDispJump.contains(this.getGeometricIncidences().get(jj))) {
          count++;
        }
        if (count == 1) {
          ArrayList<ElementNode> finalEdge = new ArrayList<ElementNode>();
          finalEdge.add(this.getGeometricIncidences().get(i));
          finalEdge.add(this.getGeometricIncidences().get(jj));
          setGeomIncOfDiscontFinalEdge(finalEdge);
        }

      }

    }

  }

  /** Set the geometric incidences that define the final element edge
   * crossed by the discontinuity surface.
   *  @param finalIncidences The ArrayList with the incidences. */
  public void setGeomIncOfDiscontFinalEdge(ArrayList<ElementNode> finalIncidences) {
    for (int i = 0; i < finalIncidences.size(); i++) {
      geomIncOfDiscontFinalEdge.add(i, finalIncidences.get(i));
    }
  }

  /** Get the geometric incidences that define the final element edge
   *  crossed by the discontinuity surface.
   *  @return geomIncOfDiscontFinalEdge The ArrayList with the incidences. */
  public ArrayList<ElementNode> getGeomIncOfDiscontFinalEdge() {
    return geomIncOfDiscontFinalEdge;
  }

  /** Set the 1D-coordinate for the initial discontinuity position.
   *  @param pos A double with the coordinate. */
  public void setInitDiscontPos(double pos) {
    initDiscontPos = pos;
  }

  /** Get the 1D-coordinate for the initial discontinuity position.
   *  @return initDiscontPos The double with the coordinate. */
  public double getInitDiscontPos() {
    return initDiscontPos;
  }

  /** Set the 1D-coordinate for the final discontinuity position.
   *  @param pos A double with the coordinate. */
  public void setFinalDiscontPos(double pos) {
    finalDiscontPos = pos;
  }

  /** Get the 1D-coordinate for the final discontinuity position.
   *  @return finalDiscontPos The double with the coordinate. */
  public double getFinalDiscontPos() {
    return finalDiscontPos;
  }

  /**
   * Initialize a cell with embedded discontinuity.
   * @param am AnalysisModel.
   * @param mat Material.
   * @param cm ConstitutiveModel.
   */
  public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {

    super.init(); 
    
    for(int i = 0; i < this.getIncidence().size(); i++){
      
      if (((BemNode) this.getIncidence().get(i).getNode()).getDgn() == null) {

        BemDegenerationForCsda dgn = new BemDegenerationForCsda();
        dgn.setOriginalLabel("BEMDegenerationForCSDA");
        Representation rep = new Representation(cm, am);
        dgn.setMaterial(mat);
        rep.setCartesianCoords(this.getIncidence().get(i).getNode().getPoint());
        dgn.setRepresentation(rep);
        dgn.init(this.getInitialLocBandwidth());

        ((BemNode) this.getIncidence().get(i).getNode()).setDgn(dgn);

      }
      
    }
    
    this.setDiscontinuityBandwidth(this.getInitialLocBandwidth());
    this.setDiscontinuityNormalVector(new IVector(2));
    this.setDisplacementJumpVector(new IVector(4));

  }

  /**
   * A method to track the discontinuity segment inside the element,
   * using a normal direction given by degeneration.
   * @param normal An IVector with the normal direction to the discontinuity surface
   */
  public void trackDiscontinuity(BemModel model) {

    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
    
    this.initDiscontPoint = pinit;

    try {
      setGeomIncAffectedByDispJump(pinit, discontNormal);
    } catch (Exception excep) {
      excep.printStackTrace();
    }

    setGeomIncOfDiscontFinalEdge();

    IPoint3d pfinal = getEdgeInterceptionPoint(pinit, discontNormal);
    
    this.finalDiscontPoint = pfinal;

    setFinalDiscontPos(getEdgePoint1DCoord(geomIncOfDiscontFinalEdge, pfinal));

  }

  /**
   * A method to get the gradient of function Phi,
   * which limits the jump displacements effects inside this element.
   * @return gradPhi the IVector with gradient components.
   */
  public IVector getGradPhiVector(IPoint3d pNatCoord) {

    IVector gradPhi = new IVector(this.getAnalysisModel().getDominion());

    IMatrix matrixNodalCartCoords = this.getCartesianNodalCoordsMatrix();
    IMatrix matrixDerivShape = this.getGeometricShape()
        .getDerivedShapeFunction(new double[] {pNatCoord.getX(), pNatCoord.getY(), 0.0}, matrixNodalCartCoords);
    IMatrix matrixDxDeta = new IMatrix(matrixDerivShape.getNumRow(),
        matrixNodalCartCoords.getNumCol());
    matrixDxDeta.mul(matrixDerivShape, matrixNodalCartCoords);

    IVector vectorDphiDeta = new IVector(this.getAnalysisModel().getDominion());
    for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
      for (int j = 0; j < geomIncAffectedByDispJump.size(); j++) {
        if (((BemNode) this.getGeometricIncidences().get(i).getNode())
            .coincides((BemNode) geomIncAffectedByDispJump.get(j).getNode())) {
          vectorDphiDeta.add(matrixDerivShape.getColumn(i));
        }
      }
    } 

    IMatrix matrixInvDxDeta = new IMatrix(matrixDxDeta.inverse());

    gradPhi.set(matrixInvDxDeta.mul(vectorDphiDeta));

    return gradPhi;

  }

  /**
   * A method to return a cartesian point of an element edge
   * given the edge's incidences and the 1D-coordinate, between 0 and 1.
   * @param edgeNodes An array of element nodes, defining the edge.
   * @param position A double with the 1D-coordinate.
   * @return A IPoint3d.
   */
  public IPoint3d getEdgePoint(ArrayList<ElementNode> edgeNodes, double position) {

    double[] p1 = edgeNodes.get(0).getPoint().getCoords();
    double[] p2 = edgeNodes.get(edgeNodes.size() - 1).getPoint().getCoords();
    for (int i = 0; i < p1.length; i++) {
      p1[i] = p1[i] + (position * (p2[i] - p1[i]));
    }
    return new IPoint3d(p1);

  }

  /**
   * A method to return an edge element 1D-coordinate (a double between 0 and 1),
   * corresponding to a given a cartesian point.
   * The edge's incidences may also be given as a parameter.
   * @param edgeNodes An array of element nodes, defining the edge.
   * @param point The reference point.
   * @return A double with the 1D-coordinate.
   */
  private double getEdgePoint1DCoord(ArrayList<ElementNode> edgeNodes, IPoint3d point) {

    double edgeLength = edgeNodes.get(0).getPoint()
        .distance(edgeNodes.get(edgeNodes.size() - 1).getPoint());
    double d1 = point.distance(edgeNodes.get(0).getPoint());
    double d2 = point.distance(edgeNodes.get(edgeNodes.size() - 1).getPoint());

    if (d1 + d2 - edgeLength < 0.001 * edgeLength) {
      return (d1 / edgeLength);
    } else {
      System.out.print("\n Error during evaluating an element edge 1D-coordinate: "
          + "the given point is not on the edge. \n\n");
      throw new UnsupportedOperationException();
    }

  }

  /**
   * A method to determine the intersection between the discontinuity surface
   * and the final element edge, i.e.,
   * the ending point of the discontinuity segment inside the element.
   * Note: it is necessary that the array with the geometric incidences defining the final edge,
   * geomIncOfDiscontFinalEdge, have been filled.
   * @param dip An IPoint3d with initial point of the discontinuity segment inside the element.
   * @param vNormal An IVector with the normal direction to the discontinuity surface.
   * @return An IPoint with final point of the discontinuity segment inside the element.
   */
  public IPoint3d getEdgeInterceptionPoint(IPoint3d dip, IVector normal) {

    double zero = +1.e-10;

    IPoint3d dp = new IPoint3d(dip.getX() + normal.getElement(1), 
        dip.getY() - normal.getElement(0));
    IPoint3d ep1 = geomIncOfDiscontFinalEdge.get(0).getNode().getPoint();
    IPoint3d ep2 = geomIncOfDiscontFinalEdge.get(1).getNode().getPoint();

    if (Math.abs(dip.getX() - dp.getX()) > zero && Math.abs(ep1.getX() - ep2.getX()) > zero) {

      double da = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
      double db = dip.getY() - (da * dip.getX());

      double ea = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
      double eb = ep1.getY() - (ea * ep1.getX());

      double coordX = (eb - db) / (da - ea);
      double coordY = (da * coordX) + db;

      return new IPoint3d(coordX, coordY);

    } else if (Math.abs(dip.getX() - dp.getX()) <= zero) {

      double ea = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
      double eb = ep1.getY() - (ea * ep1.getX());

      return new IPoint3d(dip.getX(), (ea * dip.getX()) + eb);

    } else if (Math.abs(ep1.getX() - ep2.getX()) <= zero) {

      double da = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
      double db = dip.getY() - (da * dip.getX());

      return new IPoint3d(ep1.getX(), (da * ep1.getX()) + db);

    } else {

      System.out.print("\n Error during evaluating interception of discontinuity line "
          + "and the final element edge: both paralell to Y-axis. \n\n");
      throw new UnsupportedOperationException();

    }

  }

  /**
   * A method to return the discontinuity direction based on initial 
   * and final points of the discontinuity segment.
   * @return An IVector.
   */
  public IVector getDiscontinuityDirection() {
    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
    IPoint3d pfinal = getEdgePoint(geomIncOfDiscontFinalEdge, finalDiscontPos);
    IVector dir = new IVector(3);
    for (int i = 0; i < dir.getSize(); i++) {
      dir.setElement(i, pfinal.getCoords()[i] - pinit.getCoords()[i]);
    }
    return dir;
  }

  /**
   * A method to return a point, in global coordinates, of the element's edge
   * intercepted by the final  point of the discontinuity segment.
   * @param pos A double The relative position.
   * @return An IPoint3d.
   */
  public IPoint3d getFinalDiscontPoint(double pos) {
    IPoint3d point = getEdgePoint(geomIncOfDiscontFinalEdge, pos);
    return point;
  }

  /**
   * A method to return the final discontinuity edge size.
   * @return A double.
   */
  public double getFinalDiscontinuityEdgeLength() {
    double length = geomIncOfDiscontFinalEdge.get(0).getPoint()
        .distance(geomIncOfDiscontFinalEdge.get(1).getPoint());
    return length;
  }

  /**
   * A method to return define an initial value for localization bandwidth.
   * @return A double.
   */
  public double getInitialLocBandwidth() {
    return (this.getElementMeanLengthOfSides());
  }

}

