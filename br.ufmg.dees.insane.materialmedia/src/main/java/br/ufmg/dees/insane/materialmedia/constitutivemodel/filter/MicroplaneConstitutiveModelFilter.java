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
import br.ufmg.dees.insane.materialmedia.equivalentstrain.EquivalentStrain;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents a Microplane Constitutive Model Filter.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 19/07/2012
 * @version 15/09/2013, last modified September 2013.
 */
public abstract class MicroplaneConstitutiveModelFilter extends UnifiedConstitutiveModelFilter implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The secant material properties. */
  public static final String SDAMAGE = "SDAMAGE";

  /** The tangent material properties. */
  public static final String TDAMAGE = "TDAMAGE";

  /** The Stress Vector of a microplane. */
  public static final String STRESS = "STRESS";

  /** The Strain Vector of a microplane. */
  public static final String STRAINS = "STRAINS";

  /** The Equivalent Strain of a microplane. */
  private EquivalentStrain equivalentStrain;

  /**
   * Constructs one null MicroplaneConstitutiveModelFilter.
   */
  public MicroplaneConstitutiveModelFilter() {
  }

  /**
   * Returns the Equivalent Strain of this filter.
   * 
   * @return The EquivalentStrain of this filter.
   */
  public EquivalentStrain getEquivalentStrain() {
    return equivalentStrain;
  }

  /**
   * Sets the Equivalent Strain of this filter.
   * 
   * @param equivalentStrain The EquivalentStrain of this filter.
   */
  public void setEquivalentStrain(EquivalentStrain equivalentStrain) {
    this.equivalentStrain = equivalentStrain;
  }

  /**
   * This method split the Strain Tensor, and throws the exception, if
   * necessary.
   * 
   * @param cpm The Continuous Point Model.
   * @param strainTensor The Second Order Strain Tensor.
   * @param cv Constitutive Variables.
   * @return splitStrain Returns the split of the Strain Tensor.
   * @throws Exception - An Exception can be thrown.
   */
  public abstract IVector getSplitStrain(Tensor strainTensor, ContinuousPointModel cpm, HashMap<Object, Object> cv)
      throws Exception;
}