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

package br.ufmg.dees.insane.parser.parservalues;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.scalarfunction.IValue;

import java.util.ArrayList;

/**
 * The class parser area element values from information of an element to an
 * array of double that was obtained from a mapping based on a shape function.
 * 
 * @author Samuel Silva Penna & Roque Pitangueira
 * @since October 2007
 *
 */
public class ParserElementPontualValue extends ParserElementValue {

  private ArrayList<PointLoad> elementLoadList;

  /**
   * The Constructor method for this class.
   * 
   * @param elementLoadList The list of element loads.
   */
  public ParserElementPontualValue(ArrayList<PointLoad> elementLoadList) {
    this.elementLoadList = elementLoadList;
    this.setElementValues(Element.POINT_DUAL_VARIABLE);
  }

  /**
   * The call the method getValue() to compute values of each element.
   * 
   * @return an array of IValues.
   */
  public ArrayList<IValue> computeValues() {
    ArrayList<IValue> values = new ArrayList<IValue>();
    for (int l = 0; l < elementLoadList.size(); l++) {
      PointLoad pointload = elementLoadList.get(l);
      for (int k = 0; k < pointload.getSize(); k++) {
        IPoint3d p = pointload.getCoord();
        p = transformToGlobal(p);
        double v = pointload.getLoad(k);
        if (isValid(v)) {
          IValue value = new IValue.PontualValue(this.getDoflabels().getStringPointValue(k), p, v);
          values.add(value);
        }
      }
    }
    return values;
  }

  /**
   * The method return valid values. A valid value is a value greater than the
   * tolerance.
   * 
   * @param v the value to be checked.
   * @return true or false
   */
  private boolean isValid(double v) {
    double tol = 0.000000000000001;
    if (Math.abs(v) > tol) {
      return true;
    }
    return false;
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<Double> getValues(Shape shape, IVector values) {
    return null;
  }
}
