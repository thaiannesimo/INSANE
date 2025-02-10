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

package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * A class representing an analysis model for a GFEM micromorphic continuum in a
 * plane strain state.
 * 
 * @author Pamela Reges, Leandro Lopes, Roque Pitangueira
 * @since February 2025
 */
public class GFemMicromorphicMediaPlaneStrain extends MicromorphicMediaPlane implements GFemAnalysisModel {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs an analysis model for a micromorphic continuum in a plane strain
   * state.
   */
  public GFemMicromorphicMediaPlaneStrain() {
    super();
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  @Override
  public int getNumberOfRelativeDeformationComponents() {
    return 4;
  }

  @Override
  public int getNumberOfMicrodeformationComponents() {
    return 4;
  }

  @Override
  public int getNumberOfMicrodeformationGradientComponents() {
    return 8;
  }

  @Override
  public Tensor getRelativeDeformationTensor(IVector v) {
    Tensor epsilon = new Tensor(2, 2);
    epsilon.setValue(1, 1, v.getElement(0));
    epsilon.setValue(2, 2, v.getElement(1));
    epsilon.setValue(1, 2, v.getElement(2));
    epsilon.setValue(2, 1, v.getElement(3));
    return epsilon;
  }

  @Override
  public Tensor getMicrodeformationTensor(IVector v) {
    Tensor e = new Tensor(2, 2);
    e.setValue(1, 1, v.getElement(4));
    e.setValue(2, 2, v.getElement(5));
    e.setValue(1, 2, v.getElement(6));
    e.setValue(2, 1, v.getElement(7));
    return e;
  }

  @Override
  public Tensor getMicrodeformationGradientTensor(IVector v) {
    Tensor gamma = new Tensor(3, 2);
    gamma.setValue(1, 1, 1, v.getElement(8));
    gamma.setValue(2, 2, 1, v.getElement(9));
    gamma.setValue(1, 2, 2, v.getElement(10));
    gamma.setValue(2, 1, 2, v.getElement(11));
    gamma.setValue(2, 2, 2, v.getElement(12));
    gamma.setValue(1, 1, 2, v.getElement(13));
    gamma.setValue(2, 1, 1, v.getElement(14));
    gamma.setValue(1, 2, 1, v.getElement(15));
    return gamma;
  }

  @Override // Energetically active.
  public int getNumberOfStressComponents() {
    return 4;
  }

  @Override // Energetically active.
  public int getNumberOfMicrostressAverageComponents() {
    return 4;
  }

  @Override // Energetically active.
  public int getNumberOfStressMomentComponents() {
    return 8;
  }

  @Override
  public IVector getDualInternalVariablesVector(Tensor t, Tensor s, Tensor m) {
    IVector dualInternalVariables = new IVector(16);
    dualInternalVariables.setElement(0,  t.getValue(1, 1));
    dualInternalVariables.setElement(1,  t.getValue(2, 2));
    dualInternalVariables.setElement(2,  t.getValue(1, 2));
    dualInternalVariables.setElement(3,  t.getValue(2, 1));
    dualInternalVariables.setElement(4,  s.getValue(1, 1));
    dualInternalVariables.setElement(5,  s.getValue(2, 2));
    dualInternalVariables.setElement(6,  s.getValue(1, 2));
    dualInternalVariables.setElement(7,  s.getValue(2, 1));
    dualInternalVariables.setElement(8,  m.getValue(1, 1, 1));
    dualInternalVariables.setElement(9,  m.getValue(1, 2, 2));
    dualInternalVariables.setElement(10, m.getValue(2, 1, 2));
    dualInternalVariables.setElement(11, m.getValue(2, 2, 1));
    dualInternalVariables.setElement(12, m.getValue(2, 2, 2));
    dualInternalVariables.setElement(13, m.getValue(2, 1, 1));
    dualInternalVariables.setElement(14, m.getValue(1, 2, 1));
    dualInternalVariables.setElement(15, m.getValue(1, 1, 2));
    return dualInternalVariables;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = {"Epsilon_xx", "Epsilon_yy", "Epsilon_xy", "Epsilon_yx", "e_xx", "e_yy", "e_xy", "e_yx", "Gamma_xxx", "Gamma_yyx", "Gamma_xyy", "Gamma_yxy", "Gamma_yyy", "Gamma_xxy", "Gamma_yxx", "Gamma_xyx"};
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = {"t_xx", "t_yy", "t_xy", "t_yx", "s_xx", "s_yy", "s_xy", "s_yx", "m_xxx", "m_xyy", "m_yxy", "m_yyx", "m_yyy", "m_yxx", "m_xyx", "m_xxy"};
    return dLabels;
  }

  @Override // Considering the same discretization for macro and micromotion
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix stateVariablesOperator = new IMatrix(6, 6 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 6; j++) {
        stateVariablesOperator.setElement(j, (6 * i) + j, n.getElement(i));
      }
    }
    return stateVariablesOperator;
  }

  @Override
  public IMatrix getMacromotionStateVariablesOperator(IVector n) {
    IMatrix matrixN = new IMatrix(2, 2 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 2; j++) {
        matrixN.setElement(j, (2 * i) + j, n.getElement(i));
      }
    }
    return matrixN;
  }

  @Override
  public IMatrix getMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = new IMatrix(4, 4 * (n.getSize()));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 4; j++) {
        matrixNbar.setElement(j, (4 * i) + j, n.getElement(i));
      }
    }
    return matrixNbar;
  }
  
  @Override
  public int getNumberOfMacroDof(int n) {
    return 2 * n;
  }
  
  @Override
  public int getNumberOfMacroDof(int n, int dof) {
    // gets the number of enriched nodes
    int nEnriched = (dof - 6 * n)/6;
    
    return 2 * n + nEnriched * 2;
  }

  @Override
  public int getNumberOfMicroDof(int n) {
    return 4 * n;
  }
  
  @Override
  public int getNumberOfMicroDof(int n, int dof) {
    // gets the number of enriched nodes
    int nEnriched = (dof - 6 * n)/6;
    
    return 4 * n + nEnriched * 4;
  }

  /**
   * Gets the rearrangement matrix accordingly to the plane strain state.
   * 
   * @return The rearrangement matrix accordingly to the plane strain state.
   */  
  public IMatrix getRearrangementMatrix() {
    IMatrix matrixM = new IMatrix(4, 4);
    matrixM.setElement(0, 0, 1.0);
    matrixM.setElement(1, 1, 1.0);
    matrixM.setElement(2, 3, 1.0);
    matrixM.setElement(3, 2, 1.0);
    return matrixM;
  }

  @Override
  public IMatrix getTransposedMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }

  /**
   * Mounts the "transposed" micromotion's state variable operator matrix
   * accordingly to the plane stress state.
   * 
   * @param matrixNbar
   *          The micromotion's state variable operator matrix.
   * 
   * @return The "transposed" micromotion's state variable operator matrix
   *         accordingly to the plane stress state.
   */
  public IMatrix getTransposedMicromotionStateVariablesOperator(IMatrix matrixNbar) {
    IMatrix matrixM = this.getRearrangementMatrix();
    IMatrix matrixNtbar = matrixM.mul2(matrixNbar);
    return matrixNtbar;
  }

  @Override
  public IMatrix getSymmetricMicromotionStateVariablesOperator(IVector n) {
    IMatrix matrixNbar = this.getMicromotionStateVariablesOperator(n);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(matrixNbar);
    IMatrix matrixNsbar = matrixNbar.add2(matrixNtbar).scale2(0.5);
    return matrixNsbar;
  }

  @Override
  public IMatrix getMacromotionInternalVariablesOperator(IMatrix dGAux, IMatrix cN) {
    
    int nNos = dGAux.getNumCol();
    
    //gets the first and second rows of the matrix dL (same multipliers for directions x and y)
    IMatrix dG = new IMatrix (2, nNos);
    dG.setRow(0, dGAux.getRowInVectorForm(0));
    dG.setRow(1, dGAux.getRowInVectorForm(2));
    
//    IMatrix dG = new IMatrix(2, dL.getNumCol());
    IMatrix matrixLuN = new IMatrix(4, (2 * nNos));
//    IMatrix j1 = this.invertJacobian(this.getJacobian(dL, cN));
//    dG.mul(j1, dL);
    for (int i = 0; i < nNos; i++) {
      matrixLuN.setElement(0, ((2 * i) + 0), dG.getElement(0, i));
      matrixLuN.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      matrixLuN.setElement(2, ((2 * i) + 0), dG.getElement(1, i));
      matrixLuN.setElement(3, ((2 * i) + 1), dG.getElement(0, i));
    }
    IMatrix matrixBu = this.getRearrangementMatrix().mul2(matrixLuN);
    return matrixBu;
  }

  @Override
  public IMatrix getMicromotionInternalVariablesOperator(IMatrix dGAux, IMatrix cN) {
    int nNos = dGAux.getNumCol();
    
    //gets the first and second rows of the matrix dL (same multipliers for directions x and y)
    IMatrix dG = new IMatrix (2, nNos);
    dG.setRow(0, dGAux.getRowInVectorForm(0));
    dG.setRow(1, dGAux.getRowInVectorForm(2));
    
    IMatrix matrixBphi = new IMatrix(8, (4 * nNos));

    for (int i = 0; i < nNos; i++) {
      matrixBphi.setElement(0, ((4 * i) + 0), dG.getElement(0, i));
      matrixBphi.setElement(1, ((4 * i) + 1), dG.getElement(0, i));
      matrixBphi.setElement(2, ((4 * i) + 2), dG.getElement(1, i));
      matrixBphi.setElement(3, ((4 * i) + 3), dG.getElement(1, i));
      matrixBphi.setElement(4, ((4 * i) + 1), dG.getElement(1, i));
      matrixBphi.setElement(5, ((4 * i) + 0), dG.getElement(1, i));
      matrixBphi.setElement(6, ((4 * i) + 3), dG.getElement(0, i));
      matrixBphi.setElement(7, ((4 * i) + 2), dG.getElement(0, i));
    }
    return matrixBphi;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    
    double lambda = e.getElement(0, 0);
    double mu = e.getElement(0, 1);
    double kappa = e.getElement(0, 2);
    double nu = e.getElement(0, 3);
    double sigma = e.getElement(0, 4);
    double tau = e.getElement(0, 5);
    double eta = e.getElement(0, 6);
    double tau1 = e.getElement(0, 7);
    double tau2 = e.getElement(0, 8);
    double tau3 = e.getElement(0, 9);
    double tau4 = e.getElement(0, 10);
    double tau5 = e.getElement(0, 11);
    double tau6 = e.getElement(0, 12);
    double tau7 = e.getElement(0, 13);
    double tau8 = e.getElement(0, 14);
    double tau9 = e.getElement(0, 15);
    double tau10 = e.getElement(0, 16);
    double tau11 = e.getElement(0, 17);

    IMatrix constitutiveModule = new IMatrix(45, 45);
    constitutiveModule.set(super.getAklmnMatrixFormat(lambda, mu, kappa), 0, 0);
    constitutiveModule.set(super.getEklmnMatrixFormat(lambda, mu, nu, sigma), 0, 9);
    constitutiveModule.set(super.getEklmnMatrixFormat(lambda, mu, nu, sigma).transpose3(), 9, 0);
    constitutiveModule.set(super.getBklmnMatrixFormat(lambda, mu, nu, sigma, tau, eta), 9, 9);
    constitutiveModule
        .set(super.getCklmnpqMatrixFormat(tau1, tau2, tau3, tau4, tau5, tau6, tau7, tau8, tau9, tau10, tau11), 18, 18);

    // delete all the columns related to the z direction
    for (int i = 0; i < 5; i++) {
      constitutiveModule = constitutiveModule.delCol(2);
    }
    
    for (int i = 0; i < 5; i++) {
      constitutiveModule = constitutiveModule.delCol(6);
    }
    
    for (int i = 0; i < 3; i++) {
      constitutiveModule = constitutiveModule.delCol(12);
    }
    
    for (int i = 0; i < 16; i++) {
      constitutiveModule = constitutiveModule.delCol(16);
    }
    
    // delete all the rows related to the z direction
    for (int i = 0; i < 5; i++) {
      constitutiveModule = constitutiveModule.delRow(2);
    }
    
    for (int i = 0; i < 5; i++) {
      constitutiveModule = constitutiveModule.delRow(6);
    }
    
    for (int i = 0; i < 3; i++) {
      constitutiveModule = constitutiveModule.delRow(12);
    }
    
    for (int i = 0; i < 16; i++) {
      constitutiveModule = constitutiveModule.delRow(16);
    }
    
    return constitutiveModule;
    
  }

  @Override // Considering the same discretization for macro and micromotion 
  public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c) {
    
    int nNos = dG.getNumCol();

    int nDofByNode = this.getNumberOfDof(1);
    int nMacroDofByNode = this.getNumberOfMacroDof(1);
    int nMicroDofByNode = this.getNumberOfMicroDof(1);
    
    //gets the first line of the matrix n (same multipliers for directions x and y)
    IVector nVec = n.getRowInVectorForm(0);
    
    int nInternalVariables = this.getNumberOfInternalVariables();
    int nRelativeDeformationComponents = this.getNumberOfRelativeDeformationComponents();
    int nMicrodeformationComponents = this.getNumberOfMicrodeformationComponents();
    int nMicrodeformationGradientComponents = this.getNumberOfMicrodeformationGradientComponents();
    
    IMatrix b = new IMatrix(nInternalVariables, (nDofByNode * nNos));
        
    IMatrix matrixBu = this.getMacromotionInternalVariablesOperator(dG, c);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(nVec);
    IMatrix matrixNsbar = this.getSymmetricMicromotionStateVariablesOperator(nVec);
    IMatrix matrixBphi = this.getMicromotionInternalVariablesOperator(dG, c);
     
    IMatrix matrixBuByNode = new IMatrix(nRelativeDeformationComponents, nMacroDofByNode);
    IMatrix matrixNtbarByNode = new IMatrix(nRelativeDeformationComponents, nMicroDofByNode);
    IMatrix matrixNsbarByNode = new IMatrix(nMicrodeformationComponents, nMicroDofByNode);
    IMatrix matrixBphiByNode = new IMatrix(nMicrodeformationGradientComponents, nMicroDofByNode);
    
    for (int i = 0; i < nNos; i++) {
      matrixBu.copySubMatrix(0, i * nMacroDofByNode, nRelativeDeformationComponents, nMacroDofByNode, 0, 0, matrixBuByNode);
      matrixNtbar.copySubMatrix(0, i * nMicroDofByNode, nRelativeDeformationComponents, nMicroDofByNode, 0, 0, matrixNtbarByNode);
      matrixNsbar.copySubMatrix(0, i * nMicroDofByNode, nMicrodeformationComponents, nMicroDofByNode, 0, 0, matrixNsbarByNode);
      matrixBphi.copySubMatrix(0, i * nMicroDofByNode, nMicrodeformationGradientComponents, nMicroDofByNode, 0, 0, matrixBphiByNode);
      
      matrixNtbarByNode.negate();
      
      b.set(matrixBuByNode, 0, i * nDofByNode);
      b.set(matrixNtbarByNode, 0, nMacroDofByNode + i * nDofByNode);
      b.set(matrixNsbarByNode, nRelativeDeformationComponents, nMacroDofByNode + i * nDofByNode);
      b.set(matrixBphiByNode, (nRelativeDeformationComponents + nMicrodeformationComponents), nMacroDofByNode + i * nDofByNode);
    }
    
    return b;
  }
  
 public IMatrix getInternalVariablesOperator(IMatrix dG, IMatrix d2, IMatrix n, IMatrix c, int nDof) {
    
    int nNos = dG.getNumCol();
    int nDofByNode = this.getNumberOfDof(1);
    int nMacroDofByNode = this.getNumberOfMacroDof(1);
    int nMicroDofByNode = this.getNumberOfMicroDof(1);
    
    //gets the first line of the matrix n (same multipliers for directions x and y)
    IVector nVec = n.getRowInVectorForm(0);
    
    int nInternalVariables = this.getNumberOfInternalVariables();
    int nRelativeDeformationComponents = this.getNumberOfRelativeDeformationComponents();
    int nMicrodeformationComponents = this.getNumberOfMicrodeformationComponents();
    int nMicrodeformationGradientComponents = this.getNumberOfMicrodeformationGradientComponents();
    
    IMatrix b = new IMatrix(nInternalVariables, nDof);
        
    IMatrix matrixBu = this.getMacromotionInternalVariablesOperator(dG, c);
    IMatrix matrixNtbar = this.getTransposedMicromotionStateVariablesOperator(nVec);
    IMatrix matrixNsbar = this.getSymmetricMicromotionStateVariablesOperator(nVec);
    IMatrix matrixBphi = this.getMicromotionInternalVariablesOperator(dG, c);
     
    IMatrix matrixBuByNode = new IMatrix(nRelativeDeformationComponents, nMacroDofByNode);
    IMatrix matrixNtbarByNode = new IMatrix(nRelativeDeformationComponents, nMicroDofByNode);
    IMatrix matrixNsbarByNode = new IMatrix(nMicrodeformationComponents, nMicroDofByNode);
    IMatrix matrixBphiByNode = new IMatrix(nMicrodeformationGradientComponents, nMicroDofByNode);
    
    for (int i = 0; i < nNos; i++) {
      matrixBu.copySubMatrix(0, i * nMacroDofByNode, nRelativeDeformationComponents, nMacroDofByNode, 0, 0, matrixBuByNode);
      matrixNtbar.copySubMatrix(0, i * nMicroDofByNode, nRelativeDeformationComponents, nMicroDofByNode, 0, 0, matrixNtbarByNode);
      matrixNsbar.copySubMatrix(0, i * nMicroDofByNode, nMicrodeformationComponents, nMicroDofByNode, 0, 0, matrixNsbarByNode);
      matrixBphi.copySubMatrix(0, i * nMicroDofByNode, nMicrodeformationGradientComponents, nMicroDofByNode, 0, 0, matrixBphiByNode);
      
      matrixNtbarByNode.negate();
      
      b.set(matrixBuByNode, 0, i * nDofByNode);
      b.set(matrixNtbarByNode, 0, nMacroDofByNode + i * nDofByNode);
      b.set(matrixNsbarByNode, nRelativeDeformationComponents, nMacroDofByNode + i * nDofByNode);
      b.set(matrixBphiByNode, (nRelativeDeformationComponents + nMicrodeformationComponents), nMacroDofByNode + i * nDofByNode);
    }
    
    return b;
  }
  
  @Override // Considering the same discretization for macro and micromotion
  public IMatrix getStateVariablesOperator(IMatrix d, IMatrix n, IMatrix c) {
    IMatrix stateVariablesOperator = new IMatrix(6, 6 * (n.getNumCol()));
    for (int i = 0; i < (n.getNumCol()); i++) {
      for (int j = 0; j < 6; j++) {
        stateVariablesOperator.setElement(j, (6 * i) + j, n.getElement(1, i));
      }
    }
    return stateVariablesOperator;
  }

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(dl.getNumCol() * this.getNumberOfDof(1), dl.getNumCol() * this.getNumberOfDof(1));
    transf.setIdentity();
    return transf;
  }

  @Override
  public IMatrix getRelativeDeformationMatrix(IVector v) {
    // TODO Auto-generated method stub
    return null;
  }
  
}
