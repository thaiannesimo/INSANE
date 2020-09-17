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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.model.meshfreemodel.node.MeshfreeNode;

/**
 * A class representing a node based smoothing domain for smoothed PIM/RPIM 
 * methods. 
 * @author Lapo Gori
 * @since september 2017
 *
 */
public class NodeBasedSmoothingDomain extends SmoothingDomain {

  /**
   * The node associated to this smoothing domain.
   */
  private MeshfreeNode node;

  /**
   * Default constructor.
   */
  public NodeBasedSmoothingDomain() {
    super();
  }

  /**
   * Creates a smoothing domain and set its label.
   * @param id the label of the smoothing domain
   */
  public NodeBasedSmoothingDomain(String id) {
    super(id);
  }

  /**
   * Returns the node associated to this smoothing domain.
   * @return the node associated to this smoothing domain
   */
  public MeshfreeNode getNode() {
    return node;
  }

  /**
   * Set the node associated to this smoothing domain.
   * @param node the node to set
   */
  public void setNode(MeshfreeNode node) {
    this.node = node;
  }


  @Override
  protected void initDegeneration() {
  
    Representation representation = new Representation();
    representation.setCartesianCoords(this.node.getPoint());
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getConstitutiveModel());
    this.getDg().setRepresentation(representation);
    this.getDg().init();
  
  }



}
