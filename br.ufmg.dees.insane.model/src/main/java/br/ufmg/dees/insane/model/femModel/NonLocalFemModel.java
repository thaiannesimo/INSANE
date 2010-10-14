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
package br.ufmg.dees.insane.model.femModel;

import java.io.Serializable;
import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.modelDataMananger.NonLocalDomain;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a NonLocal FEM model.
 *
 * @author Samuel Silva Penna
 * @since October 2010, (13/10/2010)
 * @see FemModel
 **/

public class NonLocalFemModel extends FemModel implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private double dimL = 20.0;
	
	public void init() {
		//initializing the model
		super.init();
		//setting the cartesians coords used in nonlocal model.
		ListIterator<Element> j = this.getElementsList().listIterator();
		while (j.hasNext()) {
			Element elem = j.next();
//			elem.setGlobalAnalysisModel(this.getGlobalAnalysisModel());
//			elem.init();
			ListIterator<Degeneration> dgs = elem.getDegenerations().listIterator();
			while (dgs.hasNext()) {
				Degeneration dgn = dgs.next();
				double[] coords = dgn.getRepresentation().getNaturalcoords().toDouble();
				IVector v =  elem.getCartesianPointCoords(coords);
				IPoint3d cartesianCoords = new IPoint3d(v.toDoubleArray());
				dgn.getRepresentation().setCartesianCoords(cartesianCoords);
			}
		}
		//initializing the nonlocal domain
		NonLocalDomain domain = new NonLocalDomain(this);
		domain.setDimL(dimL);
		domain.init();
	}

	/**
	 * @return the dimL
	 */
	public double getDimL() {
		return dimL;
	}

	/**
	 * @param dimL the dimL to set
	 */
	public void setDimL(double dimL) {
		this.dimL = dimL;
	}

}
