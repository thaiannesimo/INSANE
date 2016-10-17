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

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.DoublePointValues;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class to obtain the equivalent nodal values associated with a dual value
 * prescribed in point of an element.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 *
 */
public class PointEquivalentNodalGeneralValue extends EquivalentNodalGeneralValue {

  private final PointValue value;

  /**
   * The Constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param value The dual value prescribed in a point of the element
   */
  public PointEquivalentNodalGeneralValue(Element element, PointValue value) {
    super(element, null);
    this.value = value;
  }

  /** {@inheritDoc} */
  @Override
  public IVector getEquivalentNodalValues() {
    double[] rst = this.getElement().getNaturalCoords(value.getCoord()).getCoords(); // natural
                                                                                     // coordinates
                                                                                     // in
                                                                                     // the
                                                                                     // parent
                                                                                     // element
                                                                                     // system
    IMatrix n = this.getStateVariableFunctionMatrix(rst);
    IVector p = getValue();
    n.transpose();
    return n.mul(p);
  }

  /**
   * Putting the double values into a vector.
   * 
   * @return vector
   */
  private IVector getValue() {
    DoublePointValues valueArray = this.value.getValues();
    IVector p = new IVector(valueArray.getSize());
    for (int j = 0; j < valueArray.getSize(); j++) {
      p.setElement(j, valueArray.getDoublePointValue(j));
    }
    return p;
  }

}
