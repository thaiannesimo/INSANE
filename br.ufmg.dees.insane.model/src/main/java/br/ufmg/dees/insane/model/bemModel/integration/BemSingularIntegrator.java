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

package br.ufmg.dees.insane.model.bemModel.integration;

import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** An interface for singular integration classes.
 * @author Filipe Emanuel
 * @since August 2012 */
public abstract class BemSingularIntegrator {

	public static final String WEAKLY_SINGULAR = "WEAKLY_SINGULAR";
	public static final String STRONGLY_SINGULAR = "STRONGLY_SINGULAR";

	/** Evaluate BEM singular integrations.
	 * @param key An id key tag for which kernel to integrate.
	 * @param e The element to be integrated.
	 * @param cp The collocation node.
	 * @param fs The fundamental solution.
	 * @return A matrix with the integration coefficients for the given e, cp, fs and key. */
	public abstract IMatrix integrate(int key, BemElement e, BemNode cp, FundamentalSolution fs);

	/** Returns an instance of BemSingularIntegrator according with its label.
	 * @param singularity Kernel singularity order.
	 * @param nNaturalCoords Number of natural coordinates used for discretization.
	 * @param domain Problem domain.
	 * @return An instance of BemSingularIntegrator according with its label. */
	public static BemSingularIntegrator createInstance(String singularity, int nNaturalCoords, int domain) {

		if (nNaturalCoords == 0) { return null; }

		if (singularity.equals(WEAKLY_SINGULAR)) {
			switch (nNaturalCoords) {
			case 1: return new Weakly1DHuang();
			case 2: return new Weakly2D3DLachatWatson();
			case 3: return new Weakly2D3DLachatWatson();
			default: throw new UnsupportedOperationException("Error defining singular integration technique.");
			}
		}

		if (singularity.equals(STRONGLY_SINGULAR)) {
			switch (domain) {
			case 2:
				switch (nNaturalCoords) {
				case 1: return new Strongly1DGuiggianiCasalini();
				case 2: return new Strongly2D3DGaoDavies();
				default: throw new UnsupportedOperationException("Error defining singular integration technique.");
				}
			case 3:
				switch (nNaturalCoords) {
				case 1: return new Strongly1DGuiggianiCasalini();
				case 2: return new Strongly2DGuiggianiGigante();
				case 3: return new Strongly2D3DGaoDavies();
				default: throw new UnsupportedOperationException("Error defining singular integration technique.");
				}
			default:
				throw new UnsupportedOperationException("Error defining singular integration technique: Undefined domain.");
			}
		}

		throw new UnsupportedOperationException("Error defining singular integration technique: Undefined type of singularity.");

	}

}
