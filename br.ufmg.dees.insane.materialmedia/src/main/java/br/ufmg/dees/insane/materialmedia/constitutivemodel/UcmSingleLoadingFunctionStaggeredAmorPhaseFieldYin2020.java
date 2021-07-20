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

import java.io.Serializable;
import java.util.HashMap;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.PhaseFieldStaggeredAnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.phasefieldlaws.EnergeticDegradationFunction;
import br.ufmg.dees.insane.materialmedia.material.phasefieldmaterial.PhaseFieldGeneralMaterial;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

/**
 * This class represents a unified constitutive model with a single loading function and phase-field using the staggered solver.
 * @author Livia Ramos
 * @since 17/09/2020
 * @version 17/09/2020
 */
public class UcmSingleLoadingFunctionStaggeredAmorPhaseFieldYin2020 extends UcmSingleLoadingFunctionStaggeredPhaseFieldYin2020 implements Serializable, PhaseFieldConstitutiveModel {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public UcmSingleLoadingFunctionStaggeredAmorPhaseFieldYin2020() {
  }
  
  @Override 
  public IVector mountDualInternalVariableVector(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.setCtTensor(am, mat, cv);
    IVector stress = super.mountDualInternalVariableVector(e, am, mat, cv, previous);
    this.historicalVariable(e, am, mat, cv, previous);
    return stress;
  }  
  
  @Override
  public IMatrix mountCt(AnalysisModel am, Material mat, HashMap<Object, Object> cv) throws Exception {
    Tensor c = this.mountCtTensor(am, mat, cv);
    IMatrix resp = ((PhaseFieldStaggeredAnalysisModel) am).reduceToVoigtMatrix(c);
    return resp;
  }
  
  @Override
  public Tensor mountCtTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double elasticity = (Double) mat.getMaterialValues(Material.ELASTICITY);
    double v = (Double) mat.getMaterialValues(Material.POISSON);
    double lambda = elasticity * v / ((1 + v) * (1 - 2 * v));
    double mi = (Double) mat.getShearModulus();
    double k = lambda + 2 * mi / 3;
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI);
    Tensor symmetric = new Tensor(4);
    symmetric = symmetric.symmetricIdentity();
    double tr = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.TR_STRAINS);
    Tensor c = new Tensor(4);
    c = this.identityProductKronecker();
    c.scale(-1/3);
    c.add(symmetric);
    c.scale(2 * mi);
    c.add(this.identityProductKronecker().scale2(k * this.heaviside(tr)));
    c.scale(g.getFunctionValue(phi));
    c.add(this.identityProductKronecker().scale2(k * this.heaviside(-1 * tr)));
        
    return c;
  }
  
  /**
   * The Heaviside function.
   * @param x Double.
   * @return 0, if x < 0; 0.5, if x = 0; 1.0, if x >0.
   */
  private double heaviside(double x) {
    if (x < 0) {
      return 0;
    } else if (x == 0) {
      return 0.5;
    } else {
      return 1.0;
    }
  }
  
  /**
   * Mounts the fourth-order tensor resulting from the Kronecker product between two identity matrices.
   * @return The fourth-order tensor.
   */
  private Tensor identityProductKronecker() {
    IMatrix k = new IMatrix(3,3);
    k.setIdentity();
    Tensor i = new Tensor(2);
    i.setTensor(k);
    Tensor tensor = new Tensor(4);
    tensor = i.ijveckl(i);
    return tensor;
  }

  
  public void setCtTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor tangentOperator = this.mountCtTensor(am, mat, cv);
    EnergeticDegradationFunction g = ((PhaseFieldGeneralMaterial) mat).getG();
    double phi = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PHI); 
    tangentOperator.scale(g.getFunctionValue(phi));   
    cv.put(ElastoPlasticConstitutiveModelFilter.TANGENT_CONSTITUTIVE_TENSOR, tangentOperator);
   // return tangentOperator;
  }
  
 //this method needs to be adapted for deviatoric-volumetric split
  public void historicalVariable(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {  
    
    double psi0Pos = (Double) cv.get(ElastoPlasticConstitutiveModelFilter.PSI0_POSITIVE);
      
    //Updating effective crack driving force
    double ycur = psi0Pos;
    double ymax = (Double) previous.get(ElastoPlasticConstitutiveModelFilter.Y_MAX);
    if (ycur > ymax) {
      ymax = ycur;
      cv.put(ElastoPlasticConstitutiveModelFilter.Y_MAX, ymax);
    }
    
    //For a historical based solver
    cv.put(ElastoPlasticConstitutiveModelFilter.Y, ymax);
  }

}