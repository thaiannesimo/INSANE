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
public class PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain extends PlaneStrainMeshfree {

	private static final long serialVersionUID = 1L;

	public PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain() {}

	@Override
	public String getLabel() {
		return "PlaneStrainMeshFreeTotalLagrangianGreenLagrangeStrain";
	}

	@Override
	public String[] getInternalVariablesLabels() {
		String[] dLabels = { "E_xx", "E_yy", "2_E_xy" };
		return dLabels;
	}

	@Override
	public String[] getDualInternalVariablesLabels() {
		String[] dLabels = { "S_xx", "S_yy", "S_xy" };
		return dLabels;
	}

	/**
	 * It provides the operator that, once multiplied with the increment of the 
	 * field variables, returns the increment of the internal variable, that is the 
	 * increment of the Green-Lagrange strain tensor. It emphasized that this operator 
	 * doesn't return the Green-Lagrange strain tensor once multiplies with the 
	 * field variable; in order to obtain such tensor, the method 
	 * "getSmoothedGreenLagrangeStrainTensor" should be used.
	 * 
	 * <table>
	 * <tr>
	 * <td>F<sub>11</sub> PHI<sub>,1</sub></td>
	 * <td>F<sub>21</sub> PHI<sub>,1</sub></td>
	 * </tr>
	 * <tr>
	 * <td>F<sub>12</sub> PHI<sub>,2</sub></td>
	 * <td>F<sub>22</sub> PHI<sub>,2</sub></td>
	 * </tr>
	 * <tr>
	 * <td>F<sub>11</sub> PHI<sub>,2</sub> + F<sub>12</sub> PHI<sub>,1</sub></td>
	 * <td>F<sub>21</sub> PHI<sub>,2</sub> + F<sub>22</sub> PHI<sub>,1</sub></td>
	 * </tr>
	 * </table> 
	 * <p>
	 */
	@Override
	public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, 
			IMatrix coords, IVector nodalDisplacements) {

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
	 * Returns a "4 x (2N)" matrix containing the smoothed derivatives of the shape functions, where 
	 * "N" is the number of nodes in the current support domain:
	 * <table>
	 * <tr>
	 * <td>PHI<sup>(1)</sup>,1</td>
	 * <td>0</td>
	 * <td>PHI<sup>(2)</sup>,1</td>
	 * <td>0</td>
	 * <td>...</td>
	 * <td>...</td>
	 * </tr>
	 * <tr>
	 * <td>PHI<sup>(1)</sup>,2</td>
	 * <td>0</td>
	 * <td>PHI<sup>(2)</sup>,2</td>
	 * <td>0</td>
	 * <td>...</td>
	 * <td>...</td>
	 * </tr>
	 * <tr>
	 * <td>0</td>
	 * <td>PHI<sup>(1)</sup>,1</td>
	 * <td>0</td>
	 * <td>PHI<sup>(2)</sup>,1</td>
	 * <td>0</td>
	 * <td>...</td>
	 * </tr>
	 * <tr>
	 * <td>0</td>
	 * <td>PHI<sup>(1)</sup>,2</td>
	 * <td>0</td>
	 * <td>PHI<sup>(2)</sup>,2</td>
	 * <td>0</td>
	 * <td>...</td>
	 * </tr> 
	 * </table> 
	 * <p>
	 * Once multiplied with the vector of 
	 * nodal field variables, this matrix returns a vector containing the smoothed derivatives of 
	 * the field variables:
	 * <table>
	 * <tr>
	 * <td>u1,1</td>
	 * </tr>
	 * <tr>
	 * <td>u1,2</td>
	 * </tr>
	 * <tr>
	 * <td>u2,1</td>
	 * </tr>
	 * <tr>
	 * <td>u2,2</td>
	 * </tr> 
	 * </table> 
	 */
	@Override
	public IMatrix getSmoothedInternalVariablesOperator(IMatrix shapes, IMatrix smoothedShapes, IMatrix coords) {
		IMatrix smoothedMatrix = new IMatrix(4, 2 * smoothedShapes.getNumCol());
		
		for (int nodesCounter = 0; nodesCounter < smoothedShapes.getNumCol(); nodesCounter++) {
			smoothedMatrix.setElement(0, 2 * nodesCounter, smoothedShapes.getElement(0, nodesCounter));
			smoothedMatrix.setElement(1, 2 * nodesCounter, smoothedShapes.getElement(1, nodesCounter));
			smoothedMatrix.setElement(2, 2 * nodesCounter + 1, smoothedShapes.getElement(0, nodesCounter));
			smoothedMatrix.setElement(3, 2 * nodesCounter + 1, smoothedShapes.getElement(1, nodesCounter));
		}
		
		return smoothedMatrix;
	}
	
	/**
	 * Transforms the column vector of dual internal variables (S11 S22 S12) into 
	 * a "4 x 4" matrix organized as:
	 * <table>
	 * <tr>
	 * <td>S11</td>
	 * <td>S12</td>
	 * <td>0</td>
	 * <td>0</td>
	 * </tr>
	 * <tr>
	 * <td>S21</td>
	 * <td>S22</td>
	 * <td>0</td>
	 * <td>0</td>
	 * </tr>
	 * <tr>
	 * <td>0</td>
	 * <td>0</td>
	 * <td>S11</td>
	 * <td>S12</td>
	 * </tr>
	 * <tr>
	 * <td>0</td>
	 * <td>0</td>
	 * <td>S21</td>
	 * <td>S22</td>
	 * </tr> 
	 * </table> 
	 */
	@Override
	public IMatrix getNonLinearDualInternalVariablesMatrix(IVector dualVariablesVector) {
		IMatrix dualVariablesMatrix = new IMatrix(4, 4);
		
		dualVariablesMatrix.setElement(0, 0, dualVariablesVector.getElement(0));
		dualVariablesMatrix.setElement(0, 1, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(1, 0, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(1, 1, dualVariablesVector.getElement(1));
		
		dualVariablesMatrix.setElement(2, 2, dualVariablesVector.getElement(0));
		dualVariablesMatrix.setElement(2, 3, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(3, 2, dualVariablesVector.getElement(2));
		dualVariablesMatrix.setElement(3, 3, dualVariablesVector.getElement(1));
		
		return dualVariablesMatrix;
	}

	/**
	 * Returns an instance of the class {@link IVector} containing the elements 
	 * of the smoothed deformation gradient for a plane stress problem. The 
	 * elements are organized as follows: <br>
	 * 
	 * F = (F11 F12 F21 F22)
	 * 
	 * @param smoothedShapes an instance of the class {@link IMatrix} containing the smoothed shape functions of the nodes of the smoothing domain
	 * @param nodalFieldVariables an instance of the class {@link IVector} containing the nodal values of the field variables
	 * @return
	 */
	private IVector getSmoothedDeformationGradient(IMatrix smoothedShapes, 
			IVector nodalFieldVariables) {

		IVector defGrad = new IVector(4);

		for (int nodesCounter = 0; nodesCounter < smoothedShapes.getNumCol(); nodesCounter++) {
			defGrad.setElement(0, defGrad.getElement(0) + smoothedShapes.getElement(0, nodesCounter) * 
					nodalFieldVariables.getElement(2 * nodesCounter)); //F11
			defGrad.setElement(1, defGrad.getElement(1) + smoothedShapes.getElement(1, nodesCounter) * 
					nodalFieldVariables.getElement(2 * nodesCounter)); //F12
			defGrad.setElement(2, defGrad.getElement(2) + smoothedShapes.getElement(0, nodesCounter) * 
					nodalFieldVariables.getElement(2 * nodesCounter + 1)); //F21
			defGrad.setElement(3, defGrad.getElement(3) + smoothedShapes.getElement(1, nodesCounter) * 
					nodalFieldVariables.getElement(2 * nodesCounter + 1)); //F22
		}
		
		defGrad.setElement(0, defGrad.getElement(0) + 1.0);
		defGrad.setElement(3, defGrad.getElement(3) + 1.0);

		return defGrad;

	}

	/**
	 * It returns am instance of the class {@link IVector}, containing the components 
	 * of the Green-Lagrange strain tensor for a plane problem: (E11, E22, 2*E12)
	 */
	@Override
	public IVector getSmoothedGreenLagrangeStrainTensor(IMatrix shapeFunctions, IMatrix smoothedShapeFunctions,
			IMatrix nodalCoordinates, IVector nodalFieldVariables) {
		
		//Getting the smoothed deformation gradient (F11, F12, F21, F22)
		IVector f = this.getSmoothedDeformationGradient(smoothedShapeFunctions, nodalFieldVariables);
		
		//Mounting the Green-Lagrange strain vector
		IVector greenLagrange = new IVector(3);
		//E11 = 0.5 * (C11 - 1)
		greenLagrange.setElement(0, 0.5 * (f.getElement(0) * f.getElement(0) + f.getElement(2) * f.getElement(2) - 1.0));
		greenLagrange.setElement(1, 0.5 * (f.getElement(1) * f.getElement(1) + f.getElement(3) * f.getElement(3) - 1.0));
		greenLagrange.setElement(2, f.getElement(0) * f.getElement(1) + f.getElement(2) * f.getElement(3));
		
		return greenLagrange;
	}
	
	

}
