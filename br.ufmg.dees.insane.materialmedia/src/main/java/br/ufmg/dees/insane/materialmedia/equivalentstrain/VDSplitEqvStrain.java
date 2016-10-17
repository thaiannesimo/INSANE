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

package br.ufmg.dees.insane.materialmedia.equivalentstrain;

import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This abstract class represents the Equivalent Strain with a V-D Split.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 01/08/2012
 * @version 15/09/2013, last modified September 2013.
 */
public abstract class VDSplitEqvStrain extends EquivalentStrain implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs one null VDSplitEqvStrain.
   */
  public VDSplitEqvStrain() {
  }

  /**
   * This method return the derived of Equivalent Strain in relation the Ev.
   * 
   * @param splitStrain The Strain IVector.
   * @param mat The material.
   * @param cv The Constitutive Variables.
   * @return The derived of Equivalent Strain in relation the Ev.
   */
  public abstract double getDerEqvStrainEv(IVector splitStrain, Material mat, HashMap<Object, Object> cv);

  /**
   * This method return the derived of Equivalent Strain in relation the Ed.
   * 
   * @param splitStrain The Strain IVector.
   * @param mat The material.
   * @param cv The Constitutive Variables.
   * @return The derived of Equivalent Strain in relation the Ed.
   */
  public abstract Tensor getDerEqvStrainEd(IVector splitStrain, Material mat, HashMap<Object, Object> cv);
}