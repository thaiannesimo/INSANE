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
 * @author Jamile Fuina, Anderson Renato Vobornik Wolenski
 * @since 15/04/2008
 * @version 20/10/2012, last modified October 2012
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
		//EPSILONvol, EPSILONdev1, EPSILONdev2, EPSILONdev3
		String[] dlabels = {"Strain_Evol", "Strain_Edev1", "Strain_Edev2", "Strain_Edev3"};
		return dlabels;
	}

	/** {@inheritDoc} */ 
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAvol, SIGMAdev1, SIGMAdev2, SIGMAdev3
		String[] tlabels =  {"Stress_Svol", "Stress_Sdev1", "Stress_Sdev2", "Stress_Sdev3"};
		// String[] tlabels =  {"\u03c3vol", "\u03c3dev1", "\u03c3dev2", "\u03c3dev3"};
		return tlabels;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public String getLabel() {
		return "MicroplanePointModelLeukart";
	}
	
//	/**
//	 * Returns the deviatoric projection third order tensor.
//	 * 
//	 * The Unit Testing was performed in this method. (OK!!!!) Its method by Fuina! Its method is equal "getDevInternalVariableOperator". Excluir!
//	 * @param normal A vector representing the normal of one microplane.
//	 * @return The deviatoric projection third order tensor.
//	 */
//	public Tensor getDevInternalVariableOperator(IVector normal) {
//		Tensor dev = new Tensor(3);
//		Tensor n = new Tensor(1);
//		n.setValue(1, normal.getElement(0));
//		n.setValue(2, normal.getElement(1));
//		n.setValue(3, normal.getElement(2));
//		Tensor iDev = dev.deviatoricIdentity();
//		dev = dev.iDOTimno(n, iDev);
//		return dev;
//	}
	
	/**
	 * Returns the deviatoric projection third order tensor.
	 * 
	 * The Unit Testing was performed in this method. (OK!!!!)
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
	
//	/** 
//	 * Returns product between two deviatoric projection tensors.
//	 * 
//	 * The Unit Testing was performed in this method. (Failure!!!!) See!!!
//	 * @param normal A vector representing the normal to microplane.
//	 * @return The fourth order deviatoric tensor.
//	 */
//	public Tensor getDeviatoricFourthOrderOperator(IVector normal) {
//		Tensor n = new Tensor(1);
//		n.setValue(1, normal.getElement(0));
//		n.setValue(2, normal.getElement(1));
//		n.setValue(3, normal.getElement(2));
////		Tensor iDev = new Tensor(4);
//		Tensor devT = new Tensor(3);
//		Tensor iDev = devT.deviatoricFourOrderTensor();
//		devT = n.iDOTijkl(iDev);
//		Tensor dev = new Tensor(3);
//		iDev = dev.deviatoricFourOrderTensor();
//		dev = iDev.ijklDOTl(n);
//		Tensor productDev = new Tensor(4);
//		productDev = devT.pijDOTpkl(dev);
//		return productDev;
//	}
	
	/** 
	 * Returns the deviatoric projection transpose third order tensor.
	 * 
	 * Unit test not realized. Its method by Fuina!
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
	 * The Unit Testing was performed in this method. (OK!!!!)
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
	 * The Unit Testing was performed in this method. (OK!!!!)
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
	
	/** {@inheritDoc} */ // Como chegar nesta reducao?????????
	@Override
	public IMatrix reduceToMatrix(Tensor tensor) {
		IMatrix s = new IMatrix(4, 4);
		s.setElement(0, 0, tensor.getElement(0, 0));
		s.setElement(0, 1, tensor.getElement(0, 1));
		s.setElement(1, 0, tensor.getElement(1, 0));
		s.setElement(1, 1, tensor.getElement(1, 1));		
		s.setElement(0, 3, tensor.getElement(0, 2));
		s.setElement(3, 0, tensor.getElement(2, 0));
		s.setElement(3, 3, tensor.getElement(2, 2));
		s.setElement(1, 3, tensor.getElement(1, 2));
		s.setElement(3, 1, tensor.getElement(2, 1));
		s.setElement(2, 2, tensor.getElement(3, 3));
		
		s.setElement(0, 2, tensor.getElement(0, 3));
		s.setElement(1, 2, tensor.getElement(1, 3));
		s.setElement(3, 2, tensor.getElement(2, 3));
		s.setElement(2, 0, tensor.getElement(3, 0));
		s.setElement(2, 1, tensor.getElement(3, 1));
		s.setElement(2, 3, tensor.getElement(3, 2));
		return s;
//		IMatrix r = new IMatrix(4, 4);
//		r.setElement(0, 0, tensor.getValue(1, 1));
//		r.setElement(0, 1, tensor.getValue(1, 2));
//		r.setElement(1, 0, tensor.getValue(2, 1));
//		r.setElement(1, 1, tensor.getValue(2, 2));		
//		r.setElement(0, 3, tensor.getValue(1, 3));
//		r.setElement(3, 0, tensor.getValue(3, 1));
//		r.setElement(3, 3, tensor.getValue(3, 3));
//		r.setElement(1, 3, tensor.getValue(2, 3));
//		r.setElement(3, 1, tensor.getValue(3, 2));
//		r.setElement(2, 2, tensor.getValue(4, 4));
//		return r;
	}
	
	/** {@inheritDoc} */
	@Override
	public IVector getActiveDualInternalVariablesVector(Tensor stressTensor) { // Correspondente a "IVector getDualInternalVariablesVector" em PlaneStressMicroplane
		IVector stressVector = new IVector(6);
		stressVector.setElement(0, stressTensor.getValue(1, 1));
		stressVector.setElement(1, stressTensor.getValue(2, 2));
		stressVector.setElement(2, stressTensor.getValue(3, 3));
		stressVector.setElement(3, stressTensor.getValue(1, 2) + stressTensor.getValue(2, 1));
		// setElement(3, stressTensor.getValue(1, 2)); Com esta alteração os deslocamentos ao longo dos Nós 2 e 4 foram constantes
		return stressVector;	
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector eMac) { // Correspondente a "IMatrix getInternalVariablesTensor" em PlaneStressMicroplane
		IMatrix strain = new IMatrix(3, 3);
		strain.setElement(0, 0, eMac.getElement(0));
		strain.setElement(0, 1, eMac.getElement(2) / 2.0);
		strain.setElement(1, 1, eMac.getElement(1));
		strain.setElement(1, 0, eMac.getElement(2) / 2.0);
		strain.setElement(2, 2, eMac.getElement(3));
		return strain;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public IVector reducedVector(IVector a) { // Correspondente a "IVector reducedVector" em PlaneStressMicroplane
		IVector vector = new IVector(4);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
		vector.setElement(3, a.getElement(2));
		return vector;
	}
}