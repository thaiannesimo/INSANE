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

package br.ufmg.dees.insane.model.mfreeModel.weight;

import java.io.Serializable;

/**
 * A class representing a cubic spline weight function.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified April 2008
 *
 */

public class CubicSpline extends MfreeWeight implements  Serializable {

	private static final long serialVersionUID = 1L;
	private static final double ZERO = 1.0e-20;
	
	/** {@inheritDoc} */
	@Override
	public double getWeight(double x, double xI, double ds) {

		double r = Math.abs(x-xI) / ds;
		double w;

		if (r  > 0.5) {
			w = (4.0 / 3.0) - 4.0 * r + 4.0 * r * r - (4.0 / 3.0) * r * r * r;
		}
		else {
			w =(2.0 / 3.0) - 4.0 * r * r + 4.0 * r * r * r;
		}

		return w;
	}

	/** {@inheritDoc} */
	@Override
	public double getWeightFirstDerivative(double x, double xI, double ds) {
		double d = x - xI;
		double ad = Math.abs(d);
		double r =  ad / ds;
		double drdx;
		double dwdx;
		
        if (ad  <= ZERO ) {
          drdx = 0.0;
        }
        else {
          drdx = (d / ad) / ds;
        }

		if (r  > 0.5) {
			dwdx = (-4.0 + 8.0 * r - 4.0 * r * r) * drdx;
		}
		else {
			dwdx = (-8.0 * r + 12.0 * r * r) * drdx;
		}

		return dwdx;
	}
}
