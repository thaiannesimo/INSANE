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

import br.ufmg.dees.insane.util.weightfunction.WeightFunction;

/**
 * A class representing an Influence Domain's geometry.
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified September 2009
 */

public abstract class Geometry {

  /**
   * The influence domain's dimension.
   */
  private int domain = 1;

  /**
   * Returns the influence domain's dimension.
   * @return the influence domain's dimension.
   */
  public int getDomain() {
    return this.domain;
  }

  /**
   * Sets the influence domain's dimension.
   * @param d The influence domain's dimension.
   */
  public void setDomain(int d) {
    this.domain = d;
  }

  /**
   * The weight function.
   */
  private WeightFunction wf;

  public void setWeightFunction(WeightFunction weightFunction) {
    this.wf = weightFunction;
  }

  public WeightFunction getWeightFunction() {
    return this.wf;
  }

  /**
   * Gets alpha, the scaling parameter.
   * @return alpha the scaling parameter.
   */

  public double getAlpha() {
    return this.wf.getAlpha();
  }

}