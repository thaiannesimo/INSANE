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
public class AmorConstitutiveModelPhaseFieldFilter extends IsotropicConstitutiveModelPhaseFieldFilter implements Serializable {
// this class must be abstract?
  private static final long serialVersionUID = 1L;
  
public static final String PSI0_POSITIVE = "PSI0_POSITIVE";
  
  public static final String STRAIN_TRACE = "STRAIN_TRACE";

  /** Constructs this Constitutive Model. */
  public AmorConstitutiveModelPhaseFieldFilter() {
  }

  /**
   * init.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   * @param am The analysis model.
   * @param mat The material model.
   */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    previous.put(AmorConstitutiveModelPhaseFieldFilter.STRAINS, new IVector(3));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PHI, 0.0);
    previous.put(AmorConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, 1.0);
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PHI_X, 0.0);
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PHI_Y, 0.0);
    previous.put(AmorConstitutiveModelPhaseFieldFilter.Y, 0.0);
    previous.put(AmorConstitutiveModelPhaseFieldFilter.Y_MAX, 0.0);
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PSI_0, 0.0);
    
    cv.put(AmorConstitutiveModelPhaseFieldFilter.STRAINS, new IVector(3));
    cv.put(AmorConstitutiveModelPhaseFieldFilter.PHI, 0.0);
    cv.put(AmorConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, 1.0);
    cv.put(AmorConstitutiveModelPhaseFieldFilter.PHI_X, 0.0);
    cv.put(AmorConstitutiveModelPhaseFieldFilter.PHI_Y, 0.0);
    cv.put(AmorConstitutiveModelPhaseFieldFilter.Y, 0.0);
    cv.put(AmorConstitutiveModelPhaseFieldFilter.Y_MAX, 0.0);
    cv.put(AmorConstitutiveModelPhaseFieldFilter.PSI_0, 0.0);
  }

  /**
   * update.
   * @param previous The previous constitutives variables.
   * @param cv The constitutives variables.
   */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(AmorConstitutiveModelPhaseFieldFilter.STRAINS, cv.get(AmorConstitutiveModelPhaseFieldFilter.STRAINS));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.Y_MAX, cv.get(AmorConstitutiveModelPhaseFieldFilter.Y_MAX));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PHI, cv.get(AmorConstitutiveModelPhaseFieldFilter.PHI));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY, cv.get(AmorConstitutiveModelPhaseFieldFilter.COUPLED_INTEGRITY));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PHI_X, cv.get(AmorConstitutiveModelPhaseFieldFilter.PHI_X));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PHI_Y, cv.get(AmorConstitutiveModelPhaseFieldFilter.PHI_Y));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.PSI_0, cv.get(AmorConstitutiveModelPhaseFieldFilter.PSI_0));
    previous.put(AmorConstitutiveModelPhaseFieldFilter.Y, cv.get(AmorConstitutiveModelPhaseFieldFilter.Y));
  }
  
  //It is necessary to change the historical variable?
  public void historicalPfVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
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
    cv.put(AmorConstitutiveModelPhaseFieldFilter.PSI_0, psi0);
    //Computing historical variable
    double ycur = psi0;
    double ymax = (Double)previous.get(AmorConstitutiveModelPhaseFieldFilter.Y_MAX);
    if (ycur > ymax) {
      cv.put(AmorConstitutiveModelPhaseFieldFilter.Y_MAX, ycur);
      ymax = ycur;
    } else {
      cv.put(AmorConstitutiveModelPhaseFieldFilter.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(AmorConstitutiveModelPhaseFieldFilter.Y, ymax);
  }



}