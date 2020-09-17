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
import java.util.HashMap;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class FaceVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color;
  private Color openFaceColor;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private int labelSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isSectionIdOn;
  private boolean isOn;
  private String fillType;
  private float intensity;
  private boolean isBlend;
  private boolean isSelectable;
  private boolean isBoundarySelectable;
  private ArrayList<Object> invisibleList;
  private HashMap<String, Color> colorBodyList = new HashMap<String, Color>();
  private int fontOpenGl;
  private boolean opaqueColors;
  private boolean requiredTesselator = true;

  /**
   * Returns the colorBodyList.
   * @return the colorBodyList
   */
  public HashMap<String, Color> getColorBodyList() {
    return colorBodyList;
  }

  /**
   * Sets the colorBodyList.
   * @param colorBodyList the colorBodyList to set
   */
  public void setColorBodyList(HashMap<String, Color> colorBodyList) {
    this.colorBodyList = colorBodyList;
  }

  /**
   * The Constructor method for this class.
   */
  public FaceVisualizable() {
    setDefault();
  }

  @Override
  public void setDefault() {
    color = new Color(143, 143, 143);
    openFaceColor = Color.CYAN;
    label = "";
    labelColor = Color.white;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isSectionIdOn = false;
    isOn = true;
    isBoundarySelectable = false;
    fillType = "TRANSPARENT";
    intensity = 0.5f;
    isBlend = false;
    isSelectable = true;
    invisibleList = new ArrayList<Object>();
    fontOpenGl = GLUT.BITMAP_HELVETICA_12;
    opaqueColors = true;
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
   * Returns the openFaceColor.
   * @return the openFaceColor
   */
  public Color getOpenFaceColor() {
    return openFaceColor;
  }

  /**
   * Sets the openFaceColor.
   * @param openFaceColor the openFaceColor to set
   */
  public void setOpenFaceColor(Color openFaceColor) {
    this.openFaceColor = openFaceColor;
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
   * Returns the isSectionIdOn.
   * @return the isSectionIdOn
   */
  public boolean isSectionIdOn() {
    return isSectionIdOn;
  }

  /**
   * Sets the isSectionIdOn.
   * @param isSectionIdOn the isSectionIdOn to set
   */
  public void setSectionIdOn(boolean isSectionIdOn) {
    this.isSectionIdOn = isSectionIdOn;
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
   * The method return the getFillType.
   * @return the fillType
   */
  public String getFillType() {
    return fillType;
  }

  /**
   * The method sets the String.
   * @param fillType the fillType to set
   */
  public void setFillType(String fillType) {
    this.fillType = fillType;
  }

  /**
   * The method return the getIntensity.
   * @return the intensity
   */
  public float getIntensity() {
    return intensity;
  }

  /**
   * The method sets the float.
   * @param intensity the intensity to set
   */
  public void setIntensity(float intensity) {
    this.intensity = intensity;
  }

  /**
   * The method return the isSelectable.
   * @return the isSelectable
   */
  public boolean isSelectable() {
    return isSelectable;
  }

  /**
   * The method sets the boolean.
   * @param isSelectable the isSelectable to set
   */
  public void setSelectable(boolean isSelectable) {
    this.isSelectable = isSelectable;
  }

  /**
   * The method return the getInvisibleList.
   * @return the invisibleList
   */
  public ArrayList<Object> getInvisibleList() {
    return invisibleList;
  }

  /**
   * The method sets the ArrayList.
   * @param invisibleList the invisibleList to set
   */
  public void setInvisibleList(ArrayList<Object> invisibleList) {
    this.invisibleList = invisibleList;
  }

  /**
   * Returns the isBoundarySelectable.
   * @return the isBoundarySelectable
   */
  public boolean isBoundarySelectable() {
    return isBoundarySelectable;
  }

  /**
   * Sets the isBoundarySelectable.
   * @param isBoundarySelectable the isBoundarySelectable to set
   */
  public void setBoundarySelectable(boolean isBoundarySelectable) {
    this.isBoundarySelectable = isBoundarySelectable;
  }

  /**
   * Return the fontOpenGL.
   * @return the fontOpenGL
   */
  public int getFontOpenGl() {
    return fontOpenGl;
  }

  /**
   * Sets the fontOpenGL.
   * @param fontOpenGl the fontOpenGL to set
   */
  public void setFontOpenGl(int fontOpenGl) {
    this.fontOpenGl = fontOpenGl;
  }

  /**
   * Return the opaqueColors.
   * @return the opaqueColors
   */
  public boolean isOpaqueColors() {
    return opaqueColors;
  }

  /**
   * Sets the opaqueColors.
   * @param opaqueColors the opaqueColors to set
   */
  public void setOpaqueColors(boolean opaqueColors) {
    this.opaqueColors = opaqueColors;
  }

  /**
   * Return the boolean.
   * @return the isBlend the boolean.
   */
  public boolean isBlend() {
    return isBlend;
  }

  /**
   * Set the boolean to isBlend.
   * @param isBlend the isBlend to set
   */
  public void setBlend(boolean isBlend) {
    this.isBlend = isBlend;
  }

  /**
   * Return the boolean.
   * @return if the Tesselator is required.
   */
  public boolean getRequiredTesselator() {
    return requiredTesselator;
  }

  /**
   * Set the boolean to requiredTesselator.
   * @param requiredTesselator the requiredTesselator to set
   */
  public void setRequiredTesselator(boolean requiredTesselator) {
    this.requiredTesselator = requiredTesselator;
  }

}