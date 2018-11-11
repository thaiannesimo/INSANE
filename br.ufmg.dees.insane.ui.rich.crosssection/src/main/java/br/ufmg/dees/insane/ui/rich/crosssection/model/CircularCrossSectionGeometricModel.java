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
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructEdge;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructFace;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.util.geometry.Circle;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.io.Serializable;

/**
 * The model of a circular Cross Section.
 * 
 * @author Debora Cordeiro
 */
public class CircularCrossSectionGeometricModel extends CrossSectionGeometricModel implements Serializable {

  private static final long serialVersionUID = 1L;

  private IPoint3d p;
  private double r;

  /**
   * The Constructor method for this class.
   */
  public CircularCrossSectionGeometricModel() {

  }

  /**
   * The Constructor method for this class.
   * 
   * @param p the central point
   * @param r the ray
   */
  public CircularCrossSectionGeometricModel(IPoint3d p, double r) {

    this.p = p;
    this.r = r;
    computePoints();
  }

  /**
   * This method creates the Circle's HalfEdgeDataStructure.
   */
  public void computePoints() {

    ConstructVertex opmv = new ConstructVertex(this.getDataStructure());
    IPoint3d start = new IPoint3d(p.getX() - r, p.getY(), p.getZ());
    opmv.addVertex(p);
    opmv.addVertex(start);

    Circle curve = new Circle(p, start);
    Vertex vertex = this.getDataStructure().getVerticesList().getLast();

    ConstructEdge opme = new ConstructEdge(this.getDataStructure());
    opme.addEdge(vertex, vertex, curve);

    ConstructFace opmf = new ConstructFace(this.getDataStructure());
    opmf.addCircularFace(this.getDataStructure().getEdges(vertex).get(0));

  }

  /**
   * Returns the p.
   * @return the p
   */
  public IPoint3d getP() {
    return p;
  }

  /**
   * Sets the p.
   * @param p the p to set
   */
  public void setP(IPoint3d p) {
    this.p = p;
  }

  /**
   * Returns the r.
   * @return the r
   */
  public double getR() {
    return r;
  }

  /**
   * Sets the r.
   * @param r the r to set
   */
  public void setR(double r) {
    this.r = r;
  }

}