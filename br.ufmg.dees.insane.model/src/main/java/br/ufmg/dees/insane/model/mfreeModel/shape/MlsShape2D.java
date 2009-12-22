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
import java.util.Iterator;
import java.util.TreeSet;

import br.ufmg.dees.insane.model.mfreeModel.basis.Poly2d;
import br.ufmg.dees.insane.model.mfreeModel.basis.Polynomial;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a Moving Least Square shape function in 2D space.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified September 2009
  */

public class MlsShape2D extends MfreeShape {

	/**
	 *  Constructor for moving least square shape function in 2D space.
	 *  @param order The order of the polynomial approximation (1=linear, 2=quadratic, ...)
	 */
	public MlsShape2D(int order) {
		setBf(new Poly2d(order));
	}


	/** {@inheritDoc} */	
	public IMatrix getShapeFunction(IPoint3d xq, ArrayList<MfreeNode> nodes) {		
		int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
		int nNodes = nodes.size();
		IMatrix a = new IMatrix(m, m);				// moment matrix
		a.setZero();
		IMatrix dAdx = new IMatrix(m, m);			// first derivative of the moment matrix w.r.t. x
		dAdx.setZero();
		IMatrix dAdy = new IMatrix(m, m);			// first derivative of the moment matrix w.r.t. y
		dAdy.setZero();
		IMatrix aux = new IMatrix(m, m);
		IMatrix b = new IMatrix(m, nNodes);
		b.setZero();
		IMatrix dBdx = new IMatrix(m, nNodes);		// first derivative of the moment matrix w.r.t. x
		dBdx.setZero();
		IMatrix dBdy = new IMatrix(m, nNodes);		// first derivative of the moment matrix w.r.t. y
		dBdy.setZero();				
		IMatrix bt = new IMatrix(nNodes, m);
		IVector gamma = new IVector(m);
		IVector dGamma = new IVector(m);
		IVector p = new IVector(m);					// basis functions
		IMatrix pp = new IMatrix(m, m);				// [p]^T . [p]
		IMatrix dp = new IMatrix(m, 2);				// basis functions first derivative
		IVector paux = new IVector(m);
		double w;
		IVector dw = new IVector(2);
		MfreeNode node;
				
		for (int i = 0; i < nNodes; i++) {
			node = nodes.get(i);
			p  = ((Polynomial) getBf()).computeBasis(node.getPoint());
			w  = node.getNodeWeight(xq);
			dw = node.getNodeWeightFirstDerivative(xq);
			
			// compute the moment matrix A
			pp.mul(p, p);				// [p]^T . [p]
			aux.scale(w, pp);			// w . [p]^T . [p]
			a.add(aux);					// A_I

			// compute the matrix B
			paux.scale(w, p);			// w . [p]
			b.setColumn(i, paux);		// B_I
			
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
		p = ((Polynomial) getBf()).computeBasis(xq);
		dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
		IVector phi = new IVector(nodes.size());
		IMatrix dphi = new IMatrix(nodes.size(), 3);
		
		// shape function
		aux = a.inverse();
		gamma.mul(p, aux);				// [gamma] =  [A]^-1 . [p]^T
		bt.transpose(b);
		phi.mul(bt, gamma);				// [phi]^T = [B]^T . [gamma] 
		dphi.setColumn(0, phi);
		
		// dphidx
		p.mul(dAdx, gamma);				// [dAdx] . [gamma]
		p.negate();
		p.add(dp.getColumn(0));			// [dpdx] - [dAdx] . [gamma]
		dGamma.mul(p, aux);				// [dGammaDx]
		bt.transpose(b);
		phi.mul(bt, dGamma);			// [B]^T . [dGammaDx]
		dphi.setColumn(1, phi);
		bt.transpose(dBdx);			
		phi.mul(bt, gamma);				// [dBdx]^T . [gamma]
		phi.add(dphi.getColumn(1));		// [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
		dphi.setColumn(1, phi);			// dphidx
		
		// dphidy
		p.mul(dAdy, gamma);				// [dAdy] . [gamma]
		p.negate();
		p.add(dp.getColumn(1));			// [dpdy] - [dAdy] . [gamma]
		dGamma.mul(p, aux);				// [dGammaDy]
		bt.transpose(b);
		phi.mul(bt, dGamma);			// [B]^T . [dGammaDy] 
		dphi.setColumn(2, phi);
		bt.transpose(dBdy);
		phi.mul(bt, gamma);				// [dBdy]^T . [gamma]
		phi.add(dphi.getColumn(2));		// [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
		dphi.setColumn(2, phi);			// dphidy
	
		// TODO Should have stored the transposed matrix
		// A quick fix, although not efficient, follows
		IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
		dphiT.transpose(dphi);
		
		return dphiT;
	}		

	/** {@inheritDoc} */	
	public IMatrix getShapeFunction(IPoint3d xq, TreeSet<MfreeNode> nodes) {		
		int m = ((Polynomial) getBf()).getNumberOfBasisFunctions();
		int nNodes = nodes.size();
		IMatrix a = new IMatrix(m, m);				// moment matrix
		a.setZero();
		IMatrix dAdx = new IMatrix(m, m);			// first derivative of the moment matrix w.r.t. x
		dAdx.setZero();
		IMatrix dAdy = new IMatrix(m, m);			// first derivative of the moment matrix w.r.t. y
		dAdy.setZero();
		IMatrix aux = new IMatrix(m, m);
		IMatrix b = new IMatrix(m, nNodes);
		b.setZero();
		IMatrix dBdx = new IMatrix(m, nNodes);		// first derivative of the moment matrix w.r.t. x
		dBdx.setZero();
		IMatrix dBdy = new IMatrix(m, nNodes);		// first derivative of the moment matrix w.r.t. y
		dBdy.setZero();				
		IMatrix bt = new IMatrix(nNodes, m);
		IVector gamma = new IVector(m);
		IVector dGamma = new IVector(m);
		IVector p = new IVector(m);					// basis functions
		IMatrix pp = new IMatrix(m, m);				// [p]^T . [p]
		IMatrix dp = new IMatrix(m, 2);				// basis functions first derivative
		IVector paux = new IVector(m);
		double w;
		IVector dw = new IVector(2);

		int i = -1;
		Iterator<MfreeNode> nodeIterator = nodes.iterator(); 
		while (nodeIterator.hasNext()) {
			MfreeNode node = nodeIterator.next();
			i++;
			p  = ((Polynomial) getBf()).computeBasis(node.getPoint());
			w  = node.getNodeWeight(xq);
			dw = node.getNodeWeightFirstDerivative(xq);
			
			// compute the moment matrix A
			pp.mul(p, p);				// [p]^T . [p]
			aux.scale(w, pp);			// w . [p]^T . [p]
			a.add(aux);					// A_I

			// compute the matrix B
			paux.scale(w, p);			// w . [p]
			b.setColumn(i, paux);		// B_I
			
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
		p = ((Polynomial) getBf()).computeBasis(xq);
		dp = ((Polynomial) getBf()).computeBasisFirstDerivative(xq);
		IVector phi = new IVector(nodes.size());
		IMatrix dphi = new IMatrix(nodes.size(), 3);
		
		// shape function
		aux = a.inverse();
		gamma.mul(p, aux);				// [gamma] =  [A]^-1 . [p]^T
		bt.transpose(b);
		phi.mul(bt, gamma);				// [phi]^T = [B]^T . [gamma] 
		dphi.setColumn(0, phi);
		
		// dphidx
		p.mul(dAdx, gamma);				// [dAdx] . [gamma]
		p.negate();
		p.add(dp.getColumn(0));			// [dpdx] - [dAdx] . [gamma]
		dGamma.mul(p, aux);				// [dGammaDx]
		bt.transpose(b);
		phi.mul(bt, dGamma);			// [B]^T . [dGammaDx]
		dphi.setColumn(1, phi);
		bt.transpose(dBdx);			
		phi.mul(bt, gamma);				// [dBdx]^T . [gamma]
		phi.add(dphi.getColumn(1));		// [B]^T . [dGammaDx] + [dBdx]^T . [gamma]
		dphi.setColumn(1, phi);			// dphidx
		
		// dphidy
		p.mul(dAdy, gamma);				// [dAdy] . [gamma]
		p.negate();
		p.add(dp.getColumn(1));			// [dpdy] - [dAdy] . [gamma]
		dGamma.mul(p, aux);				// [dGammaDy]
		bt.transpose(b);
		phi.mul(bt, dGamma);			// [B]^T . [dGammaDy] 
		dphi.setColumn(2, phi);
		bt.transpose(dBdy);
		phi.mul(bt, gamma);				// [dBdy]^T . [gamma]
		phi.add(dphi.getColumn(2));		// [B]^T . [dGammaDy] + [dBdy]^T . [gamma]
		dphi.setColumn(2, phi);			// dphidy
	
		// TODO Should have stored the transposed matrix
		// A quick fix, although not efficient, follows
		IMatrix dphiT = new IMatrix(dphi.getNumCol(), dphi.getNumRow());
		dphiT.transpose(dphi);
		
		return dphiT;
	}		

}
