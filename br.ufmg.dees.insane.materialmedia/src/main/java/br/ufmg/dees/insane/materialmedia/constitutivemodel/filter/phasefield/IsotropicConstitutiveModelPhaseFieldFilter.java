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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.phasefield;

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * This class represents a unified constitutive model phase field filter.
 * @author Livia Ramos
 * @since 13/09/2020
 */
public class IsotropicConstitutiveModelPhaseFieldFilter extends PhaseFieldConstitutiveModelFilter implements Serializable {
// this class must be abstract?
  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public IsotropicConstitutiveModelPhaseFieldFilter() {
  }

  /**
   * init.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   * @param am The analysis model.
   * @param mat The material model.
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.STRAINS, new IVector(3));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI, 0.0);
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, 1.0);
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_X, 0.0);
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_Y, 0.0);
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.Y, 0.0);
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX, 0.0);
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PSI_0, 0.0);
    
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.STRAINS, new IVector(3));
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI, 0.0);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, 1.0);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_X, 0.0);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_Y, 0.0);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.Y, 0.0);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX, 0.0);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PSI_0, 0.0);
  }

  /**
   * update.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.STRAINS, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.STRAINS));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.PHI));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_X, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.PHI_X));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_Y, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.PHI_Y));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.PSI_0, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.PSI_0));
    previous.put(IsotropicConstitutiveModelPhaseFieldFilter.Y, cv.get(IsotropicConstitutiveModelPhaseFieldFilter.Y));
  }
  
  /**
   * The phase-field constitutive tangent matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Tangent phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix c = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(IsotropicConstitutiveModelPhaseFieldFilter.PHI);
    double ymax = (Double) cv.get(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    c.setElement(0, 0, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    return c;
  }
  
  /**
   * The phase-field constitutive secant matrix for staggered solver, used in phase-field.
   * @param am AnalysisModel.
   * @param mat PhaseFieldGeneralMaterial.
   * @param cv A hashmap with constitutive model values.
   * @return Secant phase-field constitutive matrix.
   * @throws Exception
   */
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix c = new IMatrix(3,3);
    double phi = (Double) cv.get(IsotropicConstitutiveModelPhaseFieldFilter.PHI);
    double ymax = (Double) cv.get(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX); 
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    c.setElement(0, 0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc / c0);
    c.setElement(2, 2, 2 * l0 * gc / c0);
    
    return c;
  }
  
  /**
   * Updates the dual internal variables for phase-field.
   * 
   * @param e A vector representing the material point internal variable.
   * @param am The analysis model of the constitutiveModel owner.
   * @param mat The material of the constitutiveModel owner.
   * @param cv A HashMap with constitutive variables of the constitutiveModel
   *          owner.
   * @param previous A HashMap with constitutive variables that must be stored.
   * @throws Exception
   */
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI, phi);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_X, phix);
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PHI_Y, phiy);
  }
  
  
  //It is necessary to change the historical variable?
  @Override
  public void historicalPfVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception{
    //Calculating psi0 = ycur
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(am.getActiveInternalVariablesTensor(e));
    IMatrix values = r3.getD();
    double tr = values.getElement(0, 0) + values.getElement(1, 1) + values.getElement(2, 2);
    double psi0 = 0.5 * lambda * tr * tr;
    double ei2 = values.getElement(0, 0) * values.getElement(0, 0) + values.getElement(1, 1) * values.getElement(1, 1) + values.getElement(2, 2) * values.getElement(2, 2);
    double mi = (Double) mat.getShearModulus();
    psi0 = psi0 + mi * ei2;
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.PSI_0, psi0);
    //Computing historical variable
    double ycur = psi0;
    double ymax = (Double)previous.get(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX);
    if (ycur > ymax) {
      cv.put(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX, ycur);
      ymax = ycur;
    } else {
      cv.put(IsotropicConstitutiveModelPhaseFieldFilter.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(IsotropicConstitutiveModelPhaseFieldFilter.Y, ymax);
  }



}