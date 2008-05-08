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
 * A class representing a weight function.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified May 2008
 *
 */

public abstract class MfreeWeight {

	/** The weight function.
	 * 
	 */	
	private WeightFunction wf;

	/**
	 * @param weightFunction the weightFunction to set
	 */
	public void setWeightFunction(WeightFunction weightFunction) {
		this.wf = weightFunction;
	}	

	/**
	 * @return The weight function.
	 */
	public WeightFunction getWeightFunction() {
		return this.wf;
	}	
	
//	/**
//	 * Calculates the weight function value at the given point r.
//	 * @param r r=abs(x-xI)/ds
//	 * @return the weight function value.
//	 */
//	public double getWeightValue(double r) {
//		return this.wf.getValue(r);
//	}
//
//	/** 
//	 * Calculates the first derivative at the given point r.
//	 * @param r r=abs(x-xI)/ds
//	 * @return the value of dwdr(r) 
//	 */	
//	public double getWeightFirstDerivativeValue(double r) {
//		return wf.getFirstDerivativeValue(r);
//	}
	
	/** The support domain at which the weight function is evaluated.
	 */
	private IVector supportDomain;
	
	/**
	 * @return The support domain.
	 */
	public IVector getSupportDomain() {
		return supportDomain;
	}
	
	/**
	 * Sets the support domain.
	 * @param sd The support domain. 
	 */
	public void setSupportDomain(IVector sd) {
		//this.supportDomain.setSupportDomain(sd);
		supportDomain = sd;
	}

	
	/** The weight function value for node xI.
	 * @param x Cartesian coordinates of point x.
	 * @param xI Cartesian coordinates of point xI. 
	 * @return The weight function value.
	 */
	public abstract double getPointWeight(IPoint3d x, IPoint3d xI);
	
	/** 
	 * Returns the first derivative of the weight function value evaluated at x for node xI.
	 * @param x The Cartesian coordinate of point x.
	 * @param xI The Cartesian coordinate of point xI.
	 * @return The value of the derived weight function.
	 */	
	public abstract IVector getPointWeightFirstDerivative(IPoint3d x, IPoint3d xI);


}
