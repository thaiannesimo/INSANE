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

import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing a modal solution by displacement superposition.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */

public class DisplacementSuperposition extends ModeSuperposition {

	private static final long serialVersionUID = 1L;
		
	@Override
	public void kinematicSolver() {
		
		//A temporary vector to store the displacements
		IVector disp;

		//Rigid Body Motion
		this.rigidBodyIntegral();
		disp = new IVector(this.globalDirectionProjector(principalDisplacements));

		//Elastic Body Motion
		this.duhamel();
		for(int i=myModal.getNumOfNullEigenValues(); i<myModal.getNumOfModes(); i++) {
			disp= new IVector(myModal.getEigenVectors().getColumn(i));
			disp.scale(principalDisplacements.getElement(i));
			x.add(disp);
		}

		this.derivedX = new IVector(globalDirectionProjector(principalVelocities));
		this.secondDerivedX = new IVector(globalDirectionProjector(principalAccelerations));
	}
	
	@Override
	public void staticSolver() throws Exception {
		
		IVector f = new IVector(myModal2.getNumOfModes());
		
		IVector reactionsOmega = myModal2.getEigenValues();
		IVector reactionsPrincipalDampVector  = new IVector(xi);
		IVector reactionsOmegaInverse = myModal2.getEigenValues();
		
		for (int i=0; i<myModal2.getNumOfModes(); i++) {
			reactionsOmega.setElement(i, Math.sqrt(reactionsOmega.getElement(i)));
			reactionsOmegaInverse.setElement(i, 1/reactionsOmega.getElement(i));
			principalDampVector = new IVector(xi);
			reactionsPrincipalDampVector.setElement(i, 2*reactionsOmega.getElement(i)*principalDampVector.getElement(i));
		}
		
		for(int i=0; i<myModal2.getNumOfModes(); i++) {
			//double accelerationContrib = principalAccelerations.getElement(i);
			//double velocityContrib = 2*reactionsOmega.getElement(i)*reactionsPrincipalDampVector.getElement(i)*principalVelocities.getElement(i); 
			double displacementContrib = reactionsOmegaInverse.getElement(i)*principalDisplacements.getElement(i); 
			//f.setElement(i, -accelerationContrib - velocityContrib - displacementContrib);
			f.setElement(i, -displacementContrib);
			
		}
		
		IVector f2 = new IVector(reactionsGlobalDirectionProjector(f));
		
		f2.sub(assembler.getNu());
		f2.sub(assembler.getEu());
		f2.sub(this.getReactionsPrescribedStateVarEqForces());
		
		assembler.setNu(f2);
		assembler.setXp();
	}
}