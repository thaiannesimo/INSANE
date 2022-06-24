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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.MlfoCmRotationalScPlaneStressFilter;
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
 * This class represents a smeared cracking fixed direction constitutive model with multiples loading functions.
 * @author Samuel Silva Penna
 * @since 23/06/2010
 */
public class MlfoCmNonLocalRotationalScPlaneStressFilter extends MlfoCmRotationalScPlaneStressFilter implements Serializable, NonLocalApproach {

  private static final long serialVersionUID = 1L;

  @Override
  public void updateLocalVariables(IVector el, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    IVector e = new IVector(el);

    IMatrix aux = am.getActiveInternalVariablesTensor(e);
    aux.trim(2, 2);
    IEigenvalueDecomposition ievd = new IEigenvalueDecomposition(aux);
    IMatrix values = ievd.getD();

    Tensor strainEigenvalues = new Tensor(2);
    strainEigenvalues.setTensor(values);
    cv.put(MlfoCmRotationalScPlaneStressFilter.STRAIN_EIGENVALUES, strainEigenvalues);

    IMatrix eigenvectors = new IMatrix(3, 3);
    eigenvectors = new IMatrix(ievd.getV());
    eigenvectors.transpose();
    IMatrix transMatrix = am.getStrainTransformationMatrix(eigenvectors);
    cv.put(MlfoCmRotationalScPlaneStressFilter.TRANSFORMATION_MATRIX, transMatrix);
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    this.updateNonLocalVariables(e, am, mat, cv, previous);
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  @SuppressWarnings("unchecked")
  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    if( (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN) != null) {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    // ArrayList<Object> values2 = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());

      Tensor aux = ((Tensor) dg.getRepresentation().getConstitutiveVariables(MlfoCmRotationalScPlaneStressFilter.STRAIN_EIGENVALUES));
      double ev1 = aux.getElement(0, 0);
      double ev2 = aux.getElement(1, 1);

      double[] vec = new double[2];
      vec[0] = ev1;
      vec[1] = ev2;

      IVector localValues = new IVector(vec);
      values.add(i, localValues);

      // IMatrix auxM =
      // ((IMatrix)dg.getRepresentation().getConstitutiveVariables(MLFOCMRotationalSCPlaneStressFilter.TRANSFORMATION_MATRIX));
      // values2.add(i, auxM);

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
    Tensor evl = new Tensor(2);
    evl.setValue(1, 1, nonLocalValues.getElement(0));
    evl.setValue(2, 2, nonLocalValues.getElement(1));
    cv.put(MlfoCmRotationalScPlaneStressFilter.STRAIN_EIGENVALUES, evl);

    // SpatialAverage nlocal2 = new SpatialAverage();
    // nlocal2.setPoints(points);
    // nlocal2.setValues(values2);
    // nlocal2.setWeight(weights);
    // nlocal2.setOrigin((IPoint3d) cv.get(Degeneration.ORIGIN));
    // nlocal2.setDistributionFunction((DistributionFunction)
    // cv.get(Degeneration.ALPHA));
    // IMatrix transMatrix = nlocal2.getSpatialAverageMatrix();
    // cv.put(MLFOCMRotationalSCPlaneStressFilter.TRANSFORMATION_MATRIX,
    // transMatrix);
  } else {
    this.updateLocalVariables(e, am, mat, cv, previous);
  }
  }

}