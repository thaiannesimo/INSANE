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
 * @author Jamile Fuina
 * @since 15/04/2008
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
		//EPSILONvol, EPSILONdev, EPSILONtan1, EPSILONtan2, EPSILONtan3
		String[] dlabels = {"\u03b5vol", "\u03b5dev1", "\u03b5dev2", "\u03b5dev3"};
		return dlabels;
	}

	/** {@inheritDoc} */ 
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAvol, SIGMAdev, SIGMAtan1, SIGMAtan2, SIGMAtan3
		String[] tlabels =  {"\u03c3vol", "\u03c3dev1", "\u03c3dev2", "\u03c3dev3"};
		return tlabels;
	}
	
	/** {@inheritDoc} */ 
	@Override
	public String getLabel() {
		return "MicroplanePointModelLeukart";
	}
	
	/** 
	 * Returns the deviatoric projection third order tensor.
	 * @param normal A vector representing the normal to microplane.
	 * @return The deviatoric projection third order tensor.
	 */
	public Tensor getDevInternalVariableOperator(IVector normal) {
		Tensor dev = new Tensor(3);
		Tensor n = new Tensor(1);
		n.setElement(0, 0, normal.getElement(0));
		n.setElement(1, 0, normal.getElement(1));
		n.setElement(2, 0, normal.getElement(2));
		Tensor iDev = dev.deviatoricIdentity();
		dev = dev.iDOTimno(n, iDev);		
		return dev;
	}
	
	/** 
	 * Returns the deviatoric projection transpose third order tensor.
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
	 * @return The volumetric projection tensor.
	 */
	public Tensor getVolInternalVariableOperator() {
		Tensor v = new Tensor(2);
		v.setElement(0, 0, 1.0 / 3.0); //s11
		v.setElement(1, 1, 1.0 / 3.0); //s22
		v.setElement(2, 2, 1.0 / 3.0); //s33
		return v;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getReducedTensor(Tensor tensor){
		return null;
	}
	
}
