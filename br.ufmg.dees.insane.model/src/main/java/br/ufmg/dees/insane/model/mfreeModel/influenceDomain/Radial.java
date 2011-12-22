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

package br.ufmg.dees.insane.model.mfreeModel.influenceDomain;

import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.weightFunction.WeightFunction;


/**
 * A class representing an Influence Domain geometry.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since September 2009, last modified October 2009
 *
 */

public abstract class Radial extends Geometry implements InfluenceDomain {
	
	private static final double ZERO = 1.0e-16;

	/**
	 * The radial-type label.
	 */
	private String label;
	
	/**
	 * The radial influence domain's sides length.
	 */	
	private double radius;
	
	/**
	 * Gets the influence domain radius.
	 * @return the radius of this influence domain.
	 */
	public double getRadius() {
		return radius;
	}
	
	/**
	 * Sets the radius of this influence domain.
	 * @param r The radius of this influence domain.
	 */
	public void setRadius(double r) {
		this.radius = r;
	}

	/** {@inheritDoc} */
	public void setLabel(String label) {
		this.label = label;
	}
	
	/** {@inheritDoc} */
	public String getLabel() {
		return this.label;
	}
	
	/** {@inheritDoc} */
	public double getPointWeight(IPoint3d x, MfreeNode center) {
		double radius = getRadius();
		double[] b = x.getCoords();
		double[] c = center.getCoords();
		double r = 0.0;

		for (int i = 0; i < getDomain(); i++) {
			r += (b[i] - c[i]) * (b[i] - c[i]);
		}
		
		return center.getInfluenceDomain().getWeightFunction().getValue(Math.sqrt(r) / radius);
	}
	
	/** {@inheritDoc} */
	public IVector getPointWeightFirstDerivative(IPoint3d x, MfreeNode center) {
		double[] b = x.getCoords();
		double[] c = center.getCoords();
		int n = getDomain();
		double d;
		double ad;
		double jac;
		double r = 0.0;
		WeightFunction wf = center.getInfluenceDomain().getWeightFunction();
		IVector tw = new IVector(n);
		IVector dw = new IVector(n);
		
		for (int i = 0; i < n; i++) {
			r = Math.abs(b[i] - c[i]) / getRadius();
			//w.setElement(i, wf.getValue(r));
			tw.setElement(i, 1.0);
		}
		
		for (int i = 0; i < n; i++) {
			for (int j = 0; j < n; j++) {
				if (i != j) {
					//tw.setElement(i, tw.getElement(i) * w.getElement(j));
				}
			}
		}
		
		for (int i = 0; i < n; i++) {
			d = b[i] - c[i];
			ad = Math.abs(d);
			if (ad <= ZERO) {
				jac = 0.0;
			} else {
				jac = (d / ad) / getRadius();
			}
			r = ad / getRadius();
			dw.setElement(i, tw.getElement(i) * wf.getFirstDerivativeValue(r) * jac);
		}
		return (dw);
	}
	
	/** {@inheritDoc} */
	public IPoint3d getPointShift(IPoint3d x, MfreeNode center) {
		double[] b = x.getCoords();
		double[] c = center.getCoords();
		double[] s = {0, 0, 0};
		for (int i = 0; i < getDomain(); i++) {
//			s.setElement(i, (b[i] - c[i]) / getSide(i));
			s[i] = (b[i] - c[i]) / getRadius();
		}
		return new IPoint3d(s);
	}
	
	/** {@inheritDoc} */
	public double getRho() {
		return getRadius();
	}

}
