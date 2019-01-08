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

package br.ufmg.dees.insane.model.femmodel.generalvalue;

import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;

/**
 * A class representing a distributed value.<br>
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since January, 2019
 */
public class ElementTemperatureVariationValue extends ElementInitialStrainValue {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new ElementValue.
   */
  public ElementTemperatureVariationValue() {
    super();
  }

  /**
   * Constructs a new ElementValue as a copy of the given one.
   * @param el the ElementValue to be copied
   */
  public ElementTemperatureVariationValue(ElementValue el) {
    super(el);
  }

  /**
   * Constructs a new ElementValue from an ElementLoad.
   * @param el the ElementLoad to be copied.
   */
  public ElementTemperatureVariationValue(ElementLoad el) {
    super(el);
  }
}
