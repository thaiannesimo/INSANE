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

import java.util.ArrayList;

import br.ufmg.dees.insane.model.Model;
import br.ufmg.dees.insane.model.meshfreemodel.quadraturedomain.QuadratureDomain;

/**
 * @author Lapo Gori
 * @since february 2017
 *
 */
public class MeshfreeModel extends Model {

  /**
   * The list of quadrature domains of this model. 
   */
  private ArrayList<QuadratureDomain> quadratureDomains = new ArrayList<QuadratureDomain>();
  
  /**
   * Returns the list of quadrature domains of this model.
   * @return the quadratureDomains
   */
  public ArrayList<QuadratureDomain> getQuadratureDomains() {
    return quadratureDomains;
  }

  /**
   * Set the list of quadrature domains of this model.
   * @param quadratureDomains the quadratureDomains to set
   */
  public void setQuadratureDomains(ArrayList<QuadratureDomain> quadratureDomains) {
    this.quadratureDomains = quadratureDomains;
  }
  
  /**
   * Add a quadrature domain to the quadrature domains list of this model.
   * @param qd the quadrature domain to be added to the model
   */
  public void addQuadratureDomain(QuadratureDomain qd) {
    this.quadratureDomains.add(qd);
  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#init()
   */
  @Override
  public void init() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#clean()
   */
  @Override
  public void clean() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#cleanResults()
   */
  @Override
  public void cleanResults() {
    // TODO Auto-generated method stub

  }

  /* (non-Javadoc)
   * @see br.ufmg.dees.insane.model.Model#update()
   */
  @Override
  public void update() throws Exception {
    // TODO Auto-generated method stub

  }

}
