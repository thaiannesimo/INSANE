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

package br.ufmg.dees.insane.model.meshfreemodel.supportdomain;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;

/**
 * A class representing a selection strategy for the support nodes.
 * @author Lapo Gori
 * @since june 2017
 *
 */
public abstract class SupportNodesStrategy {
  
  private String label;
  
  /**
   * Returns a {@link String} representing the label of this 
   * support nodes strategy.
   * @return a {@link String} representing the label of this support nodes strategy
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the label of this support nodes strategy.
   * @param label a {@link String}
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Find the support domain of the informed degeneration using the 
   * informed half-edge data structure.
   * @param sd a support domain
   * @param domainTopology the half-edge data structure
   */
  public abstract void findSupportDomain(SupportDomain sd, HalfEdgeDataStructure domainTopology);

  /**
   * Creates an instance of this class according to the informed string.
   * @param st the string defining the subclass
   * @return the subclass associated to the informed label
   */
  public static SupportNodesStrategy createInstance(String st) {
    
    if (st.equals(L2Scheme.class.getSimpleName())) {
      return new L2Scheme();
    }
    if (st.equals(L3_2Scheme.class.getSimpleName())) {
      return new L3_2Scheme();
    }
    if (st.equals(L4_2Scheme.class.getSimpleName())) {
      return new L4_2Scheme();
    }
    if (st.equals(L4_3Scheme.class.getSimpleName())) {
      return new L4_3Scheme();
    }
    if (st.equals(T3Scheme.class.getSimpleName())) {
      return new T3Scheme();
    }
    if (st.equals(T4Scheme.class.getSimpleName())) {
      return new T4Scheme();
    }
    if (st.equals(T6_3Scheme.class.getSimpleName())) {
      return new T6_3Scheme();
    }
    if (st.equals(T2LScheme.class.getSimpleName())) {
      return new T2LScheme();
    }
    if (st.equals(InfluenceDomainsStrategy.class.getSimpleName())) {
      return new InfluenceDomainsStrategy();
    }
    
    return null;
  }

}
