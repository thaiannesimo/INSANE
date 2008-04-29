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

package br.ufmg.dees.insane.model.mfreeModel.node;

import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.mfreeModel.weight.MfreeWeight;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a Mesh Free node.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified April 2008
 *
 */

public class MfreeNode extends Node implements java.io.Serializable {

	private static final long serialVersionUID = 1L;
	
	/** Nodal weight function. */
	public MfreeWeight nodeWeight;
	
	/** The weight function value at this 1D node. */
	public double getWeight(double X) {
		double wx = nodeWeight.weight(X, this.getX(), this.supportDomain.getElement(0));
		return (wx);
	}
	
	/** The weight function value at this 2D node. */
	public double getWeight(double X, double Y) {
		double wx = nodeWeight.weight(X, this.getX(), this.supportDomain.getElement(0));
		double wy = nodeWeight.weight(Y, this.getY(), this.supportDomain.getElement(1));
		return (wx * wy);
	}

	/** The weight function value at this 3D node. */
	public double getWeight(double X, double Y, double Z) {
		double wx = nodeWeight.weight(X, this.getX(), this.supportDomain.getElement(0));
		double wy = nodeWeight.weight(Y, this.getY(), this.supportDomain.getElement(1));
		double wz = nodeWeight.weight(Z, this.getZ(), this.supportDomain.getElement(2));
		return (wx * wy * wz);
	}

	/** The weight function first derivative value at this 1D node. */
	public double getWeightFirstDerivative(double X) {
		double dwx = nodeWeight.weightFirstDerivative(X, this.getX(), this.supportDomain.getElement(0));
		return (dwx);
	}
	
	/** The weight function first derivative value at this 2D node. */
	public IVector getWeightFirstDerivative(double X, double Y) {
		IVector dw = new IVector(2);
		double wx  = nodeWeight.weight(X, this.getX(), this.supportDomain.getElement(0));
		double wy  = nodeWeight.weight(Y, this.getY(), this.supportDomain.getElement(1));
		dw.setElement(0, wy * nodeWeight.weightFirstDerivative(X, this.getX(), this.supportDomain.getElement(0)));
		dw.setElement(1, wx * nodeWeight.weightFirstDerivative(Y, this.getY(), this.supportDomain.getElement(1)));
		return (dw);
	}
	
	/** The weight function first derivative value at this 3D node. */
	public IVector getWeightFirstDerivative(double X, double Y, double Z) {
		IVector dw = new IVector(3);
		double wx = nodeWeight.weight(X, this.getX(), this.supportDomain.getElement(0));
		double wy = nodeWeight.weight(Y, this.getY(), this.supportDomain.getElement(1));
		double wz = nodeWeight.weight(Z, this.getZ(), this.supportDomain.getElement(2));
		dw.setElement(0, wy * wz * nodeWeight.weightFirstDerivative(X, this.getX(), this.supportDomain.getElement(0)));
		dw.setElement(1, wx * wz * nodeWeight.weightFirstDerivative(Y, this.getY(), this.supportDomain.getElement(1)));
		dw.setElement(2, wx * wy * nodeWeight.weightFirstDerivative(Z, this.getZ(), this.supportDomain.getElement(2)));
		return (dw);
	}
	
	/** Shape **/
	//private MfreeShape shape;
	
	/** The support domain coordinates for this node. */
	public IVector supportDomain;
	
//    /** This node�s basis functions list. */
//	private final ArrayList<ScalarFunction> basisFunctions = new ArrayList<ScalarFunction>();
//	
//	/** Returns the number of basis functions. */
//	public int getNumberOfBasisFunctions() {
//		return (basisFunctions.size());
//	}
//
//	/** Returns the list of basis functions. */
//	public ArrayList<ScalarFunction> getBasisFunctionsList() {
//		return (basisFunctions);
//	}
//	
//	/** Returns the basis function labeled "a". */
//	public ScalarFunction getBasisFunction(String a) {
//		ScalarFunction sf;
//		ListIterator<ScalarFunction> bf = basisFunctions.listIterator();
//		while (bf.hasNext()) {
//			sf = bf.next();
//			if (sf.getLabel().equals(a)) {
//				return (sf);
//			}
//		}
//		return (null);
//	}
//
//	/** Adds a scalar function "a" to the basis function. */
//	public void add(ScalarFunction a) {
//		basisFunctions.add(a);
//	}
//
//	/** Removes a scalar function "a" from the basis function. */
//	public void remove(ScalarFunction a) {
//		ScalarFunction sf;
//		ListIterator<ScalarFunction> bf = basisFunctions.listIterator();
//		while (bf.hasNext()) {
//			sf = bf.next();
//			if (sf.getLabel().equals(a.getLabel())) {
//				basisFunctions.remove(sf);
//			}
//		}
//	}
	
}
