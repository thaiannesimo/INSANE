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

package br.ufmg.dees.insane.ui.rich.postp;

import java.awt.Color;
import java.util.LinkedList;

/**
 * The class sets differents scale colors.
 * 
 * @author SamuelSilva Penna
 * @since december 2006
 */
public final class ColorsPalette {

  private static float intesity = 0.5f;

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteFull32() {//32 colors pallete
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // DarkBlue
    rangeColor = new Color(35, 30, 110);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(35, 30, 135);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(35, 30, 160);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(35, 30, 190);
    colorsPalette.add(rangeColor);
    // Blue
    rangeColor = new Color(25, 45, 200);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(25, 55, 220);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(25, 65, 235);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(25, 75, 255);
    colorsPalette.add(rangeColor);
    // Cyan
    rangeColor = new Color(0, 105, 250);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 140, 235);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 175, 220);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 205, 185);
    colorsPalette.add(rangeColor);
    // Green
    rangeColor = new Color(110, 225, 110);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(130, 235, 100);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(155, 245, 90);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(175, 255, 80);
    colorsPalette.add(rangeColor);
    // Yellow
    rangeColor = new Color(225, 255, 70);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 255, 75);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 235, 45);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 220, 45);
    colorsPalette.add(rangeColor);
    // Orange
    rangeColor = new Color(255, 195, 60);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 165, 40);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 125, 40);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 95, 60);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(255, 75, 55);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(240, 65, 55);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(225, 55, 55);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(205, 45, 55);
    colorsPalette.add(rangeColor);
    // Dark Red
    rangeColor = new Color(190, 30, 45);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(165, 30, 45);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(140, 30, 45);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(115, 30, 45);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteFull32Trans() { //translucidy
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // DarkBlue
    rangeColor = new Color(0.137f, 0.118f, 0.431f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.137f, 0.118f, 0.529f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.137f, 0.118f, 0.628f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.137f, 0.118f, 0.745f, intesity);
    colorsPalette.add(rangeColor);
    // Blue
    rangeColor = new Color(0.098f, 0.176f, 0.784f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.098f, 0.216f, 0.863f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.098f, 0.255f, 0.922f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.098f, 0.294f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    // Cyan
    rangeColor = new Color(0f, 0.412f, 0.98f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0.549f, 0.922f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0.686f, 0.863f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0.804f, 0.804f, intesity);
    colorsPalette.add(rangeColor);
    // Green
    rangeColor = new Color(0.431f, 0.882f, 0.431f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.51f, 0.922f, 0.392f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.608f, 0.961f, 0.353f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.686f, 1.0f, 0.314f, intesity);
    colorsPalette.add(rangeColor);
    // Yellow
    rangeColor = new Color(1.0f, 1.0f, 0.294f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.922f, 0.961f, 0.275f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.961f, 0.922f, 0.255f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.882f, 0.235f, intesity);
    colorsPalette.add(rangeColor);
    // Orange
    rangeColor = new Color(1.0f, 0.765f, 0.235f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.647f, 0.235f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.51f, 0.235f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.373f, 0.235f, intesity);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(1.0f, 0.294f, 0.216f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.941f, 0.255f, 0.216f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.882f, 0.216f, 0.216f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.804f, 0.177f, 0.216f, intesity);
    colorsPalette.add(rangeColor);
    // Dark Red
    rangeColor = new Color(0.745f, 0.118f, 0.176f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.647f, 0.118f, 0.176f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.549f, 0.118f, 0.176f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.451f, 0.118f, 0.176f, intesity);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteFull8() { // 8 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // Purple
    rangeColor = new Color(35, 30, 149);
    colorsPalette.add(rangeColor);
    // Blue
    rangeColor = new Color(25, 60, 228);
    colorsPalette.add(rangeColor);
    // Other Blue
    rangeColor = new Color(0, 156, 228);
    colorsPalette.add(rangeColor);
    // Green
    rangeColor = new Color(143, 240, 95);
    colorsPalette.add(rangeColor);
    // Yellow
    rangeColor = new Color(240, 240, 68);
    colorsPalette.add(rangeColor);
    // Orange
    rangeColor = new Color(255, 146, 60);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(231, 60, 55);
    colorsPalette.add(rangeColor);
    // Dark Red
    rangeColor = new Color(153, 30, 45);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteFull8Trans() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // Purple
    rangeColor = new Color(0.137f, 0.118f, 0.584f, intesity);
    colorsPalette.add(rangeColor);
    // Blue
    rangeColor = new Color(0.098f, 0.235f, 0.8941f, intesity);
    colorsPalette.add(rangeColor);
    // Other Blue
    rangeColor = new Color(0f, 0.612f, 0.891f, intesity);
    colorsPalette.add(rangeColor);
    // Green
    rangeColor = new Color(0.561f, 0.941f, 0.373f, intesity);
    colorsPalette.add(rangeColor);
    // Yellow
    rangeColor = new Color(0.941f, 0.941f, 0.267f, intesity);
    colorsPalette.add(rangeColor);
    // Orange
    rangeColor = new Color(1.0f, 0.573f, 0.235f, intesity);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(0.906f, 0.235f, 0.216f, intesity);
    colorsPalette.add(rangeColor);
    // Dark Red
    rangeColor = new Color(0.6f, 0.118f, 0.176f, intesity);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteBwr32() { //blue/red
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // Blue
    rangeColor = new Color(0, 0, 95);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 0, 115);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 0, 135);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 0, 155);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 0, 175);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0, 0, 195);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(5, 5, 215);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(25, 25, 235);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(50, 50, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(75, 75, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(105, 105, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(135, 135, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(165, 165, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(195, 195, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(225, 225, 255);
    colorsPalette.add(rangeColor);
    // White
    rangeColor = new Color(255, 255, 255);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(255, 225, 225);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 200, 200);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 175, 175);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 150, 150);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 125, 125);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 100, 100);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 75, 75);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(255, 50, 50);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(235, 25, 25);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(215, 0, 0);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(195, 0, 0);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(175, 0, 0);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(155, 0, 0);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(135, 0, 0);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(115, 0, 0);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(95, 0, 0);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteBwr32Trans() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // Blue
    rangeColor = new Color(0f, 0f, 0.373f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.451f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.529f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.608f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.686f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.765f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.843f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0f, 0f, 0.922f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.039f, 0.039f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.157f, 0.157f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.275f, 0.275f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.392f, 0.392f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.51f, 0.51f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.686f, 0.686f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.784f, 0.784f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    // White
    rangeColor = new Color(0.922f, 0.922f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 1.0f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.922f, 0.922f, intesity);
    // Red
    rangeColor = new Color(1.0f, 0.784f, 0.784f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.686f, 0.686f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.51f, 0.51f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.392f, 0.392f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.275f, 0.275f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.157f, 0.157f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(1.0f, 0.039f, 0.039f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.922f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.843f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.765f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.686f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.608f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.529f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.451f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.373f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteBwr8() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // Blue
    rangeColor = new Color(0, 0, 150);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(60, 60, 205);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(125, 125, 235);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(200, 200, 255);
    colorsPalette.add(rangeColor);
    // White
    rangeColor = new Color(255, 255, 255);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(255, 190, 190);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(203, 95, 95);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(150, 0, 0);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteBwr8Trans() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // Blue
    rangeColor = new Color(0f, 0f, 0.588f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.235f, 0.235f, 0.804f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.49f, 0.49f, 0.922f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.784f, 0.784f, 0.922f, intesity);
    colorsPalette.add(rangeColor);
    // White
    rangeColor = new Color(1.0f, 1.0f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    // Red
    rangeColor = new Color(1.0f, 0.745f, 0.745f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.796f, 0.373f, 0.373f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.588f, 0f, 0f, intesity);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteGrayScale32() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor = new Color(150, 150, 150);

    rangeColor = new Color(255, 255, 255);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(245, 245, 245);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(235, 235, 235);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(225, 225, 225);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(215, 215, 215);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(205, 205, 205);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(195, 195, 195);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(185, 185, 185);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(180, 180, 185);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(175, 175, 175);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(170, 170, 170);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(165, 165, 165);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(160, 160, 160);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(155, 155, 155);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(150, 150, 150);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(145, 145, 145);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(140, 140, 140);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(135, 135, 135);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(130, 130, 130);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(125, 125, 125);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(120, 120, 120);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(115, 115, 115);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(105, 105, 105);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(100, 100, 100);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(95, 95, 95);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(85, 85, 85);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(75, 75, 75);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(65, 65, 65);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(45, 45, 45);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(35, 35, 35);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(25, 25, 25);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(15, 15, 15);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteGrayScale32Trans() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor = new Color(150, 150, 150);

    rangeColor = new Color(1.0f, 1.0f, 1.0f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.961f, 0.961f, 0.961f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.922f, 0.922f, 0.922f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.882f, 0.882f, 0.882f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.843f, 0.843f, 0.843f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.804f, 0.804f, 0.804f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.765f, 0.765f, 0.765f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.726f, 0.726f, 0.726f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.706f, 0.706f, 0.706f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.686f, 0.686f, 0.686f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.667f, 0.667f, 0.667f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.647f, 0.647f, 0.647f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.628f, 0.628f, 0.628f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.608f, 0.608f, 0.608f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.588f, 0.588f, 0.588f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.569f, 0.569f, 0.569f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.549f, 0.549f, 0.549f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.529f, 0.529f, 0.529f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.51f, 0.51f, 0.51f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.49f, 0.49f, 0.49f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.471f, 0.471f, 0.471f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.451f, 0.451f, 0.451f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.412f, 0.412f, 0.412f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.392f, 0.392f, 0.392f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.373f, 0.373f, 0.373f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.333f, 0.333f, 0.333f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.294f, 0.294f, 0.294f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.256f, 0.256f, 0.256f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.177f, 0.177f, 0.177f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.137f, 0.137f, 0.137f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.098f, 0.098f, 0.098f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.059f, 0.059f, 0.059f, intesity);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteGrayScale8() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor = new Color(150, 150, 150);

    rangeColor = new Color(205, 205, 205);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(180, 180, 180);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(155, 155, 155);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(130, 130, 130);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(105, 105, 105);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(80, 80, 80);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(55, 55, 55);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(30, 30, 30);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteGrayScale8Trans() {
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor = new Color(150, 150, 150);

    rangeColor = new Color(0.804f, 0.804f, 0.804f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.706f, 0.706f, 0.706f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.608f, 0.608f, 0.608f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.51f, 0.51f, 0.51f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.412f, 0.412f, 0.412f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.314f, 0.314f, 0.314f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.216f, 0.216f, 0.216f, intesity);
    colorsPalette.add(rangeColor);
    rangeColor = new Color(0.118f, 0.118f, 0.118f, intesity);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteFullMix12() { // 12 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>(); //array list
    Color rangeColor;

    rangeColor = new Color(164, 20, 255); //RGB pattern
    colorsPalette.add(rangeColor);

    rangeColor = new Color(18, 20, 239);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(18, 117, 249);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(18, 253, 253);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(18, 253, 166);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(22, 255, 33);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(180, 255, 33);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(245, 255, 72);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(255, 226, 135);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(255, 175, 1);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(226, 124, 82);
    colorsPalette.add(rangeColor);

    rangeColor = new Color(226, 8, 22);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind, print friendly, photocopy safe)
   * orange to purple (OP)
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteAcessible4OP() { // 4 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Orange 1
    rangeColor = new Color(230, 97, 1);
    colorsPalette.add(rangeColor);
    // 2-Orange 2
    rangeColor = new Color(253, 184, 99);
    colorsPalette.add(rangeColor);
    // 6-Purple 1
    rangeColor = new Color(178, 171, 210);
    colorsPalette.add(rangeColor);
    // 7-Purple 2
    rangeColor = new Color(94, 60, 153);
    colorsPalette.add(rangeColor);
    
    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind)
   * orange to purple (OP)
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteColorBlindSafe10OP() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Orange 1
    rangeColor = new Color(127, 59, 8);
    colorsPalette.add(rangeColor);
    // 2-Orange 2
    rangeColor = new Color(179, 88, 6);
    colorsPalette.add(rangeColor);
    // 3-Orange 3
    rangeColor = new Color(224,130, 20);
    colorsPalette.add(rangeColor);
    // 4-Orange 4
    rangeColor = new Color(253, 184, 99);
    colorsPalette.add(rangeColor);
    // 5-Orange 5
    rangeColor = new Color(254, 224, 182);
    colorsPalette.add(rangeColor);
    // 6-Purple 1
    rangeColor = new Color(216, 218, 235);
    colorsPalette.add(rangeColor);
    // 7-Purple 2
    rangeColor = new Color(178, 171, 210);
    colorsPalette.add(rangeColor);
    // 8-Purple 3
    rangeColor = new Color(128, 115, 172);
    colorsPalette.add(rangeColor);
    // 9-Purple 4
    rangeColor = new Color(84, 39, 136);
    colorsPalette.add(rangeColor);
    // 10-Purple 5
    rangeColor = new Color(45, 0, 75);
    colorsPalette.add(rangeColor);


    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind)
   * pink to green (PiG)
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteColorBlindSafe10PiG() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Pink 1
    rangeColor = new Color(142, 1, 82);
    colorsPalette.add(rangeColor);
    // 2-Pink 2
    rangeColor = new Color(197, 27, 125);
    colorsPalette.add(rangeColor);
    // 3-Pink 3
    rangeColor = new Color(222,119, 174);
    colorsPalette.add(rangeColor);
    // 4-Pink 4
    rangeColor = new Color(241, 182, 218);
    colorsPalette.add(rangeColor);
    // 5-Pink 5
    rangeColor = new Color(253, 224, 239);
    colorsPalette.add(rangeColor);
    // 6-Green 1
    rangeColor = new Color(230, 245, 208);
    colorsPalette.add(rangeColor);
    // 7-Green 2
    rangeColor = new Color(184, 225, 134);
    colorsPalette.add(rangeColor);
    // 8-Green 3
    rangeColor = new Color(127, 188, 65);
    colorsPalette.add(rangeColor);
    // 9-Green 4
    rangeColor = new Color(77, 146, 33);
    colorsPalette.add(rangeColor);
    // 10-Green 5
    rangeColor = new Color(39, 100, 25);
    colorsPalette.add(rangeColor);


    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind)
   * orange to green (OG)
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteColorBlindSafe10OG() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Orange 1
    rangeColor = new Color(84, 48, 5);
    colorsPalette.add(rangeColor);
    // 2-Orange 2
    rangeColor = new Color(140, 81, 10);
    colorsPalette.add(rangeColor);
    // 3-Orange 3
    rangeColor = new Color(191, 129, 45);
    colorsPalette.add(rangeColor);
    // 4-Orange 4
    rangeColor = new Color(223, 194, 125);
    colorsPalette.add(rangeColor);
    // 5-Orange 5
    rangeColor = new Color(246, 232, 195);
    colorsPalette.add(rangeColor);
    // 6-Green 1
    rangeColor = new Color(199, 234, 229);
    colorsPalette.add(rangeColor);
    // 7-Green 2
    rangeColor = new Color(128, 205, 193);
    colorsPalette.add(rangeColor);
    // 8-Green 3
    rangeColor = new Color(53, 151, 143);
    colorsPalette.add(rangeColor);
    // 9-Green 4
    rangeColor = new Color(1, 102, 94);
    colorsPalette.add(rangeColor);
    // 10-Green 5
    rangeColor = new Color(0, 60, 48);
    colorsPalette.add(rangeColor);


    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind)
   * purple to green (PuG)
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteColorBlindSafe10PuG() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Purple 1
    rangeColor = new Color(64, 0, 75);
    colorsPalette.add(rangeColor);
    // 2-Purple 2
    rangeColor = new Color(118, 42, 131);
    colorsPalette.add(rangeColor);
    // 3-Purple 3
    rangeColor = new Color(153, 112, 171);
    colorsPalette.add(rangeColor);
    // 4-Purple 4
    rangeColor = new Color(194, 165, 207);
    colorsPalette.add(rangeColor);
    // 5-Purple 5
    rangeColor = new Color(231, 212, 232);
    colorsPalette.add(rangeColor);
    // 6-Green 1
    rangeColor = new Color(217, 240, 211);
    colorsPalette.add(rangeColor);
    // 7-Green 2
    rangeColor = new Color(166, 219, 160);
    colorsPalette.add(rangeColor);
    // 8-Green 3
    rangeColor = new Color(90, 174, 97);
    colorsPalette.add(rangeColor);
    // 9-Green 4
    rangeColor = new Color(27, 120, 55);
    colorsPalette.add(rangeColor);
    // 10-Green 5
    rangeColor = new Color(0, 68, 27);
    colorsPalette.add(rangeColor);


    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind)
   * red to blue (RB)
   * @return the scale color
   */  
  public static LinkedList<Color> colorsPaletteColorBlindSafe10RB() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Red 1
    rangeColor = new Color(103, 0, 31);
    colorsPalette.add(rangeColor);
    // 2-Red 2
    rangeColor = new Color(178, 24, 43);
    colorsPalette.add(rangeColor);
    // 3-Red 3
    rangeColor = new Color(214, 96, 77);
    colorsPalette.add(rangeColor);
    // 4-Red 4
    rangeColor = new Color(244, 165, 130);
    colorsPalette.add(rangeColor);
    // 5-Red 5
    rangeColor = new Color(253, 219, 199);
    colorsPalette.add(rangeColor);
    // 6-Blue 1
    rangeColor = new Color(209, 229, 240);
    colorsPalette.add(rangeColor);
    // 7-Blue 2
    rangeColor = new Color(146, 197, 222);
    colorsPalette.add(rangeColor);
    // 8-Blue 3
    rangeColor = new Color(67, 147, 195);
    colorsPalette.add(rangeColor);
    // 9-Blue 4
    rangeColor = new Color(33, 102, 172);
    colorsPalette.add(rangeColor);
    // 10-Blue 5
    rangeColor = new Color(5, 48, 97);
    colorsPalette.add(rangeColor);


    return colorsPalette;
  }
  
  /**
   * The method return a scale color (accessible for color blind)
   * orange to blue (OB)
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteColorBlindSafe10OB() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 1-Orange 1
    rangeColor = new Color(165, 0, 38);
    colorsPalette.add(rangeColor);
    // 2-Orange 2
    rangeColor = new Color(215, 48, 39);
    colorsPalette.add(rangeColor);
    // 3-Orange 3
    rangeColor = new Color(244, 109, 67);
    colorsPalette.add(rangeColor);
    // 4-Orange 4
    rangeColor = new Color(253, 174, 97);
    colorsPalette.add(rangeColor);
    // 5-Orange 5
    rangeColor = new Color(254, 224, 144);
    colorsPalette.add(rangeColor);
    // 6-Blue 1
    rangeColor = new Color(224, 243, 248);
    colorsPalette.add(rangeColor);
    // 7-Blue 2
    rangeColor = new Color(171, 217, 233);
    colorsPalette.add(rangeColor);
    // 8-Blue 3
    rangeColor = new Color(116, 173, 209);
    colorsPalette.add(rangeColor);
    // 9-Blue 4
    rangeColor = new Color(69, 117, 180);
    colorsPalette.add(rangeColor);
    // 10-Blue 5
    rangeColor = new Color(49, 54, 149);
    colorsPalette.add(rangeColor);


    return colorsPalette;
  }
  
  /**
   * The method return a scale color.
   * 
   * @return the scale color
   */
  public static LinkedList<Color> colorsPaletteGrey6() { // 10 colors palette
    LinkedList<Color> colorsPalette = new LinkedList<Color>();
    Color rangeColor;

    // 2-Grey11
    rangeColor = new Color(28, 28, 28);
    colorsPalette.add(rangeColor);
    // 3-Grey21
    rangeColor = new Color(54, 54, 54);
    colorsPalette.add(rangeColor);
    // 4-Grey31
    rangeColor = new Color(79, 79, 79);
    colorsPalette.add(rangeColor);
    // 5-Grey
    rangeColor = new Color(128, 128, 128);
    colorsPalette.add(rangeColor);
    // 6-Dark grey
    rangeColor = new Color(169, 169, 169);
    colorsPalette.add(rangeColor);
    // 7-Light grey
    rangeColor = new Color(211, 211, 211);
    colorsPalette.add(rangeColor);

    return colorsPalette;
  }

  /**
   * The method return the getIntesity.
   * 
   * @return the intesity
   */
  public static float getIntesity() {
    return intesity;
  }

  /**
   * The method sets the float.
   * 
   * @param intesity the intesity to set
   */
  public static void setIntesity(float intesity) {
    ColorsPalette.intesity = intesity;
  }

} // end of this class
