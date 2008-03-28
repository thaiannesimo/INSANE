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
package br.ufmg.dees.insane.solution;

import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a modal solution by displacement superposition.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */

public class DisplacementSuperposition extends ModeSuperposition {

	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	@Override
	public void kinematicSolver() {
		
		//A temporary vector to store the displacements
		IVector disp;

		//Rigid Body Motion
		this.rigidBodyIntegral();
		disp = new IVector(this.globalDirectionProjector(this.getPrincipalDisplacements()));

		//Elastic Body Motion
		this.duhamel();
		for (int i = this.getMyModal().getNumOfNullEigenValues(); i < this.getMyModal().getNumOfModes(); i++) {
			disp = new IVector(this.getMyModal().getEigenVectors().getColumn(i));
			disp.scale(this.getPrincipalDisplacements().getElement(i));
			this.getX().add(disp);
		}

		this.setDerivedX(new IVector(globalDirectionProjector(this.getPrincipalVelocities())));
		this.setSecondDerivedX(new IVector(globalDirectionProjector(this.getPrincipalAccelerations())));
	}
	
}
