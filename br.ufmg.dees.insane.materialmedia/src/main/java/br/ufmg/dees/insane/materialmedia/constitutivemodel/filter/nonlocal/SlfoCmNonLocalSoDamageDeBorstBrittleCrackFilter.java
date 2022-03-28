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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSoDamageDeBorstBrittleCrackFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSoDamageDeBorstFilter;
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
 * This class represents a seared constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 26/05/2010
 */
public class SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter extends SlfoCmSoDamageDeBorstBrittleCrackFilter implements NonLocalApproach, Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter() {

  }

  @Override
  public Tensor getLoadingFunctionPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(2);
    n.setElement(0, 0, 1);
    // IVector aux = new IVector(1);
    // try {
    // aux = computeNonLocalGradient(am, mat, cv);
    // } catch (Exception e) {
    // e.printStackTrace();
    // }
    // n.setElement(0, 0, (Double)
    // cv.get(SLFOCM_NonLocal_SODamageDeBorst_Filter.EQUIVALENT_STRAIN));
    return n;
  }

  @Override
  public void updateLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    super.updateConstitutivesVariables(e, am, mat, cv, previous);
  }

  @Override
  public void updateConstitutivesVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {

    if (!cv.containsKey(Degeneration.NODAL_DEGENERATION)) {
      this.updateNonLocalVariables(e, am, mat, cv, previous);
    } else{
     // System.out.println("");
    }

    double eqvStrain = (Double) cv.get(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.EQUIVALENT_STRAIN);

    // Computing the crack limit
    // double et = ((ExponentialDamage)
    // mat).getMaterialValues(ExponentialDamage.KAPPA_0);
    //
    // // Checking if starts cracking
    // if (Math.abs(et) - Math.abs(eqvStrain) <
    // SLFOCM_NonLocal_SODamageDeBorst_Filter.ZERO && eqvStrain > 0.0) {
    // cv.put(SLFOCM_NonLocal_SODamageDeBorst_Filter.IS_DAMAGE, new
    // Boolean(true));
    // previous.put(UnifiedConstitutiveModelFilter.TRANSFORMATION_MATRIX,
    // transMatrix);
    // }

    // Computing the history variable.
    double preMaxStrain = (Double) previous.get(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.KAPPA);
    if (preMaxStrain <= eqvStrain) {
      cv.put(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.KAPPA, eqvStrain);
    } else {
      cv.put(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.KAPPA, preMaxStrain);
    }
    this.unLoadLaw(e, am, mat, cv, previous);
  }

  @SuppressWarnings("unchecked")
  @Override
  public void updateNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    ArrayList<IPoint3d> points = new ArrayList<IPoint3d>();
    ArrayList<Object> values = new ArrayList<Object>();
    ArrayList<Object> weights = new ArrayList<Object>();
    ArrayList<Degeneration> degenerations = (ArrayList<Degeneration>) cv.get(Degeneration.DOMAIN);
    for (int i = 0; i < degenerations.size(); i++) {
      Degeneration dg = degenerations.get(i);
      points.add(i, dg.getRepresentation().getCartesianCoords());

      Tensor eigenvalues = (Tensor) dg.getRepresentation().getConstitutiveVariables(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.STRAIN_EIGENVALUES);

      double[] vec = new double[1];
      vec[0] = this.getEquivalentStrain(eigenvalues);
      cv.put(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.EQUIVALENT_STRAIN_LOCAL, vec[0]);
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
    cv.put(SlfoCmNonLocalSoDamageDeBorstBrittleCrackFilter.EQUIVALENT_STRAIN, nonLocalValues.getElement(0));
  }

}