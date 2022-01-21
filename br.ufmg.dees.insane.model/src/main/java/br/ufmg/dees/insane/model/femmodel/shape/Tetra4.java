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

package br.ufmg.dees.insane.model.femmodel.shape;

import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing a shape function for the T4 tetrahedral element.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since August 2004, last modified September 2007
 */
public class Tetra4 extends NcsTetrahedral implements Serializable {

  private static final long serialVersionUID = 1L;

  @Override
  public IVector getShapeFunction(double[] g, IMatrix cN) {
    double a = g[0];
    double b = g[1];
    double c = g[2];

    IVector n = new IVector(4);

    /*double n0 = (1 - a - b - c);
    double n1 = (a);
    double n2 = (b);
    double n3 = (c);*/
    
    double n0 = (a);
    double n1 = (b);
    double n2 = (1 - a - b - c);
    double n3 = (c);

    n.setElement(0, n0);
    n.setElement(1, n1);
    n.setElement(2, n2);
    n.setElement(3, n3);

    return (n);
  }

  @Override
  public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
    IMatrix dl = new IMatrix(3, 4);

    // derivadas em relacao a xi (a = xi e b = eta e c = zeta)
    /*double dl0 = (-1);
    double dl1 = (1);
    double dl2 = (0);
    double dl3 = (0);*/
    double dl0 = (1);
    double dl1 = (0);
    double dl2 = (-1);
    double dl3 = (0);
    // derivadas em relacao a eta (a = xi e b = eta e c = zeta)
    /*double dl4 = (-1);
    double dl5 = (0);
    double dl6 = (1);
    double dl7 = (0);*/
    double dl4 = (0);
    double dl5 = (1);
    double dl6 = (-1);
    double dl7 = (0);
    // derivadas em relacao a zeta (a = xi e b = eta e c = zeta)
    /*double dl8 = (-1);
    double dl9 = (0);
    double dl10 = (0);
    double dl11 = (1);*/
    double dl8 = (0);
    double dl9 = (0);
    double dl10 = (-1);
    double dl11 = (1);

    // derivadas em relacao a xi na linha 0 da IMatrix
    dl.setElement(0, 0, dl0);
    dl.setElement(0, 1, dl1);
    dl.setElement(0, 2, dl2);
    dl.setElement(0, 3, dl3);
    // derivadas em relacao a eta na linha 1 da IMatrix
    dl.setElement(1, 0, dl4);
    dl.setElement(1, 1, dl5);
    dl.setElement(1, 2, dl6);
    dl.setElement(1, 3, dl7);
    // derivadas em relacao a zeta na linha 2 da IMatrix
    dl.setElement(2, 0, dl8);
    dl.setElement(2, 1, dl9);
    dl.setElement(2, 2, dl10);
    dl.setElement(2, 3, dl11);

    return (dl);
  }

  @Override
  public IMatrix getNaturalNodalCoords() {

    IMatrix natCoords = new IMatrix(3, 4);

    // coordenadas naturais de xi
    natCoords.setElement(0, 0, 0);
    natCoords.setElement(0, 1, 1);
    natCoords.setElement(0, 2, 0);
    natCoords.setElement(0, 3, 0);
    // coordenadas naturais de eta
    natCoords.setElement(1, 0, 0);
    natCoords.setElement(1, 1, 0);
    natCoords.setElement(1, 2, 1);
    natCoords.setElement(1, 3, 0);
    // coordenadas naturais de zeta
    natCoords.setElement(2, 0, 0);
    natCoords.setElement(2, 1, 0);
    natCoords.setElement(2, 2, 0);
    natCoords.setElement(2, 3, 1);

    return natCoords;
  }

  @Override
  public String getType() {
    return "Tetra4";
  }

  @Override
  public NaturalCoordsShape getLineShape() {
    return new L2();
  }

  @Override
  public NaturalCoordsShape getAreaShape() {
    return new T3();
  }

  @Override
  public NaturalCoordsShape getVolumeShape() {
    return new Tetra4();
  }

  @Override
  public int getIntegrationOrder() {
    return 1;
  }

  @Override
  public int[] getDerivedIntegrationOrder() {
    int[] a = { 4 };
    return a;
  }

  @Override
  public int getNumberOfNodes() {
    return 4;
  }

  // The following private methods generate the six lists of nodes of this tetrahedral shape

  @Override
  protected ArrayList<ElementNode> getNodesOfL1(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
    nodes.add(incidence.get(0));
    nodes.add(incidence.get(1));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL2(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
    nodes.add(incidence.get(1));
    nodes.add(incidence.get(3));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL3(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
    nodes.add(incidence.get(3));
    nodes.add(incidence.get(0));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL4(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
    nodes.add(incidence.get(2));
    nodes.add(incidence.get(3));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL5(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
    nodes.add(incidence.get(1));
    nodes.add(incidence.get(2));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfL6(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(2);
    nodes.add(incidence.get(2));
    nodes.add(incidence.get(0));
    return nodes;
  }

  // The following private methods generate the four areas of this tetrahedral shape

  @Override
  protected ArrayList<ElementNode> getNodesOfA1(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(3);
    nodes.add(incidence.get(0));
    nodes.add(incidence.get(1));
    nodes.add(incidence.get(3));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA2(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(3);
    nodes.add(incidence.get(1));
    nodes.add(incidence.get(2));
    nodes.add(incidence.get(3));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA3(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
    nodes.add(incidence.get(0));
    nodes.add(incidence.get(3));
    nodes.add(incidence.get(2));
    return nodes;
  }

  @Override
  protected ArrayList<ElementNode> getNodesOfA4(ArrayList<ElementNode> incidence) {
    ArrayList<ElementNode> nodes = new ArrayList<ElementNode>(4);
    nodes.add(incidence.get(0));
    nodes.add(incidence.get(2));
    nodes.add(incidence.get(1));
    return nodes;
  }
  
  /**
   * Transforms the coordinates of a provided Cartesian point to natural coordinates. This method is valid only for
   * Cartesian points that belong to linear tetrahedral elements.
   * @param cartesianPoint The provided point in Cartesian coordinates.
   * @param nodesCoords The Cartesian nodal coordinates matrix of the tetrahedral element
   * @return The local coordinates for provided point that belongs to a linear tetrahedral element.
   */
  public double[] cartesianCoordsToNaturalCoords(double[] cartesianPoint, IMatrix nodesCoords) {
    
    
    double x1 = nodesCoords.getElement(0, 0);
    double y1 = nodesCoords.getElement(0, 1);
    double z1 = nodesCoords.getElement(0, 2);
    double x2 = nodesCoords.getElement(1, 0);
    double y2 = nodesCoords.getElement(1, 1);
    double z2 = nodesCoords.getElement(1, 2);
    double x3 = nodesCoords.getElement(2, 0);
    double y3 = nodesCoords.getElement(2, 1);
    double z3 = nodesCoords.getElement(2, 2);
    double x4 = nodesCoords.getElement(3, 0);
    double y4 = nodesCoords.getElement(3, 1);
    double z4 = nodesCoords.getElement(3, 2);
    
    double v01 = (x2 * ((y3 * z4) - (y4 * z3)) + x3 * ((y4 * z2) - (y2 * z4)) + (x4 * ((y2 * z3) - (y3 * z2))));
    double v02 = (x1 * ((y4 * z3) - (y3 * z4)) + x3 * ((y1 * z4) - (y4 * z1)) + (x4 * ((y3 * z1) - (y1 * z3))));
    double v03 = (x1 * ((y2 * z4) - (y4 * z2)) + x2 * ((y4 * z1) - (y1 * z4)) + (x4 * ((y1 * z2) - (y2 * z1))));
    double v04 = (x1 * ((y3 * z2) - (y2 * z3)) + x2 * ((y1 * z3) - (y3 * z1)) + (x3 * ((y2 * z1) - (y1 * z2))));
    
    double v = (x2 - x1) * ((y2 - y3) * (z3 - z4) - (y3 - y4) * (z2 - z3)) 
        + (x3 - x2) * ((y3 - y4) * (z1 - z2) - (y1 - y2) * (z3 - z4)) 
        + (x4 - x3) * ((y1 - y2) * (z2 - z3) - (y2 - y3) * (z1 - z2));
    
    IMatrix m = new IMatrix(4, 4);
    m.setZero();
    m.setElement(0, 0, v01);
    m.setElement(1, 0, v02);
    m.setElement(2, 0, v03);
    m.setElement(3, 0, v04);
    
    m.setElement(0, 1, ((y4 - y2) * (z3 - z2)) - ((y3 - y2) * (z4 - z2)));
    m.setElement(1, 1, ((y3 - y1) * (z4 - z3)) - ((y3 - y4) * (z1 - z3)));
    m.setElement(2, 1, ((y2 - y4) * (z1 - z4)) - ((y1 - y4) * (z2 - z4)));
    m.setElement(3, 1, ((y1 - y3) * (z2 - z1)) - ((y1 - y2) * (z3 - z1)));
    
    m.setElement(0, 2, ((x3 - x2) * (z4 - z2)) - ((x4 - x2) * (z3 - z2)));
    m.setElement(1, 2, ((x4 - x3) * (z3 - z1)) - ((x1 - x3) * (z3 - z4)));
    m.setElement(2, 2, ((x1 - x4) * (z2 - z4)) - ((x2 - x4) * (z1 - z4)));
    m.setElement(3, 2, ((x2 - x1) * (z1 - z3)) - ((x3 - x1) * (z1 - z2)));
    
    m.setElement(0, 3, ((x4 - x2) * (y3 - y2)) - ((x3 - x2) * (y4 - y2)));
    m.setElement(1, 3, ((x3 - x1) * (y4 - y3)) - ((x3 - x4) * (y1 - y3)));
    m.setElement(2, 3, ((x2 - x4) * (y1 - y4)) - ((x1 - x4) * (y2 - y4)));
    m.setElement(3, 3, ((x1 - x3) * (y2 - y1)) - ((x1 - x2) * (y3 - y1)));
    
    m.scale(1.0 / v);
    
    double x = cartesianPoint[0];
    double y = cartesianPoint[1];
    double z = cartesianPoint[2];
    
    IVector p = new IVector(4);
    p.zero();
    p.setElement(0, 1.0);
    p.setElement(1, x);
    p.setElement(2, y);
    p.setElement(3, z);
    
    IVector result = m.mul(p);
    double[] r = new double[4];
    r[0] = result.getElement(0);
    r[1] = result.getElement(1);
    r[2] = result.getElement(3);
    r[3] = result.getElement(2);
    
    return r;
  }

}