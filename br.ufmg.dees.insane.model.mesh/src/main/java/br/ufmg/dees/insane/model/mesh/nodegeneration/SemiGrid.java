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

package br.ufmg.dees.insane.model.mesh.nodegeneration;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.construction.ConstructVertex;
import br.ufmg.dees.insane.geometry.meshboundary.Boundary;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import java.util.LinkedList;

/**
 * This is the class responsible for generating nodes belonging to a predefined
 * grid.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since July, 2015.
 */
public class SemiGrid {

  private double d;
  private double percentageTol = 0.7307;
  private HalfEdgeDataStructure newDataStructure;
  private Boundary boundary;
  private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
  private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
  private int initialNodeNumber;
  private boolean hex;

  /**
   * Constructor.
   * @param d The desired average distance between nodes.
   * @param boundary The boundary
   * @param hex Defines the grid.
   */
  public SemiGrid(double d, Boundary boundary, boolean hex) {
    super();
    this.d = d;
    this.boundary = boundary;
    this.boundaryNodes = boundary.getBoundaryNodes();
    initialNodeNumber = boundary.getNewDataStructure().getVerticesList().size();
    for (int i = 0; i < initialNodeNumber; i++) {
      this.nodes.add((IPoint3d) boundary.getNewDataStructure().getVerticesList().get(i).getCoords().clone());
    }
    this.hex = hex;
  }

  /**
   * Returns d.
   * @return d
   */
  public double getD() {
    return d;
  }

  /**
   * Sets d.
   * @param d d
   */
  public void setD(double d) {
    this.d = d;
  }

  /**
   * Returns percentageTol.
   * @return percentageTol
   */
  public double getPercentageTol() {
    return percentageTol;
  }

  /**
   * Sets percentageTol.
   * @param percentageTol percentageTol
   */
  public void setPercentageTol(double percentageTol) {
    this.percentageTol = percentageTol;
  }

  /**
   * Returns newDataStructure.
   * @return newDataStructure
   */
  public HalfEdgeDataStructure getNewDataStructure() {
    return newDataStructure;
  }

  /**
   * Sets newDataStructure.
   * @param newDataStructure newDataStructure
   */
  public void setNewDataStructure(HalfEdgeDataStructure newDataStructure) {
    this.newDataStructure = newDataStructure;
  }

  /**
   * Returns boundaryNodes.
   * @return boundaryNodes
   */
  public LinkedList<IPoint3d> getBoundary() {
    return boundaryNodes;
  }

  /**
   * Sets boundaryNodes.
   * @param boundary boundary 
   */
  public void setBoundary(LinkedList<IPoint3d> boundary) {
    this.boundaryNodes = boundary;
  }

  /**
   * Returns nodes.
   * @return nodes
   */
  public LinkedList<IPoint3d> getNodes() {
    return nodes;
  }

  /**
   * Sets nodes.
   * @param nodes nodes
   */
  public void setNodes(LinkedList<IPoint3d> nodes) {
    this.nodes = nodes;
  }

  /**
   * This method generates the internal nodes.
   */
  public void fillNodes() {

    double xMin = boundaryNodes.get(0).getX();
    double xMax = boundaryNodes.get(0).getX();
    double yMin = boundaryNodes.get(0).getY();
    double yMax = boundaryNodes.get(0).getY();

    for (int i = 0; i < boundaryNodes.size(); i++) {
      if (boundaryNodes.get(i).getX() < xMin) {
        xMin = boundaryNodes.get(i).getX();
      }
      if (boundaryNodes.get(i).getX() > xMax) {
        xMax = boundaryNodes.get(i).getX();
      }
      if (boundaryNodes.get(i).getY() < yMin) {
        yMin = boundaryNodes.get(i).getY();
      }
      if (boundaryNodes.get(i).getY() > yMax) {
        yMax = boundaryNodes.get(i).getY();
      }
    }

    double dx = xMin;
    double dy = yMin;

    if (!hex) {
      int cont = 0;
      do {

        dy = yMin;

        do {

          double xAl = dx;
          double yAl = dy;
          IPoint3d candidate = new IPoint3d(xAl, yAl);

          if (boundary.checkBoundary(candidate)) {

            boolean ok = true;

            for (int i = 0; i < initialNodeNumber; i++) {
              if (candidate.distance(nodes.get(i)) < d * percentageTol) {
                ok = false;
                break;
              }
            }

            if (ok) {
              nodes.add(candidate);
            }
          }

          cont++;
          dy += d - d * cont * 1e-9;

        } while (dy < yMax);
        dx += d;

      } while (dx < xMax);

    } else {

      boolean isEven = false;

      do {

        isEven = !isEven;

        dy = yMin;

        if (isEven) {
          dy -= d / 2.0;
        }

        do {

          double xAl = dx;
          double yAl = dy;
          IPoint3d candidate = new IPoint3d(xAl, yAl);

          if (boundary.checkBoundary(candidate)) {

            boolean ok = true;

            for (int i = 0; i < initialNodeNumber; i++) {
              if (candidate.distance(nodes.get(i)) < d * percentageTol) {
                ok = false;
                break;
              }
            }

            if (ok) {
              nodes.add(candidate);
            }

          }

          dy += d;

        } while (dy < yMax);

        dx += d * Math.sqrt(3.0) / 2.0;

      } while (dx < xMax);
    }

  }

  /**
   * Returns HalfEdgeDataStructure.
   * @return HalfEdgeDataStructure
   */
  public HalfEdgeDataStructure fillHeds() {
    newDataStructure = new HalfEdgeDataStructure();
    ConstructVertex opmv = new ConstructVertex(newDataStructure);
    for (int i = 0; i < nodes.size(); i++) {
      opmv.addVertex(nodes.get(i));
    }
    return newDataStructure;
  }

}