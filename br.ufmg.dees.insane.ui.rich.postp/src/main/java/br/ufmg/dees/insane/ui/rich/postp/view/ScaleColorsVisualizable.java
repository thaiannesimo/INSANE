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
import br.ufmg.dees.insane.ui.rich.postp.ColorsPalette;

import java.awt.Color;
import java.awt.Font;
import java.io.Serializable;
import java.util.LinkedList;

/**
 * A class representing the state of the model.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since april 2005
 */
public class ScaleColorsVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color color = Color.YELLOW;
  private String label = "";
  private Color labelColor = Color.RED;
  private String labelFontType = "Arial";
  private int labelSize = 10;
  private byte labelStyle = Font.PLAIN;
  private boolean isLabelOn = false;
  private boolean isOn = true;
  private boolean isScaleContoursOnOff = false;
  private boolean isBackgroundOnOff = false;
  private boolean isBoundaryOnOff = true;
  private boolean isScaleLocation = false;
  private boolean isInfoLocation = false;
  private boolean isTransparent = false;
  private boolean currentStep = true;
  private boolean allSteps = false;
  private String palette = "Full8Colors"; //original
  //private String palette = "ColorBlindOrangePurple"; //NEW
  //private String palette = "ColorBlindPinkGreen"; //NEW
  //private String palette = "ColorBlindPurpleGreen"; //NEW
  //private String palette = "ColorBlindRedBlue"; //NEW
  //private String palette = "ColorBlindOrangeBlue"; //NEW
  //private String palette = "ColorBlindOrangeGreen"; //NEW
  //private String palette = "Grey6Colors"; //NEW
  //private String palette = "Acessible"; //NEW
  private String scalePosition = "Bottom";
  private String infoPosition = "BR4";
  private int scaleLocationX = 1;
  private int scaleLocationY = 1;
  private int infoLocationX = 1;
  private int infoLocationY = 1;
  private Double scaleMax = 0.0;
  private Double scaleMin = 0.0;
  private Double specifiedMax = null;
  private Double specifiedMin = null;

  /**
   * The class constructor.
   */
  public ScaleColorsVisualizable() {

  }

  /**
   * getColorsPalette.
   * @return The colors palette.
   */
  public LinkedList<Color> getColorsPalette() {//instance the color palette //inserir aqui um if
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    if (palette.equals("Acessible")) {
      colorsPalette = ColorsPalette.colorsPaletteAcessible4OP();
    }
    if (palette.equals("ColorBlindRedBlue")) {
      colorsPalette = ColorsPalette.colorsPaletteColorBlindSafe10RB();
    }
    if (palette.equals("ColorBlindOrangeBlue")) {
      colorsPalette = ColorsPalette.colorsPaletteColorBlindSafe10OB();
    }
    if (palette.equals("ColorBlindOrangeGreen")) {
      colorsPalette = ColorsPalette.colorsPaletteColorBlindSafe10OG();
    }
    if (palette.equals("ColorBlindOrangePurple")) {
      colorsPalette = ColorsPalette.colorsPaletteColorBlindSafe10OP();
    }
    if (palette.equals("ColorBlindPinkGreen")) {
      colorsPalette = ColorsPalette.colorsPaletteColorBlindSafe10PiG();
    }
    if (palette.equals("ColorBlindPurpleGreen")) {
      colorsPalette = ColorsPalette.colorsPaletteColorBlindSafe10PuG();
    }
    if (palette.equals("Grey6Colors")) {
      colorsPalette = ColorsPalette.colorsPaletteGrey6();
    }
    if (palette.equals("BWR32Colors")) {
      if (isTransparent) {
        colorsPalette = ColorsPalette.colorsPaletteBwr32Trans();
      } else {
        colorsPalette = ColorsPalette.colorsPaletteBwr32();
      }
    }
    if (palette.equals("Full32Colors")) {
      if (isTransparent) {
        colorsPalette = ColorsPalette.colorsPaletteFull32Trans();
      } else {
        colorsPalette = ColorsPalette.colorsPaletteFull32();
      }
    }
    if (palette.equals("Gray32Colors")) {
      if (isTransparent) {
        colorsPalette = ColorsPalette.colorsPaletteGrayScale32Trans();
      } else {
        colorsPalette = ColorsPalette.colorsPaletteGrayScale32();
      }
    }
    if (palette.equals("BWR8Colors")) {
      if (isTransparent) {
        colorsPalette = ColorsPalette.colorsPaletteBwr8Trans();
      } else {
        colorsPalette = ColorsPalette.colorsPaletteBwr8();
      }
    }
    if (palette.equals("Full8Colors")) {
      if (isTransparent) {
        colorsPalette = ColorsPalette.colorsPaletteFull8Trans();
      } else {
        colorsPalette = ColorsPalette.colorsPaletteFull8();
      }
    }
    if (palette.equals("Gray8Colors")) {
      if (isTransparent) {
        colorsPalette = ColorsPalette.colorsPaletteGrayScale8Trans();
      } else {
        colorsPalette = ColorsPalette.colorsPaletteGrayScale8();
      }
    }
    return colorsPalette;
  }

  @Override
  public void setDefault() {
    // TODO Auto-generated method stub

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
   * The method returns the isScaleContoursOnOff.
   * 
   * @return the isScaleContoursOnOff
   */
  public boolean isScaleContoursOnOff() {
    return isScaleContoursOnOff;
  }

  /**
   * Set boolean to isScaleContoursOnOff.
   * 
   * @param isScaleContoursOnOff the isScaleContoursOnOff to set
   */
  public void setScaleContoursOnOff(boolean isScaleContoursOnOff) {
    this.isScaleContoursOnOff = isScaleContoursOnOff;
  }

  /**
   * The method returns the isBackgroundOnOff.
   * 
   * @return the isBackgroundOnOff
   */
  public boolean isBackgroundOnOff() {
    return isBackgroundOnOff;
  }

  /**
   * Set boolean to isBackgroundOnOff.
   * 
   * @param isBackgroundOnOff the isBackgroundOnOff to set
   */
  public void setBackgroundOnOff(boolean isBackgroundOnOff) {
    this.isBackgroundOnOff = isBackgroundOnOff;
  }

  /**
   * The method returns the isBoundaryOnOff.
   * 
   * @return the isBoundaryOnOff
   */
  public boolean isBoundaryOnOff() {
    return isBoundaryOnOff;
  }

  /**
   * Set boolean to isBoundaryOnOff.
   * 
   * @param isBoundaryOnOff the isBoundaryOnOff to set
   */
  public void setBoundaryOnOff(boolean isBoundaryOnOff) {
    this.isBoundaryOnOff = isBoundaryOnOff;
  }

  /**
   * The method returns the isScaleLocation.
   * 
   * @return the isScaleLocation
   */
  public boolean isScaleLocation() {
    return isScaleLocation;
  }

  /**
   * Set boolean to isScaleLocation.
   * 
   * @param isScaleLocation the isScaleLocation to set
   */
  public void setScaleLocation(boolean isScaleLocation) {
    this.isScaleLocation = isScaleLocation;
  }

  /**
   * The method returns the isInfoLocation.
   * 
   * @return the isInfoLocation
   */
  public boolean isInfoLocation() {
    return isInfoLocation;
  }

  /**
   * Set boolean to isInfoLocation.
   * 
   * @param isInfoLocation the isInfoLocation to set
   */
  public void setInfoLocation(boolean isInfoLocation) {
    this.isInfoLocation = isInfoLocation;
  }

  /**
   * The method returns the isTransparent.
   * 
   * @return the isTransparent
   */
  public boolean isTransparent() {
    return isTransparent;
  }

  /**
   * Set boolean to isTransparent.
   * 
   * @param isTransparent the isTransparent to set
   */
  public void setTransparent(boolean isTransparent) {
    this.isTransparent = isTransparent;
  }

  /**
   * The method returns the palette.
   * 
   * @return the palette
   */
  public String getPalette() {
    return palette;
  }

  /**
   * Set String to palette.
   * 
   * @param palette the palette to set
   */
  public void setPalette(String palette) {
    this.palette = palette;
  }

  /**
   * The method returns the scalePosition.
   * 
   * @return the scalePosition
   */
  public String getScalePosition() {
    return scalePosition;
  }

  /**
   * Set String to scalePosition.
   * 
   * @param scalePosition the scalePosition to set
   */
  public void setScalePosition(String scalePosition) {
    this.scalePosition = scalePosition;
  }

  /**
   * The method returns the infoPosition.
   * 
   * @return the infoPosition
   */
  public String getInfoPosition() {
    return infoPosition;
  }

  /**
   * Set String to infoPosition.
   * 
   * @param infoPosition the infoPosition to set
   */
  public void setInfoPosition(String infoPosition) {
    this.infoPosition = infoPosition;
  }

  /**
   * The method returns the scaleLocationX.
   * 
   * @return the scaleLocationX
   */
  public int getScaleLocationX() {
    return scaleLocationX;
  }

  /**
   * Set int to scaleLocationX.
   * 
   * @param scaleLocationX the scaleLocationX to set
   */
  public void setScaleLocationX(int scaleLocationX) {
    this.scaleLocationX = scaleLocationX;
  }

  /**
   * The method returns the scaleLocationY.
   * 
   * @return the scaleLocationY
   */
  public int getScaleLocationY() {
    return scaleLocationY;
  }

  /**
   * Set int to scaleLocationY.
   * 
   * @param scaleLocationY the scaleLocationY to set
   */
  public void setScaleLocationY(int scaleLocationY) {
    this.scaleLocationY = scaleLocationY;
  }

  /**
   * The method returns the infoLocationX.
   * 
   * @return the infoLocationX
   */
  public int getInfoLocationX() {
    return infoLocationX;
  }

  /**
   * Set int to infoLocationX.
   * 
   * @param infoLocationX the infoLocationX to set
   */
  public void setInfoLocationX(int infoLocationX) {
    this.infoLocationX = infoLocationX;
  }

  /**
   * The method returns the infoLocationY.
   * 
   * @return the infoLocationY
   */
  public int getInfoLocationY() {
    return infoLocationY;
  }

  /**
   * Set int to infoLocationY.
   * 
   * @param infoLocationY the infoLocationY to set
   */
  public void setInfoLocationY(int infoLocationY) {
    this.infoLocationY = infoLocationY;
  }

  /**
   * The method return the isCurrentStep.
   * 
   * @return the currentStep
   */
  public boolean isCurrentStep() {
    return currentStep;
  }

  /**
   * The method sets the boolean.
   * 
   * @param currentStep the currentStep to set
   */
  public void setCurrentStep(boolean currentStep) {
    this.currentStep = currentStep;
  }

  /**
   * The method return the isAllSteps.
   * 
   * @return the allSteps
   */
  public boolean isAllSteps() {
    return allSteps;
  }

  /**
   * The method sets the boolean.
   * 
   * @param allSteps the allSteps to set
   */
  public void setAllSteps(boolean allSteps) {
    this.allSteps = allSteps;
  }

  /**
   * The method return the getEspecifiedMax.
   * 
   * @return the especifiedMax
   */
  public Double getSpecifiedMax() {
    return specifiedMax;
  }

  /**
   * The method sets the double.
   * 
   * @param specifiedMax the specifiedMax to set
   */
  public void setSpecifiedMax(double specifiedMax) {
    this.specifiedMax = specifiedMax;
  }

  /**
   * The method return the getEspecifiedMin.
   * 
   * @return the especifiedMin
   */
  public Double getSpecifiedMin() {
    return specifiedMin;
  }

  /**
   * The method sets the double.
   * 
   * @param specifiedMin the specifiedMin to set
   */
  public void setSpecifiedMin(double specifiedMin) {
    this.specifiedMin = specifiedMin;
  }

  /**
   * returns the maximum scale value.
   * @return the maximum scale value
   */
  public Double getScaleMax() {
    return scaleMax;
  }

  /**
   * Sets the maximum scale value.
   * 
   * @param scaleMax the maximum scale value.
   */
  public void setScaleMax(Double scaleMax) {
    this.scaleMax = scaleMax;
  }

  /**
   * Returns the minimum scale value.
   * @return the minimum scale value
   */
  public Double getScaleMin() {
    return scaleMin;
  }

  /**
   * Sets the minimum scale value.
   * 
   * @param scaleMin the minimum scale value.
   */
  public void setScaleMin(Double scaleMin) {
    this.scaleMin = scaleMin;
  }

}
