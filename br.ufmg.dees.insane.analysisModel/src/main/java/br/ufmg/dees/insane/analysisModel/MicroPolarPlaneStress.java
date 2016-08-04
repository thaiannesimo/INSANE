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
package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.Tensor;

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
		return "MicroPolarPlaneStress";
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
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e) {
		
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
	public Tensor getDualInternalVariablesOperatorTensor(IMatrix e, int n) {
		
		/*
		 * For n = 1 returns the fourth-order tensor A with dimension 3 
		 * that performs the operation
		 * 
		 * | sxx sxy 0  |	   | exx exy  0  |
		 * | syx syy 0  |  = A | eyx eyy  0  | 
		 * |  0   0  0  |      |  0   0  ezz |
		 * 
		 * with non-zero components
		 * 
		 * A1111 = E/(1-v^2)
		 * A1122 = Ev/(1-v^2)
		 * A2211 = Ev/(1-v^2)
		 * A2222 = E/(1-v^2)
		 * A1212 = G + a
		 * A1221 = G - a
		 * A2112 = G - a
		 * A2121 = G + a
		 * 
		 * For n = 2 returns the fourth-order tensor C with dimension 3 
		 * that performs the operation
		 * 
		 * |  0 0 mxz/Lf|       |  0  0 kxz*Lf|
		 * |  0 0 myz/Lf|  = C  |  0  0 kyz*Lf|
		 * |  0 0   0   |       |  0  0   0   |
		 * 
		 * with non-zero components
		 * 
		 * C1313 = 2G
		 * C2323 = 2G
		 */
		
		Tensor tn = new Tensor(4, 3);
		
		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double a = e.getElement(3, 1);
		
		double k = el / (1.0 - v * v);
		
		switch (n) {
		case 1:
			tn.setValue(1, 1, 1, 1, k);
			tn.setValue(1, 1, 2, 2, k * v);
			tn.setValue(2, 2, 1, 1, k * v);
			tn.setValue(2, 2, 2, 2, k);
			tn.setValue(1, 2, 1, 2, g + a);
			tn.setValue(1, 2, 2, 1, g - a);
			tn.setValue(2, 1, 1, 2, g - a);
			tn.setValue(2, 1, 2, 1, g + a);			
			break;
			
		case 2:
			tn.setValue(1, 3, 1, 3, 2.0 * g);
			tn.setValue(2, 3, 2, 3, 2.0 * g);
			break;

		default:
			break;
		}
	
		return tn;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCompliance(IMatrix e) {
		
		/*
		 * Returns the compliance matrix
		 * 
		 * |   exx  |   | 1/E	    0            0       -v/E     0      0   |  |   sxx   |
		 * |   exy  | 	|  0	(G+a)/4Ga	-(G-a)/4Ga	   0      0      0   |  |   sxy   |
		 * |   eyx  | = |  0   -(G-a)/4Ga	(G+a)/4Ga	   0  	  0		 0   |  |   syx   |
		 * |   eyy  | 	|-v/E	    0            0        1/E     0		 0   |  |   syy   |
		 * | kxz Lf |	|  0	    0 			 0		   0	1/2G     0   |  | mxz/Lf  |
		 * | kyz Lf |	|  0	    0 			 0		   0	  0		1/2G |  | myz/Lf  |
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
	public IMatrix getCompliance(IMatrix e, int n) {
		
		/*
		 * For n = 1, returns the compliance matrix
		 * 
		 * |   exx  |   | 1/E	    0            0       -v/E    |  |   sxx   |
		 * |   exy  | 	|  0	(G+a)/4Ga	-(G-a)/4Ga	   0     |  |   sxy   |
		 * |   eyx  | = |  0   -(G-a)/4Ga	(G+a)/4Ga	   0     |  |   syx   |
		 * |   eyy  | 	|-v/E	    0            0        1/E    |  |   syy   |
		 * 
		 * For n = 2, returns the compliance matrix
		 * 
		 * | kxz Lf |	| 	1/2G     0   |  | mxz/Lf  |
		 * | kyz Lf |	| 	  0		1/2G |  | myz/Lf  | 
		 */
		
		IMatrix c;
		
		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double a = e.getElement(3, 1);
		
		double k = 1.0 / el;
		
		switch (n) {
		case 1:
			c = new IMatrix(4, 4);
			c.setElement(0, 0, k);
			c.setElement(0, 3, -v * k);
			c.setElement(1, 1, (g + a) / (4.0 * g * a));
			c.setElement(1, 2, -(g - a) / (4.0 * g * a));
			c.setElement(2, 1, -(g - a) / (4.0 * g * a));
			c.setElement(2, 2, (g + a) / (4.0 * g * a));
			c.setElement(3, 0, -v * k);
			c.setElement(3, 3, k);
			break;
			
		case 2:
			c = new IMatrix(2, 2);
			c.setElement(0, 0, 1.0 / (2.0 * g));
			c.setElement(1, 1, 1.0 / (2.0 * g));
			break;

		default:
			break;
		}
		
		return null;
	}

	
	
	
	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getComplianceTensor(br.ufmg.dees.insane.util.linearAlgebra.IMatrix)
	 */
	@Override
	public Tensor getComplianceTensor(IMatrix e) {
		/*
		 * Returns the compliance tensor, e.i. the tensor that 
		 * performs the operation
		 * 
		 * | exx exy  0  0 0   0   |	 | sxx sxy 0 0 0   0   |
		 * | eyx eyy  0  0 0   0   |     | syx syy 0 0 0   0   |
		 * |  0   0  ezz 0 0   0   | = C |  0   0  0 0 0   0   |
		 * |  0   0   0  0 0 kxz*Lf|     |  0   0  0 0 0 mxz/Lf|
		 * |  0   0   0  0 0 kyz*Lf|     |  0   0  0 0 0 myz/Lf|
		 * |  0   0   0  0 0   0   |     |  0   0  0 0 0   0   |
		 * 
		 * The only non-zero components of this tensor are
		 * C1111 = 1/E
		 * C1122 = -v/E
		 * C2211 = -v/E
		 * C2222 = 1/E
		 * C1212 = (G + a)/(4Ga)
		 * C1221 = - (G - a)/(4Ga)
		 * C2112 = - (G - a)/(4Ga)
		 * C2121 = (G + a)/(4Ga)
		 * C4646 = 1/(2G)
		 * C5656 = 1/(2G)
		 * 
		 * See if ezz must be considered
		 * C3311 = -v/E ???
		 * C3322 = -v/E ???
		 */
		
		Tensor c = new Tensor(4, 6);
		
		double el = e.getElement(0, 0);
		double v = e.getElement(0, 1);
		double g = e.getElement(3, 3);
		double a = e.getElement(3, 1);
		
		double k = 1.0 / el;
		
		c.setValue(1, 1, 1, 1, k);
		c.setValue(1, 1, 2, 2, -k * v);
		c.setValue(2, 2, 1, 1, -k * v);
		c.setValue(2, 2, 2, 2, k);
		c.setValue(1, 2, 1, 2, (g + a) / (4.0 * g * a));
		c.setValue(1, 2, 2, 1, -(g - a) / (4.0 * g * a));
		c.setValue(2, 1, 1, 2, -(g - a) / (4.0 * g * a));
		c.setValue(2, 1, 2, 1, (g + a) / (4.0 * g * a));
		c.setValue(4, 6, 4, 6, 1.0 / (2.0 * g));
		c.setValue(5, 6, 5, 6, 1.0 / (2.0 * g));
		
		//c.setValue(3, 3, 1, 1, -k * v); //???
		//c.setValue(3, 3, 2, 2, -k * v); //???
		
		return c;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.GeneralizedContinuum#getComplianceTensor(br.ufmg.dees.insane.util.linearAlgebra.IMatrix, int)
	 */
	@Override
	public IMatrix getComplianceTensor(IMatrix e, int n) {
		throw new UnsupportedOperationException("Operation not supported");
	}

	//Tensors and Vectors of Internal Variables
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getActiveInternalVariablesTensor(IVector a) {
		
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
	public IMatrix getActiveInternalVariablesTensor(IVector a, int n) {
		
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

	/** {@inheritDoc} */
	@Override
	public IVector getActiveInternalVariablesVector(IMatrix a) {
		
		/*
		 * Returns the vector [exx exy eyx eyy kxz*Lf kyz*Lf] 
		 * taking the values from the 6 x 6 matrix
		 * 
		 * | exx exy  0  0 0   0   |
		 * | eyx eyy  0  0 0   0   |   
		 * |  0   0   0  0 0   0   | 
		 * |  0   0   0  0 0 kxz*Lf|    
		 * |  0   0   0  0 0 kyz*Lf|     
		 * |  0   0   0  0 0   0   | 
		 * 
		 */
		
		IVector vec = new IVector(6);
		
		vec.setElement(0, a.getElement(0, 0)); //exx
		vec.setElement(1, a.getElement(0, 1)); //exy
		vec.setElement(2, a.getElement(1, 0)); //eyx
		vec.setElement(3, a.getElement(1, 1)); //eyy
		
		vec.setElement(4, a.getElement(3, 5)); //kxz Lf
		vec.setElement(5, a.getElement(4, 5)); //kyz Lf

		return vec;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getActiveInternalVariablesVector(IMatrix a, int n) {
		/*
		 * For n = 1, returns the vector [exx exy eyx eyy] 
		 * associated to the 3x3 matrix
		 * 
		 * | exx exy  0   |
		 * | eyx eyy  0   |   
		 * |  0   0   0   |  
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
			
			vec = new IVector(4);
			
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

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b) {
		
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

	/** {@inheritDoc} */
	@Override
	public IMatrix getInternalVariablesTensor(IVector a, IMatrix b, int n) {
		
		/*
		 * For n = 1, returns the 3 x 3 matrix
		 * 
		 * | exx exy  0   |
		 * | eyx eyy  0   |   
		 * |  0   0  ezz  | 
		 * 
		 * taking he values from the vector [exx exy eyx eyy kxz*Lf kyz*Lf], where 
		 * the term ezz is calculated as "v * (exx + eyy) / (v - 1)"
		 * 
		 * For n = 2, returns the 3 x 3 matrix
		 * 
		 * |  0 0 kxz*Lf|    
		 * |  0 0 kyz*Lf|     
		 * |  0 0   0   | 
		 * 
		 * taking he values from the vector [exx exy eyx eyy kxz*Lf kyz*Lf].
		 */
		
		IMatrix tn = new IMatrix(3, 3);
		
		switch (n) {
		case 1:
			tn.setElement(0, 0, a.getElement(0)); //exx
			tn.setElement(0, 1, a.getElement(1)); //exy
			tn.setElement(1, 0, a.getElement(2)); //eyx
			tn.setElement(1, 1, a.getElement(3)); //eyy
			
			double poisson = b.getElement(0, 1);
			double aux = poisson * (a.getElement(0) + a.getElement(3)) / (poisson - 1.0);
			tn.setElement(2, 2, aux); //ezz
			break;

		case 2:
			tn.setElement(0, 2, a.getElement(4)); //kxz Lf
			tn.setElement(1, 2, a.getElement(5)); //kyz Lf
			break;
			
		default:
			break;
		}
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getActiveDualInternalVariablesVector(IMatrix a) {
		
		/*
		 * Returns the vector [sxx sxy syx syy mxz/Lf myz/Lf] 
		 * taking the values from the 6 x 6 matrix
		 * 
		 * | sxx sxy  0  0 0   0   |
		 * | syx syy  0  0 0   0   |   
		 * |  0   0   0  0 0   0   | 
		 * |  0   0   0  0 0 mxz/Lf|    
		 * |  0   0   0  0 0 myz/Lf|     
		 * |  0   0   0  0 0   0   | 
		 * 
		 */
		
		IVector vec = new IVector(6);

		vec.setElement(0, a.getElement(0, 0)); //sxx
		vec.setElement(1, a.getElement(0, 1)); //sxy
		vec.setElement(2, a.getElement(1, 0)); //syx
		vec.setElement(3, a.getElement(1, 1)); //syy
		
		vec.setElement(4, a.getElement(3, 5)); //mxz Lf
		vec.setElement(5, a.getElement(4, 5)); //myz Lf
		
		return vec;
	}


	/** {@inheritDoc} */
	@Override
	public IMatrix reduceToMatrix(Tensor tn) {
		/*
		 * Reduce a fourth order tensor with dimension equal to 6
		 * to a 6 x 6 matrix, compatible with the format
		 * 
		 * |  sxx   |          |  exx   |
		 * |  sxy   |		   |  exy   |	
		 * |  syx   | = Matrix |  eyx   |
		 * |  syy   |          |  eyy   | 
		 * | mxz/Lf |          | kxz*Lf |
		 * | myz/Lf |          | kxz*Lf |
		 */
		
		IMatrix s = new IMatrix(6, 6);
		
		//sxx
		s.setElement(0, 0, tn.getValue(1, 1, 1, 1));
		s.setElement(0, 1, tn.getValue(1, 1, 1, 2));
		s.setElement(0, 2, tn.getValue(1, 1, 2, 1));
		s.setElement(0, 3, tn.getValue(1, 1, 2, 2));
		s.setElement(0, 4, tn.getValue(1, 1, 4, 6));
		s.setElement(0, 5, tn.getValue(1, 1, 5, 6));
		
		//sxy
		s.setElement(1, 0, tn.getValue(1, 2, 1, 1));
		s.setElement(1, 1, tn.getValue(1, 2, 1, 2));
		s.setElement(1, 2, tn.getValue(1, 2, 2, 1));
		s.setElement(1, 3, tn.getValue(1, 2, 2, 2));
		s.setElement(1, 4, tn.getValue(1, 2, 4, 6));
		s.setElement(1, 5, tn.getValue(1, 2, 5, 6));
		
		//syx
		s.setElement(2, 0, tn.getValue(2, 1, 1, 1));
		s.setElement(2, 1, tn.getValue(2, 1, 1, 2));
		s.setElement(2, 2, tn.getValue(2, 1, 2, 1));
		s.setElement(2, 3, tn.getValue(2, 1, 2, 2));
		s.setElement(2, 4, tn.getValue(2, 1, 4, 6));
		s.setElement(2, 5, tn.getValue(2, 1, 5, 6));
		
		//syy
		s.setElement(3, 0, tn.getValue(2, 2, 1, 1));
		s.setElement(3, 1, tn.getValue(2, 2, 1, 2));
		s.setElement(3, 2, tn.getValue(2, 2, 2, 1));
		s.setElement(3, 3, tn.getValue(2, 2, 2, 2));
		s.setElement(3, 4, tn.getValue(2, 2, 4, 6));
		s.setElement(3, 5, tn.getValue(2, 2, 5, 6));
		
		//mxz
		s.setElement(4, 0, tn.getValue(4, 6, 1, 1));
		s.setElement(4, 1, tn.getValue(4, 6, 1, 2));
		s.setElement(4, 2, tn.getValue(4, 6, 2, 1));
		s.setElement(4, 3, tn.getValue(4, 6, 2, 2));
		s.setElement(4, 4, tn.getValue(4, 6, 4, 6));
		s.setElement(4, 5, tn.getValue(4, 6, 5, 6));
		
		//myz
		s.setElement(5, 0, tn.getValue(5, 6, 1, 1));
		s.setElement(5, 1, tn.getValue(5, 6, 1, 2));
		s.setElement(5, 2, tn.getValue(5, 6, 2, 1));
		s.setElement(5, 3, tn.getValue(5, 6, 2, 2));
		s.setElement(5, 4, tn.getValue(5, 6, 4, 6));
		s.setElement(5, 5, tn.getValue(5, 6, 5, 6));
		
		return s;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix reduceToMatrix(Tensor tn, int n) {
		
		//TODO
		throw new UnsupportedOperationException("Operation not supported");
	}

	
	
	//////////////////////////////////////////////////////////////////////////////////////
	/*
	 *  Transformation Matrices
	 */
	//////////////////////////////////////////////////////////////////////////////////////
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors) {
		
		/*
		 * For a micro-polar continuum, the stress and strain transformation 
		 * matrices coincides.
		 */
		
		IMatrix te = this.getGeneralizedStrainTransformationMatrix(rotationVectors);
		return te;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedStressTransformationMatrix(IMatrix rotationVectors, int n) {
		
		/*
		 * For a micro-polar continuum, the stress and strain transformation 
		 * matrices coincides.
		 */
		
		IMatrix te = this.getGeneralizedStrainTransformationMatrix(rotationVectors, n);
		return te;
	}


	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors) {

		/*
		 * Returns the strain transformation matrix [Te], an orthogonal 6 x 6 matrix 
		 * allowing the transformation of the generalized strain vector Gamma from a 
		 * global system (x,y) to a local system (1,2)
		 * 
		 * {GL} = [Te] {GG} = {g11	g12	g21	g22	k13	k23}^T = [Te] {gxx	gxy	gyx	gyy	kxz	xyz}^T
		 * 
		 * If there is a single local system, common to both the micro-deformation and 
		 * micro-curvatures components, rotationVectors is a 3 x 3 matrix containing the 
		 * three directors of the local system expressed in the global one (e.g., 
		 * the three eigenvectors of the symmetric part of the micro-deformation tensor), 
		 * ordered in lines
		 * 
		 * 	|	ux	uy	uz	| 1st director (axis 1)
		 * 	|	vx	vy	vz	| 2nd director (axis 2)
		 * 	|	0	0	1	| 3rd director (axis 3)
		 * 
		 * In case of multiple local system (i.e., one for the micro-deformation tensor and 
		 * the other for the micro-curvature tensor), rotationVectors is a 6 x 6 diagonal 
		 * block matrix; each block containing the three directors of the correspondent local 
		 * system (this case should be only used in case of constitutive models with UNCOUPLED 
		 * loading functions)
		 * 
		 * 	|	u1x	u1y	u1z	 0  0   0   | 1st director of the system 1 (axis 1)
		 * 	|	v1x	v1y	v1z	 0  0   0   | 2nd director of the system 1 (axis 2)
		 * 	|	0	0	1	 0  0   0   | 3rd director of the system 1 (axis 3)
		 * 	|	0   0   0   u2x	u2y	u2z	| 1st director of the system 2 (axis 1)
		 * 	|	0   0   0   v2x	v2y	v2z	| 2nd director of the system 2 (axis 2)
		 * 	|	0   0   0    0	0	1	| 3rd director of the system 2 (axis 3)
		 * 
		 * In the more general case of two local systems, the transformation 
		 * matrix is represented in terms of directors components as
		 * 	
		 * 	|	u1x*u1x	u1x*u1y	u1y*u1x	u1y*u1y	0	0	|
		 * 	|	u1x*v1x	u1x*v1y	u1y*v1x	u1y*v1y	0	0	|
		 * 	|	u1x*v1x	u1y*v1x	u1x*v1y	u1y*v1y	0	0	|
		 * 	|	v1x*v1x	v1x*v1y	v1y*v1x	v1y*v1y	0	0	|
		 * 	|	  0		  0		  0		  0		u2x	u2y	|
		 * 	|	  0		  0		  0		  0		v2x	v2y	|
		 * 
		 * or in terms of the rotation angle between the global and local systems as
		 * 
		 * 	| c1*c1	c1*s1	c1*s1	s1*s1	0	0	|
		 * 	|-c1*s1	c1*c1	-s1*s1	s1*c1	0	0	|
		 * 	|-c1*s1	-s1*s1	c1*c1	c1*s1	0	0	|
		 * 	| s1*s1	-c1*s1	-c1*s1	c1*c1	0	0	|
		 * 	|  0	  0		  0		 0		c2	s2	|
		 * 	|  0	  0		  0		 0		-s2	c2	|
		 * 
		 * where s and c represent, respectively, the sin and the cos of the 
		 * rotation angle.
		 * 
		 */
		
		IMatrix te = new IMatrix(6, 6);
		
		int n = rotationVectors.getNumCol();
		
		switch (n) {
		case 3:
			//First Row
			te.setElement(0, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(0, 0));
			te.setElement(0, 1, rotationVectors.getElement(0, 0) * rotationVectors.getElement(0, 1));
			te.setElement(0, 2, rotationVectors.getElement(0, 1) * rotationVectors.getElement(0, 0));
			te.setElement(0, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(0, 1));
			
			//Second Row
			te.setElement(1, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 0));
			te.setElement(1, 1, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 1));
			te.setElement(1, 2, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 0));
			te.setElement(1, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 1));
			
			//Third Row
			te.setElement(2, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 0));
			te.setElement(2, 1, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 0));
			te.setElement(2, 2, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 1));
			te.setElement(2, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 1));
			
			//Fourth Row
			te.setElement(3, 0, rotationVectors.getElement(1, 0) * rotationVectors.getElement(1, 0));
			te.setElement(3, 1, rotationVectors.getElement(1, 0) * rotationVectors.getElement(1, 1));
			te.setElement(3, 2, rotationVectors.getElement(1, 1) * rotationVectors.getElement(1, 0));
			te.setElement(3, 3, rotationVectors.getElement(1, 1) * rotationVectors.getElement(1, 1));
			
			//Fifth Row
			te.setElement(4, 4, rotationVectors.getElement(0, 0));
			te.setElement(4, 5, rotationVectors.getElement(0, 1));
			
			//Sixth Row
			te.setElement(5, 4, rotationVectors.getElement(1, 0));
			te.setElement(5, 5, rotationVectors.getElement(1, 1));
			break;
			
		case 6:
			//First Row
			te.setElement(0, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(0, 0));
			te.setElement(0, 1, rotationVectors.getElement(0, 0) * rotationVectors.getElement(0, 1));
			te.setElement(0, 2, rotationVectors.getElement(0, 1) * rotationVectors.getElement(0, 0));
			te.setElement(0, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(0, 1));
			
			//Second Row
			te.setElement(1, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 0));
			te.setElement(1, 1, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 1));
			te.setElement(1, 2, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 0));
			te.setElement(1, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 1));
			
			//Third Row
			te.setElement(2, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 0));
			te.setElement(2, 1, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 0));
			te.setElement(2, 2, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 1));
			te.setElement(2, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 1));
			
			//Fourth Row
			te.setElement(3, 0, rotationVectors.getElement(1, 0) * rotationVectors.getElement(1, 0));
			te.setElement(3, 1, rotationVectors.getElement(1, 0) * rotationVectors.getElement(1, 1));
			te.setElement(3, 2, rotationVectors.getElement(1, 1) * rotationVectors.getElement(1, 0));
			te.setElement(3, 3, rotationVectors.getElement(1, 1) * rotationVectors.getElement(1, 1));
			
			//Fifth Row
			te.setElement(4, 4, rotationVectors.getElement(3, 3));
			te.setElement(4, 5, rotationVectors.getElement(3, 4));
			
			//Sixth Row
			te.setElement(5, 4, rotationVectors.getElement(4, 3));
			te.setElement(5, 5, rotationVectors.getElement(4, 4));
			break;

		default:
			break;
		}
		
		return te;
	}
	
	/** {@inheritDoc} */
	@Override
	public IMatrix getGeneralizedStrainTransformationMatrix(IMatrix rotationVectors, int n) {
		
		/*
		 * Returns the transformation matrix of the micro-strain vector or the one 
		 * of the micro-curvature vector, from a global system to a local one.
		 * The matrix rotationVectors is a 3 x 3 matrix, containing the three directors 
		 * of the local system expressed in the global one, organized in lines 
		 * 
		 *  |	ux	uy	uz	| 1st director (axis 1)
		 * 	|	vx	vy	vz	| 2nd director (axis 2)
		 * 	|	0	0	1	| 3rd director (axis 3)
		 * 
		 * For n = 1, the transformation matrix of the micro-strain vector is 
		 * returned, a 4 x 4 matrix
		 * 
		 * 	|	ux*ux	ux*uy	uy*ux	uy*uy	|
		 * 	|	ux*vx	ux*vy	uy*vx	uy*vy	|
		 * 	|	ux*vx	uy*vx	ux*vy	uy*vy	|
		 * 	|	vx*vx	vx*vy	vy*vx	vy*vy	|
		 * 
		 * For n = 2, the trnasformation matrix of the micro-curvature vector 
		 * is returned, a 2 x 2 matrix
		 * 
		 * 	| u2x	u2y	|
		 * 	| v2x	v2y	|
		 * 
		 */
		IMatrix te = null;
		
		switch (n) {
		case 1:
			te = new IMatrix(4, 4);
			
			//First Row
			te.setElement(0, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(0, 0));
			te.setElement(0, 1, rotationVectors.getElement(0, 0) * rotationVectors.getElement(0, 1));
			te.setElement(0, 2, rotationVectors.getElement(0, 1) * rotationVectors.getElement(0, 0));
			te.setElement(0, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(0, 1));
			
			//Second Row
			te.setElement(1, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 0));
			te.setElement(1, 1, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 1));
			te.setElement(1, 2, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 0));
			te.setElement(1, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 1));
			
			//Third Row
			te.setElement(2, 0, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 0));
			te.setElement(2, 1, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 0));
			te.setElement(2, 2, rotationVectors.getElement(0, 0) * rotationVectors.getElement(1, 1));
			te.setElement(2, 3, rotationVectors.getElement(0, 1) * rotationVectors.getElement(1, 1));
			
			//Fourth Row
			te.setElement(3, 0, rotationVectors.getElement(1, 0) * rotationVectors.getElement(1, 0));
			te.setElement(3, 1, rotationVectors.getElement(1, 0) * rotationVectors.getElement(1, 1));
			te.setElement(3, 2, rotationVectors.getElement(1, 1) * rotationVectors.getElement(1, 0));
			te.setElement(3, 3, rotationVectors.getElement(1, 1) * rotationVectors.getElement(1, 1));
			break;
		case 2:
			te = new IMatrix(2, 2);
			
			//First Row
			te.setElement(0, 0, rotationVectors.getElement(0, 0));
			te.setElement(0, 1, rotationVectors.getElement(0, 1));
			
			//Second Row
			te.setElement(1, 0, rotationVectors.getElement(1, 0));
			te.setElement(1, 1, rotationVectors.getElement(1, 1));
			break;
			
		default:
			break;
			
		}
		
		return te;
	}

	/* (non-Javadoc)
	 * @see br.ufmg.dees.insane.analysisModel.AnalysisModel#getBulkModulus(double, double)
	 */
	@Override
	public double getBulkModulus(double elasticity, double poisson) {
		double k = elasticity / 3.0 / (1.0 - poisson);
		return k;
	}
	
	/**
	 * Returns the volumetric projector for the plane-stress case.
	 * 
	 * Pv_ijkl = 1/2 id_ij id_kl 
	 * 
	 * @return The volumetric projector for the plane-stress case
	 */
	public Tensor getVolumetricProjector() {
		
		Tensor id = new Tensor(2, 3);
		id.setValue(1, 1, 1.0);
		id.setValue(2, 2, 1.0);
		
		Tensor pV = id.ijVECkl(id);
		
		return pV.scale(1.0 / 2.0);
		
	}
	
	/**
	 * Returns the deviatoric projector for the plane-stress case.
	 * @return The deviatoric projector for the plane-stress case
	 */
	public Tensor getDeviatoricProjector() {

		Tensor id = new Tensor(2, 3);
		id.setValue(1, 1, 1.0);
		id.setValue(2, 2, 1.0);

		Tensor volProj = this.getVolumetricProjector();
		Tensor fourthIdSym = Tensor.fourthOrdIdSym(id);

		Tensor pDSym = fourthIdSym.add2(volProj.scale(-1.0));

		return pDSym;


	}
	
	/**
	 * Returns the skew-symmetric deviatoric projector for the plane-stress case.
	 * @return The skew-symmetric deviatoric projector for the plane-stress case
	 */
	public Tensor getSkewDeviatoricProjector() {

		Tensor id = new Tensor(2, 3);
		id.setValue(1, 1, 1.0);
		id.setValue(2, 2, 1.0);

		Tensor iDSkew = Tensor.fourthOrdIdSkw(id);

		return iDSkew;


	}

	
	
	//////////////////////////////////////////////////////////////////////////////////////
	/*
	 *  Methods that guarantee the communication with micro-plane constitutive models
	 */
	//////////////////////////////////////////////////////////////////////////////////////
	//TODO migrate the methods from the class PolarPlaneStress


}
