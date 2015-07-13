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
package br.ufmg.dees.insane.model.hpCloudModel.problemDriver;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.BarCell;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.NodalIntegrationCell;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.hpCloudModel.cell.HpCloudNodalIntegrationCell;
import br.ufmg.dees.insane.model.hpCloudModel.hpQuadrilateralCell.HpBarCell;
import br.ufmg.dees.insane.model.mfreeModel.node.MfreeNode;
import br.ufmg.dees.insane.model.mfreeModel.shape.MfreeShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * A class defining a mesh free SCNI (Stabilized Conforming Nodal Integration) based solid mechanic problem driver.
 * 
 * @author Breno Faria, Roque Pitangueira, modification Hudson C. R. Pereira, Felício B. Barros
 * @since September 2013, last modofication 29/01/2015
 */
public class HpCloudParametricSCNI extends HpCloudParametric {

	private static final long serialVersionUID = 1L;
	@Override
	public String getLabel() {
		return "HpCloudParametricSCNI";
	}

	/**
	 * Constructor of  HpCloudParametricSCNI.
	 */
	public HpCloudParametricSCNI() {
		//super();
		// TODO Auto-generated constructor stub
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getC(Element e) throws Exception {
		IMatrix b = (IMatrix) e.getDegenerations().get(0).getMeshFreeValues().get(Degeneration.INTERNAL_VAR_OPERATOR);
		
		AnalysisModel analysisModel = e.getAnalysisModel();
		Degeneration deg = e.getDegenerations().get(0);
		IMatrix stiffnessMatrix = new IMatrix(b.getNumCol(), b.getNumCol());
		IMatrix bx = deg.internalVariableOperatorModifier(b);
		IMatrix matrixC = deg.mountC();
		
		IMatrix k1 = new IMatrix(bx.getNumCol(), matrixC.getNumCol());
		k1.mulTransposeLeft(bx, matrixC);
		stiffnessMatrix.mul(k1, bx);
		double weight = deg.getRepresentation().getWeight();
		double jac = 1.0;
		double integrationFactor = analysisModel.getIntegrationFactor(null, null, deg.getGeometricProperties());
		double coeff = e.getElmCoefficient() * integrationFactor;
		stiffnessMatrix.setScale(weight * jac * coeff);

		return stiffnessMatrix;
	}

	/**
	 * This method searches in the problem domain for the nodes which have the
	 * same coordinates of the boundary element nodes.  Then this method returns 
	 * a list of the nodes found and a list of the respective natural coords.  
	 * This is necessary because the boundary elements
	 * nodes don't belong to the domain nodes group.
	 * @param e the boundary element bar
	 * @return the boundary element nodes and these natural coordinates
	 */
	protected  HashMap<String, ArrayList<?>> getBoundaryIncidenceFromDomain(Element e) {
		ArrayList<MfreeNode> nodes = new ArrayList<MfreeNode>();
		ArrayList<IPoint3d> naturalCoords = new ArrayList<IPoint3d>();
		ArrayList<MfreeNode> sd = e.getSupportDomain();
		ArrayList<ElementNode> boundaryIncidence = e.getIncidence();
		ArrayList<Double> weights = new ArrayList<Double>();
		IMatrix natCoords = e.getShape().getNaturalNodalCoords();

		for (int n = 0; n < sd.size(); ++n) {
			MfreeNode mfNode = sd.get(n);
			for (int i = 0; i < boundaryIncidence.size(); ++i) {
				MfreeNode incidence = boundaryIncidence.get(i).getMfreeNode();
				if (mfNode.getX() == incidence.getX() && mfNode.getY() == incidence.getY()) {
					nodes.add(mfNode);
					weights.add(incidence.getNodalIntegrationWeight());
					naturalCoords.add(new IPoint3d(natCoords.getElement(0, i)));
				}
			}
		}

		HashMap<String, ArrayList<?>> aux = new  HashMap<String, ArrayList<?>>();

		aux.put("Nodes", nodes);
		aux.put("NaturalCoords", naturalCoords);
		aux.put("Weights", weights);

		return aux;
	}

	/** {@inheritDoc} */
	/**
	@Override
	@SuppressWarnings("unchecked")
	public IVector getQlm(Element e) {
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
		ArrayList<IPoint3d> naturalCoords = (ArrayList<IPoint3d>) getBoundaryIncidenceFromDomain(e).get("NaturalCoords");
		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
		Shape shapeFEM = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		int nod = incidence.size();
		IVector finalQLM = new IVector(e.getGlobalAnalysisModel().getNumberOfDOF(nod));
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(nod, d);

		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				if (n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir)) {
					prescribedX.addElement(node, dir, n.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(dir));
				} else {
					prescribedX.addElement(node, dir, 0.0);
				}
			}
		}

		for (int i = 0; i < incidence.size(); ++i) {
			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
			double[] natCoords = naturalCoords.get(i).getCoords();
			IVector shapeFunction = shapeFEM.getShapeFunction(natCoords, cartesianNodalCoordsMatrix);
			IVector prescribedStateVariable = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedStateVariable.mult(shapeFunction, prescribedX);
			IMatrix stateVariableFEMOperator = globalAnalysisModel.getStateVariablesOperator(null, shapeFunction, null);
			stateVariableFEMOperator.transpose();
			IVector qLM = new IVector(stateVariableFEMOperator.getNumRow());

			qLM.mul(stateVariableFEMOperator, prescribedStateVariable);

			double weight = weights.get(i);
			double jac = 1.0;
			double integrationFactor = boundaryElementAnalysisModel.getIntegrationFactor(null, null, deg.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			qLM.scale(weight * jac * coeff);

			finalQLM.add(qLM);
			qLM.zero();
		}
		return (finalQLM.scale2(-1));
	}


	/** {@inheritDoc} */
	/**
	@Override
	@SuppressWarnings("unchecked")
	public IMatrix getCpm(Element e) throws Exception {
		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix cellKPM = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		IMatrix finalKPM = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		Iterator<MfreeNode> sdNodes = sd.iterator();
		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());		
		int eqn = 0;		
		int k = 0;	

		while (sdNodes.hasNext()) {
			MfreeNode node = sdNodes.next();	
			int nDOF = node.getNumberOfDegreesOfFreedom();	
			IntPointValues nodeEq = new IntPointValues();	
			for (int j = 0; j < nDOF; j++) {
				nodeEq.addPointValue(eqn);
				eqn++;
			}
			cellEq.add(k, nodeEq);	
			k++;	
		}

		for (int i = 0; i < incidence.size(); ++i) {
			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) deg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) deg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			IVector phi = new IVector(aux.getNumCol());
			aux.getRow(0, phi);
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(null, phi, null);		
			IMatrix kPM = new IMatrix(stateVariableOperator.getNumCol(), stateVariableOperator.getNumCol());

			kPM.mulTransposeLeft(stateVariableOperator, stateVariableOperator);

			double weight = weights.get(i);
			double jac = 1.0;	
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(null, null, deg.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			kPM.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			int dgDOF = globalAnalysisModel.getNumberOfDOF(degsd.size());
			int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;

			while (dgNodes.hasNext()) {
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int j = 0; j < nDOF; j++) {
					degLocalEqn[k] = cellEq.get(n).getIntPointValue(j);	
					k++;	
				}		
			}		

			for (int l = 0; l < dgDOF; l++) {
				for (int j = 0; j < dgDOF; j++) {
					cellKPM.setElement(degLocalEqn[l], degLocalEqn[j], kPM.getElement(l, j));	
				}		
			}			

			finalKPM.add(cellKPM);
			cellKPM.setZero();
		}
		IMatrix compCpm = this.getComplementaryCpm(e);

		return (finalKPM.sub2(compCpm));
	}

	/** {@inheritDoc} */
	/**
	@Override
	@SuppressWarnings("unchecked")
	protected IMatrix getComplementaryCpm(Element e) {
		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
		ArrayList<IPoint3d> naturalCoords = (ArrayList<IPoint3d>) getBoundaryIncidenceFromDomain(e).get("NaturalCoords");
		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
		int mfDOF = e.getNumberOfDegreesOfFreedom();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		Shape shapeFEM = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		Iterator<MfreeNode> sdNodes = sd.iterator();
		IMatrix finalCompCpm = new IMatrix(mfDOF, mfDOF);
		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());		
		int eqn = 0;		
		int k = 0;	

		while (sdNodes.hasNext()) {
			MfreeNode node = sdNodes.next();	
			int nDOF = node.getNumberOfDegreesOfFreedom();	
			IntPointValues nodeEq = new IntPointValues();	
			for (int j = 0; j < nDOF; j++) {
				nodeEq.addPointValue(eqn);
				eqn++;
			}
			cellEq.add(k, nodeEq);	
			k++;	
		}

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(d, nod * mfDOF);
		prescribedX.setZero();
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				ElementNode n = e.getNode(node);
				if (!(n.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir))) {
					ArrayList<MfreeNode> pointsSd = (ArrayList<MfreeNode>) n.getMfreeNode().getSupportDomain();
					IMatrix aux;
					if (n.getMfreeNode().getShapeFunctions() == null) {
						n.getMfreeNode().setShapeFunctions(e.getMfreeShape().getShapeFunction(n.getNode().getPoint(), n.getMfreeNode().getSupportDomain(), null));	
						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
					} else {
						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
					}
					IVector phi = new IVector(aux.getNumCol());
					aux.getRow(0, phi);
					IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
					aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
					IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
					Iterator<MfreeNode> pointSd = pointsSd.iterator();
					int pointDOF = e.getGlobalAnalysisModel().getNumberOfDOF(pointsSd.size());
					int[] pointLocalEqn = new int[pointDOF];
					int l = 0;
					int i = 0;

					while (pointSd.hasNext()) {
						MfreeNode point = pointSd.next();		
						i = lookup(point.getLabel(), sd);		
						int nDOF = point.getNumberOfDegreesOfFreedom();		
						for (int r = 0; r < nDOF; r++) {
							pointLocalEqn[l] = cellEq.get(i).getIntPointValue(r);	
							l++;	
						}
					}

					for (int s = 0; s < pointDOF; s++) {
						prescribedX.setElement(dir, (node * mfDOF) + pointLocalEqn[s], stateVariableOperator.getElement(dir, s));			
					}

				}
			}
		}

		for (int i = 0; i < incidence.size(); ++i) {
			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
			double[] natCoords = naturalCoords.get(i).getCoords();
			IVector shapeFunction = shapeFEM.getShapeFunction(natCoords, cartesianNodalCoordsMatrix);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) deg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) deg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			IVector phi = new IVector(aux.getNumCol());
			IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			aux.getRow(0, phi);
			aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			IMatrix dGstateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
			IMatrix stateVariableOperator = new IMatrix(d, mfDOF);
			IMatrix compCpm = new IMatrix(mfDOF, mfDOF);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
			int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;

			while (dgNodes.hasNext()) {
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int j = 0; j < nDOF; j++) {
					degLocalEqn[k] = cellEq.get(n).getIntPointValue(j);	
					k++;
				}
			}

			for (int l = 0; l < d; l++) {
				for (int j = 0; j < dgDOF; j++) {
					stateVariableOperator.setElement(l, degLocalEqn[j], dGstateVariableOperator.getElement(l, j));			
				}
			}

			IMatrix prescribedStateVariable = new IMatrix(d, mfDOF);
			prescribedStateVariable.setZero();
			for (int dir = 0; dir < d; ++dir) {
				for (int node = 0; node < nod; ++node) {
					for (int l = 0; l < mfDOF; ++l) {
						prescribedStateVariable.setElement(dir, l, prescribedStateVariable.getElement(dir, l) + prescribedX.getElement(dir, (node * mfDOF) + l) * shapeFunction.getElement(node));
					}
				}
			}

			compCpm.mulTransposeLeft(stateVariableOperator, prescribedStateVariable);

			double weight = weights.get(i);
			double jac = 1.0;
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, deg.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			compCpm.scale(weight * jac * coeff);

			finalCompCpm.add(compCpm);
			compCpm.setZero();
		}
		return (finalCompCpm);
	}

//	/** {@inheritDoc} */
//	
//	@Override
//	@SuppressWarnings("unchecked")
//	public IMatrix getGlm(Element e) throws Exception {
//		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
//		ArrayList<IPoint3d> naturalCoords = (ArrayList<IPoint3d>) getBoundaryIncidenceFromDomain(e).get("NaturalCoords");
//		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
//		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
//		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
//		Shape shapeFEM = e.getShape();
//		int mFreeDOF = e.getNumberOfDegreesOfFreedom();
//		int lambdaDOF = globalAnalysisModel.getNumberOfDOF(shapeFEM.getNumberOfNodes());
//		ArrayList<MfreeNode> sd = e.getSupportDomain();
//		IMatrix cellG = new IMatrix(mFreeDOF, lambdaDOF);
//		IMatrix finalG = new IMatrix(mFreeDOF, lambdaDOF);
//		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//		Iterator<MfreeNode> sdNodes = sd.iterator();
//
//		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());
//		int eqn = 0;
//		int k = 0;
//		while (sdNodes.hasNext()) {
//			MfreeNode node = sdNodes.next();	
//			int nDOF = node.getNumberOfDegreesOfFreedom();	
//			IntPointValues nodeEq = new IntPointValues();	
//			for (int j = 0; j < nDOF; j++) {
//				nodeEq.addPointValue(eqn);
//				eqn++;
//			}	
//			cellEq.add(k, nodeEq);	
//			k++;	
//		}
//
//		for (int i = 0; i < incidence.size(); ++i) {
//			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
//			double[] natCoords = naturalCoords.get(i).getCoords();
//			IVector shapeFunction = shapeFEM.getShapeFunction(natCoords, cartesianNodalCoordsMatrix);
//			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(natCoords, cartesianNodalCoordsMatrix);
//			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) deg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
//			IMatrix aux = (IMatrix) deg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
//			IVector phi = new IVector(aux.getNumCol());
//			IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
//			aux.getRow(0, phi);
//			aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
//			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
//			IMatrix stateVariableFEMOperator = globalAnalysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//			IMatrix gLM = new IMatrix(stateVariableOperator.getNumCol(), stateVariableFEMOperator.getNumCol());
//
//			gLM.mulTransposeLeft(stateVariableOperator, stateVariableFEMOperator);
//
//			double weight = weights.get(i);
//			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
//			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, deg.getGeometricProperties());
//			double coeff = e.getElmCoefficient() * integrationFactor;
//			gLM.scale(weight * jac * coeff);
//
//			Iterator<MfreeNode> dgNodes = degsd.iterator();
//			int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
////			int[] degLocalEqn = new int[dgDOF];
////			k = 0;
////			int n = 0;
////			while (dgNodes.hasNext()) {
////				MfreeNode node = dgNodes.next();		
////				n = lookup(node.getLabel(), sd);	
////				int nDOF = node.getNumberOfDegreesOfFreedom();		
////				for (int j = 0; j < nDOF; j++) {	
////					degLocalEqn[k] = cellEq.get(n).getIntPointValue(j);	
////					k++;		
////				}
////			}
//			ArrayList<Integer> degenEqDof = new ArrayList<Integer>();
//			int index1 = 0;
//			int index2 = 0;
//			while (dgNodes.hasNext()) {
//				MfreeNode mfreeNode = dgNodes.next();
//				index1 = lookup(mfreeNode.getLabel(), sd);
//				int numberDOFPerNode = mfreeNode.getNumberOfDegreesOfFreedom();
//				for (int i1 = 0; i1 < numberDOFPerNode; i1++) {
//					degenEqDof.add(index2, cellEq.get(index1).getIntPointValue(i1));
//					index2++;
//				}
//			}
//
//			for (int l = 0; l < degenEqDof.size(); l++) {
//				for (int j = 0; j < lambdaDOF; j++) {
//					cellG.setElement(degenEqDof.get(i), j, gLM.getElement(l, j));
//				}
//			}
//
//			finalG.add(cellG);
//			cellG.setZero();
//		}
//		return (finalG.sub2(getComplementaryGlm(e).transpose3()));
//	}
	

//	/** {@inheritDoc} */
//	
//	@Override
//	@SuppressWarnings("unchecked")
//	protected IMatrix getComplementaryGlm(Element e) {
//		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
//		ArrayList<IPoint3d> naturalCoords = (ArrayList<IPoint3d>) getBoundaryIncidenceFromDomain(e).get("NaturalCoords");
//		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
//		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
//		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
//		Shape shapeFEM = e.getShape();
//		int mfDOF = e.getNumberOfDegreesOfFreedom();
//		int lambdaDOF = globalAnalysisModel.getNumberOfDOF(shapeFEM.getNumberOfNodes());
//		ArrayList<MfreeNode> sd = e.getSupportDomain();
//		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//		Iterator<MfreeNode> sdNodes = sd.iterator();
//		IMatrix finalCompGlm = new IMatrix(lambdaDOF, mfDOF);
//		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());		
//		int eqn = 0;		
//		int k = 0;	
//
//		while (sdNodes.hasNext()) {
//			MfreeNode node = sdNodes.next();	
//			int nDOF = node.getNumberOfDegreesOfFreedom();	
//			IntPointValues nodeEq = new IntPointValues();	
//			for (int j = 0; j < nDOF; j++) {
//				nodeEq.addPointValue(eqn);
//				eqn++;
//			}
//			cellEq.add(k, nodeEq);	
//			k++;	
//		}
//
//		int nod = e.getShape().getNumberOfNodes();
//		int d = globalAnalysisModel.getDominion();
//		IMatrix prescribedX = new IMatrix(d, nod * mfDOF);
//		prescribedX.setZero();
//		for (int dir = 0; dir < d; ++dir) {
//			for (int node = 0; node < nod; ++node) {
//				ElementNode n = e.getNode(node);
//				if (!(n.getNode().getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir))) {
//					ArrayList<MfreeNode> pointsSd = (ArrayList<MfreeNode>) n.getMfreeNode().getSupportDomain();
//					IMatrix aux;
//					if (n.getMfreeNode().getShapeFunctions() == null) {
//						n.getMfreeNode().setShapeFunctions(e.getMfreeShape().getShapeFunction(n.getNode().getPoint(), n.getMfreeNode().getSupportDomain(), null));	
//						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
//					} else {
//						aux = (IMatrix) n.getMfreeNode().getShapeFunctions();	
//					}
//					IVector phi = new IVector(aux.getNumCol());
//					aux.getRow(0, phi);
//					IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
//					aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
//					IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
//					Iterator<MfreeNode> pointSd = pointsSd.iterator();
//					int pointDOF = e.getGlobalAnalysisModel().getNumberOfDOF(pointsSd.size());
//					int[] pointLocalEqn = new int[pointDOF];
//					int l = 0;
//					int i = 0;
//
//					while (pointSd.hasNext()) {
//						MfreeNode point = pointSd.next();		
//						i = lookup(point.getLabel(), sd);		
//						int nDOF = point.getNumberOfDegreesOfFreedom();		
//						for (int r = 0; r < nDOF; r++) {
//							pointLocalEqn[l] = cellEq.get(i).getIntPointValue(r);	
//							l++;	
//						}
//					}
//
//					for (int s = 0; s < pointDOF; s++) {
//						prescribedX.setElement(dir, (node * mfDOF) + pointLocalEqn[s], stateVariableOperator.getElement(dir, s));			
//					}
//				}
//			}
//		}
//
//		for (int i = 0; i < incidence.size(); ++i) {
//			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
//			double[] natCoords = naturalCoords.get(i).getCoords();
//			IVector shapeFunction = shapeFEM.getShapeFunction(natCoords, cartesianNodalCoordsMatrix);
//			IMatrix derivedShapeFunction = shapeFEM.getDerivedShapeFunction(natCoords, cartesianNodalCoordsMatrix);
//			IMatrix stateVariableFEMOperator = globalAnalysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//			IMatrix compGlm = new IMatrix(lambdaDOF, mfDOF);
//
//			IMatrix prescribedStateVariable = new IMatrix(d, mfDOF);
//			prescribedStateVariable.setZero();
//			for (int dir = 0; dir < d; ++dir) {
//				for (int node = 0; node < nod; ++node) {
//					for (int j = 0; j < mfDOF; ++j) {
//						prescribedStateVariable.setElement(dir, j, prescribedStateVariable.getElement(dir, j) + prescribedX.getElement(dir, (node * mfDOF) + j) * shapeFunction.getElement(node));
//					}
//				}
//			}
//
//			compGlm.mulTransposeLeft(stateVariableFEMOperator, prescribedStateVariable);
//
//			double weight = weights.get(i);
//			double jac = boundaryElementAnalysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
//			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, deg.getGeometricProperties());
//			double coeff = e.getElmCoefficient() * integrationFactor;
//			compGlm.scale(weight * jac * coeff);
//
//			//IMatrix matrixT = boundaryElementAnalysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
//			//matrixT.transpose();
//			//compGlm.mul(matrixT, compGlm);
//
//			finalCompGlm.add(compGlm);
//			compGlm.setZero();
//		}
//		return (finalCompGlm);
//	}

	/** {@inheritDoc} */
	/**
	@Override
	public IVector getRpm(Element e) {
		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
		ArrayList<IPoint3d> naturalCoords = (ArrayList<IPoint3d>) getBoundaryIncidenceFromDomain(e).get("NaturalCoords");
		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedX = new IMatrix(nod, d);
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				if (n.getNodeValues(Node.RESTRAINTS).getBooleanPointValue(dir)) {
					prescribedX.addElement(node, dir, n.getNodeValues(Node.PRE_STATE_VARIABLE).getDoublePointValue(dir));
				} else {
					prescribedX.addElement(node, dir, 0.0);
				}
			}
		}

		Iterator<MfreeNode> sdNodes = sd.iterator();
		IVector cellRPM = new IVector(numberOfDegreesOfFreedom);
		IVector finalRPM = new IVector(numberOfDegreesOfFreedom);
		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());		
		int eqn = 0;		
		int k = 0;	

		while (sdNodes.hasNext()) {
			MfreeNode node = sdNodes.next();	
			int nDOF = node.getNumberOfDegreesOfFreedom();	
			IntPointValues nodeEq = new IntPointValues();	
			for (int j = 0; j < nDOF; j++) {
				nodeEq.addPointValue(eqn);
				eqn++;
			}
			cellEq.add(k, nodeEq);	
			k++;	
		}

		for (int i = 0; i < incidence.size(); ++i) {
			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
			double[] natCoords = naturalCoords.get(i).getCoords();
			IVector shapeFunction = shapeFEM.getShapeFunction(natCoords, cartesianNodalCoordsMatrix);
			IVector prescribedStateVariable = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedStateVariable.mult(shapeFunction, prescribedX);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) deg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) deg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			IVector phi = new IVector(aux.getNumCol());
			IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			aux.getRow(0, phi);
			aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
			stateVariableOperator.transpose();
			IVector rPM = new IVector(stateVariableOperator.getNumRow());

			rPM.mul(stateVariableOperator, prescribedStateVariable);

			double weight = weights.get(i);
			double jac = 1.0;
			double integrationFactor = globalAnalysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, deg.getGeometricProperties());
			double coeff = e.getElmCoefficient() * integrationFactor;
			rPM.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
			int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;

			while (dgNodes.hasNext()) {			
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int j = 0; j < nDOF; j++) {		
					degLocalEqn[k] = cellEq.get(n).getIntPointValue(j);	
					k++;	
				}		
			}		

			for (int l = 0; l < dgDOF; l++) {				
				cellRPM.setElement(degLocalEqn[l], rPM.getElement(l));			
			}			

			finalRPM.add(cellRPM);
			cellRPM.zero();
		}
		return (finalRPM);
	}

	/** {@inheritDoc} */
	/**
	@SuppressWarnings("unchecked")
	@Override
	protected IVector getN(Element e) {
		ArrayList<MfreeNode> incidence = (ArrayList<MfreeNode>) getBoundaryIncidenceFromDomain(e).get("Nodes");
		ArrayList<IPoint3d> naturalCoords = (ArrayList<IPoint3d>) getBoundaryIncidenceFromDomain(e).get("NaturalCoords");
		ArrayList<Double> weights = (ArrayList<Double>) getBoundaryIncidenceFromDomain(e).get("Weights");
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		AnalysisModel globalAnalysisModel = e.getGlobalAnalysisModel();
		AnalysisModel boundaryElementAnalysisModel = e.getAnalysisModel();
		Shape shapeFEM = e.getShape();
		IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = e.getSupportDomain();

		int nod = e.getShape().getNumberOfNodes();
		int d = globalAnalysisModel.getDominion();
		IMatrix prescribedT = new IMatrix(nod, d);
		for (int dir = 0; dir < d; ++dir) {
			for (int node = 0; node < nod; ++node) {
				Node n = e.getNode(node).getNode();
				prescribedT.addElement(node, dir, n.getNodeValues(Node.PRE_DUAL_VARIABLE).getDoublePointValue(dir));
			}
		}

		Iterator<MfreeNode> sdNodes = sd.iterator();
		IVector cellN = new IVector(numberOfDegreesOfFreedom);
		IVector finalN = new IVector(numberOfDegreesOfFreedom);
		ArrayList<IntPointValues> cellEq = new ArrayList<IntPointValues>(sd.size());		
		int eqn = 0;		
		int k = 0;	

		while (sdNodes.hasNext()) {
			MfreeNode node = sdNodes.next();	
			int nDOF = node.getNumberOfDegreesOfFreedom();	
			IntPointValues nodeEq = new IntPointValues();	
			for (int j = 0; j < nDOF; j++) {
				nodeEq.addPointValue(eqn);
				eqn++;
			}
			cellEq.add(k, nodeEq);	
			k++;	
		}

		for (int i = 0; i < incidence.size(); ++i) {
			Degeneration deg = incidence.get(i).getNodalIntegrationCell().getDegenerations().get(0);
			double[] natCoords = naturalCoords.get(i).getCoords();
			IVector shapeFunction = shapeFEM.getShapeFunction(natCoords, cartesianNodalCoordsMatrix);
			IVector prescribedForces = new IVector(boundaryElementAnalysisModel.getDominion());
			prescribedForces.mult(shapeFunction, prescribedT);
			ArrayList<MfreeNode> degsd = (ArrayList<MfreeNode>) deg.getMeshFreeValues().get(Degeneration.SUPPORT_DOMAIN);
			IMatrix aux = (IMatrix) deg.getMeshFreeValues().get(Degeneration.SHAPE_FUNCTIONS);
			IVector phi = new IVector(aux.getNumCol());
			IMatrix dphi = new IMatrix(aux.getNumRow() - 1, aux.getNumCol());
			aux.getRow(0, phi);
			aux.copySubMatrix(1, 0, aux.getNumRow() - 1, aux.getNumCol(), 0, 0, dphi);
			IMatrix stateVariableOperator = globalAnalysisModel.getStateVariablesOperator(dphi, phi, cartesianNodalCoordsMatrix);
			stateVariableOperator.transpose();
			IVector prescribedN = new IVector(stateVariableOperator.getNumRow());

			prescribedN.mul(stateVariableOperator, prescribedForces);

			double weight = weights.get(i);
			double jac = 1.0;
			double coeff = e.getElmCoefficient();
			prescribedN.scale(weight * jac * coeff);

			Iterator<MfreeNode> dgNodes = degsd.iterator();
			int dgDOF = e.getGlobalAnalysisModel().getNumberOfDOF(degsd.size());
			int[] degLocalEqn = new int[dgDOF];
			k = 0;
			int n = 0;

			while (dgNodes.hasNext()) {			
				MfreeNode node = dgNodes.next();		
				n = lookup(node.getLabel(), sd);		
				int nDOF = node.getNumberOfDegreesOfFreedom();		
				for (int j = 0; j < nDOF; j++) {		
					degLocalEqn[k] = cellEq.get(n).getIntPointValue(j);	
					k++;	
				}		
			}		

			for (int l = 0; l < dgDOF; l++) {				
				cellN.setElement(degLocalEqn[l], prescribedN.getElement(l));			
			}			

			finalN.add(cellN);
			cellN.zero();
		}
		return (finalN);
	}

	/** {@inheritDoc} */
	@Override
	public IVector getE(Element e) {
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		if (e instanceof HpBarCell) {
			e1.add(getN(e));	
		}
		return e1;
	}

	/** {@inheritDoc} */
	//@SuppressWarnings("unchecked")
	@Override
	public IVector getF(Element e) throws Exception {
		return null;
	}


	/**
	 * This method computes the matrixes B (Internal Variable Operators) related only to 
	 * plane (stress or strain) analysis model type. 
	 * The matrixes B correspond to the Cell's support domain. This Cell has a single node. 
	 * The list of matrixes B are availed at the node.
	 * The order of matrixes B is the same order of the node support domain.
	 * 
	 * @param nodalIntegrationCell A cell which is the representative domain of a node.
	 * @return The list of matrixes B of the node's support domain availed at this node.
	 */
	public IMatrix getInternalVariablesOperator(NodalIntegrationCell nodalIntegrationCell) {
		//AnalysisModel analysisModel = nodalIntegrationCell.getGlobalAnalysisModel();
		IMatrix c = nodalIntegrationCell.getGlobalCartesianNodalCoordsMatrix();
		ArrayList<MfreeNode> sd = nodalIntegrationCell.getSupportDomain();
		int nNos = sd.size();
		int ip = nodalIntegrationCell.getIntegrationOrder()[0];
		//int suportDomainOriginalDOFS = nodalIntegrationCell.getNumberOfDegreesOfFreedom();
		int enrichedNodalDOFs = nodalIntegrationCell.getNumberOfEnrichedDOF();
		int originalNodalDOFs = nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1);
		double area = nodalIntegrationCell.getArea();
		
		IMatrix b = new IMatrix(3, 2 * (nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1)));

		MfreeShape mfShape = nodalIntegrationCell.getMfreeShape();
		List<Degeneration> degs = new ArrayList<Degeneration>();
		List<Segment> boundaries = nodalIntegrationCell.getListOfBoundaries();
		degs = nodalIntegrationCell.getBoundariesIntegrationPoints();

		int cont = 1;
		int i = 0;
		ListIterator<Degeneration> gns = degs.listIterator();

		IMatrix bx1 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1), nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));
		IMatrix by1 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),  nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));
		IMatrix bx2 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),  nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));
		IMatrix by2 = new IMatrix(nodalIntegrationCell.getAnalysisModel().getNumberOfDOF(1),  nNos * ((enrichedNodalDOFs - originalNodalDOFs) / 2 + 1));

		//int nGL = b.getNumCol();
		
		
		while (gns.hasNext()) {
			Degeneration boundaryIntegrationPoint = gns.next();
			IMatrix phi = mfShape.getShapeFunctionOnly(boundaryIntegrationPoint.getRepresentation().getCartesianCoords(), sd, null, null, nodalIntegrationCell.getAnalysisModel());
			if (cont > ip) {
				cont = 1;
				++i;
			}
			Segment boundary = boundaries.get(i);
			IVector n = boundary.getPerpendicularRightUnitaryVector();
						
			double weight = boundaryIntegrationPoint.getRepresentation().getWeight();
			double jac = boundary.getLength() / 2;
			double integrationFactor = nodalIntegrationCell.getAnalysisModel().getIntegrationFactor(null, null, boundaryIntegrationPoint.getGeometricProperties());
			double coeff = integrationFactor;

			IMatrix bx = phi.scale2(weight * coeff);
			IMatrix by = phi.scale2(weight * coeff);

			bx1.add(bx); // .add(bx);
			by1.add(by);

			if (cont == ip) {
				bx2.add(bx1.scale2((n.getElement(0)) * jac));
				by2.add(by1.scale2((n.getElement(1)) * jac));
				bx1.setZero();
				by1.setZero();
				
			}
			++cont;
		}
//		IMatrix matrixB = analysisModel.getStateVariablesOperator(, null, null, c);
		
		if (c.getNumCol() == 2) {
			for (int i1 = 0; i1 < bx2.getNumCol(); i1++) {
				b.setElement(0, (2 * i1), bx2.getElement(0, i1));          
				b.setElement(1, ((2 * i1) + 1), by2.getElement(1, i1));	
				b.setElement(2, (2 * i1), by2.getElement(1, i1));			
				b.setElement(2, ((2 * i1) + 1), bx2.getElement(0, i1));	
			}
		} else {
			for (int i1 = 0; i1 < bx2.getNumCol(); i1++) {
				b.setElement(0, (2 * i1), bx2.getElement(0, i1));
				b.setElement(1, ((2 * i1) + 1), by2.getElement(1, i1));
				b.setElement(2, (2 * i1), by2.getElement(1, i1));
				b.setElement(2, ((2 * i1) + 1), bx1.getElement(0, i1));
			}
		}
//		for (int nNode = 0; nNode < nNos; ++nNode) {
//			b.setElement(0, 2 * nNode, bx2.getElement(nNode));
//			b.setElement(2, 2 * nNode + 1, bx2.getElement(nNode)); 
//			b.setElement(1, 2 * nNode + 1, by2.getElement(nNode));
//			b.setElement(2, 2 * nNode, by2.getElement(nNode));
//		}
		//Teste de consistência (restrições de integração)
		IVector mTeste = new IVector(b.getNumRow());
		Double valor = 0.0;
	    for (int j = 0; j < b.getNumRow(); j++) {
	    	for (int j2 = 0; j2 < b.getNumCol(); j2++) {
				valor = valor + b.getElement(j, j2);
			}
			mTeste.setElement(j, valor);
			valor = 0.0;
		}
		//Teste
	    System.out.println("Integration Constraints: " + mTeste);
		return (b.scale2(1.0 / area));
	}

	/**
	 * This method computes the matrixes B (Internal Variable Operators) related only to 
	 * plane (stress or strain) analysis model type. 
	 * The matrixes B correspond to the Cell's support domain. This Cell has a single node. 
	 * The list of matrixes B are availed at the node.
	 * The order of matrixes B is the same order of the node support domain.
	 * 
	 * @param nodalIntegrationCell A cell which is the representative domain of a node.
	 * @return The list of matrixes B of the node's support domain availed at this node.
	 */
	/**
	public IMatrix getInternalVariablesOperator(NodalIntegrationCell nodalIntegrationCell) {
		ArrayList<MfreeNode> sd = nodalIntegrationCell.getSupportDomain();
		int nNos = sd.size();
		int ip = nodalIntegrationCell.getIntegrationOrder()[0];
		double area = nodalIntegrationCell.getArea();

		IMatrix b = new IMatrix(3, (2 * nNos));

		MfreeShape mfShape = nodalIntegrationCell.getMfreeShape();
		List<Degeneration> degs = new ArrayList<Degeneration>();
		List<Segment> boundaries = nodalIntegrationCell.getListOfBoundaries();
		degs = nodalIntegrationCell.getBoundariesIntegrationPoints();
		int nNode = 0;

		ListIterator<MfreeNode> nodes = sd.listIterator();
		while (nodes.hasNext()) {
			int cont = 1;
			int i = 0;
			MfreeNode node = nodes.next();
			ListIterator<Degeneration> gns = degs.listIterator();
			double bx1 = 0.0;
			double by1 = 0.0;
			double bx2 = 0.0;
			double by2 = 0.0;

			while (gns.hasNext()) {
				if (cont > ip) {
					cont = 1;
					++i;
				}
				Segment boundary = boundaries.get(i);
				IVector n = boundary.getPerpendicularRightUnitaryVector();
				Degeneration boundaryIntegrationPoint = gns.next();

				double phi = mfShape.getShapeFunctionOnly(boundaryIntegrationPoint.getRepresentation().getCartesianCoords(), node);
				double weight = boundaryIntegrationPoint.getRepresentation().getWeight();
				double jac = boundary.getLength() / 2;
				double integrationFactor = 1.0;
				double coeff = integrationFactor;

				double bx = phi * weight;
				double by = phi * weight;

				bx1 = bx1 + bx;
				by1 = by1 + by;

				if (cont == ip) {
					bx = bx1 * (n.getElement(0)) * (jac * coeff);
					by = by1 * (n.getElement(1)) * (jac * coeff);
					bx1 = 0.0;
					by1 = 0.0;
					bx2 = bx2 + bx;
					by2 = by2 + by;
				}

				++cont;
			}

			b.setElement(0, 2 * nNode, bx2);
			b.setElement(2, 2 * nNode + 1, bx2); 
			b.setElement(1, 2 * nNode + 1, by2);
			b.setElement(2, 2 * nNode, by2);

			++nNode;
		}
		return (b.scale2(1 / area));
	}
	 **/
}
