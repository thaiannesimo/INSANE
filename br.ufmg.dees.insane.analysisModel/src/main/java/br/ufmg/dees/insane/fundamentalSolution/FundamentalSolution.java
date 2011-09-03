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
	
	/** 
	 * Returns the Low Kernel of the State Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the Low Kernel coefficients.
	 */
	
	public IMatrix getUKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the Low Kernel C1 constant of the State Variable Boundary Integral Equation.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the Low Kernel coefficients.
	 */
	
	public double getUC1Kernel(HashMap<String, Double> matValues);
	
	/** 
	 * Returns the Low Kernel C2 constant of the State Variable Boundary Integral Equation.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the Low Kernel coefficients.
	 */
	
	public double getUC2Kernel(HashMap<String, Double> matValues);
	
	/** 
	 * Returns the High Kernel of the State Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the High Kernel coefficients.
	 */
	
	public IMatrix getTKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the Low Kernel of the Dual Internal Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param matValues A map containing the material properties values. 
	 * @return The matrix containing the Low Kernel coefficients.
	 */
	
	public IMatrix getDKernel(IPoint3d nodeP, IPoint3d nodeQ, HashMap<String, Double> matValues);
	
	/** 
	 * Returns the High Kernel of the Dual Internal Variable Boundary Integral Equation.
	 * @param nodeP The collocation point.
	 * @param nodeQ The field point.
	 * @param vNormal A vector containing the normal direction cosines of the surface at the field point.
	 * @param matValues A map containing the material properties values.
	 * @return The matrix containing the High Kernel coefficients.
	 */
	
	public IMatrix getSKernel(IPoint3d nodeP, IPoint3d nodeQ, IVector vNormal, HashMap<String, Double> matValues);
	

}