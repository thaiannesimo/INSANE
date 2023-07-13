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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.nonlocal;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfiCmVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.VolumetricMaterial;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * OBS:
 * THIS MODEL WORKS ONLY FOR SECANT EQUILIBRIUM
 * 
 * This class represents a constitutive model with multiples loading functions.
 * @author Samuel Silva Penna
 * @since 23/01/2011
 */
public class MlfiCmNonLocalVolumetricDamageModelFilter extends MlfiCmVolumetricDamageModelFilter implements NonLocalApproach, Serializable {

  private static final long serialVersionUID = 1L;
  
  @Override
  public Tensor getSecantTensor(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    double w = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.DAMAGE);
    Tensor secantTensor = this.getElasticTensor(am, mat, cv).scale(1.0-w);
    return secantTensor;
  }
  
  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strain = new Tensor(2);
    strain.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR, strain);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
    cv.put(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, tre);
    double trp = this.getPositiveTrace(strain);
    double trn = this.getNegativeTrace(strain);
    cv.put(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, trp);
    cv.put(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, trn);
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, am, mat, cv, previous);

    double trp = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
    double trn = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);

    double kpPrev = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.KAPPA_P);
    double knPrev = (Double) previous.get(MlfiCmVolumetricDamageModelFilter.KAPPA_N);

    if (trp >= 0) {
      double wp = ((VolumetricMaterial) mat).getVolumetricTensionDamage(trp);
      cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.IMMEDIATE_DAMAGE, wp);
    } else if (Math.abs(trn) > 0) {

    }

    if (Math.abs(trp) > Math.abs(kpPrev)) {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, trp);
    } else {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_P, kpPrev);
    }
    if (Math.abs(trn) > Math.abs(knPrev)) {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, trn);
    } else {
      cv.put(MlfiCmVolumetricDamageModelFilter.KAPPA_N, knPrev);
    }

    this.unLoadLaw(e, am, mat, cv, previous);

    if (trp >= 0) {
      cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE, cv.get(MlfiCmVolumetricDamageModelFilter.W_P));
    } else if (Math.abs(trn) > 0) {
      cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE, cv.get(MlfiCmVolumetricDamageModelFilter.W_N));
    }

    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, cv.get(MlfiCmVolumetricDamageModelFilter.W_P));
  }
  
  protected void updateConstitutiveVariables(HashMap<Object, Object> cv) {
    double[] dv = new double[1];
    dv[0] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.DAMAGE);
    IVector dam = new IVector(dv);
    cv.put(Degeneration.DAMAGE_VALUES, dam);

    double[] consVar = new double[3];
    consVar[0] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_P);
    consVar[1] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.W_N);
    consVar[2] = (Double) cv.get(MlfiCmVolumetricDamageModelFilter.IMMEDIATE_DAMAGE);
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }
  
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getDamageVariablesLabels() {
    String[] labels = new String[1];
    labels[0] = MlfiCmVolumetricDamageModelFilter.DAMAGE;
    return labels;
  }
  
  /**
   * Returns the constitutive variables labels.
   * @return Returns the constitutive variables labels.
   */
  public String[] getConstitutiveVariablesLabels() {
    String[] labels = new String[3];
    labels[0] = MlfiCmVolumetricDamageModelFilter.W_P;
    labels[1] = MlfiCmVolumetricDamageModelFilter.W_N;
    labels[2] = MlfiCmVolumetricDamageModelFilter.IMMEDIATE_DAMAGE;
    return labels;
  }

  @SuppressWarnings("unchecked")
  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if( (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN) != null) {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> matrix = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());

      double trp = (Double) dg.getRepresentation().getConstitutiveVariables(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
      double trn = (Double) dg.getRepresentation().getConstitutiveVariables(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);
      
      Tensor strain = new Tensor(2);
      strain.setTensor(am.getActiveInternalVariablesTensor(e));
      cv.put(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR, strain);
      double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
      cv.put(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, tre);

      double[] vec = new double[3];
      vec[0] = trp;
      vec[1] = trn;
      vec[2] = tre;

      IVector localValues = new IVector(vec);
      values.add(i, localValues);
      
      matrix.add(strain.getTensor());

      double w = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.W);
      double j = (Double) dg.getRepresentation().getConstitutiveVariables(Degeneration.J);
      weights.add(i, w * j);
    }
    SpatialAverage nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(values);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
    nlocal.setDistributionFunction((DistributionFunction) cv.get(Degeneration.ALPHA));
    IVector nonLocalValues = nlocal.getSpatialAverageVector();
    cv.put(MlfiCmVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, nonLocalValues.getElement(0));
    cv.put(MlfiCmVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, nonLocalValues.getElement(1));
    cv.put(MlfiCmVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, nonLocalValues.getElement(2));
    
    nlocal = new SpatialAverage();
    nlocal.setPoints(points);
    nlocal.setValues(matrix);
    nlocal.setWeight(weights);
    nlocal.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
    nlocal.setDistributionFunction((DistributionFunction) cv.get(Degeneration.ALPHA));
    IMatrix nonLocalMatrix = nlocal.getSpatialAverageMatrix();
    Tensor nlStrain = new Tensor(2);
    nlStrain.setTensor(nonLocalMatrix);
    cv.put(MlfiCmVolumetricDamageModelFilter.STRAIN_TENSOR,nlStrain);
    } else {
      this.updateLocalVariables(e, am, mat, cv, previous);
    }
  }
  
  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, AnalysisModel am, Material mat) {
    super.init(previous, cv, am, mat);
    
    cv.put(UnifiedConstitutiveModelFilter.DAMAGE_CRACK, 0.0);
    cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.DAMAGE, 0.0);
    cv.put(MlfiCmNonLocalVolumetricDamageModelFilter.IMMEDIATE_DAMAGE, 0.0);
    cv.put(Degeneration.DAMAGE_VALUES, new IVector(1));
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, new IVector(3));
  }
  
  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    super.update(previous, cv);
  }

}