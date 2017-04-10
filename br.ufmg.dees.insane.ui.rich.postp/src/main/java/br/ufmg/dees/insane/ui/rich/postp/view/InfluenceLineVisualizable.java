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
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since april 2005
 */
public class InfluenceLineVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color = Color.GRAY;
  private String label = "";
  private Color labelColor = Color.GRAY;
  private String labelFontType = "Arial";
  private int labelSize = 10;
  private byte labelStyle = Font.PLAIN;
  private boolean isLabelOn = false;
  private boolean isOn = true;
  private boolean isLineOn = true;
  private boolean isFillOn = false;
  private ArrayList<String> keyValues = new ArrayList<String>();
  private HashMap<String, Color> colorsMap = new HashMap<String, Color>();
  private double[] deformedScale = { 1.0, 1.0, 1.0 };
  private int diagramSize = 10;
  private float width = 1.0f;
  private boolean isDiagramOnOff = false;
  private String elementLabel = "";
  private double sectionCoord = 0.0;

  /**
   * The class constructor.
   */
  public InfluenceLineVisualizable() {
    colorsMap.put("DIAGRAM_Nx", new Color(102, 100, 255));
    colorsMap.put("DIAGRAM_Vy", new Color(100, 153, 0));
    colorsMap.put("DIAGRAM_Vz", new Color(204, 0, 100));
    colorsMap.put("DIAGRAM_Tx", new Color(145, 255, 0));
    colorsMap.put("DIAGRAM_My", new Color(0, 204, 100));
    colorsMap.put("DIAGRAM_Mz", new Color(0, 50, 255));

    colorsMap.put("DIAGRAM_Dx", new Color(0, 153, 153));
    colorsMap.put("DIAGRAM_Dy", new Color(255, 51, 0));
    colorsMap.put("DIAGRAM_Dz", new Color(153, 51, 255));
    colorsMap.put("DIAGRAM_Rx", new Color(153, 153, 0));
    colorsMap.put("DIAGRAM_Ry", new Color(102, 255, 102));
    colorsMap.put("DIAGRAM_Rz", new Color(0, 0, 255));

    colorsMap.put("DeformedShape", new Color(255, 0, 0));
  }

  @Override
  public void setDefault() {

  }

  /**
   * The method return the color.
   * 
   * @return the color
   */
  public Color getColor() {
    return color;
  }

  /**
   * The method sets the color to color.
   * 
   * @param color the color to set
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * The method return the label.
   * 
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * The method sets the label to label.
   * 
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * The method return the labelColor.
   * 
   * @return the labelColor
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /**
   * The method sets the labelColor to labelColor.
   * 
   * @param labelColor the labelColor to set
   */
  public void setLabelColor(Color labelColor) {
    this.labelColor = labelColor;
  }

  /**
   * The method return the labelFontType.
   * 
   * @return the labelFontType
   */
  public String getLabelFontType() {
    return labelFontType;
  }

  /**
   * The method sets the labelFontType to labelFontType.
   * 
   * @param labelFontType the labelFontType to set
   */
  public void setLabelFontType(String labelFontType) {
    this.labelFontType = labelFontType;
  }

  /**
   * The method return the labelSize.
   * 
   * @return the labelSize
   */
  public int getLabelSize() {
    return labelSize;
  }

  /**
   * The method sets the labelSize to labelSize.
   * 
   * @param labelSize the labelSize to set
   */
  public void setLabelSize(int labelSize) {
    this.labelSize = labelSize;
  }

  /**
   * The method return the labelStyle.
   * 
   * @return the labelStyle
   */
  public byte getLabelStyle() {
    return labelStyle;
  }

  /**
   * The method sets the labelStyle to labelStyle.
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
   * The method sets the isLabelOn to isLabelOn.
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
   * The method sets the isOn to isOn.
   * 
   * @param isOn the isOn to set
   */
  public void setOn(boolean isOn) {
    this.isOn = isOn;
  }

  @Override
  public void setIsOn(boolean isOn) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns if the isDiagram is On or Off.
   * @return the isDiagramOnOff
   */
  public boolean isDiagramOnOff() {
    return isDiagramOnOff;
  }

  /**
   * Sets the isDiagram On or Off.
   * @param isDiagramOnOff the isDiagramOnOff to set
   */
  public void setDiagramOnOff(boolean isDiagramOnOff) {
    this.isDiagramOnOff = isDiagramOnOff;
  }

  /**
   * The method return the keyValues.
   * 
   * @return the keyValues.
   */
  public ArrayList<String> getKeyValues() {
    return keyValues;
  }

  /**
   * Set the keyValues to keyValues.
   * 
   * @param keyValues the keyValues to set
   */
  public void setKeyValues(ArrayList<String> keyValues) {
    this.keyValues = keyValues;
  }

  /**
   * The method return the deformedScale.
   * 
   * @return the deformedScale.
   */
  public double[] getDeformedScale() {
    return deformedScale;
  }

  /**
   * Set the deformedScale to deformedScale.
   * 
   * @param deformedScale the deformedScale to set
   */
  public void setDeformedScale(double[] deformedScale) {
    this.deformedScale = deformedScale;
  }

  /**
   * The method return the diagramSize.
   * 
   * @return the diagramSize.
   */
  public int getDiagramSize() {
    return diagramSize;
  }

  /**
   * Set the diagramSize to diagramSize.
   * 
   * @param diagramSize the diagramSize to set
   */
  public void setDiagramSize(int diagramSize) {
    this.diagramSize = diagramSize;
  }

  /**
   * The method return the colorsMap.
   * 
   * @return the colorsMap.
   */
  public HashMap<String, Color> getColorsMap() {
    return colorsMap;
  }

  /**
   * Set the colorsMap to colorsMap.
   * 
   * @param colorsMap the colorsMap to set
   */
  public void setColorsMap(HashMap<String, Color> colorsMap) {
    this.colorsMap = colorsMap;
  }

  /**
   * The method return the width.
   * 
   * @return the width.
   */
  public float getWidth() {
    return width;
  }

  /**
   * Set the width to width.
   * 
   * @param width the width to set
   */
  public void setWidth(float width) {
    this.width = width;
  }

  /**
   * The method return the isLineOn.
   * 
   * @return the isLineOn.
   */
  public boolean isLineOn() {
    return isLineOn;
  }

  /**
   * Set the isLineOn to isLineOn.
   * 
   * @param isLineOn the isLineOn to set
   */
  public void setLineOn(boolean isLineOn) {
    this.isLineOn = isLineOn;
  }

  /**
   * The method return the isFillOn.
   * 
   * @return the isFillOn.
   */
  public boolean isFillOn() {
    return isFillOn;
  }

  /**
   * Set the isFillOn to isFillOn.
   * 
   * @param isFillOn the isFillOn to set
   */
  public void setFillOn(boolean isFillOn) {
    this.isFillOn = isFillOn;
  }

  /**
   * Used in influence line.
   * 
   * @return element label.
   */
  public String getElementLabel() {
    return elementLabel;
  }

  /**
   * Used in influence line.
   * 
   * @param elementLabel element label
   */
  public void setElementLabel(String elementLabel) {
    this.elementLabel = elementLabel;
  }

  /**
   * Used in influence line.
   * 
   * @return section coord
   */
  public double getSectionCoord() {
    return sectionCoord;
  }

  /**
   * Used in influence line.
   * 
   * @param sectionCoord section coord
   */
  public void setSectionCoord(double sectionCoord) {
    this.sectionCoord = sectionCoord;
  }

}
