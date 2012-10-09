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

package br.ufmg.dees.insane.fundamentalSolution;

/**
 * A class containing the Bessel Function.
 * @author Adimar Fernandes Maia
 * @since May 2012
 */
public class BesselEquation {

	/** 
	 * Returns the AZ and BZ Bessel Equation values.
	 * @param z - Bessel Function Parameter
	 * @return A double array containing the AZ and BZ Bessel Funcitons values.
	 */
	public static double[] getBesselValues(double z) {

		double k0z = 0;
		double k1z = 0;

		if (z <= 1.0) {

			double t = z / 3.75;
			double i0z = 1.0 + 3.5156229 * Math.pow(t, 2) + 3.0899424 * Math.pow(t, 4) + 1.2067492 * Math.pow(t, 6) + 0.2659732 * Math.pow(t, 8) 
					+ 0.0360768 * Math.pow(t, 10) + 0.0045813 * Math.pow(t, 12);
			double i1z = z * (0.5 + 0.87890594 * Math.pow(t, 2) + 0.51498869 * Math.pow(t, 4) + 0.15084934 * Math.pow(t, 6) + 0.02658733 * Math.pow(t, 8) 
					+ 0.00301532 * Math.pow(t, 10) + 0.00032411 * Math.pow(t, 12));

			double s = z / 2.0;
			k0z = -Math.log(s) * i0z - 0.57721566 + 0.4227842 * Math.pow(s, 2) + 0.23069756 * Math.pow(s, 4) + 0.03488590 * Math.pow(s, 6) 
					+ 0.00262698 * Math.pow(s, 8) + 0.00010750 * Math.pow(s, 10) + 0.0000074 * Math.pow(s, 12);
			k1z = (1.0 / z) * (z * Math.log(s) * i1z + 1.0 + 0.15443144 * Math.pow(s, 2) - 0.67278579 * Math.pow(s, 4) - 0.18156897 * Math.pow(s, 6) 
					- 0.01919402 * Math.pow(s, 8) - 0.00110404 * Math.pow(s, 10) - 0.00004686 * Math.pow(s, 12)); 

		} else if (z > 1.0 && z <= 172.0) {

			double s = 1.0 / z;
			k0z = 1.0 / (Math.sqrt(z) * Math.exp(z)) * (1.2533141373 - 0.1566641816 * s + 0.0881112782 * Math.pow(s, 2) - 0.0913909546 * Math.pow(s, 3) 
					+ 0.1344596228 * Math.pow(s, 4) - 0.2299850328 * Math.pow(s, 5) + 0.3792409730 * Math.pow(s, 6) - 0.5247277331 * Math.pow(s, 7) 
					+ 0.5575368367 * Math.pow(s, 8) - 0.4262632912 * Math.pow(s, 9) + 0.2184518096 * Math.pow(s, 10) - 0.0668097672 * Math.pow(s, 11) 
					+ 0.0091893830 * Math.pow(s, 12));
			k1z = 1.0 / (Math.sqrt(z) * Math.exp(z)) * (1.2533141373 + 0.4699927013 * s - 0.1468582957 * Math.pow(s, 2) + 0.1280426636 * Math.pow(s, 3) 
					- 0.1736431637 * Math.pow(s, 4) + 0.2847618149 * Math.pow(s, 5) - 0.4594342117 * Math.pow(s, 6) + 0.6283380681 * Math.pow(s, 7) 
					- 0.6632295430 * Math.pow(s, 8) + 0.5050238576 * Math.pow(s, 9) - 0.2581303765 * Math.pow(s, 10) + 0.0788000118 * Math.pow(s, 11) 
					- 0.0108241775 * Math.pow(s, 12));
		}

		double[] values = { k0z + (2.0 / z) * (k1z - (1.0 / z)), k0z + (1.0 / z) * (k1z - (1.0 / z)) , k1z};

		return values;
	}
}
