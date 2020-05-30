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

package br.ufmg.dees.insane.util.geometry;

import java.io.Serializable;
import java.util.ArrayList;

/**
 * The IPolygon class.
 * @author Debora
 * @since 24/10/2008
 */
public class IPolygon implements Serializable {

  private static final long serialVersionUID = 1L;

  private ArrayList<IPoint3d> pointsList;
  private String label;

  /**
   * Default Constructs.
   */
  public IPolygon() {

  }

  /**
   * Constructs and initializes a IPolygon from the array of ipont3d.
   * 
   * @param pointsList the array of ipoint3d.
   */
  public IPolygon(ArrayList<IPoint3d> pointsList) {
    this.pointsList = pointsList;
  }

  /**
   * Constructs and initializes a IPolygon from the array of IPoint3d.
   * 
   * @param pointsList the array of ipoint3d.
   * @param label the polygons label.
   */
  public IPolygon(ArrayList<IPoint3d> pointsList, String label) {
    this.pointsList = pointsList;
    this.label = label;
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
   * Returns the label.
   * @return the label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets the label.
   * @param label the label to set
   */
  public void setLabel(String label) {
    this.label = label;
  }
  
  /**
   * Returns the area of this IPolygon.
   * 
   * <p>Adapted from: http://www.mathopenref.com/coordpolygonarea.html
   * 
   * @author Humberto Monteiro
   * 
   * @return The area of this polygon.
   */
  public double getArea() {
    int numPoints = this.pointsList.size();
    double cumulativeArea = 0.0;
    for (int i = 0; i < numPoints; i++) {
      if (i + 1 == numPoints) {
        cumulativeArea += this.pointsList.get(numPoints - 1).getX() * this.pointsList.get(0).getY() 
            - this.pointsList.get(0).getX() * this.pointsList.get(numPoints - 1).getY();
        
      } else {
        cumulativeArea += this.pointsList.get(i).getX() * this.pointsList.get(i + 1).getY() 
            - this.pointsList.get(i + 1).getX() * this.pointsList.get(i).getY();
      }    
    }
    double area = Math.abs(cumulativeArea) / 2.0;
    
    return area;
  }

  /**
   * Returns the centroid of a polygon in the plane x-y.
   * @return an instance of the class IPoint3d
   */
  public IPoint3d getCentroid() {
    ArrayList<IPoint3d> points = this.pointsList;
    double cx = 0.0;
    double cy = 0.0;
    for (int i = 0; i < points.size() - 1; i++) {
      IPoint3d p1 = points.get(i);
      IPoint3d p2 = points.get(i + 1);
      double aux = p1.getX() * p2.getY() - p2.getX() * p1.getY();
      cx = cx + (p1.getX() + p2.getX()) * aux;
      cy = cy + (p1.getY() + p2.getY()) * aux;
    }
    IPoint3d p1 = points.get(points.size() - 1);
    IPoint3d p2 = points.get(0);
    double aux = p1.getX() * p2.getY() - p2.getX() * p1.getY();
    cx = cx + (p1.getX() + p2.getX()) * aux;
    cy = cy + (p1.getY() + p2.getY()) * aux;

    double area = this.getSignedArea();
    cx = cx / (6.0 * area);
    cy = cy / (6.0 * area);
    return new IPoint3d(cx, cy);
  }

  /**
   * Returns the signed area of a polygon in the plane x-y.
   * @return a {@link Double} value
   */
  public double getSignedArea() {
    ArrayList<IPoint3d> points = this.pointsList;
    double area = 0.0;
    for (int i = 0; i < points.size() - 1; i++) {
      IPoint3d p1 = points.get(i);
      IPoint3d p2 = points.get(i + 1);
      area = area + p1.getX() * p2.getY() - p2.getX() * p1.getY();
    }
    IPoint3d p1 = points.get(points.size() - 1);
    IPoint3d p2 = points.get(0);
    area = area + p1.getX() * p2.getY() - p2.getX() * p1.getY();
    return 0.5 * area;
  }

}