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

import br.ufmg.dees.insane.analysismodel.ValueAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationCell;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a generic field values on a meshfree domain. It can be 
 * a line value, an area value, or a volume value.
 * @author Lapo Gori
 * @since juen 2017
 *
 */
public abstract class DiscreteFieldValue extends DiscreteDomainValue {
  
  /**
   * Default empty constructor.
   */
  public DiscreteFieldValue() {
    super();
  }
  
  /**
   * Construct a domain field value and set its value and integration order.
   * @param value an array list containing the values of this domain field value
   * @param integrationOrder the integration order
   */
  public DiscreteFieldValue(ArrayList<PointValue> value, int[] integrationOrder) {
    super();
    this.value = value;
    this.integrationOrder = integrationOrder;
  }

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
  
  @Override
  public ArrayList<Degeneration> getIntegrationPoints() {
    return this.getIntCell().getDegenerations();
  }
  
  @Override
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
