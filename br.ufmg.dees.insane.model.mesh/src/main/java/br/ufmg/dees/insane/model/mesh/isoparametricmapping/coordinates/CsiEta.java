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
 * A class to represent a point in the local coordinate system for triangles.
 * 
 * @author Gabriel Neves Alves Ferreira, Gabriel de Oliveira Ribeiro, Roque Luiz da Silva Pitangueira.
 * @since March, 2014
 */
public class CsiEta {

  private double coordCsi = 0.0;
  private double coordEta = 0.0;
  private int id = 0;

  /**
   * Returns coordCsi.
   * @return coordCsi
   */
  public double getCoordCsi() {
    return this.coordCsi;
  }

  /**
   * Sets coordCsi.
   * @param coordCsi The coordCsi to be set.
   */
  public void setCoordCsi(double coordCsi) {
    this.coordCsi = coordCsi;
  }

  /**
   * Returns coordEta.
   * @return coordEta
   */
  public double getCoordEta() {
    return this.coordEta;
  }

  /**
   * Sets coordEta.
   * @param coordEta The coordEta to be set.
   */
  public void setCoordEta(double coordEta) {
    this.coordEta = coordEta;
  }

  /**
   * Returns id.
   * @return id
   */
  public int getId() {
    return this.id;
  }

  /**
   * Sets id.
   * @param id The id to be set.
   */
  public void setId(int id) {
    this.id = id;
  }

  /**
   * The default constructor.
   * 
   * @param coordCsi The coordCsi to be set.
   * @param coordEta The coordEta to be set.
   * @param id The id to be set.
   */
  public CsiEta(double coordCsi, double coordEta, int id) {
    super();
    this.coordCsi = coordCsi;
    this.coordEta = coordEta;
    this.id = id;
  }

  /**
   * A method that calculates the form function related do the first vertex of
   * the quadrilateral at a point p.
   * 
   * @param p The point at which the form function will be calculated.
   * @return The value of the form function at p.
   */

  public static double formFunction1(CsiEta p) {
    double csiP = p.getCoordCsi();
    double etaP = p.getCoordEta();
    double aux1 = (csiP - 1) * (etaP - 1) / 4;
    return aux1;
  }

  /**
   * A method that calculates the form function related do the second vertex of
   * the quadrilateral at a point p.
   * 
   * @param p The point at which the form function will be calculated.
   * @return The value of the form function at p.
   */
  public static double formFunction2(CsiEta p) {
    double csiP = p.getCoordCsi();
    double etaP = p.getCoordEta();
    double aux1 = (csiP + 1) * (etaP - 1) / -4;
    return aux1;
  }

  /**
   * A method that calculates the form function related do the third vertex of
   * the quadrilateral at a point p.
   * 
   * @param p The point at which the form function will be calculated.
   * @return The value of the form function at p.
   */
  public static double formFunction3(CsiEta p) {
    double csiP = p.getCoordCsi();
    double etaP = p.getCoordEta();
    double aux1 = (csiP + 1) * (etaP + 1) / 4;
    return aux1;
  }

  /**
   * A method that calculates the form function related do the fourth vertex of
   * the quadrilateral at a point p.
   * 
   * @param p The point at which the form function will be calculated.
   * @return The value of the form function at p.
   */
  public static double formFunction4(CsiEta p) {
    double csiP = p.getCoordCsi();
    double etaP = p.getCoordEta();
    double aux1 = (csiP - 1) * (etaP + 1) / -4;
    return aux1;
  }

}