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

package br.ufmg.dees.insane.util.numericalintegration;

import java.util.ArrayList;

/**
 * A class representing a IntegrationPoint.
 * 
 * @author Marcelo Lucas, Roque Pitangueira, João Felipe Melo
 * @since May 2004
 */
public class IntegrationPoint {

  /**
   * The two dimensional array containing the POSSIBLE coordinates of this
   * GaussPoint.
   */
  private double[][] gaussCoords;

  /**
   * The two dimensional array containing the product of POSSIBLE weights of
   * this GaussPoint.
   */
  private double[][] gaussWeights;

  public static final int GAUSS = 1;
  public static final int AREA_GAUSS = 2;
  public static final int VOLUME_GAUSS = 3;
  public static final int LOGARITHMIC = 4;
  public static final int TRIANG_AREA_GAUSS = 5;
  public static final int GAUSS_LOBATTO = 6;

  /**
   * Returns the gaussCoord of this IntegrationPoint.
   * 
   * @param a
   *          The integration order which this IntegrationPoint will be used.
   * @param b
   *          The number of AreaGaussPoint.
   * @return the gaussCoord of this IntegrationPoint.
   */
  public double getCoord(int a, int b) {
    return gaussCoords[a][b];
  }

  /**
   * Returns the weight of this IntegrationPoint.
   * 
   * @param a
   *          The integration order which this IntegrationPoint will be used.
   * @param b
   *          The number of AreaGaussPoint.
   * @return the weight of this IntegrationPoint.
   */
  public double getWeight(int a, int b) {
    return gaussWeights[a][b];
  }

  /**
   * Returns the gaussCoords.
   * @return the gaussCoords
   */
  public double[][] getGaussCoords() {
    return gaussCoords;
  }

  /**
   * Sets the gaussCoords.
   * @param gaussCoords the gaussCoords to set
   */
  public void setGaussCoords(double[][] gaussCoords) {
    this.gaussCoords = gaussCoords;
  }

  /**
   * Returns the gaussWeights.
   * @return the gaussWeights
   */
  public double[][] getGaussWeights() {
    return gaussWeights;
  }

  /**
   * Sets the gaussWeights.
   * @param gaussWeights the gaussWeights to set
   */
  public void setGaussWeights(double[][] gaussWeights) {
    this.gaussWeights = gaussWeights;
  }

  /**
   * createInstance.
   * @param type The type instance to create.
   * @return The instance asked.
   */
  public static IntegrationPoint createInstance(int type) {

    IntegrationPoint ip = null;

    switch (type) {

      case 1:
        ip = new GaussPoint();
        break;
  
      case 2:
        ip = new AreaGaussPoint();
        break;
  
      case 3:
        ip = new VolumeGaussPoint();
        break;
  
      case 4:
        ip = new LogarithmicGaussPoint();
        break;
  
      case 5:
        ip = new TriangularAreaGaussPoint();
        break;
  
      default:
        throw new UnsupportedOperationException("undefined integration point type!");
    }

    return ip;

  }

  /**
   * Returns an object GaussPoint or GaussLobattoPoint for ParametricElement.Bar
   * Elements.
   * 
   * @param integrationPointType
   *          0 for GaussPoint, 2 for GaussLobattoPoint.
   * @return GaussPoint or GaussLobattoPoint object.
   */
  public static IntegrationPoint createBarIntegrationPoints(int integrationPointType) {

    switch (integrationPointType) {

      case 0:
        return new GaussPoint();
      // break;
  
      case 2:
        return new GaussLobattoPoint();
      // break;
      default:
        throw new UnsupportedOperationException("Integration Point not supported!");
    }
  }

  /**
   * Fills ArrayLists with integration points and weights.
   * 
   * @param iNumberNaturalCoords
   *          The number of natural coordinates.
   * @param integrationOrder
   *          The integration order to be used.
   * @param integrationPointType
   *          The type of integration point to be used.
   * @param gaussPoints
   *          An arraylist with the integration points.
   * @param gaussWeights
   *          An arraylist with the integration weights.
   */
  public static void fillArrayWithIntegrationPoints(int iNumberNaturalCoords, int integrationOrder,
      int integrationPointType, ArrayList<double[]> gaussPoints, ArrayList<Double> gaussWeights) {

    IntegrationPoint iIntegrationPoints = IntegrationPoint.createInstance(integrationPointType);
    gaussPoints.clear();
    gaussWeights.clear();

    if (iIntegrationPoints instanceof TriangularAreaGaussPoint) {
      for (int i = 0; i < integrationOrder; i++) {
        double[] point = new double[2];
        point[0] = iIntegrationPoints.getCoord(integrationOrder - 1, 2 * i);
        point[1] = iIntegrationPoints.getCoord(integrationOrder - 1, 2 * i + 1);
        gaussPoints.add(point);
        double weight = iIntegrationPoints.getWeight(integrationOrder - 1, i);
        gaussWeights.add(weight);
      }
    } else {

      switch (iNumberNaturalCoords) {

        case 0:
          for (int i = 0; i < 1; i++) {
            double[] point = new double[1];
            point[0] = 1.0;
            gaussPoints.add(point);
            double weight = 1.0;
            gaussWeights.add(weight);
          }
          break;
  
        case 1:
          for (int i = 0; i < integrationOrder; i++) {
            double[] point = new double[iNumberNaturalCoords];
            point[0] = iIntegrationPoints.getCoord(integrationOrder - 1, i);
            gaussPoints.add(point);
            double weight = iIntegrationPoints.getWeight(integrationOrder - 1, i);
            gaussWeights.add(weight);
          }
          break;
  
        case 2:
          for (int i = 0; i < integrationOrder; i++) {
            for (int j = 0; j < integrationOrder; j++) {
              double[] point = new double[iNumberNaturalCoords];
              point[0] = iIntegrationPoints.getCoord(integrationOrder - 1, i);
              point[1] = iIntegrationPoints.getCoord(integrationOrder - 1, j);
              gaussPoints.add(point);
              double weight = iIntegrationPoints.getWeight(integrationOrder - 1, i)
                  * iIntegrationPoints.getWeight(integrationOrder - 1, j);
              gaussWeights.add(weight);
            }
          }
          break;
  
        case 3:
          for (int i = 0; i < integrationOrder; i++) {
            for (int j = 0; j < integrationOrder; j++) {
              for (int z = 0; z < integrationOrder; z++) {
                double[] point = new double[iNumberNaturalCoords];
                point[0] = iIntegrationPoints.getCoord(integrationOrder - 1, i);
                point[1] = iIntegrationPoints.getCoord(integrationOrder - 1, j);
                point[2] = iIntegrationPoints.getCoord(integrationOrder - 1, z);
                gaussPoints.add(point);
                double weight = iIntegrationPoints.getWeight(integrationOrder - 1, i)
                    * iIntegrationPoints.getWeight(integrationOrder - 1, j)
                    * iIntegrationPoints.getWeight(integrationOrder - 1, z);
                gaussWeights.add(weight);
              }
            }
          }
          break;
  
        default:
          throw new UnsupportedOperationException("Integration points array not supported!");
      }
    }
  }

}
