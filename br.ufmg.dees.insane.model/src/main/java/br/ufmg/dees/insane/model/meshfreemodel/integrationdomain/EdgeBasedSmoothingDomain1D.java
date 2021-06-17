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
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing an edge-based smoothing domain for 1D applications.
 * @author Felipe Pereira
 * @since june 2021
 *
 */
public class EdgeBasedSmoothingDomain1D extends EdgeBasedSmoothingDomain {
  
  /**
   * Default constructor.
   */
  public EdgeBasedSmoothingDomain1D() {
  }
  
  public EdgeBasedSmoothingDomain1D(String id) {
    super(id);
  }

  /*
   * @Override protected void initDegeneration() { Edge edgeAux =
   * this.getEdge(); //Taking the edge for the "mother class" Representation
   * representation = new Representation(); IPoint3d point =
   * this.getLocalCartesianNodalCoords(edgeAux).getMidPoint().getCoords();
   * representation.setCartesianCoords(point);
   * representation.setAnalysisModel(this.getAnalysisModel());
   * representation.setCm(this.getConstitutiveModel());
   * this.getDg().setRepresentation(representation); this.getDg().init();
   * 
   * }
   */
  
  private IMatrix getGlobalCartesianNodalCoords() {
    //In this case, cn is composed by the two vertices (x1 y1 z1) and (x2 y2 z2)
    IMatrix cn = new IMatrix(2,3);
    cn.setRow(0, this.getEdge().getLeftHalfEdge().getVertex().getCoords().getCoords());
    cn.setRow(1, this.getEdge().getRightHalfEdge().getVertex().getCoords().getCoords());
    return cn;
  }
  
  //This method computes and returns the midpoint of this smoothing domain edge
  public IPoint3d getLocalCartesianNodalCoordsMidPoint() {
    // The local coordinates of nodes (vertex) of the edge
    IMatrix cn = new IMatrix(2,3);
    cn = this.getGlobalCartesianNodalCoords();
    cn = this.getAnalysisModel().getLocalCartesianNodalCoordsMatrix(cn);
    IPoint3d point = new IPoint3d((cn.getElement(0, 0) + cn.getElement(1, 0)) / 2.0, 
        (cn.getElement(0, 1) + cn.getElement(1, 1)) / 2.0, 
        (cn.getElement(0, 2) + cn.getElement(1, 2)) / 2.0);   
    return point;
    
  }// End of the localCartesian method

}
