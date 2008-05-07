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
package br.ufmg.dees.insane.parser.combinations;

import br.ufmg.dees.insane.analysisModel.PlaneFrame;
import br.ufmg.dees.insane.analysisModel.PlaneStress;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.model.femModel.problemDriver.Parametric;

/**
 * This class represents a combination of the FemModel parameters to solve plane frame problems.
 * @author Roque Pitangueira
 * @since 06/05/2008
 */
/**
 * @author insane
 *
 */
public final class StiffenedSlabCombination extends Combination {

	/**
	 * A private constructor to avoid more than one instance of this class.
	 */
	public StiffenedSlabCombination() {
		this.setGlobalAnalysisModel(new PlaneFrame());
		this.setOneDimensionalAnalysisModel(this.getGlobalAnalysisModel());
		this.setTwoDimensionalAnalysisModel(new PlaneStress());
		this.setOneDimensionalProblemDriver(new Frame());
		this.setTwoDimensionalProblemDriver(new Parametric());
	}
	
	/** {@inheritDoc} */
	@Override
	public String getDescription() {
		return "A combination of Plane Stress with Plane Frame";
	}

	/** {@inheritDoc} */
	@Override
	public String toString() {
		return "Stiffned Slab";
	}

}
