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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.UcmSingleLoadingFunction;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.IsotropicConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmPseudoRankine;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.SlfoCmSoDamageDeBorstFilter;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.filter.elastoplasticmodels.ElastoPlasticConstitutiveModelFilter;
import br.ufmg.dees.insane.materialmedia.material.inelasticlaw.Damageable;

import java.util.ArrayList;

/**
 * A class representing Steel Material.
 * @author Jamile Fuina, Samuel Silva Penna
 * @since 12/06/2008, last modified may 2019
 */
public abstract class Steel extends Material implements Damageable {

  private static final long serialVersionUID = 1L;
  /** The yielding stress of this Material. */
  public static final String YIELDING = "YIELDING";
  public static final String HARDENING = "HARDENING";
  public static final String EPSILON_MAX = "EPSILON_MAX";
  

  @Override
  public abstract double getDamage(double eps);

  @Override
  public abstract double getInelasticModulus(double eps);

  @Override
  public ArrayList<ConstitutiveModel> getConstitutiveModels() {
    ArrayList<ConstitutiveModel> al = new ArrayList<ConstitutiveModel>();
    al.add(new OnePointConstModel());
    return al;
  }

  @Override
  public boolean isCombinable(ConstitutiveModel a, AnalysisModel am) {
    if (a instanceof OnePointConstModel) {
      return true;
    }
    if (a instanceof UcmSingleLoadingFunction) {
      if (!(((UcmSingleLoadingFunction) a).getFilter() instanceof IsotropicConstitutiveModelFilter) && !(((UcmSingleLoadingFunction) a).getFilter() instanceof ElastoPlasticConstitutiveModelFilter)
          && !(((UcmSingleLoadingFunction) a).getFilter() instanceof SlfoCmPseudoRankine) && !(((UcmSingleLoadingFunction) a).getFilter() instanceof SlfoCmSoDamageDeBorstFilter)) {
        return true;
      }
    }
    return false;
  }

}