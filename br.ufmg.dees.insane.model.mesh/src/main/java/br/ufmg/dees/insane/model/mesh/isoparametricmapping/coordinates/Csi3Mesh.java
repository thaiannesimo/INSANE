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

package br.ufmg.dees.insane.model.mesh.isoparametricmapping.coordinates;

/**
 * A class to represent the mesh in the local coordinate system for triangles.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira.
 * @since March, 2014.
 */
public class Csi3Mesh {
  private Csi3[] mesh = null;
  private Csi3Element[] elementList = null;
  private int nPoints = 0;
  private int divisions = 0;
  private int nElements = 0;

  /**
   * Returns mesh.
   * @return mesh
   */
  public Csi3[] getMesh() {
    return mesh;
  }

  /**
   * Sets mesh.
   * @param m The mesh to be set.
   */
  public void setMesh(Csi3[] m) {
    this.mesh = m;
  }

  /**
   * Returns elementList.
   * @return elementList
   */
  public Csi3Element[] getElementList() {
    return elementList;
  }

  /**
   * Sets elementList.
   * @param l The elementList to be set.
   */
  public void setElementList(Csi3Element[] l) {
    this.elementList = l;
  }

  /**
   * Returns nPoints.
   * @return nPoints
   */
  public int getnPoints() {
    return nPoints;
  }

  /**
   * Sets nPoints.
   * @param nPoints The nPoints to be set.
   */
  public void setnPoints(int nPoints) {
    this.nPoints = nPoints;
  }

  /**
   * Returns divisions.
   * @return divisions
   */
  public int getDivisions() {
    return divisions;
  }

  /**
   * Sets divisions.
   * @param d The divisions to be set.
   */
  public void setDivisions(int d) {
    this.divisions = d;
  }

  /**
   * Returns nElements.
   * @return nElements
   */
  public int getnElements() {
    return nElements;
  }

  /**
   * Sets nElements.
   * @param n The nElements to be set.
   */
  public void setnElements(int n) {
    this.nElements = n;
  }

  /**
   * A method to return the knot at a desired position in the mesh.
   * 
   * @param p The position of the desired knot to be returned.
   * @return The knot at position k.
   */
  public Csi3 getPoint(int p) {
    return this.mesh[p];
  }

  /**
   * A method to return the element at a desired position in the elementList.
   * 
   * @param e The position of the desired element to be returned.
   * @return The knot at position k.
   */
  public Csi3Element getElement(int e) {
    return this.elementList[e];
  }

  /**
   * A method to set a knot at a desired position in the mesh.
   * 
   * @param n The position at which the desired knot will be set.
   * @param p The knot to be set at position n.
   */
  public void setPoint(int n, Csi3 p) {
    this.mesh[n] = p;
  }

  /**
   * A method to set a element at a desired position in the elementList.
   * 
   * @param n The position at which the desired element will be set.
   * @param e The element to be set at position n.
   */
  public void setElement(int n, Csi3Element e) {
    this.elementList[n] = e;
  }

  /**
   * The default constructor.
   * 
   * @param d The divisions to be set.
   * @param p The nPoints to be set.
   */
  public Csi3Mesh(int d, int p) {
    super();
    this.mesh = new Csi3[p + 1];
    this.nPoints = p;
    this.divisions = d;
  }

  /**
   * The default constructor.
   */
  public Csi3Mesh() {
    super();
    this.mesh = new Csi3[0];
    this.nPoints = 0;
    this.divisions = 0;
  }

  /**
   * A method to create the mesh.
   * 
   * @param n The size of the mesh to be created.
   */
  public void createMesh(int n) {
    this.mesh = new Csi3[n + 1];
  }

  /**
   * A method to create the elementList.
   * 
   * @param n The size of the elementList to be created.
   */
  public void createElementList(int n) {
    this.elementList = new Csi3Element[n + 1];
  }

  /**
   * A method that generates the local mesh.
   * 
   * @param d The number of divisions at the edges of the original triangle.
   */
  public void generateMesh(int d) {
    int n = (int) ((d + 2) * (d + 1)) / 2;
    this.createMesh(n);
    int el = d * d;
    this.createElementList(el);
    this.setnElements(el);
    this.setDivisions(d);
    this.setnPoints(n);

    double auxD = (double) d;
    int cont = 1;

    for (int i = 1; i <= d + 1; i++) {

      double csi3 = (i - 1) / auxD;

      for (int j = 1; j <= d + 2 - i; j++) {

        double csi2 = (j - 1) / auxD;
        double csi1 = 1 - (csi2 + csi3);

        Csi3 p = new Csi3(csi1, csi2, csi3, cont);
        this.setPoint(cont, p);

        cont += 1;

      }
    }

    cont = 0;
    int contp = 0;
    int conte = 1;

    for (int i = 1; i < d + 2; i++) {

      for (int j = 1; j < d + 2 - i; j++) {

        int nElement = conte;
        Csi3Element e = new Csi3Element(10, nElement);

        double csi1o = this.getPoint(contp + 1).getCsi1();
        double csi2o = this.getPoint(contp + 2).getCsi2();
        double csi3o = this.getPoint(contp + d + 3 - i).getCsi3();
        double delta = 1.0 / (3 * auxD);

        e.setKnot(1, new Csi3(csi1o, csi2o - 3 * delta, csi3o - 3 * delta, 1));
        e.setKnot(2, new Csi3(csi1o - 1 * delta, csi2o - 2 * delta, csi3o - 3 * delta, 2));
        e.setKnot(3, new Csi3(csi1o - 2 * delta, csi2o - 1 * delta, csi3o - 3 * delta, 3));
        e.setKnot(4, new Csi3(csi1o - 3 * delta, csi2o, csi3o - 3 * delta, 4));
        e.setKnot(5, new Csi3(csi1o - 3 * delta, csi2o - 1 * delta, csi3o - 2 * delta, 5));
        e.setKnot(6, new Csi3(csi1o - 3 * delta, csi2o - 2 * delta, csi3o - 1 * delta, 6));
        e.setKnot(7, new Csi3(csi1o - 3 * delta, csi2o - 3 * delta, csi3o, 7));
        e.setKnot(8, new Csi3(csi1o - 2 * delta, csi2o - 3 * delta, csi3o - 1 * delta, 8));
        e.setKnot(9, new Csi3(csi1o - 1 * delta, csi2o - 3 * delta, csi3o - 2 * delta, 9));
        e.setKnot(10, new Csi3(csi1o - 2 * delta, csi2o - 2 * delta, csi3o - 2 * delta, 10));

        this.setElement(nElement, e);
        conte += 1;

        if (j != d + 1 - i) {

          csi1o = this.getPoint(contp + 2).getCsi1();
          csi2o = this.getPoint(contp + d + 4 - i).getCsi2();
          csi3o = this.getPoint(contp + d + 3 - i).getCsi3();

          int nElement2 = conte;
          Csi3Element e2 = new Csi3Element(10, nElement2);
          e2.setKnot(1, new Csi3(csi1o, csi2o - 3 * delta, csi3o - 3 * delta, 1));
          e2.setKnot(2, new Csi3(csi1o - 1 * delta, csi2o - 2 * delta, csi3o - 3 * delta, 2));
          e2.setKnot(3, new Csi3(csi1o - 2 * delta, csi2o - 1 * delta, csi3o - 3 * delta, 3));
          e2.setKnot(4, new Csi3(csi1o - 3 * delta, csi2o, csi3o - 3 * delta, 4));
          e2.setKnot(5, new Csi3(csi1o - 3 * delta, csi2o - 1 * delta, csi3o - 2 * delta, 5));
          e2.setKnot(6, new Csi3(csi1o - 3 * delta, csi2o - 2 * delta, csi3o - 1 * delta, 6));
          e2.setKnot(7, new Csi3(csi1o - 3 * delta, csi2o - 3 * delta, csi3o, 7));
          e2.setKnot(8, new Csi3(csi1o - 2 * delta, csi2o - 3 * delta, csi3o - 1 * delta, 8));
          e2.setKnot(9, new Csi3(csi1o - 1 * delta, csi2o - 3 * delta, csi3o - 2 * delta, 9));
          e2.setKnot(10, new Csi3(csi1o - 2 * delta, csi2o - 2 * delta, csi3o - 2 * delta, 10));

          this.setElement(nElement2, e2);
          conte += 1;
        }

        if (j == d + 1 - i) {
          contp += 2;
        } else {
          contp += 1;
        }

      }

      cont += 2 * (d - i) - 1;

    }

  }

}
