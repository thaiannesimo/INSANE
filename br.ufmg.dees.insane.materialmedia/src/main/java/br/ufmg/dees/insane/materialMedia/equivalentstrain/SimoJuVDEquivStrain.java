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
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.materialMedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents the Simo's and Ju's Equivalent Strain.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 26/07/2012
 * @version 15/09/2013, last modified September 2013.
 */
public class SimoJuVDEquivStrain extends VDSplitEqvStrain implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The value of used zero to verify the loading. */
  private final double zero = 1.0e-10;

  /**
   * Constructs one null SimoJuEquivalentStrain for Constitutive Model based in
   * Equivalent Strains.
   */
  public SimoJuVDEquivStrain() {
  }

  /** {@inheritDoc} */
  public double getEquivalentStrain(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel analysisModel = ((AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL));
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMIC = 0.0;
    double kMAC = analysisModel.getLamesFirstParameter(e, v);
    double gMIC = analysisModel.getLamesSecondParameter(e, v);
    if (analysisModel instanceof PlaneStress) {
      kMIC = (kMAC * (1 + 2 * v)) / v;
    } else {
      kMIC = (kMAC * (1 + v)) / v;
    }
    double eV = splitStrain.getElement(0);
    double aux0 = 3.0 * kMIC * eV * eV;
    Tensor eD = new Tensor(1);
    eD.setValue(1, splitStrain.getElement(1));
    eD.setValue(2, splitStrain.getElement(2));
    eD.setValue(3, splitStrain.getElement(3));
    double tEd = (eD.iDOTi(eD)).getValue();
    double aux1 = 6.0 * gMIC * tEd;
    double aux2 = Math.sqrt(aux0 + aux1);
    return aux2;
  }

  /** {@inheritDoc} */
  public double getDerEqvStrainEv(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel analysisModel = ((AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL));
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double kMIC = 0.0;
    double kMAC = analysisModel.getLamesFirstParameter(e, v);
    if (analysisModel instanceof PlaneStress) {
      kMIC = (kMAC * (1 + 2 * v)) / v;
    } else {
      kMIC = (kMAC * (1 + v)) / v;
    }
    double eV = splitStrain.getElement(0);
    double aux2 = 0.0;
    if (Math.abs(eV) < this.zero) {
      aux2 = 0.0;
    } else {
      double aux0 = 3.0 * kMIC * eV;
      double aux1 = this.getEquivalentStrain(splitStrain, mat, cv);
      aux2 = aux0 / aux1;
    }
    return aux2;
  }

  /** {@inheritDoc} */
  public Tensor getDerEqvStrainEd(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    AnalysisModel analysisModel = ((AnalysisModel) cv.get(UnifiedMicroplaneDegeneration.ANALYSIS_MODEL));
    double e = mat.getMaterialValues(Material.ELASTICITY);
    double v = mat.getMaterialValues(Material.POISSON);
    double gMIC = analysisModel.getLamesSecondParameter(e, v);

    Tensor eD = new Tensor(1);
    eD.setValue(1, splitStrain.getElement(1));
    eD.setValue(2, splitStrain.getElement(2));
    eD.setValue(3, splitStrain.getElement(3));
    double tEd = (eD.iDOTi(eD)).getValue();
    Tensor aux2 = new Tensor(1);
    if (Math.abs(tEd) < this.zero) {
      aux2.setZero();
    } else {
      Tensor aux0 = eD.scale(6.0 * gMIC);
      double aux1 = this.getEquivalentStrain(splitStrain, mat, cv);
      aux2 = aux0.scale(1.0 / aux1);
    }
    return aux2;
  }
}