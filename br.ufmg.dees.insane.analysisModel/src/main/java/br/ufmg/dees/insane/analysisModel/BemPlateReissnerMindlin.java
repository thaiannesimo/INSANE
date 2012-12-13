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
import br.ufmg.dees.insane.util.pointValues.StringPointValues;

/** A class representing a BemPlateReissnerMindlin analysis model.
 * @author Adimar Fernandes Maia.
 * @since September 2012. */
public class BemPlateReissnerMindlin extends BemPlane {

	private static final long serialVersionUID = 1L;

	@Override
	public String getLabel() {
		return this.getClass().getSimpleName();
	}
	
	@Override
	public int getNumberOfDOF(int n) {
		return 3 * n;
	}

	@Override
	public int getNumberOfInternalVariables() {
		return 5;
	}

	@Override
	public int getNumberOfDualInternalVariables() {
		return 5;
	}

	@Override
	public StringPointValues getDOFLabels() {
		StringPointValues spv = new StringPointValues();
		spv.addPointValue("Rx");
		spv.addPointValue("Ry");
		spv.addPointValue("Dz");
		return spv;
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = {"GeneralizedStrains_kxx", "GeneralizedStrains_kyy", "GeneralizedStrains_2kxy", "GeneralizedStrains_gxz", "GeneralizedStrains_gyz"};
		return dLabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = {"GeneralizedStress_Mxx", "GeneralizedStress_Myy", "GeneralizedStress_Mxy", "GeneralizedStress_Qxz", "GeneralizedStress_Qyz"};
		return dLabels;
	}
	
	@Override
	public IMatrix getDualInternalVariablesOperator(IMatrix e) {

		IMatrix d = new IMatrix(5, 5);
		d.setIdentity();
		
		//TODO
		
		return d;

	}	

}


