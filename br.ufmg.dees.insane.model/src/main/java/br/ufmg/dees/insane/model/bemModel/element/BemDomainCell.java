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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.HashMap;

import br.ufmg.dees.insane.analysisModel.BemAnalysisModel;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.bemModel.problemDriver.BemProblemDriver;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;


/**
 * A class representing a quadrilateral parametric BEM Cell.
 * @author Filipe Emanuel, Roque Pitangueira, Tatiana Ribeiro
 * @since October 2011
 */

public class BemDomainCell extends BemElement {

	private static final long serialVersionUID = 1L;
	
	/* The possible keys for the domain cell matrix HashMaps. */
	
	// Displacement, Stress and Strain BIEs coefficients.
	public static final String mEijk = "mEijk";
	public static final String mWijkl = "mWijkl";
	public static final String mWeijkl = "mWeijkl";

	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getC(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getC(this, cp);
	}
	
	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getImplicitC(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getImplicitC(this, cp);
	}
	
	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getDualInternalVariableBIECoefficients(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getDualInternalVariableBIECoefficients(this, cp);
	}
	
	/** {@inheritDoc} */
	@Override
	public HashMap<String, IMatrix> getInternalVariableBIECoefficients(BemNode cp) {
		return ((BemProblemDriver) this.getProblemDriver()).getInternalVariableBIECoefficients(this, cp);
	}

	/** {@inheritDoc} */
	@Override
	public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
		return ((BemAnalysisModel) this.getAnalysisModel()).getDomainCellJacobianTransformation(dl, cN);
	}

}
