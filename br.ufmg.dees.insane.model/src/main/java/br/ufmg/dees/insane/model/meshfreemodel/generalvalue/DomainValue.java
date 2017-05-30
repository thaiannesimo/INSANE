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

package br.ufmg.dees.insane.model.meshfreemodel.generalvalue;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ValueAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a generic value in a domain. 
 * @author Lapo Gori
 * @since april 2017
 */
public abstract class DomainValue {
  
  /**
   * The label of this domain value.
   */
  private String id;
  
  /**
   * The nature of this domain value, to be selected from the 
   * string below.
   */
  private String nature;
  
  /**
   * A list of point values defining this domain value.
   */
  private ArrayList<PointValue> value = new ArrayList<>();
  
  /**
   * The integration cell associated to this field domain value.
   */
  private IntegrationCell intCell;
  
  /**
   * The integration order used to integrate this field domain value.
   */
  private int[] integrationOrder; 
  
  /**
   * The base analysis model of this domain value.
   */
  private AnalysisModel baseAnalysisModel;
  
  /**
   * A key representing a dual variable.
   */
  public static final String DUAL_VARIABLE = "DUAL_VARIABLE";
  
  /**
   * A key representing a point dual variable.
   */
  public static final String POINT_DUAL_VARIABLE = "POINT_DUAL_VARIABLE";
  
  /**
   * A key representing a line dual variable.
   */
  public static final String LINE_DUAL_VARIABLE = "LINE_DUAL_VARIABLE";
  
  /**
   * A key representing an area dual variable.
   */
  public static final String AREA_DUAL_VARIABLE = "AREA_DUAL_VARIABLE";
  
  /**
   * A key representing a volume dual variable.
   */
  public static final String VOLUME_DUAL_VARIABLE = "VOLUME_DUAL_VARIABLE";
  
  /**
   * A key representing an initial internal variable.
   */
  public static final String INITIAL_INTERNAL_VARIABLE = "INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a line initial internal variable.
   */
  public static final String LINE_INITIAL_INTERNAL_VARIABLE = "LINE_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing an area initial internal variable. 
   */
  public static final String AREA_INITIAL_INTERNAL_VARIABLE = "AREA_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a volume initial internal variable.
   */
  public static final String VOLUME_INITIAL_INTERNAL_VARIABLE = "VOLUME_INITIAL_INTERNAL_VARIABLE";
  
  /**
   * A key representing a temperature variation.
   */
  public static final String TEMPERATURE_VARIATION = "TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation on a line.
   */
  public static final String LINE_TEMPERATURE_VARIATION = "LINE_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation on an area.
   */
  public static final String AREA_TEMPERATURE_VARIATION = "AREA_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a temperature variation in a volume.
   */
  public static final String VOLUME_TEMPERATURE_VARIATION = "VOLUME_TEMPERATURE_VARIATION";
  
  /**
   * A key representing a restraint on a point.
   */
  public static final String POINT_RESTRAINT = "POINT_RESTRAINT";
  
  /**
   * A key representing a restraint on a line.
   */
  public static final String LINE_RESTRAINT = "LINE_RESTRAINT";
  
  /**
   * A key representing a restraint on an area.
   */
  public static final String AREA_RESTRAINT = "AREA_RESTRAINT";
  
  /**
   * A key representing a restraint on a volume.
   */
  public static final String VOLUME_RESTRAINT = "VOLUME_RESTRAINT";
  
  /**
   * Construct an empty domain value. 
   */
  public DomainValue() {
  }
  
  /**
   * Construct a domain value and set its nature.
   * @param nature the nature of this domain value
   */
  public DomainValue(String nature) {
    this.nature = nature;
  }
  
  /**
   * Construct a domain value and set its id 
   * and nature. 
   * @param id the id of this domain value
   * @param nature the nature of this domain value
   */
  public DomainValue(String id, String nature) {
    this.id = id;
    this.nature = nature;
  }

  /**
   * Returns the id of this domain value.
   * @return the id of this domain value
   */
  public String getId() {
    return id;
  }

  /**
   * Set the id of this domain value.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Returns the nature of this domain value.
   * @return the nature of this domain value
   */
  public String getNature() {
    return nature;
  }

  /**
   * Set the nature of this domain value.
   * @param nature the nature to set
   */
  public void setNature(String nature) {
    this.nature = nature;
  }
  
  /**
   * Return the list of point values defining this domain value.
   * @return the list of point values
   */
  public ArrayList<PointValue> getValue() {
    return value;
  }

  /**
   * Set the list of point values defining this domain value.
   * @param value the list of point values to set
   */
  public void setValue(ArrayList<PointValue> value) {
    this.value = value;
  }
  
  /**
   * Add a point value to the list of point values defining 
   * this domain value.
   * @param value the point value to be added to the list
   */
  public void addValue(PointValue value) {
    this.value.add(value);
  }

  /**
   * Returns the integration cell of this domain field variable.
   * @return the integration cell of this domain field variable
   */
  public IntegrationCell getIntCell() {
    return intCell;
  }

  /**
   * Set the integration cell of this domain field variable.
   * @param intCell the integration cell to set
   */
  public void setIntCell(IntegrationCell intCell) {
    this.intCell = intCell;
  }

  /**
   * Returns the integration order of this field domain value.
   * @return the integration order 
   */
  public int[] getIntegrationOrder() {
    return integrationOrder;
  }

  /**
   * Set the integration order of this field domain value.
   * @param integrationOrder the integration order to set
   */
  public void setIntegrationOrder(int[] integrationOrder) {
    this.integrationOrder = integrationOrder;
  }

  /**
   * Returns the base analysis model of this domain value.
   * @return the base analysis model of this domain value
   */
  public AnalysisModel getBaseAnalysisModel() {
    return baseAnalysisModel;
  }

  /**
   * Set the base analysis model of this domain value.
   * @param baseAnalysisModel the base analysis model to set
   */
  public void setBaseAnalysisModel(AnalysisModel baseAnalysisModel) {
    this.baseAnalysisModel = baseAnalysisModel;
  }

  /**
   * Returns the integration points associated to this domain value.
   * @return the integration points associated to this domain value
   */
  public ArrayList<Degeneration> getIntegrationPoints() {
    return this.getIntCell().getDegenerations();
  }
  
  /**
   * Init this domain value.
   * @param am The base analysis model for this domain value
   */
  public abstract void init();
  
  /**
   * Returns a vector containing all the values of this domain value.
   * @return a vector containing the values of this domain value
   */
  public IVector getValuesVector() {
    
    /*
     * The size of the values vector, as the product of the 
     * number of vertices of the integration cell and the 
     * number of degrees of freedom of the base analysis model.
     */
    int nOfVertices = this.getIntCell().getIncidence().size();
    int nOfDofs = ((ValueAnalysisModel) this.getIntCell().getAnalysisModel()).getBaseAnalysisModel().getDofLabels().getSize();
    int size = nOfVertices * nOfDofs;
    
    //Initialization of the values vector
    IVector v = new IVector(size);
    
    //Loop over the point values
    for (int i = 0; i < nOfVertices; i++) {
      //Loop over the values inside each point value
      for (int j = 0; j < nOfDofs; j++) {
        v.setElement(2 * i + j, this.value.get(i).getValue(j));  
      }
    }
    return v;
    
  }

}
