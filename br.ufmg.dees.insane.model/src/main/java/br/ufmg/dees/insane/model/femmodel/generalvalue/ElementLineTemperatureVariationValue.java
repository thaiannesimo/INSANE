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
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.L4;

/**
 * A class representing a distributed value.<br>
 * @author Guilherme Botelho, Roque Pitangueira
 * @since July 2015
 */
public class ElementLineTemperatureVariationValue extends ElementValue implements java.io.Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * Constructs a new ElementValue.
   */
  public ElementLineTemperatureVariationValue() {
    super();
  }

  /**
   * Constructs a new ElementValue as a copy of the given one.
   * @param el the ElementValue to be copied
   */
  public ElementLineTemperatureVariationValue(ElementValue el) {
    super(el);
    this.initShape();
  }

  /**
   * Constructs a new ElementValue from an ElementLoad.
   * @param el the ElementLoad to be copied.
   */
  public ElementLineTemperatureVariationValue(ElementLoad el) {
    super(el);
    this.initShape();
  }

  /**
   * Return the shape for line values.
   */
  public void initShape() {
    switch (this.getPointValuesList().size()) {
      case 2:
        this.setShape(new L2());
        break;
      case 3:
        this.setShape(new L3());
        break;
      case 4:
        this.setShape(new L4());
        break;
      default:
        break;
    }
  }

  @Override
  public String getBoundaryElementType(String modelLabel) {
    String elementRestType = "";

    if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
      elementRestType = "ParametricElement.HpBarCell";

    } else if (modelLabel.equalsIgnoreCase("MfreeModel")) {
      elementRestType = "ParametricElement.BarCell";
    }

    return elementRestType;
  }

  @Override
  public String getBoundaryElementAnalysisModelLabel(String modelLabel, int dominion) {
    String elementRestAnalysisModelLabel = "";

    if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
      switch (dominion) {
        case 1:
          elementRestAnalysisModelLabel = "Line_1D";
          break;
        case 2:
          elementRestAnalysisModelLabel = "Line_2D";
          break;
        case 3:
          elementRestAnalysisModelLabel = "Line_3D";
          break;
        default:
          break;
      }

    } else if (modelLabel.equalsIgnoreCase("MfreeModel")) {
      switch (dominion) {
        case 1:
          elementRestAnalysisModelLabel = "Line_1D";
          break;
        case 2:
          elementRestAnalysisModelLabel = "Line_2D";
          break;
        case 3:
          elementRestAnalysisModelLabel = "Line_3D";
          break;
        default:
          break;
      }
    }

    return elementRestAnalysisModelLabel;
  }

}