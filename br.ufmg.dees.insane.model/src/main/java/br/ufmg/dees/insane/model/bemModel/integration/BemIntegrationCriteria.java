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

import java.util.ArrayList;

import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A class defining a BEM integration criteria.
 * @author Filipe Emanuel
 * @since June 2012
 */
public abstract class BemIntegrationCriteria {
	
	private ArrayList<IMatrix> integCriterion;
	
	// Fundamental solutions complexity
	public static final int ELASTICITY_KERNELS = 0;
	public static final int POTENTIAL_KERNELS = 1;
	
	// Singularity order
	public static final int SINGULARITY_O1 = 1;
	public static final int SINGULARITY_O2 = 2;
	public static final int SINGULARITY_O3 = 3;
	
	public static final int TOTAL_ORDERS = 3;
	
	
	
	/**
	 * Get the gauss quadrature order for regular integration for given minimum distance and singularity order.
	 * @param be The boundary element to be integrated.
	 * @param cp The current collocation node.
	 * @param kernelType The type of the kernel (for elasticity problems, potential problems).
	 * @param singularityOrder The kernel to be integrated singularity order.
	 * @return The Gauss quadrature order.
	 */	
	public abstract int getNumberOfGaussPoints(BemElement be, BemNode cp, int kernelType, int singularityOrder);
	
	/** @return The integration criterion */	
	public ArrayList<IMatrix> getIntegCriterion() {
		return integCriterion;
	}

	/** @param integCriterion The integration criterion to be set*/
	public void setIntegCriterion(ArrayList<IMatrix> integCriterion) {
		this.integCriterion = integCriterion;
	}

}
