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

package br.ufmg.dees.insane.ui.rich.crosssection.model;

import br.ufmg.dees.insane.geometry.halfedgedatastructure.Face;
import br.ufmg.dees.insane.geometry.halfedgedatastructure.HalfEdgeDataStructure;
import br.ufmg.dees.insane.util.geometry.IPoint3d;

/**
 * This class returns the physicals properties of a cross section.
 * 
 * @author Neimar Silveira, Saulo Espindola
 * @since 13/08/2015
 */

public class PhysicalProperties {

  private HalfEdgeDataStructure dataStructure;
  private double area;
  private double momentOfInertiaX;
  private double momentOfInertiaY;
  private double qX;
  private double qY;
  private double polarMomentOfInertia;
  private IPoint3d centroid;
  private double momentOfInertiaCentroidX;
  private double momentOfInertiaCentroidY;

  /**
   * Constructor.
   * @param dataStructure the Half Edge Data Structure
   */
  public PhysicalProperties(HalfEdgeDataStructure dataStructure) {
    this.dataStructure = dataStructure;
  }

  /**
   * Returns dataStructure.
   * @return dataStructure
   */
  public HalfEdgeDataStructure getDataStructure() {
    return dataStructure;
  }

  /**
   * Returns area.
   * @return area
   */
  public double getArea() {
    return area;
  }

  /**
   * Returns momentOfInertiaX.
   * @return momentOfInertiaX
   */
  public double getMomentOfInertiaX() {
    return momentOfInertiaX;
  }

  /**
   * Returns momentOfInertiaY.
   * @return momentOfInertiaY
   */
  public double getMomentOfInertiaY() {
    return momentOfInertiaY;
  }

  /**
   * Returns the first moment of area about the x axis.
   * @return qX the first moment of area about the x axis
   */
  public double getqX() {
    return qX;
  }

  /**
   * Returns the first moment of area about the y axis.
   * @return qY the first moment of area about the y axis
   */
  public double getqY() {
    return qY;
  }

  /**
   * Returns polarMomentOfInertia.
   * @return polarMomentOfInertia
   */
  public double getPolarMomentOfInertia() {
    return polarMomentOfInertia;
  }

  /**
   * Returns centroid.
   * @return centroid
   */
  public IPoint3d getCentroid() {
    return centroid;
  }

  /**
   * Returns momentOfInertiaCentroidX.
   * @return momentOfInertiaCentroidX
   */
  public double getMomentOfInertiaCentroidX() {
    return momentOfInertiaCentroidX;
  }

  /**
   * Returns momentOfInertiaCentroidY.
   * @return momentOfInertiaCentroidY
   */
  public double getMomentOfInertiaCentroidY() {
    return momentOfInertiaCentroidY;
  }

  /**
   * Calculates the area, the moment of inertia and the centroid of the
   * poligone.
   */
  public void calcule() {

    double xIni;
    double yIni;
    double xEnd;
    double yEnd;
    double deltaY;
    double deltaX;
    IPoint3d pontoIni;
    IPoint3d pontoEnd;

    area = 0;
    momentOfInertiaX = 0;
    momentOfInertiaY = 0;

    for (int i = 0; i < dataStructure.getFacesList().size(); i++) {
      Face triangulo = dataStructure.getFacesList().get(i);

      for (int j = 0; j < triangulo.getLoopList().getFirst().getHalfEdgeList().size(); j++) {
        if ((j == (triangulo.getLoopList().getFirst().getHalfEdgeList().size() - 1))) {

          pontoIni = triangulo.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords();
          xIni = pontoIni.getX();
          yIni = pontoIni.getY();

          pontoEnd = triangulo.getLoopList().getFirst().getHalfEdgeList().get(0).getVertex().getCoords();
          xEnd = pontoEnd.getX();
          yEnd = pontoEnd.getY();

        } else {
          pontoIni = triangulo.getLoopList().getFirst().getHalfEdgeList().get(j).getVertex().getCoords();
          xIni = pontoIni.getX();
          yIni = pontoIni.getY();

          pontoEnd = triangulo.getLoopList().getFirst().getHalfEdgeList().get(j + 1).getVertex().getCoords();
          xEnd = pontoEnd.getX();
          yEnd = pontoEnd.getY();
        }

        deltaY = yEnd - yIni;
        deltaX = xEnd - xIni;

        // Area
        area += yIni * deltaX + deltaX * deltaY / 2.0;

        // First moment of area
        qY += 1.0 / 2.0 * (xIni * xIni + xIni * deltaX + deltaX * deltaX / 3.0) * deltaY;
        qX += -1.0 / 2.0 * (yIni * yIni + yIni * deltaY + deltaY * deltaY / 3.0) * deltaX;

        // Moment of inertia
        momentOfInertiaX += -1.0 / 3.0 * (Math.pow(yIni, 3) + 3.0 * Math.pow(yIni, 2) * deltaY / 2.0
            + yIni * Math.pow(deltaY, 2) + Math.pow(deltaY, 3) / 4.0) * deltaX;

        momentOfInertiaY += 1.0 / 3.0 * (Math.pow(xIni, 3) + 3.0 * Math.pow(xIni, 2) * deltaX / 2.0
            + xIni * Math.pow(deltaX, 2) + Math.pow(deltaX, 3) / 4.0) * deltaY;

      }
    }

    if (area < 0) {
      area = area * (-1);
    }

    polarMomentOfInertia = momentOfInertiaX + momentOfInertiaY;

    // Centroid
    double xCentro = qY / area;
    double yCentro = qX / area;
    centroid = new IPoint3d(xCentro, yCentro, 0);

    momentOfInertiaCentroidX = momentOfInertiaX - (area * Math.pow(yCentro, 2));
    momentOfInertiaCentroidY = momentOfInertiaY - (area * Math.pow(xCentro, 2));

  }
}