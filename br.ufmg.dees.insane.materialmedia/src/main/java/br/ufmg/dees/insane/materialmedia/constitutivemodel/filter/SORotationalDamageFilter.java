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

package br.ufmg.dees.insane.materialmedia.constitutivemodel.filter;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ScalarDamageConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.ExponentialDamage;
import br.ufmg.dees.insane.materialmedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * This class represents a seared constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/06/2008
 */
public class SORotationalDamageFilter extends ConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SORotationalDamageFilter() {

  }

  @Override
  public IMatrix getConstitutiveMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    if (am instanceof PlaneStress) {
      return getEPTSecantMatrix(am, mat, cv);
    }
    if (am instanceof PlaneStrain) {
      return null;
    }
    if (am instanceof Axisymmetric) {
      return null;
    }
    if (am instanceof Solid) {
      return null;
    }

    return null;
  }

  @Override
  public IMatrix getTangetOperatorMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {

    if (am instanceof PlaneStress) {
      return getEPTTangetOperator(am, mat, cv);
    }
    if (am instanceof PlaneStrain) {
      return null;
    }
    if (am instanceof Axisymmetric) {
      return null;
    }
    if (am instanceof Solid) {
      return null;
    }

    return null;
  }

  /**
   * The constitutive matrix.
   * 
   * @param am Analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getEPTSecantMatrix(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix material = ((ExponentialDamage) mat).getPs();
    double w = (Double) cv.get(ScalarDamageConstitutiveModel.SDAMAGE);

    IMatrix d = new IMatrix(3, 3);

    double e0 = material.getElement(0, 0);
    double v = material.getElement(0, 1);

    double e1 = (1.0 - w) * material.getElement(0, 0);
    double vxy = material.getElement(0, 1);

    double vyx = material.getElement(1, 0);
    double e2 = material.getElement(1, 1);

    double k = 1.0 / (1.0 - (1.0 - w) * vxy * vyx);

    double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);
    double bth = mat.getMaterialValues(ExponentialDamage.BTH);
    double g = e0 / (2 * (1.0 + v));
    if (gxy < bth * g) {
      gxy = g * bth;
    }

    d.setElement(0, 0, k * e1);
    d.setElement(0, 1, k * vxy * e1);
    d.setElement(0, 2, 0.0);
    d.setElement(1, 0, k * vyx * e1);
    d.setElement(1, 1, k * e2);
    d.setElement(1, 2, 0.0);
    d.setElement(2, 0, 0.0);
    d.setElement(2, 1, 0.0);
    d.setElement(2, 2, gxy);
    return d;
  }

  /**
   * The constitutive matrix.
   * 
   * @param am Analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @return the constitutive matrix.
   */
  public IMatrix getEPTTangetOperator(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    IMatrix material = ((ExponentialDamage) mat).getPs();
    double enn = ((IMatrix) cv.get(ScalarDamageConstitutiveModel.LOCAL_STRAINS)).getElement(0, 0);
    double ess = ((IMatrix) cv.get(ScalarDamageConstitutiveModel.LOCAL_STRAINS)).getElement(1, 1);
    double e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    double v = mat.getMaterialValues(FractureMechanicsBasedMaterials.POISSON);
    double dwdk = (Double) cv.get(ScalarDamageConstitutiveModel.TDAMAGE);
    double w = (Double) cv.get(ScalarDamageConstitutiveModel.SDAMAGE);

    double e1 = (1.0 - w) * material.getElement(0, 0);
    double e2 = material.getElement(1, 1);
    double gxy = (e2 * e1 * e0) / (e0 * e1 + e0 * e2 + 2.0 * v * e1 * e2);

    double bth = mat.getMaterialValues(ExponentialDamage.BTH);
    double g = e0 / (2.0 * (1.0 + v));
    if (gxy < bth * g) {
      gxy = g * bth;
    }

    double dkde = 1.0;
    if (((Boolean) cv.get("IS_LOADING")).booleanValue()) {
      dkde = 0.0;
    }

    IMatrix dCS = getEPTSecantMatrix(am, mat, cv);
    IVector res = dCS
        .mul(am.getActiveInternalVariablesVector(((IMatrix) cv.get(ScalarDamageConstitutiveModel.LOCAL_STRAINS))));

    double d11 = dwdk * dkde * e0 * (enn + v * ess) / Math.pow((1.0 - (1.0 - w) * v * v), 2);
    double d33 = 0.0;
    if ((enn - ess) != 0.0) {
      d33 = (-1.0) * (res.getElement(0) - res.getElement(1)) / (2.0 * (enn - ess));
    }

    double[][] aux = new double[3][3];
    IMatrix deltaD = new IMatrix(aux);
    deltaD.setZero();
    deltaD.setElement(0, 0, d11);
    deltaD.setElement(1, 0, v * d11);
    deltaD.setElement(2, 2, v * d33);
    deltaD.scale(-1.0);

    return deltaD;
  }

  @Override
  public void getDegenerationAverageValues(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    // TODO Auto-generated method stub
    
  }

  @Override
  public void extrapolate(Degeneration dgn, ArrayList<Degeneration> previousDegenerations) {
    // TODO Auto-generated method stub
    
  }
}
