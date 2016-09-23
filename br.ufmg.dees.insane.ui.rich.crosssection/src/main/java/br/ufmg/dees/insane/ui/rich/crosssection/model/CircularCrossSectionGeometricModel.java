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
public class CircularCrossSectionGeometricModel extends CrossSectionGeometricModel
    implements Serializable {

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

    ConstructVertex opMV = new ConstructVertex(this.getDataStructure());
    IPoint3d start = new IPoint3d(p.getX() - r, p.getY(), p.getZ());
    opMV.addVertex(p);
    opMV.addVertex(start);

    Circle curve = new Circle(p, start);
    Vertex vertex = this.getDataStructure().getVerticesList().getLast();

    ConstructEdge opME = new ConstructEdge(this.getDataStructure());
    opME.addEdge(vertex, vertex, curve);

    ConstructFace opMF = new ConstructFace(this.getDataStructure());
    opMF.addCircularFace(this.getDataStructure().getEdges(vertex).get(0));

  }

  /**
   * @return the p
   */
  public IPoint3d getP() {
    return p;
  }

  /**
   * @param p the p to set
   */
  public void setP(IPoint3d p) {
    this.p = p;
  }

  /**
   * @return the r
   */
  public double getR() {
    return r;
  }

  /**
   * @param r the r to set
   */
  public void setR(double r) {
    this.r = r;
  }

  // /** {@inheritDoc} */
  // @Override
  // public HashMap<String, Double> calculateProperties() {
  //
  // double i = 1.0 / 4.0 * Math.PI * r * r;
  //
  //// ((PrescribedDegeneration) this.getDegeneration()).setIx(i);
  //// ((PrescribedDegeneration) this.getDegeneration()).setIy(i);
  //// ((PrescribedDegeneration) this.getDegeneration()).setIz(2.0 * i);
  //// ((PrescribedDegeneration) this.getDegeneration()).setFormFactorY(0.0);
  ////
  // HashMap<String, Double> map = new HashMap<String, Double>();
  //
  // map.put("AREA", Math.abs(Math.PI * r * r));
  // map.put("Icx", Math.abs(i));
  // map.put("Icy", Math.abs(i));
  // map.put("Icz", Math.abs(i * 2));
  //
  // map.put("Ix", i);
  // map.put("Iy", i);
  // map.put("Iz", (i * 2));
  //
  // map.put("FormFactorY", 0.0);
  //
  // return map;
  //
  // }

}
