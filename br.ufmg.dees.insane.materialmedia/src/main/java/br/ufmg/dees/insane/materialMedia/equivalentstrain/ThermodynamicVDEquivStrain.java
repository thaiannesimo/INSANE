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

package br.ufmg.dees.insane.materialMedia.equivalentstrain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents the Thermodynamic Equivalent Strain.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 18/08/2012
 * @version 15/09/2013, last modified September 2013.
 */
public class ThermodynamicVDEquivStrain extends VDSplitEqvStrain implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs one null ThermodynamicEquivalentStrain for Constitutive Model
   * based in Equivalent Strains.
   */
  public ThermodynamicVDEquivStrain() {
  }

  /** {@inheritDoc} */
  public double getEquivalentStrain(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    AnalysisModel analysisModel = ((AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL));
    double kMIC = analysisModel.getLamesFirstParameter(e, v);
    double gMIC = analysisModel.getLamesSecondParameter(e, v);

    double eV = splitStrain.getElement(0);
    double aux0 = (1.5 * kMIC * eV * eV);
    Tensor eD = new Tensor(1);
    eD.setValue(1, splitStrain.getElement(1));
    eD.setValue(2, splitStrain.getElement(2));
    eD.setValue(3, splitStrain.getElement(3));
    double tEd = (eD.iDOTi(eD)).getValue();
    double aux1 = (3.0 * gMIC * tEd);
    double aux2 = (aux0 + aux1);
    return aux2;
  }

  /** {@inheritDoc} */
  public double getDerEqvStrainEv(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    AnalysisModel analysisModel = ((AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL));
    double kMIC = analysisModel.getLamesFirstParameter(e, v);

    double eV = splitStrain.getElement(0);
    double aux0 = (3.0 * kMIC * eV);
    return aux0;
  }

  /** {@inheritDoc} */
  public Tensor getDerEqvStrainEd(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    AnalysisModel analysisModel = ((AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL));
    double gMIC = analysisModel.getLamesSecondParameter(e, v);

    Tensor eD = new Tensor(1);
    eD.setValue(1, splitStrain.getElement(1));
    eD.setValue(2, splitStrain.getElement(2));
    eD.setValue(3, splitStrain.getElement(3));
    Tensor aux0 = eD.scale(6.0 * gMIC);
    return aux0;
  }
}