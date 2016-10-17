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
 * @author Penna, Samuel
 * @since October 2007
 */
public class ElementLoadVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color;
  private Color colorPointLoad;
  private Color colorLineLoad;
  private Color colorAreaLoad;
  private Color colorVolumeLoad;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private boolean isAxisOn;
  private int labelSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isOn;
  private byte labelPlace;

  /**
   * The Constructor method for this class.
   */
  public ElementLoadVisualizable() {
    setDefault();
  }

  /** {@inheritDoc} */
  public void setDefault() {
    color = Color.BLUE;
    label = "";
    labelColor = Color.RED;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isOn = false;
    colorLineLoad = Color.RED;
    colorAreaLoad = Color.RED;
    isAxisOn = false;
    colorVolumeLoad = Color.RED;
    colorPointLoad = Color.RED;
    labelPlace = (byte) 1;
  }

  /**
   * The method return the getColor.
   * 
   * @return the color
   */
  public Color getColor() {
    return color;
  }

  /**
   * The method sets the Color.
   * 
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * Return the isAxisOn.
   * 
   * @return the isAxisOn
   */
  public boolean isAxisOn() {
    return isAxisOn;
  }

  /**
   * @param isAxisOn the isAxisOn to set
   */
  public void setAxisOn(boolean isAxisOn) {
    this.isAxisOn = isAxisOn;
  }

  /**
   * The method return the getColorLineLoad.
   * 
   * @return the colorLineLoad
   */
  public Color getColorLineLoad() {
    return colorLineLoad;
  }

  /**
   * The method sets the Color.
   * 
   * @param colorLineLoad the colorLineLoad to set
   */
  public void setColorLineLoad(Color colorLineLoad) {
    this.colorLineLoad = colorLineLoad;
  }

  /**
   * The method return the getColorAreaLoad.
   * 
   * @return the colorAreaLoad
   */
  public Color getColorAreaLoad() {
    return colorAreaLoad;
  }

  /**
   * The method sets the Color.
   * 
   * @param colorAreaLoad the colorAreaLoad to set
   */
  public void setColorAreaLoad(Color colorAreaLoad) {
    this.colorAreaLoad = colorAreaLoad;
  }

  /**
   * The method return the getColorVolumeLoad.
   * 
   * @return the colorVolumeLoad
   */
  public Color getColorVolumeLoad() {
    return colorVolumeLoad;
  }

  /**
   * The method sets the Color.
   * 
   * @param colorVolumeLoad the colorVolumeLoad to set
   */
  public void setColorVolumeLoad(Color colorVolumeLoad) {
    this.colorVolumeLoad = colorVolumeLoad;
  }

  /**
   * The method return the getColorPointLoad.
   * 
   * @return the colorVolumeLoad
   */
  public Color getColorPointLoad() {
    return colorPointLoad;
  }

  /**
   * The method sets the Color.
   * 
   * @param colorPointLoad the colorPointLoad to set
   */
  public void setColorPointLoad(Color colorPointLoad) {
    this.colorPointLoad = colorPointLoad;
  }

  /**
   * The method return the getLabel.
   * 
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * The method sets the String.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method return the getLabelColor.
   * 
   * @return the labelColor
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /**
   * The method sets the Color.
   * 
   * @param labelColor the labelColor to set
   */
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * The method return the getLabelFontType.
   * 
   * @return the labelFontType
   */
  public String getLabelFontType() {
    return labelFontType;
  }

  /**
   * The method sets the String.
   * 
   * @param labelFontType the labelFontType to set
   */
  public void setLabelFontType(String labelFontType) {
    this.labelFontType = labelFontType;
  }

  /**
   * The method return the getLabelSize.
   * 
   * @return the labelSize
   */
  public int getLabelSize() {
    return labelSize;
  }

  /**
   * The method sets the int.
   * 
   * @param labelSize the labelSize to set
   */
  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /**
   * The method return the getLabelStyle.
   * 
   * @return the labelStyle
   */
  public byte getLabelStyle() {
    return labelStyle;
  }

  /**
   * The method sets the byte.
   * 
   * @param labelStyle the labelStyle to set
   */
  public void setLabelStyle(byte labelStyle) {
    this.labelStyle = labelStyle;
  }

  /**
   * The method return the isLabelOn.
   * 
   * @return the isLabelOn
   */
  public boolean isLabelOn() {
    return isLabelOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isLabelOn the isLabelOn to set
   */
  public void setLabelOn(boolean isLabelOn) {
    this.isLabelOn = isLabelOn;
  }

  /**
   * The method return the isOn.
   * 
   * @return the isOn
   */
  public boolean isOn() {
    return isOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isOn the isOn to set
   */
  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  /**
   * The method return the getLabelPlace.
   * 
   * @return the labelPlace
   */
  public byte getLabelPlace() {
    return labelPlace;
  }

  /**
   * The method sets the byte.
   * 
   * @param labelPlace the labelPlace to set
   */
  public void setLabelPlace(byte labelPlace) {
    this.labelPlace = labelPlace;
  }

} // End Of This Class
