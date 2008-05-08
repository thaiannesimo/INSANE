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

import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;


/**
 * A class representing a Moving Least Square shape function.
 *
 * @author Ramon Silva, Roque Pitangueira
 * @since April 2008, last modified April 2008
 *
 */

public interface MlsShape extends MfreeShape {

	/** Get the degree of approximation for this shape.
	 * @return The degree of the approximation.
	 */
	public int getDegree();
	
	/** Set the degree of the approximation for this shape.
	 * It also sets internal parameters, such as the number of monomials (nm)
	 * corresponding to a 1D, and the number of basis functions (nbf) for this shape.
	 * @param degree Order of the approximation (1=linear, 2=quadratic, ...)
	 */
	public void setDegree(int degree);

	/** Get the number of monomials for this shape.
	 * @return Returns the number of monomials.
	 */
	public int getNumberOfMonomials();
	
	/** Set the number of monomials for this shape according to the degree of the approximation.
	 * @param degree Order of approximation (1=linear, 2=quadratic, ...)
	 */
	//public void setNumberOfMonomials();

	/** Get the number of basis functions for this shape according
	 * to the degree of approximation.
	 * @return nbf The number of basis functions for this shape.
	 */
	public int getNumberOfBasisFunctions();

	/** Set the number of basis functions for this shape according 
	 *  to the degree of approximation.
	 */
//	public void setNumberOfBasisFunctions();

	/** 
	 * Returns the IVector containing the values of the basis function evaluated at node xq.
	 * @param xq The node at which the basis function will evaluated.
	 * @return The IVector containing the values of the basis function evaluated in provided points.
	 */
	public abstract IVector computeBasis(IPoint3d xq);

	/** 
	 * Returns the IMatrix containing the values of the basis function first derivative evaluated at node xq.
	 * @param xq The node at which the basis function will evaluated.
	 * @return The IVector containing the values of the basis function evaluated in provided points.
	 */
	public abstract IMatrix computeBasisFirstDerivative(IPoint3d xq);
	
	/** 
	 * Returns the IMatrix containing the values of the basis function evaluated at node xI.
	 * @param xI The array containing the Cartesian coordinates at which the basis function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in Cartesian system.
	 * @return A Matrix A=p^T W p.
	 */
//	public abstract IMatrix getMatrixA();

	/** 
	 * Returns the IMatrix containing the values of the basis function evaluated at node xI.
	 * @param xI The array containing the Cartesian coordinates at which the basis function will be evaluated.
	 * @param cN The matrix containing nodal coordinates in Cartesian system.
	 * @return B Matrix B=p^T W.
	 */
//	public abstract IMatrix getMatrixB();

}
