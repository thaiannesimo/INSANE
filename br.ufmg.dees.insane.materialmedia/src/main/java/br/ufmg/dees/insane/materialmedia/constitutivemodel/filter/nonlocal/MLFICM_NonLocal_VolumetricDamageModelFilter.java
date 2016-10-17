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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MLFICMVolumetricDamageModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;
import br.ufmg.dees.insane.util.statistics.SpatialAverage;
import br.ufmg.dees.insane.util.statistics.distributionfunction.DistributionFunction;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a constitutive model with multiples loading functions.
 * 
 * @author Samuel Silva Penna
 * @since 23/01/2011
 */
public class MLFICM_NonLocal_VolumetricDamageModelFilter extends MLFICMVolumetricDamageModelFilter
    implements NonLocalApproach, Serializable {

  private static final long serialVersionUID = 1L;

  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    Tensor strain = new Tensor(2);
    strain.setTensor(am.getActiveInternalVariablesTensor(e));
    cv.put(MLFICMVolumetricDamageModelFilter.STRAIN_TENSOR, strain);
    double tre = strain.getElement(0, 0) + strain.getElement(1, 1) + strain.getElement(2, 2);
    cv.put(MLFICMVolumetricDamageModelFilter.TRACE_STRAIN_TENSOR, tre);
    double trp = this.getPositiveTrace(strain);
    double trn = this.getNegativeTrace(strain);
    cv.put(MLFICMVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, trp);
    cv.put(MLFICMVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, trn);
  }

  /**
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, am, mat, cv, previous);

    double trp = (Double) cv.get(MLFICMVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
    double trn = (Double) cv.get(MLFICMVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);

    double kpPrev = (Double) previous.get(MLFICMVolumetricDamageModelFilter.KAPPA_P);
    double knPrev = (Double) previous.get(MLFICMVolumetricDamageModelFilter.KAPPA_N);

    if (Math.abs(trp - kpPrev) > 0.00000001) {
      cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_P, trp);
    } else {
      cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_P, kpPrev);
    }
    if (Math.abs(Math.abs(trn) - Math.abs(knPrev)) > 0.00000001) {
      cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_N, trn);
    } else {
      cv.put(MLFICMVolumetricDamageModelFilter.KAPPA_N, knPrev);
    }

    this.unLoadLaw(e, am, mat, cv, previous);

    Tensor stress = this.computeStressTensor(am, mat, cv, previous);
    cv.put(MLFICMVolumetricDamageModelFilter.STRESS_TENSOR, stress);
  }

  @SuppressWarnings("unchecked")
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());

      double trp = (Double) dg.getRepresentation()
          .getConstitutiveVariables(MLFICMVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR);
      double trn = (Double) dg.getRepresentation()
          .getConstitutiveVariables(MLFICMVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR);

      double[] vec = new double[2];
      vec[0] = trp;
      vec[1] = trn;

      IVector localValues = new IVector(vec);
      values.add(i, localValues);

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
    cv.put(MLFICMVolumetricDamageModelFilter.POSITIVE_TRACE_STRAIN_TENSOR, nonLocalValues.getElement(0));
    cv.put(MLFICMVolumetricDamageModelFilter.NEGATIVE_TRACE_STRAIN_TENSOR, nonLocalValues.getElement(1));
  }

}
