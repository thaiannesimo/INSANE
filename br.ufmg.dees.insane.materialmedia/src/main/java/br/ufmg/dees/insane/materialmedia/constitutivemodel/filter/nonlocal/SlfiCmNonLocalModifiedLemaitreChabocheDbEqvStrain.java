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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfiCmModifiedLemaitreChabocheDbEqvStrain;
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
 * This class represents a non local modified isotropic damage Lemaitre and Chaboche
 * constitutive model. '
 * 
 * @author Guilherme Ribeiro Caetano, Samuel Silva Penna
 * @since 15/08/2015
 */
public class SlfiCmNonLocalModifiedLemaitreChabocheDbEqvStrain extends SlfiCmModifiedLemaitreChabocheDbEqvStrain implements NonLocalApproach, Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfiCmNonLocalModifiedLemaitreChabocheDbEqvStrain() {

  }

  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    // super.updateConstitutivesVariables(e, am, mat, cv, previous);
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));

    double fInvariant = this.getFirstInvariant(strainTensor);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.F_INVARIANT, fInvariant);
    
    Tensor strainEigenvalues = ((Tensor) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVALUES));
    
    double eqvs = 0.0;
    if(fInvariant >= 0) {
    	eqvs = this.getPositiveEquivalentStrain(strainEigenvalues, am, mat);
    }else {
    	eqvs = this.getNegativeEquivalentStrain(strainEigenvalues, am, mat);
    }
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN, eqvs);
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, am, mat, cv, previous);
    
    Tensor strainTensor = new Tensor(2);
    strainTensor.setTensor(am.getActiveInternalVariablesTensor(e));
    double eqvs = (Double) cv.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN);
    double fInvariant = this.getFirstInvariant(strainTensor);
    
    Tensor strainEigenvalues = new Tensor(2);
    IMatrix acv = am.getActiveInternalVariablesTensor(e);
    IEigenvalueDecomposition r3 = new IEigenvalueDecomposition(acv);
    IMatrix values = r3.getD();
    strainEigenvalues.setTensor(values);
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVALUES, strainEigenvalues);
    
    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(r3.getV());
    eigenvectors.transpose();
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.STRAIN_EIGENVECTORS, eigenvectors);
    
    // Computing the historical variable.
       if(fInvariant >= 0) {
       	double preMaxStrain = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T);
       	if (preMaxStrain <= eqvs) {
       		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, eqvs);
       	} else {
       		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_T, preMaxStrain);
       	}
       }else {
       	double preMaxStrain = (Double) previous.get(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C);
       	if (Math.abs(preMaxStrain) <= Math.abs(eqvs)) {
       		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, Math.abs(eqvs));
       	} else {
       		cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.KAPPA_C, Math.abs(preMaxStrain));
       	}
       }
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  @SuppressWarnings("unchecked")
  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());

      double eqvStrain = (Double) dg.getRepresentation()
          .getConstitutiveVariables(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN);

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
    cv.put(SlfiCmModifiedLemaitreChabocheDbEqvStrain.EQUIVALENT_STRAIN, nonLocalValues.getElement(0));
  }

}