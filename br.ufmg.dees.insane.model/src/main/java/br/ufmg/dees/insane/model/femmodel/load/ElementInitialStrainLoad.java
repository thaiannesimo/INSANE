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

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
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
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

/**
 * A class representing a initial strain distributed load.<br>
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since January 2019
 */
public class ElementInitialStrainLoad extends ElementLoad {
  
  private static final long serialVersionUID = 1L;

  /** The load factor multiplier to scale this element load*/
  protected double loadFactor;
  
  /** The geometric dominion of this element load*/
  protected int geometricDominion;
  
  /**
   * Constructs a new ElementInitialStrainLoad
   */
  public ElementInitialStrainLoad() {
    super();
    this.loadFactor = 1.0;
  }
  
  /**
   * Constructs a new ElementInitialStrainLoad
   */
  public ElementInitialStrainLoad(int geometricDominion) {
    super();
    this.loadFactor = 1.0;
    this.geometricDominion = geometricDominion;
    this.initShape();
  }
  
  
  
  public int getGeometricDominion() {
    return geometricDominion;
  }

  public void setGeometricDominion(int geometricDominion) {
    this.geometricDominion = geometricDominion;
    this.initShape();
  }

  /**
   * Constructs a new ElementInitialStrainLoad as a copy of the given one.
   * @param el the ElementLoad to be copied
   */
  public ElementInitialStrainLoad(ElementLoad el) {
    super(el);    
    this.loadFactor = 1.0;
    this.geometricDominion = ((ElementInitialStrainLoad)el).getGeometricDominion();
    this.initShape();
  }
  
  

  /**
   * Returns the load factor
   * @return the load factor
   */
  public double getLoadFactor() {
    return loadFactor;
  }

  /**
   * Sets the load factor
   * @param the load factor
   */
  public void setLoadFactor(double loadFactor) {
    this.loadFactor = loadFactor;
  }

  /**
   * Returns the initial strain at the element's natural coordinate
   * @param naturalCoords The natural coordinate
   * @param e the load's parent element
   * @return
   */
  public IVector getInitialStrainAtElementNaturalCoordinate(double[] naturalCoords, Element e, Degeneration d) {
    IVector initialStrain = this.getLoadAtNaturalCoordinate(e, naturalCoords);
    initialStrain.scale(loadFactor);
    return initialStrain;
  }
  
  /**
   * Interpolates the loading values at the loading natural coordinate
   * @param naturalCoords The natural coordinates in the loading coordinates system.
   * @return The interpolated values
   */
  protected IVector getLoadAtNaturalCoordinate(Element e, double[] naturalCoords) {
    IVector loadFunction = (e.getShape()).getShapeFunction(naturalCoords, e.getCartesianNodalCoordsMatrix());
    int nloads = loadFunction.getSize();
    ArrayList<PointLoad> pointLoadList = this.getPointLoadsList();
    int nValues = pointLoadList.get(0).getSize();
    IVector interpolatedValues = new IVector(nValues);
    for (int i = 0; i < nValues; i++) { // for all values being interpolated
      IVector nodalValuesDofI = new IVector(nloads); // for each component, stores the
      // values of all point loads
      ListIterator<PointLoad> pfs = pointLoadList.listIterator();
      int k = 0;
      while (pfs.hasNext()) {
        PointLoad pf;
        pf = pfs.next();
        nodalValuesDofI.setElement(k, ((pf.getLoads()).getDoublePointValue(i)));
        // for all point loads, puts in k position of tNi the values associated with DOF i
        k++;
      }
      double interpValueDofI = loadFunction.dot(nodalValuesDofI);
      interpolatedValues.setElement(i, interpValueDofI);
    }
    return interpolatedValues;
  }

  @Override
  public void initShape() {
    if (this.geometricDominion == 1) {
      switch (this.getPointLoadsList().size()) {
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
      switch (this.getNumberOfLoads()) {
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
      switch (this.getNumberOfLoads()) {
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

    
    
    
    
  
}
