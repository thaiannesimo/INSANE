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
import br.ufmg.dees.insane.model.femmodel.shape.H20;
import br.ufmg.dees.insane.model.femmodel.shape.H8;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra10;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra4;

/**
 * A class representing a distributed value.<br>
 * @author Guilherme Botelho, Roque Pitangueira
 * @since July 2015
 */
public class ElementVolumeTemperatureVariationValue extends ElementValue implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new ElementValue.
   */
  public ElementVolumeTemperatureVariationValue() {
    super();
  }

  /**
   * Constructs a new ElementValue as a copy of the given one.
   * @param el the ElementValue to be copied
   */
  public ElementVolumeTemperatureVariationValue(ElementValue el) {
    super(el);
    this.initShape();
  }

  /**
   * Constructs a new ElementValue from an ElementLoad.
   * @param el the ElementLoad to be copied.
   */
  public ElementVolumeTemperatureVariationValue(ElementLoad el) {
    super(el);
    this.initShape();
  }

  /**
   * Return the shape for line values.
   */
  public void initShape() {
    switch (this.getNumberOfValues()) {
      case 4:
        this.setShape(new Tetra4());
        break;
      case 8:
        this.setShape(new H8());
        break;
      case 10:
        this.setShape(new Tetra10());
        break;
      case 20:
        this.setShape(new H20());
        break;
      default:
        break;
    }
  }

  @Override
  public String getBoundaryElementType(String modelLabel) {
    String elementRestType = "";

    if (modelLabel.equalsIgnoreCase("MfreeModel")) {
      elementRestType = "ParametricElement.HexahedralCell";
    } else if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
      elementRestType = "ParametricElement.HpCloudHexahedralCell";
    }
    return elementRestType;
  }

  @Override
  public String getBoundaryElementAnalysisModelLabel(String modelLabel, int dominion) {
    String elementRestAnalysisModelLabel = "";

    if (modelLabel.equalsIgnoreCase("MfreeModel")) {
      elementRestAnalysisModelLabel = "SolidMfree";
    } else if (modelLabel.equalsIgnoreCase("MHpCloudModel")) {
      elementRestAnalysisModelLabel = "HpCloudSolid";
    }

    return elementRestAnalysisModelLabel;
  }

}