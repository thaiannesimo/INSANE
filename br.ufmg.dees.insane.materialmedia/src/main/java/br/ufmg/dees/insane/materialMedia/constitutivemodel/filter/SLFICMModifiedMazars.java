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
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialMedia.material.MazarsModifiedDamage;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a isotropic Mazars/Lemaitre constitutive model. '
 * 
 * @author Samuel Silva Penna
 * @since 12/05/2010
 */
public class SLFICMModifiedMazars extends SLFICMMazars implements Serializable {

  private static final long serialVersionUID = 1L;

  /** Constructs this Constitutive Model. */
  public SLFICMModifiedMazars() {

  }

  /**
   * The method computes the unload law.
   * 
   * @param e strain eigenvalues.
   * @param am analysis model.
   * @param mat material.
   * @param cv constitutive variables.
   * @param previous constitutive variables.
   */
  protected void unLoadLaw(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv,
      HashMap<Object, Object> previous) {
    double curEQVStrain = (Double) cv.get(SLFICMMazars.EQUIVALENT_STRAIN);
    double curSDAMAGE = (Double) cv.get(SLFICMMazars.SDAMAGE);
    double curTDAMAGE = (Double) cv.get(SLFICMMazars.TDAMAGE);
    double prevSDAMAGE = (Double) previous.get(SLFICMMazars.SDAMAGE);

    double dST = 0.0;
    double dSC = 0.0;
    double dTT = 0.0;
    double dTC = 0.0;
    double alphaTS = (Double) cv.get(SLFICMMazars.ALPHA_T);
    double alphaCS = (Double) cv.get(SLFICMMazars.ALPHA_C);

    double k0 = ((MazarsDamage) mat).getMaterialValues(MazarsDamage.KAPPA_0);
    double kcur = (Double) cv.get(SLFICMMazars.KAPPA);
    double kprev = (Double) previous.get(SLFICMMazars.KAPPA);

    double f = curEQVStrain - kcur;
    double kp = kcur - kprev;
    double fp = f - ((Double) previous.get(SLFICMMazars.LOADING_FUNCTION));

    if (f <= 0.0 && kp == 0.0 && fp >= 0.0 && kcur == k0) {
      // Elastic behavior
      curSDAMAGE = 0.0;
      curTDAMAGE = 0.0;
    } else if (f == 0.0 && kp >= 0.0 && fp == 0.0 || f == 0.0 && kp >= 0.0 && fp > 0.0) {
      // Loading with damage
      dST = ((MazarsModifiedDamage) mat).getTensionDamage(curEQVStrain);
      dSC = ((MazarsModifiedDamage) mat).getCompressionDamage(curEQVStrain);
      dTT = ((MazarsModifiedDamage) mat).getInelasticTensionModulus(curEQVStrain);
      dTC = ((MazarsModifiedDamage) mat).getInelasticCompressionModulus(curEQVStrain);
      curSDAMAGE = alphaTS * dST + alphaCS * dSC;
      curTDAMAGE = alphaTS * dTT + alphaCS * dTC;
      System.out.println("alphaT = " + alphaTS + "  alphaC = " + alphaCS);
    } else if (f <= 0.0 && kp == 0.0 && fp < 0.0) {
      // Unloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else if (f <= 0.0 && kp == 0.0 && fp > 0.0 && kcur != k0) {
      // Reloading
      curSDAMAGE = prevSDAMAGE;
      curTDAMAGE = prevSDAMAGE;
    } else {
      dST = ((MazarsModifiedDamage) mat).getTensionDamage(curEQVStrain);
      dSC = ((MazarsModifiedDamage) mat).getCompressionDamage(curEQVStrain);
      dTT = ((MazarsModifiedDamage) mat).getInelasticTensionModulus(curEQVStrain);
      dTC = ((MazarsModifiedDamage) mat).getInelasticCompressionModulus(curEQVStrain);
      curSDAMAGE = alphaTS * dST + alphaCS * dSC;
      curTDAMAGE = alphaTS * dTT + alphaCS * dTC;
    }

    cv.put(SLFICMMazars.LOADING_FUNCTION, f);
    cv.put(SLFICMMazars.SDAMAGE, curSDAMAGE);
    cv.put(SLFICMMazars.TDAMAGE, curTDAMAGE);

    double[] consVar = new double[2];
    consVar[0] = curEQVStrain;
    consVar[1] = curSDAMAGE;
    IVector aux = new IVector(consVar);
    cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  }

  // protected void unLoadLaw(IVector e, AnalysisModel am, Material mat,
  // HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
  // double curEQVStrain = (Double)
  // cv.get(SLFICMModifiedMazars.EQUIVALENT_STRAIN);
  // double curSDAMAGE = (Double) cv.get(SLFICMModifiedMazars.SDAMAGE);
  // double curTDAMAGE = (Double) cv.get(SLFICMModifiedMazars.TDAMAGE);
  // double prevSDAMAGE = (Double) previous.get(SLFICMModifiedMazars.SDAMAGE);
  //
  // double dST = 0.0;
  // double dSC = 0.0;
  // double dTT = 0.0;
  // double dTC = 0.0;
  // double alphaTS = (Double) cv.get(SLFICMModifiedMazars.ALPHA_T);
  // double alphaCS = (Double) cv.get(SLFICMModifiedMazars.ALPHA_C);
  //
  // double aT = mat.getMaterialValues(MazarsDamage.ALPHA_T);
  // double aC = mat.getMaterialValues(MazarsDamage.ALPHA_C);
  // double bT = mat.getMaterialValues(MazarsDamage.BETHA_T);
  // double bC = mat.getMaterialValues(MazarsDamage.BETHA_C);
  //
  // double koT = ((MazarsModifiedDamage)mat).getTensionDamageLaw().getKappa0();
  // double koC =
  // ((MazarsModifiedDamage)mat).getCompressionDamageLaw().getKappa0();
  //
  //
  // double kcur_T = (Double) cv.get(SLFICMModifiedMazars.KAPPA_T);
  // double kprev_T = (Double) previous.get(SLFICMModifiedMazars.KAPPA_T);
  //
  // double kcur_C = (Double) cv.get(SLFICMModifiedMazars.KAPPA_C);
  // double kprev_C = (Double) previous.get(SLFICMModifiedMazars.KAPPA_C);
  //
  // double f_T = curEQVStrain - kcur_T;
  // double kp_T = kcur_T - kprev_T;
  // double fp_T = f_T - ((Double)
  // previous.get(SLFICMModifiedMazars.LOADING_FUNCTION));
  // if (f_T <= 0.0 && kp_T == 0.0 && fp_T >= 0.0 && kcur_T == koT) {
  // // Elastic behavior
  // curSDAMAGE = 0.0;
  // curTDAMAGE = 0.0;
  // } else if (f_T == 0.0 && kp_T >= 0.0 && fp_T == 0.0 || f_T == 0.0 && kp_T
  // >= 0.0 && fp_T > 0.0) {
  // // Loading with damage
  // dST = ((MazarsModifiedDamage) mat).getTensionDamage(curEQVStrain);
  // dTT = ((MazarsModifiedDamage)
  // mat).getInelasticTensionModulus(curEQVStrain);
  // } else if (f_T <= 0.0 && kp_T == 0.0 && fp_T < 0.0) {
  // // Unloading
  // curSDAMAGE = prevSDAMAGE;
  // curTDAMAGE = prevSDAMAGE;
  // } else if (f_T <= 0.0 && kp_T == 0.0 && fp_T > 0.0 && kcur_T != koT) {
  // // Reloading
  // curSDAMAGE = prevSDAMAGE;
  // curTDAMAGE = prevSDAMAGE;
  // } else {
  // dST = ((MazarsModifiedDamage) mat).getTensionDamage(curEQVStrain);
  // dTT = ((MazarsModifiedDamage)
  // mat).getInelasticTensionModulus(curEQVStrain);
  // }
  //
  // double f = curEQVStrain - kcur;
  // double kp_C = kcur_C - kprev_C;
  // double fp_C = f_C - ((Double)
  // previous.get(SLFICMModifiedMazars.LOADING_FUNCTION));
  // if (f_C <= 0.0 && kp_C == 0.0 && fp_C >= 0.0 && kcur_C == koC) {
  // // Elastic behavior
  // dSC = 0.0;
  // dTC = 0.0;
  // } else if (f_C == 0.0 && kp_C >= 0.0 && fp_C == 0.0 || f_C == 0.0 && kp_C
  // >= 0.0 && fp_C > 0.0) {
  // // Loading with damage
  // dSC = ((MazarsModifiedDamage) mat).getCompressionDamage(curEQVStrain);
  // dTC = ((MazarsModifiedDamage)
  // mat).getInelasticCompressionModulus(curEQVStrain);
  // } else if (f_C <= 0.0 && kp_C == 0.0 && fp_C < 0.0) {
  // // Unloading
  // dSC = prevSDAMAGE_C;
  // dTC = prevSDAMAGE_C;
  // } else if (f_C <= 0.0 && kp_C == 0.0 && fp_C > 0.0 && kcur_C != koC) {
  // // Reloading
  // dSC = prevSDAMAGE_C;
  // dTC = prevSDAMAGE_C;
  // } else {
  // dSC = ((MazarsModifiedDamage) mat).getCompressionDamage(curEQVStrain);
  // dTC = ((MazarsModifiedDamage)
  // mat).getInelasticCompressionModulus(curEQVStrain);
  // }
  //
  //
  // curSDAMAGE = alphaTS * dST + alphaCS * dSC;
  // curTDAMAGE = alphaTS * dTT + alphaCS * dTC;
  //
  //
  // cv.put(SLFICMModifiedMazars.LOADING_FUNCTION, f);
  // cv.put(SLFICMModifiedMazars.SDAMAGE, curSDAMAGE);
  // cv.put(SLFICMModifiedMazars.TDAMAGE, curTDAMAGE);
  //
  // double[] consVar = new double[2];
  // consVar[0] = curEQVStrain;
  // consVar[1] = curSDAMAGE;
  // IVector aux = new IVector(consVar);
  // cv.put(Degeneration.CONSTITUTIVE_VARIABLES, aux);
  // }

}
