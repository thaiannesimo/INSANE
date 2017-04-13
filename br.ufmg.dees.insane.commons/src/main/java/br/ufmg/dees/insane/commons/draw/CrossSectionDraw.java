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

package br.ufmg.dees.insane.commons.draw;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Vertex;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

import com.jogamp.opengl.GL2;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * This class is extended by every draw that represents a cross section.
 * 
 * @author Debora Cordeiro
 * @since 2008
 */

public class CrossSectionDraw extends Draw {

  private Color colorL = new Color(255, 255, 0);
  private Color colorB = new Color(255, 0, 0);
  private Color colorSelected = new Color(255, 255, 255);
  private ArrayList<IPoint3d> pointsList = new ArrayList<IPoint3d>();
  private LinkedList<Vertex> verticesList = new LinkedList<Vertex>();

  /**
   * This method obtains a list of points from a vertices list.
   * 
   * @param verticesList the vertices list.
   * @return pointsList the points list.
   */
  public ArrayList<IPoint3d> composePointsList(LinkedList<Vertex> verticesList) {
    this.verticesList = verticesList;
    for (int i = 0; i < verticesList.size(); i++) {
      IPoint3d p = verticesList.get(i).getCoords();
      pointsList.add(p);
    }
    return pointsList;
  }

  @Override
  public void draw(GL2 gl) {

  }

  @Override
  public Rectangle getBounds() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public Point getLocation() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public int getOrientation() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public Shape getRotatedBounds() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public void setLocation(Point loc) {
    // TODO Auto-generated method stub
  }

  @Override
  public void setOrientation(int orient) {
    // TODO Auto-generated method stub
  }

  /**
   * Returns the colorL.
   * @return the colorL
   */
  public Color getColorL() {
    return colorL;
  }

  /**
   * Sets the colorL.
   * @param colorL the colorL to set
   */
  public void setColorL(Color colorL) {
    this.colorL = colorL;
  }

  /**
   * Returns the colorB.
   * @return the colorB
   */
  public Color getColorB() {
    return colorB;
  }

  /**
   * Sets the colorB.
   * @param colorB the colorB to set
   */
  public void setColorB(Color colorB) {
    this.colorB = colorB;
  }

  /**
   * Returns the pointsList.
   * @return the pointsList
   */
  public ArrayList<IPoint3d> getPointsList() {
    return pointsList;
  }

  /**
   * Sets the pointsList.
   * @param pointsList the pointsList to set
   */
  public void setPointsList(ArrayList<IPoint3d> pointsList) {
    this.pointsList = pointsList;
  }

  /**
   * Returns the verticesList.
   * @return the verticesList
   */
  public LinkedList<Vertex> getVerticesList() {
    return verticesList;
  }

  /**
   * Sets the verticesList.
   * @param verticesList the verticesList to set
   */
  public void setVerticesList(LinkedList<Vertex> verticesList) {
    this.verticesList = verticesList;
  }

  /**
   * Returns the colorSelected.
   * @return the colorSelected
   */
  public Color getColorSelected() {
    return colorSelected;
  }

  /**
   * Sets the colorSelected.
   * @param colorSelected the colorSelected to set
   */
  public void setColorSelected(Color colorSelected) {
    this.colorSelected = colorSelected;
  }

}