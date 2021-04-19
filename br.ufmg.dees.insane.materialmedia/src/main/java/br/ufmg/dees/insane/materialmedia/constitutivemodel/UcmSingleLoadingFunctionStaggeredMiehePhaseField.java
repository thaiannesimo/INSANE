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
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesStaggeredMiehePhaseField;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.PlasticEnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a unified constitutive model with a single loading function and phase-field anisotropic model by Miehe using the staggered solver.
 * @author Livia Ramos
 * @since 08/22/2020
 * @version 08/22/2020
 */
public class UcmSingleLoadingFunctionStaggeredMiehePhaseField extends UcmSingleLoadingFunction implements Serializable, PhaseFieldConstitutiveModel {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmSingleLoadingFunctionStaggeredMiehePhaseField() {
  }

  public Tensor mountTensorCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    Tensor pPos = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.P_POSITIVE);
    Tensor pNeg = (Tensor) cv.get(ElastoPlasticConstitutiveModelFilter.P_NEGATIVE);
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI);
    double tr = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.TR_STRAINS);
    Tensor c = new Tensor(4);
    c = this.identityProductKronecker();
    SlfepCmVonMisesStaggeredMiehePhaseField filterMiehe =  (SlfepCmVonMisesStaggeredMiehePhaseField) this.getFilter();
    c.scale(lambda * filterMiehe.heaviside(tr));
    c.add(pPos.scale2(2 * mi));
    c.scale(g.getFunctionValue(phi));
    c.add(pNeg.scale2(2 * mi));
    c.add(this.identityProductKronecker().scale2(lambda * filterMiehe.heaviside(-1 * tr)));    
    return c;
  }
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor c = this.mountTensorCt(am, mat, cv);
    IMatrix resp = ((PhaseFieldStaggeredAnalysisModel) am).reduceToVoigtMatrix(c);
    return resp;
  }

  public void calculatingStrains(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception{
    Tensor c = this.mountTensorCt(am, mat, cv);
    cv.put(ElastoPlasticConstitutiveModelFilter.TANGENT_CONSTITUTIVE_TENSOR, c);
    IMatrix completeStrainMatrix = ((PhaseFieldStaggeredAnalysisModel) am).getInternalVariablesTensor(e, c);
    cv.put(ElastoPlasticConstitutiveModelFilter.STRAIN_MATRIX, completeStrainMatrix);
    Tensor completeStrainTensor = new Tensor(2);
    completeStrainTensor.setTensor(completeStrainMatrix);
    cv.put(ElastoPlasticConstitutiveModelFilter.STRAIN_TENSOR, completeStrainTensor);
    double trace = completeStrainTensor.trace();
    cv.put(ElastoPlasticConstitutiveModelFilter.TR_STRAINS, trace);
    double activeTrace = e.getElement(0) + e.getElement(1); //the third element is an inactive variable
    cv.put(ElastoPlasticConstitutiveModelFilter.ACTIVE_TR_STRAINS, activeTrace);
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

  //I have the return algorithm but now the elastic stress is calculated in another way --> see filter
  @Override 
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception { 
    this.calculatingStrains(e, am, mat, cv); //testing (is here a good place to call this method?)
    IVector stress = super.mountDualInternalVariableVector(e, am, mat, cv, previous);
    this.historicalVariable(e, am, mat, cv, previous);
    return stress;
  }
  
  public void historicalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    
    //Updating effective crack driving force
    
    //Computing historical variable (elastic portion)
    double psi0Pos = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PSI0_POSITIVE); 
    double ycur = psi0Pos;
    double yElasticMax = (Double) previous.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    if (ycur > yElasticMax) {
      yElasticMax = ycur;
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, yElasticMax);
    } else {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, yElasticMax);
    }
    yElasticMax = (Double)cv.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    
    //Computing historical variable (plastic portion)
    double yPlasticCur = ((ElastoPlasticConstitutiveModelFilter) this.getFilter()).getEffectivePlasticWork(cv, mat); //must be more general
    double yPlasticMax = (Double) previous.get(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX);
    if (yPlasticCur > yPlasticMax) {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX, yPlasticCur);
    } else {
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_PLASTIC_MAX, yPlasticMax);
    }
    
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
    cv.put(ElastoPlasticConstitutiveModelFilter.PHI, phi); 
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
   
  private Tensor identityProductKronecker() {
    IMatrix k = new IMatrix(3,3);
    k.setIdentity();
    Tensor i = new Tensor(2);
    i.setTensor(k);
    Tensor tensor = new Tensor(4);
    tensor = i.ijveckl(i);
    return tensor;
  }
  
}