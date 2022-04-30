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
 * A class representing Gauss-Legendre points and weights for integration over a triangular domain.
 * @author Kelson Wolff
 * @since January 2021
 * @see 
 */
public class TriangularAreaGaussPoint2 extends IntegrationPoint {
  
  /**
   * The two dimensional array representing the area coordinates for this
   * AreaGaussPoint.
   */
  private static final double[][] TRIANG_AREA_GAUSS_COORDS = {
      // 1 point
      { 0, 0 },
      // 2 points
      { 0, 0, 0, 0 },
      // 3 points
      { 0, 0, 0, 0, 0, 0 },
      // m = n = 2 ----> 4 points
      { 0.1889958E+00, 0.1971688E+00, 0.1279915E+00, 0.1250000E+00, 
        0.7053418E+00, 0.1250000E+00, 0.4776709E+00, 0.5283122E-01 },
      // 5 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 6 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 7 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 8 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // m = n = 3 ----> 9 points
      { 0.1063508E+00, 0.6846439E-01, 0.8452624E-01, 0.8563571E-01, 
        0.6270166E-01, 0.3858025E-01, 0.4718246E+00, 0.8563571E-01, 
        0.3750000E+00, 0.9876543E-01, 0.2781754E+00, 0.3782109E-01, 
        0.8372983E+00, 0.3858025E-01, 0.6654738E+00, 0.3782109E-01, 
        0.4936492E+00, 0.8696116E-02 },
      // 10 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 11 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 12 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 13 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 14 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 15 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // m = n = 4 ----> 16 points
      { 0.6702145E-01, 0.2815038E-01, 0.5797526E-01, 0.4538621E-01,
        0.4617250E-01, 0.3574555E-01, 0.3712631E-01, 0.1512537E-01,
        0.3185529E+00, 0.4538621E-01, 0.2755563E+00, 0.7123562E-01,
        0.2194579E+00, 0.5316166E-01, 0.1764613E+00, 0.2096742E-01,
        0.6467312E+00, 0.3574555E-01, 0.5594389E+00, 0.5316166E-01,
        0.4455469E+00, 0.3508770E-01, 0.3582546E+00, 0.1132675E-01,
        0.8982626E+00, 0.1512537E-01, 0.7770200E+00, 0.2096742E-01,
        0.6188322E+00, 0.1132675E-01, 0.4975896E+00, 0.2100365E-02}
      };

  /**
   * The two dimensional array representing the weights related to the area
   * coordinates for this AreaGaussPoint.
   */
  private static final double[][] TRIANG_AREA_GAUSS_WEIGHTS = {
      // 1 point
      { 0 },
      // 2 points
      { 0, 0 },
      // 3 points
      { 0, 0, 0 },
      // m = n = 2  ----> 4 points
      { 0.1889958E+00, 0.7053418E+00, 0.1279915E+00, 0.4776709E+00 },
      // 5 points
      { 0, 0, 0, 0, 0 },
      // 6 points
      { 0, 0, 0, 0, 0, 0 },
      // 7 points
      { 0, 0, 0, 0, 0, 0, 0 },
      // 8 points
      { 0, 0, 0, 0, 0, 0, 0, 0 },
      // m = n = 3 ----> 9 points
      { 1.1063508E+00, 0.4718246E+00, 0.8372983E+00, 0.8452624E-01,
        0.3750000E+00, 0.6654738E+00, 0.6270166E-01, 0.2781754E+00,
        0.4936492E+00 },
      // 10 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 11 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 12 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 13 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 14 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // 15 points
      { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
      // m = n = 4 ----> 16 points
      { 0.6702145E-01, 0.3185529E+00, 0.6467312E+00, 0.8982626E+00,
        0.5797526E-01, 0.2755563E+00, 0.5594389E+00, 0.7770200E+00,
        0.4617250E-01, 0.2194579E+00, 0.4455469E+00, 0.6188322E+00,
        0.3712631E-01, 0.1764613E+00, 0.3582546E+00, 0.4975896E+00},
  };

  /**
   * Default constructor method.
   */
  public TriangularAreaGaussPoint2() {
    this.setGaussCoords(TRIANG_AREA_GAUSS_COORDS);
    this.setGaussWeights(TRIANG_AREA_GAUSS_WEIGHTS);
  }

}
