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
import br.ufmg.dees.insane.model.femmodel.shape.L1;
import br.ufmg.dees.insane.model.femmodel.shape.L2;
import br.ufmg.dees.insane.model.femmodel.shape.L3;
import br.ufmg.dees.insane.model.femmodel.shape.L4;
import br.ufmg.dees.insane.model.femmodel.shape.Q16;
import br.ufmg.dees.insane.model.femmodel.shape.Q4;
import br.ufmg.dees.insane.model.femmodel.shape.Q8;
import br.ufmg.dees.insane.model.femmodel.shape.Q9;
import br.ufmg.dees.insane.model.femmodel.shape.T10;
import br.ufmg.dees.insane.model.femmodel.shape.T3;
import br.ufmg.dees.insane.model.femmodel.shape.T6;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra10;
import br.ufmg.dees.insane.model.femmodel.shape.Tetra4;

/**
 * A class representing a distributed value.<br>
 * @author Guilherme Botelho, Roque Pitangueira, Rodrigo Peixoto
 * @since January, 2019
 */
public class ElementInitialStrainValue extends ElementValue {


  private static final long serialVersionUID = 1L;
  
  /** The load factor multiplier to scale this element load*/
  protected double loadFactor;
  
  /** The geometric dominion of this element load*/
  protected int geometricDominion;

  public int getGeometricDominion() {
    return geometricDominion;
  }

  
  
  public double getLoadFactor() {
    return loadFactor;
  }



  public void setLoadFactor(double loadFactor) {
    this.loadFactor = loadFactor;
  }



  public void setGeometricDominion(int geometricDominion) {
    this.geometricDominion = geometricDominion;
    this.initShape();
  }

  /**
   * Constructs a new ElementValue.
   */
  public ElementInitialStrainValue() {
    super();
  }

  /**
   * Constructs a new ElementValue as a copy of the given one.
   * @param el the ElementValue to be copied
   */
  public ElementInitialStrainValue(ElementValue el) {
    super(el);
    this.geometricDominion = ((ElementInitialStrainValue)el).getGeometricDominion();
    this.initShape();
  }

  /**
   * Constructs a new ElementValue from an ElementLoad.
   * @param el the ElementLoad to be copied.
   */
  public ElementInitialStrainValue(ElementLoad el) {
    super(el);
    this.geometricDominion = el.getGeometricDominion();
    this.initShape();
  }

  /**
   * Return the shape for line values.
   */
  public void initShape() {
    if (this.geometricDominion == 1) {
      switch (this.getNumberOfValues()) {
      case 1:
        this.setShape(new L1());
        break;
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
    } else if (this.geometricDominion == 2) {
      switch (this.getNumberOfValues()) {
      case 3:
        this.setShape(new T3());
        break;
      case 4:
        this.setShape(new Q4());
        break;
      case 6:
        this.setShape(new T6());
        break;
      case 8:
        this.setShape(new Q8());
        break;
      case 9:
        this.setShape(new Q9());
        break;
      case 10:
        this.setShape(new T10());
        break;
      case 11:
        this.setShape(new Q16());
        break;
      default:
        break;
      }
    } else if (this.geometricDominion == 3) {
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
  }

  @Override
  public String getBoundaryElementType(String modelLabel) {
    if (this.geometricDominion == 1) {
      String elementRestType = "";

      if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
        elementRestType = "ParametricElement.HpBarCell";

      } else if (modelLabel.equalsIgnoreCase("MfreeModel")) {
        elementRestType = "ParametricElement.BarCell";
      }
      return elementRestType;
    } else if (this.geometricDominion == 2) {
      String elementRestType = "";

      if (modelLabel.equalsIgnoreCase("MfreeModel")) {
        elementRestType = "ParametricElement.QuadrilateralCell";
      } else if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
        elementRestType = "ParametricElement.HpQuadrilateralCell";
      }
      return elementRestType;
    } else if (this.geometricDominion == 3) {
      String elementRestType = "";

      if (modelLabel.equalsIgnoreCase("MfreeModel")) {
        elementRestType = "ParametricElement.HexahedralCell";
      } else if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
        elementRestType = "ParametricElement.HpCloudHexahedralCell";
      }
      return elementRestType;
    } else {
      return null;
    }
    
    
  }

  @Override
  public String getBoundaryElementAnalysisModelLabel(String modelLabel, int dominion) {
    if (this.geometricDominion == 1) {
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
    } else if (this.geometricDominion == 2) {
      String elementRestAnalysisModelLabel = "";

      if (modelLabel.equalsIgnoreCase("MfreeModel")) {
        switch (dominion) {
          case 2:
            elementRestAnalysisModelLabel = "PlaneStressMfree";
            break;
          default:
            break;
        }
      } else if (modelLabel.equalsIgnoreCase("HpCloudModel")) {
        switch (dominion) {
          case 2:
            elementRestAnalysisModelLabel = "HpCloudPlaneStress";
            break;
          default:
            break;
        }
      }

      return elementRestAnalysisModelLabel;
    } else if (this.geometricDominion == 3) {
      String elementRestAnalysisModelLabel = "";

      if (modelLabel.equalsIgnoreCase("MfreeModel")) {
        elementRestAnalysisModelLabel = "SolidMfree";
      } else if (modelLabel.equalsIgnoreCase("MHpCloudModel")) {
        elementRestAnalysisModelLabel = "HpCloudSolid";
      }

      return elementRestAnalysisModelLabel;
    } else {
      return null;
    }
  }


}
