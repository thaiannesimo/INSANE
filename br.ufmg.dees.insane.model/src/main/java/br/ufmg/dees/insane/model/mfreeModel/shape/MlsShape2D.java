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
	public IVector getShapeFunction(IVector xq, ArrayList<MfreeNode> nodes) {
		int m = getNumberOfBasisFunctions();
		int nNodes = nodes.size();
		IMatrix A = new IMatrix(m,m);			// moment matrix
		A.setZero();
		IMatrix aux = new IMatrix(m,m);
		IMatrix B = new IMatrix(m,nNodes);
		B.setZero();
		IMatrix Bt = new IMatrix(nNodes,m);
		IVector gamma = new IVector(m);
		IVector p = new IVector(m);				// basis functions
		p.zero();
		
		IVector xI = new IVector(2);
		double w;
		
		MfreeNode node;
				
		for (int i = 0; i < nNodes; i++) {
			node = nodes.get(i);
			xI.setElement(0, node.getX());
			xI.setElement(1, node.getY());
			w = node.getWeight(xq.getElement(0), xq.getElement(1));
			p = computeBasis(xI);

			// compute the moment matrix A
			aux.mul(p,p);			// [p]^T . [p]
			aux.scale(w);			// w . [p]^T . [p]
			A.add(aux);				// [A]_I

			// compute the matrix B
			p.scale(w);				// w . [p]
			B.setColumn(i, p); 		// [B]_I
		}

		// compute the shape function
		IVector phi = new IVector(nodes.size());
		p = computeBasis(xq);
		gamma.mul(p, A.inverse());	// [gamma] =  [A]^-1 . [p]^T
		Bt.transpose(B);
		phi.mul(Bt, gamma);			// [phi]^T = [B]^T . [gamma]
		return phi;
	}

	/** {@inheritDoc} */	
	public IMatrix getShapeFunctionFirstDerivative(IVector xq, ArrayList<MfreeNode> nodes) {
		int m = getNumberOfBasisFunctions();
		int nNodes = nodes.size();
		IMatrix A = new IMatrix(m,m);				// moment matrix
		A.setZero();
		IMatrix dAdx = new IMatrix(m,m);			// first derivative of the moment matrix w.r.t. x
		dAdx.setZero();
		IMatrix dAdy = new IMatrix(m,m);			// first derivative of the moment matrix w.r.t. y
		dAdy.setZero();
		IMatrix aux = new IMatrix(m,m);
		IMatrix B = new IMatrix(m,nNodes);
		B.setZero();
		IMatrix dBdx = new IMatrix(m,nNodes);		// first derivative of the moment matrix w.r.t. x
		dBdx.setZero();
		IMatrix dBdy = new IMatrix(m,nNodes);		// first derivative of the moment matrix w.r.t. y
		dBdy.setZero();				
		IMatrix Bt = new IMatrix(nNodes,m);
		IVector gamma = new IVector(m);
		IVector dGamma = new IVector(m);
		IVector p = new IVector(m);					// basis functions
		IMatrix pp = new IMatrix(m,m);				// [p]^T . [p]
		IMatrix dp = new IMatrix(m,2);				// basis functions first derivative
		IVector paux = new IVector(m);
		IVector xI = new IVector(2);
		double w;
		IVector dw = new IVector(2);
				
		MfreeNode node;
				
		for (int i = 0; i < nNodes; i++) {
			node = nodes.get(i);
			xI.setElement(0, node.getX());
			xI.setElement(1, node.getY());
			p  = computeBasis(xI);
			w  = node.getWeight(xq.getElement(0), xq.getElement(1));
			dw = node.getWeightFirstDerivative(xq.getElement(0), xq.getElement(1));
			
			// compute the moment matrix A
			pp.mul(p,p);				// [p]^T . [p]
			aux.scale(w, pp);			// w . [p]^T . [p]
			A.add(aux);					// A_I

			// compute the matrix B
			paux.scale(w, p);			// w . [p]
			B.setColumn(i, paux);		// B_I
			
			// dAdx
			w = dw.getElement(0);		// dwdx
			aux.scale(w, pp); 			// dwdx . [p]^T . [p]
			dAdx.add(aux);				// [dAdx]_I
			
			// dBdx
			paux.scale(w, p);			// dwdx . [p]
			dBdx.setColumn(i, paux);	// [dBdx]_I
			
			// dAdy
			w = dw.getElement(1);		// dwdy
			aux.scale(w, pp); 			// dwdy . [p]^T . [p]
			dAdy.add(aux);				// [dAdy]_I
			
			// dBdy
			paux.scale(w, p);			// dwdy . [p]
			dBdy.setColumn(i, paux);	// [dBdy]_I
		}

		// compute the shape function first derivative
		p = computeBasis(xq);
		dp = computeBasisFirstDerivative(xq);
		IVector phi = new IVector(nodes.size());
		IMatrix dphi = new IMatrix(nodes.size(),2);
		
		// shape function
		aux = A.inverse();
		gamma.mul(p, aux);				// [gamma] =  [A]^-1 . [p]^T
		//Bt.transpose(B);
		//phi.mul(Bt, gamma);			// [phi]^T = [B]^T . [gamma] 
		
		// dphidx
		p.mul(dAdx, gamma);				// [dAdx] . [gamma]
		p.negate();
		p.add(dp.getColumn(0));			// [dpdx] - [dAdx] . [gamma]
		dGamma.mul(p, aux);				// [dGammaDx]
		Bt.transpose(B);
		phi.mul(Bt, dGamma);			// [B]^T . [dGammaDx]
		dphi.setColumn(0, phi);
		Bt.transpose(dBdx);			
		phi.mul(Bt, gamma);				// [dBdx]^T . [gamma]
		phi.add(dphi.getColumn(0));		// [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
		dphi.setColumn(0, phi);			// dphidx
		
		// dphidy
		p.mul(dAdy, gamma);				// [dAdy] . [gamma]
		p.negate();
		p.add(dp.getColumn(1));			// [dpdy] - [dAdy] . [gamma]
		dGamma.mul(p, aux);				// [dGammaDy]
		Bt.transpose(B);
		phi.mul(Bt, dGamma);			// [B]^T . [dGammaDy] 
		dphi.setColumn(1, phi);
		Bt.transpose(dBdy);
		phi.mul(Bt, gamma);				// [dBdy]^T . [gamma]
		phi.add(dphi.getColumn(1));		// [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
		dphi.setColumn(1, phi);			// dphidy
	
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
					if ( (x == 0) && (j == 0) ) {
						dp.setElement(k,0, 0.0);
					}
					else {
						dp.setElement(k,0, (j * Math.pow(x, (j-1)) ) * Math.pow(y, i));
					}
					k++;
				}
			}
		}
		
		// dp/dy
		k = 0;
		for (int i = 0; i < nm; i++) {
			for (int j = 0; j < nm; j++) {
				if ( (i+j) <= n) {
					if ( (y == 0) && (i == 0) ) {
						dp.setElement(k,1, 0.0);
					}
					else {
						dp.setElement(k,1, Math.pow(x, j) * (i * Math.pow(y, (i-1) ) ));
					}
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
