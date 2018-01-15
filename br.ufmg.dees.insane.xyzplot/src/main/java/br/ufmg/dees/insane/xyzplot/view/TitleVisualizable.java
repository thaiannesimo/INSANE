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
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @see xyplot_view.InternalInterfaceXYPlot
 * @see xyplot_view.DrawingArea
 * @since April 2005
 */
public class TitleVisualizable implements Serializable {

  private static final long serialVersionUID = 1L;
  private Color color = Color.RED;
  private boolean isTitleOn = true;
  private int titleSize = 12;
  private String titleFont = "Arial";
  private byte titleStyle = Font.PLAIN;
  private double xcenterPosition = 0.0;
  private double ycenterPosition = 0.0;
  private final double titleAngle = 0.0;

  /**
   * getColor.
   * @return Returns the color.
   */
  public Color getColor() {
    return color;
  }

  /**
   * if title is on.
   * @return if title is on
   */
  public boolean isTitleOn() {
    return isTitleOn;
  }

  /**
   * getTitleSize.
   * @return Returns the titleSize.
   */
  public int getTitleSize() {
    return titleSize;
  }

  /**
   * getTitleFont.
   * @return Returns the titleFont.
   */
  public String getTitleFont() {
    return titleFont;
  }

  /**
   * getTitleStyle.
   * @return Returns the titleStyle.
   */
  public byte getTitleStyle() {
    return titleStyle;
  }

  /**
   * getXCenterPosition.
   * @return Returns the xCenterPosition.
   */
  public double getXCenterPosition() {
    return xcenterPosition;
  }

  /**
   * getYCenterPosition.
   * @return Returns the yCenterPosition.
   */
  public double getYCenterPosition() {
    return this.ycenterPosition;
  }

  /**
   * title angle.
   * @return title angle
   */
  public double getAngle() {
    return titleAngle;
  }

  /**
   * setColor.
   * @param color The color to set.
   */
  public void setColor(Color color) {
    this.color = color;
  }

  /**
   * setTitleOn.
   * @param titleOnOff The isTitleOn to set.
   */
  public void setTitleOn(boolean titleOnOff) {
    this.isTitleOn = titleOnOff;
  }

  /**
   * setTitleSize.
   * @param ts The titleSize to set.
   */
  public void setTitleSize(int ts) {
    this.titleSize = ts;
  }

  /**
   * setTitleFont.
   * @param tf The titleFont to set.
   */
  public void setTitleFont(String tf) {
    this.titleFont = tf;
  }

  /**
   * setTitleStyle.
   * @param ts The titleStyle to set.
   */
  public void setTitleStyle(byte ts) {
    this.titleStyle = ts;
  }

  /**
   * setXCenterPosition.
   * @param xpos The xCenterPosition to set.
   */
  public void setXCenterPosition(double xpos) {
    this.xcenterPosition = xpos;
  }

  /**
   * setYCenterPosition.
   * @param ypos The yCenterPosition to set.
   */
  public void setYCenterPosition(double ypos) {
    this.ycenterPosition = ypos;
  }

}
