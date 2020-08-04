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
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.PlasticEnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model with a single loading function and phase-field.
 * @author Livia Ramos
 * @since 07/02/2020
 * @version 07/02/2020
 */
public class UcmSingleLoadingFunctionPhaseField extends UcmSingleLoadingFunction implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmSingleLoadingFunctionPhaseField() {
  }

  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix aux = super.mountCt(am, mat, cv);
    IMatrix c = new IMatrix(6, 6);
    for (int i = 0; i < aux.getNumRow(); i++) {
      for (int j = 0; j < aux.getNumCol(); j++) {
        c.setElement(i, j, aux.getElement(i, j));
      }
    }
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    EnergeticDegradationFunction gp = ((PlasticEnergeticDegradationFunction) mat).getGp();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); // must be more general
    c.scale(g.getFunctionValue(phi));
        
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double c0 = alpha.getC0();
    c.setElement(4, 4, 2 * l0 * gc / c0);
    c.setElement(5, 5, 2 * l0 * gc / c0);
    
    IVector auxStrains = new IVector(3);
    auxStrains.setElement(0, ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)).getElement(0)); //existe diferenca entre TOTAL_STRAIN_VECTOR E STRAINS (RELAÇAO COM O SOLVER ALTERNADO?)
    auxStrains.setElement(1, ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)).getElement(1));
    auxStrains.setElement(2, ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)).getElement(2));
    IVector dYde = aux.mul(auxStrains);

    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    double yPlasticMax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX); // plastic portion
    
    double bethaE = mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_E); 
    double bethaP =  mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_P);
    
    c.setElement(3, 3, bethaE * g.getSecondDerivative(phi) * ymax + bethaP * gp.getSecondDerivative(phi) * yPlasticMax + alpha.getSecondDerivative(phi) * gc / (alpha.getC0() * l0));
    
    dYde.scale(g.getFirstDerivative(phi));

    c.setElement(3, 0, dYde.getElement(0));
    c.setElement(3, 1, dYde.getElement(1));
    c.setElement(3, 2, dYde.getElement(2));
    
    //dsdphi in therms below (symetric)
    c.setElement(0, 3, dYde.getElement(0));
    c.setElement(1, 3, dYde.getElement(1));
    c.setElement(2, 3, dYde.getElement(2));
    
    return c;
  }
  
  /*public IMatrix mountCtOriginal(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix aux = super.mountCt(am, mat, cv);
    IMatrix c = new IMatrix(6, 6);
    for (int i = 0; i < aux.getNumRow(); i++) {
      for (int j = 0; j < aux.getNumCol(); j++) {
        c.setElement(i, j, aux.getElement(i, j));
      }
    }
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); // must be more general
    c.scale(g.getFunctionValue(phi));
        
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double c0 = alpha.getC0();
    c.setElement(4, 4, 2 * l0 * gc / c0);
    c.setElement(5, 5, 2 * l0 * gc / c0);
    
    IVector auxStrains = new IVector(3);
    auxStrains.setElement(0, ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)).getElement(0)); //existe diferenca entre TOTAL_STRAIN_VECTOR E STRAINS (RELAÇAO COM O SOLVER ALTERNADO?)
    auxStrains.setElement(1, ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)).getElement(1));
    auxStrains.setElement(2, ((IVector) cv.get(ElastoPlasticConstitutiveModelFilter.TOTAL_STRAIN_VECTOR)).getElement(2));
    IVector dYde = aux.mul(auxStrains);

    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    
    c.setElement(3, 3, g.getSecondDerivative(phi) * ymax + alpha.getSecondDerivative(phi) * gc / (c0 * l0)); 
    
    dYde.scale(g.getFirstDerivative(phi));

    c.setElement(3, 0, dYde.getElement(0));
    c.setElement(3, 1, dYde.getElement(1));
    c.setElement(3, 2, dYde.getElement(2));
    
    //dsdphi in therms below (symetric)
    c.setElement(0, 3, dYde.getElement(0));
    c.setElement(1, 3, dYde.getElement(1));
    c.setElement(2, 3, dYde.getElement(2));
    
    return c;
  }*/

  @Override
  public IMatrix mountCt(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public Tensor mountCtTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) throws Exception {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }
  
  @Override
  public Tensor mountCtTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    throw new UnsupportedOperationException("This is not a valid operation!");
  }

  @Override
  public void check(AnalysisModel am) throws AnalysisModelNotValid {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }
  
  @Override 
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
    this.historicalVariable(e, am, mat, cv, previous);
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    double bethaE = mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_E); 
    double bethaP =  mat.getMaterialValues(PhaseFieldGeneralMaterial.BETHA_P);
    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    double yPlasticMax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    EnergeticDegradationFunction gp = ((PlasticEnergeticDegradationFunction) mat).getGp();
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    IVector stressStandard = null;
    IVector stress = new IVector(6);
    stress.setElement(3, bethaE * g.getFirstDerivative(phi) * ymax + bethaP * gp.getFirstDerivative(phi) * yPlasticMax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    stress.setElement(4, 2 * gc * l0 * phix / alpha.getC0());
    stress.setElement(5, 2 * gc * l0 * phiy / alpha.getC0());
    if (cv.containsKey(UnifiedConstitutiveModelFilter.STRESS_TENSOR)) {
      Tensor s = (Tensor) cv.get(UnifiedConstitutiveModelFilter.STRESS_TENSOR);
      stressStandard = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else {
      IMatrix secantTensor = this.mountCs(am, mat, cv);
      IVector aux = new IVector(3);
      aux.setElement(0, e.getElement(0)); //this could be doing using the size of standard internal variables
      aux.setElement(1, e.getElement(1));
      aux.setElement(2, e.getElement(2));
      stressStandard = secantTensor.mul(aux); 
    }
    stress.setElement(0, stressStandard.getElement(0));
    stress.setElement(1, stressStandard.getElement(1));
    stress.setElement(2, stressStandard.getElement(2));
    return stress;
  }
  
  /*public IVector mountDualInternalVariableVectorOriginal(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
    this.historicalVariable(e, am, mat, cv, previous);
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    IVector stressStandard = null;
    IVector stress = new IVector(6);
    stress.setElement(3, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    stress.setElement(4, 2 * gc * l0 * phix / alpha.getC0());
    stress.setElement(5, 2 * gc * l0 * phiy / alpha.getC0());
    if (cv.containsKey(UnifiedConstitutiveModelFilter.STRESS_TENSOR)) {
      Tensor s = (Tensor) cv.get(UnifiedConstitutiveModelFilter.STRESS_TENSOR);
      stressStandard = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else {
      IMatrix secantTensor = this.mountCs(am, mat, cv);
      IVector aux = new IVector(3);
      aux.setElement(0, e.getElement(0)); //this could be doing using the size of standard internal variables
      aux.setElement(1, e.getElement(1));
      aux.setElement(2, e.getElement(2));
      stressStandard = secantTensor.mul(aux); 
    }
    stress.setElement(0, stressStandard.getElement(0));
    stress.setElement(1, stressStandard.getElement(1));
    stress.setElement(2, stressStandard.getElement(2));
    return stress;
  }*/
  
  /*public void historicalVariableOriginal(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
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
  }*/
  
  //new 08/02/2020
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
  
  //The secant equilibrium doesn't word - Is this method necessary?
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); 
    IMatrix aux = super.mountCs(am, mat, cv);
    IMatrix dSG = new IMatrix(6,6);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dSG.setElement(i, j, aux.getElement(i, j));
      }
    }
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    dSG.scale(g.getFunctionValue(phi));
    double ymax = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX); // how i can verify y_max?
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    dSG.setElement(3, 3, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    dSG.setElement(4, 4, 2 * l0 * gc / c0);
    dSG.setElement(5, 5, 2 * l0 * gc / c0);
    return dSG;
  }

}