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

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.Steel;
import br.ufmg.dees.insane.materialmedia.material.fmbmaterials.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a cross section decomposed framed constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfoCmSpaceFrameFilter extends MlfConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String COORDS = "COORDS";

  /** The strain of this owner used in physically nonlinear analysis. */
  public static final String STRAINS = "STRAINS";

  /** The stress of this owner used in physically nonlinear analysis. */
  public static final String STRESS = "STRESS";

  /** Constructs this Constitutive Model. */
  public SlfoCmSpaceFrameFilter() {

  }

  /**
   * getElasticTensor.
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(4);
    double e0 = 0.0;
    if (mat instanceof Steel) {
      e0 = mat.getMaterialValues(Steel.ELASTICITY);
    } else {
      e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    }
    double v = mat.getMaterialValues(Material.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));
    elasticTensor.setElement(0, 0, e0);
    elasticTensor.setElement(0, 4, g0);
    elasticTensor.setElement(0, 8, g0);
    return elasticTensor;
  }

  @Override
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = new Tensor(4);
    double w = (Double) cv.get(SlfoCmSpaceFrameFilter.SDAMAGE);
    double e0 = 0.0;
    if (mat instanceof Steel) {
      e0 = mat.getMaterialValues(Steel.ELASTICITY);
    } else {
      e0 = mat.getMaterialValues(FractureMechanicsBasedMaterials.E0);
    }
    double v = mat.getMaterialValues(Material.POISSON);
    double g0 = e0 / (2.0 * (1.0 + v));
    secantTensor.setElement(0, 0, (1.0 - w) * e0);
    secantTensor.setElement(0, 4, (1.0 - w) * g0);
    secantTensor.setElement(0, 8, (1.0 - w) * g0);
    return secantTensor;
  }

  @Override
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
    elasticTensor.scale(-1.0);
    elasticTensor.setElement(0, 4, 0.0);
    elasticTensor.setElement(0, 8, 0.0);
    Tensor strainTensor = (Tensor) cv.get(SlfoCmSpaceFrameFilter.STRAIN_TENSOR);
    Tensor m = new Tensor(elasticTensor.ijkldotkl(strainTensor));
    return m;
  }

  @Override
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(2);
    double curEqvStrain = (Double) cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN);
    double x = 1.0 * Math.signum(curEqvStrain);
    n.setElement(0, 0, x);
    return n;
  }

  @Override
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = (Double) cv.get(SlfoCmSpaceFrameFilter.TDAMAGE);
    h.setElement(0, 0, dwdk);
    return h;
  }

  @Override
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(SlfoCmSpaceFrameFilter.STRAINS, e);
    IVector strains = e;
    Tensor strainTensor = getActiveInternalVariablesTensor(strains);
    double eqvs = strainTensor.getElement(0, 0);
    cv.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strainTensor);
    cv.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, eqvs);
    this.unLoadLaw(e, null, mat, cv, previous);
  }

  /**
   * getActiveInternalVariablesTensor.
   * @param e vector
   * @return tensor
   */
  private Tensor getActiveInternalVariablesTensor(IVector e) {
    Tensor strains = new Tensor(2);
    strains.setElement(0, 0, e.getElement(0));
    strains.setElement(0, 1, e.getElement(1));
    strains.setElement(0, 2, e.getElement(2));
    strains.setElement(1, 0, e.getElement(1));
    strains.setElement(2, 0, e.getElement(2));
    return strains;
  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param cpm analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception
   */
  protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    double eqvs = (Double) cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN);
    double cW1 = ((Damageable) mat).getDamage(eqvs);
    double cDW1 = ((Damageable) mat).getInelasticModulus(eqvs);
    cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, cW1);
    cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, cDW1);
  }

  @Override
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  @Override
  public int getNumberOfVariables() {
    return 6;
  }

  @Override
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm, Material mat) {
    previous.put(SlfoCmSpaceFrameFilter.COORDS, new IPoint3d());
    previous.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SlfoCmSpaceFrameFilter.SDAMAGE, new Double(0.0));
    previous.put(SlfoCmSpaceFrameFilter.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strp);

    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION, new Double(0.0));
    previous.put(SlfoCmSpaceFrameFilter.KAPPA, 0.0);

    cv.put(SlfoCmSpaceFrameFilter.COORDS, new IPoint3d());
    cv.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SlfoCmSpaceFrameFilter.SDAMAGE, new Double(0.0));
    cv.put(SlfoCmSpaceFrameFilter.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, strcv);

    cv.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION, new Double(0.0));
    cv.put(SlfoCmSpaceFrameFilter.KAPPA, 0.0);
  }

  @Override
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN, cv.get(SlfoCmSpaceFrameFilter.EQUIVALENT_STRAIN));
    previous.put(SlfoCmSpaceFrameFilter.SDAMAGE, cv.get(SlfoCmSpaceFrameFilter.SDAMAGE));
    previous.put(SlfoCmSpaceFrameFilter.TDAMAGE, cv.get(SlfoCmSpaceFrameFilter.TDAMAGE));
    previous.put(SlfoCmSpaceFrameFilter.STRAIN_TENSOR, cv.get(SlfoCmSpaceFrameFilter.STRAIN_TENSOR));
    previous.put(SlfoCmSpaceFrameFilter.LOADING_FUNCTION, cv.get(SlfoCmSpaceFrameFilter.LOADING_FUNCTION));
    previous.put(SlfoCmSpaceFrameFilter.KAPPA, cv.get(SlfoCmSpaceFrameFilter.KAPPA));
  }

}