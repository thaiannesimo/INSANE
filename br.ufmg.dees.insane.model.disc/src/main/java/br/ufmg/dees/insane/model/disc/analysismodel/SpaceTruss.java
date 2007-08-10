/*
* INSANE - Interactive Structural Analysis Environment
*
* Copyright (C) 2003-2005
* Universidade Federal de Minas Gerais
* Escola de Engenharia
* Departamento de Engenharia de Estruturas
* 
* Author's email :    insane@dees.ufmg.br
* Author's website :  http://www.dees.ufmg.br/insane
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
package br.ufmg.dees.insane.model.disc.analysismodel;

import java.text.DecimalFormat;
import java.util.ListIterator;

import br.ufmg.dees.insane.crossSection.CrossSection;
import br.ufmg.dees.insane.materialMedia.material.LinearElasticIsotropic;
import br.ufmg.dees.insane.model.disc.element.Element;
import br.ufmg.dees.insane.model.disc.element.FrameElement;
import br.ufmg.dees.insane.model.disc.element.force.ElementForce;
import br.ufmg.dees.insane.model.disc.fem.FemModel;
import br.ufmg.dees.insane.model.disc.node.Node;
import br.ufmg.dees.insane.model.disc.pointforce.PointForce;
import br.ufmg.dees.insane.model.disc.shape.Shape1DCart;
import br.ufmg.dees.insane.util.IMatrix;
import br.ufmg.dees.insane.util.IVector;

/**
*A class representing the analysis model of a space truss element.<p>
*
*The local Z axis of a space truss element lies is the global XZ plane.<br>
*The local Y axis of a space truss element is perpedicular to the local X and local Z axis.<br>
*If the element is vertical (global Y axis direction), the local Z axis is taken to be along the global Z axis.
*
*@author Fonseca, Flavio & Pitangueira, Roque
*@version 1.0
*@since September 2003
*@see model.discrete.element.FrameElement
*/


public class SpaceTruss extends FrameElmAnalysis {
	
	private static final long serialVersionUID = 1L;

	/** Constructs a SpaceTruss analysis model, sets its ndf to 3 and its valid equations to true in the positions 0, 1 and 2.*/
	public SpaceTruss() {
		type = "SpaceTruss";
		ndf = 3;
		validEquations[0] = true;
		validEquations[1] = true;
		validEquations[2] = true;
		validEquations[3] = false;
		validEquations[4] = false;
		validEquations[5] = false;
		dominion = 1;
	};
	
//********************************************************************************
	
	/** Returns the type of the Shape adequate to this type of AnalysisModel.
	*@return The type of the Shape adequate to this type of AnalysisModel.
	*/
	@Override
	public String getDefaultShapeType() {
		return ("Linear1DCart");
	}
	
//********************************************************************************
	
	/** Returns the nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*@param elm The FrameElement whose nodal rotation matrix is desired.
	*@return The nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix nodalRotationMatrix(FrameElement elm) {
		//A SpaceTruss element do not accept inclined supports (in this program)
		IMatrix mat = new IMatrix(6, 6);
		return (mat);
	};
	
//********************************************************************************
	
	/** Returns the local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.<br>
	*This matrix does not consider the possible liberations at the extremities of the FrameElement.
	*@param elm The FrameElement whose local stiffness matrix is desired.
	*@return The local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix localStiffnessMatrix(FrameElement elm){
		IMatrix mat = new IMatrix(6,6);
		mat.setZero();
		LinearElasticIsotropic elmMaterial = (LinearElasticIsotropic) elm.getMaterial();
		CrossSection elmCrossSection = elm.getCrossSection();
		
		//Setting the value of factor = (A*E/L)
		double factor = elmCrossSection.getArea() * elmMaterial.getMaterialValues(elmMaterial.ELASTICITY).doubleValue() / elm.getLength();
		
		//Setting the value of the matrix
		mat.setElement(0, 0, factor);
		mat.setElement(0, 3, -factor);
		mat.setElement(3, 0, -factor);
		mat.setElement(3, 3, factor);
		
		return(mat);
	};
	
//********************************************************************************
	
	/** Returns the corrected local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*This matrix is the same matrix calculated in the localStiffnessMatrix() method, because there is no liberation at extremities in a truss.
	*@param elm The FrameElement whose corrected local stiffness matrix is desired.
	*@return The corrected local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix localCorrectedStiffnessMatrix(FrameElement elm) {
		
		//There is no liberation at extremities in a Spatial Truss
		IMatrix mat = new IMatrix(4, 4);
		mat = localStiffnessMatrix(elm);
		return (mat);
		
	};
	
//********************************************************************************
	
	/** Returns the transformation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*@param elm The FrameElement whose transformation matrix is desired.
	*@return The transformation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix transformationMatrix(FrameElement elm){
		IMatrix mat = new IMatrix(6,6);
		mat.setZero();
		Node elmInitialNode = elm.getInitialNode();
		Node elmFinalNode = elm.getFinalNode();
		
		//Setting the value of cx
		double cx = (elmFinalNode.getCoord().x - elmInitialNode.getCoord().x) / elm.getLength();
		
		//Setting the value of cy
		double cy = (elmFinalNode.getCoord().y - elmInitialNode.getCoord().y) / elm.getLength();
		
		//Setting the value of cz
		double cz = (elmFinalNode.getCoord().z - elmInitialNode.getCoord().z) / elm.getLength();
		
		//Setting the value of cxz
		double cxz = java.lang.Math.sqrt(cx * cx + cz * cz);
		
		//Setting the value of the matrix for a non-vertical element
		if (cy!=1 && cy!=-1) {
			mat.setElement(0, 0, cx);
			mat.setElement(0, 1, cy);
			mat.setElement(0, 2, cz);
			mat.setElement(1, 0, -cx * cy / cxz);
			mat.setElement(1, 1, cxz);
			mat.setElement(1, 2, -cy * cz / cxz);
			mat.setElement(2, 0, -cz / cxz);
			mat.setElement(2, 2, cx / cxz);
			mat.setElement(3, 3, cx);
			mat.setElement(3, 4, cy);
			mat.setElement(3, 5, cz);
			mat.setElement(4, 3, -cx * cy / cxz);
			mat.setElement(4, 4, cxz);
			mat.setElement(4, 5, -cy * cz / cxz);
			mat.setElement(5, 3, -cz / cxz);
			mat.setElement(5, 5, cx / cxz);
		}
		
		//Setting the value of the matrix for a vertical element
		else {
			mat.setElement(0, 1, cy);
			mat.setElement(1, 0, -cy);
			mat.setElement(2, 2, 1);
			mat.setElement(3, 4, cy);
			mat.setElement(4, 3, -cy);
			mat.setElement(5, 5, 1);
		};
		
		return(mat);
	};
	
//********************************************************************************
	
	/** Mounts the shape function matrix accordingly to this AnalysisModel type with the values of two IVectors.<br>
	*The first IVector must contain the shape functions values which will be put in the upper part of the matrix.<br>
	*The second IVector must contain the shape functions values which will be put in the lower part of the matrix (related to the derivated shape functions).
	*@param n1 A IVector containing the shape functions values which will be put in the upper part of the matrix.
	*@param n2 A IVector containing the shape functions values which will be put in the upper part of the matrix.
	*@return The shape function matrix accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix mountMatrixN(IVector n1, IVector n2) {
		IMatrix n = new IMatrix(3, 6);
		n.setZero();
		n.setElement(0, 0, n1.getElement(0));
		n.setElement(1, 1, n1.getElement(0));
		n.setElement(2, 2, n1.getElement(0));
		n.setElement(0, 3, n1.getElement(1));
		n.setElement(1, 4, n1.getElement(1));
		n.setElement(2, 5, n1.getElement(1));
		return (n);
	};
	
//********************************************************************************
	
	/** Mounts the shape function matrix accordingly to this AnalysisModel type with the values of one IVector.<br>
	*The IVector must contain the shape functions values which will be put in the upper part of the matrix.<br>
	*The value zero will be put in the lower part of the matrix (related to the derivated shape functions).
	*@param n1 A IVector containing the shape functions values which will be put in the upper part of the matrix.
	*@return The shape function matrix accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix mountMatrixN(IVector n1) {
		IMatrix n = new IMatrix(3, 6);
		n.setZero();
		n.setElement(0, 0, n1.getElement(0));
		n.setElement(1, 1, n1.getElement(0));
		n.setElement(2, 2, n1.getElement(0));
		n.setElement(0, 3, n1.getElement(1));
		n.setElement(1, 4, n1.getElement(1));
		n.setElement(2, 5, n1.getElement(1));
		return (n);
	};
	
//********************************************************************************
	
	/** Returns the local equivalent nodal force vector of the specified FrameElement, accordingly to this AnalysisModel type.
	*This vector does not consider the possible liberations at the extremities of the FrameElement.
	*@param elm The FrameElement whose local equivalent nodal force vector is desired.
	*@return The local equivalent nodal force vector of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IVector localEquivalentForceVector(FrameElement elm) {
		IVector lEqForce = new IVector(6);
		IVector a = new IVector(3);
		IVector b = new IVector(3);
		IVector v1;
		IVector v2;
		IVector f1 = new IVector(6);
		IVector f2 = new IVector(6);
		IMatrix n;
		IMatrix n1;
		IMatrix n2;
		Shape1DCart shp = (Shape1DCart) elm.getShape();
		
		//Calculating equivalent forces for elmPointForces
		PointForce elmPF;
		ListIterator<PointForce> elmPFs = elm.getElmPointForcesList().listIterator();
		while (elmPFs.hasNext()) {
			elmPF = elmPFs.next();
			
			//Setting the values for a vector (fe = N * a)
			a.setElement(0, elmPF.getForce(0));
			a.setElement(1, elmPF.getForce(1));
			a.setElement(2, elmPF.getForce(2));
			
			v1 = shp.getShapeFunction(elm, elmPF.getCoord().x);
			n = mountMatrixN(v1);
			n.transpose();
			f1.mul(n, a);
			lEqForce.add(f1);
		};
		
		//Calculating equivalent forces for elementForces
		a.zero();
		ElementForce bf;
		PointForce pf1;
		PointForce pf2;
		ListIterator<ElementForce> bfs = elm.getElmLineForcesList().listIterator();
		while (bfs.hasNext()) {
			bf = bfs.next();
			pf1 = bf.getPointForcesList().get(0);
			pf2 = bf.getPointForcesList().get(1);
			
			//Setting the values of the vectors a and b (lEFV = IntegratedShapeFunctionMultX * a + IntegratedShapeFunction * b)
			a.setElement(0, (pf2.getForce(0) - pf1.getForce(0)) / (pf2.getCoord().x - pf1.getCoord().x));
			a.setElement(1, (pf2.getForce(1) - pf1.getForce(1)) / (pf2.getCoord().x - pf1.getCoord().x));
			a.setElement(2, (pf2.getForce(2) - pf1.getForce(2)) / (pf2.getCoord().x - pf1.getCoord().x));
			b.setElement(0, -(a.getElement(0)) * pf2.getCoord().x + pf2.getForce(0));
			b.setElement(1, -(a.getElement(1)) * pf2.getCoord().x + pf2.getForce(1));
			b.setElement(2, -(a.getElement(2)) * pf2.getCoord().x + pf2.getForce(2));
			
			v1 = shp.getIntegratedShapeFunctionMultX(elm, pf1.getCoord().x, pf2.getCoord().x);
			v2 = shp.getIntegratedShapeFunction(elm, pf1.getCoord().x, pf2.getCoord().x);
			n1 = mountMatrixN(v1);
			n2 = mountMatrixN(v2);
			n1.transpose();
			n2.transpose();
			f1.mul(n1, a);
			f2.mul(n2, b);
			f1.add(f2);
			lEqForce.add(f1);
		};
		
		//Calculating equivalent forces for temperature changes
		LinearElasticIsotropic mat = (LinearElasticIsotropic) elm.getMaterial();
		CrossSection cs = elm.getCrossSection();
		f1.zero();
		double factor = mat.getMaterialValues(mat.ELASTICITY).doubleValue() * mat.getMaterialValues(mat.THERMAL_COEFF).doubleValue() * cs.getArea() * elm.getDeltaTemp(1);
		f1.setElement(0, -factor);
		f1.setElement(3, factor);
		lEqForce.add(f1);
		
		//Calculating equivalent forces for prescribed displacements on elements
		f1.zero();
		n1 = localCorrectedStiffnessMatrix(elm);
		v1 = elm.getElmPreDisplacement();
		f2.zero();
		int j = 0;
		for (int i=0; i<6; i++) {
			if (validEquations[i]) {
				f2.setElement(j, v1.getElement(i));
				f2.setElement(j+3, v1.getElement(i+6));
				j++;
			};
		};
		f1.mul(n1, f2);
		lEqForce.add(f1);
		
		//Adding initial nodal force
		f1.setElement(0, elm.getInitialNodalForce(0));
		f1.setElement(1, elm.getInitialNodalForce(1));
		f1.setElement(2, elm.getInitialNodalForce(2));
		f1.setElement(3, elm.getInitialNodalForce(6));
		f1.setElement(4, elm.getInitialNodalForce(7));
		f1.setElement(5, elm.getInitialNodalForce(8));
		lEqForce.add(f1);
		
		return (lEqForce);
	};
	
//********************************************************************************
	
	/** Returns the corrected local equivalent nodal force vector of the specified FrameElement, accordingly to this AnalysisModel type.
	*This vector is the same vector calculated in the localEquivalentForceVector() method, because there is no liberation at extremities in a truss.
	*@param elm The FrameElement whose corrected local equivalent nodal force vector is desired.
	*@return The corrected local equivalent nodal force vector of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IVector localCorrectedEquivalentForceVector(FrameElement elm) {
		
		//There is no liberation at extremities in a Spatial Truss
		return (localEquivalentForceVector(elm));
		
	};
	
//********************************************************************************
	
	/** Prints in the screen a table with the valid nodal displacements for this AnalysisModel type.
	*@param mod The FemModel which contains the data to be printed.
	*/
	@Override
	public void printDisplacements(FemModel mod) {
		DecimalFormat fmt = new DecimalFormat();
		fmt.applyPattern("0.000E00");
		Node node;
		ListIterator<Node> nodes = mod.getNodesList().listIterator();
		System.out.println("NODE DISPLACEMENTS:");
		System.out.println("Node" +"\t"+ "Dx" +"\t\t"+ "Dy" +"\t\t"+ "Dz");
		while (nodes.hasNext()) {
			node = nodes.next();
			System.out.println("Node " + node.getLabel() +"\t"+ fmt.format(node.getDisplacement(0)) +"\t\t"+ fmt.format(node.getDisplacement(1)) +"\t\t"+ fmt.format(node.getDisplacement(2)));
		};
		System.out.println("\t");
	};
	
//********************************************************************************
	
	/** Prints in the screen a table with the valid actions at elements' extremities for this AnalysisModel type.
	*@param mod The FemModel which contains the data to be printed.
	*/
	@Override
	public void printActionsAtExtremities(FemModel mod) {
		DecimalFormat fmt = new DecimalFormat();
		fmt.applyPattern("####0.000");
		System.out.println("ACTIONS AT ELEMENTS' EXTREMITIES:");
		FrameElement elm;
		ListIterator<Element> elms = mod.getElementsList().listIterator();
		System.out.println("\t|----------------- INITIAL NODE -----------------|" + "\t\t|------------------ FINAL NODE ------------------|");
		System.out.println("Elm" +"\t"+ "Fx" +"\t\t"+ "Fy" +"\t\t"+ "Fz" +"\t\t"+ "Fx" +"\t\t"+ "Fy" +"\t\t"+ "Fz");
		while (elms.hasNext()) {
			elm = (FrameElement) elms.next();
			System.out.println("Elm " + elm.getLabel() +"\t"+ fmt.format(elm.getActionAtExtremity(0)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(1)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(2)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(6)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(7)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(8)));
		};
		System.out.println("\t");
	};
	
//********************************************************************************
	
	/** Prints in the screen a table with the valid support reactions for this AnalysisModel type.
	*@param mod The FemModel which contains the data to be printed.
	*/
	@Override
	public  void printReactions(FemModel mod) {
		DecimalFormat fmt = new DecimalFormat();
		fmt.applyPattern("####0.000");
		Node node;
		
		//Forces on inelastic supports
		ListIterator<Node> nodes = mod.getNodesList().listIterator();
		System.out.println("REACTIONS ON INELASTIC SUPPORTS:");
		System.out.println("Node" +"\t"+ "Fx" +"\t\t"+ "Fy" +"\t\t"+ "Fz");
		boolean anyRestraint = false;
		while (nodes.hasNext()) {
			node = nodes.next();
			boolean hasRestraint = false;
			for (int i=0; i<6; i++)
				if (node.getRestraint(i)) {
					hasRestraint = true;
					anyRestraint = true;
				};
			if (hasRestraint)
				System.out.println("Node " + node.getLabel() +"\t"+ fmt.format(node.getReaction(0)) +"\t\t"+ fmt.format(node.getReaction(1)) +"\t\t"+ fmt.format(node.getReaction(2)));
		};
		if (!anyRestraint)
			System.out.println("THERE IS NO INELASTIC SUPPORT.");
		System.out.println("\t");
		
		//Forces on elastic supports
		nodes = mod.getNodesList().listIterator();
		System.out.println("REACTIONS ON ELASTIC SUPPORTS:");
		System.out.println("Node" +"\t"+ "Fx" +"\t\t"+ "Fy" +"\t\t"+ "Fz");
		boolean anySpring = false;
		while (nodes.hasNext()) {
			node = nodes.next();
			boolean hasSpring = false;
			double[] eReac = new double[6];
			for (int i=0; i<6; i++)
			if (node.getSpring(i)!=0) {
				hasSpring = true;
				anySpring = true;
				eReac[i] = - node.getDisplacement(i) * node.getSpring(i);
			};
			if (hasSpring)
				System.out.println("Node " + node.getLabel() +"\t"+ fmt.format(eReac[0]) +"\t\t"+ fmt.format(eReac[1]) +"\t\t"+ fmt.format(eReac[2]));
		};
		if (!anySpring)
			System.out.println("THERE IS NO ELASTIC SUPPORT.");
		System.out.println("\t");
	};
	
//********************************************************************************

}
