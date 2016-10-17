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

/**
 * A class representing shape for flat shell element.
 * 
 * @author Samuel Silva Penna
 * @since 24/08/2012
 */
public class FlatShellRMCIQ4 extends Q4 implements FlatShellShape {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  public String getType() {
    return FlatShellRMCIQ4.class.getSimpleName();
  }

  /**
   * @see br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape#getBendingShapeFunction()
   * @return shape.
   */
  public Shape getBendingShapeFunction() {
    return new RMCIQ4();
  }

  /**
   * @see br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape#getBendingShapeFunction()
   * @return shape.
   */
  public Shape getMembraneShapeFunction() {
    return new Q4();
  }
}
