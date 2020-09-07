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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.SlfepCmVonMisesPhaseField;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.GeometricCrackFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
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
}