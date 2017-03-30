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

import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class providing equivalent nodal values in the nodes of a support domain, 
 * associated to a generic value prescribed in the integration domain which 
 * the support domain belongs to.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public abstract class MeshfreeEquivalentNodalValue {
  
  /**
   * A support domain.
   */
  private SupportDomain sd;
  
  /**
   * A value prescribed on the integration domain which the 
   * support domain belongs to.
   */
  private ElementValue value;

  /**
   * Construct an empty class.
   */
  public MeshfreeEquivalentNodalValue() {
    
  }
  
  /**
   * Constructs the class an set the support domain and the value.
   * @param sd the support domain
   * @param value the value
   */
  public MeshfreeEquivalentNodalValue(SupportDomain sd, ElementValue value) {
    this.sd = sd;
    this.value = value;
  }
  
  public IVector getEquivalentNodalValues() {
    //TODO
    return null;
  }

  /**
   * Returns the support domain.
   * @return the support domain
   */
  public SupportDomain getSd() {
    return sd;
  }

  /**
   * Set the support domain.
   * @param sd the support domain to set
   */
  public void setSd(SupportDomain sd) {
    this.sd = sd;
  }

  /**
   * Returns the value.
   * @return the value
   */
  public ElementValue getValue() {
    return value;
  }

  /**
   * Set the value.
   * @param value the value to set
   */
  public void setValue(ElementValue value) {
    this.value = value;
  }
  
  

}
