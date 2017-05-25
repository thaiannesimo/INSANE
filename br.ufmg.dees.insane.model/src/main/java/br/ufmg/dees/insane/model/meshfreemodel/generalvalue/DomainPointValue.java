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
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * @author Lapo Gori
 * @since 5 de abr de 2017
 *
 */
public class DomainPointValue extends DomainValue {

  /**
   * A point value representing this domain value.
   */
  private PointValue pointValue;
  
  /**
   * 
   */
  public DomainPointValue() {
    // TODO Auto-generated constructor stub
  }

  /**
   * @param nature
   */
  public DomainPointValue(String nature) {
    super(nature);
    // TODO Auto-generated constructor stub
  }

  /**
   * @param id
   * @param nature
   */
  public DomainPointValue(String id, String nature) {
    super(id, nature);
    // TODO Auto-generated constructor stub
  }
  
  /**
   * Returns the point value defining this domain value.
   * @return the point value defining this domain value
   */
  public PointValue getPointValue() {
    return pointValue;
  }

  /**
   * Set the point value defining this domain value.
   * @param pointValue the point value to set
   */
  public void setPointValue(PointValue pointValue) {
    this.pointValue = pointValue;
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue#init(int)
   */
  @Override
  public void init(int dominion) {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.meshfreemodel.generalvalue.DomainValue#getIntegrationPoints()
   */
  @Override
  public ArrayList<Degeneration> getIntegrationPoints() {
    // TODO Auto-generated method stub
    return null;
  }
  
  

}
