/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2005
 * Universidade Federal de Minas Gerais
 * Escola de Engenharia
 * Departamento de Engenharia de Estruturas
 * 
 * Author's email :    insane@dees.ufmg.br
 * Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.femModel.load;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;

/**
 * A class to obtain the equivalente nodal values associated with a dual value prescribed in point of an element
 * @author Samuel Penna, Roque Pitangueira
 * @since October 2007, last modified October 2007
 *
 */
public class PointEquivalentNodalValue extends EquivalentNodalValue{
	private PointLoad load;

	/**
	 * The Constructor
	 * @param element The element that contains the prescribed dual value
	 * @param load The dual value prescribed in a point of the element
	 */
	public PointEquivalentNodalValue(Element element, PointLoad load) {
		super(element, null);
		this.load = load;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.model.femModel.load.EquivalentNodalValue#getEquivalentNodalValues()
	 */
	public IVector getEquivalentNodalValues() {
		double [] rst = this.element.getNaturalCoords(load.getCoord()).getCoords();//natural coordinates in the parent element system
		IMatrix N = this.getStateVariableFunctionMatrix(rst);
		IVector P = getLoad();
		N.transpose();
		return N.mul(P);
	}

	//Putting the double values into a vector
	private IVector getLoad(){
		DoublePointValues loadArray = this.load.getLoads();
		IVector P = new IVector(loadArray.getSize());
		for (int j = 0; j < loadArray.getSize(); j++) {
			P.setElement(j, loadArray.getDoublePointValue(j));
		}
		return P;
	}
}