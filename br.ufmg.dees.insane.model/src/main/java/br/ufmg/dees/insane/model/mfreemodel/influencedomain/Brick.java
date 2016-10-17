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

/**
 * A class representing an Influence Domain geometry.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified September 2009
 */

public class Brick extends Tensorial {

  /**
   * Default constructor for a unit brick also setting its domain dimension.
   */
  public Brick() {
    // System.out.println("Brick default constructor");
    setSideX(1.0);
    setSideY(1.0);
    setSideZ(1.0);
    setDomain(3);
  }

  /**
   * Constructs a brick also setting its domain dimension.
   * 
   * @param sideX x-axis half length.
   * @param sideY y-axis half length.
   * @param sideZ z-axis half length.
   */
  public Brick(double sideX, double sideY, double sideZ) {
    // System.out.println("Brick constructor");
    setSideX(sideX);
    setSideY(sideY);
    setSideZ(sideZ);
    setDomain(3);
  }

  /** {@inheritDoc} */
  @Override
  public double getSideZ() {
    return getSide(2);
  }

  /** {@inheritDoc} */
  @Override
  public void setSideZ(double sideZ) {
    setSide(2, sideZ);
  }

}
