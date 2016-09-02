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

package br.ufmg.dees.insane.xyzplot.view;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class GridVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color;
  private String label;
  private Color labelColor;
  private String labelFontType;
  private int labelSize;
  private byte labelStyle;
  private boolean isLabelOn;
  private boolean isOn;
  private boolean isXMainLinesOn;
  private boolean isXSecondaryLinesOn;
  private boolean isYMainLinesOn;
  private boolean isYSecondaryLinesOn;
  private boolean isBoundaryOn;
  private float xmainLineWidth;
  private float xsecondaryLineWidth;
  private float ymainLineWidth;
  private float ysecondaryLineWidth;
  private float boundaryLineWidth;
  private Color xmainLineColor;
  private Color xsecondaryLineColor;
  private Color ymainLineColor;
  private Color ysecondaryLineColor;
  private Color boundaryLineColor;

  /**
   * The class constructor.
   */
  public GridVisualizable() {
    setDefault();
  }

  /** 
   * {@inheritDoc}.
   */
  public void setDefault() {
    color = Color.GRAY;
    label = "";
    labelColor = Color.RED;
    labelFontType = "Arial";
    labelSize = 10;
    labelStyle = Font.PLAIN;
    isLabelOn = false;
    isOn = true;
    isXMainLinesOn = true;
    isXSecondaryLinesOn = false;
    isYMainLinesOn = true;
    isYSecondaryLinesOn = false;
    isBoundaryOn = false;
    xmainLineWidth = 0.5f;
    xsecondaryLineWidth = 0.5f;
    ymainLineWidth = 0.5f;
    ysecondaryLineWidth = 0.5f;
    boundaryLineWidth = 1.0f;
    xmainLineColor = Color.GRAY;
    xsecondaryLineColor = Color.GRAY;
    ymainLineColor = Color.GRAY;
    ysecondaryLineColor = Color.GRAY;
    boundaryLineColor = Color.GRAY;
  }

  /** 
   * {@inheritDoc}.
   */
  public Color getColor() {
    return color;
  }

  /** 
   * {@inheritDoc}.
   */
  public String getLabel() {
    return label;
  }

  /** 
   * {@inheritDoc}.
   */
  public Color getLabelColor() {
    return labelColor;
  }

  /** 
   * {@inheritDoc}.
   */
  public String getLabelFontType() {
    return labelFontType;
  }

  /** 
   * {@inheritDoc}.
   */
  public int getLabelSize() {
    return labelSize;
  }

  /** 
   * {@inheritDoc}.
   */
  public byte getLabelStyle() {
    return labelStyle;
  }

  /** 
   * {@inheritDoc}.
   */
  public boolean isLabelOn() {
    return isLabelOn;
  }

  /** 
   * {@inheritDoc}.
   */
  public boolean isOn() {
    return isOn;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setIsOn(boolean isOn) {
    this.isOn = isOn;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setLabelColor(Color color) {
    this.labelColor = color;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setLabelFontType(String font) {
    this.labelFontType = font;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setLabelOn(boolean isOn) {
    this.isLabelOn = isOn;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setLabelSize(int size) {
    this.labelSize = size;
  }

  /** 
   * {@inheritDoc}.
   */
  public void setLabelStyle(byte style) {
    this.labelStyle = style;
  }

  /**
   * The method return the getXMainLineWidth.
   * 
   * @return the xMainLineWidth
   */
  public float getXMainLineWidth() {
    return xmainLineWidth;
  }

  /**
   * The method sets the float.
   * 
   * @param mainLineWidth the xMainLineWidth to set
   */
  public void setXMainLineWidth(float mainLineWidth) {
    xmainLineWidth = mainLineWidth;
  }

  /**
   * The method return the getXSecondaryLineWidth.
   * 
   * @return the xSecondaryLineWidth
   */
  public float getXSecondaryLineWidth() {
    return xsecondaryLineWidth;
  }

  /**
   * The method sets the float.
   * 
   * @param secondaryLineWidth the xSecondaryLineWidth to set
   */
  public void setXSecondaryLineWidth(float secondaryLineWidth) {
    xsecondaryLineWidth = secondaryLineWidth;
  }

  /**
   * The method return the getYMainLineWidth.
   * 
   * @return the yMainLineWidth
   */
  public float getYMainLineWidth() {
    return ymainLineWidth;
  }

  /**
   * The method sets the float.
   * 
   * @param mainLineWidth the yMainLineWidth to set
   */
  public void setYMainLineWidth(float mainLineWidth) {
    ymainLineWidth = mainLineWidth;
  }

  /**
   * The method return the getYSecondaryLineWidth.
   * 
   * @return the ySecondaryLineWidth
   */
  public float getYSecondaryLineWidth() {
    return ysecondaryLineWidth;
  }

  /**
   * The method sets the float.
   * 
   * @param secondaryLineWidth the ySecondaryLineWidth to set
   */
  public void setYSecondaryLineWidth(float secondaryLineWidth) {
    ysecondaryLineWidth = secondaryLineWidth;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isOn the isOn to set
   */
  public void setOn(boolean isOn) {
    this.isOn = isOn;
  }

  /**
   * The method return the getXMainLinecolor.
   * 
   * @return the xMainLinecolor
   */
  public Color getXMainLineColor() {
    return xmainLineColor;
  }

  /**
   * The method sets the Color.
   * 
   * @param mainLineColor the xMainLinecolor to set
   */
  public void setXMainLineColor(Color mainLineColor) {
    xmainLineColor = mainLineColor;
  }

  /**
   * The method return the getXSecondaryLineColor.
   * 
   * @return the xSecondaryLineColor
   */
  public Color getXSecondaryLineColor() {
    return xsecondaryLineColor;
  }

  /**
   * The method sets the Color.
   * 
   * @param secondaryLineColor the xSecondaryLineColor to set
   */
  public void setXSecondaryLineColor(Color secondaryLineColor) {
    xsecondaryLineColor = secondaryLineColor;
  }

  /**
   * The method return the getYMainLinecolor.
   * 
   * @return the yMainLinecolor
   */
  public Color getYMainLineColor() {
    return ymainLineColor;
  }

  /**
   * The method sets the Color.
   * 
   * @param mainLineColor the yMainLinecolor to set
   */
  public void setYMainLineColor(Color mainLineColor) {
    ymainLineColor = mainLineColor;
  }

  /**
   * The method return the getYSecondaryLineColor.
   * 
   * @return the ySecondaryLineColor
   */
  public Color getYSecondaryLineColor() {
    return ysecondaryLineColor;
  }

  /**
   * The method sets the Color.
   * 
   * @param secondaryLineColor the ySecondaryLineColor to set
   */
  public void setYSecondaryLineColor(Color secondaryLineColor) {
    ysecondaryLineColor = secondaryLineColor;
  }

  /**
   * The method return the isXMainLinesOn.
   * 
   * @return the isXMainLinesOn
   */
  public boolean isXMainLinesOn() {
    return isXMainLinesOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isXMainLinesOn the isXMainLinesOn to set
   */
  public void setXMainLinesOn(boolean isXMainLinesOn) {
    this.isXMainLinesOn = isXMainLinesOn;
  }

  /**
   * The method return the isXSecondaryLinesOn.
   * 
   * @return the isXSecondaryLinesOn
   */
  public boolean isXSecondaryLinesOn() {
    return isXSecondaryLinesOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isXSecondaryLinesOn the isXSecondaryLinesOn to set
   */
  public void setXSecondaryLinesOn(boolean isXSecondaryLinesOn) {
    this.isXSecondaryLinesOn = isXSecondaryLinesOn;
  }

  /**
   * The method return the isYMainLinesOn.
   * 
   * @return the isYMainLinesOn
   */
  public boolean isYMainLinesOn() {
    return isYMainLinesOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isYMainLinesOn the isYMainLinesOn to set
   */
  public void setYMainLinesOn(boolean isYMainLinesOn) {
    this.isYMainLinesOn = isYMainLinesOn;
  }

  /**
   * The method return the isYSecondaryLinesOn.
   * 
   * @return the isYSecondaryLinesOn
   */
  public boolean isYSecondaryLinesOn() {
    return isYSecondaryLinesOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isYSecondaryLinesOn the isYSecondaryLinesOn to set
   */
  public void setYSecondaryLinesOn(boolean isYSecondaryLinesOn) {
    this.isYSecondaryLinesOn = isYSecondaryLinesOn;
  }

  /**
   * The method return the isBoundaryOn.
   * 
   * @return the isBoundaryOn
   */
  public boolean isBoundaryOn() {
    return isBoundaryOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isBoundaryOn the isBoundaryOn to set
   */
  public void setBoundaryOn(boolean isBoundaryOn) {
    this.isBoundaryOn = isBoundaryOn;
  }

  /**
   * The method return the getBoundaryLineWidth.
   * 
   * @return the boundaryLineWidth
   */
  public float getBoundaryLineWidth() {
    return boundaryLineWidth;
  }

  /**
   * The method sets the float.
   * 
   * @param boundaryLineWidth the boundaryLineWidth to set
   */
  public void setBoundaryLineWidth(float boundaryLineWidth) {
    this.boundaryLineWidth = boundaryLineWidth;
  }

  /**
   * The method return the getBoundaryLineColor.
   * 
   * @return the boundaryLineColor
   */
  public Color getBoundaryLineColor() {
    return boundaryLineColor;
  }

  /**
   * The method sets the Color.
   * 
   * @param boundaryLineColor the boundaryLineColor to set
   */
  public void setBoundaryLineColor(Color boundaryLineColor) {
    this.boundaryLineColor = boundaryLineColor;
  }

}
