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

package br.ufmg.dees.insane.persistence.learnPersistence;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Observable;
import java.util.Observer;

import javanet.staxutils.StaxUtilsXMLOutputFactory;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;

import org.apache.axiom.om.OMAbstractFactory;
import org.apache.axiom.om.OMDocument;
import org.apache.axiom.om.OMElement;
import org.apache.axiom.om.OMFactory;
import org.apache.axiom.om.OMNamespace;

import br.ufmg.dees.insane.analysisModel.FrameElmAnalysis;
import br.ufmg.dees.insane.assembler.Assembler;
import br.ufmg.dees.insane.geometry.halfEdgeDataStructure.Vertex;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.FrameElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.learn.LearnModel;
import br.ufmg.dees.insane.persistence.Persistence;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.linearAlgebra.MismatchedSizeException;
import br.ufmg.dees.insane.util.pointValues.PointValues;

/**
 * A class representing PersistenceAsXML using XML Schema for validation
 * and Axiom (Axis2) to handle xml files.
 * 
 * The Class ValidateSAXStream, validates the xml file against the Insane XML Schema
 * 
 * @author Fernandez, Luiz Henrique & Pitangueira, Roque
 * @since January 2003
 */
public class LearnPersistenceAsXML implements Persistence, Observer {

	private Assembler assembler;
	private LearnModel learnModel;
	private ArrayList<Element> elementsToReport = new ArrayList<Element>();
	private ArrayList<Object> pointsToReport = new ArrayList<Object>();

	private Boolean reportNodeEquations = false;
	private Boolean reportDisplacements = false; 
	private Boolean reportStrain = false;
	private Boolean reportStress = false;
	private Boolean reportShapeFunctions = false;
	private Boolean reportDerivedShapeFunctions = false;
	private Boolean reportConstitutiveMatrix = false;
	private Boolean reportNodalLoads = false;
	private Boolean reportEquivalentNodalLoads = false;
	private Boolean reportTransformationMatrix = false;
	private Boolean reportElementLocalStiffness = false;
	private Boolean reportElementStiffness = false;
	private Boolean reportElementEquilibrium = false;
	private Boolean reportModelStiffness = false;
	private Boolean reportModelEquilibrium = false;

	private OMFactory fac;
	private OMNamespace omNs;
	private OMElement root;
	private OMElement elmTitle;
	private OMElement elmSect1;
	private OMElement elmSect2;
	private OMElement elmSect3;

	private static final long serialVersionUID = 1L;

	/**  The OMElement (root xml element=insane) which will be serialized.*/
	private static OMElement docOutput;

	/**
	 * Generates a XML file from the Insane Model Object.
	 * The AXIOM (Axis2 api) is used to handle the creation of the xml.
	 */
	public void fillFileFromModelOutputData() {
		try {
			// Creating formator
			DecimalFormat fmt = new DecimalFormat();
			DecimalFormatSymbols fsym = new DecimalFormatSymbols();
			fsym.setDecimalSeparator('.');
			fmt.setDecimalFormatSymbols(fsym);

			// All the objects which will be serializes are referenced here



			// creating the axiom factory
			fac = OMAbstractFactory.getOMFactory();

			// creating a namespace
			omNs = fac.createOMNamespace("http://docbook.org/ns/docbook", "ns");

			// Creating root element "Insane"
			root = fac.createOMElement("article", null);
			root.declareNamespace(omNs);

			makeTitle("Report - INSANE Learn");
			
			if (reportNodeEquations && reportDisplacements && reportStrain && reportStress) {
				makeSect1("Points");
			}
			if (reportNodeEquations) {
				makeSect2("Node Equations");
				nodeEquations();
			}
			
			if (reportDisplacements) {
				makeSect2("Displacements");
				pointDisplacements();
			}
			
			if (reportStrain) {
				makeSect2("Strain");
				pointStrain();
			}
			
			if (reportStress) {
				makeSect2("Stress");
				pointStress();
			}
			
			if (reportShapeFunctions && reportDerivedShapeFunctions && reportConstitutiveMatrix && reportNodalLoads 
					&& reportEquivalentNodalLoads && reportTransformationMatrix && reportElementLocalStiffness 
					&& reportElementStiffness && reportElementEquilibrium) {
				makeSect1("Elements");
			}
			
			if (reportShapeFunctions) {
				makeSect2("Shape Functions");
				elementShapeFunction();
			}
			
			if (reportDerivedShapeFunctions) {
				makeSect2("Derived Shape Functions");
				elementDerivedShapeFunctions();
			}
			
			if (reportConstitutiveMatrix) {
				makeSect2("Constitutive Matrix");
				elementConstitutiveMatrix();
			}
			
			if (reportNodalLoads) {
				makeSect2("Nodal Loads");
				elementNodalLoads();
			}
			
			if (reportEquivalentNodalLoads) {
				makeSect2("Equivalent Nodal Loads");
				elementEquivalentNodalLoads();
			}
			
			if (reportTransformationMatrix) {
				makeSect2("Transformation Matrix");
				elementTransformationMatrix();
			}
			
			if (reportElementLocalStiffness) {
				makeSect2("Element Local Stiffness Matrix");
				elementLocalStiffnessMatrix();
			}
			
			if (reportElementStiffness) {
				makeSect2("Element Stiffness Matrix");
				elementStiffnessMatrix();
			}
			
			if (reportElementEquilibrium) {
				makeSect2("Element Equilibrium");
				elementEquilibrium();
			}

			if (reportModelStiffness && reportModelEquilibrium) {
				makeSect1("Model");
			}
			
			if (reportModelStiffness) {
				makeSect2("Model Stiffness");
				modelStiffnessMatrix();
			}
			
			if (reportModelEquilibrium) {
				makeSect2("Model Equilibrium");
				modelEquilibrium();
			}
			
			docOutput = root;
		} catch (Exception e) {
			System.out.println("Problems creating the OMElement.");
			System.out.println(e.getMessage());
			System.exit(4);
			// can't set the exception, because of update method.
			// throw new Exception("Problems when coverting InsaneModel to OMElement.\n"+e.getLocalizedMessage());
		}
	}

	/**
	 * The method responsible for creating the table with node equations information.
	 */
	private void nodeEquations() {
		String[][] table = new String[learnModel.getFemModel().getNodesList().size() + 1][learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom() + 1];

		table[0][0] = "Nodes";
		for (int i = 0; i < learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(); i++) {
			table[0][i + 1] = learnModel.getFemModel().getNodesList().get(0).getNodeValues(Node.DOF_LABELS).getStringPointValue().get(i);
		}

		for (int i = 0; i < learnModel.getFemModel().getNodesList().size(); i++) {
			Node node = learnModel.getFemModel().getNodesList().get(i);
			table[i + 1][0] = node.getLabel();
			PointValues pv = node.getNodeValues(Node.EQUATIONS);
			if (pv != null) {
				PointValues labels = node.getNodeValues(Node.DOF_LABELS);
				for (int j = 0; j < labels.getSize(); j++) {
					int equationLabel = 0;
					//Equations	DX
					if (labels.getStringPointValue(j).equals("Dx")) {
						equationLabel = pv.getIntPointValue(j);
					}
					//Equations	DY
					if (labels.getStringPointValue(j).equals("Dy")) {
						equationLabel = pv.getIntPointValue(j);
					}
					//Equations	DZ
					if  (labels.getStringPointValue(j).equals("Dz")) {
						equationLabel = pv.getIntPointValue(j);
					}
					//Equations	RX
					if  (labels.getStringPointValue(j).equals("Rx")) {
						equationLabel = pv.getIntPointValue(j);
					}
					//Equations	RY
					if   (labels.getStringPointValue(j).equals("Ry")) {
						equationLabel = pv.getIntPointValue(j);
					}
					//Equations	RZ
					if   (labels.getStringPointValue(j).equals("Rz")) {
						equationLabel = pv.getIntPointValue(j);
					}
					table[i + 1][j + 1] = "" + equationLabel;
				}
			} 
		}
		makeSect3("Equations");
		makeTable(table);
	}

	/**
	 * The method responsible for creating matrix displacements.
	 */
	private void pointDisplacements() {
		ListIterator<Element> elmIt = learnModel.getFemModel().getElementsList().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			IMatrix displacementMatrix = getDisplacementMatrix(elm);
			ListIterator<Vertex> it = this.getVertexSelection(elm).listIterator();
			if (this.getVertexSelection(elm).size() > 0) {
				makeSect3("Element " + elm.getLabel());
			}
			while (it.hasNext()) {
				Vertex point = it.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixN = elm.getAnalysisModel().getStateVariablesOperator(elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix()), shape, elm.getCartesianNodalCoordsMatrix());

				//U
				matrixN.mul(displacementMatrix);

				makeMatrix(point.getId(), matrixN);
			}
		}
	}

	/**
	 * The method responsible for creating matrix strain.
	 */
	private void pointStrain() {
		ListIterator<Element> elmIt = learnModel.getFemModel().getElementsList().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			IMatrix displacementMatrix = getDisplacementMatrix(elm);
			ListIterator<Vertex> it = this.getVertexSelection(elm).listIterator();
			if (this.getVertexSelection(elm).size() > 0) {
				makeSect3("Element " + elm.getLabel());
			}
			while (it.hasNext()) { 
				Vertex point = it.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixB = elm.getAnalysisModel().getInternalVariablesOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());

				//Strain
				matrixB.mul(displacementMatrix);

				makeMatrix(point.getId(), matrixB);
			}
		}
	}

	/**
	 * The method responsible for creating matrix stress.
	 */
	private void pointStress() {
		ListIterator<Element> elmIt = learnModel.getFemModel().getElementsList().listIterator();
		while (elmIt.hasNext()) { 
			Element elm = elmIt.next();
			IMatrix displacementMatrix = getDisplacementMatrix(elm);
			ListIterator<Vertex> it = this.getVertexSelection(elm).listIterator();
			if (this.getVertexSelection(elm).size() > 0) {
				makeSect3("Element " + elm.getLabel());
			}
			while (it.hasNext()) {
				Vertex point = it.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixB = elm.getAnalysisModel().getInternalVariablesOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());

				IMatrix matrixD = elm.getAnalysisModel().getDualInternalVariablesOperator(elm.getDegenerations().get(0).getMaterial().getPs());

				matrixD.mul(matrixB);

				//Stress
				matrixD.mul(displacementMatrix);

				makeMatrix(point.getId(), matrixD);
			}
		}
	}

	/**
	 * The method responsible for creating element shape functions.
	 */
	private void elementShapeFunction() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());
			ListIterator<Vertex> pointIt = this.getVertexSelection(elm).listIterator();
			while (pointIt.hasNext()) {
				Vertex point = pointIt.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixN = elm.getAnalysisModel().getStateVariablesOperator(elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix()), shape, elm.getCartesianNodalCoordsMatrix());

				makeMatrix(elm.getLabel() + " \u2192 " + point.getId(), matrixN);
			}
		}
	}

	/**
	 * The method responsible for creating element derived shape functions.
	 */
	private void elementDerivedShapeFunctions() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());
			ListIterator<Vertex> pointIt = this.getVertexSelection(elm).listIterator();
			while (pointIt.hasNext()) {
				Vertex point = pointIt.next();
				double[] nc = point.getCoords().getCoords();
				IVector shape = elm.getShape().getShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix derivedShape = elm.getShape().getDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix secondDerivedShape = elm.getShape().getSecondDerivedShapeFunction(nc, elm.getCartesianNodalCoordsMatrix());
				IMatrix matrixB = elm.getAnalysisModel().getInternalVariablesOperator(derivedShape, secondDerivedShape, shape, elm.getCartesianNodalCoordsMatrix());

				makeMatrix(elm.getLabel() + " \u2192 " + point.getId(), matrixB);
			}
		}
	}

	/**
	 * The method responsible for creating element constitutive matrix.
	 */
	private void elementConstitutiveMatrix() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());
			IMatrix matrixD = elm.getAnalysisModel().getDualInternalVariablesOperator(elm.getDegenerations().get(0).getMaterial().getPs());

			makeMatrix(elm.getLabel(), matrixD);
		}
	}

	/**
	 * The method responsible for creating element nodal loads.
	 */
	private void elementNodalLoads() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());

			//Stiffness Matrix
			IMatrix kMatrix = null;
			try {
				kMatrix = elm.getC(); 
			} catch (Exception e) {
				e.printStackTrace();
			} 

			//Forces Vector
			IMatrix fVector = null;
			try {
				fVector = elm.getE().toMatrix();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			kMatrix.mul(learnModel.getInteractiveData().getElementValues(elm).getDisplacementsVector().toMatrix());

			kMatrix.sub(fVector);
			
			makeMatrix(elm.getLabel(), kMatrix);
		}
	}

	/**
	 * The method responsible for creating element equivalent nodal loads.
	 */
	private void elementEquivalentNodalLoads() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());
			
			IVector fe = null;
			try {
				fe = elm.getE();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			makeMatrix(elm.getLabel(), fe.toMatrix());
		}
	}

	/**
	 * The method responsible for creating element transformation matrix.
	 */
	private void elementTransformationMatrix() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());

			IPoint3d point1 = ((Node) elm.getIncidence().get(0)).getPoint();
			IPoint3d point2 = ((Node) elm.getIncidence().get(1)).getPoint();
			IMatrix cn = new IMatrix(3, 3);
			cn.setElement(0, 0, point1.getX());
			cn.setElement(0, 1, point1.getY());
			cn.setElement(0, 2, point1.getZ());
			cn.setElement(1, 0, point2.getX());
			cn.setElement(1, 1, point2.getY());
			cn.setElement(1, 2, point2.getZ());

			//Transformation Matrix
			IMatrix transformationMatrix = ((FrameElmAnalysis) elm.getAnalysisModel()).getTransformationMatrix(null, cn);

			makeMatrix(elm.getLabel(), transformationMatrix);
		}
	}
	
	/**
	 * The method responsible for creating element local stiffness matrix.
	 */
	private void elementLocalStiffnessMatrix() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());
			
			//Stiffness Matrix
			IMatrix kLocalMatrix = ((FrameElmAnalysis) elm.getAnalysisModel()).getLocalStiffnessMatrix(((FrameElement) elm).getPropertiesArray());

			makeMatrix(elm.getLabel(), kLocalMatrix);
		}
	}
	
	/**
	 * The method responsible for creating element stiffness matrix.
	 */
	private void elementStiffnessMatrix() {
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();
			makeSect3("Element " + elm.getLabel());

			//Stiffness Matrix
			IMatrix kMatrix = null;
			try {
				kMatrix = elm.getC(); 
			} catch (Exception e) {
				e.printStackTrace();
			}

			makeMatrix(elm.getLabel(), kMatrix);
		}
	}

	/**
	 * The method responsible for creating element equilibrium equations.
	 */
	private void elementEquilibrium() {
		int count = 0;
		ListIterator<Element> elmIt = this.getElementsSelection().listIterator();
		while (elmIt.hasNext()) {
			Element elm = elmIt.next();

			makeSect3("Element " + elm.getLabel());
			
			//Stiffness Matrix
			IMatrix kMatrix = null;
			IMatrix kToPMatriz = null;
			try {
				kMatrix = elm.getC(); 
				kToPMatriz = elm.getC();
			} catch (Exception e) {
				e.printStackTrace();
			} 

			//Forces Vector
			IMatrix fVector = null;
			try {
				fVector = elm.getE().toMatrix();
			} catch (MismatchedSizeException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}

			kToPMatriz.mul(learnModel.getInteractiveData().getElementValues(elm).getDisplacementsVector().toMatrix());

			kToPMatriz.sub(fVector);

			makeMatrixEquation(kToPMatriz, " = ", kMatrix, " X ", learnModel.getInteractiveData().getElementValues(elm).getDisplacementsVector().toMatrix(), " - ", fVector);
			count++;
		}
	}
	
	/**
	 * The method responsible for creating model stiffness matrix.
	 */
	private void modelStiffnessMatrix() {
		makeSect3("Model");
		//Stiffness Matrix
		IMatrix kMatrix = new IMatrix(learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kMatrix.setZero();
		ArrayList<Integer> labelModel = learnModel.getInteractiveData().getModelValues().getEquationsNumbers();
		ArrayList<Element> elementList = learnModel.getFemModel().getElementsList();
		for (int i = 0; i < elementList.size(); i++) {
			ArrayList<Integer> labelElm = learnModel.getInteractiveData().getElementValues(elementList.get(i)).getEquationsNumbers();
			IMatrix kElmMatrix = null;
			try {
				kElmMatrix = elementList.get(i).getC(); 
				for (int j = 0; j < kElmMatrix.getNumRow(); j++) {
					for (int k = 0; k < kElmMatrix.getNumCol(); k++) {
						int numRow = labelModel.indexOf(labelElm.get(j));
						int numCol = labelModel.indexOf(labelElm.get(k));
						kMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} 
		}

		makeMatrix("Model", kMatrix);
	}

	/**
	 * The method responsible for creating model equilibrium equations.
	 */
	private void modelEquilibrium() {
		makeSect3("Model Equilibrium");

		IMatrix kMatrix = new IMatrix(learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kMatrix.setZero();

		IMatrix kToPMatrix = new IMatrix(learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom(), learnModel.getFemModel().getNodesList().size() * learnModel.getFemModel().getNodesList().get(0).getNumberOfDegreesOfFreedom());
		kToPMatrix.setZero();
		
		ArrayList<Integer> labelModel = learnModel.getInteractiveData().getModelValues().getEquationsNumbers();
		ArrayList<Element> elementList = learnModel.getFemModel().getElementsList();
		for (int i = 0; i < elementList.size(); i++) {
			ArrayList<Integer> labelElm = learnModel.getInteractiveData().getElementValues(elementList.get(i)).getEquationsNumbers();
			IMatrix kElmMatrix = null;
			try {
				kElmMatrix = elementList.get(i).getC(); 
				for (int j = 0; j < kElmMatrix.getNumRow(); j++) {
					for (int k = 0; k < kElmMatrix.getNumCol(); k++) {
						int numRow = labelModel.indexOf(labelElm.get(j));
						int numCol = labelModel.indexOf(labelElm.get(k));
						kMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
						kToPMatrix.setElement(numRow, numCol, kElmMatrix.getElement(j, k) + kMatrix.getElement(numRow, numCol));
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} 
		}

		kToPMatrix.mul(learnModel.getInteractiveData().getModelValues().getDisplacementsVector().toMatrix());

		IVector feVector = new IVector(labelModel.size());
		feVector.zero();
		ListIterator<Element> elemIt = learnModel.getFemModel().getElementsList().listIterator();
		while (elemIt.hasNext()) {
			Element elem = elemIt.next();
			ArrayList<Integer> equationsNumberElem = learnModel.getInteractiveData().getElementValues(elem).getEquationsNumbers();
			IVector feElemVector = elem.getE();
			for (int i = 0; i < equationsNumberElem.size(); i++) {
				int index = labelModel.indexOf(equationsNumberElem.get(i));
				feVector.setElement(index, feVector.getElement(index) + feElemVector.getElement(i));
			}
		}

		kToPMatrix.sub(feVector.toMatrix());

		IVector pVector = new IVector(labelModel.size());
		pVector.zero();
		ListIterator<Node> nodes = learnModel.getFemModel().getNodesList().listIterator();
		while (nodes.hasNext()) {
			Node node = nodes.next();
			if (node.nodeValuesContainsKey(Node.DUAL_VARIABLE)) {
				for (int i = 0; i < node.getNumberOfDegreesOfFreedom(); i++) {
					pVector.setElement(labelModel.indexOf(node.getNodeValues(Node.EQUATIONS).getIntPointValue(i)), node.getNodeValues(Node.DUAL_VARIABLE).getDoublePointValue(i));
				}
			}
		}

		kToPMatrix.add(pVector.toMatrix());

		makeMatrixEquation(kToPMatrix, " = ", kMatrix, " X ", learnModel.getInteractiveData().getModelValues().getDisplacementsVector().toMatrix(), " - ", feVector.toMatrix());
	}

	/**
	 * The method that initialize the displacement matrix according with progress of resolution of the problem.
	 * @param element The element that will get the displacement matrix.
	 * @return displacement The displacement matrix of the given element.
	 */
	private IMatrix getDisplacementMatrix(Element element) {
		Element elm = element;
		IMatrix displacement = new IMatrix(elm.getNumberOfDegreesOfFreedom(), 1);
		displacement.setZero();
		ListIterator<ElementNode> nodeList = elm.getIncidence().listIterator();
		int cont = 0;
		while (nodeList.hasNext()) {
			Node node = nodeList.next();
			for (int j = 0; j < node.getNumberOfDegreesOfFreedom(); j++) {
				displacement.setElement(cont, 0, node.getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(j));
				cont++;
			}
		}
		return displacement;
	}

	/**
	 * Serializes the root OMElement into a XML file.
	 * @param  resultFile  The name of the output file.
	 */
	public void serializeTreeIntoXMLDocument(String resultFile) {
		try {
			// preparing to write the file 
			OutputStream os = new FileOutputStream(resultFile);

			// setting output properties (indentation and so on...)
			XMLOutputFactory factory = new StaxUtilsXMLOutputFactory(XMLOutputFactory.newInstance());
			factory.setProperty(StaxUtilsXMLOutputFactory.INDENTING, Boolean.TRUE);
			XMLStreamWriter writer = factory.createXMLStreamWriter(os);

			// creating a factory 
			OMFactory fac = OMAbstractFactory.getOMFactory();

			// creating a new documentelement
			OMDocument doc = fac.createOMDocument();

			// filling the document (xml header)
			doc.setXMLVersion("1.0");
			doc.setCharsetEncoding("UTF-8");
			doc.setOMDocumentElement(docOutput);

			// write the xml headers
			doc.serialize(os);
			os.write("\n".getBytes());
			// write the root element
			doc.getOMDocumentElement().serializeAndConsume(writer);

			// close the file
			os.flush();
			os.close();
		} catch (Exception e) {
			System.out.println("Problem serializing The Insane OMElement ");
			System.out.println(e.getLocalizedMessage());
			System.exit(1);
		}
	} // end of serializeTreeIntoXMLDocument

	/** {@inheritDoc} */
	@Override
	public void update(Observable arg0, Object arg1) {
		// TODO Auto-generated method stub
	}

	/** {@inheritDoc} */
	@Override
	public void fillInsaneFromFile(String file) throws Exception {
	}

	/**
	 * Return all the vertex selected in a element.
	 * @param element The element which contains the vertex
	 * @return vertexSelection The vertex selection
	 */
	public ArrayList<Vertex> getVertexSelection(Element element) {
		ArrayList<Vertex> vertexSelection = new ArrayList<Vertex>();

		for (int j = 0; j < pointsToReport.size(); j++) {
			Vertex vertex = new Vertex();
			if (pointsToReport.get(j) instanceof Node) {
				for (int i = 0; i < element.getIncidence().size(); i++) {
					if (element.getIncidence().get(i).getNode().equals(pointsToReport.get(j))) {
						vertex.setCoords(element.getNaturalCoords(((Node) pointsToReport.get(j)).getPoint()));
						vertex.setId("Node " + ((Node) pointsToReport.get(j)).getLabel());
						vertexSelection.add(vertex);
						break;
					}
				}
			} else if (element.getDegenerations().contains(pointsToReport.get(j))) {
				vertex.setCoords(((Degeneration) pointsToReport.get(j)).getRepresentation().getNaturalcoords().toDouble());
				vertex.setId("Gauss " + ((Degeneration) pointsToReport.get(j)).getLabel());
				vertexSelection.add(vertex);
			} else if (learnModel.getInteractiveData().getElementValues(element).getPoints().contains(pointsToReport.get(j))) {
				vertex.setCoords(element.getNaturalCoords(((Vertex) pointsToReport.get(j)).getCoords()));
				vertex.setId(((Vertex) pointsToReport.get(j)).getId());
				vertexSelection.add(vertex);
			}
		}
		return vertexSelection;
	}

	/**
	 * Return all elements selected.
	 * @return elementsSelection The elements selection
	 */
	public ArrayList<Element> getElementsSelection() {
		ArrayList<Element> elementsSelection = new ArrayList<Element>();
		for (int count = 0; count < elementsToReport.size(); count++) {
			if (elementsToReport.get(count) instanceof Element) {
				elementsSelection.add(elementsToReport.get(count));
			}
		}

		if (elementsSelection.size() < 1) {
			elementsSelection = learnModel.getFemModel().getElementsList();
		}

		return elementsSelection;
	}

	
	/**
	 * The method responsible by creating the title of the report.
	 * @param label The name of title.
	 */
	public void makeTitle(String label) {
		elmTitle = fac.createOMElement("title", null);
		elmTitle.addChild(fac.createOMText(label));
		root.addChild(elmTitle);
	}

	/**
	 * The method responsible by creating the first section.
	 * @param label The name of first section.
	 */
	public void makeSect1(String label) {
		elmSect1 = fac.createOMElement("sect1", null);
		elmSect1.addChild(fac.createOMText(label));
		elmTitle.addChild(elmSect1);
	}

	/**
	 * The method responsible by creating the second section.
	 * @param label The name of second section.
	 */
	public void makeSect2(String label) {
		elmSect2 = fac.createOMElement("sect2", null);
		elmSect2.addChild(fac.createOMText(label));
		elmSect1.addChild(elmSect2);
	}

	/**
	 * The method responsible by creating the third section.
	 * @param label The name of third section.
	 */
	public void makeSect3(String label) {
		elmSect3 = fac.createOMElement("sect3", null);
		elmSect3.addChild(fac.createOMText(label));
		elmSect2.addChild(elmSect3);
	}

	/**
	 * The method responsible by creating tables.
	 * @param mTable The array of string to create the table.
	 */
	public void makeTable(String[][] mTable) {
		String[][] table = mTable;

		OMElement elmInformalTable = fac.createOMElement("informaltable", null);
		elmSect3.addChild(elmInformalTable);

		OMElement elmTgroup = fac.createOMElement("tgroup", null);
		elmTgroup.addAttribute("cols", "" + table[0].length, null);
		elmTgroup.addAttribute("align", "center", null);
		elmInformalTable.addChild(elmTgroup);

		OMElement elmThead = fac.createOMElement("thead", null);
		elmTgroup.addChild(elmThead);

		OMElement elmRow = fac.createOMElement("row", null);
		elmThead.addChild(elmRow);

		OMElement elmEntry;
		for (int i = 0; i < table[0].length; i++) {
			elmEntry = fac.createOMElement("entry", null);
			elmEntry.addChild(fac.createOMText(table[0][i]));
			elmRow.addChild(elmEntry);
		}

		OMElement elmTbody = fac.createOMElement("tbody", null);
		elmTgroup.addChild(elmTbody);

		for (int i = 1; i < table.length; i++) {
			elmRow = fac.createOMElement("row", null);
			elmTbody.addChild(elmRow);
			for (int j = 0; j < table[0].length; j++) {
				elmEntry = fac.createOMElement("entry", null);
				elmEntry.addChild(fac.createOMText(table[i][j]));
				elmRow.addChild(elmEntry);
			}
		}
	}

	/**
	 * The method that creates a matrix with name.
	 * @param mLabel The name of the matrix.
	 * @param mMatrix The values matrix.
	 */
	public void makeMatrix(String mLabel, IMatrix mMatrix) {
		String label = mLabel;
		IMatrix matrix = mMatrix;
		String open = null;
		String close = null;

		// Creating formator
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator(',');
		fmt.setDecimalFormatSymbols(fsym);

		// Creating math element
		OMElement elmMath = fac.createOMElement("math", null);
		elmMath.addAttribute("xmlns", "http://www.w3.org/1998/Math/MathML", null);
		elmSect3.addChild(elmMath);

		OMElement elmMrow = fac.createOMElement("mrow", null);
		elmMath.addChild(elmMrow);

		OMElement elmMi = fac.createOMElement("mi", null);
		elmMi.addChild(fac.createOMText(label));
		elmMrow.addChild(elmMi);

		OMElement elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText("="));
		elmMrow.addChild(elmMo);

		if (matrix.getNumCol() > 1) {
			open = "[";
			close = "]";
		} else {
			open = "{";
			close = "}";
		}

		OMElement elmMfenced = fac.createOMElement("mfenced", null);
		elmMfenced.addAttribute("open", open, null);
		elmMfenced.addAttribute("close", close, null);
		elmMrow.addChild(elmMfenced);

		elmMrow = fac.createOMElement("mrow", null);
		elmMfenced.addChild(elmMrow);

		OMElement elmMtable = fac.createOMElement("mtable", null);
		elmMrow.addChild(elmMtable);

		for (int i = 0; i < matrix.getNumRow(); i++) {
			OMElement elmMtr = fac.createOMElement("mtr", null);
			elmMtable.addChild(elmMtr);

			for (int j = 0; j < matrix.getNumCol(); j++) {
				OMElement elmMtd = fac.createOMElement("mtd", null);
				elmMtr.addChild(elmMtd);

				elmMi = fac.createOMElement("mi", null);
				elmMi.addChild(fac.createOMText(fmt.format(matrix.getElement(i, j))));
				elmMtd.addChild(elmMi);
			}
		}
	}

	/**
	 * The method responsible for creating matrix equations.
	 * matrixA (m1Operator) matrixB (m2Operator) matrixC (m3Operator) matrixD 
	 * Ex: A = B * C - D
	 * @param matrixA The first matrix
	 * @param m1Operator The first operator
	 * @param matrixB The second matrix
	 * @param m2Operator The second operator
	 * @param matrixC The third matrix
	 * @param m3Operator The third operator
	 * @param matrixD The fourth matrix
	 */
	public void makeMatrixEquation(IMatrix matrixA, String m1Operator, IMatrix matrixB, String m2Operator, IMatrix matrixC, String m3Operator, IMatrix matrixD) {
		IMatrix aMatrix = matrixA;
		IMatrix bMatrix = matrixB;
		IMatrix cMatrix = matrixC;
		IMatrix dMatrix = matrixD;
		String firstOperator = m1Operator;
		String secondOperator = m2Operator;
		String thirdOperator = m3Operator;
		String open = null;
		String close = null;

		// Creating formator
		DecimalFormat fmt = new DecimalFormat();
		DecimalFormatSymbols fsym = new DecimalFormatSymbols();
		fsym.setDecimalSeparator(',');
		fmt.setDecimalFormatSymbols(fsym);

		// Creating math element
		OMElement elmMath = fac.createOMElement("math", null);
		elmMath.addAttribute("xmlns", "http://www.w3.org/1998/Math/MathML", null);
		elmSect3.addChild(elmMath);

		OMElement elmMrow = fac.createOMElement("mrow", null);
		elmMath.addChild(elmMrow);

		// Make the First Matrix
		if (aMatrix.getNumCol() > 1) {
			open = "[";
			close = "]";
		} else {
			open = "{";
			close = "}";
		}

		OMElement elmMatrixMrow = fac.createOMElement("mrow", null);
		elmMrow.addChild(elmMatrixMrow);

		OMElement elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(open));
		elmMrow.addChild(elmMo);

		OMElement elmMtable = fac.createOMElement("mtable", null);
		elmMrow.addChild(elmMtable);

		for (int i = 0; i < aMatrix.getNumRow(); i++) {
			OMElement elmMtr = fac.createOMElement("mtr", null);
			elmMtable.addChild(elmMtr);

			for (int j = 0; j < aMatrix.getNumCol(); j++) {
				OMElement elmMtd = fac.createOMElement("mtd", null);
				elmMtr.addChild(elmMtd);

				OMElement elmMi = fac.createOMElement("mi", null);
				elmMi.addChild(fac.createOMText(fmt.format(aMatrix.getElement(i, j))));
				elmMtd.addChild(elmMi);
			}
		}

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(close));
		elmMrow.addChild(elmMo);

		// Make the First Operator
		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(firstOperator));
		elmMrow.addChild(elmMo);

		// Make the Second Matrix
		if (bMatrix.getNumCol() > 1) {
			open = "[";
			close = "]";
		} else {
			open = "{";
			close = "}";
		}

		elmMatrixMrow = fac.createOMElement("mrow", null);
		elmMrow.addChild(elmMatrixMrow);

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(open));
		elmMrow.addChild(elmMo);

		elmMtable = fac.createOMElement("mtable", null);
		elmMrow.addChild(elmMtable);

		for (int i = 0; i < bMatrix.getNumRow(); i++) {
			OMElement elmMtr = fac.createOMElement("mtr", null);
			elmMtable.addChild(elmMtr);

			for (int j = 0; j < bMatrix.getNumCol(); j++) {
				OMElement elmMtd = fac.createOMElement("mtd", null);
				elmMtr.addChild(elmMtd);

				OMElement elmMi = fac.createOMElement("mi", null);
				elmMi.addChild(fac.createOMText(fmt.format(bMatrix.getElement(i, j))));
				elmMtd.addChild(elmMi);
			}
		}

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(close));
		elmMrow.addChild(elmMo);

		// Make the Second Operator
		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(secondOperator));
		elmMrow.addChild(elmMo);

		// Make the Third Matrix
		if (cMatrix.getNumCol() > 1) {
			open = "[";
			close = "]";
		} else {
			open = "{";
			close = "}";
		}

		elmMatrixMrow = fac.createOMElement("mrow", null);
		elmMrow.addChild(elmMatrixMrow);

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(open));
		elmMrow.addChild(elmMo);

		elmMtable = fac.createOMElement("mtable", null);
		elmMrow.addChild(elmMtable);

		for (int i = 0; i < cMatrix.getNumRow(); i++) {
			OMElement elmMtr = fac.createOMElement("mtr", null);
			elmMtable.addChild(elmMtr);

			for (int j = 0; j < cMatrix.getNumCol(); j++) {
				OMElement elmMtd = fac.createOMElement("mtd", null);
				elmMtr.addChild(elmMtd);

				OMElement elmMi = fac.createOMElement("mi", null);
				elmMi.addChild(fac.createOMText(fmt.format(cMatrix.getElement(i, j))));
				elmMtd.addChild(elmMi);
			}
		}

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(close));
		elmMrow.addChild(elmMo);

		// Make the Third Operator
		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(thirdOperator));
		elmMrow.addChild(elmMo);

		// Make the Fourth Matrix
		if (dMatrix.getNumCol() > 1) {
			open = "[";
			close = "]";
		} else {
			open = "{";
			close = "}";
		}

		elmMatrixMrow = fac.createOMElement("mrow", null);
		elmMrow.addChild(elmMatrixMrow);

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(open));
		elmMrow.addChild(elmMo);

		elmMtable = fac.createOMElement("mtable", null);
		elmMrow.addChild(elmMtable);

		for (int i = 0; i < dMatrix.getNumRow(); i++) {
			OMElement elmMtr = fac.createOMElement("mtr", null);
			elmMtable.addChild(elmMtr);

			for (int j = 0; j < dMatrix.getNumCol(); j++) {
				OMElement elmMtd = fac.createOMElement("mtd", null);
				elmMtr.addChild(elmMtd);

				OMElement elmMi = fac.createOMElement("mi", null);
				elmMi.addChild(fac.createOMText(fmt.format(dMatrix.getElement(i, j))));
				elmMtd.addChild(elmMi);
			}
		}

		elmMo = fac.createOMElement("mo", null);
		elmMo.addChild(fac.createOMText(close));
		elmMrow.addChild(elmMo);
	}

	/**
	 * Return the assembler.
	 * @return assembler
	 */
	public Assembler getAssembler() {
		return assembler;
	}

	/**
	 * Set the assembler.
	 * @param assembler The assembler
	 */
	public void setAssembler(Assembler assembler) {
		this.assembler = assembler;
	}

	/**
	 * Return the learnModel.
	 * @return learnModel
	 */
	public LearnModel getLearnModel() {
		return learnModel;
	}

	/**
	 * Set the learnModel.
	 * @param learnModel The learnModel
	 */
	public void setLearnModel(LearnModel learnModel) {
		this.learnModel = learnModel;
	}

	/**
	 * Set if node equations will or not be reported.
	 * @param reportNodeEquations The reportNodeEquations
	 */
	public void setReportNodeEquations(Boolean reportNodeEquations) {
		this.reportNodeEquations = reportNodeEquations;
	}

	/**
	 * Set if displacements will or not be reported.
	 * @param reportDisplacements The reportDisplacements
	 */
	public void setReportDisplacements(Boolean reportDisplacements) {
		this.reportDisplacements = reportDisplacements;
	}

	/**
	 * Set if strain will or not be reported.
	 * @param reportStrain The reportStrain
	 */
	public void setReportStrain(Boolean reportStrain) {
		this.reportStrain = reportStrain;
	}

	/**
	 * Set if stress will or not be reported.
	 * @param reportStress The reportStress
	 */
	public void setReportStress(Boolean reportStress) {
		this.reportStress = reportStress;
	}

	/**
	 * Set if shape functions will or not be reported.
	 * @param reportShapeFunctions The reportShapeFunctions
	 */
	public void setReportShapeFunctions(Boolean reportShapeFunctions) {
		this.reportShapeFunctions = reportShapeFunctions;
	}

	/**
	 * Set if derived shape functions will or not be reported.
	 * @param reportDerivedShapeFunctions The reportDerivedShapeFunctions
	 */
	public void setReportDerivedShapeFunctions(Boolean reportDerivedShapeFunctions) {
		this.reportDerivedShapeFunctions = reportDerivedShapeFunctions;
	}

	/**
	 * Set if constitutive matrix will or not be reported.
	 * @param reportConstitutiveMatrix The reportConstitutiveMatrix
	 */
	public void setReportConstitutiveMatrix(Boolean reportConstitutiveMatrix) {
		this.reportConstitutiveMatrix = reportConstitutiveMatrix;
	}

	/**
	 * Set if nodal loads will or not be reported.
	 * @param reportNodalLoads The reportNodalLoads
	 */
	public void setReportNodalLoads(Boolean reportNodalLoads) {
		this.reportNodalLoads = reportNodalLoads;
	}

	/**
	 * Set if equivalent nodal loads will or not be reported.
	 * @param reportEquivalentNodalLoads The reportEquivalentNodalLoads
	 */
	public void setReportEquivalentNodalLoads(Boolean reportEquivalentNodalLoads) {
		this.reportEquivalentNodalLoads = reportEquivalentNodalLoads;
	}

	/**
	 * Set if transformation will or not be reported.
	 * @param reportTransformationMatrix The reportTransformationMatrix
	 */
	public void setReportTransformationMatrix(Boolean reportTransformationMatrix) {
		this.reportTransformationMatrix = reportTransformationMatrix;
	}

	/**
	 * Set if local stiffness will or not be reported.
	 * @param reportElementLocalStiffness The reportElementLocalStiffness
	 */
	public void setReportElementLocalStiffness(Boolean reportElementLocalStiffness) {
		this.reportElementLocalStiffness = reportElementLocalStiffness;
	}

	/**
	 * Set if element stiffness will or not be reported.
	 * @param reportElementStiffness The reportElementStiffness
	 */
	public void setReportElementStiffness(Boolean reportElementStiffness) {
		this.reportElementStiffness = reportElementStiffness;
	}

	/**
	 * Set if element equilibrium will or not be reported.
	 * @param reportElementEquilibrium The reportElementEquilibrium
	 */
	public void setReportElementEquilibrium(Boolean reportElementEquilibrium) {
		this.reportElementEquilibrium = reportElementEquilibrium;
	}

	/**
	 * Set if model stiffness will or not be reported.
	 * @param reportModelStiffness The reportModelStiffness
	 */
	public void setReportModelStiffness(Boolean reportModelStiffness) {
		this.reportModelStiffness = reportModelStiffness;
	}

	/**
	 * Set if model equilibrium will or not be reported.
	 * @param reportModelEquilibrium The reportModelEquilibrium
	 */
	public void setReportModelEquilibrium(Boolean reportModelEquilibrium) {
		this.reportModelEquilibrium = reportModelEquilibrium;
	}

	/**
	 * Set the list of elements that will be reported.
	 * @param elementsToReport The elementsToReport
	 */
	public void setElementsToReport(ArrayList<Element> elementsToReport) {
		this.elementsToReport = elementsToReport;
	}

	/**
	 * Set the list of points that will be reported.
	 * @param pointsToReport The pointsToReport
	 */
	public void setPointsToReport(ArrayList<Object> pointsToReport) {
		this.pointsToReport = pointsToReport;
	}
}
