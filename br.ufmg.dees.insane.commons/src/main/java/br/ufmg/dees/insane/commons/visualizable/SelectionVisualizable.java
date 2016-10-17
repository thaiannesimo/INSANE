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
public class SelectionVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private int labelSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isOn;

  private Color faceSelectedColor;
  private Color vertexSelectedColor;
  private Color edgeSelectedColor;

  /**
   * The Constructor method for this class.
   */
  public SelectionVisualizable() {
    setDefault();
  }

  /** {@inheritDoc} */

  public void setDefault() {
    color = new Color(255, 255, 255);
    label = "";
    labelColor = Color.RED;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isOn = true;
    faceSelectedColor = new Color(255, 0, 0);
    edgeSelectedColor = new Color(255, 0, 0);
    vertexSelectedColor = new Color(255, 0, 0);
  }

  /**
   * Return the Color.
   * 
   * @return the color the Color.
   */
  public Color getColor() {
    return color;
  }

  /**
   * Set the Color to color.
   * 
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * Return the String.
   * 
   * @return the label the String.
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set the String to label.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Return the Color.
   * 
   * @return the labelColor the Color.
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /**
   * Set the Color to labelColor.
   * 
   * @param labelColor the labelColor to set
   */
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * Return the String.
   * 
   * @return the labelFontType the String.
   */
  public String getLabelFontType() {
    return labelFontType;
  }

  /**
   * Set the String to labelFontType.
   * 
   * @param labelFontType the labelFontType to set
   */
  public void setLabelFontType(String labelFontType) {
    this.labelFontType = labelFontType;
  }

  /**
   * Return the int.
   * 
   * @return the labelSize the int.
   */
  public int getLabelSize() {
    return labelSize;
  }

  /**
   * Set the int to labelSize.
   * 
   * @param labelSize the labelSize to set
   */
  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /**
   * Return the byte.
   * 
   * @return the labelStyle the byte.
   */
  public byte getLabelStyle() {
    return labelStyle;
  }

  /**
   * Set the byte to labelStyle.
   * 
   * @param labelStyle the labelStyle to set
   */
  public void setLabelStyle(byte labelStyle) {
    this.labelStyle = labelStyle;
  }

  /**
   * Return the boolean.
   * 
   * @return the isLabelOn the boolean.
   */
  public boolean isLabelOn() {
    return isLabelOn;
  }

  /**
   * Set the boolean to isLabelOn.
   * 
   * @param isLabelOn the isLabelOn to set
   */
  public void setLabelOn(boolean isLabelOn) {
    this.isLabelOn = isLabelOn;
  }

  /**
   * Return the boolean.
   * 
   * @return the isOn the boolean.
   */
  public boolean isOn() {
    return isOn;
  }

  /**
   * Set the boolean to isOn.
   * 
   * @param isOn the isOn to set
   */
  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  /**
   * Return the Color.
   * 
   * @return the faceSelectedColor the Color.
   */
  public Color getFaceSelectedColor() {
    return faceSelectedColor;
  }

  /**
   * Set the Color to faceSelectedColor.
   * 
   * @param faceSelectedColor the faceSelectedColor to set
   */
  public void setFaceSelectedColor(Color faceSelectedColor) {
    this.faceSelectedColor = faceSelectedColor;
  }

  /**
   * Return the Color.
   * 
   * @return the vertexSelectedColor the Color.
   */
  public Color getVertexSelectedColor() {
    return vertexSelectedColor;
  }

  /**
   * Set the Color to vertexSelectedColor.
   * 
   * @param vertexSelectedColor the vertexSelectedColor to set
   */
  public void setVertexSelectedColor(Color vertexSelectedColor) {
    this.vertexSelectedColor = vertexSelectedColor;
  }

  /**
   * Return the Color.
   * 
   * @return the edgeSelectedColor the Color.
   */
  public Color getEdgeSelectedColor() {
    return edgeSelectedColor;
  }

  /**
   * Set the Color to edgeSelectedColor.
   * 
   * @param edgeSelectedColor the edgeSelectedColor to set
   */
  public void setEdgeSelectedColor(Color edgeSelectedColor) {
    this.edgeSelectedColor = edgeSelectedColor;
  }

} // End Of This Class
