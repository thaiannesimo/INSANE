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
package br.ufmg.dees.insane.analysisModel;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** 
 * A class representing a PolarPlane.
 * @author Jamile Fuina
 * @since 17/11/2005
 */
public abstract class PolarPlane extends MicromorphicPlane {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructs a Polar Plane Analysis Model to Cosserat continuum.
	 */
	public PolarPlane() {
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(3, (3 * (n.getSize())));
		matrixN.setZero();
		for (int i = 0; i < (n.getSize()); i++) {
			for (int j = 0; j < 3; j++) {
				matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
			}
		}
		return matrixN;
	}	

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(dl.getNumCol() * 3, dl.getNumCol() * 3);
		transf.setIdentity();
		return transf;
	} 

	/** {@inheritDoc} */
	@Override
	public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setIdentity();
		return r;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTranslationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix r = new IMatrix(3, 3);
		r.setZero();
		return r;
	}
	
	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("MRz");
		return spv;
	}	
	
	/** {@inheritDoc} */
	@Override
	public int getDOFindex(String s) {
		if (s.trim().equals("Dx")) {
			return 0;
		} else if (s.trim().equals("Dy")) {
			return 1;
		} else if (s.trim().equals("MRz")) {
			return 2;
		} else {
			return -1;
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public boolean containsDOFlabel(String s) {
		boolean b = false;
		if (s.trim().equals("Dx") 
				|| s.trim().equals("Dy")
				|| s.trim().equals("MRz")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 3 * n;
	}
	
	/** {@inheritDoc} */
	public IMatrix groupIMatrixMicropolar(IMatrix ctStress, IMatrix ctCouplestress) {
		IMatrix group = new IMatrix(9, 9);
		group.setZero();
		ctStress.copySubMatrix(0, 0, 5, 5, 0, 0, group);
		ctCouplestress.copySubMatrix(0, 0, 4, 4, 5, 5, group);
		return group;
	}
	
	/** {@inheritDoc} */
	public IVector groupVectorMicropolar(IVector stress, IVector couplestress) {
		IVector group = new IVector(9);
		group.setElement(0, stress.getElement(0));
		group.setElement(1, stress.getElement(1));
		group.setElement(2, stress.getElement(2));
		group.setElement(3, stress.getElement(3));
		group.setElement(4, stress.getElement(4));
		group.setElement(5, couplestress.getElement(0));
		group.setElement(6, couplestress.getElement(1));
		group.setElement(7, couplestress.getElement(2));
		group.setElement(8, couplestress.getElement(3));
		return group;
	}
	
}
