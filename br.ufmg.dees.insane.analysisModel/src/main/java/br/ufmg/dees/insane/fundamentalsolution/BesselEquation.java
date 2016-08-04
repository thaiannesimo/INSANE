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

package br.ufmg.dees.insane.fundamentalsolution;

/**
 * A class containing the Bessel Function.
 * 
 * @author Adimar Fernandes Maia.
 * @since September 2012.
 */
public class BesselEquation {

  /**
   * Returns the AZ and BZ Bessel Equation values.
   * 
   * @param z - Bessel Function Parameter
   * @return A double array containing the AZ and BZ Bessel Functions values.
   */
  public static double[] getBesselValues(double z) {

    double k0z = 0;
    double k1z = 0;

    double aI = 0.0;
    double bI = 0.0;
    double bIC = 0.0;

    double logz2 = Math.log(z / 2.0);

    if (z <= 2.0) {

      double t = z / 3.75;

      double i0z = 1.0 + 3.5156229 * Math.pow(t, 2) + 3.0899424 * Math.pow(t, 4)
          + 1.2067492 * Math.pow(t, 6) + 0.2659732 * Math.pow(t, 8) + 0.0360768 * Math.pow(t, 10)
          + 0.0045813 * Math.pow(t, 12);

      double i1z = z * (0.5 + 0.87890594 * Math.pow(t, 2) + 0.51498869 * Math.pow(t, 4)
          + 0.15084934 * Math.pow(t, 6) + 0.02658733 * Math.pow(t, 8) + 0.00301532 * Math.pow(t, 10)
          + 0.00032411 * Math.pow(t, 12));

      double s = z / 2.0;

      k0z = -Math.log(s) * i0z - 0.57721566 + 0.4227842 * Math.pow(s, 2)
          + 0.23069756 * Math.pow(s, 4) + 0.03488590 * Math.pow(s, 6) + 0.00262698 * Math.pow(s, 8)
          + 0.00010750 * Math.pow(s, 10) + 0.0000074 * Math.pow(s, 12);

      k1z = (1.0 / z) * (z * Math.log(s) * i1z + 1.0 + 0.15443144 * Math.pow(s, 2)
          - 0.67278579 * Math.pow(s, 4) - 0.18156897 * Math.pow(s, 6) - 0.01919402 * Math.pow(s, 8)
          - 0.00110404 * Math.pow(s, 10) - 0.00004686 * Math.pow(s, 12));

      aI = -5.085779974838729 * Math.pow(10, -10)
          * (9.831332508950214 * Math.pow(10, 8)
              - 4.246708736290713 * Math.pow(10, 7) * Math.pow(z, 2)
              + 2.4578313527910596 * Math.pow(10, 8) * logz2 * Math.pow(z, 2)
              - 1.719415159673181 * Math.pow(10, 7) * Math.pow(z, 4)
              + 2.0482228526083235 * Math.pow(10, 7) * logz2 * Math.pow(z, 4)
              - 776948.4881471497 * Math.pow(z, 6) + 639922.8948560765 * logz2 * Math.pow(z, 6)
              - 15937.206367754872 * Math.pow(z, 8) + 10699.437216964026 * logz2 * Math.pow(z, 8)
              - 161.429731095678 * Math.pow(z, 10) + 107.4283068231513 * logz2 * Math.pow(z, 10)
              - 3.552337367991011 * Math.pow(z, 12) + 1.0 * logz2 * Math.pow(z, 12));

      bIC = -5.50487954760231 * Math.pow(10, -10)
          * (3.488436178474955 * Math.pow(10, 8)
              - 1.1561912949161963 * Math.pow(10, 8) * Math.pow(z, 2)
              + 3.4060667647628736 * Math.pow(10, 8) * logz2 * Math.pow(z, 2)
              - 2.103875705835279 * Math.pow(10, 7) * Math.pow(z, 4)
              + 2.3653561129703213 * Math.pow(10, 7) * logz2 * Math.pow(z, 4)
              - 853997.8809886262 * Math.pow(z, 6) + 689743.0058451308 * logz2 * Math.pow(z, 6)
              - 16682.429621007657 * Math.pow(z, 8) + 11119.891499687512 * logz2 * Math.pow(z, 8)
              - 169.9220450758855 * Math.pow(z, 10) + 109.2098455788912 * logz2 * Math.pow(z, 10)
              - 3.2818894752872394 * Math.pow(z, 12) + 1.0 * logz2 * Math.pow(z, 12));

      bI = bIC + 0.5 * Math.log(1.0 / z);

    } else {

      double s = 2.0 / z;
      double c = 1.0 / (Math.sqrt(z) * Math.exp(z));

      k0z = c * (1.25331414 - 0.07832358 * s + 0.02189568 * Math.pow(s, 2)
          - 0.01062446 * Math.pow(s, 3) + 0.00587872 * Math.pow(s, 4) - 0.00251540 * Math.pow(s, 5)
          + 0.00053208 * Math.pow(s, 6));

      k1z = c * (1.25331414 + 0.23498619 * s - 0.03655620 * Math.pow(s, 2)
          + 0.01504268 * Math.pow(s, 3) - 0.00780353 * Math.pow(s, 4) + 0.00325614 * Math.pow(s, 5)
          - 0.00068245 * Math.pow(s, 6));

      aI = k0z + (2.0 / z) * (k1z - (1.0 / z));

      bIC = k0z + (1.0 / z) * (k1z - (1.0 / z)) - 0.5 * Math.log(1.0 / z);

      bI = k0z + (1.0 / z) * (k1z - (1.0 / z));

    }

    double[] values = { aI, bI, bIC, k1z, k0z };

    return values;
  }

}
