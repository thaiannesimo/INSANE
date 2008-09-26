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
package br.ufmg.dees.insane.model.femModel.element;

import br.ufmg.dees.insane.analysisModel.PlaneShell;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.problemDriver.RMThinPlateSubstituteShearStrain;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;

/**
 * @author 
 */
public class QuadrilateralFlatShell extends Quadrilateral {

	private Shape bendingShapeFunction;

	public Shape getBendingShapeFunction() {
		return bendingShapeFunction;
	}

	public void setBendingShapeFunction(Shape bendingShapeFunction) {
		this.bendingShapeFunction = bendingShapeFunction;
	}

	public IMatrix getC() throws Exception {

		PlaneShell initialAnalysisModel = (PlaneShell) this.getAnalysisModel();
		ProblemDriver initialProblemDriver = this.getProblemDriver();
		Shape initialShape = this.getShape();

		this.setAnalysisModel(initialAnalysisModel.getPlaneAnalysisModel());
		this.setProblemDriver(initialProblemDriver);
		
		for(int i=0;i<this.getDegenerations().size();i++){
			Degeneration dgn = this.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(this.getAnalysisModel());
		}
		
		IMatrix km = this.getProblemDriver().getC(this);

		this.setAnalysisModel(initialAnalysisModel.getPlateAnalysisModel());
		this.setProblemDriver(new RMThinPlateSubstituteShearStrain());
		this.setShape(this.getBendingShapeFunction());
		
		for(int i=0;i<this.getDegenerations().size();i++){
			Degeneration dgn = this.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(this.getAnalysisModel());
		}
		
		IMatrix kf = this.getProblemDriver().getC(this);

		this.setAnalysisModel(initialAnalysisModel);
		this.setProblemDriver(initialProblemDriver);
		this.setShape(initialShape);
		
		for(int i=0;i<this.getDegenerations().size();i++){
			Degeneration dgn = this.getDegenerations().get(i);
			dgn.getRepresentation().setAnalysisModel(this.getAnalysisModel());
		}
		int nNodes = this.getIncidence().size();
		int numberOfDegreesOfFreedom = 5*nNodes;
		IMatrix globalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom,
				numberOfDegreesOfFreedom);
		globalStiffnessMatrix.setZero();
		
		for (int i = 0; i < nNodes; i++) {
			for (int j = 0; j < nNodes; j++) {
				km.copySubMatrix(2 * i, 2 * j, 2, 2, 5 * i, 5 * j,
						globalStiffnessMatrix);
				kf.copySubMatrix(3 * i, 3 * j, 3, 3, 5 * i + 2, 5 * j + 2,
						globalStiffnessMatrix);
			}
		}
		IMatrix matrixT = this.getAnalysisModel().getTransformationMatrix(null,
				this.getCartesianNodalCoordsMatrix());
		globalStiffnessMatrix.mul(matrixT);
		matrixT.transpose();
		matrixT.mul(globalStiffnessMatrix);

		return matrixT;

	}
}
