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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;

/**
 * A class representing shape for flat shell element.
 * @author Samuel Silva Penna
 * @since 24/08/2012
 */
public class FlatShellRmCiQ4 extends Q4 implements Colocation, FlatShellShape {

  private static final long serialVersionUID = 1L;

  @Override
  public String getType() {
    return FlatShellRmCiQ4.class.getSimpleName();
  }

  @Override
  public Shape getBendingShapeFunction() {
    return new RmCiQ4();
  }

  @Override
  public Shape getMembraneShapeFunction() {
    return new Q4();
  }
  
  @Override

  public IMatrix getApt(double[] g, IMatrix cN) {
    IMatrix apt = new IMatrix(2, 8);

    double e = g[0];
    double n = g[1];

    apt.setElement(0, 0, (1 - n));
    apt.setElement(0, 4, (1 + n));
    apt.setElement(1, 3, (1 + e));
    apt.setElement(1, 7, (1 - e));

    apt.scale(0.5);

    return apt;
  }

  @Override

  public IMatrix samplingPoints() {
    IMatrix sp = new IMatrix(4, 2);

    sp.setElement(0, 1, -1);
    sp.setElement(1, 0, 1);
    sp.setElement(2, 1, 1);
    sp.setElement(3, 0, -1);

    return sp;
  }

}