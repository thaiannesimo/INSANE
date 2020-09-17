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
 * This is the class responsible for generating randomly distributed nodes with
 * a constant average distance between them into a given two dimensional region.
 * 
 * @author Gabriel Neves Alves Ferreira, Roque Luiz da Silva Pitangueira, Samuel Silva Penna.
 * @since July, 2015.
 */
public class Cavendish {

  private double d;
  private int attemptsTol = 3;
  private double tol = 0.7307;
  private HalfEdgeDataStructure newDataStructure;
  private Boundary boundary;
  private LinkedList<IPoint3d> boundaryNodes = new LinkedList<IPoint3d>();
  private LinkedList<IPoint3d> nodes = new LinkedList<IPoint3d>();
  private int initialNodeNumber;


  /**
   * Constructor.
   * @param d The desired average distance between nodes.
   * @param boundary The boundary
   */
  public Cavendish(double d, Boundary boundary) {
    super();
    this.d = d * tol;
    this.boundary = boundary;
    this.boundaryNodes = boundary.getBoundaryNodes();
    initialNodeNumber = boundary.getNewDataStructure().getVerticesList().size();
    for (int i = 0; i < initialNodeNumber; i++) {
      this.nodes.add((IPoint3d) boundary.getNewDataStructure().getVerticesList().get(i).getCoords().clone());
    }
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
   * Returns attemptsTol.
   * @return attemptsTol
   */
  public int getAttemptsTol() {
    return attemptsTol;
  }

  /**
   * Sets attemptsTol.
   * @param attemptsTol attemptsTol
   */
  public void setAttemptsTol(int attemptsTol) {
    this.attemptsTol = attemptsTol;
  }

  /**
   * Returns tol.
   * @return tol tol
   */
  public double getPercentageTol() {
    return tol;
  }

  /**
   * Sets tol.
   * @param percentageTol percentageTol
   */
  public void setPercentageTol(double percentageTol) {
    this.tol = percentageTol;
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
   * Sets boundary.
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

    int last = 0;
    int last2 = 0;
    int cont = 0;

    do {

      last2 = last;
      last = cont;
      cont = 0;
      dy = yMin;

      do {

        int attempts = 0;

        while (attempts < attemptsTol) {

          double xAl = dx + (d * Math.random() / (Math.sqrt(2.0)));
          double yAl = dy + (d * Math.random() / (Math.sqrt(2.0)));
          IPoint3d candidate = new IPoint3d(xAl, yAl);

          if (boundary.checkBoundary(candidate)) {

            boolean ok = true;

            for (int i = 0; i < initialNodeNumber; i++) {
              if (candidate.distance(nodes.get(i)) < d) {
                ok = false;
                break;
              }
            }

            if (ok) {
              if (candidate.distance(nodes.getLast()) < d) {
                ok = false;
              }
            }

            if (ok) {
              for (int i = nodes.size() - last - last2 - cont - 1; i < nodes.size() - cont; i++) {
                if (candidate.distance(nodes.get(i)) < d) {
                  ok = false;
                  break;
                }
              }
            }

            if (ok) {
              nodes.add(candidate);
              cont++;
              break;
            }

          } else {

            break;

          }

          attempts++;

        }

        dy += d / (Math.sqrt(2.0));

      } while (dy < yMax);

      dx += d / (Math.sqrt(2.0));

    } while (dx < xMax);

  }

  /**
   * Returns newDataStructure.
   * @return newDataStructure newDataStructure
   */
  public HalfEdgeDataStructure fillHeds() {
    newDataStructure = new HalfEdgeDataStructure();
    //Initially set the vertices list of the data structure with the one of the object Boundary
    newDataStructure.setVerticesList(this.boundary.getNewDataStructure().getVerticesList());
    ConstructVertex opmv = new ConstructVertex(newDataStructure);
    for (int i = 0; i < nodes.size(); i++) {
      //Before creating a new vertex, a verification is made to check if it already exist
      boolean isVertex = newDataStructure.verifyVertex(nodes.get(i), 0.000000001, 0.000000001, 0.000000001);
      if (isVertex) {
        opmv.addVertex(nodes.get(i));
      }
    }
    return newDataStructure;
  }

}