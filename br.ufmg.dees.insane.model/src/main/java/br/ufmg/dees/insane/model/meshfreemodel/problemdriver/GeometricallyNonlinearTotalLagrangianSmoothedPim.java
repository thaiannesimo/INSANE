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
package br.ufmg.dees.insane.model.meshfreemodel.problemdriver;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.meshfreemodel.integrationdomain.SmoothingDomain;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A problem driver for geometrically nonlinear smoothed point interpolation 
 * models, with a Total Lagrangian representation.
 * 
 * <p>
 * //TODO This class should be generalized, since it currently works only for plane problems
 * 
 * @author Lapo Gori
 * @since october 2020
 *
 */
public class GeometricallyNonlinearTotalLagrangianSmoothedPim extends SmoothedPim {

	private static final long serialVersionUID = 1L;

	public GeometricallyNonlinearTotalLagrangianSmoothedPim() {}

	@Override
	public String getLabel() {
		return "GeometricallyNonlinearTotalLagrangianSmoothedPim";
	}

	@Override
	public IMatrix getIncrementalC(SmoothingDomain sd) throws Exception {
		IMatrix materialTangentStiffness = this.getMaterialTangentStiffness(sd);
		IMatrix geometricTangentStiffness = this.getGeometricTangentStiffness(sd);
		materialTangentStiffness.add(geometricTangentStiffness);
		return materialTangentStiffness;
	}

	private IMatrix getMaterialTangentStiffness(SmoothingDomain smoothDom) {
		//The general support domain of the smoothing domain
		SupportDomain generalSd = (SupportDomain) smoothDom.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);

		//The shape functions
		IMatrix shape = (IMatrix) smoothDom.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
		
		//The smoothed shape functions
		
		
		/*
		 * The smoothed internal variables operator. Differently from geometrically linear problems, here the smoothed 
		 * internal variables operator must be recalculated each time, since it depend on the current value 
		 * of the field variables, through the gradient of deformation tensor. 
		 */
//		IMatrix smoothedB = smoothDom.getAnalysisModel().getSmoothedInternalVariablesOperator(shapes, smoothedShapes, coords, nodalDisplacements);

		// TODO Auto-generated method stub
		return null;
	}

	private IMatrix getGeometricTangentStiffness(SmoothingDomain sd) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalC(SmoothingDomain sd) throws Exception {
		throw new UnsupportedOperationException("Operation not supported");
	}

	@Override
	public IVector getF(SmoothingDomain smoothingDomain) throws Exception {
		// TODO Auto-generated method stub
		return super.getF(smoothingDomain);
	}






}
