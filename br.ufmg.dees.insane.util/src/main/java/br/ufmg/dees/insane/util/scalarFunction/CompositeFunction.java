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
package br.ufmg.dees.insane.util.scalarFunction;

import java.util.ListIterator;
import java.util.ArrayList;
import java.lang.Math;

/**
 * A class representing a composite scalar function for dynamic loads.<br>
 *
 * @author Leibnitz Germanio, Roque Pitangueira
 * @since April 2005
 */

public class CompositeFunction extends ScalarFunction implements java.io.Serializable {

	private static final long serialVersionUID = 1L;

	/** The functions of this composite function */
	protected ArrayList<ScalarFunction> functions = new ArrayList<ScalarFunction>();

	/** Gets the functions list of this composite function. */
	public ArrayList<ScalarFunction> getFunctionList() {
		return functions;
	}

	/**
	 * Sets the functions list of this composite function.
	 * @param aux the new function list.
	 */
	public void setFunctionList(ArrayList<ScalarFunction> aux) {
		functions = aux;
	}

	/** Adds a function to the function list. */
	public void addFunction(ScalarFunction aux)	{
		functions.add(aux);
	}

	/** Calculates the function at the given point. */
	public double getValue(double aux1) {
		ListIterator<ScalarFunction> aux2 = functions.listIterator();
		ScalarFunction aux3;
		double aux4 = 0;

		if(period>0)
			aux1=Math.IEEEremainder(aux1, period);

		while(aux2.hasNext()) {
			aux3 = aux2.next();
			aux4 = aux4 + aux3.getValue(aux1);
		}

		return aux4;
	} 

}