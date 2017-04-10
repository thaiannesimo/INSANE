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

package br.ufmg.dees.insane.ui.rich.crosssection.model;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * The geometric model for a Generic Cross Section.
 * 
 * @author Débora Cordeiro
 * @since 2008
 */
public class GenericPolygonCrossSectionGeometricModel extends CrossSectionGeometricModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private ArrayList<IPoint3d> pointList = new ArrayList<IPoint3d>();

  /**
   * The Constructor method for this class.
   */
  public GenericPolygonCrossSectionGeometricModel() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param pointList the list of points.
   */
  public GenericPolygonCrossSectionGeometricModel(ArrayList<IPoint3d> pointList) {
    this.pointList = pointList;
    this.computePoints();

  }

  /**
   * The Constructor method for this class.
   * 
   * @param verticesList the list of vertices.
   */
  public GenericPolygonCrossSectionGeometricModel(LinkedList<Vertex> verticesList) {
    this.getDataStructure().setVerticesList(verticesList);
  }

  /**
   * this method computes the point and sets the data structure.
   */
  public void computePoints() {

    // Generates the points

    ConstructVertex mv = new ConstructVertex(this.getDataStructure());
    for (int i = 0; i < pointList.size(); i++) {
      mv.addVertex(pointList.get(i));
    }

    this.createEdges();
    this.createsFace();
  }

  /**
   * Returns the pointList.
   * @return the pointList
   */
  public ArrayList<IPoint3d> getPointList() {
    return pointList;
  }

  /**
   * Sets the pointList.
   * @param pointList the pointList to set
   */
  public void setPointList(ArrayList<IPoint3d> pointList) {
    this.pointList = pointList;
  }

}
