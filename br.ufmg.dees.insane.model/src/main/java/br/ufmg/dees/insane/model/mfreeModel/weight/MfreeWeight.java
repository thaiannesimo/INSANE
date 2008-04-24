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

/**
 * A class representing a weight function.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified April 2008
 *
 */

public abstract class MfreeWeight {

	/** 
	 * Returns the weight function value evaluated at x for node xI.
	 * @param x The Cartesian coordinate of point x.
	 * @param xI The Cartesian coordinate of point xI.
	 * @param ds Length of the support domain of point xI.
	 * @return The value of the weight function.
	 */	
	public abstract double getWeight(double x, double xI, double ds);

	/** 
	 * Returns the first derivative of the weight function value evaluated at x for node xI.
	 * @param x The Cartesian coordinate of point x.
	 * @param xI The Cartesian coordinate of point xI.
	 * @param ds Length of the support domain of point xI.
	 * @return The value of the derived weight function.
	 */	
	public abstract double getWeightFirstDerivative(double x, double xI, double ds);
}
