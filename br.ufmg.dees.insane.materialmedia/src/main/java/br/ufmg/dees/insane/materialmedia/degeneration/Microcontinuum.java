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

package br.ufmg.dees.insane.materialmedia.degeneration;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.MicromorphicMedia;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.ListIterator;

/**
 * A class representing a microcontinuum (RVE) assigned to the material particle.
 * @author Leandro Lopes
 * @since 16/03/2019, last modified November 2020
 */
public abstract class Microcontinuum extends PrescribedDegeneration implements Serializable {

  private static final long serialVersionUID = 1L;
  
  /** The internal (micro)degeneration list of this microcontinuum. */
  private final ArrayList<Degeneration> internalDegenerations = new ArrayList<Degeneration>();
  
  /** The contour (micro)degeneration list of this microcontinuum. */
  private final ArrayList<Degeneration> contourDegenerations = new ArrayList<Degeneration>();
  
  /** The initial constitutive module of this microcontinuum. */
  private IMatrix initialConstitutiveModule;
  
  @Override
  public IMatrix mountC() throws Exception {
    if (initialConstitutiveModule == null) {
      Representation repr = this.getRepresentation();
      AnalysisModel am = repr.getAnalysisModel();
      int nDualInternalVariables = am.getNumberOfDualInternalVariables();
      int nInternalVariables = am.getNumberOfInternalVariables();
      IMatrix constitutiveModule = new IMatrix(nDualInternalVariables, nInternalVariables);
      IVector internalVariablesElementaryState = new IVector(nInternalVariables);
      for (int i = 0; i < nInternalVariables; i++) {
        internalVariablesElementaryState.zero();
        internalVariablesElementaryState.setElement(i, 1.0);
        constitutiveModule.setColumn(i, this.mountConstitutiveModuleColumnByHomogenization(internalVariablesElementaryState, (byte) 3));
      }
      constitutiveModule.add(constitutiveModule.transpose3());
      constitutiveModule.scale(0.5);
      this.initialConstitutiveModule = am.modifyDualInternalVariablesOperator(constitutiveModule, this.getGeometricProperties());
      return initialConstitutiveModule;
    } else {
      return initialConstitutiveModule;
    }
  }
  
  @Override
  public IMatrix mountCs() throws Exception {
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();   
    int nDualInternalVariables = am.getNumberOfDualInternalVariables();
    int nInternalVariables = am.getNumberOfInternalVariables();
    IMatrix constitutiveModule = new IMatrix(nDualInternalVariables, nInternalVariables);
    IVector internalVariablesElementaryState = new IVector(nInternalVariables);
    for (int i = 0; i < nInternalVariables; i++) {
      internalVariablesElementaryState.zero();
      internalVariablesElementaryState.setElement(i, 1.0);
      constitutiveModule.setColumn(i, this.mountConstitutiveModuleColumnByHomogenization(internalVariablesElementaryState, (byte) 2));
    }
    constitutiveModule.add(constitutiveModule.transpose3());
    constitutiveModule.scale(0.5);
    return am.modifyDualInternalVariablesOperator(constitutiveModule, this.getGeometricProperties());
  }
  
  @Override
  public IMatrix mountCt() throws Exception { // It's not appropriate!
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();   
    int nDualInternalVariables = am.getNumberOfDualInternalVariables();
    int nInternalVariables = am.getNumberOfInternalVariables();
    IMatrix constitutiveModule = new IMatrix(nDualInternalVariables, nInternalVariables);
    IVector internalVariablesElementaryState = new IVector(nInternalVariables);
    for (int i = 0; i < nInternalVariables; i++) {
      internalVariablesElementaryState.zero();
      internalVariablesElementaryState.setElement(i, 1.0);
      constitutiveModule.setColumn(i, this.mountConstitutiveModuleColumnByHomogenization(internalVariablesElementaryState, (byte) 1));
    }
    constitutiveModule.add(constitutiveModule.transpose3());
    constitutiveModule.scale(0.5);
    return am.modifyDualInternalVariablesOperator(constitutiveModule, this.getGeometricProperties());
  }
  
  /**
   * Mounts the constitutive module column by homogenization from an elementary state of a particular set of internal variables: v = [epsilon, phi, gamma].
   * 
   * @param v = [epsilon, phi, gamma] A particular set of internal variables in an elementary state.
   * @param equilibriumType Equilibrium type: 1 - "Tangent", 2 - "Secant" and 3 - "Elastic".
   * 
   * @return The constitutive module column by homogenization from an elementary state of a particular set of internal variables: v = [epsilon, phi, gamma].
   * @throws Exception An Exception can be thrown
   */
  private IVector mountConstitutiveModuleColumnByHomogenization(IVector v, byte equilibriumType) throws Exception {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();
    int dimension = am.getDominion();
    
    int nInternalDegenerations = this.getInternalDegenerations().size();
    Tensor[] internalCauchyStress = new Tensor[nInternalDegenerations];
    for (int i = 0; i < nInternalDegenerations; i++) {
      internalCauchyStress[i] = this.getMicroDualInternalVariables(this.internalDegenerations.get(i), v, equilibriumType);
    }
    
    int nContourDegenerations = this.getContourDegenerations().size();
    Tensor[] contourCauchyStress = new Tensor[nContourDegenerations];
    for (int i = 0; i < nContourDegenerations; i++) {
      contourCauchyStress[i] = this.getMicroDualInternalVariables(this.contourDegenerations.get(i), v, equilibriumType);
    }
    
    int nSubcontour = this.getNumberOfSubcontours();
    int nSubcontourIPs = nContourDegenerations / nSubcontour;
       
    double geometricDomain = this.getGeometricDomain();
    
    Tensor tkl = new Tensor(2, dimension);
    Tensor skl = new Tensor(2, dimension);
    Tensor mklm = new Tensor(3, dimension);
    
    for (int k = 1; k <= dimension; k++) {
      for (int l = 1; l <= dimension; l++) {
        double value = 0.0;
        ListIterator<Degeneration> dgs = this.getContourDegenerations().listIterator();
        while (dgs.hasNext()) {
          int index = dgs.nextIndex();
          int subcontour = index / nSubcontourIPs;
          Degeneration dgn = dgs.next();
          double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
          Tensor cauchyStress = contourCauchyStress[index];
          IVector n = this.getNormalVector(dgn.getRepresentation().getNaturalcoords().toDouble(), subcontour);
          double weight = dgn.getRepresentation().getWeight();
          double jac = this.getContourJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(), subcontour);
          double coeff = this.getMicrocontinuumCoefficient();
          for (int i = 1; i <= dimension; i++) {
            value += 1 / geometricDomain * pointCoords[k - 1] * cauchyStress.getValue(i, l) * n.getElement(i - 1) * weight * jac * coeff;
          }
        }
        tkl.setValue(k, l, value);
      }
    }
    
    for (int k = 1; k <= dimension; k++) {
      for (int l = 1; l <= dimension; l++) {
        double value = 0.0;
        ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
        while (dgs.hasNext()) {
          int index = dgs.nextIndex();
          Degeneration dgn = dgs.next();
          Tensor cauchyStress = internalCauchyStress[index];
          double weight = dgn.getRepresentation().getWeight();
          double jac = this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble());
          double coeff = this.getMicrocontinuumCoefficient();          
          value += 1 / geometricDomain * cauchyStress.getValue(k, l) * weight * jac * coeff;
        }
        skl.setValue(k, l, value);
      }
    }
    
    for (int k = 1; k <= dimension; k++) {
      for (int l = 1; l <= dimension; l++) {
        for (int m = 1; m <= dimension; m++) {
          double value = 0.0;
          ListIterator<Degeneration> dgs = this.getContourDegenerations().listIterator();
          while (dgs.hasNext()) {
            int index = dgs.nextIndex();
            int subcontour = index / nSubcontourIPs;
            Degeneration dgn = dgs.next();
            double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
            Tensor cauchyStress = contourCauchyStress[index];
            IVector n = this.getNormalVector(dgn.getRepresentation().getNaturalcoords().toDouble(), subcontour);
            double weight = dgn.getRepresentation().getWeight();
            double jac = this.getContourJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble(), subcontour);
            double coeff = this.getMicrocontinuumCoefficient();
            for (int i = 1; i <= dimension; i++) {
              value += 1 / geometricDomain * pointCoords[k - 1] * cauchyStress.getValue(i, l) * pointCoords[m - 1] * n.getElement(i - 1) * weight * jac * coeff;
            }         
          }
          mklm.setValue(k, l, m, value);
        }
      }
    }
    
    return am.getDualInternalVariablesVector(tkl, skl, mklm);
  }
  
  /**
   * Mounts the constitutive module column by homogenization from an elementary state of a particular set of internal variables: v = [epsilon, phi, gamma]
   * using only domain integrals.
   * 
   * @param v = [epsilon, phi, gamma] A particular set of internal variables in an elementary state.
   * @param equilibriumType Equilibrium type: 1 - "Tangent", 2 - "Secant" and 3 - "Elastic".
   * 
   * @return The constitutive module column by homogenization from an elementary state of a particular set of internal variables: v = [epsilon, phi, gamma].
   * @throws Exception An Exception can be thrown
   */
  private IVector mountConstitutiveModuleColumnByHomogenizationDomain(IVector v, byte equilibriumType) throws Exception {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();
    int dimension = am.getDominion();
    
    // for a granular microcontinuum, this list contains all the degenerations for all the subdomains of this degeneration
    int nInternalDegenerations = this.getInternalDegenerations().size();
    Tensor[] internalCauchyStress = new Tensor[nInternalDegenerations];
    for (int i = 0; i < nInternalDegenerations; i++) {
      internalCauchyStress[i] = this.getMicroDualInternalVariables(this.internalDegenerations.get(i), v, equilibriumType);
    }
       
    // area of each subdomain contained by this degeneration
    double geometricDomain = this.getGeometricDomain();
    
    Tensor tkl = new Tensor(2, dimension);
    Tensor skl = new Tensor(2, dimension);
    Tensor mklm = new Tensor(3, dimension);
    
    // t_kl integral for all the n subdomains that compose this degeneration
    for (int k = 1; k <= dimension; k++) {
      for (int l = 1; l <= dimension; l++) {
        double value = 0.0;
        ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
        while (dgs.hasNext()) {
          int index = dgs.nextIndex();
          Degeneration dgn = dgs.next();
          double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
          Tensor cauchyStress = internalCauchyStress[index];
          double weight = dgn.getRepresentation().getWeight();
          double jac = this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble());
          double coeff = this.getMicrocontinuumCoefficient();
          Tensor cauchyStressDiv = this.getMicroDualInternalVariablesDivergent(dgn, v, equilibriumType);

          for (int j = 1; j <= dimension; j++) {
            value += 1 / geometricDomain * (cauchyStress.getValue(k, l) + pointCoords[k - 1] * cauchyStressDiv.getValue(l) * weight * jac * coeff);
          }

        }
        tkl.setValue(k, l, value);
      }
    }
    
    // s_kl integral for all the n subdomains that compose this degeneration
    for (int k = 1; k <= dimension; k++) {
      for (int l = 1; l <= dimension; l++) {
        double value = 0.0;
        ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
        while (dgs.hasNext()) {
          int index = dgs.nextIndex();
          Degeneration dgn = dgs.next();
          Tensor cauchyStress = internalCauchyStress[index];
          double weight = dgn.getRepresentation().getWeight();
          double jac = this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble());
          double coeff = this.getMicrocontinuumCoefficient();          
          value += 1 / geometricDomain * cauchyStress.getValue(k, l) * weight * jac * coeff;
        }
        skl.setValue(k, l, value);
      }
    }
    
    // m_klm integral for all the n subdomains that compose this degeneration
    for (int k = 1; k <= dimension; k++) {
      for (int l = 1; l <= dimension; l++) {
        for (int m = 1; m <= dimension; m++) {
          double value = 0.0;
          ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
          while (dgs.hasNext()) {
            int index = dgs.nextIndex();
            Degeneration dgn = dgs.next();
            double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
            Tensor cauchyStress = internalCauchyStress[index];
            Tensor cauchyStressDiv = this.getMicroDualInternalVariablesDivergent(dgn, v, equilibriumType);
            double weight = dgn.getRepresentation().getWeight();
            double jac = this.getDomainJacobianTransformation(dgn.getRepresentation().getNaturalcoords().toDouble());
            double coeff = this.getMicrocontinuumCoefficient();
            value += 1 / geometricDomain * (cauchyStress.getValue(k, l) * pointCoords[m - 1] + pointCoords[k - 1] 
                * (cauchyStressDiv.getValue(l) * pointCoords[m - 1] + cauchyStress.getValue(m, l)) * weight * jac * coeff);        
          }
          mklm.setValue(k, l, m, value);
        }
      }
    }
    
    return am.getDualInternalVariablesVector(tkl, skl, mklm);
  }
  
  /**
   * Return the "dual internal variables" of the microscopic motion (inside microcontinuum) in a provided point due to an elementary state.
   * Note: Suitable only for (macro)internal variable elementary states.
   * 
   * @param dgn The (micro)degeneration located in the point.
   * @param v = [epsilon, phi, gamma] A particular set of internal variables in an elementary state.
   * @param equilibriumType Equilibrium type: 1 - "Tangent", 2 - "Secant" and 3 - "Elastic".
   * 
   * @return The "dual internal variables" of the microscopic motion (inside microcontinuum) in a provided point due to an elementary state.
   */
  private Tensor getMicroDualInternalVariables(Degeneration dgn, IVector v, byte equilibriumType) throws Exception {
    Representation repr = dgn.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    v = this.getMicroInternalVariables(dgn, v);
    IVector dualIntVarVector = new IVector(v.getSize());
    if (equilibriumType == (byte) 1) {
      dualIntVarVector.mul(repr.getCm().mountCt(am, dgn.getMaterial(), repr.getConstitutiveVariables()), v);
    } else if (equilibriumType == (byte) 2) {
      dualIntVarVector.mul(repr.getCm().mountCs(am, dgn.getMaterial(), repr.getConstitutiveVariables()), v);
    } else if (equilibriumType == (byte) 3) {
      dualIntVarVector.mul(repr.getCm().mountC(am, dgn.getMaterial(), repr.getConstitutiveVariables()), v);
    }
    dualIntVarVector = am.modifyDualInternalVariablesVector(dualIntVarVector, this.getGeometricProperties());
    IMatrix dualIntVarMatrix = am.getActiveDualInternalVariablesTensor(dualIntVarVector);
    int dimension = this.getRepresentation().getAnalysisModel().getDominion();
    Tensor dualIntVariables = new Tensor(2, dimension);
    for (int i = 1; i <= dimension; i++) {
      for (int j = 1; j <= dimension; j++) {
        dualIntVariables.setValue(i, j, dualIntVarMatrix.getElement(i - 1, j - 1));
      }
    }   
    return dualIntVariables;
  }
  
  /**
   * Return the "dual internal variables divergent" of the microscopic motion (inside microcontinuum) in a provided point due to an elementary state.
   * Note: Suitable only for (macro)internal variable elementary states.
   * 
   * @param dgn The (micro)degeneration located in the point.
   * @param v = [epsilon, phi, gamma] A particular set of internal variables in an elementary state.
   * @param equilibriumType Equilibrium type: 1 - "Tangent", 2 - "Secant" and 3 - "Elastic".
   * 
   * @return The "dual internal variables" of the microscopic motion (inside microcontinuum) in a provided point due to an elementary state.
   */
  private Tensor getMicroDualInternalVariablesDivergent(Degeneration dgn, IVector v, byte equilibriumType) throws Exception {
    Representation repr = dgn.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    
    Tensor dispSecondGrad = this.getMicroInternalVariablesGradient(dgn, v);
    
    int dimension = am.getDominion();
    
    Tensor dualIntVarGrad = new Tensor(1, dimension);
    
    // sigma_il,i = s_l = D_iljk,i * u'k,j + D_ijkl * u'_k,ji
    
    // D_ijkl * u'_k,ji
    Tensor constTensor = null;
    
    if (equilibriumType == (byte) 1) {
      constTensor = am.getDualInternalVariablesOperatorTensor(repr.getCm().mountCt(am, dgn.getMaterial(), repr.getConstitutiveVariables()));
    } else if (equilibriumType == (byte) 2) {
      constTensor = am.getDualInternalVariablesOperatorTensor(repr.getCm().mountCs(am, dgn.getMaterial(), repr.getConstitutiveVariables()));
    } else if (equilibriumType == (byte) 3) {
      constTensor = am.getDualInternalVariablesOperatorTensor(repr.getCm().mountC(am, dgn.getMaterial(), repr.getConstitutiveVariables()));
    }
    
    for (int l = 1; l <= dimension; l++) {
      double value = 0.0;
      for (int i = 1; i <= dimension; i++) {
        for (int j = 1; j <= dimension; j++) {
          for (int k = 1; k <= dimension; k++) {
            
            value += constTensor.getValue(i, l, j, k) * dispSecondGrad.getValue(k, j, i);
          }
        }
      }
      dualIntVarGrad.setValue(l, value);
    }
  
//    dualIntVarVector = am.modifyDualInternalVariablesVector(dualIntVarVector, this.getGeometricProperties());
//    IMatrix dualIntVarMatrix = am.getActiveDualInternalVariablesTensor(dualIntVarVector);
//    int dimension = this.getRepresentation().getAnalysisModel().getDominion();
//    Tensor dualIntVariables = new Tensor(2, dimension);
//    for (int i = 1; i <= dimension; i++) {
//      for (int j = 1; j <= dimension; j++) {
//        dualIntVariables.setValue(i, j, dualIntVarMatrix.getElement(i - 1, j - 1));
//      }
//    } 
    
    
    return dualIntVarGrad;
  }
  
  /**
   * Return the internal variables of the microscopic motion (inside microcontinuum) in a provided point.
   * Note: u'_l,k = (K_pk + J_ap1 * δ_akmn * Em * En) * epsilon_pl + phi_lk + Hmkin1 * Em * gamma_lin
   * 
   * @param dgn The (micro)degeneration located in the point.
   * @param v = [epsilon, phi, gamma] A particular set of internal variable of this degeneration.
   * 
   * @return The internal variables of the microscopic motion (inside microcontinuum) in a provided point.
   */
  private IVector getMicroInternalVariables(Degeneration dgn, IVector v) {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();
    
    Tensor epsilon = am.getRelativeDeformationTensor(v);
    Tensor phi = am.getMicrodeformationTensor(v);
    Tensor gamma = am.getMicrodeformationGradientTensor(v);
    
    double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
    
    Tensor parameterKpk = this.getGeometricParameterK();
    Tensor parametroJap1 = this.getInverseGeometricParameterJ();
    Tensor parameterHmkin1 = this.getInverseGeometricParamenterH();
    
    int dimension = am.getDominion();
    Tensor displacementGradient = new Tensor(2, dimension);
    for (int l = 1; l <= dimension; l++) {
      for (int k = 1; k <= dimension; k++) {
        double value = 0.0;
        for (int p = 1; p <= dimension; p++) {
          value += parameterKpk.getValue(p, k) * epsilon.getValue(p, l);
          for (int a = 1; a <= dimension; a++) {
            for (int m = 1; m <= dimension; m++) {
              for (int n = 1; n <= dimension; n++) {
                value += parametroJap1.getValue(a, p) * Tensor.kroneckerDelta(a, k, m, n) * pointCoords[m - 1] * pointCoords[n - 1] * epsilon.getValue(p, l);
              }
            }
          }
        }
        value += phi.getValue(l, k);
        for (int m = 1; m <= dimension; m++) {
          for (int i = 1; i <= dimension; i++) {
            for (int n = 1; n <= dimension; n++) {
              value += parameterHmkin1.getValue(m, k, i, n) * pointCoords[m - 1] * gamma.getValue(l, i, n);
            }
          } 
        }
        displacementGradient.setValue(l, k, value);
      }
    }
    
    IMatrix intVariables = displacementGradient.getTensor();
    intVariables.add(intVariables.transpose3());
    for (int i = 0; i < dimension; i++) {
      intVariables.setElement(i, i, intVariables.getElement(i, i) * 0.5);
    }
    
    return dgn.getRepresentation().getAnalysisModel().getActiveInternalVariablesVector(intVariables);
  }
  
  /**
   * Return the gradient of the internal variables of the microscopic motion (inside microcontinuum) in a provided point.
   * Note: u'_k,ji = J_ap1 * δ_ajmn * epsilon_pk (δ_mi * En + Em * δ_ni) + Hijqn1 * gamma_kqn
   *
   * 
   * @param dgn The (micro)degeneration located in the point.
   * @param v = [epsilon, phi, gamma] A particular set of internal variable of this degeneration.
   * 
   * @return The internal variables gradient of the microscopic motion (inside microcontinuum) in a provided point.
   */
  private Tensor getMicroInternalVariablesGradient(Degeneration dgn, IVector v) {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();
    
    Tensor epsilon = am.getRelativeDeformationTensor(v);
    Tensor gamma = am.getMicrodeformationGradientTensor(v);
    
    double[] pointCoords = dgn.getRepresentation().getCartesianCoords().getCoords();
    
    Tensor parametroJap1 = this.getInverseGeometricParameterJ();
    Tensor parameterHijqn1 = this.getInverseGeometricParamenterH();
    
    int dimension = am.getDominion();
    Tensor displacementSecondGradient = new Tensor(3, dimension);
    
    for (int k = 1; k <= dimension; k++) {
      for (int j = 1; j <= dimension; j++) {
        for (int i = 1; i <= dimension; i++) {
          double value = 0.0;
          for (int a = 1; a <= dimension; a++) {
            for (int p = 1; p <= dimension; p++) {
              for (int n = 1; n <= dimension; n++) {
                value += parametroJap1.getValue(a, p) * Tensor.kroneckerDelta(a, j, i, n) * pointCoords[n - 1] * epsilon.getValue(p, k);
              }
            }
          }
          
          for (int a = 1; a <= dimension; a++) {
            for (int p = 1; p <= dimension; p++) {
              for (int m = 1; m <= dimension; m++) {
                value += parametroJap1.getValue(a, p) * Tensor.kroneckerDelta(a, j, m, i) * pointCoords[m - 1] * epsilon.getValue(p, k);
              }
            }
          }
          
          for (int q = 1; q <= dimension; q++) {
            for (int n = 1; n <= dimension; n++) {
              value += parameterHijqn1.getValue(i, j, q, n) * gamma.getValue(k, q, n);
            }
          }
          
          displacementSecondGradient.setValue(k, j, i, value);
        }
      }
    }
    
    displacementSecondGradient.add(displacementSecondGradient.transpose());
    displacementSecondGradient = displacementSecondGradient.scale(0.5);
    
    // ANTIGA SAÍDA
//    IMatrix intVariablesGrad = displacementSecondGradient.getTensor();
//    intVariablesGrad.add(intVariablesGrad.transpose3());
//    for (int i = 0; i < dimension; i++) {
//      intVariablesGrad.setElement(i, i, intVariablesGrad.getElement(i, i) * 0.5);
//    }
    
    //return dgn.getRepresentation().getAnalysisModel().getActiveInternalVariablesVector(intVariablesGrad);
    
    return displacementSecondGradient;
  }
  
  /**
   * Return the internal variables of the microscopic motion (inside microcontinuum) in a central point of this microcontinuum.
   * Note: u'_l,k = (K_pk + J_ap1 * δ_akmn * Em * En) * epsilon_pl + phi_lk + Hmkin1 * Em * gamma_lin
   * 
   * @param dgn The (micro)degeneration located in the point.
   * @param v = [epsilon, phi, gamma] A particular set of internal variable of this degeneration.
   * 
   * @return The internal variables of the microscopic motion (inside microcontinuum) in a central point of this microcontinuum.
   */
  public IVector getCentralMicroInternalVariables(Degeneration dgn, IVector v) {
    Representation repr = this.getRepresentation();
    MicromorphicMedia am = (MicromorphicMedia) repr.getAnalysisModel();
    
    Tensor epsilon = am.getRelativeDeformationTensor(v);
    Tensor phi = am.getMicrodeformationTensor(v);
    Tensor gamma = am.getMicrodeformationGradientTensor(v);
    
    double[] pointCoords = { 0.0, 0.0, 0.0 };
    
    Tensor parameterKpk = this.getGeometricParameterK();
    Tensor parametroJap1 = this.getInverseGeometricParameterJ();
    Tensor parameterHmkin1 = this.getInverseGeometricParamenterH();
    
    int dimension = am.getDominion();
    Tensor displacementGradient = new Tensor(2, dimension);
    for (int l = 1; l <= dimension; l++) {
      for (int k = 1; k <= dimension; k++) {
        double value = 0.0;
        for (int p = 1; p <= dimension; p++) {
          value += parameterKpk.getValue(p, k) * epsilon.getValue(p, l);
          for (int a = 1; a <= dimension; a++) {
            for (int m = 1; m <= dimension; m++) {
              for (int n = 1; n <= dimension; n++) {
                value += parametroJap1.getValue(a, p) * Tensor.kroneckerDelta(a, k, m, n) * pointCoords[m - 1] * pointCoords[n - 1] * epsilon.getValue(p, l);
              }
            }
          }
        }
        value += phi.getValue(l, k);
        for (int m = 1; m <= dimension; m++) {
          for (int i = 1; i <= dimension; i++) {
            for (int n = 1; n <= dimension; n++) {
              value += parameterHmkin1.getValue(m, k, i, n) * pointCoords[m - 1] * gamma.getValue(l, i, n);
            }
          } 
        }
        displacementGradient.setValue(l, k, value);
      }
    }
    
    IMatrix intVariables = displacementGradient.getTensor();
    intVariables.add(intVariables.transpose3());
    for (int i = 0; i < dimension; i++) {
      intVariables.setElement(i, i, intVariables.getElement(i, i) * 0.5);
    }
    
    return dgn.getRepresentation().getAnalysisModel().getActiveInternalVariablesVector(intVariables);
  }
  
  @Override
  public IMatrix internalVariableOperatorModifier(IMatrix b) {
    return this.getRepresentation().getAnalysisModel().modifyInternalVariablesOperator(b, null);
  }
  
  @Override
  public IVector mountDualInternalVariableVector(IVector v) throws Exception {
    this.macroMicroTransition(v);
    Representation repr = this.getRepresentation();
    AnalysisModel am = repr.getAnalysisModel();
    IVector stress = new IVector(v.getSize());
    stress.mul(this.mountCs(), v);
    stress = am.modifyDualInternalVariablesVector(stress, this.getGeometricProperties());
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.IVAR, v);
    this.getRepresentation().getConstitutiveVariables().put(Degeneration.DIVAR, stress);
    return stress;
  }
  
  /**
   * Updates micro internal and dual internal variables.
   * 
   * @param v The (macro) internal variables of this (macro)degeneration.
   */
  private void macroMicroTransition(IVector v) {
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      Representation repr = dgn.getRepresentation();
      AnalysisModel am = repr.getAnalysisModel();     
      IVector intvar = this.getMicroInternalVariables(dgn, v);
      IVector dualIntvar = null;
      try {
        dualIntvar = repr.getCm().mountDualInternalVariableVector(intvar, am, dgn.getMaterial(), repr.getConstitutiveVariables(), repr.getPreviousVariables());
      } catch (Exception e) {
        e.printStackTrace();
      }
      dualIntvar = am.modifyDualInternalVariablesVector(dualIntvar, this.getGeometricProperties());
      repr.getConstitutiveVariables().put(Degeneration.IVAR, intvar);
      repr.getConstitutiveVariables().put(Degeneration.DIVAR, dualIntvar);
    }
    this.microMacroTransition();
  }
  
  /**
   * Updates macro damage, if applicable.
   */
  private void microMacroTransition() {
    if (this.getRepresentation().getConstitutiveVariables().containsKey(Degeneration.DAMAGE_VALUES)) {
      IVector dam = (IVector) this.getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES);
      dam.zero();
      ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dgn = dgs.next();
        dam.add((IVector) dgn.getRepresentation().getConstitutiveVariables().get(Degeneration.DAMAGE_VALUES));
      }
      dam.scale(1.0 / this.getInternalDegenerations().size());
    }
    if (this.getRepresentation().getConstitutiveVariables().containsKey(Degeneration.CONSTITUTIVE_VARIABLES)) {
      IVector consVar = (IVector) this.getRepresentation().getConstitutiveVariables().get(Degeneration.CONSTITUTIVE_VARIABLES);
      consVar.zero();
      ListIterator<Degeneration> dgs = this.getInternalDegenerations().listIterator();
      while (dgs.hasNext()) {
        Degeneration dgn = dgs.next();
        consVar.add((IVector) dgn.getRepresentation().getConstitutiveVariables().get(Degeneration.CONSTITUTIVE_VARIABLES));
      }
      consVar.scale(1.0 / this.getInternalDegenerations().size());
    }
  }
  
  @Override
  public void update() {
    ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
    while (dgs.hasNext()) {
      Degeneration dgn = dgs.next();
      Representation repr = dgn.getRepresentation();
      repr.update();
    }
  }
  
  /**
   * Return the IVector containing the (micro)cartesian coordinates of a point.
   * 
   * @param point The natural coordinates of the point.
   * 
   * @return The IVector containing the (micro)cartesian coordinates of a point.
   */
  public abstract double[] getCartesianPointCoords(double[] point);
  
  /**
   * Return the IVector containing the (micro)cartesian coordinates of a point.
   * 
   * @param point The natural coordinates of the point.
   * @param subcontour The identifier of a given subcontour of this microcontinuum that contains this point.
   * 
   * @return The IVector containing the (micro)cartesian coordinates of a point.
   */
  public abstract double[] getCartesianPointCoords(double[] point, int subcontour);
  
  /**
   * Returns the jacobian transformation between domain's cartesian and natural system.
   * 
   * @param point The natural coordinates of the point.
   *
   * @return The jacobian transformation between domain's cartesian and natural system.
   */
  public abstract double getDomainJacobianTransformation(double[] point);
  
  /**
   * Returns the jacobian transformation between a given subcontour's cartesian and natural system.
   * 
   * @param point The natural coordinates of the point.
   * @param subcontour The identifier of a given subcontour of this microcontinuum.
   *
   * @return The jacobian transformation between a given subcontour's cartesian and natural system.
   */
  public abstract double getContourJacobianTransformation(double[] point, int subcontour);
  
  /**
   * Return the microcontinuum integration coefficient.
   * Note: For line microcontinuum, returns the area of transversal section, (1 or 1/2) for plane and (1 or 1/6) for solid.
   * 
   * @return microcontinuum integration coefficient.
   */
  public abstract double getMicrocontinuumCoefficient();
  
  /**
   * Returns the normal vector to the point in a given subcontour.
   * 
   * @param point The natural coordinates of the point.
   * @param subcontour The identifier of a given subcontour of this microcontinuum.
   *
   * @return The normal vector to the point in a given subcontour.
   */
  public abstract IVector getNormalVector(double[] point, int subcontour);
  
  /**
   * Returns the geometric domain of this microcontinuum.
   *
   * @return The geometric domain of this microcontinuum.
   */
  public abstract double getGeometricDomain();
  
  /**
   * Return the number of subcontours of this microcontinumm (surfaces, edges or points for, respectively, solid, plane or line).
   * 
   * @return The number of subcontours of this microcontinumm.
   */
  public abstract int getNumberOfSubcontours();
  
  /**
   * Return the second-order geometric moment tensor.
   * 
   * @return The second-order geometric moment tensor.
   */
  public abstract Tensor getSecondOrderGeometricMoment();
  
  /**
   * Return the fourth-order geometric moment tensor.
   * 
   * @return The fourth-order geometric moment tensor.
   */
  public abstract Tensor getFourthOrderGeometricMoment();
  
  /**
   * Return the geometric parameter J.
   * 
   * @return The geometric parameter J.
   */
  public abstract Tensor getGeometricParameterJ();
  
  /**
   * Return the inverse of geometric parameter J.
   * 
   * @return The inverse of geometric parameter J.
   */
  public abstract Tensor getInverseGeometricParameterJ(); 
  
  /**
   * Return the geometric parameter K.
   * 
   * @return The geometric parameter K.
   */
  public abstract Tensor getGeometricParameterK();
  
  /**
   * Return the geometric parameter H.
   * 
   * @return The geometric parameter H.
   */
  public abstract Tensor getGeometricParamenterH();
  
  /**
   * Return the inverse of geometric parameter H.
   * 
   * @return The inverse of geometric parameter H.
   */
  public abstract Tensor getInverseGeometricParamenterH();
  
  /**
   * Return the internal (micro)degeneration list of this microcontinuum.
   * 
   * @return internalDegenerations The internal (micro)degeneration list of this microcontinuum.
   */
  public ArrayList<Degeneration> getInternalDegenerations() {
    return internalDegenerations;
  }
  
  /**
   * Return the contour (micro)degeneration list of this microcontinuum.
   * 
   * @return contourDegenerations The contour (micro)degeneration list of this microcontinuum.
   */
  public ArrayList<Degeneration> getContourDegenerations() {
    return contourDegenerations;
  }
  
  /**
   * Return the (micro)degeneration list of this microcontinuum.
   * 
   * @return degenerations The (micro)degeneration list of this microcontinuum.
   */
  public ArrayList<Degeneration> getDegenerations() {
    ArrayList<Degeneration> degenerations = new ArrayList<Degeneration>();
    degenerations.addAll(this.getInternalDegenerations());
    degenerations.addAll(this.getContourDegenerations());
    return degenerations;
  }
  
  /**
   * Returns a list with description of all instanciable microcontinuum.
   * 
   * @return A list with description of all instanciable microcontinuum.
   */
  public static ArrayList<String> getAvailableGeometries() {
    ArrayList<String> instanciables = new ArrayList<String>();
    instanciables.add(SquareMicrocontinuum.DESCRIPTION);
    return instanciables;
  }
  
  /**
   * Creates a instance of microcontinuum according with its description.
   * 
   * @param description The string description of microcontinuum to be created.
   * @param dgnMacro The original degeneration.
   * 
   * @return A instance of microcontinuum according with its description
   */
  public static Microcontinuum createInstance(String description, Degeneration dgnMacro) {
    Microcontinuum microcontinuum = null;
    if (SquareMicrocontinuum.DESCRIPTION.equals(description)) {
      microcontinuum = new SquareMicrocontinuum(dgnMacro, 2, 3);
    }
    if (CubicMicrocontinuum.DESCRIPTION.equals(description)) {
      microcontinuum = new CubicMicrocontinuum(dgnMacro, 2, 3);
    }
    return microcontinuum;
  }

}
