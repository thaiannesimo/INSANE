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

package br.ufmg.dees.insane.model.discretevalues.meshfreeequivalentvalues;

import br.ufmg.dees.insane.model.discretevalues.DiscreteDomainValue;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class providing equivalent nodal values at the nodes of a support domain, 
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
   * The object defining the value associated to the support domain.
   */
  private DiscreteDomainValue domainValue;
  
  /**
   * Index defining the integration point of the domain value which the support domain correspond to.
   */
  private int ipCounter;

  /**
   * Return the vector of equivalent nodal values.
   * @return the vector of equivalent nodal values
   */
  public abstract IVector getEquivalentNodalValues();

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
   * Returns the domain value.
   * @return the domain value
   */
  public DiscreteDomainValue getDomainValue() {
    return domainValue;
  }

  /**
   * Set the domain value.
   * @param domainValue the domain value to set
   */
  public void setDomainValue(DiscreteDomainValue domainValue) {
    this.domainValue = domainValue;
  }

  /**
   * Returns the index defining the integration point of the domain value which the support domain correspond to.
   * @return the ipCounter
   */
  public int getIpCounter() {
    return ipCounter;
  }

  /**
   * Set the index defining the integration point of the domain value which the support domain correspond to.
   * @param ipCounter the ipCounter to set
   */
  public void setIpCounter(int ipCounter) {
    this.ipCounter = ipCounter;
  }

  /**
   * Instances factory.
   * @param st a string defining the value type
   * @return an instance of the class 
   */
  public static MeshfreeEquivalentNodalValue createInstance(String st) {
    
    if (st.equals(DiscreteDomainValue.FIELD_DUAL_VARIABLE)) {
      return new FieldLoadEquivalentNodalValue();
    }
    
    if (st.equals(DiscreteDomainValue.POINT_DUAL_VARIABLE)) {
      return new PointLoadEquivalentNodalValue();
    }
    
    return null;
    
  }
  
}
