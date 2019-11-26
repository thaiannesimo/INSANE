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

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.ArrayList;

/**
 * A class representing an cell-based smoothing domain.
 * @author Samir Silva Saliba
 * @since November 2019
 *
 */
public class CellBasedSmoothingDomain extends SmoothingDomain {

  private Face face;
  
  /**
   * Default constructor.
   */
  public CellBasedSmoothingDomain() {
  }

  /**
   * Construct an instance of the class {@link CellBasedSmoothingDomain} and 
   * set its label.
   * @param id a {@link String} representing the label of this smoothing domain
   */
  public CellBasedSmoothingDomain(String id) {
    super(id);
  }

  @Override
  protected void initDegeneration() {

    Representation representation = new Representation();
    ArrayList<Vertex> vertices = this.face.getVertices();
    double x = (vertices.get(0).getCoords().getX() + vertices.get(1).getCoords().getX() 
        + vertices.get(2).getCoords().getX()) / 3.0;
    double y = (vertices.get(0).getCoords().getY() + vertices.get(1).getCoords().getY() 
        + vertices.get(2).getCoords().getY()) / 3.0;
    IPoint3d centroid = new IPoint3d(x, y);
    representation.setCartesianCoords(centroid);
    representation.setAnalysisModel(this.getAnalysisModel());
    representation.setCm(this.getConstitutiveModel());
    this.getDg().setRepresentation(representation);
    this.getDg().init();
  }

  /**
   * Returns the face which this smoothing domain is associated to.
   * @return an instance of the class {@link Face}
   */
  public Face getFace() {
    return face;
  }

  /**
   * Set the face which this smoothing domain is associated to.
   * @param face the face to set
   */
  public void setFace(Face face) {
    this.face = face;
  }

}
