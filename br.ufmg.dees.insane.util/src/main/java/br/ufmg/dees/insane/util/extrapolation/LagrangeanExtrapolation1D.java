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

package br.ufmg.dees.insane.util.extrapolation;

import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

import java.util.ArrayList;

/**
 * The class represents an extrapolation of values in one dimension.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since novenber 2006
 */
public class LagrangeanExtrapolation1D extends LagrangeanExtrapolation {

  /**
   * The default's constructor.
   */
  public LagrangeanExtrapolation1D() {

  }

  /**
   * Initializes the lagrangean extrapolation to it values and it coords.
   * 
   * @param natCoords
   *          natural coords
   * @param values
   *          values
   */
  public LagrangeanExtrapolation1D(ArrayList<INaturalCoords> natCoords, ArrayList<Double> values) {
    super(natCoords, values);
  }

  /** {@inheritDoc} */
  @Override
  protected IMatrix fiQsi(INaturalCoords p) {
    int num = this.getNaturalCoords().size();
    IMatrix fiQsi = new IMatrix(1, num);
    for (int i = 0; i < num; i++) {
      fiQsi.setElement(0, i, Math.pow(p.getCsi1(), i));
    }
    return fiQsi;
  }

  /** {@inheritDoc} */
  @Override
  protected IMatrix fi(INaturalCoords p) {
    IMatrix fi = fiQsi(p);
    return fi;
  }

}
