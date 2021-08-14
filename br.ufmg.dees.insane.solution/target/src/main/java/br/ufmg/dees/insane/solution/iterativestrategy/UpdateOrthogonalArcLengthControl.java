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

package br.ufmg.dees.insane.solution.iterativestrategy;

import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class defining an Update Orthogonal Arc Length Control.
 * @author Jamile Fuina, Roque Pitangueira, Samuel Penna
 * @since July 2005
 */
public class UpdateOrthogonalArcLengthControl extends ArcLengthControl {

  private static final long serialVersionUID = 1L;

  /**
   * Constructor method.
   */
  public UpdateOrthogonalArcLengthControl() {
  }

  /**
   * Constructor.
   * @param loadFactor load factor
   */
  public UpdateOrthogonalArcLengthControl(double loadFactor) {
    super(loadFactor);
  }

  @Override
  public double getCorrector() throws Exception {
    IVector xq = this.getStep().getDxq();
    IVector xp = this.getStep().getDxp();
    int n = xp.getSize();
    this.setLambda(-this.getIncX().dot(xq) / this.getIncX().dot(xp));
    IVector aux2 = new IVector(n);
    IVector aux3 = new IVector(n);
    aux2.scale(this.getLambda(), xp);
    aux3.add(aux2, xq);
    this.getIncX().add(this.getIncX(), aux3);
    this.getStepIncX().add(this.getStep().getDx());
    return this.getLambda();
  }

}