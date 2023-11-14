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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsMaterial;
import br.ufmg.dees.insane.materialmedia.material.damageablematerial.MazarsModifiedDamage;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SlfiCmModifiedMazars extends SlfiCmMazars implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SlfiCmModifiedMazars() {

  }

  /**
   * The method computes the unload law.
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
    double curEqvStrain = (Double) cv.get(SlfiCmMazars.EQUIVALENT_STRAIN);
    double curSDamage = (Double) cv.get(SlfiCmMazars.SDAMAGE);
    double curTDamage = (Double) cv.get(SlfiCmMazars.TDAMAGE);
    double prevSDamage = (Double) previous.get(SlfiCmMazars.SDAMAGE);

    double dSt = 0.0;
    double dSc = 0.0;
    double dTt = 0.0;
    double dTc = 0.0;
    double alphaTs = (Double) cv.get(SlfiCmMazars.ALPHA_T);
    double alphaCs = (Double) cv.get(SlfiCmMazars.ALPHA_C);

    double k0 = ((MazarsMaterial) mat).getMaterialValues(MazarsMaterial.KAPPA_0);
    double kcur = (Double) cv.get(SlfiCmMazars.KAPPA);
    double kprev = (Double) previous.get(SlfiCmMazars.KAPPA);

    double f = curEqvStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SlfiCmMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDamage = 0.0;
      curTDamage = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      dSt = ((MazarsModifiedDamage) mat).getTensionDamage(curEqvStrain);
      dSc = ((MazarsModifiedDamage) mat).getCompressionDamage(curEqvStrain);
      dTt = ((MazarsModifiedDamage) mat).getInelasticTensionModulus(curEqvStrain);
      dTc = ((MazarsModifiedDamage) mat).getInelasticCompressionModulus(curEqvStrain);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc;
      System.out.println("alphaT = " + alphaTs + "  alphaC = " + alphaCs);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDamage = prevSDamage;
      curTDamage = prevSDamage;
    } else {
      dSt = ((MazarsModifiedDamage) mat).getTensionDamage(curEqvStrain);
      dSc = ((MazarsModifiedDamage) mat).getCompressionDamage(curEqvStrain);
      dTt = ((MazarsModifiedDamage) mat).getInelasticTensionModulus(curEqvStrain);
      dTc = ((MazarsModifiedDamage) mat).getInelasticCompressionModulus(curEqvStrain);
      curSDamage = alphaTs * dSt + alphaCs * dSc;
      curTDamage = alphaTs * dTt + alphaCs * dTc;
    }

    cv.put(SlfiCmMazars.LOADING_FUNCTION, f);
    cv.put(SlfiCmMazars.SDAMAGE, curSDamage);
    cv.put(SlfiCmMazars.TDAMAGE, curTDamage);

    double[] consVar = new double[2];
    consVar[0] = curEqvStrain;
    consVar[1] = curSDamage;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

}