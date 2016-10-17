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

package br.ufmg.dees.insane.model.mfreemodel.influencedomain;

import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing an Influence Domain geometry.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified September 2009
 */

public class Circle extends Radial {

  private static final double ZERO = 1.0e-15;

  /**
   * Default constructor for a unit circle also setting its domain dimension.
   */
  public Circle() {
    setRadius(1.0);
    setDomain(2);
  }

  /**
   * Constructs a circle also setting its domain dimension.
   * 
   * @param r radius.
   */
  public Circle(double r) {
    setRadius(r);
    setDomain(2);
  }

  /** {@inheritDoc} */
  public boolean isInside(IPoint3d x, IPoint3d center) {
    double ax = x.getX() - center.getX();
    double ay = x.getY() - center.getY();
    // double b = ((ax * ax) + (ay * ay) - (getRadius() * getRadius()));
    // return (b <= ZERO);
    return (((ax * ax) + (ay * ay) - (getRadius() * getRadius())) <= ZERO);
    // return ((x.distanceSquared(center) - (getRadius() * getRadius())) <=
    // ZERO);
  }
}
