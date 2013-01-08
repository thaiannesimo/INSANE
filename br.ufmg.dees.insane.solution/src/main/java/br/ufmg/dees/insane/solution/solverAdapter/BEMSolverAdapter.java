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
package br.ufmg.dees.insane.solution.solverAdapter;

import br.ufmg.dees.insane.solution.iterativeStrategy.DisplacementControl;
import br.ufmg.dees.insane.solution.iterativeStrategy.IterativeStrategy;
import br.ufmg.dees.insane.solution.iterativeStrategy.LoadControl;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.LinearEquationSystems;

/**
 * A class defining a solution form for Newton Raphson Scheme.
 * 
 * @author Samuel Silva Penna
 * @since August 2012
 */
public class BEMSolverAdapter extends SolverAdapter {

	/**
	 * Constructor.
	 */
	public BEMSolverAdapter() {
		setLinearEquationSystems(new LinearEquationSystems());
	}

	@Override
	public IVector getXP(IMatrix c, IVector p) {
		//TODO
		return null;
	}

	@Override
	public IVector getXQ(IMatrix c, IVector q) {
		//TODO
		return null;
	}





	// *---------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------
	// * (* TEMPORARY! TESTS PURPOSES ONLY. *)
	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------

	private double elasticFactor = 0.0;
	private double originalFactor = 0.0;
	private double originalTotalFactor = 0.0;
	private boolean jumpElasticPart = false;

	/** @param is An IterativeStrategy.
	 * @param stepCount An int. */
	public void setInitialFactor(IterativeStrategy is, int stepCount) {

		if (jumpElasticPart) {

			if (is instanceof LoadControl || is instanceof DisplacementControl) {

				if (stepCount == 0) {
					originalFactor = is.getLoadFactor();
					is.setLoadFactor(elasticFactor);
				} else {
					is.setLoadFactor((originalTotalFactor - elasticFactor) / ((originalTotalFactor / originalFactor) - 1.0));
				}
			}

		}
	}

	/** @param elasticFactor A double. */
	public void setElasticFactor(double elasticFactor) { this.elasticFactor = elasticFactor; }

	/** @param originalTotalFactor A double. */
	public void setOriginalTotalFactor(double originalTotalFactor) { this.originalTotalFactor = originalTotalFactor; }

	/** @param jumpElasticPart A boolean. */
	public void setJumpElasticPart(boolean jumpElasticPart) { this.jumpElasticPart = jumpElasticPart; }

	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------
	// * --------------------------------------------------------------------------------

}
