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

/**
 * A class representing a AreaGaussPoint for Area coordinates.
 * 
 * @author Marcelo Lucas, Roque Pitangueira
 * @since May 2004
 */
public class AreaGaussPoint extends IntegrationPoint {

  /**
   * The two dimensional array representing the area coordinates for this
   * AreaGaussPoint.
   */
  private static final double[][] AREA_GAUSS_COORDS = {
      // 1 point
      { 0.3333333333, 0.3333333333, 0.3333333333 },
      // 2 points
      { 0, 0, 0, 0, 0, 0 },
      // 3 points
      { 0.5, 0.5, 0, 0, 0.5, 0.5, 0.5, 0, 0.5 },
      // 4 points
      { 0.3333333333333, 0.3333333333333, 0.3333333333333, 0.6, 0.2, 0.2, 0.2, 0.6, 0.2, 0.2, 0.2,
          0.6 },
      // 5 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 6 points
      { 0.8168475730, 0.0915762135, 0.0915762135, 0.0915762135, 0.8168475730, 0.0915762135,
          0.0915762135, 0.0915762135, 0.8168475730, 0.1081030182, 0.4459484909, 0.4459484909,
          0.4459484909, 0.1081030182, 0.4459484909, 0.4459484909, 0.4459484909, 0.1081030182 },
      // 7 points
      { 0.3333333333333, 0.3333333333333, 0.3333333333333, 0.0597158717, 0.4701420641, 0.4701420641,
          0.4701420641, 0.0597158717, 0.4701420641, 0.4701420641, 0.4701420641, 0.0597158717,
          0.7974269853, 0.1012865073, 0.1012865073, 0.1012865073, 0.7974269853, 0.1012865073,
          0.1012865073, 0.1012865073, 0.7974269853 },
      // 8 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 9 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 10 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 11 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
          0, 0 },
      // 12 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
          0, 0, 0, 0, 0 },
      // 13 points
      { 0.869739794195568, 0.065130102902216, 0.065130102902216, 0.065130102902216,
          0.869739794195568, 0.065130102902216, 0.065130102902216, 0.065130102902216,
          0.869739794195568, 0.638444188569809, 0.312865496004875, 0.048690315425316,
          0.048690315425316, 0.638444188569809, 0.312865496004875, 0.312865496004875,
          0.048690315425316, 0.638444188569809, 0.312865496004875, 0.638444188569809,
          0.048690315425316, 0.048690315425316, 0.312865496004875, 0.638444188569809,
          0.638444188569809, 0.048690315425316, 0.312865496004875, 0.479308067841923,
          0.260345966079038, 0.260345966079038, 0.260345966079038, 0.479308067841923,
          0.260345966079038, 0.260345966079038, 0.260345966079038, 0.479308067841923,
          0.333333333333333, 0.333333333333333, 0.333333333333333 } };

  /**
   * The two dimensional array representing the weights related to the area
   * coordinates for this AreaGaussPoint.
   */
  private static final double[][] AREA_GAUSS_WEIGHTS = {
      // 1 point
      { 1 },
      // 2 points
      { 0, 0 },
      // 3 points
      { 0.3333333333, 0.3333333333, 0.3333333333 },
      // 4 points
      { -0.5625, 0.52083333333, 0.52083333333, 0.52083333333 },
      // 5 points
      { 0, 0, 0, 0, 0 },
      // 6 points
      { 0.1099517437, 0.1099517437, 0.1099517437, 0.2233815897, 0.2233815897, 0.2233815897 },
      // 7 points
      { 0.225, 0.1323941527, 0.1323941527, 0.1323941527, 0.1259391805, 0.1259391805, 0.1259391805 },
      // 8 points
      { 0, 0, 0, 0, 0, 0, 0, 0 },
      // 9 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 10 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 11 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 12 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 13 points
      { 0.053347235608839, 0.053347235608839, 0.053347235608839, 0.077113760890257,
          0.077113760890257, 0.077113760890257, 0.077113760890257, 0.077113760890257,
          0.077113760890257, 0.175615257433204, 0.175615257433204, 0.175615257433204,
          -0.14957004446767 }

  };

  /**
   * Constructs an Area Gauss point .
   */
  public AreaGaussPoint() {
    this.setGaussCoords(AREA_GAUSS_COORDS);
    this.setGaussWeights(AREA_GAUSS_WEIGHTS);
  }
}
