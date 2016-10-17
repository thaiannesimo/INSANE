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

import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This abstract class represents the Equivalent Strain.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 26/07/2012
 * @version 15/09/2013, last modified September 2013.
 */
public abstract class EquivalentStrain implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs one null EquivalentStrain.
   */
  public EquivalentStrain() {
  }

  /**
   * This method return the value of the Equivalent Strain.
   * 
   * @param splitStrain The Strain Tensor.
   * @param mat The material.
   * @param cv The Constitutive Variables.
   * @return The value of the Equivalent Strain.
   */
  public abstract double getEquivalentStrain(IVector splitStrain, Material mat, HashMap<Object, Object> cv);

  /**
   * This method is a factory of the Equivalent Strain.
   * 
   * @param s an string Identifying an Equivalent Strain.
   * @return a instance of an specified Equivalent Strain.
   */
  public static EquivalentStrain createInstance(String s) {
    // Creating a instance of a Equivalent Strain.
    EquivalentStrain eqvStrain = null;
    if (s.equals(JuVDEquivStrain.class.getSimpleName())) {
      eqvStrain = new JuVDEquivStrain();
    }
    if (s.equals(LemaitreVDEquivStrain.class.getSimpleName())) {
      eqvStrain = new LemaitreVDEquivStrain();
    }
    if (s.equals(MazarsVDEquivStrain.class.getSimpleName())) {
      eqvStrain = new MazarsVDEquivStrain();
    }
    if (s.equals(SimoJuVDEquivStrain.class.getSimpleName())) {
      eqvStrain = new SimoJuVDEquivStrain();
    }
    if (s.equals(ThermodynamicVDEquivStrain.class.getSimpleName())) {
      eqvStrain = new ThermodynamicVDEquivStrain();
    }
    if (s.equals(VreeVDEquivStrain.class.getSimpleName())) {
      eqvStrain = new VreeVDEquivStrain();
    }
    return eqvStrain;
  }
}