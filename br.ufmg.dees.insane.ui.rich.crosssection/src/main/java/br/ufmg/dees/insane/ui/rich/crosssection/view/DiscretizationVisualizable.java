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
import java.util.ArrayList;
import java.util.HashMap;

/**
 * The discretization visualizable.
 * 
 * @author Debora Cordeiro
 *
 */
public class DiscretizationVisualizable implements Visualizable, Serializable {

  private static final long serialVersionUID = 1L;
  private Color colorLine = new Color(255, 255, 0);
  private HashMap<String, Color> colorBodyList = new HashMap<String, Color>();

  private ArrayList<Object> invisibleList;

  private boolean isOn = true;
  private boolean selectable = true;

  /**
   * The constructor.
   * 
   **/
  public DiscretizationVisualizable() {

  }

  @Override
  public Color getColor() {
    return null;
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
    return false;
  }

  @Override
  public boolean isOn() {
    return isOn;
  }

  @Override
  public void setColor(Color color) {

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
    // TODO Auto-generated method stub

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
   * Returns the colorLine.
   * @return the colorLine
   */
  public Color getColorLine() {
    return colorLine;
  }

  /**
   * Sets the colorLine.
   * @param colorLine the colorLine to set
   */
  public void setColorLine(Color colorLine) {
    this.colorLine = colorLine;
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
   * Returns the invisibleList.
   * @return the invisibleList
   */
  public ArrayList<Object> getInvisibleList() {
    return invisibleList;
  }

  /**
   * Sets the invisibleList.
   * @param invisibleList the invisibleList to set
   */
  public void setInvisibleList(ArrayList<Object> invisibleList) {
    this.invisibleList = invisibleList;
  }
}
