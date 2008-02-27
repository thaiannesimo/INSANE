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

import java.util.ListIterator;

import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing a parametric element.
 * @author Marcelo Lucas, Roque Pitangueira, Flavio Fonseca
 * @since June 2004, last modified September 2007
 */
public abstract class ParametricElement extends Element {

	/** The Integration Order of this Element. */
	private int[] integrationOrder;

	/**
	 * Constructs a Parametric Element.
	 */	
	public ParametricElement() {
		integrationOrder = new int[3];
	}

	/**
	 * Gets the integration order of this element.
	 * @return Returns the integration order of this element.
	 */
	public int[] getIntegrationOrder() {
		return this.integrationOrder;
	}

	/**
	 * Sets the integration order of this element.
	 * @param io The IntegrationOrder to set.
	 */
	public void setIntegrationOrder(int[] io) {
		this.integrationOrder = io;
	}

	/** {@inheritDoc} */
	@Override
	public abstract void initDegenerations();

	/** {@inheritDoc} */
	@Override
	public double[] getStateVariables() {
		double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
		ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
		int j = 0;
		while (nodes.hasNext()) {
			int k = 0;
			ElementNode node = nodes.next();
			PointValues pv = node.getNodeValues(Node.DOF_LABELS);
			for (int i = 0; i < pv.getSize(); i++) {
				elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
				k++;
			}
			j = (j + pv.getSize());
		}
		return (elmNodeStateVariables);
	}

	/** {@inheritDoc} */
	@Override
	public IVector getDegenerationInternalVariables(Degeneration dg) {
		return this.getPointInternalVariables(dg);
	}

	/** 
	 * Returns the Dual Internal Variables in a degeneration.
	 * @param dg The degeneration.
	 * @return The IVector containing the Dual Internal Variables in a material point
	 * @throws Exception An Exception can be thrown
	 */
	public IVector getDegenerationDualInternalVariables(Degeneration dg) throws Exception {
		return dg.mountDualInternalVariableVector(this.getPointInternalVariables(dg));
	}

	/** 
	 * Returns the Cacuhy Dual Internal Variables in a degeneration.
	 * @param dg The degeneration.
	 * @return The IVector containing the Cauchy Dual Internal Variables in a material point
	 * @throws Exception An Exception can be thrown
	 */
	public IVector getDegenerationCauchyDualInternalVariables(Degeneration dg) throws Exception {
		return dg.mountDualInternalVariableVector(this.getPointAlmansiInternalVariables(dg));
	}
	
	/** 
	 * Returns the Second Piola-Kirchhoff Dual Internal Variables in a degeneration.
	 * @param dg The degeneration.
	 * @return The IVector containing the Second Piola-Kirchhoff Dual Internal Variables in a material point
	 * @throws Exception An Exception can be thrown
	 */
	public IVector getDegenerationPiolaDualInternalVariables(Degeneration dg) throws Exception {
		return dg.mountDualInternalVariableVector(this.getPointGreenInternalVariables(dg));
	}

	/** {@inheritDoc} */
	@Override
	public IVector getMPInternalVariables(Degeneration dg, String mplabel) {
		return dg.getMPInternalVariables(mplabel, this.getDegenerationInternalVariables(dg));
	}

	/** {@inheritDoc} */
	@Override
	public IVector getMPDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
		return dg.getMPDualInternalVariables(mplabel, this.getMPInternalVariables(dg, mplabel));
	}

	/** 
	 * Returns the array containing the DualInternalVariables in all degenerations. 
	 * @return mpDualInternalVariables The active stress in all degenerations.
	 * @throws Exception An Exception can be thrown
	 */
	public double[][] getDegenerationsDualInternalVariables() throws Exception {
		Degeneration degeneration;
		double[][] dgDualInternalVariables = new double[getDegenerations().size()][(this.getAnalysisModel().getNumberOfDualInternalVariables())];
		ListIterator<Degeneration> dgs = getDegenerations().listIterator();
		int i = 0;
		while (dgs.hasNext()) {
			degeneration = dgs.next();
			for (int j = 0; j < (this.getAnalysisModel().getNumberOfDualInternalVariables()); j++) {
				dgDualInternalVariables[i][j] = (this.getDegenerationDualInternalVariables(degeneration)).getElement(j);
			}
			i++;
		}
		return dgDualInternalVariables;
	}

	/** {@inheritDoc} */
	@Override
	public void update() {
		ListIterator<Degeneration> mps = getDegenerations().listIterator();
		while (mps.hasNext()) {
			Degeneration degeneration = mps.next();
			degeneration.update();
		}
	}

	/** {@inheritDoc} */
	@Override
	public IVector getCartesianPointCoords(double[] point) {
		IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix()));
		IVector pointCoords = new IVector(matrixN.getNumRow());
		pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
		return pointCoords;
	}

	/** {@inheritDoc} */
	@Override
	public abstract double getElmCoefficient();

	/** {@inheritDoc} */
	@Override
	public abstract void addDegeneration(Degeneration dg);

	/** {@inheritDoc} */
	@Override
	public void init() {
		//initializing integration order
		this.initIntegrationOrder();

		//creating correct number of degenerations
		int dgNumber = this.integrationOrder[0];
		if (this.integrationOrder[1] != 0) {
			dgNumber = dgNumber * this.integrationOrder[1]; 
		}
		if (this.integrationOrder[2] != 0) {
			dgNumber = dgNumber * this.integrationOrder[2];
		}
		for (int i = 1; i < dgNumber; i++) {
			this.addDegeneration(this.getDegenerations().get(0));
		}

		super.init();
	}

	/**
	 * Inits the integration order of this element with the default integration order
	 * informed by the shape. If another integration order was previously informed,
	 * as to reduce it, this method does nothing.
	 */
	private void initIntegrationOrder() {
		if (integrationOrder[0] == 0) {
			int[] defaultIO = this.getShape().getDerivedIntegrationOrder();
			for (int i = 0; i < defaultIO.length; i++) {
				integrationOrder[i] = defaultIO[i];
			}
		}
	}
	
	/** {@inheritDoc} */
	@Override
	public void setStepConvergenceTrue() {
		ListIterator<Degeneration> mps = getDegenerations().listIterator();
		while (mps.hasNext()) {
			Degeneration degeneration = mps.next();
			degeneration.setStepConvergenceTrue();
		}
	}

//	/** {@inheritDoc} */
//	@Override
//	public IPoint3d toLocal(IPoint3d p) {
//		//TODO
//		return p;
//	}
//
//	/** {@inheritDoc} */
//	@Override
//	public IPoint3d toGlobal(IPoint3d p) {
//		//TODO
//		return p;
//	}

}
