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
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

import java.io.Serializable;
import java.util.HashMap;

/**
 * This class represents the Mazars's Equivalent Strain.
 * 
 * @author Anderson Renato Vobornik Wolenski, Samuel Penna, Roque Pitangueira
 * @since 18/08/2012
 * @version 15/09/2013, last modified September 2013.
 */
public class MazarsVDEquivStrain extends VDSplitEqvStrain implements Serializable {

  private static final long serialVersionUID = 1L;

  /** The value of used zero to verify the loading. */
  private final double zero = 1.0e-10;

  /**
   * Constructs one null MazarsEquivalentStrain for Constitutive Model based in
   * Equivalent Strains.
   */
  public MazarsVDEquivStrain() {
  }

  /** {@inheritDoc} */
  public double getEquivalentStrain(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    double eV = splitStrain.getElement(0);
    double aux0 = 0.0;
    double aux1 = 0.0;
    if (eV > this.zero) {
      aux0 = (27.0 * eV * eV);
    } else {
      aux0 = 0.0;
    }
    Tensor eD = new Tensor(1);
    eD.setValue(1, splitStrain.getElement(1));
    eD.setValue(2, splitStrain.getElement(2));
    eD.setValue(3, splitStrain.getElement(3));
    double tEd = (eD.iDOTi(eD)).getValue();
    if (tEd > this.zero) {
      aux1 = (6.0 * tEd);
    } else {
      aux1 = 0.0;
    }
    double aux2 = Math.sqrt(aux0 + aux1);
    return aux2;
  }

  /** {@inheritDoc} */
  public double getDerEqvStrainEv(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    double eV = splitStrain.getElement(0);
    double aux2 = 0.0;
    if (eV > this.zero) {
      double aux0 = (27.0 * eV);
      double aux1 = this.getEquivalentStrain(splitStrain, mat, cv);
      aux2 = aux0 / aux1;
    } else {
      aux2 = 0.0;
    }
    return aux2;
  }

  /** {@inheritDoc} */
  public Tensor getDerEqvStrainEd(IVector splitStrain, Material mat, HashMap<Object, Object> cv) {
    Tensor eD = new Tensor(1);
    eD.setValue(1, splitStrain.getElement(1));
    eD.setValue(2, splitStrain.getElement(2));
    eD.setValue(3, splitStrain.getElement(3));
    double tEd = (eD.iDOTi(eD)).getValue();
    Tensor aux2 = new Tensor(1);
    if (tEd > this.zero) {
      Tensor aux0 = eD.scale(6.0);
      double aux1 = this.getEquivalentStrain(splitStrain, mat, cv);
      aux2 = aux0.scale(1.0 / aux1);
    } else {
      aux2.setZero();
    }
    return aux2;
  }
}