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

import java.io.Serializable;

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/** 
 * A class representing MicroplanePointModel.
 * @author Jamile Fuina
 * @since 26/09/2007, last modified October 2007
 */
public class MicroplanePointModel implements ContinuousPointModel, Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Microplane Point Analysis Model.
	 */
	public MicroplanePointModel() {
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getInternalVariableOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		return null;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getDualInternalVariableOperator(IMatrix e) {
		IMatrix d = new IMatrix(5, 5);
		d.setZero();
		d.setElement(0, 0, (1.0 - e.getElement(0, 0)) * e.getElement(0, 1));
		d.setElement(1, 1, (1.0 - e.getElement(1, 0)) * e.getElement(1, 1));
		d.setElement(2, 2, (1.0 - e.getElement(2, 0)) * e.getElement(2, 1));
		d.setElement(3, 3, (1.0 - e.getElement(2, 0)) * e.getElement(2, 1));
		d.setElement(4, 4, (1.0 - e.getElement(2, 0)) * e.getElement(2, 1));
		return d;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix modifyInternalVariableOperator(IMatrix e, IMatrix m) {
		return e;
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfInternalVariables() {
		return 5;
	}

	/** {@inheritDoc} */ 
	@Override
	public int getNumberOfDualInternalVariables() {
		return 5;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		return this.toTensor(a); 
	}

	/** {@inheritDoc} */ 
	@Override
	public String[] getInternalVariablesLabels() {
		//EPSILONvol, EPSILONdev, EPSILONtan1, EPSILONtan2, EPSILONtan3
		String[] dlabels = {"\u03b5vol", "\u03b5dev", "\u03b5tan1", "\u03b5tan2", "\u03b5tan3"};
		return dlabels;
	}

	/** {@inheritDoc} */ 
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAvol, SIGMAdev, SIGMAtan1, SIGMAtan2, SIGMAtan3
		String[] tlabels =  {"\u03c3vol", "\u03c3dev", "\u03c3tan1", "\u03c3tan2", "\u03c3tan3"};
		return tlabels;
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector expandVector(IVector a) {
		return a;
	}

	/** {@inheritDoc} */ 
	@Override
	public IMatrix toTensor(IVector a) {
		IMatrix tensor = new IMatrix(3, 3);
		tensor.setZero();
		tensor.setElement(0, 0, a.getElement(0));
		tensor.setElement(1, 0, a.getElement(1));
		tensor.setElement(2, 0, a.getElement(2));
		tensor.setElement(2, 1, a.getElement(3));
		tensor.setElement(2, 2, a.getElement(4));
		return tensor;
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector reducedVector(IVector a) {
		return a;
	}

	/** {@inheritDoc} */ 
	@Override
	public IVector toVector(IMatrix a) {
		IVector vector = new IVector(3);
		vector.zero();
		vector.setElement(0, a.getElement(0, 0));
		vector.setElement(1, a.getElement(1, 0));
		vector.setElement(2, a.getElement(2, 0));
		vector.setElement(3, a.getElement(2, 1));
		vector.setElement(4, a.getElement(2, 2));
		return vector;
	}

	/** {@inheritDoc} */ 
	@Override
	public String getLabel() {
		return "MicroplanePointModel";
	}

	/** 
	 * Returns the volumetric projection vector.
	 * @return The volumetric projection vector.
	 */
	public IVector getVolInternalVariableOperator() {
		IVector v = new IVector(6);
		v.setElement(0, 1.0 / 3.0); //s11
		v.setElement(1, 1.0 / 3.0); //s22
		v.setElement(2, 1.0 / 3.0); //s33
		return v;
	}
	
	/** 
	 * Returns the deviatoric projection vector.
	 * @param normal A vector representing the normal to microplane.
	 * @return The deviatoric projection vector.
	 */
	public IVector getDevInternalVariableOperator(IVector normal) {
		IVector d = new IVector(6);
		d.setElement(0, normal.getElement(0) * normal.getElement(0) - 1.0 / 3.0); //s11
		d.setElement(1, normal.getElement(1) * normal.getElement(1) - 1.0 / 3.0); //s22
		d.setElement(2, normal.getElement(2) * normal.getElement(2) - 1.0 / 3.0); //s33
		d.setElement(3, normal.getElement(0) * normal.getElement(1)); //s12
		d.setElement(4, normal.getElement(0) * normal.getElement(2)); //s13
		d.setElement(5, normal.getElement(1) * normal.getElement(2)); //s23
		return d;
	}
	
	/** 
	 * Returns the tangential strain vector this microplane.
	 * @param def A vector representing the material point internal variable.
	 * @param normal A vector representing the normal to microplane.
	 * @return The tangential strain vector this microplane.
	 */
	public IVector getTanInternalVariable(IMatrix def, IVector normal) {
		IVector tanDef = new IVector(3);
		double dn  = def.getElement(0, 0) * normal.getElement(0) * normal.getElement(0)  +   def.getElement(0, 1) * normal.getElement(0) * normal.getElement(1) + def.getElement(0, 2) * normal.getElement(0) * normal.getElement(2)
		+ def.getElement(1, 0) * normal.getElement(1) * normal.getElement(0) + def.getElement(1, 1) * normal.getElement(1) * normal.getElement(1)  +   def.getElement(1, 2) * normal.getElement(1) * normal.getElement(2)
		+ def.getElement(2, 0) * normal.getElement(2) * normal.getElement(0) + def.getElement(2, 1) * normal.getElement(2) * normal.getElement(1) + def.getElement(2, 2) * normal.getElement(2) * normal.getElement(2);
		tanDef.setElement(0, (def.getElement(0, 0) * normal.getElement(0) + def.getElement(0, 1) * normal.getElement(1) + def.getElement(0, 2) * normal.getElement(2) - dn * normal.getElement(0))); 
		tanDef.setElement(1, (def.getElement(1, 0) * normal.getElement(0) + def.getElement(1, 1) * normal.getElement(1) + def.getElement(1, 2) * normal.getElement(2) - dn * normal.getElement(1)));
		tanDef.setElement(2, (def.getElement(2, 0) * normal.getElement(0) + def.getElement(2, 1) * normal.getElement(1) + def.getElement(2, 2) * normal.getElement(2) - dn * normal.getElement(2)));  
		return tanDef;
	}

	/** 
	 * Returns the result of multiplying the tangential projection tranposed tensor with stress vector.
	 * @param s The stress vector
	 * @param normal The microplane normal vector
	 * @return The result of multiplying the tangential projection tensor with stress vector.
	 */
	public IMatrix getTmulStress(IVector s, IVector normal) {
		IMatrix tmulStress = new IMatrix(3, 3);
		tmulStress.setElement(0, 0, (normal.getElement(0) - normal.getElement(0) * normal.getElement(0) * normal.getElement(0)) * s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(0)) * s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(0)) * s.getElement(2));
		tmulStress.setElement(1, 0, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(0)) * s.getElement(0) + (normal.getElement(0) - normal.getElement(1) * normal.getElement(1) * normal.getElement(0)) * s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(0)) * s.getElement(2));
		tmulStress.setElement(2, 0, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(0)) * s.getElement(0) +  (-normal.getElement(2) * normal.getElement(1) * normal.getElement(0)) * s.getElement(1) + (normal.getElement(0) - normal.getElement(2) * normal.getElement(2) * normal.getElement(0)) * s.getElement(2));    	
		tmulStress.setElement(0, 1, (normal.getElement(1) - normal.getElement(0) * normal.getElement(0) * normal.getElement(1)) * s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(1)) * s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(1)) * s.getElement(2));
		tmulStress.setElement(1, 1, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(1)) * s.getElement(0) + (normal.getElement(1) - normal.getElement(1) * normal.getElement(1) * normal.getElement(1)) * s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(1)) * s.getElement(2));
		tmulStress.setElement(2, 1, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(1)) * s.getElement(0) + (-normal.getElement(2) * normal.getElement(1) * normal.getElement(1)) * s.getElement(1) + (normal.getElement(1) - normal.getElement(2) * normal.getElement(2) * normal.getElement(1)) * s.getElement(2));    	
		tmulStress.setElement(0, 2, (normal.getElement(2) - normal.getElement(0) * normal.getElement(0) * normal.getElement(2)) * s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(2)) * s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(2)) * s.getElement(2));
		tmulStress.setElement(1, 2, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(2)) * s.getElement(0) + (normal.getElement(2) - normal.getElement(1) * normal.getElement(1) * normal.getElement(2)) * s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(2)) * s.getElement(2));
		tmulStress.setElement(2, 2, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(2)) * s.getElement(0) + (-normal.getElement(2) * normal.getElement(1) * normal.getElement(2)) * s.getElement(1) + (normal.getElement(2) - normal.getElement(2) * normal.getElement(2) * normal.getElement(2)) * s.getElement(2));
		return tmulStress;
	}

	/** 
	 * Returns the result of multiplying the tangential projection symmetric tensor with stress vector.
	 * @param s The stress vector
	 * @param normal The microplane normal vector
	 * @return The result of multiplying the tangential projection symmetric tensor with stress vector.
	 */
	public IVector getTSimMulStress(IVector s, IVector normal) {
		IVector tSimMulStress = new IVector(6);
		tSimMulStress.setElement(0, (normal.getElement(0) - normal.getElement(0) * normal.getElement(0) * normal.getElement(0)) * s.getElement(0) + (-normal.getElement(0) * normal.getElement(1) * normal.getElement(0)) * s.getElement(1) + (-normal.getElement(0) * normal.getElement(2) * normal.getElement(0)) * s.getElement(2));	//s11
		tSimMulStress.setElement(1, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(1)) * s.getElement(0) + (normal.getElement(1) - normal.getElement(1) * normal.getElement(1) * normal.getElement(1)) * s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(1)) * s.getElement(2));	//s22
		tSimMulStress.setElement(2, (-normal.getElement(2) * normal.getElement(0) * normal.getElement(2)) * s.getElement(0) + (-normal.getElement(2) * normal.getElement(1) * normal.getElement(2)) * s.getElement(1) + (normal.getElement(2) - normal.getElement(2) * normal.getElement(2) * normal.getElement(2)) * s.getElement(2));	//s33
		tSimMulStress.setElement(3, 0.5 * (normal.getElement(1) - 2.0 * normal.getElement(1) * normal.getElement(0) * normal.getElement(0)) * s.getElement(0) + 0.5 * (normal.getElement(0) - 2.0 * normal.getElement(1) * normal.getElement(1) * normal.getElement(0)) * s.getElement(1) + (-normal.getElement(1) * normal.getElement(2) * normal.getElement(0)) * s.getElement(2));	//s12
		tSimMulStress.setElement(4, 0.5 * (normal.getElement(2) - 2.0 * normal.getElement(2) * normal.getElement(0) * normal.getElement(0)) * s.getElement(0) +  (-normal.getElement(2) * normal.getElement(1) * normal.getElement(0)) * s.getElement(1) + 0.5 * (normal.getElement(0) - 2.0 * normal.getElement(2) * normal.getElement(2) * normal.getElement(0)) * s.getElement(2));	//s13
		tSimMulStress.setElement(5, (-normal.getElement(1) * normal.getElement(0) * normal.getElement(2)) * s.getElement(0) + 0.5 * (normal.getElement(2) - 2.0 * normal.getElement(1) * normal.getElement(1) * normal.getElement(2)) * s.getElement(1) + 0.5 * (normal.getElement(1) - 2.0 * normal.getElement(1) * normal.getElement(2) * normal.getElement(2)) * s.getElement(2));	//s23
		return tSimMulStress;
	}
}
