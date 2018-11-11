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

package br.ufmg.dees.insane.ui.rich.mesh.isoparametricmapping.coordinates;

/**
 * A class to represent the mesh in the local coordinate system for
 * quadrilaterals.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira
 * @since March, 2014.
 */
public class CsiEtaMesh {

  private CsiEta[] mesh = null;
  private CsiEtaElement[] elementList = null;
  private int nPoints = 0;
  private int hzDivisions = 0;
  private int vtDivisions = 0;
  private int nElements = 0;

  /**
   * Returns mesh.
   * @return mesh
   */
  public CsiEta[] getMesh() {
    return mesh;
  }

  /**
   * Sets mesh.
   * @param m The mesh to be set.
   */
  public void setMesh(CsiEta[] m) {
    this.mesh = m;
  }

  /**
   * Returns elementList.
   * @return elementList
   */
  public CsiEtaElement[] getElementList() {
    return elementList;
  }

  /**
   * Sets elementList.
   * @param l The elementList to be set.
   */
  public void setElementList(CsiEtaElement[] l) {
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
   * Returns hzDivisions.
   * @return hzDivisions
   */
  public int getHzDivisions() {
    return hzDivisions;
  }

  /**
   * Sets hzDivisions.
   * @param h The hzDivisions to be set.
   */
  public void setHzDivisions(int h) {
    this.hzDivisions = h;
  }

  /**
   * Returns vtDivisions.
   * @return vtDivisions
   */
  public int getVtDivisions() {
    return vtDivisions;
  }

  /**
   * Sets vtDivisions.
   * @param v The vtDivisions to be set.
   */
  public void setVtDivisions(int v) {
    this.vtDivisions = v;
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
   * @param n The nElements to be set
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
  public CsiEta getPoint(int p) {
    return this.mesh[p];
  }

  /**
   * A method to return the element at a desired position in the elementList.
   * 
   * @param e The position of the desired element to be returned.
   * @return The knot at position k.
   */
  public CsiEtaElement getElement(int e) {
    return this.elementList[e];
  }

  /**
   * A method to set a knot at a desired position in the mesh.
   * 
   * @param n The position at which the desired knot will be set.
   * @param p The knot to be set at position n.
   */
  public void setPoint(int n, CsiEta p) {
    this.mesh[n] = p;
  }

  /**
   * A method to set a element at a desired position in the elementList.
   * 
   * @param n The position at which the desired element will be set.
   * @param e The element to be set at position n.
   */
  public void setElement(int n, CsiEtaElement e) {
    this.elementList[n] = e;
  }

  /**
   * The default constructor.
   * 
   * @param h The hzDivisions to be set.
   * @param v The vtDivisions to be set.
   * @param p The nPoints to be set.
   */
  public CsiEtaMesh(int h, int v, int p) {
    super();
    this.mesh = new CsiEta[p + 1];
    this.nPoints = p;
    this.hzDivisions = h;
    this.vtDivisions = v;
  }

  /**
   * The default constructor.
   */
  public CsiEtaMesh() {
    super();
    this.mesh = new CsiEta[0];
    this.nPoints = 0;
    this.hzDivisions = 0;
    this.vtDivisions = 0;
  }

  /**
   * A method to create the mesh.
   * 
   * @param n The size of the mesh to be created.
   */
  public void createMesh(int n) {
    this.mesh = new CsiEta[n + 1];
  }

  /**
   * A method to create the elementList.
   * 
   * @param n The size of the elementList to be created.
   */
  public void createElementList(int n) {
    this.elementList = new CsiEtaElement[n + 1];
  }

  /**
   * A method that generates the local mesh.
   * 
   * @param h The number of horizontal divisions.
   * @param v The number of vertical divisions.
   */
  public void generateMesh(int h, int v) {
    int n = (h + 1) * (v + 1);
    this.createMesh(n);
    this.createElementList(h * v);
    this.setHzDivisions(h);
    this.setVtDivisions(v);
    this.setnPoints(n);
    setnElements(h * v);

    double auxH = (double) h;
    double auxV = (double) v;
    int cont = 1;

    for (int i = 1; i < v + 2; i++) {

      double auxi = (double) i - 1;
      double eta = -1 + auxi * (2 / auxV);

      for (int j = 1; j < h + 2; j++) {

        double auxj = (double) j - 1;
        double csi = -1 + auxj * (2 / auxH);
        this.setPoint(cont, new CsiEta(csi, eta, cont));
        cont += 1;

      }
    }

    for (int i = 1; i < v + 1; i++) {
      for (int j = 1; j < h + 1; j++) {

        int nElement = (i - 1) * h + j;

        CsiEtaElement e = new CsiEtaElement(12, nElement);

        e.setKnot(1, this.getPoint(nElement + i - 1));
        e.setKnot(4, this.getPoint(nElement + i));
        e.setKnot(7, this.getPoint(nElement + i + h + 1));
        e.setKnot(10, this.getPoint(nElement + i + h));

        e.setKnot(2, new CsiEta(e.getKnot(1).getCoordCsi() + (2 / (3 * auxH)), e.getKnot(1).getCoordEta(), cont));
        cont += 1;
        e.setKnot(3, new CsiEta(e.getKnot(1).getCoordCsi() + (4 / (3 * auxH)), e.getKnot(1).getCoordEta(), cont));
        cont += 1;
        e.setKnot(5, new CsiEta(e.getKnot(4).getCoordCsi(), e.getKnot(4).getCoordEta() + (2 / (3 * auxV)), cont));
        cont += 1;
        e.setKnot(6, new CsiEta(e.getKnot(4).getCoordCsi(), e.getKnot(4).getCoordEta() + (4 / (3 * auxV)), cont));
        cont += 1;
        e.setKnot(8, new CsiEta(e.getKnot(7).getCoordCsi() - (2 / (3 * auxH)), e.getKnot(7).getCoordEta(), cont));
        cont += 1;
        e.setKnot(9, new CsiEta(e.getKnot(7).getCoordCsi() - (4 / (3 * auxH)), e.getKnot(7).getCoordEta(), cont));
        cont += 1;
        e.setKnot(11, new CsiEta(e.getKnot(10).getCoordCsi(), e.getKnot(10).getCoordEta() - (2 / (3 * auxV)), cont));
        cont += 1;
        e.setKnot(12, new CsiEta(e.getKnot(10).getCoordCsi(), e.getKnot(10).getCoordEta() - (4 / (3 * auxV)), cont));
        cont += 1;

        this.setElement(nElement, e);

      }
    }
  }

}