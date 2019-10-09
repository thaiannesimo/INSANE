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
 * A class that represents the model's GFEM discontinuity to be used when importing VTK files.
 * @author Kelson Wolff & Roque Pitangueira
 * @since July 2017
 */
public class SurfaceDiscontinuityTranscription {
  
  private String discontinuityClass;
  private String solidFile;
  private String surfaceDiscontinuityFile;
  private int numberOfIntegrationPoints;

  /**
   * The constructor of this class.
   */
  public SurfaceDiscontinuityTranscription() {
    // TODO Auto-generated constructor stub
  }

  /**
   * Returns the discontinuityClass.
   * @return the discontinuityClass
   */
  public String getDiscontinuityClass() {
    return discontinuityClass;
  }

  /**
   * Sets the discontinuityClass.
   * @param discontinuityClass the discontinuityClass to set
   */
  public void setDiscontinuityClass(String discontinuityClass) {
    this.discontinuityClass = discontinuityClass;
  }

  /**
   * Returns the solidFile.
   * @return the solidFile
   */
  public String getSolidFile() {
    return solidFile;
  }

  /**
   * Sets the solidFile.
   * @param solidFile the solidFile to set
   */
  public void setSolidFile(String solidFile) {
    this.solidFile = solidFile;
  }

  /**
   * Returns the surfaceDiscontinuityFile.
   * @return the surfaceDiscontinuityFile
   */
  public String getSurfaceDiscontinuityFile() {
    return surfaceDiscontinuityFile;
  }

  /**
   * Sets the surfaceDiscontinuityFile.
   * @param surfaceDiscontinuityFile the surfaceDiscontinuityFile to set
   */
  public void setSurfaceDiscontinuityFile(String surfaceDiscontinuityFile) {
    this.surfaceDiscontinuityFile = surfaceDiscontinuityFile;
  }

  /**
   * Returns the numberOfIntegrationPoints.
   * @return the numberOfIntegrationPoints
   */
  public int getNumberOfIntegrationPoints() {
    return numberOfIntegrationPoints;
  }

  /**
   * Sets the numberOfIntegrationPoints.
   * @param numberOfIntegrationPoints the numberOfIntegrationPoints to set
   */
  public void setNumberOfIntegrationPoints(int numberOfIntegrationPoints) {
    this.numberOfIntegrationPoints = numberOfIntegrationPoints;
  }

}
