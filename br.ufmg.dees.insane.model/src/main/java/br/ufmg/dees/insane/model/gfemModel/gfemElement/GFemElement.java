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
package br.ufmg.dees.insane.model.gfemModel.gfemElement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.GFemAnalysisModel;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.material.Material;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.ParametricElement;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.problemDriver.ProblemDriver;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.gfemModel.enrichmentType.GlobalLocalEnrichment;
import br.ufmg.dees.insane.model.gfemModel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.pointValues.PointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * A class representing a generalized finite element method.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class GFemElement extends ParametricElement {

	private ParametricElement elm;

	private static final long serialVersionUID = 1L;

	/**
	 * The key talking for do values interpolation (load, restraints, ...) from
	 * element shape function.
	 */
	public static final String VALUES_INTERPOLATION_FROM_ELEMENT = "VALUES_INTERPOLATION_FROM_ELEMENT";

	/**
	 * The key informing who is the global element from local element.
	 */
	public static final String GLOBAL_ELEMENT = "GLOBAL_ELEMENT";

	/**
	 * The key informing who are the local element from global element.
	 */
	public static final String LOCAL_ELEMENTS = "LOCAL_ELEMENTS";

	/**
	 * The key informing how boundary from global element will transfer to local
	 * element. 0->don't transfer any information 1->transfer original Dirichlet
	 * boundary 2->transfer original Neumann boundary 3->transfer Dirichlet
	 * global answer 4->transfer Neumann global answer 5->transfer Dirichlet and
	 * Neumann global answer
	 */
	public static final String BOUNDARY_INFORMATION = "BOUNDARY_INFORMATION";

	/**
	 * The key informing in which step the element is been analysed. step
	 * 1-->global analysis step 2-->local analysis step 3-->global analysis
	 * using local enrichment
	 */
	public static final String STEP_GL = "STEP_GL";

	/**
	 * The key informing what is the local name that the element is inside.
	 * null-->global element (no information about local) something-->the name
	 * of the local model (which was informed in input file)
	 */
	public static final String LOCAL_NAME = "LOCAL_NAME";

	/**
	 * The key informing what local elements are twins with the slave local
	 * element. null-->global element (no information about local)
	 * something-->twins elements
	 */
	public static final String LOCAL_TWINS = "LOCAL_TWINS";

	/**
	 * Return the Internal Variables in a provided point.
	 * 
	 * @param dg The Degeneration located in the point.
	 * @return The IVector containing the Internal Variables in a provided point
	 */
	public IVector getPointInternalVariables(Degeneration dg) {
		double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
		IVector displ = new IVector(this.getStateVariables());
		IMatrix t = elm.getAnalysisModel().getTransformationMatrix(((EnrichedShape) elm.getShape()).getDerivedShapeFunction(a, this), this.getCartesianNodalCoordsMatrix());
		IMatrix matrixB;
		IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a, this);
		matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, elm.getShape().getSecondDerivedShapeFunction(a, this.getCartesianNodalCoordsMatrix()), ((EnrichedShape) this.getShape()).getShapeFunction(a, this), this.getCartesianNodalCoordsMatrix());
		matrixB = dg.internalVariableOperatorModifier(matrixB);
		return (matrixB.mul(t.mul(displ)));
	}

	/**
	 * Return the IMatrix containing the Extrapolated Internal Variables in all element nodes. This method places all Extrapolated Internal Variables at each node in one column of output matrix.
	 * @param key The key of the internal values of the element (ex: strains -> Key = IVAR, stresses -> Key = DIVAR).
	 * @param nRow number of values
	 * @param nCols number of integration points
	 * @param isNormalized indicates if the extrapolated values are normalized
	 * @param supValue superior value of normalization
	 * @param infValue inferior value of normalization
	 * @return nodalInternalVar The Extrapolated Internal Variables in all element nodes.
	 */
	public IMatrix getIVExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue, double infValue) {
		ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
		IMatrix allValues = new IMatrix(nRow, nCols);
		for (int i = 0; i < nCols; i++) {
			Degeneration dg = (this.elm.getDegenerations().get(i));
			coords.add(dg.getRepresentation().getNaturalcoords());
			//IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
			IVector iv = getPointInternalVariables(dg);
			for (int j = 0; j < iv.getSize(); j++) {
				allValues.setElement(j, i, iv.getElement(j));
			}
		}
		
		IMatrix values = new IMatrix(nRow, this.elm.getIncidence().size());
		for (int i = 0; i < allValues.getNumRow(); i++) {
			ArrayList<Double> a = allValues.getRow(i);
			IVector extrapolated = extrapolatesToNodes(coords, a);
			if (isNormalized) {
				double[] normalizing = new double[extrapolated.getSize()];
				for (int cont = 0; cont < extrapolated.getSize(); cont++) {
					double value = extrapolated.getElement(cont);
					if (value > supValue) {
						value = supValue;
					}
					if (value < infValue) {
						value = infValue;
					}
					normalizing[cont] = value;
				}
				extrapolated = new IVector(normalizing);
			} 
			values.setRow(i, extrapolated);
		}
		
		return values;
	}
	
	/**
	 * Return the IMatrix containing the Extrapolated Internal Variables in all element nodes. This method places all Extrapolated Internal Variables at each node in one column of output matrix.
	 * @param key The key of the internal values of the element (ex: strains -> Key = IVAR, stresses -> Key = DIVAR).
	 * @param nRow number of values
	 * @param nCols number of integration points
	 * @param isNormalized indicates if the extrapolated values are normalized
	 * @param supValue superior value of normalization
	 * @param infValue inferior value of normalization
	 * @return nodalInternalVar The Extrapolated Internal Variables in all element nodes.
	 */
	public IMatrix getDIVExtrapolatedValues(String key, int nRow, int nCols, boolean isNormalized, double supValue, double infValue)  {
		ArrayList<INaturalCoords> coords = new ArrayList<INaturalCoords>();
		IMatrix allValues = new IMatrix(nRow, nCols);
		for (int i = 0; i < nCols; i++) {
			Degeneration dg = (this.elm.getDegenerations().get(i));
			coords.add(dg.getRepresentation().getNaturalcoords());
			//IVector iv = (IVector) dg.getRepresentation().getConstitutiveVariables().get(key);
			IVector iv = null;
			try {
				iv = this.getPointDualInternalVariables(getPointInternalVariables(dg).toDoubleArray());
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			for (int j = 0; j < iv.getSize(); j++) {
				allValues.setElement(j, i, iv.getElement(j));
			}
		}
		
		IMatrix values = new IMatrix(nRow, this.elm.getIncidence().size());
		for (int i = 0; i < allValues.getNumRow(); i++) {
			ArrayList<Double> a = allValues.getRow(i);
			IVector extrapolated = extrapolatesToNodes(coords, a);
			if (isNormalized) {
				double[] normalizing = new double[extrapolated.getSize()];
				for (int cont = 0; cont < extrapolated.getSize(); cont++) {
					double value = extrapolated.getElement(cont);
					if (value > supValue) {
						value = supValue;
					}
					if (value < infValue) {
						value = infValue;
					}
					normalizing[cont] = value;
				}
				extrapolated = new IVector(normalizing);
			} 
			values.setRow(i, extrapolated);
		}
		
		return values;
	}
	
	/**
	 * Return the nodal state variable of this Element.
	 * 
	 * @return state variables array
	 */
	public double[] getStateVariables() {
		double[] elmNodeStateVariables = new double[(this.getNumberOfDegreesOfFreedom())];
		ListIterator<ElementNode> nodes = elm.getIncidence().listIterator();
		int j = 0;
		while (nodes.hasNext()) {
			int k = 0;
			ElementNode node = nodes.next();
			// PointValues pv = node.getNodeValues(Node.DOF_LABELS);
			PointValues dofLabels = node.getNode().getNodeValues(Node.DOF_LABELS);
			int nDOF = dofLabels.getSize();
			for (int i = 0; i < nDOF; i++) {
				if (nDOF == elm.getGlobalAnalysisModel().getNumberOfDOF(1)) {
					elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(node.getGlobalDOFIndexes().getIntPointValue(i));
				} else {
					elmNodeStateVariables[k + j] = node.getNode().getNodeValues(Node.STATE_VARIABLE).getDoublePointValue(i);
				}
				k++;
			}
			j = (j + nDOF);
		}
		return (elmNodeStateVariables);
	}

	// /**
	// * Return the Internal Variables in a provided point.
	// *
	// * @param a The array containing the tree natural coordinates of the
	// point.
	// * @return iv The IVector containing the internal variables in a provided
	// * point
	// */
	// public IVector getPointInternalVariables(double[] a) {
	// IMatrix c = this.getCartesianNodalCoordsMatrix();
	// IVector displ = new IVector(this.getStateVariables());
	// IVector natCoordsInGlobCoords = this.getCartesianPointCoords(a);
	// ArrayList<ElementNode> incidence = this.getIncidence();
	//
	// //IMatrix t =
	// this.elm.getAnalysisModel().getTransformationMatrix(this.elm.getShape().getDerivedShapeFunction(a,
	// natCoordsInGlobCoords, c, incidence), c);
	// IMatrix t =
	// this.getAnalysisModel().getTransformationMatrix(((EnrichedShape)
	// this.getShape()).getDerivedShapeFunction(a, this), c);
	// IMatrix matrixB;
	// if (this.getAnalysisModel() instanceof PlaneShell) {
	// Shape ms = this.getMembraneShapeFunction();
	// Shape bs = this.getBendingShapeFunction();
	// IMatrix cl = ((PlaneShell)
	// this.getAnalysisModel()).getLocalCoords(this.getAnalysisModel().getRotationMatrix(null,
	// c), c);
	// matrixB = ((PlaneShell)
	// this.getAnalysisModel()).getInternalVariablesOperator(ms.getDerivedShapeFunction(a,
	// cl),
	// ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl),
	// bs.getDerivedShapeFunction(a, cl), bs.getSecondDerivedShapeFunction(a,
	// cl),
	// bs.getShapeFunction(a, cl), c);
	// } else {
	// //matrixB =
	// this.getAnalysisModel().getInternalVariablesOperator(this.getShape().getDerivedShapeFunction(a,
	// natCoordsInGlobCoords, c, incidence),
	// this.getShape().getSecondDerivedShapeFunction(a, c),
	// this.getShape().getShapeFunction(a, natCoordsInGlobCoords, c, incidence),
	// c);
	//
	// IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a,
	// this);
	// IMatrix d2 = this.getShape().getSecondDerivedShapeFunction(a, c);
	// IMatrix n = ((EnrichedShape) this.getShape()).getShapeFunction(a, this);
	//
	// matrixB = ((GFemAnalysisModel)
	// this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
	//
	// //matrixB = ((GFemAnalysisModel)
	// this.getAnalysisModel()).getInternalVariablesOperator(((EnrichedShape)
	// this.getShape()).getDerivedShapeFunction(a, this.elm),
	// this.getShape().getSecondDerivedShapeFunction(a, c), ((EnrichedShape)
	// this.getShape()).getShapeFunction(a, this.elm), c);
	// }
	// matrixB =
	// this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
	// return (matrixB.mul(t.mul(displ)));
	// }

	/**
	 * Return the Internal Variables in a provided point.
	 * 
	 * @param a The array containing the tree natural coordinates of the point.
	 * @return iv The IVector containing the internal variables in a provided
	 *         point
	 */
	public IVector getPointInternalVariables(double[] a) {
		IMatrix c = this.getCartesianNodalCoordsMatrix();
		IVector displ = new IVector(this.getStateVariables());

		IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
		t.setIdentity();

		IMatrix matrixB;
		IMatrix dG = ((EnrichedShape) this.getShape()).getDerivedShapeFunction(a, this);
		IMatrix d2 = this.getShape().getSecondDerivedShapeFunction(a, c);
		IMatrix n = ((EnrichedShape) this.getShape()).getShapeFunction(a, this);
		matrixB = ((GFemAnalysisModel) this.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
		matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

		return (matrixB.mul(t.mul(displ)));
	}

	/**
	 * Return the Internal Variables in a provided point.
	 * 
	 * @param a The array containing the tree natural coordinates of the point
	 *        (GlobalElement).
	 * @param e ElementSon where parameter a can be found.
	 * @return iv The IVector containing the internal variables in a provided
	 *         point
	 */
	public IVector getPointInternalVariables(double[] a, Element e) {
		IMatrix c = this.getCartesianNodalCoordsMatrix();
		IVector displ = new IVector(this.getStateVariables());

		IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
		t.setIdentity();

		// a no elemento filho
		// a em coord global
		IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
		Shape originalShape = ((EnrichedShape) this.getShape()).getOriginalShape();
		IVector originalShapeFunction = originalShape.getShapeFunction(a, cN);
		IVector locFatherInGlobal = new IVector(cN.getNumCol());
		locFatherInGlobal.mult(originalShapeFunction, cN);

		// --/--passndo a coordenada g do global para o local
		double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
		// --/--

		IMatrix matrixB;
		IMatrix dG = ((EnrichedShape) e.getShape()).getDerivedShapeFunction(b, e);
		IMatrix d2 = e.getShape().getSecondDerivedShapeFunction(b, c);
		IMatrix n = ((EnrichedShape) e.getShape()).getShapeFunction(b, e);
		matrixB = ((GFemAnalysisModel) e.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
		matrixB = e.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

		return (matrixB.mul(t.mul(displ)));
	}

	/**
	 * Return the Internal Variables in a provided point.
	 * 
	 * @param a The array containing the tree natural coordinates of the point.
	 * @return iv The IVector containing the internal variables in a provided
	 *         point
	 * @param e element. 
	 * @throws Exception e.
	 */
	public IVector getPointDualInternalVariables(double[] a, Element e) throws Exception {
		IMatrix c = this.getCartesianNodalCoordsMatrix();
		IVector displ = new IVector(this.getStateVariables());

		IMatrix t = new IMatrix(this.getNumberOfDegreesOfFreedom(), this.getNumberOfDegreesOfFreedom());
		t.setIdentity();

		// a no elemento filho
		// a em coord global
		IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
		Shape originalShape = ((EnrichedShape) this.getShape()).getOriginalShape();
		IVector originalShapeFunction = originalShape.getShapeFunction(a, cN);
		IVector locFatherInGlobal = new IVector(cN.getNumCol());
		locFatherInGlobal.mult(originalShapeFunction, cN);

		// --/--passndo a coordenada g do global para o local
		double[] b = e.getNaturalCoords(new IPoint3d(locFatherInGlobal.getElement(0), locFatherInGlobal.getElement(1))).getCoords();
		// --/--

		IMatrix matrixB;
		IMatrix dG = ((EnrichedShape) e.getShape()).getDerivedShapeFunction(b, e);
		IMatrix d2 = e.getShape().getSecondDerivedShapeFunction(b, c);
		IMatrix n = ((EnrichedShape) e.getShape()).getShapeFunction(b, e);
		matrixB = ((GFemAnalysisModel) e.getAnalysisModel()).getInternalVariablesOperator(dG, d2, n, c);
		matrixB = e.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

		IVector strain = matrixB.mul(t.mul(displ));
		IVector dualVariable = e.getDegenerations().get(0).mountDualInternalVariableVector(strain);

		return dualVariable;
	}

	/**
	 * Return the traction in a provided point.
	 * 
	 * @param a The array containing the tree natural coordinates of point.
	 * @param directionVector direction.
	 * @return sigma The IVector containing the dual internal variables in a
	 *         provided point
	 */
	public IVector getPointTraction(double[] a, IVector directionVector) {

		IVector traction = new IVector(2);

		// dualInternalVariable
		IVector dualVariable = new IVector(3);
		try {
			IVector strain = this.getPointInternalVariables(a);
			dualVariable = this.getDegenerations().get(0).mountDualInternalVariableVector(strain);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} // only for linear case

		// mounting stress tensor
		IMatrix stressTensor = new IMatrix(2, 2);
		stressTensor.setElement(0, 0, dualVariable.getElement(0)); // sigmaxx
		stressTensor.setElement(0, 1, dualVariable.getElement(2)); // tauxy
		stressTensor.setElement(1, 0, dualVariable.getElement(2)); // tauxy
		stressTensor.setElement(1, 1, dualVariable.getElement(1)); // sigmayy

		// calculing traction vector
		traction.mult(directionVector, stressTensor);

		return traction;
	}

	/**
	 * Return the Stresses in a provided point.
	 * 
	 * @param a The array containing the tree natural coordinates of point.
	 * @return sigma The IVector containing the dual internal variables in a
	 *         provided point
	 * @throws Exception An Exception can be thrown
	 */
	public IVector getPointDualInternalVariables(double[] a) throws Exception {
		return this.getDegenerations().get(0).mountDualInternalVariableVector(this.getPointInternalVariables(a));
	}

	/**
	 * Return the IMatrix containing the Internal Variables in all element
	 * nodes. This method places all Internal Variables at each node in one
	 * column of output matrix. This method was modified from original because
	 * for Gfem process is necessary add new parameters (incidence and
	 * naturalCoords in Global coords)
	 * 
	 * @return nodalInternalVar The Internal Variables in all element nodes.
	 */
	public IMatrix getNodalPointInternalVariables() {
		IMatrix natCoords = this.getShape().getNaturalNodalCoords();
		IMatrix nodalInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfInternalVariables(), natCoords.getNumCol());
		double[] aNodeNatCoord = new double[natCoords.getNumRow()];
		// to nodal points
		for (int i = 0; i < natCoords.getNumCol(); i++) {
			// to natural coords. (xi, eta, zeta)
			for (int j = 0; j < natCoords.getNumRow(); j++) {
				aNodeNatCoord[j] = natCoords.getElement(j, i);
			}
			nodalInternalVar.setColumn(i, this.getPointInternalVariables(aNodeNatCoord));
		}
		return nodalInternalVar;
	}

	/**
	 * Return the IMatrix containing the Internal Variables in all element
	 * nodes. This method places all Internal Variables at each node in one
	 * column of output matrix.
	 * 
	 * @return nodalInternalVar The Internal Variables in all element nodes.
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getNodalPointDualInternalVariables() throws Exception {
		IMatrix natCoords = this.getShape().getNaturalNodalCoords();
		IMatrix nodalDualInternalVar = new IMatrix(this.getAnalysisModel().getNumberOfDualInternalVariables(), natCoords.getNumCol());
		double[] aNodeNatCoord = new double[natCoords.getNumRow()];
		// this for is to look for all nodal points
		for (int i = 0; i < natCoords.getNumCol(); i++) {
			// this for is to look for the coordinates xi, eta, zeta.
			for (int j = 0; j < natCoords.getNumRow(); j++) {
				aNodeNatCoord[j] = natCoords.getElement(j, i);
			}
			nodalDualInternalVar.setColumn(i, this.getPointDualInternalVariables(aNodeNatCoord));
		}
		return nodalDualInternalVar;
	}

	/** {@inheritDoc} */
	public void setParametricElm(Element elm) {
		this.elm = ((ParametricElement) elm);
	}

	/** {@inheritDoc} */
	public Element getParametricElm() {
		return this.elm;
	}

	/**
	 * Returns the label of this Element.
	 * 
	 * @return The label of this Element.
	 */
	public String getLabel() {
		return (this.elm.getLabel());
	}

	/**
	 * Sets the label of this Element.
	 * 
	 * @param a The label of this Element.
	 */
	public void setLabel(String a) {
		this.elm.setLabel(a);
	}

	/**
	 * Returns the AnalysisModel of this Element.
	 * 
	 * @return The AnalysisModel of this Element.
	 */
	public AnalysisModel getAnalysisModel() {
		return (this.elm.getAnalysisModel());
	}

	/**
	 * Sets the AnalysisModel of this Element.
	 * 
	 * @param a The AnalysisModel of this Element.
	 */
	public void setAnalysisModel(AnalysisModel a) {
		this.elm.setAnalysisModel(a);
	}

	/**
	 * Returns the constitutiveModel of this Element.
	 * 
	 * @return Returns the constitutiveModel.
	 */
	public ConstitutiveModel getConstitutiveModel() {
		return this.elm.getConstitutiveModel();
	}

	/**
	 * Sets the constitutiveModel of this Element.
	 * 
	 * @param constitutiveModel The constitutiveModel to set.
	 */
	public void setConstitutiveModel(ConstitutiveModel constitutiveModel) {
		this.elm.setConstitutiveModel(constitutiveModel);
	}

	/**
	 * Returns the Shape of this Element.
	 * 
	 * @return The Shape of this Element.
	 */
	public Shape getShape() {
		return this.elm.getShape();
	}

	/**
	 * Sets the Shape of this Element.
	 * 
	 * @param a The Shape of this Element.
	 */
	public void setShape(Shape a) {
		this.elm.setShape(a);
	}

	/**
	 * Gets the problem driver of this element.
	 * 
	 * @return Returns the problem driver of this element.
	 */
	public ProblemDriver getMyProblemDriver() {
		return this.elm.getMyProblemDriver();
	}

	/**
	 * Sets the problem driver of this element.
	 * 
	 * @param myProblemDriver The ProblemDriver to set.
	 */
	public void setMyProblemDriver(ProblemDriver myProblemDriver) {
		this.elm.setMyProblemDriver(myProblemDriver);
	}

	/**
	 * Returns the incidence of this Element.
	 * 
	 * @return The incidence of this Element.
	 */
	public ArrayList<ElementNode> getIncidence() {
		return this.elm.getIncidence();
	}

	/**
	 * Sets the incidence of this Element.
	 * 
	 * @param a The incidence of this Element.
	 */
	public void setIncidence(ArrayList<ElementNode> a) {
		this.elm.setIncidence(a);
	}

	/**
	 * Returns the Node in the specified position of the incidence of this
	 * Element.
	 * 
	 * @param a The position of the desired Node in the incidence.
	 * @return The Node in the specified position of the incidence of this
	 *         Element.
	 */
	public ElementNode getNode(int a) {
		return (this.elm.getNode(a));
	}

	/**
	 * Returns the Node with the specified label.
	 * 
	 * @param a The label of the desired Node.
	 * @return The Node with the specified label.
	 */
	public ElementNode getNode(String a) {
		return this.elm.getNode(a);
	}

	/**
	 * Sets the node to this Element.
	 * 
	 * @param a A Node a in a specified position b.
	 * @param b The position of the Node in the incidence.
	 */
	public void setNode(ElementNode a, int b) {
		this.elm.setNode(a, b);
	}

	/**
	 * Adds the specified Node to the incidence.
	 * 
	 * @param a The Node to be added to the incidence.
	 */
	public void addNode(Node a) {
		this.elm.addNode(a);
	}

	/**
	 * Returns the degeneration list of this Element.
	 * 
	 * @return The degeneration list of this Element.
	 */
	public ArrayList<Degeneration> getDegenerations() {
		return (this.elm.getDegenerations());
	}

	/**
	 * Returns the degeneration with the specified label.
	 * 
	 * @param label The specified label.
	 * @return The degeneration with the specified label.
	 */
	public Degeneration getDegeneration(String label) {
		return this.elm.getDegeneration(label);
	}

	/**
	 * Inits this element.
	 */
	public void init() {

		int[] integrationOrder = this.elm.getIntegrationOrder();

		// initializing integration order
		this.initIntegrationOrder();

		// creating correct number of degenerations
		int dgNumber = integrationOrder[0];
		if (integrationOrder[1] != 0) {
			dgNumber = dgNumber * integrationOrder[1];
		}
		if (integrationOrder[2] != 0) {
			dgNumber = dgNumber * integrationOrder[2];
		}
		for (int i = 1; i < dgNumber; i++) {
			this.addDegeneration(this.getDegenerations().get(0));
		}

		this.elm.setIntegrationOrder(integrationOrder);

		this.initDegenerations();
		ListIterator<Degeneration> dgs = this.elm.getDegenerations().listIterator();
		while (dgs.hasNext()) {
			Degeneration dgn = dgs.next();
			dgn.init();
		}
		this.setDOFLabels();
		this.setElementGlobalIndexes();
		this.setProblemDriver();

		// setting local elements
		ArrayList<Element> localElements = new ArrayList<Element>();
		localElements.add(this);
		this.setElementValues("LOCAL_ELEMENTS", localElements);

	}

	/**
	 * Assigns initial state.
	 */
	public void assignInitialState() {
		this.elm.assignInitialState();
	}

	/**
	 * Returns the matrix A of this Element in the global coords.
	 * 
	 * @return The matrix A of this Element in the global coords.
	 */
	public IMatrix getA() {
		return this.getProblemDriver().getA(this);
	}

	/**
	 * Returns the matrix B of this Element in the global coords.
	 * 
	 * @return The matrix B of this Element in the global coords.
	 */
	public IMatrix getB() {
		return this.getProblemDriver().getB(this);
	}

	/**
	 * Returns the matrix C of this Element in the global coords.
	 * 
	 * @return The matrix C of this Element in the global coords.
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getC() throws Exception {
		return this.getProblemDriver().getC(this);
	}

	/**
	 * Returns the vector E of this Element in the global coords.
	 * 
	 * @return The vector E of this Element in the global coords.
	 */
	public IVector getE() {
		return this.getProblemDriver().getE(this);
	}

	/**
	 * Returns the vector F of this Element in the global coords.
	 * 
	 * @return The vector F of this Element in the global coords.
	 * @throws Exception An Exception can be thrown
	 */
	public IVector getF() throws Exception {
		return this.getProblemDriver().getF(this);
	}

	/**
	 * Returns the incremental form of matrix A of this Element in the global
	 * coords.
	 * 
	 * @return The incremental form of matrix A of this Element in the global
	 *         coords.
	 */
	public IMatrix getIncrementalA() {
		return this.getProblemDriver().getIncrementalA(this);
	}

	/**
	 * Returns the incremental form of matrix B of this Element in the global
	 * coords.
	 * 
	 * @return The incremental form of matrix B of this Element in the global
	 *         coords.
	 */
	public IMatrix getIncrementalB() {
		return this.elm.getIncrementalB();
	}

	/**
	 * Returns the incremental form of matrix C of this Element in the global
	 * coords.
	 * 
	 * @return The incremental form of matrix C of this Element in the global
	 *         coords.
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getIncrementalC() throws Exception {
		return this.elm.getProblemDriver().getIncrementalC(this);
	}

	/**
	 * Returns the total form of matrix A of this Element in the global coords.
	 * 
	 * @return The total form of matrix A of this Element in the global coords.
	 */
	public IMatrix getTotalA() {
		return this.elm.getTotalA();
	}

	/**
	 * Returns the total form of matrix B of this Element in the global coords.
	 * 
	 * @return The total form of matrix B of this Element in the global coords.
	 */
	public IMatrix getTotalB() {
		return this.elm.getTotalB();
	}

	/**
	 * Returns the total form of matrix C of this Element in the global coords.
	 * 
	 * @return The total form of matrix C of this Element in the global coords.
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getTotalC() throws Exception {
		return this.elm.getTotalC();
	}

	/**
	 * Return the number of degress of freedom of this Element.
	 * 
	 * @return The number of degrees of freedom.
	 */
	public int getNumberOfDegreesOfFreedom() {
		ListIterator<ElementNode> nds = this.getIncidence().listIterator();
		int ndf = 0;
		while (nds.hasNext()) {
			Node node = (Node) nds.next();
			ndf += node.getNumberOfDegreesOfFreedom();
		}
		return ndf;
	}

	/**
	 * Return the number of enriched degrees of freedom of this Element.
	 * 
	 * @return The number of degrees of freedom.
	 */
	public int getNumberOfEnrichedDOF() {
		return this.elm.getNumberOfEnrichedDOF();
	}

	/**
	 * Returns the cartesian nodal coordinates matrix of this Element.
	 * 
	 * @return The cartesian nodal coordinates matrix.
	 */
	public IMatrix getCartesianNodalCoordsMatrix() {
		return this.elm.getCartesianNodalCoordsMatrix();
	}

	/**
	 * Returns the cartesian nodal coordinates matrix of this Element.
	 * 
	 * @return The cartesian nodal coordinates matrix.
	 */
	public IMatrix getLocalCartesianNodalCoordsMatrix() {
		return this.elm.getLocalCartesianNodalCoordsMatrix();
	}

	/**
	 * Returns the cartesian nodal coordinates matrix of this Element.
	 * 
	 * @return The cartesian nodal coordinates matrix.
	 */
	public IMatrix getGlobalCartesianNodalCoordsMatrix() {
		return this.elm.getGlobalCartesianNodalCoordsMatrix();
	}

	/**
	 * Returns the cartesian nodal coordinates vector of this Element.
	 * 
	 * @return The cartesian nodal coordinates vector.
	 */
	public IVector getCartesianNodalCoordsVector() {
		return this.elm.getCartesianNodalCoordsVector();
	}

	/**
	 * Returns the updated cartesian nodal coordinates matrix of this Element.
	 * 
	 * @return The updated cartesian nodal coordinates matrix.
	 */
	public IMatrix getUpdatedCartesianNodalCoordsMatrix() {
		return this.elm.getUpdatedCartesianNodalCoordsMatrix();
	}

	/**
	 * Returns the cartesian nodal coordinates vector of this Element.
	 * 
	 * @return The cartesian nodal coordinates vector.
	 */
	public IVector getUpdatedCartesianNodalCoordsVector() {
		return this.elm.getUpdatedCartesianNodalCoordsVector();
	}

	/**
	 * Returns the cartesian nodal displacements matrix of this Element.
	 * 
	 * @return The cartesian nodal displacements matrix.
	 */
	public IMatrix getCartesianNodalDisplacementsMatrix() {
		return this.getCartesianNodalDisplacementsMatrix();
	}

	/**
	 * Returns the cartesian nodal displacements vector of this Element.
	 * 
	 * @return The cartesian nodal displacements vector.
	 */
	public IVector getCartesianNodalDisplacementsVector() {
		return this.elm.getCartesianNodalDisplacementsVector();
	}

	/**
	 * Sets DOF labels.
	 */
	public void setDOFLabels() {
		ArrayList<StringPointValues> nodalDOFlabels = this.getAnalysisModel().getDOFLabels(this.elm.getIncidence().size());
		ListIterator<ElementNode> nodes = this.elm.getIncidence().listIterator();
		int i = 0;
		StringPointValues oldDOFs = new StringPointValues();
		StringPointValues newDOFs = new StringPointValues();
		while (nodes.hasNext()) {
			ElementNode node = nodes.next();
			newDOFs = nodalDOFlabels.get(i);
			node.setDofLables(newDOFs);
			if (node.getNodeValues(Node.DOF_LABELS) == null) {
				this.getNode(i).init(newDOFs);
			} else {
				oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
				if (newDOFs.getSize() > oldDOFs.getSize()) {
					this.getNode(i).init(newDOFs);
				} else { // gfem
					this.getNode(i).init(oldDOFs); // gfem
				}
			}
			i++;
		}
	}

	/**
	 * Return the IVector containing the cartesian coordinates of a point.
	 * 
	 * @param point The natural coordinates of the point.
	 * @return The IVector containing the cartesian coordinates of a point.
	 */
	public IVector getCartesianPointCoords(double[] point) {
		return this.elm.getCartesianPointCoords(point);
	}

	/** {@inheritDoc} */
	public IVector computeNonLocalVariables(IVector e, AnalysisModel am, Material mat, HashMap<Object, Object> cv, HashMap<Object, Object> previous) {
		return this.elm.computeNonLocalVariables(e, am, mat, cv, previous);
	}

	/**
	 * Update the non local variable.
	 */
	public void updateNonLocalVariables() {
		this.elm.updateNonLocalVariables();
	}

	/**
	 * Return the Almansi Internal Variables in a provided point.
	 * 
	 * @param dg The Degeneration located in the point.
	 * @return The IVector containing the Almansi Internal Variables in a
	 *         provided point
	 */
	public IVector getPointAlmansiInternalVariables(Degeneration dg) {
		return this.elm.getPointAlmansiInternalVariables(dg);
	}

	/**
	 * Return the Green Internal Variables in a provided point.
	 * 
	 * @param dg The Degeneration located in the point.
	 * @return The IVector containing the Gree Internal Variables in a provided
	 *         point
	 */
	public IVector getPointGreenInternalVariables(Degeneration dg) {
		return this.elm.getPointGreenInternalVariables(dg);
	}

//	/**
//	 * Return the IMatrix containing the Extrapolated Internal Variables in all
//	 * element nodes. This method places all Extrapolated Internal Variables at
//	 * each node in one column of output matrix.
//	 * 
//	 * @return nodalInternalVar The Extrapolated Internal Variables in all
//	 *         element nodes.
//	 */
//	public IMatrix getExtrapolatedNodalPointInternalVariables() {
//		return this.elm.getExtrapolatedNodalPointInternalVariables();
//	}
//
//	/**
//	 * Return the IMatrix containing the Extrapolated Internal Variables in all
//	 * element nodes. This method places all Extrapolated Internal Variables at
//	 * each node in one column of output matrix.
//	 * 
//	 * @return nodalInternalVar The Extrapolated Internal Variables in all
//	 *         element nodes.
//	 * @throws Exception An Exception can be thrown
//	 */
//	public IMatrix getExtrapolatedNodalPointDualInternalVariables() throws Exception {
//		return this.elm.getExtrapolatedNodalPointDualInternalVariables();
//	}

	/**
	 * Return the Internal Variables in a provided degeneration.
	 * 
	 * @param dg The degeneration.
	 * @return The IVector containing the InternalVariables in a provided
	 *         degeneration
	 */
	public IVector getDegenerationInternalVariables(Degeneration dg) {
		return this.elm.getDegenerationInternalVariables(dg);
	}

	/**
	 * Return the Internal Variables in a provided material point of a
	 * degeneration.
	 * 
	 * @param dg The degeneration.
	 * @param mplabel The material point label.
	 * @param mp The material point label.
	 * @return The IVector containing the InternalVariables in a provided
	 *         material point of a degeneration.
	 */
	public IVector getMPInternalVariables(Degeneration dg, String mplabel, MaterialPoint mp) {
		return this.elm.getMPInternalVariables(dg, mplabel, mp);
	}

	/**
	 * Return the Internal Variables in a provided material point of a
	 * degeneration.
	 * 
	 * @param dg The degeneration.
	 * @param mplabel The material point label.
	 * @return The IVector containing the InternalVariables in a provided
	 *         material point of a degeneration.
	 */
	public IVector getMPInternalVariables(Degeneration dg, String mplabel) {
		return this.elm.getMPInternalVariables(dg, mplabel);
	}

	/**
	 * Return the Dual Internal Variables in a provided material point of a
	 * degeneration.
	 * 
	 * @param dg The degeneration.
	 * @param mplabel The material point label.
	 * @return sigma The IVector containing the DualInternalVariables in a
	 *         provided material point of a degeneration.
	 * @throws Exception An Exception can be thrown
	 */
	public IVector getMPDualInternalVariables(Degeneration dg, String mplabel) throws Exception {
		return this.elm.getMPDualInternalVariables(dg, mplabel);
	}

	/** {@inheritDoc} */
	public IVector getMPDualInternalVariables(Degeneration dg, String mpLabel, MaterialPoint mp) throws Exception {
		return this.elm.getMPDualInternalVariables(dg, mpLabel, mp);
	}

	/**
	 * The method returns the elementValues.
	 * 
	 * @return Returns The elementValues.
	 */
	public HashMap<String, Object> getElementValues() {
		return this.elm.getElementValues();
	}

	/**
	 * The method set the field elementValues from the parameter elementValues.
	 * 
	 * @param elementValues The elementValues to set.
	 */
	public void setElementValues(HashMap<String, Object> elementValues) {
		this.elm.setElementValues(elementValues);
	}

	/**
	 * Sets an object at a key of Element Values.
	 * 
	 * @param key The key to set the object.
	 * @param obj The object to set.
	 */
	public void setElementValues(String key, Object obj) {
		this.elm.setElementValues(key, obj);
	}

	/**
	 * Returns true if the element has the values for the key.
	 * 
	 * @param key The key of the values.
	 * @return True if the element has the values for the key.
	 */
	public boolean elementValuesContainsKey(String key) {
		return this.elm.elementValuesContainsKey(key);
	}

	/**
	 * Returns the element point values.
	 * 
	 * @param key The key of the point values.
	 * @return The node point values.
	 */
	public Object getElementValues(String key) {
		return this.elm.getElementValues(key);
	}

	/**
	 * Returns the given point in natural coordinates.
	 * 
	 * @param aPoint The XYZ coordinates of the point.
	 * @return natCoord The natural coordinates of the point.
	 */
	public IPoint3d getNaturalCoords(IPoint3d aPoint) {
		return this.elm.getNaturalCoords(aPoint);
	}

	/**
	 * @return the problemDriver
	 */
	public ProblemDriver getProblemDriver() {
		return this.elm.getProblemDriver();
	}

	/**
	 * @param problemDriver the problemDriver to set
	 */
	public void setProblemDriver(ProblemDriver problemDriver) {
		this.elm.setProblemDriver(problemDriver);
	}

	/**
	 * Sets the problem driver.
	 */
	public void setProblemDriver() {
		this.elm.setProblemDriver();
		// Shape oldShape = this.getShape(); //store the old shape
		// Shape newShape = new EnrichedShape(); //make the new shape (now the
		// shape is enriched)
		// newShape.setOriginalShape(oldShape); //store the old shape into the
		// enrichedShape (will be important to construct the shapeFuction)
		// this.elm.setShape(newShape); //now the shape is enriched too
	}

	/**
	 * Tells the element that the non-linear analysis iteration has ended. Then,
	 * the element makes what he is supposed to do (default: does nothing).<br>
	 * Used in FrameElement non-linear analysis.
	 */
	public void setIterationEnd() {
	}

	/**
	 * @return the globalAnalysisModel
	 */
	public AnalysisModel getGlobalAnalysisModel() {
		return this.elm.getGlobalAnalysisModel();
	}

	/**
	 * @param globalAnalysisModel the globalAnalysisModel to set
	 */
	public void setGlobalAnalysisModel(AnalysisModel globalAnalysisModel) {
		this.elm.setGlobalAnalysisModel(globalAnalysisModel);
	}

	/**
	 * Sets the dof indexes in the element according with global analysis model.
	 * <p>
	 * Method must be called after the method init() of the element.
	 * 
	 */
	public void setElementGlobalIndexes() {
		this.elm.setElementGlobalIndexes();
	}

	/**
	 * Generates a list of the elements that combine with a given analysis
	 * model.
	 * 
	 * @param am The given analysis model
	 * @return An array with the elements that combine with the given analysis
	 *         model
	 */
	public static ArrayList<Element> getCombinables(AnalysisModel am) {
		ArrayList<Element> elementList = new ArrayList<Element>();
		ArrayList<Element> all = Element.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			Element e = all.get(i);
			if (e.isCombinable(am)) {
				elementList.add(e);
			}
		}
		return elementList;
	}

	/**
	 * Creates a instance of Element according with its label.
	 * 
	 * @param s The string label of the Element to be created
	 * @return A instance of Element according with its label
	 */
	public static Element createInstance(String s) {
		ArrayList<Element> all = Element.getInstanciables();
		for (int i = 0; i < all.size(); i++) {
			Element e = all.get(i);
			if (e.getLabel().equals(s.trim())) {
				return e;
			}
		}
		return null;
	}

	/**
	 * Returns the local stiffness.
	 * 
	 * @return localStifness
	 */
	public IMatrix getLocalStiffness() {
		return this.elm.getLocalStiffness();
	}

	@Override
	public void addDegeneration(Degeneration dg) {
		this.elm.addDegeneration(dg);
	}

	@Override
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> a, ArrayList<Double> d) {
		return this.elm.extrapolatesToNodes(a, d);
	}

	@Override
	public double getElmCoefficient() {
		return this.elm.getElmCoefficient();
	}

	@Override
	public void initDegenerations() {
		this.elm.initDegenerations();
	}

	@Override
	public boolean isCombinable(AnalysisModel a) {
		return this.elm.isCombinable(a);
	}

	@Override
	public void update() {
		this.elm.update();
	}

	/**
	 * Inits the integration order of this element with the default integration
	 * order informed by the shape. If another integration order was previously
	 * informed, as to reduce it, this method does nothing.
	 */
	private void initIntegrationOrder() {
		int[] integrationOrder = this.elm.getIntegrationOrder();
		if (integrationOrder == null) {
			integrationOrder = this.getShape().getDerivedIntegrationOrder();
		}
		if (integrationOrder[0] == 0) {
			int[] defaultIO = this.getShape().getDerivedIntegrationOrder();
			for (int i = 0; i < defaultIO.length; i++) {
				integrationOrder[i] = defaultIO[i];
			}
		}
	}

	/**
	 * Gets the integration order of this element.
	 * 
	 * @return Returns the integration order of this element.
	 */
	public int[] getIntegrationOrder() {
		return this.elm.getIntegrationOrder();
	}

	/**
	 * Sets the integration order of this element.
	 * 
	 * @param io The IntegrationOrder to set.
	 */
	public void setIntegrationOrder(int[] io) {
		this.elm.setIntegrationOrder(io);
	}

	/**
	 * Geting penalty factor part from C Matrix.
	 * 
	 * @return penalty factor part from C Matrix
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getCpm() throws Exception {
		return this.elm.getProblemDriver().getCpm(this);
	}

	/**
	 * Geting penalty factor part from C Matrix.
	 * 
	 * @return penalty factor part from C Matrix
	 * @throws Exception An Exception can be thrown
	 */
	public IMatrix getCpmCauchy() throws Exception {
		return this.elm.getProblemDriver().getCpmCauchy(this);
	}

	/**
	 * Geting penalty factor part from E (related with restraint, so Rpm)
	 * Matrix.
	 * 
	 * @return penalty factor part from e matrix
	 */
	public IVector getRpm() {
		return this.elm.getProblemDriver().getRpm(this);
	}

	/**
	 * Geting penalty factor part from E (related with restraint, so Rpm)
	 * Matrix.
	 * 
	 * @return penalty factor part from e matrix
	 */
	public IVector getRpmCauchy() {
		return this.elm.getProblemDriver().getRpmCauchy(this);
	}

	/**
	 * @return element.
	 */
	public ParametricElement getElm() {
		return elm;
	}

	/**
	 * @param elm element.
	 */
	public void setElm(ParametricElement elm) {
		this.elm = elm;
	}

	/**
	 * Verify if the element contains some node with Global Local Enrichment.
	 * 
	 * @return if exist some node with Global Local enrichment returns true
	 */
	public boolean isEnrichedAsGlobalLocal() {
		boolean isEnriched = false;
		for (int i = 0; i < this.getIncidence().size(); i++) {
			for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
				if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof GlobalLocalEnrichment) {
					isEnriched = true;
				}
			}
		}
		return isEnriched;
	}

	/**
	 * Verify if the element contains some node with Global Local Enrichment.
	 * 
	 * @return if exist some node with Global Local enrichment returns true
	 */
	public ArrayList<ElementNode> getNodesWithGLEnrichment() {
		ArrayList<ElementNode> nodesEnriched = new ArrayList<ElementNode>();
		for (int i = 0; i < this.getIncidence().size(); i++) {
			for (int j = 0; j < this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").size(); j++) {
				if (this.getIncidence().get(i).getNode().getArrayNodeValues("ENRICHMENT_TYPE").get(j) instanceof GlobalLocalEnrichment) {
					nodesEnriched.add(this.getIncidence().get(i));
				}
			}
		}
		return nodesEnriched;
	}

	/**
	 * Verifies if the element is in step 3 from Global Local Analysis.
	 * 
	 * @return true = element in step 3, false = element in step 1 or 2.
	 */
	public boolean isStep3() {
		boolean answer = false;
		// if ((this.elementValuesContainsKey("GLOBAL_ELEMENT")) &&
		// (((ArrayList<Element>) ((GFemElement)
		// this.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")).size()
		// > 1)) {
		// answer = true;
		// }
		// if ((this.elementValuesContainsKey("GLOBAL_ELEMENT"))) {
		// if ((((ArrayList<Element>) ((GFemElement)
		// this.getElementValues("GLOBAL_ELEMENT")).getElementValues("LOCAL_ELEMENTS")).size()
		// > 1)) {
		// answer = true;
		// }
		// }
		if ((this.elementValuesContainsKey("GLOBAL_ELEMENT"))) {
			if (((GFemElement) this.getElementValues("GLOBAL_ELEMENT")).elementValuesContainsKey("STEP_GL")) {
				int step = ((Integer) ((GFemElement) this.getElementValues("GLOBAL_ELEMENT")).getElementValues("STEP_GL"));
				if (step == 3) {
					answer = true;
				}
			}
		}
		return answer;
	}

	@Override
	public void setListOfSegments(List<Segment> listOfSegments) {
		// TODO Auto-generated method stub
		
	}

	// /**
	// * MODIFICADO PARA GLOBAL LOCAL
	// **/
	// public IMatrix getShapeFunction(double[] g) {
	//
	// ArrayList<Double> newShapeFunctionX = new ArrayList<Double>();
	// ArrayList<Double> newShapeFunctionY = new ArrayList<Double>();
	// ArrayList<Double> newShapeFunctionZ = new ArrayList<Double>();
	// ArrayList<EnrichmentType> enrichmentArray = new
	// ArrayList<EnrichmentType>();
	//
	// int problemDimension;
	//
	// //verifica se o j��� est��� na fase 3 - se tiver o elemento e agora ��� o
	// elemento global - para verificar se j��� est��� na fase 3 verifica se o
	// elemento pai j��� tem setado mais de um elemento filho
	// if (this.isStep3()) {
	// GFemElement elementFather = ((GFemElement)
	// this.getElementValues("GLOBAL_ELEMENT"));
	// Element e = elementFather;
	// IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
	// IVector originalShapeFunction =
	// ((EnrichedShape)e.getShape()).getOriginalShape().getShapeFunction(g, cN);
	// IVector nCgC = e.getCartesianPointCoords(g);
	//
	// nCgC = this.getCartesianPointCoords(g);
	//
	// problemDimension = cN.getNumCol();
	//
	// ArrayList<ElementNode> incidence = e.getIncidence();
	//
	// //loop all nodes and store each multiplier and multiply by PU
	// int numberOfNodes = incidence.size();
	// for (int contNode = 0; contNode < numberOfNodes; contNode++) { //loop in
	// number of nodes --> contNode=currentNode
	//
	// // 1 - Armazena a parti������o da unidade do n��� que est��� sendo analizado
	// if (problemDimension == 1) {
	// newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
	// }
	// if (problemDimension == 2) {
	// newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
	// newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
	// }
	// if (problemDimension == 3) {
	// newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
	// newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
	// newShapeFunctionZ.add(originalShapeFunction.getElement(contNode));
	// }
	// //
	//
	// // 2 - Pega todos os tipos de enriquecimento que est���o associados ao n���
	// em quest���o
	// enrichmentArray =
	// incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");
	// //storing the enrichment matrix
	// int numberOfEnrichmentTypes = enrichmentArray.size();
	// //
	//
	// // 3 - Cria o total multipliers que vai aglutinar todos os
	// multiplicadores parciais (relacionado aos tipos de enriquecimento)
	// ArrayList<ArrayList<Double>> nodalTotalMultipliers = new
	// ArrayList<ArrayList<Double>>();
	// //
	//
	// // 4 - Percorre cada n��� e soma os multiplicadores parciais aos totais
	// for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes;
	// contEnrich++) { //loop in types of enrichment
	//
	// // 4.1 - Pega os multiplicadores parciais associados ao n���
	// ArrayList<ArrayList<Double>> nodalParcialMultipliers =
	// enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
	// incidence.get(contNode));
	// //
	//
	// // 4.2 - Aglutina os multiplicadores parciais aos totais
	// if (enrichmentArray.get(contEnrich) instanceof GlobalLocalEnrichment) {
	// //multipliers.add(indexMult,
	// enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, null,
	// elementSon)); //para o caso do enriquecimento do tipo global local - s���
	// essas informa������es ��� que precisam ser do elemento filho
	// } else {
	// if(problemDimension == 1){
	// nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
	// }
	// if(problemDimension == 2){
	// nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
	// nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
	// }
	// if(problemDimension == 3){
	// nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
	// nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
	// nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
	// }
	// }
	// //
	// }
	// //
	//
	// // 5 - Multiplica a parti������o da unidade pelos multiplicadores
	// if(problemDimension == 1){
	// for (int countMultiplier = 0; countMultiplier <
	// nodalTotalMultipliers.get(0).size(); countMultiplier++) {
	// double newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(0).get(countMultiplier);
	// newShapeFunctionX.add(newValue);
	// }
	// }
	// if(problemDimension == 2){
	// for (int countMultiplier = 0; countMultiplier <
	// nodalTotalMultipliers.get(0).size(); countMultiplier++) {
	// double newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(0).get(countMultiplier);
	// newShapeFunctionX.add(newValue);
	// newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(1).get(countMultiplier);
	// newShapeFunctionY.add(newValue);
	// }
	// }
	// if(problemDimension == 3){
	// for (int countMultiplier = 0; countMultiplier <
	// nodalTotalMultipliers.get(0).size(); countMultiplier++) {
	// double newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(0).get(countMultiplier);
	// newShapeFunctionX.add(newValue);
	// newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(1).get(countMultiplier);
	// newShapeFunctionY.add(newValue);
	// newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(2).get(countMultiplier);
	// newShapeFunctionZ.add(newValue);
	// }
	// }
	// //
	// }
	// } else{
	// IMatrix cN = this.getLocalCartesianNodalCoordsMatrix();
	// IVector originalShapeFunction =
	// ((EnrichedShape)this.getShape()).getOriginalShape().getShapeFunction(g,
	// cN);
	// IVector nCgC = this.getCartesianPointCoords(g);
	//
	// nCgC = this.getCartesianPointCoords(g);
	//
	// ArrayList<ElementNode> incidence = this.getIncidence();
	//
	// problemDimension = cN.getNumCol();
	//
	// //loop all nodes and store each multiplier and multiply by PU
	// int numberOfNodes = incidence.size();
	// for (int contNode = 0; contNode < numberOfNodes; contNode++) { //loop in
	// number of nodes --> contNode=currentNode
	//
	// // 1 - Armazena a parti������o da unidade do n��� que est��� sendo analizado
	// if (problemDimension == 1) {
	// newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
	// }
	// if (problemDimension == 2) {
	// newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
	// newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
	// }
	// if (problemDimension == 3) {
	// newShapeFunctionX.add(originalShapeFunction.getElement(contNode));
	// newShapeFunctionY.add(originalShapeFunction.getElement(contNode));
	// newShapeFunctionZ.add(originalShapeFunction.getElement(contNode));
	// }
	// //
	//
	// // 2 - Pega todos os tipos de enriquecimento que est���o associados ao n���
	// em quest���o
	// enrichmentArray =
	// incidence.get(contNode).getNode().getArrayNodeValues("ENRICHMENT_TYPE");
	// //storing the enrichment matrix
	// int numberOfEnrichmentTypes = enrichmentArray.size();
	// //
	//
	// // 3 - Cria o total multipliers que vai aglutinar todos os
	// multiplicadores parciais (relacionado aos tipos de enriquecimento)
	// ArrayList<ArrayList<Double>> nodalTotalMultipliers = new
	// ArrayList<ArrayList<Double>>();
	// //
	//
	// // 4 - Percorre cada n��� e soma os multiplicadores parciais aos totais
	// for (int contEnrich = 0; contEnrich < numberOfEnrichmentTypes;
	// contEnrich++) { //loop in types of enrichment
	//
	// // 4.1 - Pega os multiplicadores parciais associados ao n���
	// ArrayList<ArrayList<Double>> nodalParcialMultipliers =
	// enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC,
	// incidence.get(contNode));
	// //
	//
	// // 4.2 - Aglutina os multiplicadores parciais aos totais
	// if (enrichmentArray.get(contEnrich) instanceof GlobalLocalEnrichment) {
	// //multipliers.add(indexMult,
	// enrichmentArray.get(contEnrich).getEnrichmentMultipliers(nCgC, null,
	// elementSon)); //para o caso do enriquecimento do tipo global local - s���
	// essas informa������es ��� que precisam ser do elemento filho
	// } else {
	// if(problemDimension == 1){
	// nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
	// }
	// if(problemDimension == 2){
	// nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
	// nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
	// }
	// if(problemDimension == 3){
	// nodalTotalMultipliers.add(0, nodalParcialMultipliers.get(0));
	// nodalTotalMultipliers.add(1, nodalParcialMultipliers.get(1));
	// nodalTotalMultipliers.add(2, nodalParcialMultipliers.get(2));
	// }
	// }
	// //
	// }
	// //
	//
	// // 5 - Multiplica a parti������o da unidade pelos multiplicadores
	// if(problemDimension == 1){
	// for (int countMultiplier = 0; countMultiplier <
	// nodalTotalMultipliers.get(0).size(); countMultiplier++) {
	// double newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(0).get(countMultiplier);
	// newShapeFunctionX.add(newValue);
	// }
	// }
	// if(problemDimension == 2){
	// for (int countMultiplier = 0; countMultiplier <
	// nodalTotalMultipliers.get(0).size(); countMultiplier++) {
	// double newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(0).get(countMultiplier);
	// newShapeFunctionX.add(newValue);
	// newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(1).get(countMultiplier);
	// newShapeFunctionY.add(newValue);
	// }
	// }
	// if(problemDimension == 3){
	// for (int countMultiplier = 0; countMultiplier <
	// nodalTotalMultipliers.get(0).size(); countMultiplier++) {
	// double newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(0).get(countMultiplier);
	// newShapeFunctionX.add(newValue);
	// newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(1).get(countMultiplier);
	// newShapeFunctionY.add(newValue);
	// newValue = originalShapeFunction.getElement(contNode) *
	// nodalTotalMultipliers.get(2).get(countMultiplier);
	// newShapeFunctionZ.add(newValue);
	// }
	// }
	// //
	// }
	// }
	//
	// //Mudando de ArrayList para Matrix
	// IMatrix n = new IMatrix(problemDimension, newShapeFunctionX.size());
	//
	// if(problemDimension == 1){
	// for(int i=0; i<newShapeFunctionX.size(); i++){
	// n.setElement(0, i, newShapeFunctionX.get(i));
	// }
	// }
	// if(problemDimension == 2){
	// for(int i=0; i<newShapeFunctionX.size(); i++){
	// n.setElement(0, i, newShapeFunctionX.get(i));
	// n.setElement(1, i, newShapeFunctionY.get(i));
	// }
	// }
	// if(problemDimension == 3){
	// for(int i=0; i<newShapeFunctionX.size(); i++){
	// n.setElement(0, i, newShapeFunctionX.get(i));
	// n.setElement(1, i, newShapeFunctionY.get(i));
	// n.setElement(2, i, newShapeFunctionZ.get(i));
	// }
	// }
	//
	// return n;
	// }

}
