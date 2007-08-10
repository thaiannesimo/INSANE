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
*A class representing the analysis model of a grid element.<p>
*
*<b>The grid must be in the XZ plan and the loads in the Y direction.</b><p>
*
*The local Y axis of a beam element is parallel to the global Y axis, with the same direction.<br>
*The local Z axis of a beam element is perpendicular to the local X axis (initial node - final node direction) and to the local Z axis.<br>
*
*@author Fonseca, Flavio & Pitangueira, Roque
*@version 1.0
*@since September 2003
*@see model.discrete.element.FrameElement
*/


public class Grid extends FrameElmAnalysis {
	
	private static final long serialVersionUID = 1L;

	/** Constructs a Grid analysis model, sets its ndf to 3 and its valid equations to true in the positions 1, 3 and 5.*/
	public Grid() {
		type = "Grid";
		ndf = 3;
		validEquations[0] = false;
		validEquations[1] = true;
		validEquations[2] = false;
		validEquations[3] = true;
		validEquations[4] = false;
		validEquations[5] = true;
		dominion = 1;
	};
	
//********************************************************************************
	
	/** Returns the type of the Shape adequate to this type of AnalysisModel.
	*@return The type of the Shape adequate to this type of AnalysisModel.
	*/
	@Override
	public String getDefaultShapeType() {
		return ("LinearCubic1DCart");
	}
	
//********************************************************************************
	
	/** Returns the nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*@param elm The FrameElement whose nodal rotation matrix is desired.
	*@return The nodal rotation matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix nodalRotationMatrix(FrameElement elm) {
		IMatrix mat = new IMatrix(6, 6);
		double ia = elm.getInitialNode().getAngle() * Math.PI / 180;
		double fa = elm.getFinalNode().getAngle() * Math.PI / 180;
		mat.setElement(1, 1, Math.cos(ia));
		mat.setElement(1, 2, Math.sin(ia));
		mat.setElement(2, 1, -Math.sin(ia));
		mat.setElement(2, 2, Math.cos(ia));
		mat.setElement(4, 4, Math.cos(fa));
		mat.setElement(4, 5, Math.sin(fa));
		mat.setElement(5, 4, -Math.sin(fa));
		mat.setElement(5, 5, Math.cos(fa));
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
		
		//Setting the value of gj = (G*Ix)
		double gj = elmMaterial.getMaterialValues(elmMaterial.SHEAR_MODULUS).doubleValue() * elmCrossSection.getIx();
		
		//Setting the value of ei = (E*Iz)
		double ei = elmMaterial.getMaterialValues(elmMaterial.ELASTICITY).doubleValue() * elmCrossSection.getIz();
		
		//Setting the value of the upper triangular part of the matrix
		mat.setElement(0, 0, 12*ei/Math.pow(elm.getLength(), 3));
		mat.setElement(0, 2, 6*ei/Math.pow(elm.getLength(), 2));
		mat.setElement(0, 3, -12*ei/Math.pow(elm.getLength(), 3));
		mat.setElement(0, 5, 6*ei/Math.pow(elm.getLength(), 2));
		mat.setElement(1, 1, gj/elm.getLength());
		mat.setElement(1, 4, -gj/elm.getLength());
		mat.setElement(2, 2, 4*ei/elm.getLength());
		mat.setElement(2, 3, -6*ei/Math.pow(elm.getLength(), 2));
		mat.setElement(2, 5, 2*ei/elm.getLength());
		mat.setElement(3, 3, 12*ei/Math.pow(elm.getLength(), 3));
		mat.setElement(3, 5, -6*ei/Math.pow(elm.getLength(), 2));
		mat.setElement(4, 4, gj/elm.getLength());
		mat.setElement(5, 5, 4*ei/elm.getLength());
		
		//Setting the value of the lower triangular part of the matrix (symmetry)
		for (int i=0; i<6; i++)
			for (int k=0; k<i; k++)
				mat.setElement(i, k, mat.getElement(k, i));
		
		return (mat);
	};
	
//********************************************************************************
	
	/** Returns the corrected local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*This matrix is corrected to consider the liberations at the extremities of the FrameElement.
	*@param elm The FrameElement whose corrected local stiffness matrix is desired.
	*@return The corrected local stiffness matrix of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IMatrix localCorrectedStiffnessMatrix(FrameElement elm) {
		
		IMatrix mat = new IMatrix(6, 6);
		IMatrix mat2 = new IMatrix(6, 6);
		mat2.setZero();
		
		mat = localStiffnessMatrix(elm);
		
		//Changing stiffness matrix because of liberations at extremity
		int l=-1;
		double kmj, klj, kll, kml;
		for (int i=0; i<12; i++) {
			if (i<6 && getValidEquation(i))
				l++;
			if (i>5 && getValidEquation(i-6))
				l++;
			if (elm.getLiberation(i)) {
				kll = mat.getElement(l, l);
				for (int j=0; j<6; j++) {
					for (int m=0; m<6; m++) {
						kmj = mat.getElement(m, j);
						klj = mat.getElement(l ,j);
						kml = mat.getElement(m, l);
						mat2.setElement(m, j, kmj - (klj / kll) * kml);
					};
				};
			mat.set(mat2);
			};
		};
		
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
		
		//Setting the value of cos
		double cos = (elmFinalNode.getCoord().x - elmInitialNode.getCoord().x) / elm.getLength();
		
		//Setting the value of sen
		double sen = (elmFinalNode.getCoord().z - elmInitialNode.getCoord().z) / elm.getLength();
		
		//Setting the value of the matrix
		mat.setElement(0, 0, 1.0);
		mat.setElement(1, 1, cos);
		mat.setElement(1, 2, sen);
		mat.setElement(2, 1, -sen);
		mat.setElement(2, 2, cos);
		mat.setElement(3, 3, 1.0);
		mat.setElement(4, 4, cos);
		mat.setElement(4, 5, sen);
		mat.setElement(5, 4, -sen);
		mat.setElement(5, 5, cos);
		
		return (mat);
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
		n.setElement(0, 0, n1.getElement(2));
		n.setElement(0, 2, n1.getElement(3));
		n.setElement(0, 3, n1.getElement(4));
		n.setElement(0, 5, n1.getElement(5));
		n.setElement(1, 1, n1.getElement(0));
		n.setElement(1, 4, n1.getElement(1));
		n.setElement(2, 0, n2.getElement(2));
		n.setElement(2, 2, n2.getElement(3));
		n.setElement(2, 3, n2.getElement(4));
		n.setElement(2, 5, n2.getElement(5));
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
        n.setElement(0, 0, n1.getElement(2));
        n.setElement(0, 2, n1.getElement(3));
        n.setElement(0, 3, n1.getElement(4));
        n.setElement(0, 5, n1.getElement(5));
        n.setElement(1, 1, n1.getElement(0));
        n.setElement(1, 4, n1.getElement(1));
        return (n);
    };
	
    
//  ********************************************************************************
    
    /** Returns the B matrix related to analysis model type 
        *@param dg The vector containing global derivates of shape functions.
        *@return The matrix B 
        */
        @Override
		public IMatrix mountBMatrix(IVector dg) {       
            IMatrix b = new IMatrix(2,6);
            b.setZero();
            b.setElement(0, 0, dg.getElement(0));
            b.setElement(0, 3, dg.getElement(1));
            b.setElement(1, 1, dg.getElement(2));
            b.setElement(1, 2, dg.getElement(3));
            b.setElement(1, 4, dg.getElement(4));
            b.setElement(1, 5, dg.getElement(5));
            return(b);
        };    
   
        
        
        /** Mounts the matrix of the material properties for the analysis model type.
         *@param a The matrix of material properties.
         *@return matrix D related to analysis model type 
         */
         @Override
		public IMatrix mountDMatrix(double[][] a, CrossSection cs) {
             IMatrix d = new IMatrix(2,2);
             d.setZero();
             d.setElement(0,0,a[3][3]*cs.getIx());
             d.setElement(1,1,a[0][0]*cs.getIz());          
             return d;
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
			a.setElement(0, elmPF.getForce(1));
			a.setElement(1, elmPF.getForce(3));
			a.setElement(2, elmPF.getForce(5));
			
			v1 = shp.getShapeFunction(elm, elmPF.getCoord().x);
			v2 = shp.getDerivedShapeFunction(elm, elmPF.getCoord().x);
			n = mountMatrixN(v1, v2);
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
			a.setElement(0, (pf2.getForce(1) - pf1.getForce(1)) / (pf2.getCoord().x - pf1.getCoord().x));
			a.setElement(1, (pf2.getForce(3) - pf1.getForce(3)) / (pf2.getCoord().x - pf1.getCoord().x));
			a.setElement(2, 0);
			b.setElement(0, -(a.getElement(0)) * pf2.getCoord().x + pf2.getForce(1));
			b.setElement(1, -(a.getElement(1)) * pf2.getCoord().x + pf2.getForce(3));
			b.setElement(2, 0);
			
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
		if (cs.getHeight()!=0) {
			f1.zero();
			double factor = mat.getMaterialValues(mat.ELASTICITY).doubleValue() * mat.getMaterialValues(mat.THERMAL_COEFF).doubleValue() * cs.getIz() / cs.getHeight() * (elm.getDeltaTemp(2) - elm.getDeltaTemp(0));
			f1.setElement(2, -factor);
			f1.setElement(5, factor);
			lEqForce.add(f1);
		}
		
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
		f1.setElement(0, elm.getInitialNodalForce(1));
		f1.setElement(1, elm.getInitialNodalForce(3));
		f1.setElement(2, elm.getInitialNodalForce(5));
		f1.setElement(3, elm.getInitialNodalForce(7));
		f1.setElement(4, elm.getInitialNodalForce(9));
		f1.setElement(5, elm.getInitialNodalForce(11));
		lEqForce.add(f1);
		
		return (lEqForce);
	};
	
//********************************************************************************
	
	/** Returns the corrected local equivalent nodal force vector of the specified FrameElement, accordingly to this AnalysisModel type.
	*This matrix is corrected to consider the liberations at the extremities of the FrameElement.
	*@param elm The FrameElement whose corrected local equivalent nodal force vector is desired.
	*@return The corrected local equivalent nodal force vector of the specified FrameElement, accordingly to this AnalysisModel type.
	*/
	@Override
	public IVector localCorrectedEquivalentForceVector(FrameElement elm) {
		
		IVector vec = new IVector(6);
		vec = localEquivalentForceVector(elm);
		
		IVector vec2 = new IVector(6);
		
		IMatrix mat = new IMatrix (6, 6);
		mat = localStiffnessMatrix(elm);
		
		IMatrix mat2 = new IMatrix(6, 6);
		mat2.setZero();
		
		int l=-1;
		double kmj, klj, kll, kml, fl, fm;;
		for (int i=0; i<12; i++) {
			if (i<6 && getValidEquation(i))
				l++;
			if (i>5 && getValidEquation(i-6))
				l++;
			if (elm.getLiberation(i)) {
				kll = mat.getElement(l, l);
				fl = vec.getElement(l);
				
				for (int j=0; j<6; j++) {
					for (int m=0; m<6; m++) {
						kmj = mat.getElement(m, j);
						klj = mat.getElement(l ,j);
						kml = mat.getElement(m, l);
						fm = vec.getElement(m);
						vec2.setElement(m, kml / kll * fl - fm);
						mat2.setElement(m, j, kmj - (klj / kll) * kml);
					};
				};
				vec2.negate();
				vec.set(vec2);
				mat.set(mat2);
			};
		};
		
		return (vec);
		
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
		System.out.println("Node" +"\t"+ "Rx" +"\t\t"+ "Rz" +"\t\t"+ "Dy");
		while (nodes.hasNext()) {
			node = nodes.next();
			System.out.println("Node " + node.getLabel() +"\t"+ fmt.format(node.getDisplacement(3)) +"\t\t"+ fmt.format(node.getDisplacement(5)) +"\t\t"+ fmt.format(node.getDisplacement(1)));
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
		System.out.println("Elm" +"\t"+ "Mx" +"\t\t"+ "Mz" +"\t\t"+ "Fy" +"\t\t"+ "Mx" +"\t\t"+ "Mz" +"\t\t"+ "Fy");
		while (elms.hasNext()) {
			elm = (FrameElement) elms.next();
			System.out.println("Elm " + elm.getLabel() +"\t"+ fmt.format(elm.getActionAtExtremity(3)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(5)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(1)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(9)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(11)) +"\t\t"+ fmt.format(elm.getActionAtExtremity(7)));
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
		System.out.println("Node" +"\t"+ "Mx" +"\t\t"+ "Mz" +"\t\t"+ "Fy");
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
				System.out.println("Node " + node.getLabel() +"\t"+ fmt.format(node.getReaction(3)) +"\t\t"+ fmt.format(node.getReaction(5)) +"\t\t"+ fmt.format(node.getReaction(1)));
		};
		if (!anyRestraint)
			System.out.println("THERE IS NO INELASTIC SUPPORT.");
		System.out.println("\t");
		
		//Forces on elastic supports
		nodes = mod.getNodesList().listIterator();
		System.out.println("REACTIONS ON ELASTIC SUPPORTS:");
		System.out.println("Node" +"\t"+ "Mx" +"\t\t"+ "Mz" +"\t\t"+ "Fy");
		boolean anySpring = false;
		double[] eReac = new double[6];
		while (nodes.hasNext()) {
			node = nodes.next();
			boolean hasSpring = false;
			for (int i=0; i<6; i++)
				if (node.getSpring(i)!=0) {
					hasSpring = true;
					anySpring = true;
					eReac[i] = - node.getDisplacement(i) * node.getSpring(i);
				};
			if (hasSpring)
				System.out.println("Node " + node.getLabel() +"\t"+ fmt.format(eReac[3]) +"\t\t"+ fmt.format(eReac[5]) +"\t\t"+ fmt.format(eReac[1]));
		};
		if (!anySpring)
			System.out.println("THERE IS NO ELASTIC SUPPORT.");
		System.out.println("\t");
	};
	
//********************************************************************************
	
}
