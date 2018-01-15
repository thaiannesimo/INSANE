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

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * Caption state.
 * 
 * @author Samuel Silva Penna
 */
public class CaptionVisualizable implements Serializable {

  private static final long serialVersionUID = 1L;

  private boolean isCaptionOn = true;

  private String title = "Legenda:";
  private Color titleColor = Color.RED;
  private boolean isTitleOn = true;
  private int titleSize = 15;
  private String titleFont = "Arial";
  private byte titleStyle = Font.PLAIN;

  private double xposition = 0.0;
  private double yposition = 0.0;

  /**
   * Constructor method.
   */
  public CaptionVisualizable() {
  }

  /**
   * isTitleOn.
   * @return Returns the isTitleOn.
   */
  public boolean isTitleOn() {
    return isTitleOn;
  }

  /**
   * setTitleOn.
   * @param isTitleOn The isTitleOn to set.
   */
  public void setTitleOn(boolean isTitleOn) {
    this.isTitleOn = isTitleOn;
  }

  /**
   * getTitleColor.
   * @return Returns the titleColor.
   */
  public Color getTitleColor() {
    return titleColor;
  }

  /**
   * setTitleColor.
   * @param titleColor The titleColor to set.
   */
  public void setTitleColor(Color titleColor) {
    this.titleColor = titleColor;
  }

  /**
   * getTitleFont.
   * @return Returns the titleFont.
   */
  public String getTitleFont() {
    return titleFont;
  }

  /**
   * setTitleFont.
   * @param titleFont The titleFont to set.
   */
  public void setTitleFont(String titleFont) {
    this.titleFont = titleFont;
  }

  /**
   * getTitleSize.
   * @return Returns the titleSize.
   */
  public int getTitleSize() {
    return titleSize;
  }

  /**
   * setTitleSize.
   * @param titleSize The titleSize to set.
   */
  public void setTitleSize(int titleSize) {
    this.titleSize = titleSize;
  }

  /**
   * getTitleStyle.
   * @return Returns the titleStyle.
   */
  public byte getTitleStyle() {
    return titleStyle;
  }

  /**
   * setTitleStyle.
   * @param titleStyle The titleStyle to set.
   */
  public void setTitleStyle(byte titleStyle) {
    this.titleStyle = titleStyle;
  }

  /**
   * getXPosition.
   * @return Returns the xPosition.
   */
  public double getXPosition() {
    return xposition;
  }

  /**
   * setXPosition.
   * @param position The xPosition to set.
   */
  public void setXPosition(double position) {
    xposition = position;
  }

  /**
   * getYPosition.
   * @return Returns the yPosition.
   */
  public double getYPosition() {
    return yposition;
  }

  /**
   * setYPosition.
   * @param position The yPosition to set.
   */
  public void setYPosition(double position) {
    yposition = position;
  }

  /**
   * isCaptionOn.
   * @return Returns the isCaptionOn.
   */
  public boolean isCaptionOn() {
    return isCaptionOn;
  }

  /**
   * setCaptionOn.
   * @param isCaptionOn The isCaptionOn to set.
   */
  public void setCaptionOn(boolean isCaptionOn) {
    this.isCaptionOn = isCaptionOn;
  }

  /**
   * getTitle.
   * @return Returns the tiltle.
   */
  public String getTitle() {
    return title;
  }

  /**
   * setTitle.
   * @param title The title to set.
   */
  public void setTitle(String title) {
    this.title = title;
  }

}
