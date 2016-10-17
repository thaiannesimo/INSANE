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
 * A class that represents the model for the enrichment of the ANSYS.
 * @author Igor Silva & Samuel Penna
 * @since 14/12/2011
 */

/**
 * @author Samuel Silva Penna
 *
 */
public class EnrichedTranscription {

  private String id;
  private String classE;
  private int[][] g;
  private int nG;

  /**
   * The constructor of this class.
   * 
   * @param id id
   * @param classe class
   * @param g g
   * @param nG ng.
   */
  public EnrichedTranscription(String id, String classe, int[][] g, int nG) {
    super();
    this.id = id;
    this.classE = classe;
    this.g = g;
    this.nG = nG;
  }

  /**
   * The constructor of this class.
   * 
   * @param id id
   * @param nG ng.
   */
  public EnrichedTranscription(String id, int nG) {
    super();
    this.id = id;
    this.classE = "PolynomialEnrichment";
    this.g = new int[3][nG];
    this.nG = nG;
  }

  /**
   * The constructor of this class.
   * 
   * @param id id
   */
  public EnrichedTranscription(String id) {
    super();
    this.id = id;
  }

  /**
   * The constructor of this class.
   */
  public EnrichedTranscription() {
    super();
  }

  /**
   * @param x x
   * @param y y
   * @param z z
   * @return array
   */
  public int[][] fillingEnrichment(int[] x, int[] y, int[] z) {
    int[][] g = new int[3][this.getnG()];

    for (int i = 0; i < 3; i++) {
      if (i == 0) {
        g[i] = x;
      } else if (i == 1) {
        g[i] = y;
      } else if (i == 2) {
        g[i] = z;
      }
    }

    return g;
  }

  /**
   * @param n n
   * @return string
   */
  public String printG(int n) {
    String s = "";

    for (int i = 0; i < this.getnG() - 1; i++) {
      s += this.getG()[n][i] + " ";
    }
    for (int i = this.getnG() - 1; i < this.getnG(); i++) {
      s += this.getG()[n][i] + "";
    }

    return s;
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
   * Return the String.
   * 
   * @return the classE the String.
   */
  public String getClassE() {
    return classE;
  }

  /**
   * Set the String to classE.
   * 
   * @param classE the classE to set
   */
  public void setClassE(String classE) {
    this.classE = classE;
  }

  /**
   * Return the int[][].
   * 
   * @return the g the int[][].
   */
  public int[][] getG() {
    return g;
  }

  /**
   * Set the int[][] to g.
   * 
   * @param g the g to set
   */
  public void setG(int[][] g) {
    this.g = g;
  }

  /**
   * Return the int.
   * 
   * @return the nG the int.
   */
  public int getnG() {
    return nG;
  }

  /**
   * Set the int to nG.
   * 
   * @param nG the nG to set
   */
  public void setnG(int nG) {
    this.nG = nG;
  }

}
