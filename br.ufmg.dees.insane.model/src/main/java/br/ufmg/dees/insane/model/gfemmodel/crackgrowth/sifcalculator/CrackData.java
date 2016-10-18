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

package br.ufmg.dees.insane.model.gfemmodel.crackgrowth.sifcalculator;

import br.ufmg.dees.insane.model.femmodel.element.Element;

import java.util.ArrayList;

/**
 * A class storing all data related to the crack to calculate SIF for LEFM.
 * 
 * @author Mohammad Malekan, Felicio Barros
 * @since June 2016
 */
public class CrackData {
  private int[] crackModes;
  private double analyticKI;
  private double analyticKII;
  private ArrayList<String> crackEdgeNodes = new ArrayList<String>();
  private ArrayList<Double> crackTipPoint = new ArrayList<Double>();
  private double crackDirectionAngle;
  private ArrayList<String> elementsIntersectedByCrack;
  private Element crackTipElement;
  private double integralRadiusMultiplier;

  public ArrayList<Double> getCrackTipPoint() {
    return crackTipPoint;
  }

  public void setCrackTipPoint(ArrayList<Double> crackTipPoint) {
    this.crackTipPoint = crackTipPoint;
  }

  public int[] getCrackModes() {
    return crackModes;
  }

  public void setCrackModes(int[] crackModes) {
    this.crackModes = crackModes;
  }

  public double getAnalyticKI() {
    return analyticKI;
  }

  public void setAnalyticKI(double analyticKI) {
    this.analyticKI = analyticKI;
  }

  public double getAnalyticKII() {
    return analyticKII;
  }

  public void setAnalyticKII(double analyticKII) {
    this.analyticKII = analyticKII;
  }

  public ArrayList<String> getCrackEdgeNodes() {
    return crackEdgeNodes;
  }

  public void setCrackEdgeNodes(ArrayList<String> crackEdgeNodes) {
    this.crackEdgeNodes = crackEdgeNodes;
  }

  public double getCrackDirectionAngle() {
    return crackDirectionAngle;
  }

  public void setCrackDirectionAngle(double crackDirecAngle) {
    this.crackDirectionAngle = crackDirecAngle;
  }

  public ArrayList<String> getElemIntersectedByCrack() {
    return elementsIntersectedByCrack;
  }

  public void setElemIntersectedByCrack(ArrayList<String> elemIntersectedCrack) {
    this.elementsIntersectedByCrack = elemIntersectedCrack;
  }

  public Element getCrackTipElement() {
    return crackTipElement;
  }

  public void setCrackTipElement(Element crackTipElement) {
    this.crackTipElement = crackTipElement;
  }

  public double getIntegralRadiusMultiplier() {
    return integralRadiusMultiplier;
  }

  public void setIntegralRadiusMultiplier(double integralRadiusMultiplier) {
    this.integralRadiusMultiplier = integralRadiusMultiplier;
  }

}