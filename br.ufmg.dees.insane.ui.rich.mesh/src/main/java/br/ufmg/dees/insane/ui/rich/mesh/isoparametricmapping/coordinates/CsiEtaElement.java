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
 * A class to represent an element in the local coordinate system for
 * quadrilaterals.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira
 * @since March, 2014.
 */
public class CsiEtaElement {

  private CsiEta[] knotList = null;
  private int id = 0;
  private int nKnots = 0;

  /**
   * Returns knotList.
   * @return knotList
   */
  public CsiEta[] getKnotList() {
    return knotList;
  }

  /**
   * Sets knotList.
   * @param k The knotList to be set.
   */
  public void setKnotList(CsiEta[] k) {
    this.knotList = k;
  }

  /**
   * Returns id.
   * @return id
   */
  public int getId() {
    return id;
  }

  /**
   * Sets id.
   * @param id The id to be set.
   */
  public void setId(int id) {
    this.id = id;
  }

  /**
   * Returns nKnots.
   * @return nKnots
   */
  public int getnKnots() {
    return nKnots;
  }

  /**
   * Sets nKnots.
   * @param n The nKnots to be set.
   */
  public void setnKnots(int n) {
    this.nKnots = n;
  }

  /**
   * A method to return the knot at a desired position in the knotList.
   * 
   * @param k The position of the desired knot to be returned.
   * @return The knot at position k.
   */
  public CsiEta getKnot(int k) {
    return this.knotList[k];
  }

  /**
   * A method to set a knot at a desired position in the knotList.
   * 
   * @param n The position at which the desired knot will be set.
   * @param p The knot to be set at position n.
   */
  public void setKnot(int n, CsiEta p) {
    this.knotList[n] = p;
  }

  /**
   * The default constructor.
   * 
   * @param k The nKnots to be set.
   * @param id The id to be set.
   */
  public CsiEtaElement(int k, int id) {
    super();
    this.knotList = new CsiEta[k + 1];
    this.nKnots = k;
    this.id = id;
  }

  /**
   * A method to create the knotList.
   * 
   * @param n The size of the knotList to be created.
   */
  public void createKnotList(int n) {
    this.knotList = new CsiEta[n + 1];
  }

}