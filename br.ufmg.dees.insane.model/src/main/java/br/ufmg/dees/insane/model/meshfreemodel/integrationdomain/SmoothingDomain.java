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

package br.ufmg.dees.insane.model.meshfreemodel.integrationdomain;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.ConstitutiveModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.meshfreemodel.supportdomain.SupportDomain;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

/**
 * A class representing a generic smoothing domain.
 * 
 * @author Lapo Gori
 * @since january 2018
 *
 */

public abstract class SmoothingDomain extends IntegrationDomain {

	/**
	 * The degeneration associated to this smoothing domain.
	 */
	private Degeneration dg;
	/**
	 * The analysis model associated to this smoothing domain.
	 */
	private AnalysisModel analysisModel;
	/**
	 * The constitutive model associated to this smoothing domain.
	 */
	private ConstitutiveModel constitutiveModel;
	/**
	 * The string for the map values associated to the length of the
	 * smoothing domain
	 */
	public static final String SMOOTHING_LENGTH = "SMOOTHING_LENGTH";
	/**
	 * The string for the map values associated to the area of the 
	 * smoothing domain.
	 */
	public static final String SMOOTHING_AREA = "SMOOTHING_AREA";
	/**
	 * The string for the map values associated to the volume of the 
	 * smoothing domain.
	 */
	public static final String SMOOTHING_VOLUME = "SMOOTHING_VOLUME";

	public SmoothingDomain() {
		super();
	}

	public SmoothingDomain(String id) {
		super(id);
	}

	/**
	 * Mount the stiffness matrix of this smoothing domain.
	 * @return the stiffness matrix of this smoothing domain
	 * @throws Exception exception
	 */
	public IMatrix getC() throws Exception {
		return ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getC(this);
	}

	/**
	 * Mount the incremental stiffness matrix of this smoothing domain.
	 * @return the stiffness matrix of this smoothing domain
	 * @throws Exception exception
	 */
	public IMatrix getIncrementalC() throws Exception {
		return ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getIncrementalC(this);
	}

	/**
	 * Mount the secant stiffness matrix of this smoothing domain.
	 * @return the stiffness matrix of this smoothing domain
	 * @throws Exception exception
	 */
	public IMatrix getTotalC() throws Exception {
		return ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getTotalC(this);
	}

	/**
	 * Returns the vector of internal force of this smoothing domain.
	 * @return vector of internal forces
	 * @throws Exception exception
	 */
	public IVector getF() throws Exception {
		IVector f = ((SupportDomain) this.dg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN)).getProblemDriver().getF(this);
		return f;
	}

	@Override
	public void init() {
		super.init();
		this.initDegeneration();
	}

	/**
	 * Initializes the degeneration of this smoothing domain. 
	 */
	protected abstract void initDegeneration();

	/**
	 * Returns the vector of internal variables at the smoothing domain degeneration.
	 * @return the vector of internal variables of the smoothing domain
	 */
	public IVector getPointInternalVariables() {

		SupportDomain generalSupportDomain = (SupportDomain) this.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
		//The shape functions associated to the central degeneration (evaluated for the local support domain)
		IMatrix shapeFunctions = (IMatrix) this.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);

		//The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
		IMatrix smoothedShapeFunctions = (IMatrix) this.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);

		//The coordinates of the nodes of the general support domain
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();

		//The nodal values of the field variables
		IVector nodalFieldVariables = generalSupportDomain.getStateVariables();

		//The smoothed internal variables operator
		IMatrix smoothedIntVarMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(
				shapeFunctions, smoothedShapeFunctions, nodalCoordinates, nodalFieldVariables);

		// IVector stateVar = generalSupportDomain.getStateVariables();
		IVector intVar = smoothedIntVarMatrix.mul(nodalFieldVariables);
		return intVar;

	}

	/**
	 * Returns a vector containing the dual internal variables evaluated at the 
	 * degeneration associated to this smoothing domain.
	 * @return a vector of dual internal variables
	 * @throws Exception exception
	 */
	public IVector getPointDualInternalVariables() throws Exception {
		return this.dg.mountDualInternalVariableVector(this.getPointInternalVariables());
	}

	/**
	 * 
	 * @return
	 * @throws Exception 
	 */
	public IVector getSecondPiolaKirchhoffDualInternalVariables() throws Exception {
		return this.dg.mountDualInternalVariableVector(this.getGreenLagrangeStrainTensor());
	}

	public IVector getGreenLagrangeStrainTensor() {
		//The general support domain
		SupportDomain generalSupportDomain = (SupportDomain) this.getDg().getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
		//The shape functions associated to the central degeneration (evaluated for the local support domain)
		IMatrix shapeFunctions = (IMatrix) this.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS);
		//The smoothed shape functions associated to the central degeneration (evaluated for the general support domain)
		IMatrix smoothedShapeFunctions = (IMatrix) this.getDg().getMeshFreeValues().get(Degeneration.MESHFREE_SHAPE_FUNCTIONS_SMOOTHED_DERIVATIVES);
		//The coordinates of the nodes of the general support domain
		IMatrix nodalCoordinates = generalSupportDomain.getLocalCartesianNodalCoordsMatrix();
		//The nodal values of the field variables
		IVector nodalFieldVariables = generalSupportDomain.getStateVariables();

		//The smoothed internal variables operator
//		IMatrix smoothedIntVarMatrix = generalSupportDomain.getAnalysisModel().getSmoothedInternalVariablesOperator(
//				shapeFunctions, smoothedShapeFunctions, nodalCoordinates);

		IVector stateVar = generalSupportDomain.getStateVariables();
//		IVector intVar = smoothedIntVarMatrix.mul(stateVar);
		return this.getAnalysisModel().getSmoothedGreenLagrangeStrainTensor(shapeFunctions, smoothedShapeFunctions, nodalCoordinates, nodalFieldVariables);
	}

	/**
	 * Return the degeneration.
	 * @return the degeneration
	 */
	public Degeneration getDg() {
		return dg;
	}

	/**
	 * Set the degeneration.
	 * @param dg the degeneration to set
	 */
	public void setDg(Degeneration dg) {
		if (dg instanceof PrescribedDegeneration) {
			try {
				this.dg = (Degeneration) ((PrescribedDegeneration) dg).clone();
			} catch (CloneNotSupportedException exception) {
				// TODO Auto-generated catch block
				exception.printStackTrace();
			}
		}
	}

	/**
	 * Returns the analysis model.
	 * @return the analysis model
	 */
	public AnalysisModel getAnalysisModel() {
		return analysisModel;
	}

	/**
	 * Set the analysis model.
	 * @param analysisModel the analysis model to set
	 */
	public void setAnalysisModel(AnalysisModel analysisModel) {
		this.analysisModel = analysisModel;
	}

	/**
	 * Returns the constitutive model.
	 * @return the constitutive model
	 */
	public ConstitutiveModel getConstitutiveModel() {
		return constitutiveModel;
	}

	/**
	 * Set the constitutive model.
	 * @param constitutiveModel the constitutive model to set
	 */
	public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
		this.constitutiveModel = constitutiveModel;
	}



}