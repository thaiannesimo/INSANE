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

/**
 * Color selection class.
 * @author Samuel Silva Penna
 */
public class ColorSelection {

  /**
   * colorList.
   * @return color list.
   */
  public static Color[] colorList() {
    Color[] colors = new Color[30];

    colors[0] = new Color(0, 255, 0);
    colors[2] = new Color(255, 51, 255);
    colors[4] = new Color(153, 153, 255);
    colors[5] = new Color(0, 255, 255);
    colors[6] = new Color(255, 0, 0);
    colors[1] = new Color(255, 255, 0);
    colors[3] = new Color(0, 0, 255);
    colors[7] = new Color(255, 153, 0);
    colors[8] = new Color(153, 255, 255);
    colors[9] = new Color(255, 153, 153);

    colors[10] = new Color(0, 0, 204);
    colors[11] = new Color(153, 153, 153);
    colors[12] = new Color(255, 204, 204);
    colors[13] = new Color(204, 255, 204);
    colors[14] = new Color(204, 0, 102);
    colors[15] = new Color(153, 153, 0);
    colors[16] = new Color(0, 153, 255);
    colors[17] = new Color(85, 203, 145);
    colors[18] = new Color(147, 88, 62);
    colors[19] = new Color(100, 100, 100);

    colors[20] = new Color(0, 0, 102);
    colors[21] = new Color(153, 153, 53);
    colors[22] = new Color(255, 4, 204);
    colors[23] = new Color(2, 255, 204);
    colors[24] = new Color(204, 0, 102);
    colors[25] = new Color(153, 53, 0);
    colors[26] = new Color(0, 153, 25);
    colors[27] = new Color(8, 203, 145);
    colors[28] = new Color(147, 88, 62);
    colors[29] = new Color(100, 10, 10);

    return colors;
  }
  
  public static Color colorList(int i) {
    Color color =  colorList()[i];
    return color;
  }

}
