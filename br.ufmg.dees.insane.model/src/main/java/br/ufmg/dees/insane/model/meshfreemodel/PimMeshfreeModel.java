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

package br.ufmg.dees.insane.model.meshfreemodel;

import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.IntegrationDomain;
import java.util.ArrayList;

/**
 * A class representing a PIM meshfree model.
 * 
 * @author Lapo Gori
 * @since march 2017
 *
 */
public class PimMeshfreeModel extends MeshfreeModel {

  /**
   * The list of background integration domains used in a PIM 
   * model to integrate the vector of nodal forces. Usually a 
   * set of triangular domains.
   */
  private ArrayList<IntegrationDomain> backgroundIntegrationDomains = new ArrayList<IntegrationDomain>();
  
  /**
   * Construct a PIM meshfree model.
   */
  public PimMeshfreeModel() {
    super();
  }

  /**
   * Returns the background integration domains.
   * @return the background integration domains
   */
  public ArrayList<IntegrationDomain> getBackgroundIntegrationDomains() {
    return backgroundIntegrationDomains;
  }

  /**
   * Set the background integration domains.
   * @param backgroundIntegrationDomains the background integration domains to set
   */
  public void setBackgroundIntegrationDomains(ArrayList<IntegrationDomain> backgroundIntegrationDomains) {
    this.backgroundIntegrationDomains = backgroundIntegrationDomains;
  }

}
