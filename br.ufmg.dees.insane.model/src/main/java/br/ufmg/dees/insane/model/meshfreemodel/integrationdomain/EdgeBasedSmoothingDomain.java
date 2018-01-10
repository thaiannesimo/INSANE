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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Edge;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * A class representing an edge-based smoothing domain.
 * @author Lapo Gori
 * @since january 2018
 *
 */
public class EdgeBasedSmoothingDomain extends SmoothingDomain {

  private Edge edge;
  
  /**
   * Default constructor.
   */
  public EdgeBasedSmoothingDomain() {
  }

  /**
   * Construct an instance of the class {@link EdgeBasedSmoothingDomain} and 
   * set its label.
   * @param id a {@link String} representing the label of this smoothing domain
   */
  public EdgeBasedSmoothingDomain(String id) {
    super(id);
  }

  @Override
  protected void initDegeneration() {

    Representation representation = new Representation();
    IPoint3d point = this.edge.getMidPoint().getCoords();
    representation.setCartesianCoords(point);
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getConstitutiveModel());
    this.getDg().setRepresentation(representation);
    this.getDg().init();
    
  }

  /**
   * Returns the edge which this smoothing domain is associated to.
   * @return an instance of the class {@link Edge}
   */
  public Edge getEdge() {
    return edge;
  }

  /**
   * Set the edge which this smoothing domain is associated to.
   * @param edge the edge to set
   */
  public void setEdge(Edge edge) {
    this.edge = edge;
  }

}
