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

package br.ufmg.dees.insane.model.mfreeModel.shape;

import java.util.ArrayList;

import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a Moving Least Square shape function in 2D space.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified April 2008
 *
 */

public class MlsShape2D implements MlsShape {

	/** The number of monomials for this shape. **/
	private int nm;
	
	/** The number of basis functions for this shape. **/
	private int nbf;

	/** The degree of the approximation for this shape. **/
	private int degree;
	
	/** {@inheritDoc} */
	public int getDegree() {
		return (degree);
	}
	
	/** {@inheritDoc} */
	public void setDegree(int order) {
		degree = order;
		nm = degree + 1;			// number of monomials
		nbf = nm * (nm + 1) / 2;	// number of basis functions
	}

	/** {@inheritDoc} */
	public int getNumberOfBasisFunctions() {
		return nbf;
	}

	///** {@inheritDoc} */
	//public void setNumberOfBasisFunctions() {
	//	nbf = getDegree() * (getDegree() + 1) /2;
	//}
		
	/** {@inheritDoc} */
	public int getNumberOfMonomials() {
		return nm;
	}

	///** {@inheritDoc} */
	//public void setNumberOfMonomials() {
	//	nm = this.degree + 1;
	//}

	/** {@inheritDoc} */
	public IVector getShapeFunction(IVector xq, ArrayList<MfreeNode> mfNodes) {
		int m = getNumberOfBasisFunctions();
		int nNodes = mfNodes.size();
		IVector phi = new IVector(mfNodes.size());
		IMatrix A = new IMatrix(m,m);
		IMatrix aux = new IMatrix(m,m);
		A.setZero();
		IMatrix B = new IMatrix(m,nNodes);
		B.setZero();
		IMatrix Bt = new IMatrix(nNodes,m);
		IVector c = new IVector(m);
		
		/** Vector containing the values of basis functions evaluated for a given node. **/
		IVector p = new IVector(m);
		p.zero();
		IVector wp = new IVector(m);  // w*p
		wp.zero();
		
		IVector xI = new IVector(2);
		
		double w = 0.0;
		
		MfreeNode node;
				
		for (int i = 0; i < nNodes; i++) {
			node = mfNodes.get(i);
			xI.setElement(0, node.getX());
			xI.setElement(1, node.getY());
			w = node.weight(xq.getElement(0), xq.getElement(1));
			p = computeBasis(xI);
			// compute the matrix B
			wp.scale(w, p);
			B.setColumn(i, wp);
			// compute the moment matrix A
			aux.setZero();
			aux.mul(p,p);
			aux.scale(w);
			A.add(aux);
		}
		aux = A.inverse();
		p = computeBasis(xq);
		c.mul(p, aux);
		Bt.transpose(B);
		phi.mul(Bt, c);
		return phi;
	}

	/** {@inheritDoc} */	
	public IMatrix getShapeFunctionFirstDerivative(IVector xq, ArrayList<MfreeNode> nodes) {
		int m = getNumberOfBasisFunctions();
		int nNodes = nodes.size();
		IMatrix dphi = new IMatrix(nodes.size(),3);
		IMatrix A = new IMatrix(m,m);
		IMatrix aux = new IMatrix(m,m);
		A.setZero();
		IMatrix B = new IMatrix(m,nNodes);
		B.setZero();
		IMatrix Bt = new IMatrix(nNodes,m);
		IVector c = new IVector(m);
		
		/** Vector containing the values of basis functions evaluated for a given node. **/
		IVector p = new IVector(m);
		p.zero();
		IVector wp = new IVector(m);  // w*p
		wp.zero();
		
		IVector xI = new IVector(2);
		
		double w = 0.0;
		
		MfreeNode node;
				
		for (int i = 0; i < nNodes; i++) {
			node = nodes.get(i);
			xI.setElement(0, node.getX());
			xI.setElement(1, node.getY());
			w = node.weight(xq.getElement(0), xq.getElement(1));
			p = computeBasis(xI);
			// compute the matrix B
			wp.scale(w, p);
			B.setColumn(i, wp);
			// compute the moment matrix A
			aux.setZero();
			aux.mul(p,p);
			aux.scale(w);
			A.add(aux);
		}
		aux = A.inverse();
		p = computeBasis(xq);
		c.mul(p, aux);
		Bt.transpose(B);
		dphi.mul(Bt, B); // wrong!!!!!!!!!!!
		return dphi;
	}

	/** {@inheritDoc} */	
	public IVector computeBasis(IVector xq) {
		int m = getNumberOfBasisFunctions();
		int nm = getNumberOfMonomials();
		int n = getDegree();
		double x = xq.getElement(0);
		double y = xq.getElement(1);
		IVector p = new IVector(m);
		
		int k = 0;
		for (int i = 0; i < nm; i++) {
			for (int j = 0; j < nm; j++) {
				if ( (i+j) <= n) {
					p.setElement(k, Math.pow(x, j) * Math.pow(y, i));
					k++;
				}
			}
		}
		System.out.println();
		return p;
	}

	/** {@inheritDoc} */	
	public IMatrix computeBasisFirstDerivative(IVector xq) {
		int m = getNumberOfBasisFunctions();
		int nm = getNumberOfMonomials();
		int n = getDegree();
		double x = xq.getElement(0);
		double y = xq.getElement(1);
		IMatrix dp = new IMatrix(m,2);
		
		// dp/dx
		int k = 0;
		for (int i = 0; i < nm; i++) {
			for (int j = 0; j < nm; j++) {
				if ( (i+j) <= n) {
					dp.setElement(k,0, (j * Math.pow(x, (j-1)) ) * Math.pow(y, i));
					k++;
				}
			}
		}
		
		// dp/dy
		k = 0;
		for (int i = 0; i < nm; i++) {
			for (int j = 0; j < nm; j++) {
				if ( (i+j) <= n) {
					dp.setElement(k,1, Math.pow(x, j) * (i * Math.pow(y, (i-1) ) ));
					k++;
				}
			}
		}
		return dp;
	}
	
//	/** {@inheritDoc} */	
//	public IMatrix getMatrixA() {
//		IMatrix A;
//		return A;
//	}
//
//	/** {@inheritDoc} */	
//	public IMatrix getMatrixB() {
//		IMatrix B;
//		return B;
//	}
}
