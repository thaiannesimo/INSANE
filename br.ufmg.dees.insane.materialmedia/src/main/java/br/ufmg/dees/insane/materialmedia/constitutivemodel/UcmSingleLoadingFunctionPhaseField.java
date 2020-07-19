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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesPhaseField;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldMaterial;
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
  //como essa classe recebe um filtro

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
    //SlfepCmVonMisesPhaseField filter = (SlfepCmVonMisesPhaseField) this.getFilter();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(SlfepCmVonMisesPhaseField.PHI);//PRECISA ALTERAR PARA UMA CHAMADA GENERICA
    c.scale(g.getFunctionValue(phi));
        
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);//pensar em como chamar (incluir n
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    double c0 = alpha.getC0();
    c.setElement(4, 4, 2 * l0 * gc / c0);
    c.setElement(5, 5, 2 * l0 * gc / c0);
    
    IVector auxStrains = new IVector(3);
    auxStrains.setElement(0, ((IVector) cv.get(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR)).getElement(0)); //existe diferenca entre TOTAL_STRAIN_VECTOR E STRAINS (RELAÇAO COM O SOLVER ALTERNADO?)
    auxStrains.setElement(1, ((IVector) cv.get(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR)).getElement(1));
    auxStrains.setElement(2, ((IVector) cv.get(SlfepCmVonMisesPhaseField.TOTAL_STRAIN_VECTOR)).getElement(2));
    IVector dYde = aux.mul(auxStrains);

    double ymax = (Double) cv.get(SlfepCmVonMisesPhaseField.Y_MAX);
    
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
  }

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
  
  //livia test 18/07/2020
  @Override //pensar sobre //se eu implento assim nao preciso do mountCs --->pensar
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
    double phi = e.getElement(0);
    double phix = e.getElement(1);
    double phiy = e.getElement(2);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI, phi);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_X, phix);
    cv.put(PhaseFieldStaggeredConstitutiveModel.PHI_Y, phiy);
    double ymax = (Double) cv.get(MonPFIsotropicConstModel.Y_MAX);
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    IVector stressStandard = null;
    IVector stress = new IVector(6);
    stress.setElement(0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    stress.setElement(1, 2 * gc * l0 * phix / alpha.getC0());
    stress.setElement(2, 2 * gc * l0 * phiy / alpha.getC0());
    if (cv.containsKey(UnifiedConstitutiveModelFilter.STRESS_TENSOR)) {
      Tensor s = (Tensor) cv.get(UnifiedConstitutiveModelFilter.STRESS_TENSOR);
      stressStandard = am.getActiveDualInternalVariablesVector(s.getTensor());
      stress.setElement(3, stressStandard.getElement(0));
      stress.setElement(4, stressStandard.getElement(1));
      stress.setElement(5, stressStandard.getElement(2));
    } else {
      IMatrix secantTensor = this.mountCs(am, mat, cv);//essa parte acho que nao funcionaria assim
      stress = secantTensor.mul(e);
    }
    return stress;
  }
  
  //metodo original  
  public IVector mountDualInternalVariableVector1(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.getFilter().updateConstitutivesVariables(e, am, mat, cv, previous);
    IVector stress = null;
    if (cv.containsKey(UnifiedConstitutiveModelFilter.STRESS_TENSOR)) {
      Tensor s = (Tensor) cv.get(UnifiedConstitutiveModelFilter.STRESS_TENSOR);
      stress = am.getActiveDualInternalVariablesVector(s.getTensor());
    } else {
      IMatrix secantTensor = this.mountCs(am, mat, cv);
      stress = secantTensor.mul(e);
    }
    return stress;
  }
  
  @Override
  public IMatrix mountCs(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    IMatrix aux = super.mountCs(am, mat, cv); //here is the global standard secant matrix
    double phi = (Double) cv.get(SlfepCmVonMisesPhaseField.PHI); 
    //IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());
    IMatrix dSG = new IMatrix(6,6);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dSG.setElement(i, j, aux.getElement(i, j));
      }
    }
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    dSG.scale(g.getFunctionValue(phi));
    double ymax = (Double) cv.get(SlfepCmVonMisesPhaseField.Y_MAX);
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    dSG.setElement(3, 3, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    dSG.setElement(4, 4, 2 * l0 * gc / c0);
    dSG.setElement(5, 5, 2 * l0 * gc / c0);
    return dSG;

  }
  
  public IMatrix mountCsPhaseField(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    //IMatrix aux = super.mountCs(am, mat, cv); //here is the global standard secant matrix
    double phi = (Double) cv.get(SlfepCmVonMisesPhaseField.PHI); 
    //IMatrix aux = am.getDualInternalVariablesOperator(mat.getPs());
    /*IMatrix dSG = new IMatrix(6,6);
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        dSG.setElement(i, j, aux.getElement(i, j));
      }
    }*/
    IMatrix dSG = new IMatrix(3,3);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    //dSG.scale(g.getFunctionValue(phi));
    double ymax = (Double) cv.get(SlfepCmVonMisesPhaseField.Y_MAX);
    double c0 = ((PhaseFieldGeneralMaterial) mat).getAlpha().getC0();
    double l0 = mat.getMaterialValues(PhaseFieldGeneralMaterial.LENGTH_SCALE);
    double gc = mat.getMaterialValues(PhaseFieldGeneralMaterial.FRACTURE_ENERGY);
    GeometricCrackFunction alpha = ((PhaseFieldGeneralMaterial) mat).getAlpha();
    dSG.setElement(0, 0, g.getFirstDerivative(phi) * ymax + alpha.getFirstDerivative(phi) * gc / (alpha.getC0() * l0));
    dSG.setElement(1, 1, 2 * l0 * gc / c0);
    dSG.setElement(2, 2, 2 * l0 * gc / c0);
    return dSG;

  }
}