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

package br.ufmg.dees.insane.ui.rich.crosssection.view;

import br.ufmg.dees.insane.commons.visualizable.Visualizable;

import java.awt.Color;
import java.io.Serializable;

/**
 * The material point visualizable.
 * 
 * @author Debora Cordeiro
 *
 */
public class MaterialPointVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;

  private Color colorPoint = new Color(0, 0, 0);

  private boolean isOn = false;

  private boolean selectable = true;

  private boolean isCoordsOn = false;

  private boolean isLabelOn = false;

  /**
   * The constructor.
   * 
   **/
  public MaterialPointVisualizable() {

  }

  @Override
  public Color getColor() {
    return colorPoint;
  }

  @Override
  public String getLabel() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Color getLabelColor() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public String getLabelFontType() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getLabelSize() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public byte getLabelStyle() {
    // TODO Auto-generated method stub
    return 0;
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
    this.colorPoint = color;

  }

  @Override
  public void setDefault() {
    // TODO Auto-generated method stub

  }

  @Override
  public void setIsOn(boolean isOn) {
    this.isOn = isOn;

  }

  @Override
  public void setLabel(String arg0) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setLabelColor(Color arg0) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setLabelFontType(String arg0) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setLabelOn(boolean arg0) {
    this.isLabelOn = arg0;
  }

  @Override
  public void setLabelSize(int arg0) {
    // TODO Auto-generated method stub

  }

  @Override
  public void setLabelStyle(byte arg0) {
    // TODO Auto-generated method stub

  }

  /**
   * Returns the colorPoint.
   * @return the colorPoint
   */
  public Color getColorPoint() {
    return colorPoint;
  }

  /**
   * Sets the colorPoint.
   * @param colorPoint the colorPoint to set
   */
  public void setColorPoint(Color colorPoint) {
    this.colorPoint = colorPoint;
  }

  /**
   * Returns if is selectable.
   * @return the selectable
   */
  public boolean isSelectable() {
    return selectable;
  }

  /**
   * Sets if is selectable.
   * @param selectable the selectable to set
   */
  public void setSelectable(boolean selectable) {
    this.selectable = selectable;
  }

  /**
   * Returns if isCoords On.
   * @return the isCoordsOn
   */
  public boolean isCoordsOn() {
    return isCoordsOn;
  }

  /**
   * Sets if isCoords On.
   * @param isCoordsOn the isCoordsOn to set
   */
  public void setCoordsOn(boolean isCoordsOn) {
    this.isCoordsOn = isCoordsOn;
  }
}
