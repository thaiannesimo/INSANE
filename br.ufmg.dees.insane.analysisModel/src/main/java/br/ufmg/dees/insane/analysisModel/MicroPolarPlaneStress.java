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

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.Tensor;

/**
 * A class representing an analysis model for a micro-polar continuum 
 * in a state of plane-stress.
 * 
 * @author Lapo Gori
 * @since March 2016
 */
public class MicroPolarPlaneStress extends MicroPolarPlane {

	

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs an analysis model for a micro-polar continuum in a state of plane-stress.
	 */
	public MicroPolarPlaneStress() {
		super();
	}
	
	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "PolarPlaneStress";
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 6;
	}

	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 6;
	}
	
	/** {@inheritDoc} */
	@Override
	public String[] getInternalVariablesLabels() {
//		String[] dLabels = {"\u03b3xx", "\u03b3xy", "\u03b3yx", "\u03b3yy", "\u03baxzLf", "\u03bayzLf"};
		String[] dLabels = {"Strain_gxx", "Strain_gxy", "Strain_gyx", "Strain_gyy", "Strain_gxzLf", "Strain_gyzLf"};
		return dLabels;
	}

	/** {@inheritDoc} */
	@Override
	public String[] getDualInternalVariablesLabels() {
//		String[] dLabels = {"\u03c3xx", "\u03c3xy", "\u03c3yx", "\u03c3yy", "\u03bcxz/Lf", "\u03bcyz/Lf"};
		String[] dLabels = {"Stress_Sxx", "Stress_Sxy", "Stress_Syx", "Stress_Syy", "Stress_Sxz/Lf", "Stress_Syz/Lf"};
		return dLabels;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
		int nNos = d.getNumCol();
		IMatrix dG = new IMatrix(2, d.getNumCol());
		IMatrix b = new IMatrix(6, (3 * nNos));
		IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
		dG.mul(j1, d);
		for (int i = 0; i < nNos; i++) {
			b.setElement(0, (3 * i), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 1), dG.getElement(0, i));
			b.setElement(1, ((3 * i) + 2), -n.getElement(i));
			b.setElement(2, (3 * i), dG.getElement(1, i));
			b.setElement(2, ((3 * i) + 2), n.getElement(i));
			b.setElement(3, ((3 * i) + 1), dG.getElement(1, i));
			b.setElement(4, ((3 * i) + 2), dG.getElement(0, i));
			b.setElement(5, ((3 * i) + 2), dG.getElement(1, i));
		}
		return b;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
		double lf = p.getElement(3, 0);
		int nNos = (e.getNumCol()) / 3;
		for (int i = 0; i < nNos; i++) {
			e.setElement(4, ((3 * i) + 2), lf * (e.getElement(4, ((3 * i) + 2))));
			e.setElement(5, ((3 * i) + 2), lf * (e.getElement(5, ((3 * i) + 2))));
		}
		return e;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {
		IMatrix d = new IMatrix(6, 6);
		double g = e.getElement(3, 3);
		double elast = e.getElement(0, 0);
		double ni = e.getElement(0, 1);
		double alpha = e.getElement(3, 1);
		d.setElement(0, 0, (elast / (1.0 - ni * ni)));
		d.setElement(0, 3, (elast * ni / (1.0 - ni * ni)));
		d.setElement(1, 1, g + alpha);
		d.setElement(1, 2, g - alpha);
		d.setElement(2, 1, g - alpha);
		d.setElement(2, 2, g + alpha);
		d.setElement(3, 0, (elast * ni / (1.0 - ni * ni)));
		d.setElement(3, 3, (elast / (1.0 - ni * ni)));       
		d.setElement(4, 4, 2.0 * g);
		d.setElement(5, 5, 2.0 * g);        
		return d;
	}
	
	//////////////////////////////////////////////////////////////////////////////////////
	/*
	 *  Methods that guarantee the communication with the constitutive models framework
	 */
	//////////////////////////////////////////////////////////////////////////////////////
	
	//Constitutive Operators
	
	/** {@inheritDoc} */
	@Override
	public Tensor getGeneralizedDualInternalVariablesOperatorTensor(IMatrix e) {
		
		/*
		 * Returns the fourth-order tensor with dimension 6 that performs
		 * the operation
		 * 
		 * | sxx sxy 0 0 0   0   |	   | exx exy  0  0 0   0   |
		 * | syx syy 0 0 0   0   |     | eyx eyy  0  0 0   0   | 
		 * |  0   0  0 0 0   0   | = E |  0   0  ezz 0 0   0   |
		 * |  0   0  0 0 0 mxz/Lf|     |  0   0   0  0 0 kxz*Lf|
		 * |  0   0  0 0 0 myz/Lf|     |  0   0   0  0 0 kyz*Lf|
		 * |  0   0  0 0 0   0   |     |  0   0   0  0 0   0   |
		 * 
		 * The only non-zero components of this tensor are:
		 * E1111 = E/(1-v^2)
		 * E1122 = Ev/(1-v^2)
		 * E2211 = Ev/(1-v^2)
		 * E2222 = E/(1-v^2)
		 * E1212 = G + a
		 * E1221 = G - a
		 * E2112 = G - a
		 * E2121 = G + a
		 * E4646 = 2G
		 * E5656 = 2G
		 */
		
		Tensor s = new Tensor(4, 6);
		
		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double a = e.getElement(3, 1);
		
		double k = el / (1.0 - v * v);
		
		s.setValue(1, 1, 1, 1, k);
		s.setValue(1, 1, 2, 2, k * v);
		s.setValue(2, 2, 1, 1, k * v);
		s.setValue(2, 2, 2, 2, k);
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
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) { 
		
		return this.getGeneralizedDualInternalVariablesOperatorTensor(e);
		
	}

	/** {@inheritDoc} */
	@Override
	public Tensor getGeneralizedDualInternalVariablesOperatorTensor(IMatrix e, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedComplianceTensor(IMatrix e) {
		
		/*
		 * Returns the compliance matrix
		 * 
		 * |   exx  |   | 1/E	    0            0       -v/E     0      0   |
		 * |   exy  | 	|  0	(G+a)/4Ga	-(G-a)/4Ga	   0      0      0   |
		 * |   eyx  | = |  0   -(G-a)/4Ga	(G+a)/4Ga	   0  	  0		 0   |
		 * |   eyy  | 	|-v/E	    0            0        1/E     0		 0   |
		 * | kxz Lf |	|  0	    0 			 0		   0	1/2G     0   |
		 * | kyz Lf |	|  0	    0 			 0		   0	  0		1/2G |
		 * 
		 */
		IMatrix c = new IMatrix(6, 6);
		
		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double a = e.getElement(3, 1);
		
		double k = 1.0 / el;
		
		c.setElement(0, 0, k);
		c.setElement(0, 3, -v * k);
		c.setElement(1, 1, (g + a) / (4.0 * g * a));
		c.setElement(1, 2, -(g - a) / (4.0 * g * a));
		c.setElement(2, 1, -(g - a) / (4.0 * g * a));
		c.setElement(2, 2, (g + a) / (4.0 * g * a));
		c.setElement(3, 0, -v * k);
		c.setElement(3, 3, k);
		c.setElement(4, 4, 1.0 / (2.0 * g));
		c.setElement(5, 5, 1.0 / (2.0 * g));

		return c;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getCompliance(IMatrix e) {
		
		return this.getGeneralizedComplianceTensor(e);
		
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedComplianceTensor(IMatrix e, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	//Tensors and Vectors of Internal Variables
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedActiveInternalVariablesTensor(IVector a) {
		
		/*
		 * Returns the 6 x 6 matrix
		 * 
		 * | exx exy  0  0 0   0   |
		 * | eyx eyy  0  0 0   0   |   
		 * |  0   0   0  0 0   0   | 
		 * |  0   0   0  0 0 kxz*Lf|    
		 * |  0   0   0  0 0 kyz*Lf|     
		 * |  0   0   0  0 0   0   | 
		 * 
		 * taking he values from the vector [exx exy eyx eyy kxz*Lf kyz*Lf]
		 */
		
		IMatrix tn = new IMatrix(6, 6);
		
		tn.setElement(0, 0, a.getElement(0)); //exx
		tn.setElement(0, 1, a.getElement(1)); //exy
		tn.setElement(1, 0, a.getElement(2)); //eyx
		tn.setElement(1, 1, a.getElement(3)); //eyy
		
		tn.setElement(3, 5, a.getElement(4)); //kxz Lf
		tn.setElement(4, 5, a.getElement(5)); //kyz Lf
		
		return tn;
		
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedActiveInternalVariablesTensor(IVector a, int n) {
		
		/*
		 * For n = 1, expands the vector [exx exy eyx eyy] 
		 * to the 3x3 matrix
		 * 
		 * | exx exy  0   |
		 * | eyx eyy  0   |   
		 * |  0   0   0   |  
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
			
		} else if (n == 2) {
			
			tn.setElement(0, 2, a.getElement(0)); //kxz Lf
			tn.setElement(1, 2, a.getElement(1)); //kyz Lf
		}
		
		return tn;
		
	}

	@Override
	public IVector getGeneralizedActiveInternalVariablesVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizedActiveInternalVariablesVector(IMatrix a, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getGeneralizedInternalVariablesTensor(IVector a, IMatrix b) {
		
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
		 * taking he values from the vector [exx exy eyx eyy kxz*Lf kyz*Lf], where 
		 * the term ezz is calculated as "v * (exx + eyy) / (v - 1)"
		 */
		
		IMatrix tn = new IMatrix(6, 6);
		
		tn.setElement(0, 0, a.getElement(0)); //exx
		tn.setElement(0, 1, a.getElement(1)); //exy
		tn.setElement(1, 0, a.getElement(2)); //eyx
		tn.setElement(1, 1, a.getElement(3)); //eyy
		
		double poisson = b.getElement(0, 1);
		double aux = poisson * (a.getElement(0) + a.getElement(3)) / (poisson - 1.0);
		tn.setElement(2, 2, aux); //ezz
		
		tn.setElement(3, 5, a.getElement(4)); //kxz Lf
		tn.setElement(4, 5, a.getElement(5)); //kyz Lf
		
		return tn;
		
	}

	@Override
	public IMatrix getGeneralizedInternalVariablesTensor(IVector a, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizedInternalVariablesVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizedInternalVariablesVector(IMatrix a, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getGeneralizedActiveDualInternalVariablesTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getGeneralizedActiveDualInternalVariablesTensor(IVector a,
			int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizedActiveDualInternalVariablesVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizedActiveDualInternalVariablesVector(IMatrix a,
			int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getGeneralizedDualInternalVariablesTensor(IVector a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getGeneralizedDualInternalVariablesTensor(IVector a, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizedDualInternalVariablesVector(IMatrix a) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getGeneralizeDualInternalVariablesVector(IMatrix a, int n) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix reduceToMatrix(Tensor tn, int n) {
		// TODO Auto-generated method stub
		return null;
	}



}
