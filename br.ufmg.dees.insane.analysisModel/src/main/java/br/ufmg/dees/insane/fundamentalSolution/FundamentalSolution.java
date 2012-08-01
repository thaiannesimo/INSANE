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

package br.ufmg.dees.insane.fundamentalSolution;

import java.util.HashMap;

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A interface containing the signatures of methods to access the main Fundamental Solutions.
 * @author Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro
 * @since May 2011
 */

public interface FundamentalSolution {

	// displacement BIE coefficients.
	public static final int U = 0;
	public static final int T = 1;	
	public static final int E = 2;	
	public static final int R = 3;

	// stress BIE coefficients.
	public static final int S = 4;
	public static final int D = 5;	
	public static final int W = 6;
	public static final int F = 7;
	public static final int V = 8;
	public static final int H = 9;

	// strain BIE coefficients.
	public static final int SE = 10;	
	public static final int DE = 11;	
	public static final int WE = 12;
	public static final int FE = 13;	
	public static final int VE = 14;
	public static final int HE = 15;

	/** 
	 * Returns the requested kernel.
	 * @param key The id key tag of the requested kernel.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the requested kernel.
	 */
	public IMatrix getKernel(int key, IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the requested kernel part.
	 * @param key The id key tag of the requested kernel part.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the requested kernel part.
	 */
	public double getKernelConstantFor1DWeaklyIntegration(int key, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the requested kernel part.
	 * @param key The id key tag of the requested kernel part.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the requested kernel part.
	 */
	public IMatrix getKernelPartFor1DWeaklyIntegration(int key, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the requested free term.
	 * @param key The id key tag of the requested kernel part.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the requested free term.
	 */
	public IMatrix getFreeTerm(int key, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the requested kernel size as a zeros matrix.
	 * @param key The id key tag of the requested kernel size.
	 * @return The zeros matrix with the size of the requested kernel.
	 */
	public IMatrix getKernelSize(int key);
	
	/** 
	 * Returns the R term of the State Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param matValues A map containing the material properties values. 
	 * @return The matrix containing the R term coefficients.
	 */

	public IMatrix getRKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the V term of the State Internal Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param matValues A map containing the material properties values. 
	 * @return The matrix containing the V term coefficients.
	 */

	public IMatrix getVeKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the a non-linear Free Term H of the State Internal Variable Boundary Integral Equation).
	 * @param matValues A map containing the material properties values
	 * @return The matrix containing the H term coefficients.
	 */

	public IMatrix getNonLinearFreeTermHe(HashMap<String, Double> matValues);
	
	/** 
	 * Returns the V term of the State Internal Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param matValues A map containing the material properties values. 
	 * @return The matrix containing the V term coefficients.
	 */

	public IMatrix getVKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the a non-linear Free Term H of the State Internal Variable Boundary Integral Equation).
	 * @param matValues A map containing the material properties values
	 * @return The matrix containing the H term coefficients.
	 */

	public IMatrix getNonLinearFreeTermH(HashMap<String, Double> matValues);

}