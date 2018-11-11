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

package br.ufmg.dees.insane.commons.view;

import java.awt.Graphics;
import java.awt.Image;

import javax.swing.JDesktopPane;

/**
 * Class extendig JDesktopPane, with an background image.
 * 
 * @author Flavio Fonseca, Roque Pitangueira
 * @since May 2008
 */
public class InsaneDesktopPane extends JDesktopPane {

  private static final long serialVersionUID = 1L;
  private Image image;
  private int positionX;
  private int positionY;
  public static final int CENTRE = 1;
  public static final int LEFT = 2;
  public static final int RIGHT = 3;
  public static final int TOP = 4;
  public static final int BOTTOM = 5;
  public static final int EXPANDED = 6;

  /**
   * Constructor.
   */
  public InsaneDesktopPane() {

  }

  /**
   * Constructor.
   * 
   * @param image The background image
   * @param positionX The X position of the image.
   * @param positionY The Y position of the image.
   */
  public InsaneDesktopPane(Image image, int positionX, int positionY) {
    this.image = image;
    this.positionX = positionX;
    this.positionY = positionY;
  }

  @Override
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (image != null) {
      int posX = 0;
      int posY = 0;
      int width = image.getWidth(this);
      int height = image.getHeight(this);

      if (positionX == EXPANDED) {
        posX = 0;
        width = this.getWidth();
      } else if (positionX == LEFT) {
        posX = 0;
      } else if (positionX == RIGHT) {
        posX = this.getWidth() - image.getWidth(this);
      } else if (positionX == CENTRE) {
        posX = (this.getWidth() - image.getWidth(this)) / 2;
      } else {
        posX = positionX;
      }

      if (positionY == EXPANDED) {
        posY = 0;
        height = this.getHeight();
      } else if (positionY == TOP) {
        posY = 0;
      } else if (positionY == BOTTOM) {
        posY = this.getHeight() - image.getHeight(this);
      } else if (positionY == CENTRE) {
        posY = (this.getHeight() - image.getHeight(this)) / 2;
      } else {
        posY = positionY;
      }

      g.drawImage(image, posX, posY, width, height, this);
    }
  }

  /**
   * Returns the image.
   * @return the image
   */
  public Image getImage() {
    return image;
  }

  /**
   * Sets the image.
   * @param image the image to set
   */
  public void setImage(Image image) {
    this.image = image;
  }

  /**
   * Return the int.
   * 
   * @return the positionX the int.
   */
  public int getPositionX() {
    return positionX;
  }

  /**
   * Set the int to positionX.
   * 
   * @param positionX the positionX to set
   */
  public void setPositionX(int positionX) {
    this.positionX = positionX;
  }

  /**
   * Return the int.
   * 
   * @return the positionY the int.
   */
  public int getPositionY() {
    return positionY;
  }

  /**
   * Set the int to positionY.
   * 
   * @param positionY the positionY to set
   */
  public void setPositionY(int positionY) {
    this.positionY = positionY;
  }

}
