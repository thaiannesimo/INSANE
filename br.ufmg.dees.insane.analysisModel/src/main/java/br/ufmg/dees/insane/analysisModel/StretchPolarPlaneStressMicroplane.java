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

import java.io.Serializable;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** 
 * A class representing a StretchPolarPlaneStressMicroplane.
 * @author Jamile Fuina
 * @since 04/09/2008
 */
public class StretchPolarPlaneStressMicroplane extends StretchPolarPlane implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a Stretch Plane Stress Analysis Model.
	 */
	public StretchPolarPlaneStressMicroplane() {
		super();
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(10, (4 * nNos));
		dG.setZero();
		b.setZero();
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (4 * i), dG.getElement(0, i));
			b.setElement(1, ((4 * i) + 1), dG.getElement(0, i));
			b.setElement(1, ((4 * i) + 2), -n.getElement(i));
			b.setElement(2, (4 * i), dG.getElement(1, i));
			b.setElement(2, ((4 * i) + 2), n.getElement(i));
			b.setElement(3, ((4 * i) + 1), dG.getElement(1, i));
			b.setElement(4, (4 * i), dG.getElement(0, i));
			b.setElement(4, ((4 * i) + 1), dG.getElement(1, i));
			b.setElement(4, ((4 * i) + 3), n.getElement(i));
			b.setElement(5, ((4 * i) + 3), n.getElement(i));
			b.setElement(6, ((4 * i) + 3), dG.getElement(0, i));
			b.setElement(7, ((4 * i) + 3), dG.getElement(1, i));
			b.setElement(8, ((4 * i) + 2), dG.getElement(0, i));
			b.setElement(9, ((4 * i) + 2), dG.getElement(1, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		double lf = p.getElement(3, 0);
		double la = p.getElement(4, 5);
		double h = p.getElement(3, 4);
		double c = p.getElement(3, 5);
		double elast = p.getElement(0, 0);
		double ni = p.getElement(0, 1);
		double lambda =  (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
		double g = p.getElement(3, 3);
		double aux1 = lambda + (c * c / h);
		double aux2 = -(aux1 + 2.0 * g);
		int nNos = (e.getNumCol()) / 4;
		for (int i = 0; i < nNos; i++) {
			e.setElement(4, (4 * i), (aux1 / aux2) * (e.getElement(4, (4 * i))));
			e.setElement(4, ((4 * i) + 1), (aux1 / aux2) * (e.getElement(4, ((4 * i) + 1))));
			e.setElement(4, ((4 * i) + 3), (c / aux2) * (e.getElement(4, ((4 * i) + 3))));
			e.setElement(6, ((4 * i) + 3), la * (e.getElement(6, ((4 * i) + 3))));
			e.setElement(7, ((4 * i) + 3), la * (e.getElement(7, ((4 * i) + 3))));
			e.setElement(8, ((4 * i) + 2), lf * (e.getElement(8, ((4 * i) + 2))));
			e.setElement(9, ((4 * i) + 2), lf * (e.getElement(9, ((4 * i) + 2))));
		}
		return e;
	}	
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(10, 10);
		d.setZero();
		double g = e.getElement(3, 3);
		double elast = e.getElement(0, 0);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		double h = e.getElement(3, 4);
		double c = e.getElement(3, 5);
		double lambda =  (elast * ni) / ((1.0 - 2.0 * ni) * (1.0 + ni));
		double aux1 = lambda + (c * c / h) + 2.0 * g;
		double aux2 = lambda + (c * c / h);
		d.setElement(0, 0, aux1);
		d.setElement(0, 3, aux2);
		d.setElement(0, 4, aux2);
		d.setElement(0, 5, c);
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, aux2);
		d.setElement(3, 3, aux1);    
		d.setElement(3, 4, aux2);
		d.setElement(3, 5, c);
		d.setElement(4, 0, aux2);
		d.setElement(4, 3, aux2);
		d.setElement(4, 4, aux1);
		d.setElement(4, 5, c);
		d.setElement(5, 0, c);
		d.setElement(5, 3, c);
		d.setElement(5, 4, c);
		d.setElement(5, 5, h);
		d.setElement(6, 6, 2.0 * g);        
		d.setElement(7, 7, 2.0 * g);
		d.setElement(8, 8, 2.0 * g);
		d.setElement(9, 9, 2.0 * g);
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 10;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 10;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
		//GAMMAxx, GAMMAxy, GAMMAyx, GAMMAyy, GAMMAzz, PHI, PHIx*La,  PHIy*La, KAPPAxz*Lf, KAPPAyz*Lf
		String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03b3zz", "\u03c6", "\u03c6xLa", "\u03c6yLa", "\u03baxzLf", "\u03bayzLf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
		//SIGMAxx, SIGMAxy, SIGMAyx, SIGMAyy, SIGMAzz, PSI, LAMBDAx/La,  LAMBDAy/La, MUxz/Lf, MUyz/Lf
		String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03c3zz", "\u03c8", "\u03bbx/La", "\u03bby/La", "\u03bcxz/Lf", "\u03bcyz/Lf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(22);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(3, a.getElement(2));
		vector.setElement(4, a.getElement(3));
		vector.setElement(8, a.getElement(4));
		vector.setElement(18, a.getElement(5));
		vector.setElement(19, a.getElement(6));
		vector.setElement(20, a.getElement(7));
		vector.setElement(11, a.getElement(8));
		vector.setElement(14, a.getElement(9));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(10);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
		vector.setElement(3, a.getElement(4));
		vector.setElement(4, a.getElement(8));
		vector.setElement(5, a.getElement(18));
		vector.setElement(6, a.getElement(19));
		vector.setElement(7, a.getElement(20));
		vector.setElement(8, a.getElement(11));
		vector.setElement(9, a.getElement(14));
		return vector;
	}

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "StretchPolarPlaneStressMicroplane";
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		IMatrix m = new IMatrix(10, 10);
		m.setZero();
		m.setElement(0, 0, a.getElement(0, 0));
		m.setElement(0, 3, a.getElement(0, 4));
		m.setElement(0, 4, a.getElement(0, 8));		
		m.setElement(0, 5, a.getElement(0, 18));
		m.setElement(1, 1, a.getElement(1, 1));
		m.setElement(1, 2, a.getElement(1, 3));
		m.setElement(2, 1, a.getElement(3, 1));
		m.setElement(2, 2, a.getElement(3, 3));
		m.setElement(3, 0, a.getElement(4, 0));
		m.setElement(3, 3, a.getElement(4, 4));
		m.setElement(3, 4, a.getElement(4, 8));		
		m.setElement(3, 5, a.getElement(4, 18));
		m.setElement(4, 0, a.getElement(8, 0));
		m.setElement(4, 3, a.getElement(8, 4));
		m.setElement(4, 4, a.getElement(8, 8));		
		m.setElement(4, 5, a.getElement(8, 18));		
		m.setElement(5, 0, a.getElement(18, 0));
		m.setElement(5, 3, a.getElement(18, 4));
		m.setElement(5, 4, a.getElement(18, 8));		
		m.setElement(5, 5, a.getElement(18, 18));
		m.setElement(6, 6, a.getElement(19, 19));
		m.setElement(7, 7, a.getElement(20, 20));
		m.setElement(8, 8, a.getElement(11, 11));
		m.setElement(9, 9, a.getElement(14, 14));		
		return m;
	}
	
	

		
}
