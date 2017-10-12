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

package br.ufmg.dees.insane.commons.visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class NodalLoadVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color;
  private Color colorRx;
  private Color colorRy;
  private Color colorRz;
  private Color colorMx;
  private Color colorMy;
  private Color colorMz;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private int labelSize;
  private int coordsSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isCoordsOn;
  private boolean isOn;
  private boolean isStateOn;
  private Color stateColor;
  private byte labelPlace;

  /**
   * The Constructor method for this class.
   */
  public NodalLoadVisualizable() {
    setDefault();
  }

  @Override
  public void setDefault() {
    color = Color.BLUE;
    label = "";
    labelColor = Color.RED;
    labelFontType = "Arial";
    labelSize = 10;
    coordsSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isCoordsOn = false;
    isOn = false;
    isStateOn = false;
    stateColor = Color.GREEN;
    colorRx = Color.BLUE;
    colorRy = Color.RED;
    colorRz = Color.GREEN;
    colorMx = Color.BLUE;
    colorMy = Color.RED;
    colorMz = Color.GREEN;
    labelPlace = (byte) 1;
  }

  /**
   * The method return the getColor.
   * @return the color
   */
  public Color getColor() {
    return color;
  }

  /**
   * The method sets the Color.
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * The method return the getColorRX.
   * @return the colorRX
   */
  public Color getColorRx() {
    return colorRx;
  }

  /**
   * The method sets the Color.
   * @param colorRx the colorRX to set
   */
  public void setColorRx(Color colorRx) {
    this.colorRx = colorRx;
  }

  /**
   * The method return the getColorRY.
   * @return the colorRY
   */
  public Color getColorRy() {
    return colorRy;
  }

  /**
   * The method sets the Color.
   * @param colorRy the colorRY to set
   */
  public void setColorRy(Color colorRy) {
    this.colorRy = colorRy;
  }

  /**
   * The method return the getColorRZ.
   * @return the colorRZ
   */
  public Color getColorRz() {
    return colorRz;
  }

  /**
   * The method sets the Color.
   * @param colorRz the colorRZ to set
   */
  public void setColorRz(Color colorRz) {
    this.colorRz = colorRz;
  }

  /**
   * The method return the getColorMX.
   * @return the colorMX
   */
  public Color getColorMx() {
    return colorMx;
  }

  /**
   * The method sets the Color.
   * @param colorMx the colorMX to set
   */
  public void setColorMx(Color colorMx) {
    this.colorMx = colorMx;
  }

  /**
   * The method return the getColorMY.
   * @return the colorMY
   */
  public Color getColorMy() {
    return colorMy;
  }

  /**
   * The method sets the Color.
   * @param colorMy the colorMY to set
   */
  public void setColorMy(Color colorMy) {
    this.colorMy = colorMy;
  }

  /**
   * The method return the getColorMZ.
   * @return the colorMZ
   */
  public Color getColorMz() {
    return colorMz;
  }

  /**
   * The method sets the Color.
   * @param colorMz the colorMZ to set
   */
  public void setColorMz(Color colorMz) {
    this.colorMz = colorMz;
  }

  /**
   * The method return the getLabel.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * The method sets the String.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method return the getLabelColor.
   * @return the labelColor
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /**
   * The method sets the Color.
   * @param labelColor the labelColor to set
   */
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * The method return the getLabelFontType.
   * @return the labelFontType
   */
  public String getLabelFontType() {
    return labelFontType;
  }

  /**
   * The method sets the String.
   * @param labelFontType the labelFontType to set
   */
  public void setLabelFontType(String labelFontType) {
    this.labelFontType = labelFontType;
  }

  /**
   * The method return the getLabelSize.
   * @return the labelSize
   */
  public int getLabelSize() {
    return labelSize;
  }

  /**
   * The method sets the labelSize.
   * @param labelSize the labelSize to set
   */
  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /**
   * The method return the getLabelStyle.
   * @return the labelStyle
   */
  public byte getLabelStyle() {
    return labelStyle;
  }

  /**
   * The method sets the byte.
   * @param labelStyle the labelStyle to set
   */
  public void setLabelStyle(byte labelStyle) {
    this.labelStyle = labelStyle;
  }

  /**
   * The method return the isLabelOn.
   * @return the isLabelOn
   */
  public boolean isLabelOn() {
    return isLabelOn;
  }

  /**
   * The method sets the boolean.
   * @param isLabelOn the isLabelOn to set
   */
  public void setLabelOn(boolean isLabelOn) {
    this.isLabelOn = isLabelOn;
  }

  /**
   * The method return the isOn.
   * @return the isOn
   */
  public boolean isOn() {
    return isOn;
  }

  /**
   * The method sets the boolean.
   * @param isOn the isOn to set
   */
  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  /**
   * The method return the isStateOn.
   * @return the isStateOn
   */
  public boolean isStateOn() {
    return isStateOn;
  }

  /**
   * The method sets the boolean.
   * @param isStateOn the isStateOn to set
   */
  public void setStateOn(boolean isStateOn) {
    this.isStateOn = isStateOn;
  }

  /**
   * The method return the getStateColor.
   * @return the stateColor
   */
  public Color getStateColor() {
    return stateColor;
  }

  /**
   * The method sets the Color.
   * @param stateColor the stateColor to set
   */
  public void setStateColor(Color stateColor) {
    this.stateColor = stateColor;
  }

  /**
   * The method return the getLabelPlace.
   * @return the labelPlace
   */
  public byte getLabelPlace() {
    return labelPlace;
  }

  /**
   * The method sets the byte.
   * @param labelPlace the labelPlace to set
   */
  public void setLabelPlace(byte labelPlace) {
    this.labelPlace = labelPlace;
  }

  /**
   * Returns the coordsSize.
   * @return the coordsSize
   */
  public int getCoordsSize() {
    return coordsSize;
  }

  /**
   * Sets the coordsSize.
   * @param coordsSize the coordsSize to set
   */
  public void setCoordsSize(int coordsSize) {
    this.coordsSize = coordsSize;
  }

  /**
   * Returns the isCoordsOn.
   * @return the isCoordsOn
   */
  public boolean isCoordsOn() {
    return isCoordsOn;
  }

  /**
   * Sets the isCoordsOn.
   * @param isCoordsOn the isCoordsOn to set
   */
  public void setCoordsOn(boolean isCoordsOn) {
    this.isCoordsOn = isCoordsOn;
  }

}