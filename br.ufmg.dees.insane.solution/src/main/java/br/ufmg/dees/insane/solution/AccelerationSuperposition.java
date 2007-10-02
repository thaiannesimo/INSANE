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

import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
 * A class representing a modal solution by acceleration superposition.
 * @author Flavio Fonseca, Leibnitz Germanio, Roque Pitangueira
 * @since January 2005, last modified October 2007
 */
public class AccelerationSuperposition extends ModalSuperposition {

	private static final long serialVersionUID = 1L;
	
	@Override
	public void execute() throws Exception{
		
		this.timeIntegrationSteps(this.getGlobalEndTime());
		
		IMatrix aux = new IMatrix(assembler.getSizeOfXu(), this.getIntegrationOrder());
		IVector aux1 = new IVector(assembler.getSizeOfXu());
		
		cuu = assembler.getCuu();
		auu = assembler.getAuu();
		
		//initializes the displacements
		this.x = assembler.getXp();
		//initializes the velocities
		this.derivedX = assembler.getDerivedXp();
						
		assembler.update();

		for(currentStep=1; currentStep<=numMaxSteps; currentStep++) {
			
			this.updateTimeVectors(this.stepTimeVector());
			//aux.set(this.reducedNodalForceMatrix(this.getTimeVector()));
			//aux.add(this.reducedEquivalentForceMatrix(this.getTimeVector()));
			//aux.add(this.reducedPreDisplacementEquivalentForceMatrix(this.getTimeVector()));
			this.forces = aux;
			
			//aux1.set(this.reducedNodalForceVector(this.getEndTime()));
			//aux1.add(this.reducedEquivalentForceVector(this.getEndTime()));
			//aux1.add(this.reducedPreDisplacementEquivalentForceVector(this.getEndTime()));
			this.setEndForce(aux1);
			
			this.kinematicSolver();
			
			assembler.setXu(x);
			assembler.setDerivedXu(derivedX);
			assembler.setSecondDerivedXu(secondDerivedX);

			assembler.update();
		}
	}	
	
	@Override
	public void kinematicSolver() {
		if(solveModalProblem) {
			super.kinematicSolver();
			this.initialAcceleration();
			solveModalProblem=false;
		}

		IVector disp;
		IVector pseudoStatic = new IVector(cuu.getNumRow());
		IMatrix L = new IMatrix(cuu.getNumRow(), cuu.getNumCol());
		IVector vec = new IVector(cuu.getNumRow());

		//Rigid Body Motion
		this.rigidBodyIntegral();
		disp = new IVector(this.globalDirectionProjector(principalDisplacements));
		
		//Elastic Body Motion
		this.duhamel();
		//The pseudostatic calculation that follows should be removed in the final programm
		cuu.LUD(L,vec);
		pseudoStatic.LUDBackSolve(L, endF, vec);
		x.set(pseudoStatic);
		for(int i=myModal.getNumOfNullEigenValues(); i<myModal.getNumOfModes(); i++) {
			disp= new IVector(myModal.getEigenVectors().getColumn(i));
			disp.scale(-principalVelocities.getElement(i)*2*xi.getElement(i)/omega.getElement(i)-1/Math.pow(omega.getElement(i),2)*principalAccelerations.getElement(i));
			x.add(disp);			
		}

		this.derivedX = new IVector(globalDirectionProjector(principalVelocities));
		this.secondDerivedX = new IVector(globalDirectionProjector(principalAccelerations));
		
	}
	
}