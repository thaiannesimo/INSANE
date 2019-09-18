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

package br.ufmg.dees.insane.materialmedia.material;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.OnePointConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UCMSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMPseudoRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SLFOCMSODamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;

import java.util.ArrayList;

/**
 * A class representing MicroplaneMaterial.
 *
 * @author Flavio Fonseca, Roque Pitangueira, Jamile Fuina
 * @since September 2007, last modified June 2008
 */
public abstract class Concrete extends Material implements Damageable {

  private static final long serialVersionUID = 1L;

  /* The keys for the Map. */

  /** The Concrete Fck (MPa). */
  public static final String F_CK = "Fck";

  /** The Concrete Fc. */
  public static final String F_C = "Fc";

  /** The Concrete crushing limit. */
  public static final String E_C0 = "Ec0";

  /** The Concrete Fcm. */
  public static final String F_CM = "Fcm";

  /** The Concrete Ecm. */
  public static final String E_CM = "Ecm";

  /** The Concrete Dc1. */
  public static final String D_C1 = "Dc1";

  /** The Concrete Dcu. */
  public static final String D_CU = "Dcu";

  /** The initial modulus of elasticity of this Material. */
  public static final String E0 = "E0";

  /**
   * The deformation relative to maximum compression stress of this Material.
   */
  public static final String EPSILON_C = "EpsilonC";

  /** The modulus of Poisson of this Material. */
  public static final String POISSON = "POISSON";

  /** The factor of retention of this Material . */
  public static final String BETA = "BETA";

  /** The tension resistance limit of this Material . */
  public static final String F_T = "Ft";

  /** The tension resistance limit of this Material . */
  public static final String F_T_R1 = "Ftr1";

  /** The tension resistance limit of this Material . */
  public static final String F_T_R3 = "Ftr3";

  /** The tension resistance limit of this Material . */
  public static final String L_C_S = "lcs";
  
  /** The strain associated with tension Ftr1. */
  public static final String E_T_R1 = "Etr1";

  /** The strain associated with tension Ftr3. */
  public static final String E_T_R3 = "Etr3";

  /** The fracture energy of this Material . */
  public static final String GF = "gf";

  /**
   * The modulus of elasticity of compression descending branch of this
   * Material.
   */
  public static final String E_S = "Es";

  /** The Ec of this Material. */
  public static final String E_C = "ec";

  /** The Et of this Material. */
  public static final String E_T = "et";

  @Override
  public double getDamage(double eps) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public double getInelasticModulus(double eps) {
    throw new UnsupportedOperationException("This is not a valid parameter!");
  }

  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof OnePointConstModel) {
      return true;
    }
    if (a instanceof UCMSingleLoadingFunction) {
      if (!(((UCMSingleLoadingFunction) a).getFilter() instanceof IsotropicConstitutiveModelFilter)
          && !(((UCMSingleLoadingFunction) a).getFilter() instanceof ElastoPlasticConstitutiveModelFilter)
          && !(((UCMSingleLoadingFunction) a).getFilter() instanceof SLFOCMPseudoRankine)
          && !(((UCMSingleLoadingFunction) a).getFilter() instanceof SLFOCMSODamageDeBorstFilter)) {
        return true;
      }
    }
    return false;
  }

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new OnePointConstModel());
    return al;
  }
}
