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

package br.ufmg.dees.insane.ui.rich.mesh.mappingLoad;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.prep.mesh.load.MeshPointLoad;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * The class parser point load values.
 * @author Ferreira, Reginaldo & Roque Pitangueira
 * @since October 2007
 */
public class MeshParserElementPontualValue extends MeshParserElementValue {

	private ArrayList<MeshPointLoad> meshPointLoadList;

	/**
	 * The Constructor method for this class.
	 * @param elementLoadList The list of element loads.
	 */
	public MeshParserElementPontualValue(ArrayList<MeshPointLoad> elementLoadList) {
		this.meshPointLoadList = elementLoadList;
	}

	/**
	 * This method computes the global coordinates of each MeshPointLoad.
	 */
	public void computeGlobalValues() {
		for (int l = 0; l < meshPointLoadList.size(); l++) {
			MeshPointLoad mpl = meshPointLoadList.get(l);
			IPoint3d p = mpl.getCoord();
			p = transformToGlobal(p);
			mpl.setGlobalCoords(p);
		}
	}

	/** {@inheritDoc} */
	@Override
	public ArrayList<Double> getValues(Shape shape, IVector values) {
		return null;
	}
}
