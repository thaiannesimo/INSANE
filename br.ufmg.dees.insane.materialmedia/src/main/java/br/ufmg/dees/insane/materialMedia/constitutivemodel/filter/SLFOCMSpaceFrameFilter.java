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

package br.ufmg.dees.insane.materialMedia.constitutivemodel.filter;

import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.materialMedia.material.FractureMechanicsBasedMaterials;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.Steel;
import br.ufmg.dees.insane.materialMedia.material.inelasticlaw.Damageable;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a cross section decomposed framed constitutive model. '
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFOCMSpaceFrameFilter extends MLFConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";

  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";

  public static final String COORDS = "COORDS";

  /** The strain of this owner used in physically nonlinear analysis. */
  public static final String STRAINS = "STRAINS";

  /** The stress of this owner used in physically nonlinear analysis. */
  public static final String STRESS = "STRESS";

  /** Constructs this Constitutive Model. */
  public SLFOCMSpaceFrameFilter() {

  }

  /**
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

  /** {@inheritDoc} */
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor secantTensor = new Tensor(4);
    double w = (Double) cv.get(SLFOCMSpaceFrameFilter.SDAMAGE);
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

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
    elasticTensor.scale(-1.0);
    elasticTensor.setElement(0, 4, 0.0);
    elasticTensor.setElement(0, 8, 0.0);
    Tensor strainTensor = (Tensor) cv.get(SLFOCMSpaceFrameFilter.STRAIN_TENSOR);
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getLoadingFunctionPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor n = new Tensor(2);
    double curEQVStrain = (Double) cv.get(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN);
    double x = 1.0 * Math.signum(curEQVStrain);
    n.setElement(0, 0, x);
    return n;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = (Double) cv.get(SLFOCMSpaceFrameFilter.TDAMAGE);
    h.setElement(0, 0, dwdk);
    return h;
  }

  /**
   * {@inheritDoc}
   * 
   * @throws Exception
   */
  public void updateConstitutivesVariables(IVector e, ContinuousPointModel cpm, Material mat,
      HashMap<Object, Object> cv, HashMap<Object, Object> previous) throws Exception {
    cv.put(SLFOCMSpaceFrameFilter.STRAINS, e);
    IVector strains = e;
    Tensor strainTensor = getActiveInternalVariablesTensor(strains);
    double eqvs = strainTensor.getElement(0, 0);
    cv.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, strainTensor);
    cv.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, eqvs);
    this.unLoadLaw(e, null, mat, cv, previous);
  }

  /**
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
   * 
   * @param e strain eigenvalues.
   * @param cpm analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   * @throws Exception exception
   */
  protected void unLoadLaw(IVector e, ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) throws Exception {
    double eqvs = (Double) cv.get(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN);
    double cW1 = ((Damageable) mat).getDamage(eqvs);
    double cDW1 = ((Damageable) mat).getInelasticModulus(eqvs);
    cv.put(SLFOCMSpaceFrameFilter.SDAMAGE, cW1);
    cv.put(SLFOCMSpaceFrameFilter.TDAMAGE, cDW1);
  }

  /** {@inheritDoc} */
  public int getNumberOfPreviousVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  public int getNumberOfVariables() {
    return 6;
  }

  /** {@inheritDoc} */
  public void init(HashMap<Object, Object> previous, HashMap<Object, Object> cv, ContinuousPointModel cpm,
      Material mat) {
    previous.put(SLFOCMSpaceFrameFilter.COORDS, new IPoint3d());
    previous.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, new Double(0.0));
    previous.put(SLFOCMSpaceFrameFilter.SDAMAGE, new Double(0.0));
    previous.put(SLFOCMSpaceFrameFilter.TDAMAGE, new Double(0.0));
    Tensor strp = new Tensor(2);
    previous.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, strp);

    previous.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, new Double(0.0));
    previous.put(SLFOCMSpaceFrameFilter.KAPPA, 0.0);

    cv.put(SLFOCMSpaceFrameFilter.COORDS, new IPoint3d());
    cv.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, new Double(0.0));
    cv.put(SLFOCMSpaceFrameFilter.SDAMAGE, new Double(0.0));
    cv.put(SLFOCMSpaceFrameFilter.TDAMAGE, new Double(0.0));
    Tensor strcv = new Tensor(2);
    cv.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, strcv);

    cv.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, new Double(0.0));
    cv.put(SLFOCMSpaceFrameFilter.KAPPA, 0.0);
  }

  /** {@inheritDoc} */
  public void update(HashMap<Object, Object> previous, HashMap<Object, Object> cv) {
    previous.put(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN, cv.get(SLFOCMSpaceFrameFilter.EQUIVALENT_STRAIN));
    previous.put(SLFOCMSpaceFrameFilter.SDAMAGE, cv.get(SLFOCMSpaceFrameFilter.SDAMAGE));
    previous.put(SLFOCMSpaceFrameFilter.TDAMAGE, cv.get(SLFOCMSpaceFrameFilter.TDAMAGE));
    previous.put(SLFOCMSpaceFrameFilter.STRAIN_TENSOR, cv.get(SLFOCMSpaceFrameFilter.STRAIN_TENSOR));
    previous.put(SLFOCMSpaceFrameFilter.LOADING_FUNCTION, cv.get(SLFOCMSpaceFrameFilter.LOADING_FUNCTION));
    previous.put(SLFOCMSpaceFrameFilter.KAPPA, cv.get(SLFOCMSpaceFrameFilter.KAPPA));
  }

}
