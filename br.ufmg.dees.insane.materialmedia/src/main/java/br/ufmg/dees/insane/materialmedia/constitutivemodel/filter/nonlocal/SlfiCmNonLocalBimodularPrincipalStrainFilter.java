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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmBimodularPrincipalStrainFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmDeVree;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.UnifiedConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.eigenvaluesolver.IEigenvalueDecomposition;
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
 * @author Samuel Silva Penna e Natalia de Oliveira Assis
 * @since 25/01/2022
 */
public class SlfiCmNonLocalBimodularPrincipalStrainFilter extends SlfiCmBimodularPrincipalStrainFilter  implements Serializable, NonLocalApproach  {

  private static final long serialVersionUID = 1L;


  /** Constructs this Constitutive Model. */
  public SlfiCmNonLocalBimodularPrincipalStrainFilter() {

  }


  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    Tensor strainTensor = new Tensor(2);
    // IMatrix acv = am.getInternalVariablesTensor(e, mat.getPs());
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    strainTensor.setTensor(acv);
    cv.put(UnifiedConstitutiveModelFilter.STRAIN_TENSOR, strainTensor);

    acv.trim(am.getNumberOfInternalVariables() - 1, am.getNumberOfInternalVariables() - 1);

    Tensor strainEigenvalues = new Tensor(2);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);

    IVector active_principalStrains = new IVector(e.getSize());
    active_principalStrains.addElement(0, strainEigenvalues.getValue(1, 1));
    active_principalStrains.addElement(1, strainEigenvalues.getValue(2, 2));
    IMatrix aux = am.getInternalVariablesTensor(active_principalStrains, mat.getPs());

    strainEigenvalues.setTensor(aux);

    cv.put(UnifiedConstitutiveModelFilter.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(UnifiedConstitutiveModelFilter.STRAIN_EIGENVECTORS, eigenvectors);

    double fInvariant = strainTensor.trace();
    cv.put(SlfiCmBimodularPrincipalStrainFilter.F_INVARIANT, fInvariant);

    double eqvs = this.getEquivalentStrain(strainEigenvalues, cv);
    cv.put(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN, eqvs);

    // Computing the historical variable.
    if (fInvariant >= 0) {
      double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
      if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, Math.abs(eqvs));
      } else {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, Math.abs(preMaxStrain));
      }
    }

    if (fInvariant < 0) {
      double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C);
      if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, Math.abs(eqvs));
      } else {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, Math.abs(preMaxStrain));
      }
    }

  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, am, mat, cv, previous);

    double fInvariant = (Double) cv.get(SlfiCmBimodularPrincipalStrainFilter.F_INVARIANT);
    double eqvStrain = (Double) cv.get(SlfiCmDeVree.EQUIVALENT_STRAIN);
    // Computing the historical variable.
    if (fInvariant >= 0) {
      double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T);
      if (Math.abs(preMaxStrain) <= Math.abs(eqvStrain)) {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, Math.abs(eqvStrain));
      } else {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_T, Math.abs(preMaxStrain));
      }
    }

    if (fInvariant < 0) {
      double preMaxStrain = (Double) previous.get(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C);
      if (Math.abs(preMaxStrain) <= Math.abs(eqvStrain)) {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, Math.abs(eqvStrain));
      } else {
        cv.put(SlfiCmBimodularPrincipalStrainFilter.KAPPA_C, Math.abs(preMaxStrain));
      }
    }
    
    this.unLoadLaw(e, am, mat, cv, previous, fInvariant);
  }

  @SuppressWarnings("unchecked")
  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if( (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN) != null) {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());

      double eqvStrain = (Double) dg.getRepresentation().getConstitutiveVariables(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN);

      double[] vec = new double[1];
      vec[0] = eqvStrain;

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
    cv.put(SlfiCmBimodularPrincipalStrainFilter.EQUIVALENT_STRAIN, nonLocalValues.getElement(0));
    } else {
      this.updateLocalVariables(e, am, mat, cv, previous);
    }
  }


}