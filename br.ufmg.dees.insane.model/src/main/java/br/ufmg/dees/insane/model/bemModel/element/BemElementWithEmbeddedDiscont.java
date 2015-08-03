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

package br.ufmg.dees.insane.model.bemModel.element;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.BEMDegenerationForCSDA;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.model.bemModel.node.BemNode;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;

/**
 * A class representing a BemElement with embedded strong discontinuity.
 * 
 * @author Rodrigo Peixoto
 * @since April 2015
 */
public class BemElementWithEmbeddedDiscont extends BemConstantElement {

	/** */
	private static final long serialVersionUID = 1L;
	
	// --------------------------------------------------------------------
	
	/** The geometric incidences affected by displacement jump. */
	private ArrayList<ElementNode> geomIncAffectedByDispJump = new ArrayList<ElementNode>();
	
	/** The geometric incidences that define the edge where the discontinuity surface initiates. */
	private ArrayList<ElementNode> geomIncOfDiscontInitialEdge = new ArrayList<ElementNode>();
	
	/** The geometric incidences that define the edge where the discontinuity surface finishes. */
	private ArrayList<ElementNode> geomIncOfDiscontFinalEdge = new ArrayList<ElementNode>();
	
	/** 1D-coordinate that defines the initial position of the discontinuity: 0 for the first edge node, 1 for final edge node.  */
	private double initDiscontPos;
	
	/** 1D-coordinate that defines the final position of the discontinuity: 0 for the first edge node, 1 for final edge node.  */
	private double finalDiscontPos;
	
	// --------------------------------------------------------------------
	
	/** Set the geometric incidences affected by the displacement jump.
	 *  @param aIncidences The ArrayList with the affected incidences. */
	public void setGeomIncAffectedByDispJump(ArrayList<ElementNode> aIncidences) {
		for (int i = 0; i < aIncidences.size(); i++) {
			geomIncAffectedByDispJump.add(i, aIncidences.get(i));
		}
	}
	
	/** Get the geometric incidences affected by the displacement jump.
	 *  @return geomIncAffectedByDispJump The ArrayList with the affected incidences. */
	public ArrayList<ElementNode> getGeomIncAffectedByDispJump() {
		return geomIncAffectedByDispJump;
	}
	
	/** Set the geometric incidences that define the initial element edge crossed by the discontinuity surface.
	 *  @param iIncidences The ArrayList with the incidences. */
	public void setGeomIncOfDiscontInitialEdge(ArrayList<ElementNode> iIncidences) {
		for (int i = 0; i < iIncidences.size(); i++) {
			geomIncOfDiscontInitialEdge.add(i, iIncidences.get(i));
		}
	}
	
	/** Get the geometric incidences that define the initial element edge crossed by the discontinuity surface.
	 *  @return geomIncOfDiscontInitialEdge The ArrayList with the incidences. */
	public ArrayList<ElementNode> getGeomIncOfDiscontInitialEdge() {
		return geomIncOfDiscontInitialEdge;
	}
	
	/** Set the geometric incidences that define the final element edge crossed by the discontinuity surface.
	 *  @param fIncidences The ArrayList with the incidences. */
	public void setGeomIncOfDiscontFinalEdge(ArrayList<ElementNode> fIncidences) {
		for (int i = 0; i < fIncidences.size(); i++) {
			geomIncOfDiscontFinalEdge.add(i, fIncidences.get(i));
		}
	}
	
	/** Get the geometric incidences that define the final element edge crossed by the discontinuity surface.
	 *  @return geomIncOfDiscontFinalEdge The ArrayList with the incidences. */
	public ArrayList<ElementNode> getGeomIncOfDiscontFinalEdge() {
		return geomIncOfDiscontFinalEdge;
	}
	
	/** Set the 1D-coordinate for the initial discontinuity position.
	 * 	@param pos A double with the coordinate. */
	public void setInitDiscontPos(double pos) {
		initDiscontPos = pos;
	}
	
	/** Get the 1D-coordinate for the initial discontinuity position.
	 * 	@return initDiscontPos The double with the coordinate. */
	public double getInitDiscontPos() {
		return initDiscontPos;
	}
	
	/** Set the 1D-coordinate for the final discontinuity position.
	 * 	@param pos A double with the coordinate. */
	public void setFinalDiscontPos(double pos) {
		finalDiscontPos = pos;
	}
	
	/** Get the 1D-coordinate for the final discontinuity position.
	 * 	@return finalDiscontPos The double with the coordinate. */
	public double getFinalDiscontPos() {
		return finalDiscontPos;
	}
	
	// --------------------------------------------------------------------
	
	/**
	 * Initialize a cell with embedded discontinuity.
	 * @param am AnalysisModel.
	 * @param mat Material.
	 * @param cm ConstitutiveModel.
	 */
	public void init(AnalysisModel am, Material mat, ConstitutiveModel cm) {
		
		super.init();
		
		if (((BemNode) this.getIncidence().get(0).getNode()).getDgn() == null) {

			BEMDegenerationForCSDA dgn = new BEMDegenerationForCSDA();
			dgn.setOriginalLabel("BEMDegenerationForCSDA");
			Representation rep = new Representation(cm, am);
			dgn.setMaterial(mat);
			rep.setCartesianCoords(this.getIncidence().get(0).getNode().getPoint());
			dgn.setRepresentation(rep);
			dgn.init(this.getMinimumLocBandwidth());

			((BemNode) this.getIncidence().get(0).getNode()).setDgn(dgn);

		}
		
	}
	
	/**
	 * A method to track the discontinuity segment inside the element, using a normal direction given by degeneration. 
	 * @param vNormal An IVector with the normal direction to the discontinuity surface
	 */
	public void trackDiscontinuity(IVector vNormal) {
		
		IPoint3d pInit = getEdgePoint(geomIncOfDiscontInitialEdge, initDiscontPos);
		
		try {
			setGeomIncAffectedByDispJump(pInit, vNormal);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		setGeomIncOfDiscontFinalEdge();
		
		//---------------------------------------------------------
		
		// (* Temporary tracking correction. *)
		
//		double smallDist = this.getElementMeanLengthOfSides() * 1e-6;
//		
//		for (int i = 0; i < geomIncOfDiscontInitialEdge.size(); i++) {
//			for (int j = 0; j < geomIncOfDiscontFinalEdge.size(); j++) {
//				
//				if (geomIncOfDiscontInitialEdge.get(i).getPoint().distance(geomIncOfDiscontFinalEdge.get(j).getPoint()) < smallDist) {
//					
//					if ((geomIncOfDiscontInitialEdge.get(i).getPoint().distance(this.getGeometricIncidences().get(0).getPoint()) < smallDist
//							|| geomIncOfDiscontInitialEdge.get(i).getPoint().distance(this.getGeometricIncidences().get(3).getPoint()) < smallDist)
//							&& Math.abs(geomIncOfDiscontFinalEdge.get(1).getPoint().getY()) < Math.abs(geomIncOfDiscontFinalEdge.get(0).getPoint().getY())) {							
//						geomIncOfDiscontFinalEdge.clear();
//						geomIncAffectedByDispJump.clear();
//						double nx = vNormal.getElement(0) / Math.abs(vNormal.getElement(0));
//						vNormal.setElement(0, nx);
//						vNormal.setElement(1, 0.0);
//						((BEMDegenerationForCSDA) ((BemNode) this.getIncidence().get(0).getNode()).getDgn()).setDiscontinuityNormalVector(vNormal);
//						try {
//							setGeomIncAffectedByDispJump(pInit, vNormal);
//						} catch (Exception e) {
//							e.printStackTrace();
//						}						
//						setGeomIncOfDiscontFinalEdge();
//					}
//					
//				}
//				
//			}
//		}
		
		//---------------------------------------------------------
		
		IPoint3d pFinal = getEdgeInterceptionPoint(pInit, vNormal);
		
		setFinalDiscontPos(getEdgePoint1DCoord(geomIncOfDiscontFinalEdge, pFinal));
		
	}
	
	/**
	 * A method to get the gradient of function Phi, which limits the jump displacements effects inside this element.
	 * @return vGradPhi the IVector with gradient components.
	 */
	public IVector getGradPhiVector() {
		
		IVector vGradPhi = new IVector(this.getAnalysisModel().getDominion());
		
		IMatrix mNodalCartCoords = this.getCartesianNodalCoordsMatrix();
		IMatrix mDerivShape = this.getGeometricShape().getDerivedShapeFunction(new double[] {0.0, 0.0, 0.0}, mNodalCartCoords);
		IMatrix mDXDEta = new IMatrix(mDerivShape.getNumRow(), mNodalCartCoords.getNumCol());
		mDXDEta.mul(mDerivShape, mNodalCartCoords);
		
		// ------------
		
		double zero = 0.0;
		double max = 0.0;
		double min = Math.abs(mDXDEta.getElement(0, 0));
		for (int i = 0; i < mDXDEta.getNumRow(); i++) {
			for (int j = 0; j < mDXDEta.getNumCol(); j++) {
				if (Math.abs(mDXDEta.getElement(i, j)) > max) {
					max = Math.abs(mDXDEta.getElement(i, j));
				}
				if (Math.abs(mDXDEta.getElement(i, j)) < min) {
					min = Math.abs(mDXDEta.getElement(i, j));
				}
			}
		}
		if (min < max * 1.0e-8) {
			zero = max * 1.0e-8;
		}
		
		// ------------
		
		IVector vDPhiDEta = new IVector(this.getAnalysisModel().getDominion());
		for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
			for (int j = 0; j < geomIncAffectedByDispJump.size(); j++) {
				if (((BemNode) this.getGeometricIncidences().get(i).getNode()).coincides((BemNode) geomIncAffectedByDispJump.get(j).getNode())) {
					vDPhiDEta.add(mDerivShape.getColumn(i));
				}
			}
		}
		
		for (int i = 0; i < mDXDEta.getNumCol(); i++) {
			for (int j = 0; j < vDPhiDEta.getSize(); j++) {
				if (Math.abs(mDXDEta.getElement(j, i)) > zero) {
					vGradPhi.addElement(i, (1.0 / mDXDEta.getElement(j, i)) * vDPhiDEta.getElement(j));
				}
			}
			
		}
		
		return vGradPhi;		
		
	}
	
	/**
	 * A method to set the array of node elements affected by displacement jump,
	 * given the initial point of the discontinuity surface and its normal orientation.
	 * Until now, valid only for 2D elements.
	 * @param p An IPoint3d, the initial point
	 * @param vNormal An IVector the normal to the discontinuity surface
	 */
	public void setGeomIncAffectedByDispJump(IPoint3d p, IVector vNormal) {
		
		geomIncAffectedByDispJump.clear();
		
		IVector vTang = new IVector(this.getAnalysisModel().getDominion());
		vTang.setElement(0, vNormal.getElement(1));
		vTang.setElement(1, -1.0 * vNormal.getElement(0));
		
		IVector vInit = new IVector(this.getAnalysisModel().getDominion());
		vInit.setElement(0, geomIncOfDiscontInitialEdge.get(1).getNode().getPoint().getX() - p.getX());
		vInit.setElement(1, geomIncOfDiscontInitialEdge.get(1).getNode().getPoint().getY() - p.getY());
		vInit.scale(1.0 / vInit.norm());
		
		double dThetaInit = Math.atan2(vInit.getElement(1), vInit.getElement(0));
		double dThetaTang = Math.atan2(vTang.getElement(1), vTang.getElement(0));
		
		if (dThetaTang == dThetaInit || dThetaTang == (dThetaInit + Math.PI) || dThetaTang == (dThetaInit - Math.PI)) {
			System.out.print("\n Discontinuity surface coincident with the initial element edge. \n\n");
			throw new UnsupportedOperationException();
		}
		
		if ((dThetaInit <= 0.0 && dThetaTang > dThetaInit && dThetaTang < (dThetaInit + Math.PI))
				|| (dThetaInit > 0.0 && (dThetaTang > dThetaInit || dThetaTang < (dThetaInit - Math.PI)))) {
			
			// (* Tangent pointing inside the element. *)
			
			for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
				
				ElementNode node = this.getGeometricIncidences().get(i);
				
				if (!geomIncOfDiscontInitialEdge.contains(node)) {
					
					IVector vAux = new IVector(this.getAnalysisModel().getDominion());
					vAux.setElement(0, this.getGeometricIncidences().get(i).getNode().getX() - p.getX());
					vAux.setElement(1, this.getGeometricIncidences().get(i).getNode().getY() - p.getY());
					vAux.scale(1.0 / vAux.norm());
					
					double dThetaAux = Math.atan2(vAux.getElement(1), vAux.getElement(0));
					
					if (dThetaAux == dThetaTang) {
						System.out.print("\n Discontinuity surface intercepting an element node. \n\n");
						throw new UnsupportedOperationException();
					}
					
					if ((dThetaInit <= 0.0 && dThetaAux > dThetaTang)
							|| (dThetaInit > 0.0 && dThetaTang > 0.0 && (dThetaAux > dThetaTang || dThetaAux < (dThetaInit - Math.PI)))
									|| (dThetaInit > 0.0 && dThetaTang < 0.0 && (dThetaAux > dThetaTang && dThetaAux < (dThetaInit - Math.PI)))) {
						geomIncAffectedByDispJump.add(node);
					}
					
				}
				
			}
				
			geomIncAffectedByDispJump.add(geomIncOfDiscontInitialEdge.get(0));
			
		} else if ((dThetaInit <= 0.0 && (dThetaTang < dThetaInit || dThetaTang > (dThetaInit + Math.PI)))
				|| (dThetaInit > 0.0 && dThetaTang < dThetaInit && dThetaTang > (dThetaInit - Math.PI))) {
			
			// (* tangent pointing outside the element. *)
			
			for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
				
				ElementNode node = this.getGeometricIncidences().get(i);
				
				if (!geomIncOfDiscontInitialEdge.contains(node)) {
					
					IVector vAux = new IVector(this.getAnalysisModel().getDominion());
					vAux.setElement(0, this.getGeometricIncidences().get(i).getNode().getX() - p.getX());
					vAux.setElement(1, this.getGeometricIncidences().get(i).getNode().getY() - p.getY());
					vAux.scale(1.0 / vAux.norm());
					
					double dThetaAux = Math.atan2(vAux.getElement(1), vAux.getElement(0));
					
					double dThetaTangNeg = Math.atan2(-1.0 * vTang.getElement(1), -1.0 * vTang.getElement(0));
					
					if (dThetaAux == dThetaTang) {
						System.out.print("\n Discontinuity surface intercepting an element node. \n\n");
						throw new UnsupportedOperationException();
					}
					
					if ((dThetaInit <= 0.0 && dThetaAux < dThetaTangNeg)
							|| (dThetaInit > 0.0 && dThetaTangNeg > 0.0 && dThetaAux < dThetaTangNeg && dThetaAux > dThetaInit)
							|| (dThetaInit > 0.0 && dThetaTangNeg < 0.0 && (dThetaAux < dThetaTangNeg || dThetaAux > dThetaInit))) {
						geomIncAffectedByDispJump.add(node);
					}
					
				}
				
			}
				
			geomIncAffectedByDispJump.add(geomIncOfDiscontInitialEdge.get(1));
			
		} else {
			System.out.print("\n Error during determining element side affected by displacment jump. \n\n");
			throw new UnsupportedOperationException();
		}
				
	}
	
	/**
	 * A method to set geomIncOfDiscontFinalEdge, the array of element nodes defining the element's edge
	 * which is intercepted by the final point of the discontinuity segment, after the definition of
	 * the element nodes affected by displacement jump.
	 */
	private void setGeomIncOfDiscontFinalEdge() {
		
		for (int i = 0; i < this.getGeometricIncidences().size(); i++) {
			
			int j = i + 1;
			if (i == (this.getGeometricIncidences().size() - 1)) {
				j = 0;
			}
			
			if (!geomIncOfDiscontInitialEdge.contains(this.getGeometricIncidences().get(i))
					|| !geomIncOfDiscontInitialEdge.contains(this.getGeometricIncidences().get(j))) {
				
				int count = 0;
				if (geomIncAffectedByDispJump.contains(this.getGeometricIncidences().get(i))) {
					count++;
				}
				if (geomIncAffectedByDispJump.contains(this.getGeometricIncidences().get(j))) {
					count++;
				}
				if (count == 1) {
					ArrayList<ElementNode> finalEdge = new ArrayList<ElementNode>();
					finalEdge.add(this.getGeometricIncidences().get(i));
					finalEdge.add(this.getGeometricIncidences().get(j));
					setGeomIncOfDiscontFinalEdge(finalEdge);
				}
				
			}
			
		}
		
	}
	
	/**
	 * A method to return a cartesian point of an element edge
	 * given the edge's incidences and the 1D-coordinate, between 0 and 1.
	 * @param edgeNodes An array of element nodes, defining the edge.
	 * @param position A double with the 1D-coordinate.
	 * @return A IPoint3d.
	 */
	private IPoint3d getEdgePoint(ArrayList<ElementNode> edgeNodes, double position) {
		
		double[] p1 = edgeNodes.get(0).getPoint().getCoords();
		double[] p2 = edgeNodes.get(edgeNodes.size() - 1).getPoint().getCoords();		
		for (int i = 0; i < p1.length; i++) {
			p1[i] = p1[i] + (position * (p2[i] - p1[i]));
		}	
		return new IPoint3d(p1);
		
	}
	
	/**
	 * A method to return an edge element 1D-coordinate (a double between 0 and 1), corresponding to a given a cartesian point.
	 * The edge's incidences may also be given as a parameter.
	 * @param edgeNodes An array of element nodes, defining the edge.
	 * @param p The reference point.
	 * @return A double with the 1D-coordinate.
	 */
	private double getEdgePoint1DCoord(ArrayList<ElementNode> edgeNodes, IPoint3d p) {

		double edgeLength = edgeNodes.get(0).getPoint().distance(edgeNodes.get(edgeNodes.size() - 1).getPoint());
		double d1 = p.distance(edgeNodes.get(0).getPoint());
		double d2 = p.distance(edgeNodes.get(edgeNodes.size() - 1).getPoint());
		
		if (d1 + d2 - edgeLength < 0.001 * edgeLength) {
			return (d1 / edgeLength);
		} else {
			System.out.print("\n Error during evaluating an element edge 1D-coordinate: the given point is not on the edge. \n\n");
			throw new UnsupportedOperationException();
		}

	}
	
	/**
	 * A method to determine the intersection between the discontinuity surface and the final element edge, i.e.,
	 * the ending point of the discontinuity segment inside the element.
	 * Note: it is necessary that the array with the geometric incidences defining the final edge,
	 * geomIncOfDiscontFinalEdge, have been filled. 
	 * @param dip An IPoint3d with initial point of the discontinuity segment inside the element.
	 * @param vNormal An IVector with the normal direction to the discontinuity surface.
	 * @return An IPoint with final point of the discontinuity segment inside the element.
	 */
	private IPoint3d getEdgeInterceptionPoint(IPoint3d dip, IVector vNormal) {
		
//		IPoint3d dp = new IPoint3d(dip.getX() + vNormal.getElement(1), dip.getY() - vNormal.getElement(0));
//		IPoint3d ep1 = geomIncOfDiscontFinalEdge.get(0).getNode().getPoint();
//		IPoint3d ep2 = geomIncOfDiscontFinalEdge.get(1).getNode().getPoint();
//		
//		if (dip.getX() - dp.getX() != 0.0 && ep1.getX() - ep2.getX() != 0.0) {
//		
//			double dA = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
//			double dB = dip.getY() - (dA * dip.getX());
//		
//			double eA = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
//			double eB = ep1.getY() - (eA * ep1.getX());
//			
//			double x = (eB - dB) / (dA - eA);
//			double y = (dA * x) + dB;
//			
//			return new IPoint3d(x, y);
//			
//		} else if (dip.getX() - dp.getX() == 0.0) {
//			
//			double eA = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
//			double eB = ep1.getY() - (eA * ep1.getX());
//			
//			return new IPoint3d(dip.getX(), (eA * dip.getX()) + eB);
//			
//		} else if (ep1.getX() - ep2.getX() == 0.0) {
//			
//			double dA = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
//			double dB = dip.getY() - (dA * dip.getX());
//			
//			return new IPoint3d(ep1.getX(), (dA * ep1.getX()) + dB);
//			
//		} else {
//			
//			System.out.print("\n Error during evaluating interception of discontinuity line and the final element edge: both paralell to Y-axis. \n\n");
//			throw new UnsupportedOperationException();
//			
//		}
		
		IPoint3d dp = new IPoint3d(dip.getX() + vNormal.getElement(1), dip.getY() - vNormal.getElement(0));
		IPoint3d ep1 = geomIncOfDiscontFinalEdge.get(0).getNode().getPoint();
		IPoint3d ep2 = geomIncOfDiscontFinalEdge.get(1).getNode().getPoint();
		
		double zero = 1e-8 * ep1.distance(ep2);
		
		if (Math.abs(dip.getX() - dp.getX()) > zero && Math.abs(ep1.getX() - ep2.getX()) > zero) {
		
			double dA = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
			double dB = dip.getY() - (dA * dip.getX());
		
			double eA = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
			double eB = ep1.getY() - (eA * ep1.getX());
			
			double x = (eB - dB) / (dA - eA);
			double y = (dA * x) + dB;
			
			return new IPoint3d(x, y);
			
		} else if (Math.abs(dip.getX() - dp.getX()) <= zero) {
			
			double eA = (ep1.getY() - ep2.getY()) / (ep1.getX() - ep2.getX());
			double eB = ep1.getY() - (eA * ep1.getX());
			
			return new IPoint3d(dip.getX(), (eA * dip.getX()) + eB);
			
		} else if (Math.abs(ep1.getX() - ep2.getX()) <= zero) {
			
			double dA = (dip.getY() - dp.getY()) / (dip.getX() - dp.getX());
			double dB = dip.getY() - (dA * dip.getX());
			
			return new IPoint3d(ep1.getX(), (dA * ep1.getX()) + dB);
			
		} else {
			
			System.out.print("\n Error during evaluating interception of discontinuity line and the final element edge: both paralell to Y-axis. \n\n");
			throw new UnsupportedOperationException();
			
		}
		
	}
	
	/**
	 * A method to return define a minimum value for localization bandwidth: the width for strong discontinuity regime.
	 * @return A double.
	 */
	public double getMinimumLocBandwidth() {
//		return (this.getElementMeanLengthOfSides() * 10.0);
		return (0.01);
	}

}

