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

import br.ufmg.dees.insane.fundamentalSolution.FundamentalSolution;
import br.ufmg.dees.insane.model.bemModel.element.BemElement;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/** A class defining a BEM integration criteria.
 * @author Filipe Emanuel
 * @since June 2012
 */
public abstract class BemIntegrationCriteria {

	private ArrayList<IMatrix> integCriterion;

	/**
	 * Get the gauss quadrature order for regular integration for given minimum distance and singularity order.
	 * @param be The boundary element to be integrated.
	 * @param cp The current collocation node.
	 * @param fs The fundamental solution.
	 * @return The Gauss quadrature order.
	 */
	public abstract int getNumberOfGaussPoints(BemElement be, BemNode cp, FundamentalSolution fs);
	
	/**
	 * Get the number of subelements for regular integration.
	 * @param be The boundary element to be integrated.
	 * @param cp The current collocation node.
	 * @return The number of subelements.
	 */
	public int getNumberOfSubElements(BemElement be, BemNode cp) {
		
		double dL = be.getElementMeanLengthOfSides();
		IPoint3d elementCentroid = be.getElementCentroid();
		double dR = cp.getPoint().distance(elementCentroid);
		
		if (dR <= 5.0 * dL) {
			// 49 Subelements
			return 7; 
		} else if (dR <= 10.0 * dL) {
			// 36 Subelements
			return 6;
		} else if (dR <= 20.0 * dL) {
			// 25 Subelements
			return 5;
		} else if (dR <= 50.0 * dL) {
			// 16 Subelements
			return 4;
		} else if (dR <= 100.0 * dL) {
			// 9 Subelements
			return 3;
		} else {
			// 4 Subelements
			return 2;
		}
	}

	/** @return The integration criterion */
	public ArrayList<IMatrix> getIntegCriterion() {
		return integCriterion;
	}

	/** @param integCriterion The integration criterion to be set*/
	public void setIntegCriterion(ArrayList<IMatrix> integCriterion) {
		this.integCriterion = integCriterion;
	}

}
