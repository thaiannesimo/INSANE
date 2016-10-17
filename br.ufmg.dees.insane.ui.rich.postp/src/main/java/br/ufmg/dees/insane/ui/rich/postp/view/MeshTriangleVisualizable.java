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

package br.ufmg.dees.insane.ui.rich.postp.view;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class MeshTriangleVisualizable implements Visualizable, Serializable {

  /**   */
  private static final long serialVersionUID = 1L;

  private Color color = Color.YELLOW;
  private String label = "";
  private Color labelColor = Color.RED;
  private String labelFontType = "Arial";
  private int labelSize = 10;
  private byte labelStyle = Font.PLAIN;
  private boolean isLabelOn = false;
  private boolean isOn = true;
  private String xKey = "";
  private String yKey = "";
  private String zKey = "";
  private boolean meshStateOnOff = false;
  private boolean meshOnOff = true;
  private Color colorPoints = Color.BLACK;
  private Color colorEdges = Color.gray;
  private double xScale = 1;
  private double yScale = 1;
  private double zScale = 1;

  /**
   * The class constructor.
   */
  public MeshTriangleVisualizable() {

  }

  /** {@inheritDoc} */
  public void setDefault() {

  }

  /**
   * The method returns the color.
   * 
   * @return the color
   */
  public Color getColor() {
    return color;
  }

  /**
   * Set Color to color.
   * 
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * The method returns the label.
   * 
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Set String to label.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method returns the labelColor.
   * 
   * @return the labelColor
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /**
   * Set Color to labelColor.
   * 
   * @param labelColor the labelColor to set
   */
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * The method returns the labelFontType.
   * 
   * @return the labelFontType
   */
  public String getLabelFontType() {
    return labelFontType;
  }

  /**
   * Set String to labelFontType.
   * 
   * @param labelFontType the labelFontType to set
   */
  public void setLabelFontType(String labelFontType) {
    this.labelFontType = labelFontType;
  }

  /**
   * The method returns the labelSize.
   * 
   * @return the labelSize
   */
  public int getLabelSize() {
    return labelSize;
  }

  /**
   * Set int to labelSize.
   * 
   * @param labelSize the labelSize to set
   */
  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /**
   * The method returns the labelStyle.
   * 
   * @return the labelStyle
   */
  public byte getLabelStyle() {
    return labelStyle;
  }

  /**
   * Set byte to labelStyle.
   * 
   * @param labelStyle the labelStyle to set
   */
  public void setLabelStyle(byte labelStyle) {
    this.labelStyle = labelStyle;
  }

  /**
   * The method returns the isLabelOn.
   * 
   * @return the isLabelOn
   */
  public boolean isLabelOn() {
    return isLabelOn;
  }

  /**
   * Set boolean to isLabelOn.
   * 
   * @param isLabelOn the isLabelOn to set
   */
  public void setLabelOn(boolean isLabelOn) {
    this.isLabelOn = isLabelOn;
  }

  /**
   * The method returns the isOn.
   * 
   * @return the isOn
   */
  public boolean isOn() {
    return isOn;
  }

  /**
   * Set boolean to isOn.
   * 
   * @param isOn the isOn to set
   */
  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  /**
   * The method returns the xKey.
   * 
   * @return the xKey
   */
  public String getXKey() {
    return xKey;
  }

  /**
   * Set String to key.
   * 
   * @param key the xKey to set
   */
  public void setXKey(String key) {
    xKey = key;
  }

  /**
   * The method returns the yKey.
   * 
   * @return the yKey
   */
  public String getYKey() {
    return yKey;
  }

  /**
   * Set String to key.
   * 
   * @param key the yKey to set
   */
  public void setYKey(String key) {
    yKey = key;
  }

  /**
   * The method returns the zKey.
   * 
   * @return the zKey
   */
  public String getZKey() {
    return zKey;
  }

  /**
   * Set String to key.
   * 
   * @param key the zKey to set
   */
  public void setZKey(String key) {
    zKey = key;
  }

  /**
   * The method returns the meshStateOnOff.
   * 
   * @return the meshStateOnOff
   */
  public boolean isMeshStateOnOff() {
    return meshStateOnOff;
  }

  /**
   * Set boolean to meshStateOnOff.
   * 
   * @param meshStateOnOff the meshStateOnOff to set
   */
  public void setMeshStateOnOff(boolean meshStateOnOff) {
    this.meshStateOnOff = meshStateOnOff;
  }

  /**
   * The method returns the meshOnOff.
   * 
   * @return the meshOnOff
   */
  public boolean isMeshOnOff() {
    return meshOnOff;
  }

  /**
   * Set boolean to meshOnOff.
   * 
   * @param meshOnOff the meshOnOff to set
   */
  public void setMeshOnOff(boolean meshOnOff) {
    this.meshOnOff = meshOnOff;
  }

  /**
   * The method returns the colorPoints.
   * 
   * @return the colorPoints
   */
  public Color getColorPoints() {
    return colorPoints;
  }

  /**
   * Set Color to colorPoints.
   * 
   * @param colorPoints the colorPoints to set
   */
  public void setColorPoints(Color colorPoints) {
    this.colorPoints = colorPoints;
  }

  /**
   * The method returns the colorEdges.
   * 
   * @return the colorEdges
   */
  public Color getColorEdges() {
    return colorEdges;
  }

  /**
   * Set Color to colorEdges.
   * 
   * @param colorEdges the colorEdges to set
   */
  public void setColorEdges(Color colorEdges) {
    this.colorEdges = colorEdges;
  }

  /**
   * The method returns the xScale.
   * 
   * @return the xScale
   */
  public double getXScale() {
    return xScale;
  }

  /**
   * Set double to scale.
   * 
   * @param scale the xScale to set
   */
  public void setXScale(double scale) {
    xScale = scale;
  }

  /**
   * The method returns the yScale.
   * 
   * @return the yScale
   */
  public double getYScale() {
    return yScale;
  }

  /**
   * Set double to scale.
   * 
   * @param scale the yScale to set
   */
  public void setYScale(double scale) {
    yScale = scale;
  }

  /**
   * The method returns the zScale.
   * 
   * @return the zScale
   */
  public double getZScale() {
    return zScale;
  }

  /**
   * Set double to scale.
   * 
   * @param scale the zScale to set
   */
  public void setZScale(double scale) {
    zScale = scale;
  }

}
