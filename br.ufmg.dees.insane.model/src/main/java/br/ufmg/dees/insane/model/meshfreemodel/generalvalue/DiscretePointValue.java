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
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class representing a domain point value.
 * @author Lapo Gori
 * @since april 2017
 *
 */
public class DiscretePointValue extends DiscreteDomainValue {
  
  /**
   * The point value defining this domain point value.
   */
  private PointValue pointValue;
  
  /**
   * The degeneration associated to this domain point value.
   */
  private Degeneration dg;
  
  /**
   * Default empty constructor.
   */
  public DiscretePointValue() {
    super();
  }

  /**
   * Construct a domain point value and set its point value.
   * @param pointValue a point value
   */
  public DiscretePointValue(PointValue pointValue) {
    super();
    this.pointValue = pointValue;
  }



  /**
   * Returns the point value of this domain point value.
   * @return the point value of this domain point value
   */
  public PointValue getPointvalue() {
    return pointValue;
  }

  /**
   * Set the point value defining this domain point value.
   * @param pointvalue the point value to set
   */
  public void setPointvalue(PointValue pointvalue) {
    this.pointValue = pointvalue;
  }

  /**
   * Returns the degeneration associated to this domain point value.
   * @return the degeneration associated to this domain point value
   */
  public Degeneration getDg() {
    return dg;
  }

  /**
   * Set the degeneration associated to this domain point value.
   * @param dg the degeneration to set
   */
  public void setDg(Degeneration dg) {
    this.dg = dg;
  }

  @Override
  public ArrayList<Degeneration> getIntegrationPoints() {
    ArrayList<Degeneration> dgs = new ArrayList<>();
    dgs.add(this.dg);
    return dgs;
  }

  @Override
  public void init() {
    /*
     * Init the degeneration. The degeneration should be created and its 
     * properties filled during the creation of this domain point value.
     */
    this.dg.init();
  }

  @Override
  public IVector getValuesVector() {
    
    //Number of degrees of freedom of the analysis model
    int numberOfDofs = this.getBaseAnalysisModel().getDofLabels().getSize();
    //Initialization of the vector
    IVector v = new IVector(numberOfDofs);
    //Loop over the point values
    for (int i = 0; i < numberOfDofs; i++){
      v.setElement(i, this.pointValue.getValue(i));
    }
    
    return v;
  }


}
