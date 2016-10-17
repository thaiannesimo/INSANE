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

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ThinPlateElementQuadrilateral;

/**
 * A class representing shape referring to the rectangular plate-bending element
 * nonconforming of four node developed by Melosh, Zienkiewicz and Cheung,
 * called MZC. Analytic version.
 * 
 * @author Roque Pitangueira, Samuel Silva Penna
 * @since 07/05/2008, last modified 24/08/2012
 */
public class AnalyticMZC extends MZC {

  private static final long serialVersionUID = 1L;

  /** {@inheritDoc} */
  @Override
  public Element getElement() {
    return new ThinPlateElementQuadrilateral();
  }
}
