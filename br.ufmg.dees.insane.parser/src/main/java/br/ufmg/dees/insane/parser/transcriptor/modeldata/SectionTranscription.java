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

package br.ufmg.dees.insane.parser.transcriptor.modeldata;

/**
 * A class that represents the section in the model of ANSYS.
 * 
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class SectionTranscription {

  private double a;
  private double ix;
  private double iy;
  private double iz;
  private String id;
  private double h;
  private double t;
  private String classe;
  private MaterialTranscription mat;

  /**
   * The constructor of this class.
   * 
   * @param a area
   * @param ix inertia x
   * @param iy inertia y
   * @param iz inertia z
   * @param id id
   * @param h height
   * @param t thickness
   * @param classe class
   * @param mat material
   */
  public SectionTranscription(double a, double ix, double iy, double iz, String id, double h, double t, String classe,
      MaterialTranscription mat) {
    super();
    this.a = a;
    this.ix = ix;
    this.iy = iy;
    this.iz = iz;
    this.id = id;
    this.h = h;
    this.t = t;
    this.classe = classe;
    this.mat = mat;
  }

  /**
   * The constructor of this class.
   * 
   * @param id id
   * @param mat material
   */
  public SectionTranscription(String id, MaterialTranscription mat) {
    super();
    this.a = 0.0;
    this.ix = 0.0;
    this.iy = 0.0;
    this.iz = 0.0;
    this.id = id;
    this.h = 0.0;
    this.t = 1.0;
    this.classe = "PrescribedDegeneration";
    this.mat = mat;
  }

  /**
   * The constructor of this class.
   */
  public SectionTranscription() {
    super();
  }

  /**
   * Return the double.
   * 
   * @return the a the double.
   */
  public double getA() {
    return a;
  }

  /**
   * Set the double to a.
   * 
   * @param a the a to set
   */
  public void setA(double a) {
    this.a = a;
  }

  /**
   * Return the double.
   * 
   * @return the ix the double.
   */
  public double getIx() {
    return ix;
  }

  /**
   * Set the double to ix.
   * 
   * @param ix the ix to set
   */
  public void setIx(double ix) {
    this.ix = ix;
  }

  /**
   * Return the double.
   * 
   * @return the iy the double.
   */
  public double getIy() {
    return iy;
  }

  /**
   * Set the double to iy.
   * 
   * @param iy the iy to set
   */
  public void setIy(double iy) {
    this.iy = iy;
  }

  /**
   * Return the double.
   * 
   * @return the iz the double.
   */
  public double getIz() {
    return iz;
  }

  /**
   * Set the double to iz.
   * 
   * @param iz the iz to set
   */
  public void setIz(double iz) {
    this.iz = iz;
  }

  /**
   * Return the String.
   * 
   * @return the id the String.
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * 
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the double.
   * 
   * @return the h the double.
   */
  public double getH() {
    return h;
  }

  /**
   * Set the double to h.
   * 
   * @param h the h to set
   */
  public void setH(double h) {
    this.h = h;
  }

  /**
   * Return the double.
   * 
   * @return the t the double.
   */
  public double getT() {
    return t;
  }

  /**
   * Set the double to t.
   * 
   * @param t the t to set
   */
  public void setT(double t) {
    this.t = t;
  }

  /**
   * Return the String.
   * 
   * @return the classe the String.
   */
  public String getClasse() {
    return classe;
  }

  /**
   * Set the String to classe.
   * 
   * @param classe the classe to set
   */
  public void setClasse(String classe) {
    this.classe = classe;
  }

  /**
   * Return the MaterialTranscription.
   * 
   * @return the mat the MaterialTranscription.
   */
  public MaterialTranscription getMat() {
    return mat;
  }

  /**
   * Set the MaterialTranscription to mat.
   * 
   * @param mat the mat to set
   */
  public void setMat(MaterialTranscription mat) {
    this.mat = mat;
  }

}
