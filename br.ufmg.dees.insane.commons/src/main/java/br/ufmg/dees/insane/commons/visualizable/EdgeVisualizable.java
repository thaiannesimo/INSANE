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

import com.jogamp.opengl.util.gl2.GLUT;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class EdgeVisualizable implements Visualizable, Serializable {
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  private Color color;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private int labelSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isOn;
  private boolean isMarkOn;
  private float width;
  private float intensity;
  private boolean isBlend;
  private byte labelPlace;
  private boolean isSelectable;
  private ArrayList<Object> invisibleList;
  private int fontOpenGL;
  private boolean isTemperatureOn;
  private boolean isCrossSectionOn;
  private double offSetFactor;

  /**
   * The Constructor method for this class.
   */
  public EdgeVisualizable() {
    setDefault();
  }

  /** {@inheritDoc} */

  public void setDefault() {
    color = Color.WHITE;
    label = "";
    labelColor = Color.WHITE;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isOn = true;
    width = 1.0f;
    isSelectable = true;
    invisibleList = new ArrayList<Object>();
    labelPlace = (byte) 1;
    fontOpenGL = GLUT.BITMAP_HELVETICA_10;
    isTemperatureOn = true;
    isCrossSectionOn = true;
    intensity = 1.0f;
    isBlend = false;
  }

  /** {@inheritDoc} */

  public Color getColor() {
    return color;
  }

  /** {@inheritDoc} */

  public void setColor(Color color) {
    this.color = color;
  }

  /** {@inheritDoc} */

  public String getLabel() {
    return label;
  }

  /** {@inheritDoc} */

  public void setLabel(String label) {
    this.label = label;
  }

  /** {@inheritDoc} */

  public Color getLabelColor() {
    return labelColor;
  }

  /** {@inheritDoc} */

  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /** {@inheritDoc} */

  public String getLabelFontType() {
    return labelFontType;
  }

  /** {@inheritDoc} */

  public void setLabelFontType(String labelFontType) {
    this.labelFontType = labelFontType;
  }

  /** {@inheritDoc} */

  public int getLabelSize() {
    return labelSize;
  }

  /** {@inheritDoc} */

  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /** {@inheritDoc} */

  public byte getLabelStyle() {
    return labelStyle;
  }

  /** {@inheritDoc} */

  public void setLabelStyle(byte labelStyle) {
    this.labelStyle = labelStyle;
  }

  /** {@inheritDoc} */

  public boolean isLabelOn() {
    return isLabelOn;
  }

  /** {@inheritDoc} */

  public void setLabelOn(boolean isLabelOn) {
    this.isLabelOn = isLabelOn;
  }

  /** {@inheritDoc} */

  public boolean isOn() {
    return isOn;
  }

  /** {@inheritDoc} */

  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  /**
   * Gets the width of the edge.
   * 
   * @return The width of the edge
   */
  public float getWidth() {
    return width;
  }

  /**
   * Sets the width of the edge.
   * 
   * @param width The width of the edge
   */
  public void setWidth(float width) {
    this.width = width;
  }

  /**
   * The method return if an edges is select or not.
   * 
   * @return true or false
   */
  public boolean isSelectable() {
    return isSelectable;
  }

  /**
   * The method sets if this entity is selected or not.
   * 
   * @param isSelectable The select variable.
   */
  public void setSelectable(boolean isSelectable) {
    this.isSelectable = isSelectable;
  }

  /**
   * The method return the invisible list.
   * 
   * @return The invisible list.
   */
  public ArrayList<Object> getInvisibleList() {
    return invisibleList;
  }

  /**
   * The method sets the array of the invisible entities.
   * 
   * @param visibility the visibility.
   */
  public void setInvisibleList(ArrayList<Object> visibility) {
    this.invisibleList = visibility;
  }

  /**
   * The method return the label place.
   * 
   * @return the label place.
   */
  public byte getLabelPlace() {
    return labelPlace;
  }

  /**
   * The method sets the label place.
   * 
   * @param labelPlace The label place.
   */
  public void setLabelPlace(byte labelPlace) {
    this.labelPlace = labelPlace;
  }

  /**
   * Return the fontOpenGL.
   * 
   * @return the fontOpenGL
   */
  public int getFontOpenGL() {
    return fontOpenGL;
  }

  /**
   * @param fontOpenGL the fontOpenGL to set
   */
  public void setFontOpenGL(int fontOpenGL) {
    this.fontOpenGL = fontOpenGL;
  }

  /**
   * Return the isTemperatureOn.
   * 
   * @return the isTemperatureOn
   */
  public boolean isTemperatureOn() {
    return isTemperatureOn;
  }

  /**
   * @param isTemperatureOn the isTemperatureOn to set
   */
  public void setTemperatureOn(boolean isTemperatureOn) {
    this.isTemperatureOn = isTemperatureOn;
  }

  /**
   * Return the isCrossSectionOn.
   * 
   * @return the isCrossSectionOn
   */
  public boolean isCrossSectionOn() {
    return isCrossSectionOn;
  }

  /**
   * @param isCrossSectionOn the isCrossSectionOn to set
   */
  public void setCrossSectionOn(boolean isCrossSectionOn) {
    this.isCrossSectionOn = isCrossSectionOn;
  }

  /**
   * Return the double.
   * 
   * @return the offSetFactor the double.
   */
  public double getOffSetFactor() {
    return offSetFactor;
  }

  /**
   * Set the double to offSetFactor.
   * 
   * @param offSetFactor the offSetFactor to set
   */
  public void setOffSetFactor(double offSetFactor) {
    this.offSetFactor = offSetFactor;
  }

  /**
   * Return the float.
   * 
   * @return the intensity the float.
   */
  public float getIntensity() {
    return intensity;
  }

  /**
   * Set the float to intensity.
   * 
   * @param intensity the intensity to set
   */
  public void setIntensity(float intensity) {
    this.intensity = intensity;
  }

  /**
   * Return the boolean.
   * 
   * @return the isBlend the boolean.
   */
  public boolean isBlend() {
    return isBlend;
  }

  /**
   * Set the boolean to isBlend.
   * 
   * @param isBlend the isBlend to set
   */
  public void setBlend(boolean isBlend) {
    this.isBlend = isBlend;
  }

  /**
   * Return the boolean.
   * 
   * @return if the isMarkOn is on.
   */
  public boolean isMarkOn() {
    return isMarkOn;
  }

  /**
   * Set the boolean to isMarkOn.
   * 
   * @param isMarkOn the isMarkOn to set
   */
  public void setMarkOn(boolean isMarkOn) {
    this.isMarkOn = isMarkOn;
  }

}
