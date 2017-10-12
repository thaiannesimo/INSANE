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
import java.util.ArrayList;
import java.util.HashMap;

/**
 * A class representing the visualization properties.
 * 
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007
 */
public class MaterialsVisualizable extends FaceVisualizable implements Visualizable, Serializable {

  private HashMap<String, Color> materialsColorMap = new HashMap<String, Color>();

  private static final long serialVersionUID = 1L;

  /**
   * The Constructor method for this class.
   */
  public MaterialsVisualizable() {
    setDefault();
  }

  @Override
  public void setDefault() {
    this.setColor(new Color(0, 51, 102));
    this.setLabel("");
    this.setLabelColor(new Color(180, 180, 180));
    this.setLabelFontType("Arial");
    this.setLabelSize(10);
    this.setLabelStyle((byte) Font.PLAIN);
    this.setLabelOn(false);
    this.setIsOn(false);
    this.setFillType("TRANSPARENT");
    this.setIntensity(0.75f);
    this.setSelectable(true);
    this.setInvisibleList(new ArrayList<Object>());
  }

  /**
   * Returns color list.
   * @return color list
   */
  public ArrayList<Color> getColorsList() {
    ArrayList<Color> colors = new ArrayList<Color>();
    colors.add(new Color(180, 180, 180));
    colors.add(new Color(80, 120, 175));
    colors.add(Color.RED);
    colors.add(Color.GREEN);
    colors.add(Color.YELLOW);
    colors.add(Color.ORANGE);
    colors.add(Color.BLUE);
    colors.add(Color.GRAY);
    colors.add(Color.CYAN);
    colors.add(Color.MAGENTA);
    return colors;
  }

  /**
   * Adds color.
   * @param label label.
   */
  public void addColor(String label) {
    int index = materialsColorMap.keySet().size();
    if (!this.materialsColorMap.containsKey(label)) {
      this.materialsColorMap.put(label, getColorsList().get(index));
    }
  }

  /**
   * Returns color.
   * @param label label.
   * @return color
   */
  public Color getColor(String label) {
    Color color = new Color(0, 0, 0);
    if (this.materialsColorMap.containsKey(label)) {
      color = this.materialsColorMap.get(label);
    } else {
      int index = materialsColorMap.keySet().size();
      this.materialsColorMap.put(label, getColorsList().get(index));
    }
    return color;
  }

  /**
   * Return the HashMap of String,Color.
   * @return the materialsColorMap the HashMap of String,Color.
   */
  public HashMap<String, Color> getMaterialsColorMap() {
    return materialsColorMap;
  }

  /**
   * Sets the HashMap of String,Color to materialsColorMap.
   * @param materialsColorMap the materialsColorMap to set
   */
  public void setMaterialsColorMap(HashMap<String, Color> materialsColorMap) {
    this.materialsColorMap = materialsColorMap;
  }

}