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
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.shape.NCSTriangular;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;

/**
 * The class parser area element values from information of an element to an
 * array of double that was obtained from a mapping based on a shape function.
 * 
 * @author Samuel Silva Penna & Roque Pitangueira
 * @since October 2007
 *
 */
public class ParserElementAreaValue extends ParserElementValue {

  /**
   * The Constructor method for this class.
   * 
   * @param elementLoadList The list of element loads.
   */
  public ParserElementAreaValue(ArrayList<ElementLoad> elementLoadList) {
    super(elementLoadList);
    this.setElementValues(Element.AREA_DUAL_VARIABLE);
  }

  /** {@inheritDoc} */
  @Override
  public ArrayList<Double> getValues(Shape shape, IVector values) {
    ArrayList<Double> result = new ArrayList<Double>();
    if (shape instanceof NCSTriangular) {
      double delta1 = 0.1;
      double delta2 = 0.1;
      double qsi = 1.0;
      double eta = 0.0;
      while (qsi > 0) {
        while (eta < 1 - qsi) {
          double[] nC = { qsi, eta };
          result.add(computeValue(shape, values, nC));
          eta += delta2;
        }
        qsi -= delta1;
        eta = 0;
      }
    } else {
      double delta1 = 0.2;
      double delta2 = 0.2;
      double qsi = -1.0;
      double eta = -1.0;
      for (int i = 0; i < 11; i++) {
        for (int j = 0; j < 11; j++) {
          double[] nC = { qsi, eta };
          result.add(computeValue(shape, values, nC));
          eta += delta2;
        }
        qsi += delta1;
        eta = -1.0;
      }
    }
    return result;
  }
}
