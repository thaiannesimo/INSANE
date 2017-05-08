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

package br.ufmg.dees.insane.solution.jintegral;

import java.util.ArrayList;

/**
 * A class representing a J integral path calculation for LEFM crack propagation process.
 * @author Mohammad Malekan, Samuel Penna, Felicio Barros, Roque Pitangueira
 * @since June 2016
 */
public class JIntegralPath {

  private ArrayList<Double> crackTipPoint = new ArrayList<Double>();
  private ArrayList<Double> pathStartingPoint = new ArrayList<Double>();
  private double pathOuterRadius;
  private double pathInnerRadius;
  private int numberOfElementLayers;
  private ArrayList<String> elementOnPath;
  private double crackDircetionAngle;

  public double getCrackDircetionAngle() {
    return crackDircetionAngle;
  }

  public void setCrackDircetionAngle(double crackDircetionAngle) {
    this.crackDircetionAngle = crackDircetionAngle;
  }

  /**
   * Returns crackTipPoint.
   * @return crackTipPoint
   */
  public ArrayList<Double> getCrackTipPoint() {
    return crackTipPoint;
  }

  /**
   * Sets crackTipPoint.
   * @param crackTipPoint points
   */
  public void setCrackTipPoint(ArrayList<Double> crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  /**
   * Returns pathOuterRadius.
   * @return pathOuterRadius
   */
  public double getPathOuterRadius() {
    return pathOuterRadius;
  }

  /**
   * Sets pathOuterRadius.
   * @param pathOuterRadius pathOuterRadius
   */
  public void setPathOuterRadius(double pathOuterRadius) {
    this.pathOuterRadius = pathOuterRadius;
  }

  /**
   * Returns pathInnerRadius.
   * @return pathInnerRadius
   */
  public double getpPathInnerRadius() {
    return pathInnerRadius;
  }

  /**
   * Sets pathInnerRadius.
   * @param pathInnerRadius pathInnerRadius
   */
  public void setPathInnerRadius(double pathInnerRadius) {
    this.pathInnerRadius = pathInnerRadius;
  }

  /**
   * Returns crackTipPoint.
   * @return crackTipPoint
   */
  public ArrayList<Double> getPathStartingPoint() {
    return pathStartingPoint;
  }

  /**
   * Sets PathStartingPoint.
   * @param pathStartingPoint pathStartingPoint
   */
  public void setPathStartingPoint(ArrayList<Double> pathStartingPoint) {
    this.pathStartingPoint = pathStartingPoint;
  }

  /**
   * Returns numberOfElementLayers.
   * @return numberOfElementLayers
   */
  public int getNumberOfElementLayers() {
    return numberOfElementLayers;
  }

  /**
   * Sets numberOfElementLayers.
   * @param numberOfElementLayers number
   */
  public void setNumberOfElementLayers(int numberOfElementLayers) {
    this.numberOfElementLayers = numberOfElementLayers;
  }

  public ArrayList<String> getElementOnPath() {
    return elementOnPath;
  }

  public void setElementOnPath(ArrayList<String> elementOnPath) {
    this.elementOnPath = elementOnPath;
  }
  
}