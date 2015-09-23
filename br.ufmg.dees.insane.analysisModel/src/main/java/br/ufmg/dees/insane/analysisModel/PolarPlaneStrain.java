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
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/** 
 * A class representing a PolarPlaneStrain.
 * @author Jamile Fuina
 * @since 17/11/2005
 */
public class PolarPlaneStrain extends PolarPlane implements Serializable {

	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(7, (3 * nNos));
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);        
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (3 * i), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 2), -n.getElement(i));
			b.setElement(2, (3 *  i), dG.getElement(1, i));
			b.setElement(2, ((3 * i) + 2), n.getElement(i));
			b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
			b.setElement(5, ((3 * i) + 2), dG.getElement(0, i));
			b.setElement(6, ((3 * i) + 2), dG.getElement(1, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		double lf = p.getElement(3, 0);
		int nNos = (e.getNumCol()) / 3;
		for (int i = 0; i < nNos; i++) {
			e.setElement(5, ((3 * i) + 2), lf * (e.getElement(5, ((3 * i) + 2))));
			e.setElement(6, ((3 * i) + 2), lf * (e.getElement(6, ((3 * i) + 2))));
		}
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(7, 7);
		double g = e.getElement(3, 3);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		d.setElement(0, 0, (2.0 * g * (1.0 - ni)) / (1.0 - 2.0 * ni));
		d.setElement(0, 3, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(0, 4, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(3, 3, (2.0 * g * (1.0 - ni)) / (1.0 - 2.0 * ni));
		d.setElement(3, 4, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(4, 0, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(4, 3, (2.0 * g * ni) / (1.0 - 2.0 * ni));
		d.setElement(4, 4, (2.0 * g * (1.0 - ni)) / (1.0 - 2.0 * ni));
		d.setElement(5, 5, 2.0 * g);
		d.setElement(6, 6, 2.0 * g);        
		return d;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 7;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 7;
	}	
	
	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
//		String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03b3zz", "\u03baxzLf", "\u03bayzLf"};
		String[] dLabels = {"Strain_gxx", "Strain_gxy", "Strain_gyx", "Strain_gyy", "Strain_g3zz", "Strain_gxzLf", "Strain_gyzLf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
//		String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03c3zz", "\u03bcxz/Lf", "\u03bcyz/Lf"};
		String[] dLabels = {"Stress_Sxx", "Stress_Sxy", "Stress_Syx", "Stress_Syy", "Stress_Szz", "Stress_Sxz/Lf", "Stress_Syz/Lf"};
		return dLabels;
	}


	/** {@inheritDoc} */
	@Override
	public IVector expandVector(IVector a) {
		IVector vector = new IVector(18);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(3, a.getElement(2));
		vector.setElement(4, a.getElement(3));
		vector.setElement(8, a.getElement(4));
		vector.setElement(11, a.getElement(5));
		vector.setElement(14, a.getElement(6));
		return vector;
	}	

	/** {@inheritDoc} */
	@Override
	public IVector reducedVector(IVector a) {
		IVector vector = new IVector(7);
		vector.setElement(0, a.getElement(0));
		vector.setElement(1, a.getElement(1));
		vector.setElement(2, a.getElement(3));
		vector.setElement(3, a.getElement(4));
		vector.setElement(4, a.getElement(8));
		vector.setElement(5, a.getElement(11));
		vector.setElement(6, a.getElement(14));
		return vector;
	}	

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PolarPlaneStrain";
	}

	/** {@inheritDoc} */
	@Override
	public double getJ2(IVector s) {
		double j2 = 0.0;
		IMatrix p = this.getPMatrix();
		for (int i = 0; i < this.getNumberOfInternalVariables(); i++) {
			for (int j = 0; j < this.getNumberOfInternalVariables(); j++) {
				j2 += s.getElement(i) * p.getElement(i, j) * s.getElement(j);
			}
		}
		j2 *= 0.5;
		return j2;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getPMatrix() {
		IMatrix p = new IMatrix(7, 7);
		p.setElement(0, 0, 2.0 / 3.0);
		p.setElement(3, 3, 2.0 / 3.0);
		p.setElement(4, 4, 2.0 / 3.0);
		p.setElement(0, 3, -1.0 / 3.0);
		p.setElement(0, 4, -1.0 / 3.0);
		p.setElement(3, 0, -1.0 / 3.0);
		p.setElement(3, 4, -1.0 / 3.0);
		p.setElement(4, 0, -1.0 / 3.0);
		p.setElement(4, 3, -1.0 / 3.0);
		p.setElement(1, 1, 1.0 / 2.0);
		p.setElement(1, 2, 1.0 / 2.0);
		p.setElement(2, 1, 1.0 / 2.0);
		p.setElement(2, 2, 1.0 / 2.0);
		p.setElement(5, 5, 1.0);
		p.setElement(6, 6, 1.0);
		return p;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix reducedDualInternalVariablesOperator(IMatrix a) {
		IMatrix m = new IMatrix(7, 7);
		m.setElement(0, 0, a.getElement(0, 0));
		m.setElement(0, 3, a.getElement(0, 4));
		m.setElement(0, 4, a.getElement(0, 8));
		m.setElement(1, 1, a.getElement(1, 1));
		m.setElement(1, 2, a.getElement(1, 3));
		m.setElement(2, 1, a.getElement(3, 1));
		m.setElement(2, 2, a.getElement(3, 3));
		m.setElement(3, 0, a.getElement(4, 0));
		m.setElement(3, 3, a.getElement(4, 4));
		m.setElement(3, 4, a.getElement(4, 8));
		m.setElement(4, 0, a.getElement(8, 0));
		m.setElement(4, 3, a.getElement(8, 4));
		m.setElement(4, 4, a.getElement(8, 8));
		m.setElement(5, 5, a.getElement(11, 11));
		m.setElement(6, 6, a.getElement(14, 14));		
		return m;
	}
	
	    //------------------------------------------------------------------------
		// New methods that extends the compatibility with the filters
		//------------------------------------------------------------------------
		/** {@inheritDoc} */
		@Override
		public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) { 
			
			/*
			 * Returns the fourth-order tensor with dimension 6 that performs
			 * the operation
			 * 
			 * | sxx sxy 0  0 0   0   |	    | exx exy  0  0 0   0   |
			 * | syx syy 0  0 0   0   |     | eyx eyy  0  0 0   0   | 
			 * |  0   0 szz 0 0   0   | = E |  0   0  ezz 0 0   0   |
			 * |  0   0  0  0 0 mxz/Lf|     |  0   0   0  0 0 kxz*Lf|
			 * |  0   0  0  0 0 myz/Lf|     |  0   0   0  0 0 kyz*Lf|
			 * |  0   0  0  0 0   0   |     |  0   0   0  0 0   0   |
			 * 
			 * The only non-zero components of this tensor are:
			 * E1111 = E * (1 - v) / ((1 - 2*v) * (1 + v))
			 * E1122 = E * v / ((1 - 2*v) * (1 + v))
			 * E2211 = E * v / ((1 - 2*v) * (1 + v))
			 * E2222 = E * (1 - v) / ((1 - 2*v) * (1 + v))
			 * E1212 = G + a
			 * E1221 = G - a
			 * E2112 = G - a
			 * E2121 = G + a
			 * E4646 = 2G
			 * E5656 = 2G
			 * 
			 * E3311 = E * v / ((1 - 2*v) * (1 + v)) ???
			 * E3322 = E * v / ((1 - 2*v) * (1 + v)) ???
			 */
			
			Tensor s = new Tensor(4, 6);
			
			double el = e.getElement(0, 0);
			double v = e.getElement(0, 1);
			double g = e.getElement(3, 3);
			double a = e.getElement(3, 1);
			
			double k = el / ((1.0 - 2.0 * v) * (1.0 + v));
			//double k = 2.0 * g / (1.0 - 2.0 * v);
			
			s.setValue(1, 1, 1, 1, k * (1 - v));
			s.setValue(1, 1, 2, 2, k * v);
			//s.setValue(1, 1, 3, 3, k * v);
			
			s.setValue(2, 2, 1, 1, k * v);
			s.setValue(2, 2, 2, 2, k * (1 - v));
			//s.setValue(2, 2, 3, 3, k * v);
			
			s.setValue(3, 3, 1, 1, k * v); //???
			s.setValue(3, 3, 2, 2, k * v); //???
			//s.setValue(3, 3, 3, 3, k * (1 - v));
			
			s.setValue(1, 2, 1, 2, g + a);
			s.setValue(1, 2, 2, 1, g - a);
			
			s.setValue(2, 1, 1, 2, g - a);
			s.setValue(2, 1, 2, 1, g + a);
			
			s.setValue(4, 6, 4, 6, 2.0 * g);
			s.setValue(5, 6, 5, 6, 2.0 * g);
			
			return s;
		}
		
		/** {@inheritDoc} */
		@Override
		public IMatrix getCompliance(IMatrix e) {
			/*
			 * Returns the compliance matrix
			 * 
			 * |   exx  |   | 1/E       0           0        -v/E   -v/E    0       0   |
			 * |   exy  | 	|  0	(G+a)/4Ga  -(G-a)/4Ga	   0      0     0       0   |
			 * |   eyx  | = |  0   -(G-a)/4Ga	(G+a)/4Ga	   0  	  0		0       0   |
			 * |   eyy  | 	|-v/E	    0           0         1/E   -v/E    0       0   |
			 * |   ezz  | 	|-v/E	    0           0        -v/E    1/E	0       0   |
			 * | kxz Lf |	|  0	    0 			0		   0	  0    1/2G     0   |
			 * | kyz Lf |	|  0	    0 		    0		   0	  0		0     1/2G  |
			 * 
			 */
			IMatrix c = new IMatrix(7, 7);
			
			double el = e.getElement(0, 0);
			double v = e.getElement(0, 1);
			double g = e.getElement(3, 3);
			double a = e.getElement(3, 1);
			
			double k = 1.0 / el;
			
			c.setElement(0, 0, k);
			c.setElement(0, 3, -v * k);
			c.setElement(0, 4, -v * k);
			
			c.setElement(1, 1, (g + a) / (4.0 * g * a));
			c.setElement(1, 2, -(g - a) / (4.0 * g * a));
			
			c.setElement(2, 1, -(g - a) / (4.0 * g * a));
			c.setElement(2, 2, (g + a) / (4.0 * g * a));
			
			c.setElement(3, 0, -v * k);
			c.setElement(3, 3, k);
			c.setElement(3, 4, -v * k);
			
			c.setElement(4, 0, -v * k);
			c.setElement(4, 3, -v * k);
			c.setElement(4, 4, k);
			
			c.setElement(5, 5, 1.0 / (2.0 * g));
			c.setElement(6, 6, 1.0 / (2.0 * g));

			return c;
		}
		
		/** {@inheritDoc} */
		@Override
		public Tensor getComplianceTensor(IMatrix e) {
			
			/*
			 * Returns the compliance tensor, e.i. the tensor that 
			 * performs the operation
			 * 
			 * | exx exy  0  0 0   0   |	 | sxx sxy 0  0 0   0   |
			 * | eyx eyy  0  0 0   0   |     | syx syy 0  0 0   0   |
			 * |  0   0   0  0 0   0   | = C |  0   0 szz 0 0   0   |
			 * |  0   0   0  0 0 kxz*Lf|     |  0   0  0  0 0 mxz/Lf|
			 * |  0   0   0  0 0 kyz*Lf|     |  0   0  0  0 0 myz/Lf|
			 * |  0   0   0  0 0   0   |     |  0   0  0  0 0   0   |
			 * 
			 * The only non-zero components of this tensor are
			 * C1111 = 1/E
			 * C1122 = -v/E
			 * C1133 = -v/E
			 * 
			 * C2211 = -v/E
			 * C2222 = 1/E
			 * C2233 = -v/E
			 * 
			 * C1212 = (G + a)/(4Ga)
			 * C1221 = - (G - a)/(4Ga)
			 * 
			 * C2112 = - (G - a)/(4Ga)
			 * C2121 = (G + a)/(4Ga)
			 * 
			 * C4646 = 1/(2G)
			 * C5656 = 1/(2G)
			 * 
			 */
			
			Tensor c = new Tensor(4, 6);
			
			double v = e.getElement(0, 1);
			double g = e.getElement(3, 3);
			double a = e.getElement(3, 1);
			
			double k = 1.0 / (2.0 * g * (1.0 + v));
			
			c.setValue(1, 1, 1, 1, k);
			c.setValue(1, 1, 2, 2, -k * v);
			c.setValue(1, 1, 3, 3, -k * v); //szz
			
			c.setValue(2, 2, 1, 1, -k * v);
			c.setValue(2, 2, 2, 2, k);
			c.setValue(2, 2, 3, 3, -k * v); //szz
			
			c.setValue(3, 3, 1, 1, -k * v);
			c.setValue(3, 3, 2, 2, -k * v);
			c.setValue(3, 3, 3, 3, k);
			
			c.setValue(1, 2, 1, 2, (g + a) / (4.0 * g * a));
			c.setValue(1, 2, 2, 1, -(g - a) / (4.0 * g * a));
			
			c.setValue(2, 1, 1, 2, -(g - a) / (4.0 * g * a));
			c.setValue(2, 1, 2, 1, (g + a) / (4.0 * g * a));
			
			c.setValue(4, 6, 4, 6, 1.0 / (2.0 * g));
			c.setValue(5, 6, 5, 6, 1.0 / (2.0 * g));
			
			return c;
		}
		
		/** {@inheritDoc} */
		@Override
		public IMatrix getActiveInternalVariablesTensor(IVector a) {
			
			/*
			 * Returns the 6 x 6 matrix
			 * 
			 * | exx exy  0  0 0   0   |
			 * | eyx eyy  0  0 0   0   |   
			 * |  0   0  ezz 0 0   0   | 
			 * |  0   0   0  0 0 kxz*Lf|    
			 * |  0   0   0  0 0 kyz*Lf|     
			 * |  0   0   0  0 0   0   | 
			 * 
			 * taking he values from the vector [exx exy eyx eyy ezz kxz*Lf kyz*Lf]
			 */
			
			IMatrix tn = new IMatrix(6, 6);
			
			tn.setElement(0, 0, a.getElement(0)); //exx
			tn.setElement(0, 1, a.getElement(1)); //exy
			tn.setElement(1, 0, a.getElement(2)); //eyx
			tn.setElement(1, 1, a.getElement(3)); //eyy
			tn.setElement(2, 2, a.getElement(4)); //ezz
			
			tn.setElement(3, 5, a.getElement(5)); //kxz Lf
			tn.setElement(4, 5, a.getElement(6)); //kyz Lf
			
			return tn;
		}
		
		/** {@inheritDoc} */
		@Override
		public IMatrix getActiveInternalVariablesTensor(IVector a, int n) {
			
			/*
			 * For n = 1, expands the vector [exx exy eyx eyy ezz] 
			 * to the 3x3 matrix
			 * 
			 * | exx exy  0   |
			 * | eyx eyy  0   |   
			 * |  0   0  ezz  |  
			 * 
			 * representing the strain tensor gamma.
			 * 
			 * For n = 2, expands the vector [kxz*Lf kyz*Lf]
			 * to the 3x3 matrix
			 * 
			 * |  0 0 kxz*Lf|    
			 * |  0 0 kyz*Lf|     
			 * |  0 0   0   | 
			 * 
			 * representing the micro-curvature tensor kappa.
			 */
			
			IMatrix tn = new IMatrix(3, 3);
			
			if (n == 1) {
				
				tn.setElement(0, 0, a.getElement(0)); //exx
				tn.setElement(0, 1, a.getElement(1)); //exy
				tn.setElement(1, 0, a.getElement(2)); //eyx
				tn.setElement(1, 1, a.getElement(3)); //eyy
				tn.setElement(2, 2, a.getElement(4)); //ezz
				
			} else if (n == 2) {
				
				tn.setElement(0, 2, a.getElement(0)); //kxz Lf
				tn.setElement(1, 2, a.getElement(1)); //kyz Lf
			}
			
			return tn;
		}

		/* (non-Javadoc)
		 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getInternalVariablesTensor(br.ufmg.dees.insane.util.linearAlgebra.IVector, br.ufmg.dees.insane.util.linearAlgebra.IMatrix)
		 */
		@Override
		public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
			
			return getActiveInternalVariablesTensor(a);
		}

		/** {@inheritDoc} */
		@Override
		public IVector getActiveDualInternalVariablesVector(IMatrix a) {
			IVector vec = new IVector(7);

			vec.setElement(0, a.getElement(0, 0)); //sxx
			vec.setElement(1, a.getElement(0, 1)); //sxy
			vec.setElement(2, a.getElement(1, 0)); //syx
			vec.setElement(3, a.getElement(1, 1)); //syy
			vec.setElement(4, a.getElement(2, 2)); //szz
			
			vec.setElement(5, a.getElement(3, 5)); //mxz Lf
			vec.setElement(6, a.getElement(4, 5)); //myz Lf
			
			return vec;
		}
		
		/** {@inheritDoc} */
		@Override
		public IMatrix reduceToMatrix(Tensor tn) {
			/*
			 * Reduce a fourth order tensor with dimension equal to 6
			 * to a 7 x 7 matrix
			 */
			IMatrix s = new IMatrix(7, 7);
			
			//gamma11
			s.setElement(0, 0, tn.getValue(1, 1, 1, 1));
//			s.setElement(0, 1, tn.getValue(1, 1, 1, 2));
//			s.setElement(0, 2, tn.getValue(1, 1, 2, 1));
			s.setElement(0, 3, tn.getValue(1, 1, 2, 2));
			s.setElement(0, 4, tn.getValue(1, 1, 3, 3));
//			s.setElement(0, 5, tn.getValue(1, 1, 4, 6));
//			s.setElement(0, 6, tn.getValue(1, 1, 5, 6));
			//gamma12
//			s.setElement(1, 0, tn.getValue(1, 2, 1, 1));
			s.setElement(1, 1, tn.getValue(1, 2, 1, 2));
			s.setElement(1, 2, tn.getValue(1, 2, 2, 1));
//			s.setElement(1, 3, tn.getValue(1, 2, 2, 2));
//			s.setElement(1, 4, tn.getValue(1, 2, 3, 3));
//			s.setElement(1, 5, tn.getValue(1, 2, 4, 6));
//			s.setElement(1, 6, tn.getValue(1, 2, 5, 6));
			//gamma21
//			s.setElement(2, 0, tn.getValue(2, 1, 1, 1));
			s.setElement(2, 1, tn.getValue(2, 1, 1, 2));
			s.setElement(2, 2, tn.getValue(2, 1, 2, 1));
//			s.setElement(2, 3, tn.getValue(2, 1, 2, 2));
//			s.setElement(2, 4, tn.getValue(2, 1, 3, 3));
//			s.setElement(2, 5, tn.getValue(2, 1, 4, 6));
//			s.setElement(2, 6, tn.getValue(2, 1, 5, 6));
			//gamma22
			s.setElement(3, 0, tn.getValue(2, 2, 1, 1));
//			s.setElement(3, 1, tn.getValue(2, 2, 1, 2));
//			s.setElement(3, 2, tn.getValue(2, 2, 2, 1));
			s.setElement(3, 3, tn.getValue(2, 2, 2, 2));
			s.setElement(3, 4, tn.getValue(2, 2, 3, 3));
//			s.setElement(3, 5, tn.getValue(2, 2, 4, 6));
//			s.setElement(3, 6, tn.getValue(2, 2, 5, 6));
			//gamma33
			s.setElement(4, 0, tn.getValue(3, 3, 1, 1));
			s.setElement(4, 1, tn.getValue(3, 3, 1, 2));
//			s.setElement(4, 2, tn.getValue(3, 3, 2, 1));
//			s.setElement(4, 3, tn.getValue(3, 3, 2, 2));
			s.setElement(4, 4, tn.getValue(3, 3, 3, 3));
//			s.setElement(4, 5, tn.getValue(3, 3, 4, 6));
//			s.setElement(4, 6, tn.getValue(3, 3, 5, 6));
			//kappa13
//			s.setElement(5, 0, tn.getValue(4, 6, 1, 1));
//			s.setElement(5, 1, tn.getValue(4, 6, 1, 2));
//			s.setElement(5, 2, tn.getValue(4, 6, 2, 1));
//			s.setElement(5, 3, tn.getValue(4, 6, 2, 2));
//			s.setElement(5, 4, tn.getValue(4, 6, 3, 3));
			s.setElement(5, 5, tn.getValue(4, 6, 4, 6));
//			s.setElement(5, 6, tn.getValue(4, 6, 5, 6));
			//kappa23
//			s.setElement(6, 0, tn.getValue(5, 6, 1, 1));
//			s.setElement(6, 1, tn.getValue(5, 6, 1, 2));
//			s.setElement(6, 2, tn.getValue(5, 6, 2, 1));
//			s.setElement(6, 3, tn.getValue(5, 6, 2, 2));
//			s.setElement(6, 4, tn.getValue(5, 6, 3, 3));
//			s.setElement(6, 5, tn.getValue(5, 6, 4, 6));
			s.setElement(6, 6, tn.getValue(5, 6, 5, 6));
			
			return s;
		}
		
		/** {@inheritDoc} */
		@Override
		public IVector getActiveInternalVariablesVector(IMatrix a) {
			
			/*
			 * Returns the vector [exx exy eyx eyy ezz kxz*Lf kyz*Lf] 
			 * taking the values from the 6 x 6 matrix
			 * 
			 * | exx exy  0  0 0   0   |
			 * | eyx eyy  0  0 0   0   |   
			 * |  0   0 ezz  0 0   0   | 
			 * |  0   0   0  0 0 kxz*Lf|    
			 * |  0   0   0  0 0 kyz*Lf|     
			 * |  0   0   0  0 0   0   | 
			 * 
			 */
			
			IVector vec = new IVector(7);
			
			vec.setElement(0, a.getElement(0, 0)); //exx
			vec.setElement(1, a.getElement(0, 1)); //exy
			vec.setElement(2, a.getElement(1, 0)); //eyx
			vec.setElement(3, a.getElement(1, 1)); //eyy
			vec.setElement(4, a.getElement(2, 2)); //ezz
			
			vec.setElement(5, a.getElement(3, 5)); //kxz Lf
			vec.setElement(6, a.getElement(4, 5)); //kyz Lf

			return vec;
		}
		
		/** {@inheritDoc} */
		@Override
		public IVector getActiveInternalVariablesVector(IMatrix a, int n) {
			
			/*
			 * For n = 1, returns the vector [exx exy eyx eyy ezz] 
			 * associated to the 3x3 matrix
			 * 
			 * | exx exy  0   |
			 * | eyx eyy  0   |   
			 * |  0   0  ezz  |  
			 * 
			 * representing the strain tensor gamma.
			 * 
			 * For n = 2, returns the vector [kxz*Lf kyz*Lf]
			 * associated to the 3x3 matrix
			 * 
			 * |  0 0 kxz*Lf|    
			 * |  0 0 kyz*Lf|     
			 * |  0 0   0   | 
			 * 
			 * representing the micro-curvature tensor kappa.
			 */
			
			IVector vec = null;
			
			if (n == 1) {
				
				vec = new IVector(5);
				
				vec.setElement(0, a.getElement(0, 0)); //exx
				vec.setElement(1, a.getElement(0, 1)); //exy
				vec.setElement(2, a.getElement(1, 0)); //eyx
				vec.setElement(3, a.getElement(1, 1)); //eyy
				
			} else if (n == 2) {
				
				vec = new IVector(2);
				
				vec.setElement(0, a.getElement(0, 2)); //kxz Lf
				vec.setElement(1, a.getElement(1, 2)); //kyz Lf
			}
			
			return vec;
		}

		/* (non-Javadoc)
		 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getStressTransformationMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix)
		 */
		@Override
		public IMatrix getStressTransformationMatrix(IMatrix eigenVectors) {
			
			IMatrix te = this.getStrainTransformationMatrix(eigenVectors);
			return te;
		}

		/* (non-Javadoc)
		 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getStrainTransformationMatrix(br.ufmg.dees.insane.util.linearAlgebra.IMatrix)
		 */
		@Override
		public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors) {

			/*
			 * Returns the strain transformation matrix [Te], an orthogonal matrix
			 * allowing the transformation of the generalized strain vector G from a global 
			 * system (x,y) to a local system (1,2), coincident with the 
			 * principal system of the strain tensor g (without micro-curvatures)
			 * 	
			 * 	{GL} = [Te] {GG} = {g11	g12	g21	g22	g33 k13	k23}^T = [Te] {gxx	gxy	gyx	gyy gzz	kxz	xyz}^T
			 * 
			 * The input is a matrix containing the eigenvectors of the strain 
			 * tensor g, ordered in lines
			 * 	
			 * 	|	ux	uy	uz	| 1st eigenvector
			 * 	|	vx	vy	vz	| 2nd eigenvector
			 * 	|	0	0	1	| 3rd eigenvector
			 * 
			 * The transformation matrix is represented in terms of eigenvectors components as
			 * 	
			 * 	|	ux*ux	ux*uy	uy*ux	uy*uy	0	0	0	|
			 * 	|	ux*vx	ux*vy	uy*vx	uy*vy	0	0	0	|
			 * 	|	ux*vx	uy*vx	ux*vy	uy*vy	0	0	0	|
			 * 	|	vx*vx	vx*vy	vy*vx	vy*vy	0	0	0	|
			 * 	|	  0		  0		  0		  0		1	0	0	|
			 * 	|	  0		  0		  0		  0		0	ux	uy	|
			 * 	|	  0		  0		  0		  0		0	vx	vy	|
			 * 
			 * or in terms of the rotation angle between the global and local systems as
			 * 
			 * 	| c*c	c*s		c*s		s*s		0	0	0	|
			 * 	|-c*s	c*c		-s*s	s*c		0	0	0	|
			 * 	|-c*s	-s*s	c*c		c*s		0	0	0	|
			 * 	| s*s	-c*s	-c*s	c*c		0	0	0	|
			 * 	|  0	  0		  0		 0		1	0	0	|
			 * 	|  0	  0		  0		 0		0	c	s	|
			 * 	|  0	  0		  0		 0		0	-s	c	|
			 * 
			 * where s and c represent, respectively, the sin and the cos of the 
			 * rotation angle.
			 */
			
			IMatrix te = new IMatrix(7, 7);
			
			//First Row
			te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
			te.setElement(0, 1, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));
			te.setElement(0, 2, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 0));
			te.setElement(0, 3, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
			
			//Second Row
			te.setElement(1, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
			te.setElement(1, 1, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1));
			te.setElement(1, 2, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 0));
			te.setElement(1, 3, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
			
			//Third Row
			te.setElement(2, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
			te.setElement(2, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 0));
			te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1));
			te.setElement(2, 3, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
			
			//Fourth Row
			te.setElement(3, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
			te.setElement(3, 1, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));
			te.setElement(3, 2, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 0));
			te.setElement(3, 3, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
			
			//Fifth Row
			te.setElement(4, 4, 1);
			
			//Sixth Row
			te.setElement(5, 5, eigenVectors.getElement(0, 0));
			te.setElement(5, 6, eigenVectors.getElement(0, 1));
			
			//Seventh Row
			te.setElement(6, 5, eigenVectors.getElement(1, 0));
			te.setElement(6, 6, eigenVectors.getElement(1, 1));
			
			return te;
		}
		
		/**
		 * Returns the transformation matrices of the strain vector and of the 
		 * micro-curvature vector of the micro-polar plane-strain theory, from 
		 * the global system to the local system, where the local system is 
		 * the principal system of the strain tensor gamma.
		 * @param eigenVectors the eigenvectors of the strain tensor gamma
		 * @param n the index of the first or the second transformation matrix
		 * @return the first or the second tranformation matrix
		 */
		public IMatrix getStrainTransformationMatrix(IMatrix eigenVectors, int n) {
			
			IMatrix te = null;
			switch (n) {
			case 1:
				te = new IMatrix(5, 5);
				
				//First Row
				te.setElement(0, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 0));
				te.setElement(0, 1, eigenVectors.getElement(0, 0) * eigenVectors.getElement(0, 1));
				te.setElement(0, 2, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 0));
				te.setElement(0, 3, eigenVectors.getElement(0, 1) * eigenVectors.getElement(0, 1));
				
				//Second Row
				te.setElement(1, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
				te.setElement(1, 1, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1));
				te.setElement(1, 2, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 0));
				te.setElement(1, 3, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
				
				//Third Row
				te.setElement(2, 0, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 0));
				te.setElement(2, 1, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 0));
				te.setElement(2, 2, eigenVectors.getElement(0, 0) * eigenVectors.getElement(1, 1));
				te.setElement(2, 3, eigenVectors.getElement(0, 1) * eigenVectors.getElement(1, 1));
				
				//Fourth Row
				te.setElement(3, 0, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 0));
				te.setElement(3, 1, eigenVectors.getElement(1, 0) * eigenVectors.getElement(1, 1));
				te.setElement(3, 2, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 0));
				te.setElement(3, 3, eigenVectors.getElement(1, 1) * eigenVectors.getElement(1, 1));
				
				//Fifth Row
				te.setElement(4, 4, 1);
				
				break;
			case 2:
				te = new IMatrix(2, 2);
				
				//First Row
				te.setElement(0, 0, eigenVectors.getElement(0, 0));
				te.setElement(0, 1, eigenVectors.getElement(0, 1));
				
				//Second Row
				te.setElement(1, 0, eigenVectors.getElement(1, 0));
				te.setElement(1, 1, eigenVectors.getElement(1, 1));
				break;
			default:
				break;
				
			}
			
			return te;
		}
		
		//------------------------------------------------------------------------
	
}
