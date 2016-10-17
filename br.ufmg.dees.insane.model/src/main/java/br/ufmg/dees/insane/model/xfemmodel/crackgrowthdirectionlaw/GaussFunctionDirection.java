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

package br.ufmg.dees.insane.model.xfemmodel.crackgrowthdirectionlaw;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * @author Kelson Wolff
 * 
 */
public class GaussFunctionDirection extends NonLocalPrincipalStressDirection {

  private static final long serialVersionUID = 1L;

  /**
   * 
   */
  public GaussFunctionDirection() {
    // TODO Auto-generated constructor stub
  }

  /** {@inheritDoc} */
  public double getWeightedFunction(IVector gaussPoint, IPoint3d crackTipPoint) {

    double x = gaussPoint.getElement(0);
    double y = gaussPoint.getElement(1);
    double z = 0.0;
    IPoint3d gPoint = new IPoint3d(x, y, z);
    double r = crackTipPoint.distance(gPoint);
    // double w = (1.0 / (l * Math.sqrt(2.0*(Math.PI)))) *
    // (Math.exp(-1.0*((Math.pow(r,2.0))/(2.0*(Math.pow(l,2.0))))));
    // double w =
    // (Math.exp(-1.0*((Math.pow(r,2.0))/(2.0*(Math.pow(this.getDeclineL(),2.0))))));
    double w = (1.0 / (Math.pow((2.0 * Math.PI), (3.0 / 2.0)) * Math.pow(this.getDeclineL(), 3.0)))
        * (Math.exp(-1.0 * ((Math.pow(r, 2.0)) / (2.0 * (Math.pow(this.getDeclineL(), 2.0))))));
    return w;
  }

}
