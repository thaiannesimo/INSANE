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

import java.util.HashMap;

import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/**
 * A class representing an two-dimensional Heat Transfer analysis model for line elements.
 * Temporary.
 * @author Filipe Emanuel
 * @since August 2011
 */

public class BemPlaneHeatTransfer extends BemPlaneAnalysisModel {

	private static final long serialVersionUID = 1L;

	/** {@inheritDoc} */
	@Override
	public String getLabel() {
		return "BemPlaneHeatTransfer";
	}
	
	/** {@inheritDoc} */
	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("T");
		return spv;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfInternalVariables() {
		return 1;
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDualInternalVariables() {
		return 1;
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getDisplacementGradientMatrixAklr(IVector vNormal, HashMap<String, Double> matValues) {
		
		IMatrix mAklr = new IMatrix(1, 1);
		mAklr.setZero();
		
		return mAklr;
		
	}
	
	/** {@inheritDoc}*/
	@Override
	public IMatrix getDisplacementGradientMatrixBklr(double dJacobian, IVector vNormal, HashMap<String, Double> matValues) {
		
		IMatrix mBklr = new IMatrix(1, 1);
		mBklr.setZero();
		
		return mBklr;		
	}
	
	/** {@inheritDoc} */
	@Override
	public int getNumberOfDOF(int n) {
		return 1 * n;
	}

}
