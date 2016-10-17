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

package br.ufmg.dees.insane.model.femmodel.load;

import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.loads.PointLoad;

import java.util.ListIterator;

/**
 * A class to obtain the equivalent nodal values associated with temperature
 * variation prescribed in a volume of an element.
 * 
 * @author Guilherme Botelho, Roque Pitangueira
 * @since July 2015
 *
 */
public class VolumeTemperatureVariationEquivalentNodalValue extends TemperatureVariationEquivalentNodalValue {
  /**
   * The constructor.
   * 
   * @param element The element that contains the prescribed dual value
   * @param load The dual value prescribed in a volume of the element
   */
  public VolumeTemperatureVariationEquivalentNodalValue(Element element, ElementLoad load) {
    super(element, load);
  }

  /** {@inheritDoc} */
  @Override
  public double getTransformationFactor(double[] naturalCoords) {

    PointLoad pf;
    IMatrix dL;
    IMatrix cN = new IMatrix(this.getElmLoad().getPointLoadsList().size(), 3);
    IMatrix jacob = new IMatrix(3, 3);

    ListIterator<PointLoad> pfs = this.getElmLoad().getPointLoadsList().listIterator();
    int i = 0;
    while (pfs.hasNext()) {
      pf = pfs.next();
      cN.setElement(i, 0, ((pf.getCoord()).getX()));
      cN.setElement(i, 1, ((pf.getCoord()).getY()));
      cN.setElement(i, 2, ((pf.getCoord()).getZ()));
      i++;
    }
    dL = (this.getElmLoad().getShape()).getDerivedShapeFunction(naturalCoords, null);
    jacob.mul(dL, cN);

    return (jacob.determinantLU());
  }

}
