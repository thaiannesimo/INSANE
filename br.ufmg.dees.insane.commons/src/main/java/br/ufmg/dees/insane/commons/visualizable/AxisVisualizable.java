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
public class AxisVisualizable implements Visualizable, Serializable {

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
  private boolean isMainMarksOn;
  private boolean isSecondaryMarksOn;
  private boolean isOn;

  /**
   * The class constructor.
   */
  public AxisVisualizable() {
    setDefault();
  }

  @Override

  public void setDefault() {
    color = Color.YELLOW;
    label = "";
    labelColor = Color.RED;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isOn = false;
  }

  @Override

  public Color getColor() {
    return color;
  }

  @Override

  public String getLabel() {
    return label;
  }

  @Override

  public Color getLabelColor() {
    return labelColor;
  }

  @Override

  public String getLabelFontType() {
    return labelFontType;
  }

  @Override

  public int getLabelSize() {
    return labelSize;
  }

  @Override

  public byte getLabelStyle() {
    return labelStyle;
  }

  @Override

  public boolean isLabelOn() {
    return isLabelOn;
  }

  @Override

  public boolean isOn() {
    return isOn;
  }

  @Override

  public void setColor(Color color) {
    this.color = color;
  }

  @Override

  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  @Override

  public void setLabel(String label) {
    this.label = label;
  }

  @Override

  public void setLabelColor(Color color) {
    this.labelColor = color;
  }

  @Override

  public void setLabelFontType(String font) {
    this.labelFontType = font;
  }

  @Override

  public void setLabelOn(boolean isOn) {
    this.isLabelOn = isOn;
  }

  @Override

  public void setLabelSize(int size) {
    this.labelSize = size;
  }

  @Override

  public void setLabelStyle(byte style) {
    this.labelStyle = style;
  }

  /**
   * Return the boolean.
   * 
   * @return the isMainMarksOn the boolean.
   */
  public boolean isMainMarksOn() {
    return isMainMarksOn;
  }

  /**
   * Set the boolean to isMainMarksOn.
   * 
   * @param isMainMarksOn the isMainMarksOn to set
   */
  public void setMainMarksOn(boolean isMainMarksOn) {
    this.isMainMarksOn = isMainMarksOn;
  }

  /**
   * Return the boolean.
   * 
   * @return the isSecondaryMarksOn the boolean.
   */
  public boolean isSecondaryMarksOn() {
    return isSecondaryMarksOn;
  }

  /**
   * Set the boolean to isSecondaryMarksOn.
   * 
   * @param isSecondaryMarksOn the isSecondaryMarksOn to set
   */
  public void setSecondaryMarksOn(boolean isSecondaryMarksOn) {
    this.isSecondaryMarksOn = isSecondaryMarksOn;
  }

}
