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

package br.ufmg.dees.insane.assembler.bemDiagonalEvaluation;

import java.util.ArrayList;
import java.util.HashMap;

import br.ufmg.dees.insane.model.bemModel.element.BemBoundaryElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/** An interface for the auxiliary classes to assemble the diagonal terms of the first BIE using different formulations.
 * @author Filipe Emanuel
 * @since July 2012 */
public abstract class DiagonalTerms {	

	/** Adds the contribution for the matrix diagonal.
	 * @param mCuu temp
	 * @param mCup temp
	 * @param ccp temp
	 * @param bemElement temp
	 * @param coefficients temp
	 * @param nbnElements temp.*/
	public void contributionForBoundaryDiagonalTerms(IMatrix mCuu, IMatrix mCup, BemNode ccp,
			BemBoundaryElement bemElement, HashMap<String, IMatrix> coefficients,
			ArrayList<BemBoundaryElement> nbnElements) {		
	}
	
	/** Adds the contribution of the self-regular terms for the internal displacements evaluation.
	 * @param vInternalDisplacements temp
	 * @param ccp temp
	 * @param nearestBoundaryNode temp
	 * @param coefficients temp.*/
	public void contributionForInternalDisplacementsSelfRegular(IVector vInternalDisplacements, BemNode ccp,
			BemNode nearestBoundaryNode, HashMap<String, IMatrix> coefficients) {		
	}

	/** Adds the contribution of the self-regular free term for the internal displacements evaluation.
	 * @param vInternalDisplacements temp
	 * @param nearestBoundaryNode temp.*/
	public void contributionForInternalDisplacementsSelfRegularFreeTerm(IVector vInternalDisplacements,
			BemNode nearestBoundaryNode) {		
	}
	
	/** Adds the contribution for the matrix diagonal.
	 * @param mAdisp temp
	 * @param mBdisp temp
	 * @param mAidisp temp
	 * @param mBidisp temp
	 * @param ccp temp
	 * @param nbn temp
	 * @param bemElement temp
	 * @param coefficients temp
	 * @param nbnElements temp
	 * @param nElements temp.*/
	public void contributionForDiagonalTermsImplicit(IMatrix mAdisp, IMatrix mBdisp, IMatrix mAidisp, IMatrix mBidisp,
			BemNode ccp, BemNode nbn, BemBoundaryElement bemElement, HashMap<String, IMatrix> coefficients,
			ArrayList<BemBoundaryElement> nbnElements, int nElements) {		
	}
	
	/** Adds the contribution of the free term Cij to the matrix diagonal.
	 * @param mCuu temp
	 * @param mCup temp
	 * @param ccp temp
	 * @param nbnElements temp.*/
	public void contributionForBoundaryDiagonalClassicalFreeTerm(IMatrix mCuu, IMatrix mCup, BemNode ccp, ArrayList<BemBoundaryElement> nbnElements) {
	}
	
	/** Adds the contribution for the matrix diagonal.
	 * @param mAdisp temp
	 * @param mBdisp temp
	 * @param ccp temp
	 * @param nbnElements temp*/
	public void contributionForBoundaryDiagonalClassicalFreeTermImplicit(IMatrix mAdisp, IMatrix mBdisp, BemNode ccp, ArrayList<BemBoundaryElement> nbnElements) {		
	}
	
	//------------------------------------------------------------------------------------------------


}
