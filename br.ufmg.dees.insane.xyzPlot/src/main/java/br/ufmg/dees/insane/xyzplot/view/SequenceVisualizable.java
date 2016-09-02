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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira, Flavio Fonseca
 * @since April 2005, last modified October 2007
 */
public class SequenceVisualizable implements Serializable {

  private static final long serialVersionUID = 1L;

  private String label;
  private Color lineColor = Color.BLUE;
  private Color markColor = Color.BLUE;
  private Color titleColor = Color.BLUE;

  private boolean isMarkOn = true;
  private boolean isMarkTextOn = false;
  // private byte markType = MarkDraw.CIRC;
  private int markNumber = 1000;
  // private byte markTextPlace = MarkDraw.NORTH;
  private int markSize = 5;
  private int markTextSize = 0;
  private String markTextFont = "Monospaced";
  private byte markTextStyle = Font.BOLD;

  private String titleFont = "Arial";
  private int titleFontSize = 10;
  private byte titleStyle = Font.PLAIN;
  private int jointStyle = BasicStroke.JOIN_ROUND;

  private static boolean isXDelimiterOn = false;
  private static boolean isYDelimiterOn = false;

  private boolean isLineOn = true;
  private byte lineType = 0;
  private float[] dash = { 0f, 0f };
  private double lineWidth = 1.5f;

  /**
   * The class constructor.
   */
  public SequenceVisualizable() {
  }

  /**
   * @return Returns the lineColor.
   */
  public Color getLineColor() {
    return lineColor;
  }

  /**
   * @param color The lineColor to set.
   */
  public void setLineColor(Color color) {
    this.lineColor = color;
  }

  /**
   * Returns if maks is on.
   * 
   * @return if maks is on
   */
  public boolean isMarksOn() {
    return isMarkOn;
  }

  /**
   * Sets if maks is on.
   * 
   * @param marksOnOff if maks is on
   */
  public void setMarksOn(boolean marksOnOff) {
    this.isMarkOn = marksOnOff;
  }

  /**
   * @return if mark text is on.
   */
  public boolean isMarkTextOn() {
    return isMarkTextOn;
  }

  /**
   * @param marksOnOff The isMarkTextOn to set.
   */
  public void setMarkTextOn(boolean marksOnOff) {
    this.isMarkTextOn = marksOnOff;
  }

  /**
   * @return The markNumber.
   */
  public int getMarkNumber() {
    return markNumber;
  }

  /**
   * @param mn The markNumber to set.
   */
  public void setMarkNumber(int mn) {
    this.markNumber = mn;
  }

  /**
   * the mark Size.
   * 
   * @return the mark Size.
   */
  public int getMarkSize() {
    return markSize;
  }

  /**
   * @param ms The markSize to set.
   */
  public void setMarkSize(int ms) {
    this.markSize = ms;
  }

  /**
   * the markTextSize.
   * 
   * @return the markTextSize.
   */
  public int getMarkTextSize() {
    return markTextSize;
  }

  /**
   * @param mts The markTextSize to set.
   */
  public void setMarkTextSize(int mts) {
    this.markTextSize = mts;
  }

  /**
   * the markTextFont.
   * 
   * @return the markTextFont.
   */
  public String getMarkTextFont() {
    return markTextFont;
  }

  /**
   * @param mtf The markTextFont to set.
   */
  public void setMarkTextFont(String mtf) {
    this.markTextFont = mtf;
  }

  /**
   * the markTextStyle.
   * 
   * @return the markTextStyle.
   */
  public byte getMarkTextStyle() {
    return markTextStyle;
  }

  /**
   * @param mts The markTextStyle to set.
   */
  public void setMarkTextStyle(byte mts) {
    this.markTextStyle = mts;
  }

  /**
   * the markColor.
   * 
   * @return the markColor.
   */
  public Color getMarkColor() {
    return markColor;
  }

  /**
   * @param markColor The markColor to set.
   */
  public void setMarkColor(Color markColor) {
    this.markColor = markColor;
  }

  /**
   * the titleFontSize.
   * 
   * @return the titleFontSize.
   */
  public int getTitleFontSize() {
    return titleFontSize;
  }

  /**
   * @param titleFontSize The titleFontSize to set.
   */
  public void setTitleFontSize(int titleFontSize) {
    this.titleFontSize = titleFontSize;
  }

  /**
   * the titleFont.
   * @return the titleFont.
   */
  public String getTitleFont() {
    return titleFont;
  }

  /**
   * @param titleFont The titleFont to set.
   */
  public void setTitleFont(String titleFont) {
    this.titleFont = titleFont;
  }

  /**
   * the titleStyle.
   * @return the titleStyle.
   */
  public byte getTitleStyle() {
    return titleStyle;
  }

  /**
   * @param titleStyle The titleStyle to set.
   */
  public void setTitleStyle(byte titleStyle) {
    this.titleStyle = titleStyle;
  }

  /**
   * @param lineType line type
   * @return the lineType.
   */
  public float[] getDash(byte lineType) {

    switch (lineType) {
      case (0):
        // dashed
        lineType = 0;
        break;
      case (1):
        // dashed
        lineType = 1;
        dash = new float[2];
        dash[0] = 5f;
        dash[1] = 6f;
        break;
      case (2):
        // dotted
        lineType = 2;
        dash = new float[4];
        dash[0] = 0.1f;
        dash[1] = 5.0f;
        dash[2] = 0.1f;
        dash[3] = 5.0f;
        break;
      case (3):
        // dash_dot
        lineType = 3;
        dash = new float[4];
        dash[0] = 5.0f;
        dash[1] = 5.0f;
        dash[2] = 0.1f;
        dash[3] = 5.0f;
        break;
      case (4):
        // dash_dot_dot
        lineType = 4;
        dash = new float[6];
        dash[0] = 5.0f;
        dash[1] = 5.0f;
        dash[2] = 0.1f;
        dash[3] = 5.0f;
        dash[4] = 0.1f;
        dash[5] = 5.0f;
        break;
      case (5):
        // dash_dot_dot_dot
        lineType = 5;
        dash = new float[8];
        dash[0] = 5.0f;
        dash[1] = 5.0f;
        dash[2] = 0.1f;
        dash[3] = 5.0f;
        dash[4] = 0.1f;
        dash[5] = 5.0f;
        dash[6] = 0.1f;
        dash[7] = 5.0f;
        break;
      case (6):
        lineType = 6;
        this.setLineOn(false);
        break;
      default:
        break;
    }

    return dash;
  }

  /**
   * @param type The lineType to set.
   */
  public void setLineType(byte type) {
    this.lineType = type;
  }

  /**
   * @return Returns the lineWidth.
   */
  public double getLineWidth() {
    return lineWidth;
  }

  /**
   * @param lineWidth The lineWidth to set.
   */
  public void setLineWidth(double lineWidth) {
    this.lineWidth = lineWidth;
  }

  /**
   * @return Returns the isLineOn.
   */
  public boolean isLineOn() {
    return isLineOn;
  }

  /**
   * @param isLineOn The isLineOn to set.
   */
  public void setLineOn(boolean isLineOn) {
    this.isLineOn = isLineOn;
  }

  /**
   * @return Returns the titleColor.
   */
  public Color getTitleColor() {
    return titleColor;
  }

  /**
   * @param titleColor The titleColor to set.
   */
  public void setTitleColor(Color titleColor) {
    this.titleColor = titleColor;
  }

  /**
   * @return Returns the jointStyle.
   */
  public int getJointStyle() {
    return jointStyle;
  }

  /**
   * @param jointStyle The jointStyle to set.
   */
  public void setJointStyle(int jointStyle) {
    this.jointStyle = jointStyle;
  }

  /**
   * @return Returns the label.
   */
  public String getLabel() {
    return label;
  }

  /**
   * @param label The label to set.
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Returns line type.
   * 
   * @return line type
   */
  public byte getLineType() {
    return lineType;
  }

  /**
   * The method return the isXDelimiterOn.
   * 
   * @return the isXDelimiterOn
   */
  public boolean isXDelimiterOn() {
    return isXDelimiterOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isOn the isOn to set
   */
  public void setXDelimiterOn(boolean isOn) {
    isXDelimiterOn = isOn;
  }

  /**
   * The method return the isYDelimiterOn.
   * 
   * @return the isYDelimiterOn
   */
  public boolean isYDelimiterOn() {
    return isYDelimiterOn;
  }

  /**
   * The method sets the boolean.
   * 
   * @param isOn the isOn to set
   */
  public void setYDelimiterOn(boolean isOn) {
    isYDelimiterOn = isOn;
  }

}
