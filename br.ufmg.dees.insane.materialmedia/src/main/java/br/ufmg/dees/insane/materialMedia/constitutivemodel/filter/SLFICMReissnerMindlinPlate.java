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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.continuouspointmodel.ContinuousPointModel;
import br.ufmg.dees.insane.continuouspointmodel.KirchhoffPlatePoint;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a standard isotropic damage Mazars constitutive model.
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMReissnerMindlinPlate extends IsotropicConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final String EQUIVALENT_STRAIN = "EQUIVALENT_STRAIN";
  public static final String STRAIN_TENSOR = "STRAIN_TENSOR";
  public static final String STRAIN_EIGENVALUES = "STRAIN_EIGENVALUES";

  /** Constructs this Constitutive Model. */
  public SLFICMReissnerMindlinPlate() {

  }

  /**
   * @param cpm The analysis model.
   * @param mat The material model.
   * @param cv The constitutives variables.
   * @return the secant tensor.
   */
  public Tensor getElasticTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    IMatrix e = mat.getPs();
    double e1 = e.getElement(0, 0);
    double e2 = e.getElement(1, 1);
    double v = e.getElement(0, 1);
    double g12 = e.getElement(3, 3);
    double g13 = e.getElement(4, 4);
    double g23 = e.getElement(5, 5);
    double k = (1.0 / (1.0 - (v * v)));

    Tensor secantTensor = new Tensor(4);
    secantTensor.setElement(0, 0, (k * e1));
    secantTensor.setElement(1, 1, (k * v * e1));
    secantTensor.setElement(3, 3, (k * v * e1));
    secantTensor.setElement(4, 4, (k * e2));
    secantTensor.setElement(0, 4, (k * (1.0 - (v * v)) * g12));
    secantTensor.setElement(0, 8, (5 * g13 / 6));
    secantTensor.setElement(4, 8, (5 * g23 / 6));
    return secantTensor;
  }

  /** {@inheritDoc} */
  public Tensor getSecantTensor(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = this.getElasticTensor(cpm, mat, cv);
    double damage = (Double) cv.get(SLFICMReissnerMindlinPlate.SDAMAGE);
    Tensor secantTensor = new Tensor(elasticTensor.scale(1.0 - damage));
    return secantTensor;
  }

  /** {@inheritDoc} */
  public Tensor getInelasticPotential(ContinuousPointModel cpm, Material mat, HashMap<Object, Object> cv) {
    Tensor elasticTensor = new Tensor(this.getElasticTensor(new KirchhoffPlatePoint(), mat, cv));
    Tensor strainTensor = new Tensor(((Tensor) cv.get(SLFICMReissnerMindlinPlate.STRAIN_EIGENVALUES)));
    Tensor m = new Tensor(elasticTensor.ijklDOTkl(strainTensor));
    m.scale(-1.0);
    return m;
  }

  /** {@inheritDoc} */
  public Tensor getHardeningSofteningPotential(AnalysisModel am, Material mat, HashMap<Object, Object> cv) {
    Tensor h = new Tensor(0);
    double dwdk = ((Double) cv.get(SLFICMReissnerMindlinPlate.TDAMAGE));
    h.setElement(0, 0, dwdk);
    return h;
  }

}
