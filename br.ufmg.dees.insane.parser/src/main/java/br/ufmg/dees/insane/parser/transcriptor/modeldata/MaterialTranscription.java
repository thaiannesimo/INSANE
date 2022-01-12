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
 * A class that represents the material model of ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

public class MaterialTranscription {

  private double e;
  private double n;
  private double g;
  private double ft;
  private double fractureEnery;
  private double initCrackShearStiff;
  private double intermedCrackShearStiff;
  private double criticalOpening;
  private String id;
  private String classM;

  /**
   * The constructor of this class.
   * @param e elasticity
   * @param n poisson
   * @param g shear.
   * @param id id
   * @param classe class
   */
  public MaterialTranscription(double e, double n, double g, String id, String classe) {
    super();
    this.e = e;
    this.n = n;
    this.g = g;
    this.id = id;
    this.classM = classe;
  }

  /**
   * The constructor of this class.
   * @param e elasticity
   * @param n poisson
   * @param g shear.
   */
  public MaterialTranscription(double e, double n, double g) {
    super();
    this.e = e;
    this.n = n;
    this.g = g;
    this.id = "mat1";
    this.classM = "LinearElasticIsotropic";
  }

  /**
   * The constructor of this class.
   */
  public MaterialTranscription() {
    super();
  }

  /**
   * Return the double.
   * @return the e the double.
   */
  public double getE() {
    return e;
  }

  /**
   * Set the double to e.
   * @param e the e to set
   */
  public void setE(double e) {
    this.e = e;
  }

  /**
   * Return the double.
   * @return the n the double.
   */
  public double getN() {
    return n;
  }

  /**
   * Set the double to n.
   * @param n the n to set
   */
  public void setN(double n) {
    this.n = n;
  }

  /**
   * Return the double.
   * @return the g the double.
   */
  public double getG() {
    return g;
  }

  /**
   * Set the double to g.
   * @param g the g to set
   */
  public void setG(double g) {
    this.g = g;
  }

  /**
   * Return the String.
   * @return the id the String.
   */
  public String getId() {
    return id;
  }

  /**
   * Set the String to id.
   * @param id the id to set
   */
  public void setId(String id) {
    this.id = id;
  }

  /**
   * Return the String.
   * @return the classM the String.
   */
  public String getClassM() {
    return classM;
  }

  /**
   * Set the String to classM.
   * @param classM the classM to set
   */
  public void setClassM(String classM) {
    this.classM = classM;
  }

  /**
   * Returns thr ft.
   * @return the ft
   */
  public double getFt() {
    return ft;
  }

  /**
   * Sets the ft.
   * @param ft the ft to set
   */
  public void setFt(double ft) {
    this.ft = ft;
  }

  /**
   * Returns the fractureEnery.
   * @return the fractureEnery
   */
  public double getFractureEnery() {
    return fractureEnery;
  }

  /**
   * Sets the fractureEnery.
   * @param fractureEnery the fractureEnery to set
   */
  public void setFractureEnery(double fractureEnery) {
    this.fractureEnery = fractureEnery;
  }

  /**
   * Returns the initCrackShearStiff.
   * @return the initCrackShearStiff
   */
  public double getInitCrackShearStiff() {
    return initCrackShearStiff;
  }

  /**
   * Sets the initCrackShearStiff.
   * @param initCrackShearStiff the initCrackShearStiff to set
   */
  public void setInitCrackShearStiff(double initCrackShearStiff) {
    this.initCrackShearStiff = initCrackShearStiff;
  }
  
  /**
   * Returns the intermedCrackShearStiff.
   * @return the intermedCrackShearStiff
   */
  public double getIntermedCrackShearStiff() {
    return intermedCrackShearStiff;
  }

  /**
   * Sets the intermedCrackShearStiff.
   * @param intermedCrackShearStiff the intermedCrackShearStiff to set
   */
  public void setIntermedCrackShearStiff(double intermedCrackShearStiff) {
    this.intermedCrackShearStiff = intermedCrackShearStiff;
  }
  
  /**
   * Returns the criticalOpening.
   * @return the criticalOpening
   */
  public double getCriticalOpening() {
    return this.criticalOpening;
  }

  /**
   * Sets the criticalOpening.
   * @param criticalOpening the criticalOpening to set
   */
  public void setCriticalOpening(double criticalOpening) {
    this.criticalOpening = criticalOpening;
  }

}