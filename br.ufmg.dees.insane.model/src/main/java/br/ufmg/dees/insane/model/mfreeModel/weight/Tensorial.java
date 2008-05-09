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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;

/**
 * A class representing a tensorial weight.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2008
 *
 */

public class Tensorial extends MfreeWeight {

	private static final double ZERO = 1.0e-16;
	
	/** {@inheritDoc} */
	@Override
	public double getPointWeight(IPoint3d x, IPoint3d xI) {
		int n = getSupportDomain().getSize();
		double r;
		double w = 1.0;
		WeightFunction wf = this.getWeightFunction();
		IVector sd = new IVector(n);
		double[] xCoord  = new double[n];
		double[] xICoord = new double[n];

		sd = getSupportDomain();
		xCoord = x.getCoords();
		xICoord = xI.getCoords();

		for (int i = 0; i < n; i++) {
			r = Math.abs(xCoord[i] - xICoord[i]) / sd.getElement(i);
			w *= wf.getValue(r); 
		}
		return (w);
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getPointWeightFirstDerivative(IPoint3d x, IPoint3d xI) {
		int n = getSupportDomain().getSize();
		double d;
		double ad;
		double jac;
		double r;
		WeightFunction wf = this.getWeightFunction();
		IVector w = new IVector(n);
		IVector tw = new IVector(n);
		IVector dw = new IVector(n);
		IVector sd = new IVector(n);
		double[] xCoord  = new double[n];
		double[] xICoord = new double[n];

		sd = getSupportDomain();
		xCoord = x.getCoords();
		xICoord = xI.getCoords();
				
		for (int i = 0; i < n; i++) {
			r = Math.abs(xCoord[i] - xICoord[i]) / sd.getElement(i);
			w.setElement(i, wf.getValue(r));
			tw.setElement(i, 1.0);
		}
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < n; j++) {
				if (i != j) {
					tw.setElement(i, tw.getElement(i) * w.getElement(j));
				}
			}
		}
		
		for (int i = 0; i < n; i++) {
			d = xCoord[i] - xICoord[i];
			ad = Math.abs(d);
			if (ad <= ZERO) {
				jac = 0.0;
			} else {
				jac = (d / ad) / sd.getElement(i);
			}
			r = ad / sd.getElement(i);
			dw.setElement(i, tw.getElement(i) * wf.getFirstDerivativeValue(r) * jac);
		}
		return (dw);
	}

}
