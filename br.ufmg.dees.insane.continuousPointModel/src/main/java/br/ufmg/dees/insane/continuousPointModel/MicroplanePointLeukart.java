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
package br.ufmg.dees.insane.continuousPointModel;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing MicroplanePointModel.
 * 
 * @author Jamile Fuina, Anderson Renato Vobornik Wolenski
 * @since 15/04/2008
 * @version 18/11/2012, last modified November 2012
 */
public class MicroplanePointLeukart extends MicroplanePoint {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Microplane Point Analysis Model.
	 */
	public MicroplanePointLeukart() {
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 4;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		// EPSILONvol, EPSILONdev1, EPSILONdev2, EPSILONdev3
		String[] dlabels = { "Strain_Evol", "Strain_Edev1", "Strain_Edev2", "Strain_Edev3" };
		return dlabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		// SIGMAvol, SIGMAdev1, SIGMAdev2, SIGMAdev3
		String[] tlabels = { "Stress_Svol", "Stress_Sdev1", "Stress_Sdev2", "Stress_Sdev3" };
		// String[] tlabels = {"\u03c3vol", "\u03c3dev1", "\u03c3dev2", "\u03c3dev3"};
		return tlabels;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "MicroplanePointModelLeukart";
	}

	// /**
	// * Returns the deviatoric projection third order tensor.
	// *
	// * The Unit Testing was performed in this method. (OK!) Its method by Fuina! Its method is equal "getDevInternalVariableOperator". Deleting!
	// * @param normal A vector representing the normal of one microplane.
	// * @return The deviatoric projection third order tensor.
	// */
	// public Tensor getDevInternalVariableOperator(IVector normal) {
	// Tensor dev = new Tensor(3);
	// Tensor n = new Tensor(1);
	// n.setValue(1, normal.getElement(0));
	// n.setValue(2, normal.getElement(1));
	// n.setValue(3, normal.getElement(2));
	// Tensor iDev = dev.deviatoricIdentity();
	// dev = dev.iDOTimno(n, iDev);
	// return dev;
	// }

	/**
	 * Returns the deviatoric projection third order tensor.
	 * 
	 * The Unit Testing was performed in this method. (OK!)
	 * 
	 * @param normal A vector representing the normal of one microplane.
	 * @return The deviatoric projection third order tensor.
	 */
	public Tensor getDevInternalVariableOperator(IVector normal) {
		Tensor dev = new Tensor(3);
		Tensor n = new Tensor(1);
		n.setValue(1, normal.getElement(0));
		n.setValue(2, normal.getElement(1));
		n.setValue(3, normal.getElement(2));
		Tensor iDev = new Tensor(4);
		dev = n.iDOTijkl(iDev.deviatoricFourOrderTensor());
		return dev;
	}

	/**
	 * Returns the deviatoric projection transpose third order tensor.
	 * 
	 * Unit test not realized. Its method by Fuina!
	 * 
	 * @param normal A vector representing the normal to microplane.
	 * @return The deviatoric projection transpose third order tensor.
	 */
	public Tensor getDevTransposeInternalVariableOperator(IVector normal) {
		Tensor devt = new Tensor(3);
		Tensor n = new Tensor(1);
		n.setElement(0, 0, normal.getElement(0));
		n.setElement(1, 0, normal.getElement(1));
		n.setElement(2, 0, normal.getElement(2));
		Tensor iDev = devt.deviatoricIdentity();
		devt = devt.ijklDOTl(iDev, n);
		return devt;
	}

	/**
	 * Returns the volumetric projection tensor.
	 * 
	 * The Unit Testing was performed in this method. (OK!)
	 * 
	 * @return The volumetric projection tensor.
	 */
	public Tensor getVolInternalVariableOperator() {
		Tensor v = new Tensor(2);
		v.setZero();
		v.setValue(1, 1, 1.0 / 3.0);
		v.setValue(2, 2, 1.0 / 3.0);
		v.setValue(3, 3, 1.0 / 3.0);
		return v;
	}

	/**
	 * Returns the product between two volumetric projection tensors.
	 * 
	 * The Unit Testing was performed in this method. (OK!)
	 * 
	 * @return The fourth order volumetric tensor.
	 */
	public Tensor getVolFourthOrderInternalVariableOperator() {
		Tensor productVol = new Tensor(4);
		productVol.setZero();
		productVol.setValue(1, 1, 1, 1, 1.0 / 9.0);
		productVol.setValue(1, 1, 2, 2, 1.0 / 9.0);
		productVol.setValue(1, 1, 3, 3, 1.0 / 9.0);
		productVol.setValue(2, 2, 1, 1, 1.0 / 9.0);
		productVol.setValue(2, 2, 2, 2, 1.0 / 9.0);
		productVol.setValue(2, 2, 3, 3, 1.0 / 9.0);
		productVol.setValue(3, 3, 1, 1, 1.0 / 9.0);
		productVol.setValue(3, 3, 2, 2, 1.0 / 9.0);
		productVol.setValue(3, 3, 3, 3, 1.0 / 9.0);
		return productVol;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector e) {
		IMatrix strain = new IMatrix(3, 3);
		strain.setElement(0, 0, e.getElement(0));
		strain.setElement(0, 1, e.getElement(2) / 2.0);
		strain.setElement(1, 1, e.getElement(1));
		strain.setElement(1, 0, e.getElement(2) / 2.0);
		strain.setElement(2, 2, e.getElement(3));

//		IMatrix strain = new IMatrix(3, 3);
//		strain.setElement(0, 0, e.getElement(0));
//		strain.setElement(1, 1, e.getElement(1));
//		strain.setElement(0, 1, e.getElement(2) / 2.0);
//		strain.setElement(1, 0, e.getElement(2) / 2.0);
		return strain;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix reduceToMatrix(Tensor tensor) {
		IMatrix s = new IMatrix(3, 3);

		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(1, 1));
		s.setElement(0, 2, tensor.getElement(0, 1));

		s.setElement(1, 0, tensor.getElement(3, 3));
		s.setElement(1, 1, tensor.getElement(4, 4));
		s.setElement(1, 2, tensor.getElement(3, 4));

		s.setElement(2, 0, tensor.getElement(0, 3));
		s.setElement(2, 1, tensor.getElement(1, 4));
		s.setElement(2, 2, tensor.getElement(0, 4));

		return s;
	}
}