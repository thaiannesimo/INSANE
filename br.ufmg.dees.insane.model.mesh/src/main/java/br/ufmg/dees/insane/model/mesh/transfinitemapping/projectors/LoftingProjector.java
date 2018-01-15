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

package br.ufmg.dees.insane.model.mesh.transfinitemapping.projectors;

import br.ufmg.dees.insane.util.geometry.Curve;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * LoftingProjector class.
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since September, 2014.
 */
public class LoftingProjector extends Projector {

  private IPoint3d[] psi1;
  private IPoint3d[] psi2;
  private int t;

  /**
   * Constructor.
   * @param c1 curve 1
   * @param c2 curve 2
   * @param h h
   * @param t t
   */
  public LoftingProjector(Curve c1, Curve c2, int h, int t) {
    super();
    c1.setNParts(h);
    c2.setNParts(h);
    this.t = t;
    this.psi1 = c1.getDiscrete();
    this.psi2 = c2.getDiscrete();

  }

  @Override
  public IPoint3d project(int i, int j) {
    // double u = ((double) i) / h;
    double v = ((double) j) / t;
    double x = (1 - v) * psi1[i].getX() + (v) * psi2[i].getX();
    double y = (1 - v) * psi1[i].getY() + (v) * psi2[i].getY();
    double z = (1 - v) * psi1[i].getX() + (v) * psi2[i].getX();

    IPoint3d node = new IPoint3d(x, y, z);
    return node;
  }

}
