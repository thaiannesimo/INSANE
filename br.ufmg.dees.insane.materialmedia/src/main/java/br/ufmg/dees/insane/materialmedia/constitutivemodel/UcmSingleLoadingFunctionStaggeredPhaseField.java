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

package br.ufmg.dees.insane.materialmedia.constitutivemodel;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.PlasticEnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model with a single loading function and phase-field using the staggered solver.
 * @author Livia Ramos
 * @since 07/26/2020
 * @version 07/26/2020
 */
public class UcmSingleLoadingFunctionStaggeredPhaseField extends UcmSingleLoadingFunction implements Serializable, PhaseFieldConstitutiveModel {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmSingleLoadingFunctionStaggeredPhaseField() {
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = super.mountCt(am, mat, cv);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); //must be more general
    c.scale(g.getFunctionValue(phi));   
    return c;
  }

  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = this.mountCt(am, mat, cv);
    return c;
  }
  
  @Override
  public IMatrix mountPfCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    EnergeticDegradationFunction gp = ((PlasticEnergeticDegradationFunction) mat).getGp();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); 
    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX); //elastic portion
    double yPlasticMax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX); // plastic portion
    //double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y); //total portion
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double bethaE = mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_E); 
    double bethaP =  mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_P);
    //c.setElement(0, 0, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0)); //elastic portion
    c.setElement(0, 0, bethaE * g.getSecondDerivative(phi) * ymax + bethaP * gp.getSecondDerivative(phi) * yPlasticMax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc /alpha.getC0());
    c.setElement(2, 2, 2 * l0 * gc /alpha.getC0());
    return c;
  }

  @Override
  public IMatrix mountPfCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix c = new IMatrix(3,3);
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI);
    //double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX); 
    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y);
    double yPlasticMax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX); // plastic portion
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    EnergeticDegradationFunction gp = ((PlasticEnergeticDegradationFunction) mat).getGp();
    double bethaE = mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_E); 
    double bethaP =  mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_P);
    //c.setElement(0, 0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(0, 0, bethaE * g.getFirstDerivative(phi) * ymax + bethaP * gp.getFirstDerivative(phi) * yPlasticMax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    c.setElement(1, 1, 2 * l0 * gc / c0);
    c.setElement(2, 2, 2 * l0 * gc / c0);
    
    return c;
  }

  @Override 
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector stress = super.mountDualInternalVariableVector(e, am, mat, cv, previous);
    this.historicalVariable(e, am, mat, cv, previous);
    return stress;
  }
  
  /*public void historicalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    //Calculating psi0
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
    cv.put(ElastoPlasticConstitutiveModelFilter.PSI_0, psi0);
    
    //Computing historical variable
    double ycur = psi0;
    double ymax = (Double)previous.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    if (ycur > ymax) {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, ycur);
    } else {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(ElastoPlasticConstitutiveModelFilter.Y, ymax);
  }*/
  
  public void historicalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    //Calculating psi0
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
    cv.put(ElastoPlasticConstitutiveModelFilter.PSI_0, psi0);
    
    //Computing historical variable (elastic portion)
    double ycur = psi0;
    double yElasticMax = (Double)previous.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    if (ycur > yElasticMax) {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, ycur);
    } else {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, yElasticMax);
    }
    yElasticMax = (Double)cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    
    //Computing historical variable (plastic portion)
    double yPlasticCur = ((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getEffectivePlasticWork(cv, mat); //must be more general
    double yPlasticMax = (Double)previous.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX);
    if (yPlasticCur > yPlasticMax) {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX, yPlasticCur);
    } else {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX, yPlasticMax);
    }
    
    yElasticMax = (Double)cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    yPlasticMax = (Double)cv.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX);
    
    double bethaE = mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_E); 
    double bethaP =  mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_P);
       
    double historicalVariable = bethaE *  yElasticMax + bethaP * yPlasticMax;
    
    //For a historical based solver - Computing historical variable (total portion)
    cv.put(ElastoPlasticConstitutiveModelFilter.Y, historicalVariable);
  }

  @Override
  public void updatePfDualInternalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(ElastoPlasticConstitutiveModelFilter.PHI_X, phix);
    cv.put(ElastoPlasticConstitutiveModelFilter.PHI_Y, phiy);
    cv.put(ElastoPlasticConstitutiveModelFilter.PHI, phi); // must be more general
    double gPhi = ((PhaseFieldGeneralMaterial)mat).getG().getFunctionValue(phi);
    if (gPhi > 1.0) {
      gPhi = 1.0;
    } 
    cv.put(ElastoPlasticConstitutiveModelFilter.G_PHI, gPhi); 
    double gPphi = ((PlasticEnergeticDegradationFunction)mat).getGp().getFunctionValue(phi);
    if (gPphi > 1.0) {
      gPphi = 1.0;
    } 
    cv.put(ElastoPlasticConstitutiveModelFilter.G_P_PHI, gPphi);    
  }

}