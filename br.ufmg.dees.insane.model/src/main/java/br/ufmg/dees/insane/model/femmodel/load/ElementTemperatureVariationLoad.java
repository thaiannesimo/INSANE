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

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.BooleanPointValues;

/**
 * A class representing a temperature variation distributed load.<br>
 * @author Guilherme Botelho, Rodrigo Peixoto, Roque Pitangueira
 * @since January 2019
 */
public class ElementTemperatureVariationLoad extends ElementInitialStrainLoad {

  private static final long serialVersionUID = 1L;
  
  /**
   * The empty constructor
   */
  public ElementTemperatureVariationLoad() {
    super();
  }
  
  /**
   * Constructs a new ElementInitialStrainLoad
   */
  public ElementTemperatureVariationLoad(int geometricDominion) {
    super(geometricDominion);
  }
  
  /**
   * Constructs a new ElementTemperatureVariationLoad as a copy of the given one.
   * @param el the ElementLoad to be copied
   */
  public ElementTemperatureVariationLoad(ElementLoad el) {
    super(el);    
  }
  
  /**
   * Scales the final value of the temperature in this vector of PointLoad values.
   * @param factor The scaling factor.
   */
  public void scale(double factor) {
    ArrayList<PointLoad> pointLoads = this.getPointLoadsList();
    ListIterator<PointLoad> pls = pointLoads.listIterator();
    while (pls.hasNext()) {
      PointLoad pl = pls.next();
      if (pl.getSize() == 2) {
        double referenceTemp = pl.getLoad(0);
        double finalTemp = pl.getLoad(1);
        //Scale the final temperature value keeping the temperature reference
        pl.setLoad(1, referenceTemp + factor * (finalTemp - referenceTemp));
      }
    }
  }
  
  /**
   * Scales this load so that it reflects a temperature variation inside the
   * original interval.
   * @param previousFactor The previous scaling factor.
   * @param actualFactor The actual scaling factor.
   */
  public void scale(double previousFactor, double actualFactor) {
    ArrayList<PointLoad> pointLoads = this.getPointLoadsList();
    ListIterator<PointLoad> pls = pointLoads.listIterator();
    while (pls.hasNext()) {
      PointLoad pl = pls.next();
      if (pl.getSize() == 2) {
        double referenceTemp = pl.getLoad(0);
        double finalTemp = pl.getLoad(1);
        //Scale the reference temperature to a value in the interval, taking the
        //beginning as a reference
        pl.setLoad(0, referenceTemp + previousFactor * (finalTemp - referenceTemp));
        
        //Scale the final temperature relative to the beginning of the interval
        pl.setLoad(1, referenceTemp + actualFactor * (finalTemp - referenceTemp));
      }
    }
  } 

  
  @Override
  public IVector getInitialStrainAtElementNaturalCoordinate(double[] loadNaturalCoords, Element e, Degeneration d) {
    //get the beginning and ending values of the temperature at the point    
    IVector temperatureValues = this.getLoadAtNaturalCoordinate(e, loadNaturalCoords);
    
    //scale the temperature difference by the load factor
    double ti, tf;
    
    //check the number of components:
    if (temperatureValues.getSize() == 2) {
      //the lower temperature
      ti = temperatureValues.getElement(0);      
      //the end temperature
      tf = temperatureValues.getElement(1);  
      
      //get the thermal expansion coefficients:
      double[] coeff = d.getMaterial().getMaterialValueAsVector(Material.THERMAL_COEFF);
      
      //perform the thermal expansion calculation considering the temperature dependency
      double thermalStrain = 0;            
      for (int i = 0; i < coeff.length; i++) {
        double coeffI = coeff[i];
        double n = i + 1;
        thermalStrain = thermalStrain + (coeffI / n) * (Math.pow(tf, n) -  Math.pow(ti, n));
      }
      //Mount the initial strain vector corresponding to the element's analysis model
      AnalysisModel am = e.getAnalysisModel();
      int numInternalVariables = am.getNumberOfInternalVariables();
      IVector thermalStrainVector = new IVector(numInternalVariables);
      //Verify which strain components are affected by the temperature variation 
      BooleanPointValues bpv = am.getTemperatureAffectedInternalVariables();
      for (int i = 0; i < numInternalVariables; i++) {
        if (bpv.getBooleanPointValue(i)) {
          thermalStrainVector.setElement(i, thermalStrain);
        }
      }
      return thermalStrainVector;
    } else {
      return null;
    }    
  }

  @Override
  public void initShape() {
  }
  

}
