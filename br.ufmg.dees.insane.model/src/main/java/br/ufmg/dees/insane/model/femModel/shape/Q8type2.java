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
package br.ufmg.dees.insane.model.femModel.shape;

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * A class representing a shape function for quadrilateral element Q8.
 * @author Marcelo Lucas, Samuel Penna, Roque Pitangueira
 * @since May 2004,  last modified September 2007
 */
public class Q8type2 extends NCSQuadrilateral implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private Q8 q8 = new Q8();

	/** {@inheritDoc} */
	@Override
	public IVector getShapeFunction(double[] g, IMatrix cN) {
		
		
		IVector temp = q8.getShapeFunction(g, cN);
		
		IVector s = new IVector(8);

		s.setElement(0, temp.getElement(0));
		s.setElement(1, temp.getElement(2));
		s.setElement(2, temp.getElement(4));
		s.setElement(3, temp.getElement(6));
		s.setElement(4, temp.getElement(1));
		s.setElement(5, temp.getElement(3));
		s.setElement(6, temp.getElement(5));
		s.setElement(7, temp.getElement(7));

		return (s);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDerivedShapeFunction(double[] g, IMatrix cN) {
		
		IMatrix temp = q8.getDerivedShapeFunction(g, cN);

		IMatrix dl = new IMatrix(2, 8);

		dl.setElement(0, 0, temp.getElement(0, 0));
		dl.setElement(0, 1, temp.getElement(0, 2));
		dl.setElement(0, 2, temp.getElement(0, 4));
		dl.setElement(0, 3, temp.getElement(0, 6));
		dl.setElement(0, 4, temp.getElement(0, 1));
		dl.setElement(0, 5, temp.getElement(0, 3));
		dl.setElement(0, 6, temp.getElement(0, 5));
		dl.setElement(0, 7, temp.getElement(0, 7));
		
		dl.setElement(1, 0, temp.getElement(1, 0));
		dl.setElement(1, 1, temp.getElement(1, 2));
		dl.setElement(1, 2, temp.getElement(1, 4));
		dl.setElement(1, 3, temp.getElement(1, 6));
		dl.setElement(1, 4, temp.getElement(1, 1));
		dl.setElement(1, 5, temp.getElement(1, 3));
		dl.setElement(1, 6, temp.getElement(1, 5));
		dl.setElement(1, 7, temp.getElement(1, 7));

		return (dl);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNaturalNodalCoords() {
		
		IMatrix temp = q8.getNaturalNodalCoords();
		
		IMatrix natCoords = new IMatrix(2, 8);

		natCoords.setElement(0, 0, temp.getElement(0, 0));
		natCoords.setElement(0, 1, temp.getElement(0, 2));
		natCoords.setElement(0, 2, temp.getElement(0, 4));
		natCoords.setElement(0, 3, temp.getElement(0, 6));
		natCoords.setElement(0, 4, temp.getElement(0, 1));
		natCoords.setElement(0, 5, temp.getElement(0, 3));
		natCoords.setElement(0, 6, temp.getElement(0, 5));
		natCoords.setElement(0, 7, temp.getElement(0, 7));

		natCoords.setElement(1, 0, temp.getElement(1, 0));
		natCoords.setElement(1, 1, temp.getElement(1, 2));
		natCoords.setElement(1, 2, temp.getElement(1, 4));
		natCoords.setElement(1, 3, temp.getElement(1, 6));
		natCoords.setElement(1, 4, temp.getElement(1, 1));
		natCoords.setElement(1, 5, temp.getElement(1, 3));
		natCoords.setElement(1, 6, temp.getElement(1, 5));
		natCoords.setElement(1, 7, temp.getElement(1, 7));

		return natCoords;
	}

	/** {@inheritDoc} */
	@Override
	public String getType() {
		return "Q8type2";
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getLineShape() {
		return new L3type2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getAreaShape() {
		return new Q8type2();
	}

	/** {@inheritDoc} */
	@Override
	public NaturalCoordsShape getVolumeShape() {
		return new Q8type2();
	}

	/** {@inheritDoc} */
	@Override
	public int getIntegrationOrder() {
		return 3;
	}

	/** {@inheritDoc} */
	@Override
	public int[] getDerivedIntegrationOrder() {
		int[] a = {3, 3};
		return a;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfNodes() {
		return 8;
	}
	
}
