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

package br.ufmg.dees.insane.predefinedmodels.selectors;

import br.ufmg.dees.insane.materialmedia.material.ElastoPlasticMaterial;
import br.ufmg.dees.insane.materialmedia.material.FMBMCarreiraIngraffea;
import br.ufmg.dees.insane.materialmedia.material.JuMaterial;
import br.ufmg.dees.insane.materialmedia.material.LemaitreChabocheMaterial;
import br.ufmg.dees.insane.materialmedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.MazarsDamage;
import br.ufmg.dees.insane.materialmedia.material.MazarsLemaitreMaterial;
import br.ufmg.dees.insane.materialmedia.material.SimoJuMaterial;
import br.ufmg.dees.insane.materialmedia.material.VonMises;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.DamageLawExponentialForCsda;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawExponential;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.HardeningLawLinear;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.InelasticLaw;
import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.predefinedmodels.main.Solver;
import br.ufmg.dees.insane.solution.Solution;

import java.util.HashMap;

/** */
public class MaterialSelector {

  public static final String M_LINEAR_ELASTIC_ISOTROPIC = "LINEAR_ELASTIC";
  public static final String M_ELASTOPLASTIC_VON_MISES = "VON_MISES";
  public static final String M_MAZARS = "MAZARS";
  public static final String M_CARREIRA_CHU_BOONE_INGRAFFEA = "CARREIRA_CHU_BOONE_INGRAFFEA";
  public static final String M_MAZARS_LEMAITRE = "MAZARS_LEMAITRE";
  public static final String M_JU = "JU";
  public static final String M_SIMO_JU = "SIMO_JU";
  public static final String M_LEMAITRE_CHABOCHE = "LEMAITRE_CHABOCHE";
  public static final String M_SIMO_JU_WITH_STRONG_DISCONT = "M_SIMO_JU_WITH_STRONG_DISCONT";
  public static final String M_OLIVER_WITH_STRONG_DISCONT = "M_OLIVER_WITH_STRONG_DISCONT";
  public static final String M_OLIVER = "OLIVER";

  /**
   * @param model A BemModel.
   * @param solution A Solution.
   */
  public static void set(Model model, Solution solution) {

    if (Solver.getAnalysis().equals(AnalysisSelector.STEADY_STATE)) {

      if (Solver.getMaterial().equals(M_LINEAR_ELASTIC_ISOTROPIC)) {
        model.add(new LinearElasticIsotropic());
        return;
      }

    }

    if (Solver.getAnalysis().equals(AnalysisSelector.STATIC_EQUILIBRIUM_PATH)) {

      if (Solver.getMaterial().equals(M_ELASTOPLASTIC_VON_MISES)) {
        model.add(new VonMises());
        model.add(new VonMises());
        return;
      }

      if (Solver.getMaterial().equals(M_MAZARS)) {
        model.add(new MazarsDamage());
        return;
      }

      if (Solver.getMaterial().equals(M_CARREIRA_CHU_BOONE_INGRAFFEA)) {
        model.add(new FMBMCarreiraIngraffea());
        return;
      }

      if (Solver.getMaterial().equals(M_MAZARS_LEMAITRE)) {
        model.add(new MazarsLemaitreMaterial());
        model.add(new MazarsLemaitreMaterial());
        return;
      }

      if (Solver.getMaterial().equals(M_JU)) {
        model.add(new JuMaterial());
        model.add(new JuMaterial());
        return;
      }

      if (Solver.getMaterial().equals(M_SIMO_JU) || Solver.getMaterial().equals(M_OLIVER)
          || Solver.getMaterial().equals(M_SIMO_JU_WITH_STRONG_DISCONT)
          || Solver.getMaterial().equals(M_OLIVER_WITH_STRONG_DISCONT)) {
        model.add(new SimoJuMaterial());
        // model.add(new SimoJuMaterial());
        return;
      }

      if (Solver.getMaterial().equals(M_LEMAITRE_CHABOCHE)) {
        model.add(new LemaitreChabocheMaterial());
        model.add(new LemaitreChabocheMaterial());
        return;
      }

    }

    System.out.print(
        "\nUnable to set material. \n" + "Chosen material and solution are incompatible, or undefined material. \n\n");
    throw new UnsupportedOperationException();

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   */
  public static void setLinearElastic(Model model, int i, double dE, double dNu) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setLinearVonMises(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
    model.getMaterialsList().get(i).setMaterialValues(ElastoPlasticMaterial.YIELDING, params[0]);
    ((ElastoPlasticMaterial) model.getMaterialsList().get(i)).setInelasticLaw(new HardeningLawLinear(params[1]));

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setExponentialVonMises(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(ElastoPlasticMaterial.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(ElastoPlasticMaterial.POISSON, dNu);
    model.getMaterialsList().get(i).setMaterialValues(ElastoPlasticMaterial.YIELDING, params[0]);
    HashMap<String, Double> parameters = new HashMap<String, Double>();
    parameters.put(InelasticLaw.ALPHA, params[1]);
    parameters.put(InelasticLaw.BETHA, params[2]);
    parameters.put(InelasticLaw.KAPPA, params[3]);
    ((ElastoPlasticMaterial) model.getMaterialsList().get(i)).setInelasticLaw(new HardeningLawExponential(parameters));

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setExponentialMazarsLemaitre(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    ((MazarsLemaitreMaterial) model.getMaterialsList().get(i))
        .setDamageLaw(new DamageLawExponential(params[0], params[1], params[2]));

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setExponentialJu(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    ((JuMaterial) model.getMaterialsList().get(i))
        .setDamageLaw(new DamageLawExponential(params[0], params[1], params[2]));

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setExponentialSimoJu(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    ((SimoJuMaterial) model.getMaterialsList().get(i))
        .setDamageLaw(new DamageLawExponential(params[0], params[1], params[2]));

  }

  /**@param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   * @param sd A boolean for direct SD regime with elastic limit. */
  public static void setExponentialForCSDASimoJu(Model model, int i, double dE, double dNu, double[] params, boolean sd) {

    // params[0] = Gf, params[1] = ro, params[2] = k, params[3] = beta.
    // If sd = true, strong discontinuity regime directly begins after the elastic regime and no bifurcation analysis is performed.

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    ((SimoJuMaterial) model.getMaterialsList().get(i)).setDamageLaw(new DamageLawExponentialForCsda(params[0], params[1], params[2], params[3], sd));

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setExponentialLemaitreChaboche(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    ((LemaitreChabocheMaterial) model.getMaterialsList().get(i))
        .setDamageLaw(new DamageLawExponential(params[0], params[1], params[2]));

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setMazars(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    model.getMaterialsList().get(i).setMaterialValues(MazarsDamage.E0, dE);
    model.getMaterialsList().get(i).setMaterialValues(MazarsDamage.KAPPA_0, params[0]);
    model.getMaterialsList().get(i).setMaterialValues(MazarsDamage.ALPHA_T, params[1]);
    model.getMaterialsList().get(i).setMaterialValues(MazarsDamage.BETHA_T, params[2]);
    model.getMaterialsList().get(i).setMaterialValues(MazarsDamage.ALPHA_C, params[3]);
    model.getMaterialsList().get(i).setMaterialValues(MazarsDamage.BETHA_C, params[4]);

  }

  /**
   * @param model A model.
   * @param i An int.
   * @param dE A double.
   * @param dNu A double.
   * @param params A double[].
   */
  public static void setCarreiaIngraffea(Model model, int i, double dE, double dNu, double[] params) {

    model.getMaterialsList().get(i).setMaterialValues(Material.ELASTICITY, dE);
    model.getMaterialsList().get(i).setMaterialValues(Material.POISSON, dNu);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.E0, dE);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.GF, params[0]);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.H, params[1]);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.BTH, params[2]);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.F_C, params[3]);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.F_T, params[4]);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.E_T, params[5]);
    model.getMaterialsList().get(i).setMaterialValues(FMBMCarreiraIngraffea.E_C, params[6]);

  }

}
