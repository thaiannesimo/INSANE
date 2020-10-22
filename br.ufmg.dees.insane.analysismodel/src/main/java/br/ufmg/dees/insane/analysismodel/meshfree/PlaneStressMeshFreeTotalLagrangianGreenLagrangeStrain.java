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
package br.ufmg.dees.insane.analysismodel.meshfree;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a geometrically nonlinear plane-stress 
 * problem, in a Total Lagrangian representation, with 
 * Green-Lagrange strain tensor.
 * 
 * @author Lapo Gori
 * @since october 2020
 *
 */
public class PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain extends PlaneStressMeshfree {

	private static final long serialVersionUID = 1L;

	public PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain() {}

	@Override
	public String getLabel() {
		return "PlaneStressMeshFreeTotalLagrangianGreenLagrangeStrain";
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = { "E_exx", "E_eyy", "2_E_exy" };
		return dLabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "S_Sxx", "S_Syy", "S_Sxy" };
		return dLabels;
	}

	@Override
	public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, 
			IMatrix coords, IMatrix nodalDisplacements) {

		IMatrix b = new IMatrix(3, 2 * smoothedShapes.getNumCol());
		//defGrad = (F11 F12 F21 F22)
		IVector defGrad = this.getSmoothedDeformationGradient(smoothedShapes, 
				nodalDisplacements);

		for (int nodesCounter = 0; nodesCounter < smoothedShapes.getNumCol(); nodesCounter++) {
			//F11 * phi,1
			b.setElement(0, (2 * nodesCounter), defGrad.getElement(0) * 
					smoothedShapes.getElement(0, nodesCounter));
			//F21 * phi,1
			b.setElement(0, (2 * nodesCounter + 1), defGrad.getElement(2) * 
					smoothedShapes.getElement(0, nodesCounter));
			//F12 * phi,2
			b.setElement(1, (2 * nodesCounter), defGrad.getElement(1) * 
					smoothedShapes.getElement(1, nodesCounter));
			//F22 * phi,2
			b.setElement(1, (2 * nodesCounter + 1), defGrad.getElement(3) * 
					smoothedShapes.getElement(1, nodesCounter));
			//F11 * phi,2 + F12 * phi,1
			b.setElement(2, (2 * nodesCounter), defGrad.getElement(0) * 
					smoothedShapes.getElement(1, nodesCounter) + defGrad.getElement(1) * 
					smoothedShapes.getElement(0, nodesCounter));
			//F21 * phi,2 + F22 * phi,1
			b.setElement(2, (2 * nodesCounter + 1), defGrad.getElement(2) * 
					smoothedShapes.getElement(1, nodesCounter) + defGrad.getElement(3) * 
					smoothedShapes.getElement(0, nodesCounter));
		}

		return b;
	}

	/**
	 * Returns an instance of the class {@link IVector} containing the elements 
	 * of the smoothed deformation gradient for a plane stress problem. The 
	 * elements are organized as follows: <br>
	 * 
	 * F = (F11 F12 F21 F22)
	 * 
	 * @param smoothedShapes an instance of the class {@link IMatrix} containing the smoothed shape functions of the nodes of the smoothing domain
	 * @param nodalDisplacements an instance of the class {@link IMatrix} containing the nodal values of the field variables
	 * @return
	 */
	private IVector getSmoothedDeformationGradient(IMatrix smoothedShapes, 
			IMatrix nodalDisplacements) {

		IVector defGrad = new IVector(4);

		for (int nodesCounter = 0; nodesCounter < smoothedShapes.getNumCol(); nodesCounter++) {
			defGrad.setElement(0, defGrad.getElement(0) + smoothedShapes.getElement(0, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 0)); //F11
			defGrad.setElement(1, defGrad.getElement(1) + smoothedShapes.getElement(1, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 0)); //F12
			defGrad.setElement(2, defGrad.getElement(2) + smoothedShapes.getElement(0, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 1)); //F21
			defGrad.setElement(3, defGrad.getElement(3) + smoothedShapes.getElement(1, nodesCounter) * 
					nodalDisplacements.getElement(nodesCounter, 1)); //F22
		}

		return defGrad;

	}

}
