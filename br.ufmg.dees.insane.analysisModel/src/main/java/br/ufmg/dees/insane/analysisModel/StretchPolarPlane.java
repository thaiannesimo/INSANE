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
 * A class representing a StretchPlane.
 * @author Jamile Fuina
 * @since 09/06/2008
 */
public abstract class StretchPolarPlane extends MicromorphicPlane {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructs a Stretch Plane Analysis Model to continuum with microstretch.
	 */
	public StretchPolarPlane() {
		super();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
		IMatrix matrixN = new IMatrix(4, (4 * (n.getSize())));
		matrixN.setZero();
		for (int i = 0; i < (n.getSize()); i++) {
			for (int j = 0; j < 4; j++) {
				matrixN.setElement(j, (4 * i) + j, (n.getElement(i)));
			}
		}
		return matrixN;
	}	

	/** {@inheritDoc} */
	@Override
	public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
		IMatrix transf = new IMatrix(cN.getNumRow() * 4, cN.getNumRow() * 4);
		transf.setIdentity();
		return transf;
	} 
	
	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Dx");
		spv.addPointValue("Dy");
		spv.addPointValue("MRz");
		spv.addPointValue("MS");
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
		} else if (s.trim().equals("MS")) {
			return 3;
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
				|| s.trim().equals("MRz")
				|| s.trim().equals("MS")) {
			b = true;
		}
		return b;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 4 * n;
	}
	
	/** {@inheritDoc} */
	public IVector reducedStressXMicroexpansionOperator(IMatrix a) {
		IVector aux = new IVector(5);
		aux.setElement(0, a.getElement(0, 0));
		aux.setElement(3, a.getElement(1, 1));
		aux.setElement(4, a.getElement(2, 2));
		return aux;	
	}
	
	/** {@inheritDoc} */
	public IMatrix reducedMicroStressXGradMicroexpansionOperator(IMatrix a) {
		IMatrix m = new IMatrix(2, 2);
		m.setZero();
		m.setElement(0, 0, a.getElement(0, 0));
		m.setElement(1, 1, a.getElement(1, 1));
		return m;
	}
	
	/** {@inheritDoc} */
	public IVector groupVectorMicrostretch(IVector stress, IVector couplestress, double microstress, IVector microforce) {
		IVector group = new IVector(12);
		group.setElement(0, stress.getElement(0));
		group.setElement(1, stress.getElement(1));
		group.setElement(2, stress.getElement(2));
		group.setElement(3, stress.getElement(3));
		group.setElement(4, stress.getElement(4));
		group.setElement(5, microstress);
		group.setElement(6, microforce.getElement(0));
		group.setElement(7, microforce.getElement(1));
		group.setElement(8, couplestress.getElement(0));
		group.setElement(9, couplestress.getElement(1));
		group.setElement(10, couplestress.getElement(2));
		group.setElement(11, couplestress.getElement(3));
	
		return group;
	}
	
	/** {@inheritDoc} */
	public IMatrix groupIMatrixMicrostretch(IMatrix ctStress, IVector eSigmaPhiTanV, IMatrix ctCouplestress, double eMicrostressTan, IVector eMicrostressGammaTanV, IMatrix eLambdaTanM2) {
		IMatrix group = new IMatrix(12, 12);
		group.setZero();
		ctStress.copySubMatrix(0, 0, 5, 5, 0, 0, group);
		for (int i = 0; i < eSigmaPhiTanV.getSize(); i++) {
			group.setElement(i, 5, eSigmaPhiTanV.getElement(i));
		}
		for (int i = 0; i < eMicrostressGammaTanV.getSize(); i++) {
			group.setElement(5, i, eMicrostressGammaTanV.getElement(i));
		}
		group.setElement(5, 5, eMicrostressTan);
		eLambdaTanM2.copySubMatrix(0, 0, 2, 2, 6, 6, group);
		ctCouplestress.copySubMatrix(0, 0, 4, 4, 8, 8, group);
		return group;
	}
	
	/** {@inheritDoc} */
	public IVector getMicroforceOrGradMicroexpansionVector(IVector a) {
		IVector aux = new IVector(2);
		aux.setElement(0, a.getElement(19));
		aux.setElement(1, a.getElement(20));
		return aux;		
	}
	
}
