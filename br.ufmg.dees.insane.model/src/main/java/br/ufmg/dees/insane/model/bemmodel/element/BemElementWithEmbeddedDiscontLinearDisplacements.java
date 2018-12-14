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
import br.ufmg.dees.insane.model.bemmodel.node.BemNode;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.BQ1Other;
import br.ufmg.dees.insane.model.femmodel.shape.BQ4;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.LinearEquationSystems;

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

  private boolean discontActiveEN1 = false;
  
  private boolean discontActiveEN2 = false;
  
  private IVector prevDiscontNormal = new IVector(2);
  
  private IVector discontNormal = new IVector(2);
  
  private double discontBandwidth;
  
  private IVector displJump = new IVector(4);
  
  //private IVector displJump1 = new IVector(2);
  
  //private IVector displJump2 = new IVector(2);
  
  private int maxIter = 1000; //original
  
  //private int maxIter = 100000;
  
  private double tolerance = 0.0001; // original
  
  //private double tolerance = 0.1;
  
  private final double zero = 1e-10;
  
  private boolean conv = false;
  
  /**
   * Set the discontActive status.
   * @param active A boolean.
   */
  public void setDiscontActiveEN1Status(boolean active) {
    discontActiveEN1 = active;
  }

  /**
   * Get the discontActive status.
   * @return discontActive A boolean.
   */
  public boolean getDiscontActiveEN1Status() {
    return discontActiveEN1;
  }
  
  /**
   * Set the discontActive status.
   * @param active A boolean.
   */
  public void setDiscontActiveEN2Status(boolean active) {
    discontActiveEN2 = active;
  }

  /**
   * Get the discontActive status.
   * @return discontActive A boolean.
   */
  public boolean getDiscontActiveEN2Status() {
    return discontActiveEN2;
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
  
  /**
   * A method to evaluates the displacement jump components using Newton's iterative method.
   * @param e An IVector with the current regular part of strain.
   * @throws Exception An exception can be thrown.
   */
  public void updateDisplacementJump() throws Exception {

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
      f.scale(-1.0); // original
      //f.scale(1.0); // original
      IMatrix dfdu = this.getTangOpForInterfaceEquilibriumEqEvaluation();
      duJump.set(new LinearEquationSystems().croutSolver(dfdu, f));
      displJump.add(duJump);
      
      IVector duJumpAux1 = new IVector(2); 
      IVector duJumpAux2 = new IVector(2);
      
      IVector dispJumpAux1 = new IVector(2);
      IVector dispJumpAux2 = new IVector(2);
      

      duJumpAux1.setElement(0, duJump.getElement(0));
      duJumpAux1.setElement(1, duJump.getElement(1));

      duJumpAux2.setElement(0, duJump.getElement(2));
      duJumpAux2.setElement(1, duJump.getElement(3));
      

      dispJumpAux1.setElement(0, displJump.getElement(0));
      dispJumpAux1.setElement(1, displJump.getElement(1));

      dispJumpAux2.setElement(0, displJump.getElement(2));
      dispJumpAux2.setElement(1, displJump.getElement(3));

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
  public IVector getResidualDiscontEquilibriumVector() throws Exception {
    
    IVector f1 = new IVector(2);
    IVector f2 = new IVector(2);
    IVector fTotal = new IVector(4);
    
    for(int i=0; i<this.getIncidence().size() ; i++){
      
      ElementNode elementNode = this.getIncidence().get(i);
      
      Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation();
      
      AnalysisModel am = repr.getAnalysisModel(); 
      
      IMatrix matrixNc = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
      
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
      
      mbNcT.transpose(); 
      
      IVector regStrain = new IVector((IVector) ((BemNode) elementNode.getNode()).getDgn()
          .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
      
      IMatrix matrixEo = am.
          getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());

      this.setShape(new BQ4());
      
      IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
      
      IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
      
      this.setShape(new BQ1Other());

      double mFunctionValue = this.calcMfunction(incidPointNatCoord);
      
      IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
    
    //-----------------------------------------------------------------------------------
        
      IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
      IMatrix mMatrix = this.calcMmatrix(incidPointCartCoord);
    
      IMatrix jMatrix = this.calcJmatrix();
    
    //-----------------------------------------------------------------------------------
    
      IVector regularStress = matrixEo.mul(regStrain);
      
      IMatrix initialStrainAux1 = gradPhiMatrix.mul2(mMatrix);
      
      IMatrix initialStrainAux2 = jMatrix.scale2(mFunctionValue);
      
      initialStrainAux2.scale(-1.0);
      
      IMatrix initialStrainAux3 = initialStrainAux1.add2(initialStrainAux2);
      
      IVector initialStrain = initialStrainAux3.mul(displJump);
      
      initialStrain.scale(-1.0);
      
      IVector initialStress = matrixEo.mul(initialStrain);

    //-----------------------------------------------------------------------------------
    
      IVector interfaceStrain = new IVector(regStrain);
      
      interfaceStrain.add(initialStrain);
      
      IMatrix interfaceStrainAux1 = matrixNc.mul2(mMatrix);
      
      IVector interfaceStrainAux2 = interfaceStrainAux1.mul(displJump);
      
      IVector interfaceStrainAux3 = interfaceStrainAux2.scale2(1/discontBandwidth);
    
      interfaceStrain.add(interfaceStrainAux3);
    
      IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
        ((BemNode) elementNode.getNode()).getDgn().getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    
      interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
        ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());
      
      interfaceStress.scale2(-1.0);
    
    //-----------------------------------------------------------------------------------
    
      IVector fAux = regularStress.add2(initialStress);
      
      fAux.add2(interfaceStress);
      
      IVector f = mbNcT.mul(fAux);
      
      if(i == 0){
        f1 = f;
      } else if(i == 1){
        f2 = f;
      }

    }
    
    fTotal.setElement(0, f1.getElement(0));
    fTotal.setElement(1, f1.getElement(1));
    fTotal.setElement(2, f2.getElement(0));
    fTotal.setElement(3, f2.getElement(1));

    return fTotal;

  }
  
  /**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   */
  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { // Verified in 27/06/2018
    
    IMatrix dfdu1 = new IMatrix(2,4);
    IMatrix dfdu2 = new IMatrix(2,4);
    IMatrix dfduTotal = new IMatrix(4,4);

    //-----------------------------------------------------------------------------------

    for(int i=0; i<this.getIncidence().size() ; i++){
      
      ElementNode elementNode = this.getIncidence().get(i);
      
      Representation repr = ((BemNode) elementNode.getNode()).getDgn().getRepresentation(); 
      
      AnalysisModel am = repr.getAnalysisModel(); 
      
      IMatrix matrixNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
      
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
      
      mbNcT.transpose();
      
      IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
      
      this.setShape(new BQ4());
      
      IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
      
      IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
      
      this.setShape(new BQ1Other());
      
      double mFunctionValue = this.calcMfunction(incidPointNatCoord);
      
      IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
    
     //-----------------------------------------------------------------------------------
        
     IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
     IMatrix mMatrix = this.calcMmatrix(incidPointCartCoord);
    
     IMatrix jMatrix = this.calcJmatrix();

     //-----------------------------------------------------------------------------------
     
     IMatrix matrixAux1 = gradPhiMatrix.mul2(mMatrix);
     
     matrixAux1.scale(-1.0);
     
     IMatrix matrixAux2 = jMatrix.scale2(mFunctionValue);
     
     IMatrix matrixAux3 = matrixAux1.add2(matrixAux2);
     
     IMatrix matrixAux4 = matrixEo.mul2(matrixAux3);
     
     //-----------------------------------------------------------------------------------
    
    IMatrix residualDerivedStressAux1 = jMatrix.scale2(mFunctionValue);
    
    IMatrix residualDerivedStressAux2 = matrixNc.mul2(mMatrix);
    
    IMatrix residualDerivedStressAux3 = residualDerivedStressAux2.scale2(1/discontBandwidth);
    
    IMatrix residualDerivedStressAux4 = gradPhiMatrix.mul2(mMatrix);
    
    residualDerivedStressAux4.scale(-1.0);
    
    IMatrix residualDerivedStress = residualDerivedStressAux1.add2(residualDerivedStressAux3);
    
    residualDerivedStress.add(residualDerivedStressAux4);

    //------------------------------------------------------------------------------- 
    
    IMatrix matrixInterfaceEt = repr.getCm()
        .mountCt(am, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getMaterial(), repr.getConstitutiveVariables()); 
    
    matrixInterfaceEt = am.modifyDualInternalVariablesOperator(matrixInterfaceEt, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getGeometricProperties());
    
    IMatrix matrixAux5 = matrixInterfaceEt.mul2(residualDerivedStress);
    
    matrixAux5.scale(-1.0);
    
    IMatrix dfduAux = matrixAux4.add2(matrixAux5);

    IMatrix dfdu = mbNcT.mul2(dfduAux);
    
    if(i == 0){
      dfdu1 = dfdu;
    }else if(i == 1){
      dfdu2 = dfdu;
    }
    
    }
    
    dfduTotal.setElement(0, 0, dfdu1.getElement(0, 0));
    dfduTotal.setElement(0, 1, dfdu1.getElement(0, 1));
    dfduTotal.setElement(0, 2, dfdu1.getElement(0, 2));
    dfduTotal.setElement(0, 3, dfdu1.getElement(0, 3));
    dfduTotal.setElement(1, 0, dfdu1.getElement(1, 0));
    dfduTotal.setElement(1, 1, dfdu1.getElement(1, 1));
    dfduTotal.setElement(1, 2, dfdu1.getElement(1, 2));
    dfduTotal.setElement(1, 3, dfdu1.getElement(1, 3));
    
    dfduTotal.setElement(2, 0, dfdu2.getElement(0, 0));
    dfduTotal.setElement(2, 1, dfdu2.getElement(0, 1));
    dfduTotal.setElement(2, 2, dfdu2.getElement(0, 2));
    dfduTotal.setElement(2, 3, dfdu2.getElement(0, 3));
    dfduTotal.setElement(3, 0, dfdu2.getElement(1, 0));
    dfduTotal.setElement(3, 1, dfdu2.getElement(1, 1));
    dfduTotal.setElement(3, 2, dfdu2.getElement(1, 2));
    dfduTotal.setElement(3, 3, dfdu2.getElement(1, 3));

    return dfduTotal;

  }
  
 /**
   * A method to evaluates the residual equilibrium vector in the discontinuity surface.
   * @param regStrain An IVector with the regular and continuous part of the strain.
   * @return resDiscontEqVector An IVector with the residual vector.
   * @throws Exception An Exception can be thrown.*//*
   
  public IVector getResidualDiscontEquilibriumVector() throws Exception { // Verified in 27/06/2018

    IVector aVectorTotal = new IVector(4);
    
    IMatrix cMatrixTotal = new IMatrix(4,4);
    
    IVector stressTotal = new IVector(6);

    IMatrix mbNctTotal = new IMatrix(4,6);
    
    //-----------------------------------------------------------------------------------
    
    for(int i=0; i<this.getIncidence().size() ; i++){
      
      Representation repr = ((BemNode) this.getIncidence().get(i).getNode()).getDgn().getRepresentation();
      
      AnalysisModel am = repr.getAnalysisModel(); 
      
      IMatrix matrixNc = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
      
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal);
      
      mbNcT.transpose(); 
      
      ElementNode elementNode = this.getIncidence().get(i);
      
      IVector regStrain = new IVector((IVector) ((BemNode) elementNode.getNode()).getDgn()
          .getRepresentation().getConstitutiveVariables(Degeneration.IVAR));
      
      IMatrix matrixEo = am.
          getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
      
      IVector aKvector = (mbNcT.mul2(matrixEo)).mul(regStrain);

      this.setShape(new BQ4());
      
      IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
      
      IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
      
      this.setShape(new BQ1Other());

      double mFunctionValue = this.calcMfunction(incidPointNatCoord);
      
      IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
    
    //-----------------------------------------------------------------------------------
        
      IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
          .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
      IMatrix mMatrix = this.calcMmatrix(incidPointCartCoord);
    
      IMatrix jMatrix = this.calcJmatrix();
    
    //-----------------------------------------------------------------------------------
    
      IMatrix aKmatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
    
      IMatrix bKmatrix = ((mbNcT.mul2(matrixEo)).mul2(jMatrix)).scale2(mFunctionValue);

      IMatrix cKmatrix = bKmatrix.add2(aKmatrix.scale2(-1.0));
    
    //-----------------------------------------------------------------------------------
    
      IVector interfaceStrain = new IVector(regStrain);
    
      interfaceStrain.add(((gradPhiMatrix.mul2(mMatrix)).mul(displJump)).scale2(-1.0));
    
      interfaceStrain.add((jMatrix.mul(displJump)).scale2(mFunctionValue));
    
      interfaceStrain.add(((matrixNc.mul2(mMatrix)).mul(displJump)).scale2(1/discontBandwidth));
    
      IVector interfaceStress = repr.getCm().mountDualInternalVariableVector(interfaceStrain, am,
        ((BemNode) elementNode.getNode()).getDgn().getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
    
      interfaceStress = am.modifyDualInternalVariablesVector(interfaceStress,
        ((BemNode) elementNode.getNode()).getDgn().getGeometricProperties());
    
    //-----------------------------------------------------------------------------------
    
      aVectorTotal.setElement(2*i, aKvector.getElement(0));
      aVectorTotal.setElement((2*i)+1, aKvector.getElement(1));
    
      for(int j=0; j<4; j++){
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

  }
  
  *//**
   * A method to evaluates the tangential operator for linearization of the
   * discontinuity surface equilibrium equation, used in Newton's method.
   * @return An IMatrix.
   * @throws Exception An Exception can be thrown.
   *//*
  public IMatrix getTangOpForInterfaceEquilibriumEqEvaluation() throws Exception { // Verified in 27/06/2018
    
    IMatrix cMatrixTotal = new IMatrix(4,4);

    IMatrix mbNctTotal = new IMatrix(4,6);
    
    IMatrix derivedStressTotal = new IMatrix(6,6);
    
    IMatrix residualDerivedStressTotal = new IMatrix(6,4);

    //-----------------------------------------------------------------------------------

    for(int i=0; i<this.getIncidence().size() ; i++){
      
      Representation repr = ((BemNode) this.getIncidence().get(i).getNode()).getDgn().getRepresentation(); 
      
      AnalysisModel am = repr.getAnalysisModel(); 
      
      IMatrix matrixNc = ((BemAnalysisModel) am).getSymmetricPartOfAGradientVectorAsMatrix(discontNormal); 
      
      IMatrix mbNcT = ((BemAnalysisModel) am).getGradientVectorAsMatrix(discontNormal); 
      
      mbNcT.transpose();
      
      ElementNode elementNode = this.getIncidence().get(i);
      
      IMatrix matrixEo = am.getDualInternalVariablesOperator(((BemNode) elementNode.getNode()).getDgn().getMaterial().getPs());
      
      this.setShape(new BQ4());
      
      IPoint3d incidPointCartCoord = elementNode.getNode().getPoint();
      
      IPoint3d incidPointNatCoord = this.getNaturalCoords(incidPointCartCoord);
      
      this.setShape(new BQ1Other());
      
      double mFunctionValue = this.calcMfunction(incidPointNatCoord);
      
      IVector graPhiVector = this.getGradPhiVector(incidPointNatCoord);
    
    //-----------------------------------------------------------------------------------
        
     IMatrix gradPhiMatrix = ((BemAnalysisModel) am)
        .getSymmetricPartOfAGradientVectorAsMatrix(graPhiVector);
    
     IMatrix mMatrix = this.calcMmatrix(incidPointCartCoord);
    
     IMatrix jMatrix = this.calcJmatrix();
    
    //-----------------------------------------------------------------------------------
    
    IMatrix aKmatrix = ((mbNcT.mul2(matrixEo)).mul2(gradPhiMatrix)).mul2(mMatrix);
    
    IMatrix bKmatrix = ((mbNcT.mul2(matrixEo)).mul2(jMatrix)).scale2(mFunctionValue);
    
    IMatrix cKmatrix = bKmatrix.add2(aKmatrix.scale2(-1.0));
    
    //-----------------------------------------------------------------------------------
    
    for(int j=0; j<4; j++){
      cMatrixTotal.setElement(2*i, j, cKmatrix.getElement(0, j));
      cMatrixTotal.setElement((2*i)+1, j, cKmatrix.getElement(1, j));
    }
    
    //-----------------------------------------------------------------------------------
    
    IMatrix residualDerivedStress = jMatrix.scale2(mFunctionValue);
    
    residualDerivedStress.add((matrixNc.mul2(mMatrix)).scale2(1/discontBandwidth));
    
    residualDerivedStress.add((gradPhiMatrix.mul2(mMatrix)).scale2(-1.0));
    
    //------------------------------------------------------------------------------- 
    
    for(int j=0; j<4; j++){
      residualDerivedStressTotal.setElement(3*i, j,     residualDerivedStress.getElement(0, j));
      residualDerivedStressTotal.setElement((3*i)+1, j, residualDerivedStress.getElement(1, j));
      residualDerivedStressTotal.setElement((3*i)+2, j, residualDerivedStress.getElement(2, j));
    }
    
    //------------------------------------------------------------------------------- 
    IMatrix matrixInterfaceEt = repr.getCm()
        .mountCt(am, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getMaterial(), repr.getConstitutiveVariables()); 
    
    matrixInterfaceEt = am.modifyDualInternalVariablesOperator(matrixInterfaceEt, ((BemDegenerationForCsda) ((BemNode) elementNode.getNode()).getDgn()).getGeometricProperties());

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
  
  public IMatrix calcMmatrix(IPoint3d pCartCoord){
    
    IPoint3d p1, p2;
    
    double x1, x2, y1, y2, a, b, e, m1, m2;
    
    p1 = this.getIncidence().get(0).getNode().getPoint();
    
    p2 = this.getIncidence().get(1).getNode().getPoint();
    
    x1 = p1.getX();
    x2 = p2.getX();
    y1 = p1.getY();
    y2 = p2.getY();
    
    a = -(y1+y2)/((x1*y2) - (x2*y1));
    b = (x1 + x2)/((x1*y2) - (x2*y1));
    
    //a = 0.0;
    //b = 6;
    
    //a = (2*(Math.pow(x2, 2)*y2 + x2*(- Math.pow(x2, 4) + 2*Math.pow(x2, 2)*Math.pow(y2, 2) + Math.pow(x2, 2) - Math.pow(y2, 4) + Math.pow(y2, 2))^(1/2) - Math.pow(y2, 3)))/(Math.pow(x2, 2)*(- Math.pow(x2, 4) + 2*Math.pow(a, b)x2^2*Math.pow(a, b)y2^2 + Math.pow(a, b)x2^2 - Math.pow(a, b)y2^4 + Math.pow(a, b)y2^2)^(1/2) - Math.pow(a, b)y2^2*(- Math.pow(a, b)x2^4 + 2*Math.pow(a, b)x2^2*Math.pow(a, b)y2^2 + Math.pow(a, b)x2^2 - Math.pow(a, b)y2^4 + Math.pow(a, b)y2^2)^(1/2) + x1*Math.pow(a, b)y2^3 - Math.pow(a, b)x2^3*y1 - 2*x2*Math.pow(a, b)y2^3 + 2*Math.pow(a, b)x2^3*y2 - x1*x2^2*y2 + x2*y1*y2^2 - x1*x2*(- x2^4 + 2*x2^2*y2^2 + x2^2 - y2^4 + y2^2)^(1/2) + y1*y2*(- x2^4 + 2*x2^2*y2^2 + x2^2 - y2^4 + y2^2)^(1/2))
    
    e = (a*pCartCoord.getX()) + (b*pCartCoord.getY());
    
    m1 = (1-e)/2;
    m2 = (1+e)/2;
    
    IMatrix mMatrix = new IMatrix(2,4);
    
    mMatrix.setElement(0, 0, m1);
    mMatrix.setElement(1, 1, m1);
    mMatrix.setElement(0, 2, m2);
    mMatrix.setElement(1, 3, m2);
    
    return mMatrix;
    
  }
  
  public IMatrix calcMgradMatrix(IPoint3d pNatCoord){ 
    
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
    
  }
  
  public IMatrix calcJmatrix(){
    
    IPoint3d p1, p2;
    
    double x1, x2, y1, y2, a, b;
    
    p1 = this.getIncidence().get(0).getNode().getPoint();
    
    p2 = this.getIncidence().get(1).getNode().getPoint();
    
    x1 = p1.getX();
    x2 = p2.getX();
    y1 = p1.getY();
    y2 = p2.getY();

    a = -(y1+y2)/((x1*y2) - (x2*y1));
    b = (x1 + x2)/((x1*y2) - (x2*y1));
    
    //a = 0.0;
    //b = 6;
    
    IMatrix jMatrix = new IMatrix(3,4);
    
    jMatrix.setElement(0, 0, -0.5*a);
    jMatrix.setElement(0, 2, 0.5*a);
    jMatrix.setElement(1, 1, -0.5*b);
    jMatrix.setElement(1, 3, 0.5*b);
    jMatrix.setElement(2, 0, -0.25*b);
    jMatrix.setElement(2, 1, -0.25*a);
    jMatrix.setElement(2, 2, 0.25*b);
    jMatrix.setElement(2, 3, 0.25*a);

    return jMatrix;
    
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
    
    mFunction = 0.5 - phiFunction;
    //mFunction = 1.0 - phiFunction;

    return 1.0;
    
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
    //normal.setElement(0, n1);
   // normal.setElement(1, n2);
    //---------------------------------
    normal.setElement(0, +1.0);
    normal.setElement(1, 0.0);
    //---------------------------------
    normal.scale(1.0 / normal.norm());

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
  
  /**
   * A method that verifies if the discontinuity initiation condition was achieved.
   * If true, the discontinuity is activated.
   * @throws Exception An Exception can be thrown.
   */
  public void checkAndActivateDiscontinuity(BemNode bn, int i) throws Exception {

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

            if(i == 0){
              this.setDiscontActiveEN1Status(true);
            } else if(i == 1){
              this.setDiscontActiveEN2Status(true);
            }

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
                if(i == 0){
                  this.setDiscontActiveEN1Status(true);
                } else if(i == 1){
                  this.setDiscontActiveEN2Status(true);
                }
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
                if(i == 0){
                  this.setDiscontActiveEN1Status(true);
                } else if(i == 1){
                  this.setDiscontActiveEN2Status(true);
                }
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
  public void trackDiscontinuity() {

    IPoint3d pinit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);

    try {
      setGeomIncAffectedByDispJump(pinit, discontNormal);
    } catch (Exception excep) {
      excep.printStackTrace();
    }

    setGeomIncOfDiscontFinalEdge();

    IPoint3d pfinal = getEdgeInterceptionPoint(pinit, discontNormal);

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
  private IPoint3d getEdgePoint(ArrayList<ElementNode> edgeNodes, double position) {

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
  private IPoint3d getEdgeInterceptionPoint(IPoint3d dip, IVector normal) {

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

