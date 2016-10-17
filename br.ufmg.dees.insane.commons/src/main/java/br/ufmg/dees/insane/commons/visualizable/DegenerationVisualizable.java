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
public class DegenerationVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private int labelSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isOn;
  private byte labelPlace;
  private boolean isCoordsOn;
  private boolean isMeshOn;
  private boolean isSelectable;
  private byte markType;
  private int markSize;
  private ArrayList<Object> invisibleList;
  private int fontOpenGL;

  /**
   * The class constructor.
   */
  public DegenerationVisualizable() {
    setDefault();
  }

  /** {@inheritDoc} */

  public void setDefault() {
    color = Color.WHITE;
    label = "";
    labelColor = Color.RED;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isOn = false;
    labelPlace = (byte) 1;
    isCoordsOn = false;
    isMeshOn = false;
    invisibleList = new ArrayList<Object>();
    isSelectable = true;
    markType = (byte) 1;
    markSize = 10;
    fontOpenGL = GLUT.BITMAP_HELVETICA_12;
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
   * Gets the view state of the coordinates.
   * 
   * @return true if visible or false if not
   */
  public boolean isCoordsOn() {
    return isCoordsOn;
  }

  /**
   * Sets the view state of the coordinates.
   * 
   * @param isCoordsOn True if visible or false if not
   */
  public void setCoordsOn(boolean isCoordsOn) {
    this.isCoordsOn = isCoordsOn;
  }

  /**
   * Gets the view state of the mesh.
   * 
   * @return true if visible or false if not
   */
  public boolean isMeshOn() {
    return isMeshOn;
  }

  /**
   * Sets the view state of the mesh.
   * 
   * @param isMeshOn True if visible or false if not
   */
  public void setMeshOn(boolean isMeshOn) {
    this.isMeshOn = isMeshOn;
  }

  /**
   * Gets the type of the mark that represents the degeneration.
   * 
   * @return The type of the mark that represents the degeneration
   */
  public byte getMarkType() {
    return markType;
  }

  /**
   * Sets the type of the mark that represents the degeneration.
   * 
   * @param markType The type of the mark that represents the degeneration.
   */
  public void setMarkType(byte markType) {
    this.markType = markType;
  }

  /**
   * Gets the size of the mark that represents the degeneration.
   * 
   * @return The size of the mark that represents the degeneration
   */
  public int getMarkSize() {
    return markSize;
  }

  /**
   * Sets the size of the mark that represents the degeneration.
   * 
   * @param markSize The mark size
   */
  public void setMarkSize(int markSize) {
    this.markSize = markSize;
  }

  /**
   * Gets the location of the label.
   * 
   * @return The location of the label
   */
  public byte getLabelPlace() {
    return labelPlace;
  }

  /**
   * Sets the location of the label.
   * 
   * @param labelPlace The location of the label
   */
  public void setLabelPlace(byte labelPlace) {
    this.labelPlace = labelPlace;
  }

  /**
   * Gets the select state.
   * 
   * @return true if selected
   */
  public boolean isSelectable() {
    return isSelectable;
  }

  /**
   * Sets the select state.
   * 
   * @param isSelectable True if selected or false if not
   */
  public void setSelectable(boolean isSelectable) {
    this.isSelectable = isSelectable;
  }

  /**
   * The method return the getInvisibleList.
   * 
   * @return the invisibleList
   */
  public ArrayList<Object> getInvisibleList() {
    return invisibleList;
  }

  /**
   * The method sets the ArrayList.
   * 
   * @param invisibleList the invisibleList to set
   */
  public void setInvisibleList(ArrayList<Object> invisibleList) {
    this.invisibleList = invisibleList;
  }

  /**
   * Return the int.
   * 
   * @return the fontOpenGL the int.
   */
  public int getFontOpenGL() {
    return fontOpenGL;
  }

  /**
   * Set the int to fontOpenGL.
   * 
   * @param fontOpenGL the fontOpenGL to set
   */
  public void setFontOpenGL(int fontOpenGL) {
    this.fontOpenGL = fontOpenGL;
  }

}
