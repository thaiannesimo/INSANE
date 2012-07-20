/*
 * INSANE - Interactive Structural Analysis Environment
 *
 * Copyright (C) 2003-2012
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.analysisModel.LinkAnalysisModel;
import br.ufmg.dees.insane.analysisModel.PlaneTruss;
import br.ufmg.dees.insane.analysisModel.SpaceTruss;
import br.ufmg.dees.insane.materialMedia.degeneration.CrossSection;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.BondMaterial;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.load.ElementLoad;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.Frame;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointValues.DoublePointValues;
import br.ufmg.dees.insane.util.pointValues.PointValueArray;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.scalarFunction.Increment;

/**
 * A class representing a Link Bond element.
 * 
 * @author Saulo Silvestre de Castro
 * @since Junho 2012
 */

public class LinkElement extends Element {

	private BondMaterial material;
	private double [] orientation;
	private static final long serialVersionUID = 1L;

	
	/**
	 * Constructs a LinkElement.
	 */
	public LinkElement() {
		material= new BondMaterial();
		orientation = new double[3];
	}
	
	/**
	 * @return the orientation
	 */
	public double[] getOrientation() {
		return orientation;
	}

	/**
	 * @param orientation the orientation to set
	 */
	public void setOrientation(double[] orientation) {
		this.orientation = orientation;
	}

	/**
	 * @return the material
	 */
public BondMaterial getMaterial() {
		return material;
	}

	/**
	 * @param material the material to set
	 */
public void setMaterial(BondMaterial material) {
		this.material = material;
	}

public double[] getTangenteModulus(double slipX,double slipY,double slipZ){
	double[] TgMod = new double[3];
	
	TgMod[0]=material.getLawX().getTangentModulus(slipX);
	TgMod[1]=material.getLawX().getTangentModulus(slipY);
	TgMod[2]=material.getLawX().getTangentModulus(slipZ);
	
	
	return TgMod;
}

public double[] getSecantModulus(double slipX,double slipY,double slipZ){
	double[] TgMod = new double[3];
	
	TgMod[0]=material.getLawX().getSecantModulus(slipX);
	TgMod[1]=material.getLawX().getSecantModulus(slipY);
	TgMod[2]=material.getLawX().getSecantModulus(slipZ);
	
	return TgMod;
}

public double[] getStress(double slipX,double slipY,double slipZ){
	double[] stress = new double[3];
	
	stress[0]=material.getLawX().getStress(slipX);
	stress[1]=material.getLawX().getStress(slipY);
	stress[2]=material.getLawX().getStress(slipZ);
	
	return stress;
}


	/** {@inheritDoc} */
	@Override
	public void update() {
	}

	/** {@inheritDoc} 
	 * doesn't apply this element
	 */
	@Override
	public double getElmCoefficient() {
		return 0;
	}


	/**
	 * doesn't apply this element
	 **/
	@Override
	public void initDegenerations() {

	}

	

	/** {@inheritDoc} */
	@Override
	public IVector getCartesianPointCoords(double[] point) {
		IVector pointCoords = new IVector(3);
		ElementNode node = this.getIncidence().get(0);
		if (point[0] == 1) {
			node = this.getIncidence().get(1);
		}
		pointCoords.setElement(0, node.getX());
		pointCoords.setElement(1, node.getY());
		pointCoords.setElement(2, node.getZ());
		return pointCoords;
	}

	/**
	* doesn't apply this element
	*/
	
	public IPoint3d getNaturalCoords(IPoint3d cartCoord) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getCartesianNodalCoordsMatrix() {
		IMatrix cN = new IMatrix(this.getIncidence().size(), 3);
		ListIterator<ElementNode> nds = this.getIncidence().listIterator();
		int position = 0;
		while (nds.hasNext()) {
			Node node = nds.next();
			for (int i = 0; i < 3; i++) {
				cN.setElement((position), i, node.getCoords()[i]);
			}
			position++;
		}
		return (cN);
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
		IMatrix cN = new IMatrix(this.getIncidence().size(), 3);
		ListIterator<ElementNode> nds = this.getIncidence().listIterator();
		int position = 0;

		StringPointValues dof = this.getAnalysisModel().getDOFLabels(1).get(0);
		int indexDx = -1;
		int indexDy = -1;
		int indexDz = -1;
		for (int i = 0; i < dof.getSize(); i++) {
			if (dof.getStringPointValue(i).equals("dx")) {
				indexDx = i;
			} else if (dof.getStringPointValue(i).equals("dy")) {
				indexDy = i;
			} else if (dof.getStringPointValue(i).equals("dz")) {
				indexDz = i;
			}
		}
		while (nds.hasNext()) {
			Node node = nds.next();
			double dx = 0;
			double dy = 0;
			double dz = 0;
			if (indexDx >= 0) {
				dx = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexDx);
			}
			if (indexDy >= 0) {
				dy = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexDy);
			}
			if (indexDz >= 0) {
				dz = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexDz);
			}
			cN.setElement((position), 0, node.getCoords()[0] + dx);
			cN.setElement((position), 1, node.getCoords()[1] + dy);
			cN.setElement((position), 2, node.getCoords()[2] + dz);
			position++;
		}
		return (cN);
	}

	/** {@inheritDoc} */
	@Override
	public IVector getUpdatedCartesianNodalCoordsVector() {
		IVector elmNodeCoords = new IVector(3 * this.getIncidence().size());
		ListIterator<ElementNode> nodes = this.getIncidence().listIterator();
		int j = 0;
		while (nodes.hasNext()) {
			ElementNode node = nodes.next();
			for (int i = 0; i < 3; i++) {
				elmNodeCoords.setElement(i + j, node.getCoords()[i] + node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i));
			}
			j = j + 3;
		}
		return (elmNodeCoords);
	}

	
	/**
	 * Returns this Frame Element's actions at extremities at previous iteration.<br>
	 * Used in non-linear analysis.
	 * @return An IVector containing the actions at extremities
	 */
	public IVector getStressPreviousIteration() {
    return null;
	}

/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof LinkAnalysisModel) {
			return true;
		}
		return false;
	}

	/** 
	 * Transforms a point from local to global coordinate system.
	 * @param p A point in local coordinate system
	 * @return The point in global coordinate system.
	 */
	public IPoint3d toGlobal(IPoint3d p) {
		IVector pVector = p.toVector();
		IPoint3d initialNode = this.getIncidence().get(0).getPoint();
		IMatrix rotation = this.getAnalysisModel().getRotationMatrix(null, this.getCartesianNodalCoordsMatrix());
		rotation.transpose();
		IVector temp = new IVector(pVector.getSize()); 
		temp.mul(rotation, pVector);
		temp.add(initialNode.toVector());
		return (new IPoint3d(temp.getElement(0), temp.getElement(1), temp.getElement(2)));
	}

	/** 
	 * Transforms a point from global to local coordinate system.
	 * @param  p A point in global coordinate system
	 * @return The point in local coordinate system.
	 */
	public IPoint3d toLocal(IPoint3d p) {
		IVector pVector = p.toVector();
		IPoint3d initialNode = this.getIncidence().get(0).getPoint();
		IMatrix rotation = this.getAnalysisModel().getRotationMatrix(null, this.getCartesianNodalCoordsMatrix());
		IVector aux = initialNode.toVector();
		aux.scale(-1.0);
		pVector.add(aux);
		pVector.mul(rotation, pVector);
		return (new IPoint3d(pVector.getElement(0), pVector.getElement(1), pVector.getElement(2)));
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getNodalPointDualInternalVariables() throws Exception {
		// get the element nodal internal forces
		IVector initialForces;
		try {
			initialForces = ((Frame) this.getProblemDriver()).getLocalF(this);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		int nDOF = this.getAnalysisModel().getDOFLabels().getSize();
		IMatrix forces = new IMatrix(nDOF, 2);
		for (int i = 0; i < nDOF; i++) {
			forces.setElement(i, 0, initialForces.getElement(i));
			forces.setElement(i, 1, initialForces.getElement(i+nDOF));
		}
		return forces;
	}

	@Override
	public void addDegeneration(Degeneration dg) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a,
			ArrayList<Double> d) {
		// TODO Auto-generated method stub
		return null;
	}
}
