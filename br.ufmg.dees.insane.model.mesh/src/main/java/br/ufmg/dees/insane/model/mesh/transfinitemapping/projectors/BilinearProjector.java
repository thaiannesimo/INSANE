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
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel
 *         Silva Penna.
 * @since September, 2014.
 */
public class BilinearProjector extends Projector {

  private IPoint3d[] psi1;
  private IPoint3d[] psi2;
  private IPoint3d[] eta1;
  private IPoint3d[] eta2;
  private int h;
  private int t;

  /**
   * The constructor.
   * 
   * @param c1 The curve 1.
   * @param d1 The values that define the division ratio.
   * @param c2 The curve 2.
   * @param d2 The values that define the division ratio.
   * @param c3 The curve 3.
   * @param d3 The values that define the division ratio.
   * @param c4 The curve 4.
   * @param d4 The values that define the division ratio.
   * @param h The number of horizontal divisions.
   * @param t The number of horizontal divisions.
   */
  public BilinearProjector(Curve c1, double[] d1, Curve c2, double[] d2, Curve c3, double[] d3, Curve c4, double[] d4,
      int h, int t) {
    super();
    c1.setVariableDiscrete(h, d1[0], d1[1]);
    c2.setVariableDiscrete(t, d2[0], d2[1]);
    c3.setVariableDiscrete(h, d3[0], d3[1]);
    c4.setVariableDiscrete(t, d4[0], d4[1]);

    // c1.setNParts(h);
    // c2.setNParts(t);
    // c3.setNParts(h);
    // c4.setNParts(t);

    this.h = h;
    this.t = t;
    this.psi1 = c1.getDiscrete();
    this.eta2 = c2.getDiscrete();
    this.psi2 = c3.getDiscrete();
    this.eta1 = c4.getDiscrete();

  }

  /** {@inheritDoc} */
  @Override
  public IPoint3d project(int i, int j) {
    double u = ((double) i) / h;
    double v = ((double) j) / t;
    double x = (1 - v) * psi1[i].getX() + (v) * psi2[h - i].getX() + (1 - u) * eta1[t - j].getX() + (u) * eta2[j].getX()
        - (1 - u) * (1 - v) * psi1[0].getX() - (1 - u) * (v) * eta1[0].getX() - (u) * (v) * psi2[0].getX()
        - (u) * (1 - v) * eta2[0].getX();
    double y = (1 - v) * psi1[i].getY() + (v) * psi2[h - i].getY() + (1 - u) * eta1[t - j].getY() + (u) * eta2[j].getY()
        - (1 - u) * (1 - v) * psi1[0].getY() - (1 - u) * (v) * eta1[0].getY() - (u) * (v) * psi2[0].getY()
        - (u) * (1 - v) * eta2[0].getY();
    double z = (1 - v) * psi1[i].getZ() + (v) * psi2[h - i].getZ() + (1 - u) * eta1[t - j].getZ() + (u) * eta2[j].getZ()
        - (1 - u) * (1 - v) * psi1[0].getZ() - (1 - u) * (v) * eta1[0].getZ() - (u) * (v) * psi2[0].getZ()
        - (u) * (1 - v) * eta2[0].getZ();

    IPoint3d node = new IPoint3d(x, y, z);
    return node;
  }

}
