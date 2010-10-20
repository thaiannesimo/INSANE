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
package br.ufmg.dees.insane.model.femModel.problemDriver;

import java.util.ListIterator;

import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;


/**
 * Problem driver for geometrically non-linear analysis of frame elements.
 * @author Jônatas Medeiros, Roque Pitangueira
 * @since May 2010, last modified January 2011
 */
public class GeometricallyNonLinearFrame extends Frame {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	@Override
	public String getLabel() {
		return "GeometricallyNonLinearFrame";
	}
	
	/**
	 * Updated Length of frame element.
	 * @param e element 
	 * @return l Updated Length
	 */
	private double getUpdatedLength (Element e){
		
		IMatrix updatedCoordGlobal = this.getUpdatedCartesianNodalCoordsMatrix(e);
		double auxL1 = Math.pow(updatedCoordGlobal.getElement(1, 1)- updatedCoordGlobal.getElement(0, 1), 2);
		double auxL2 = Math.pow(updatedCoordGlobal.getElement(1, 0)- updatedCoordGlobal.getElement(0, 0), 2);
		double l 	 = Math.pow(auxL1 + auxL2,0.5);
		
		return l;
		
	}
	
	
	/**Returns the element transformation matrix
	 * @param e the element
	 * @return the transformation matrix
	 */
	private IMatrix getTransfomationMatrix (Element e){
		
		IMatrix updatedCoordGlobal = this.getUpdatedCartesianNodalCoordsMatrix(e);
		double l   = this.getUpdatedLength(e);
		double sin = (updatedCoordGlobal.getElement(1, 1) - updatedCoordGlobal.getElement(0, 1)) / l;
		double cos = (updatedCoordGlobal.getElement(1, 0) - updatedCoordGlobal.getElement(0, 0)) / l;
		
		IMatrix trans  = new IMatrix(6, 6);
		trans.setZero();
		
		trans.setElement(0, 0, cos);
		trans.setElement(0, 1, sin);
		trans.setElement(1, 0, -sin);
		trans.setElement(1, 1, cos);
		
		trans.setElement(2, 2, 1.0);
		
		trans.setElement(3, 3, cos);
		trans.setElement(3, 4, sin);
		trans.setElement(4, 3, -sin);
		trans.setElement(4, 4, cos);
		
		trans.setElement(5, 5, 1.0);
				
		e.setElementValues(FrameElement.TRANSFORMATION_MATRIX,trans);
		
		return trans;
	}
	
	/**
	 * @param e
	 * @return
	 */
	private IMatrix getUpdatedCartesianNodalCoordsMatrix(Element e) {
		
		IMatrix cN = new IMatrix(e.getIncidence().size(), 3);
		ListIterator<ElementNode> nds = e.getIncidence().listIterator();
		int position = 0;

		StringPointValues dof = e.getAnalysisModel().getDOFLabels(1).get(0);
		int indexDx = -1;
		int indexDy = -1;
		int indexRz = -1;
		for (int i = 0; i < dof.getSize(); i++) {
			if (dof.getStringPointValue(i).equals("Dx")) {
				indexDx = i;
			} else if (dof.getStringPointValue(i).equals("Dy")) {
				indexDy = i;
			} else if (dof.getStringPointValue(i).equals("Rz")) {
				indexRz = i;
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
			if (indexRz >= 0) {
				dz = node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(indexRz);
			}
			cN.setElement((position), 0, node.getCoords()[0] + dx);
			cN.setElement((position), 1, node.getCoords()[1] + dy);
			cN.setElement((position), 2, node.getCoords()[2] + dz);
			position++;
		}
		return (cN);
	}
	
	public IVector getF(Element e){
		
		FrameElement e1 = (FrameElement) e;
		
		//transforma os deslocamentos de coordenada global para local --> Local = T * Global
		IVector aux 	= e1.getCartesianNodalDisplacementsVector();
		IMatrix lasT 	= (IMatrix)e.getElementValues(FrameElement.TRANSFORMATION_MATRIX);
		
		IVector deltaUConfigurationC1 = new IVector(6);
		deltaUConfigurationC1.zero();
		deltaUConfigurationC1.mul(lasT,aux);
		
		//deslocamento natural (Yang & Kuo 1994) na configuraçao C2
		IVector un  = new IVector(6);
		un.zero();
		
		//calculo de un com o comprimento "l" !!ATUALIZADO!!
		double ua 	= deltaUConfigurationC1.getElement(0);
		double va 	= deltaUConfigurationC1.getElement(1);
		double fi_a = deltaUConfigurationC1.getElement(2);
		double ub 	= deltaUConfigurationC1.getElement(3);
		double vb 	= deltaUConfigurationC1.getElement(4);
		double fi_b = deltaUConfigurationC1.getElement(5);
		
		//double l    	= e1.getPropertiesArray()[0];
		double l    	= this.getUpdatedLength(e1);
		double xBarra 	= l + ub - ua;
		double yBarra 	= vb - va;
		double tetaR 	= 0.0;
		if (xBarra != 0.0) {
			tetaR = Math.atan((yBarra)/(xBarra));
		}
		double tetaA = fi_a - tetaR;
		double tetaB = fi_b - tetaR;
		double uB = (1/(2*l))*((2*l)*(ub-ua) + Math.pow((ub-ua),2) + Math.pow((vb-va),2));
		
		un.setElement(0, 0);
		un.setElement(1, 0);
		un.setElement(2, tetaA);
		un.setElement(3, uB);
		un.setElement(4, 0);
		un.setElement(5, tetaB);
		
		
		//Vetor de Forças locais
		IVector localInternalForce = new IVector(6);
		localInternalForce.zero();
		
		IMatrix kGlobal = new IMatrix(6,6);
		kGlobal.setZero();
		kGlobal.add(this.getKE(e1), this.getKG(e1));
		
		IMatrix kLocal = new IMatrix(6,6);
		kLocal.setZero();
		IMatrix kAux = new IMatrix(6,6);
		kAux.setZero();
		
		IMatrix t =this.getTransfomationMatrix(e1);
		IMatrix tTranspose = new IMatrix(t);
		tTranspose.transpose();
				
		kAux.mul(t, kGlobal);
		kLocal.mul(kAux, tTranspose);
		
		localInternalForce.mul(kLocal, un); //resultado em coordenadas locais configurçao C2
				
		//Vetor de Forças Globais
		IVector globalInternalForce = new IVector(6);
		globalInternalForce.zero();
	
	
		globalInternalForce.mul(tTranspose, localInternalForce); //resultado em coordenadas globais
		
		//guardar os resultados
		e1.setActionsAtExtremities(globalInternalForce);
		e1.setActionsAtExtremitiesPreviousIteration();
		
		e1.setElementValues(FrameElement.STATE_VARIABLE_PREVIOUS_ITERATION, e1.getCartesianNodalDisplacementsVector());
	
		return globalInternalForce;
	}

	//retorna matriz de rigidez elastica global
	private IMatrix getKE(Element e){
		
		FrameElement e1 = (FrameElement) e;
		
		IMatrix kELocal = new IMatrix(6,6);
		kELocal.setZero();
		
		double l 			= e1.getPropertiesArray()[0];
		double elasticity 	= e1.getPropertiesArray()[1];
		double iz 			= e1.getPropertiesArray()[6];
		double a 			= e1.getPropertiesArray()[7];
		double ei 			= elasticity * iz; 		//setting the value of ie = E*Iz
		double ea 			= elasticity * a;		//setting the value of ea = E*A
		double l2 			= Math.pow(l, 2);		//setting the value of l2 = L^2
		double l3 			= Math.pow(l, 3);		//setting the value of l2 = L^3
		
		//setting the value of the upper triangular part of the matrix
		  kELocal.setElement(0, 0, ea / l);
		//kELocal.setElement(0, 1, 0.0);
		//kELocal.setElement(0, 2, 0.0);
		  kELocal.setElement(0, 3, -ea / l);
		//kELocal.setElement(0, 4, 0.0);
		  kELocal.setElement(0, 5, 0.0);
		
		  kELocal.setElement(1, 1, 12*ei / l3);
		  kELocal.setElement(1, 2, 6*ei / l2);
		//KELocal.setElement(1, 3, 0.0);
		  kELocal.setElement(1, 4, -12*ei / l3);
		  kELocal.setElement(1, 5, 6*ei / l2);
		
		  kELocal.setElement(2, 2, 4*ei / l);
		//kELocal.setElement(2, 3, 0.0);
		  kELocal.setElement(2, 4, -6*ei / l2);
		  kELocal.setElement(2, 5, 2*ei / l);
		
		  kELocal.setElement(3, 3, ea / l);
		//kELocal.setElement(3, 4, 0.0);
		//kELocal.setElement(3, 5, 0.0);
		
		  kELocal.setElement(4, 4, 12*ei / l3);
		  kELocal.setElement(4, 5, -6*ei / l2);
		
		  kELocal.setElement(5, 5, 4*ei / l);
		  
		//setting the value of the lower triangular part of the matrix (symmetry)
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < i; j++) {
				kELocal.setElement(i, j, kELocal.getElement(j, i));
			}
		}
		
		IMatrix t = new IMatrix(this.getTransfomationMatrix(e));
		IMatrix tTranspose = new IMatrix(t);
		tTranspose.transpose();
		
		IMatrix kEGlobal = new IMatrix(6,6);
		kEGlobal.setZero();
		IMatrix aux = new IMatrix(6,6);
		aux.setZero();
		
		aux.mul(tTranspose, kELocal);
		kEGlobal.mul(aux, t);
		
			
		return kEGlobal;
		
	}

	//retorna matriz de rigidez geometrica global
	private IMatrix getKG(Element e){
		
		FrameElement e1 = (FrameElement) e;
		IMatrix kGLocal = new IMatrix(6,6);
		kGLocal.setZero();
		
		IVector aux1 = new IVector(e1.getActionsAtExtremitiesPreviousIteration()); //resultado em coord globais
		IMatrix t = new IMatrix(this.getTransfomationMatrix(e));
		IMatrix tTranspose = new IMatrix(t);
		tTranspose.transpose();
		
		IVector aux2 = new IVector(6);
		aux2.mul(t, aux1); //resultado em coord locais
		
		//double l 	= e1.getPropertiesArray()[0];
		double l   = this.getUpdatedLength(e);
		double iz 	= e1.getPropertiesArray()[6];
		double a 	= e1.getPropertiesArray()[7];
		double fxb 	= aux2.getElement(3);
		double mza 	= aux2.getElement(2);
		double mzb 	= aux2.getElement(5);
		double al 	= a*l;					//setting the value of al = A*L
		double al2 	= a*Math.pow(l, 2);		//setting the value of al2 = A*L^2
		double al3 	= a*Math.pow(l, 3);		//setting the value of al2 = A*L^3
		
		//setting the value of the upper triangular part of the matrix
		  kGLocal.setElement(0, 0, fxb / l);
		//kGLocal.setElement(0, 1, 0.0);
		  kGLocal.setElement(0, 2, -mza / l);
		  kGLocal.setElement(0, 3, -fxb / l);
		//kGLocal.setElement(0, 4, 0.0);
		  kGLocal.setElement(0, 5, -mzb / l);
		
		  kGLocal.setElement(1, 1, ((6*fxb)/(5*l))   + ((12*fxb*iz)/(al3))  );
		  kGLocal.setElement(1, 2, ((fxb)/(10))      + ((6*fxb*iz)/(al2))   );
		//KGLocal.setElement(1, 3, 0.0);
		  kGLocal.setElement(1, 4, ((-6*fxb)/(5*l))  + ((-12*fxb*iz)/(al3)) );
		  kGLocal.setElement(1, 5, ((fxb)/(10))      + ((6*fxb*iz)/(al2))   );
		
		  kGLocal.setElement(2, 2, ((2*fxb*l)/(15))  + ((4*fxb*iz)/(al))    );
		  kGLocal.setElement(2, 3, mza / l);
		  kGLocal.setElement(2, 4, ((-fxb)/(10))     + ((-6*fxb*iz)/(al2))   );
		  kGLocal.setElement(2, 5, ((2*fxb*iz)/(al)) + ((-fxb*l)/(30))      );
		
		  kGLocal.setElement(3, 3, fxb / l );
		//kGLocal.setElement(3, 4, 0.0);
		  kGLocal.setElement(3, 5, mzb / l);
		
		  kGLocal.setElement(4, 4, ((6*fxb)/(5*l))   + ((12*fxb*iz)/(al3)) );
		  kGLocal.setElement(4, 5, ((-fxb)/(10))     + ((-6*fxb*iz)/(al2)) );
		
		  kGLocal.setElement(5, 5, ((2*fxb*l)/(15)) + ((4*fxb*iz)/(al)) );
		  
		//setting the value of the lower triangular part of the matrix (symmetry)
		for (int i = 0; i < 6; i++) {
			for (int j = 0; j < i; j++) {
				kGLocal.setElement(i, j, kGLocal.getElement(j, i));
			}
		}
		
		IMatrix kGGlobal = new IMatrix(6,6);
		kGGlobal.setZero();
		IMatrix aux = new IMatrix(6,6);
		aux.setZero();
		
		aux.mul(tTranspose, kGLocal);
		kGGlobal.mul(aux, t);
		
			
		return kGGlobal;

	}
		
	public IMatrix getIncrementalC(Element e){
		
//		IMatrix t = new IMatrix(this.getTransfomationMatrix(e));
//		IMatrix tTranspose = new IMatrix(t);
//		tTranspose.transpose();
				
		IMatrix k = new IMatrix(6,6);
		k.setZero();
		
		k.add(this.getKE(e), this.getKG(e));
		
//		IMatrix aux = new IMatrix(6,6);
//		aux.setZero();
//		aux.mul(tTranspose, k);
//		k.mul(aux, t);
				
		return k;
	}

}
