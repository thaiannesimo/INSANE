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

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.ContactLinePlane;
import br.ufmg.dees.insane.analysisModel.ContactLineSolid;
import br.ufmg.dees.insane.analysisModel.EmbeddedBond;
import br.ufmg.dees.insane.analysisModel.Line;
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialMedia.constitutiveModel.ConstitutiveModel;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukart;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartSimo;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationLeukartVree;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicropolar;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationMicrostretch;
import br.ufmg.dees.insane.materialMedia.degeneration.MicroplaneDegenerationOzbolt;
import br.ufmg.dees.insane.materialMedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.materialMedia.degeneration.Representation;
import br.ufmg.dees.insane.materialMedia.degeneration.Thickness;
import br.ufmg.dees.insane.materialMedia.degeneration.UnifiedMicroplaneDegeneration;
import br.ufmg.dees.insane.materialMedia.materialPoint.MaterialPoint;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation1D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;
import br.ufmg.dees.insane.util.pointValues.IntPointValues;
import br.ufmg.dees.insane.util.pointValues.StringPointValues;
import br.ufmg.dees.insane.util.xfem.Segment;

/**
 * A class representing a Composite elemente with one layer.
 * @author Saulo Silvestre, Roque Pitangueira
 * @since January 2013
 */

public class CompositeElement extends Element {

	private static final long serialVersionUID = 1L;

	/** The Embedded Degeneration list of this Element. */
	private final ArrayList<Degeneration> embeddedLayerDegenerations = new ArrayList<Degeneration>();

	/** The Bond Degeneration list of this Element. */
	private final ArrayList<Degeneration> bondDegenerations = new ArrayList<Degeneration>();
	
	/** The Embedded ConstitutiveModel of this Element. */
	private ConstitutiveModel embeddedLayerConstitutiveModel;

	/** The Bond ConstitutiveModel of this Element. */
	private ConstitutiveModel bondConstitutiveModel;

	/** The BondAnalysisModel of this Element. */
	private AnalysisModel bondAnalysisModel;

	/** The EmbeddedAnalysisModel of this Element. */
	private AnalysisModel embeddedLayerAnalysisModel;

	/** The Shape of the Embedded Element. */
	private Shape embeddedLayerShape;

	/** The Integration Order of this Element. */
	private int[] parentIntegrationOrder;

	/** The Integration Order of this Element. */
	private int[] embeddedLayerIntegrationOrder;

	/**
	 * Constructs a CompositeElement.
	 */
	public CompositeElement() {

		embeddedLayerIntegrationOrder = new int[3];
		parentIntegrationOrder = new int[3];
	}
	
	/**
	* Return the number of degress of freedom of this Layer.
	* @return The number of degrees of freedom.
	*/
	public int getlayerNumberOfDegreesOfFreedom() {

		return (this.getEmbeddedlayerAnalysisModel()).getNumberOfDOF(this.getEmbeddedLayerIncidence().size());
	}

	/**
	 * Return the number of degress of freedom of this parent.
	 * @return The number of degrees of freedom.
	 */
	public int getParentNumberOfDegreesOfFreedom() {

		return (this.getAnalysisModel()).getNumberOfDOF(this.getParentIncidence().size());
	}

	/**
	 * Return the number of degress of freedom of bond.
	 * @return The number of degrees of freedom.
	 */
	public int getBondNumberOfDegreesOfFreedom() {

		return this.getEmbeddedLayerIncidence().size();
	}

	/**
	 * Returns the Shape of embedded layer.
	 * @return The Shape of the Embedded Element.
	 */
	public Shape getEmbeddedLayerShape() {
		return embeddedLayerShape;
	}
	
	/**
	 * Returns the BondAnalysisModel of this Element.
	 * @return The BondAnalysisModel of this Element.
	 */
	public AnalysisModel getBondAnalysisModel() {
		return (this.bondAnalysisModel);
	}
	
	/**
	 * Returns the embedded layer analysis model.
	 * @return The BondAnalysisModel of this Element.
	 */
	public AnalysisModel getEmbeddedlayerAnalysisModel() {
		return (this.embeddedLayerAnalysisModel);
	}

	/**
	 * Returns the bond constitutiveModel .
	 * @return Returns the bondConstitutiveModel.
	 */
	public ConstitutiveModel getBondConstitutiveModel() {
		return bondConstitutiveModel;
	}
	
	/**
	 * Returns the embedded layer constitutiveModel.
	 * @return Returns the embeddedConstitutiveModel.
	 */
	public ConstitutiveModel getEmbeddedlayerConstitutiveModel() {
		return embeddedLayerConstitutiveModel;
	}

	/**
	 * Returns the embedded layer degeneration.
	 * @return the embeddedDegenerations
	 */
	public ArrayList<Degeneration> getEmbeddedLayerDegenerations() {
		return embeddedLayerDegenerations;
	}

	/**
	 * Returns the bond Degeneration.
	 * @return the bondDegenerations
	 */
	public ArrayList<Degeneration> getBondDegenerations() {
		return bondDegenerations;
	}

	/**
	 * Gets the integration order of parent element.
	 * @return Returns the integration order of this element.
	 */
	public int[] getParentIntegrationOrder() {
		return this.parentIntegrationOrder;
	}

	/**
	 * Gets the integration order of embedded layer.
	 * @return Returns the integration order of this element.
	 */
	public int[] getEmbeddedLayerIntegrationOrder() {
		return this.embeddedLayerIntegrationOrder;
	}
	
	/**
	 * Returns the embedded layer incidence of this Element.
	 * @return The incidence of this layer Element.
	 */
	public ArrayList<ElementNode> getEmbeddedLayerIncidence() {

		ArrayList<ElementNode> layerIncidence = new ArrayList<ElementNode>();
		int numOfParentNodes = this.getShape().getNumberOfNodes();
		int numOfTotalNodes = this.getIncidence().size();

		for (int i = numOfParentNodes; i < numOfTotalNodes; i++) {
			layerIncidence.add(this.getIncidence().get(i));
		}

		return (layerIncidence);
	}

	/**
	 * Returns the parent incidence of parent Element.
	 * @return The incidence of this parent Element.
	 */
	public ArrayList<ElementNode> getParentIncidence() {

		ArrayList<ElementNode> parentIncidence = new ArrayList<ElementNode>();
		int numOfParentNodes = this.getShape().getNumberOfNodes();

		for (int i = 0; i < numOfParentNodes; i++) {
			parentIncidence.add(this.getIncidence().get(i));
		}

		return (parentIncidence);
	}

	/**
	 * Returns the cartesian nodal coordinates matrix of the embedded layer.
	 * @return The cartesian nodal coordinates matrix.
	 */
	public IMatrix getCartesianNodalCoordsEmbeddedLayerMatrix() {

		IMatrix cN = new IMatrix(this.getEmbeddedLayerIncidence().size(), this.getEmbeddedlayerAnalysisModel().getDominion());
		ListIterator<ElementNode> nds = this.getEmbeddedLayerIncidence().listIterator();
		int position = 0;
		while (nds.hasNext()) {
			Node node = nds.next();
			for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
				cN.setElement((position), i, node.getCoords()[i]);
			}
			position++;
		}
		return (cN);
	}

	/**
	 * Method responsible for returning a vector with the nodal coordinates of the reinforced layer.
	 * @return layerCoor.
	 */
	public IVector getEmbeddedLayerCoor() {

		ArrayList<ElementNode> layerIncidence = this.getEmbeddedLayerIncidence();
		IVector layerCoor = new IVector(this.getEmbeddedLayerShape().getNumberOfNodes() * 2);
		int k = 0;

		for (int i = 0; i < layerIncidence.size(); i++) {
			double x = layerIncidence.get(i).getCoords()[0];
			double y = layerIncidence.get(i).getCoords()[1];
			layerCoor.setElement(k, x);
			layerCoor.setElement(k + 3, y);
			k++;
		}

		return layerCoor;
	}

	/**
	 * Method responsible for returning a vector with the directors cosines of any point of the embedded layer.
	 * @param g g
	 * @return cosines
	 */
	public IVector getDirectorsCosinesLayer(double[] g) {

		IVector cosines = new IVector(2);
		IVector layerCoor = this.getEmbeddedLayerCoor();
		IMatrix aux = this.getEmbeddedLayerShape().getDerivedShapeFunction(g, null);
		IMatrix derivedShape = new IMatrix(2, layerCoor.getSize());
		derivedShape.add(aux, 0, 0);
		derivedShape.add(aux, 1, this.getEmbeddedLayerShape().getNumberOfNodes());
		cosines = derivedShape.mul(layerCoor);
		double a = Math.pow(cosines.getElement(0), 2);
		double b = Math.pow(cosines.getElement(1), 2);
		double j = 1 / (Math.sqrt(a + b));
		cosines.scale(j);

		return cosines;

	}

	/**
	 * Returns the embedded layer transformation.
	 * @param g g
	 * @return The incidence of this layer Element.
	 */
	public double getEmbeddedLayerTransformation(double[] g) {

		IVector derivadas = new IVector(2);
		IVector layerCoor = this.getEmbeddedLayerCoor();
		IMatrix aux = this.getEmbeddedLayerShape().getDerivedShapeFunction(g, null);
		IMatrix derivedShape = new IMatrix(2, layerCoor.getSize());
		derivedShape.add(aux, 0, 0);
		derivedShape.add(aux, 1, this.getEmbeddedLayerShape().getNumberOfNodes());
		derivadas = derivedShape.mul(layerCoor);
		double a = Math.pow(derivadas.getElement(0), 2);
		double b = Math.pow(derivadas.getElement(1), 2);
		double j = 1 / (Math.sqrt(a + b));
		return j;

	}

	/** {@inheritDoc} */
	@Override
	public double getElmCoefficient() {
		return 1.0;
	}
	
	/**
	 * Returns the parent cartesian nodal coordinates matrix of this Element.
	 * @return The cartesian nodal coordinates matrix.
	 */
	public IMatrix getParentCartesianNodalCoordsMatrix() {

		IMatrix cN = new IMatrix(this.getParentIncidence().size(), this.getAnalysisModel().getDominion());
		ListIterator<ElementNode> nds = this.getParentIncidence().listIterator();
		int position = 0;
		while (nds.hasNext()) {
			Node node = nds.next();
			for (int i = 0; i < this.getAnalysisModel().getDominion(); i++) {
				cN.setElement((position), i, node.getCoords()[i]);
			}
			position++;
		}
		return (cN);
	}

	/**
	 * Return the IVector containing the cartesian coordinates of a point.
	 * @param point The natural coordinates of the point.
	 * @return The IVector containing the cartesian coordinates of a point.
	 */
	public IVector getParentCartesianPointCoords(double[] point) {

		IMatrix n = new IMatrix(1, this.getShape().getNumberOfNodes());
		n.setRow(0, this.getShape().getShapeFunction(point, null));
		IMatrix cn = this.getParentCartesianNodalCoordsMatrix();
		n.mul(cn);

		return n.getRowInVectorForm(0);
	}

	/**
	 * Return the IVector containing the cartesian coordinates of a point in the 
	 * embedded layer.
	 * @param point The natural coordinates of the point.
	 * @return The IVector containing the cartesian coordinates of a point.
	 */
	public IVector getEmbeddedLayerCartesianPointCoords(double[] point) {

		IMatrix n = new IMatrix(1, this.getEmbeddedLayerShape().getNumberOfNodes());
		n.setRow(0, this.getEmbeddedLayerShape().getShapeFunction(point, null));
		IMatrix cn = this.getCartesianNodalCoordsEmbeddedLayerMatrix();
		n.mul(cn);

		return n.getRowInVectorForm(0);
	}

	/**
	 * returns the natural coods in parent system.
	 * @param aPoint aPoint
	 * @return aPoint
	 * 
	 */
	public IPoint3d getNaturalCoordsInParent(IPoint3d aPoint) {

		Shape shape = this.getShape();

		IMatrix cn = this.getParentCartesianNodalCoordsMatrix(); // Nodes Coordinates
		IMatrix dl = shape.getDerivedShapeFunction(new double[3], cn); // Local

		// derivatives
		int numberOfComponents = dl.getNumRow();
		IVector stepXYZ = aPoint.toVector(); // Cartesian coordinates
		stepXYZ.setSize(numberOfComponents);
		IVector stepRST = new IVector(numberOfComponents); // Natural

		// coordinates
		IVector rstInc = new IVector(numberOfComponents); // Natural
		// coordinates
		// increment

		double tol = 1.0e-8; // Tolerance for convergence
		int numberOfIterations = 100;
		for (int j = 0; j < numberOfIterations; j++) {
			IMatrix tangent = shape.getDerivedShapeFunction(stepRST.toDoubleArray(), cn);
			tangent.mul(cn);
			double detOfTangent = tangent.determinantLU();
			if (Math.abs(detOfTangent) < 1.0e-8) {
				System.out.println("*** Warning @ getNaturalCoords(@Element # " + this.getLabel() + "): determinant of this matrix (" + tangent.getNumRow() + "x" + tangent.getNumCol() + ") = " + detOfTangent + " < 10^-8 at (" + aPoint.getX() + "," + aPoint.getY() + ")");
			}
			IMatrix inverseOfTangent = tangent.pseudoInverse();

			if (Math.abs(detOfTangent) <= tol) {
				rstInc.zero();
			} else {
				IVector iterationXYZ = this.getParentCartesianPointCoords(stepRST.toDoubleArray());
				iterationXYZ.setSize(numberOfComponents);
				IVector xyzInc = new IVector(numberOfComponents);
				xyzInc.sub(stepXYZ, iterationXYZ);
				inverseOfTangent.transpose();
				rstInc = inverseOfTangent.mul(xyzInc);
				stepRST.add(rstInc);
				if (convergence(rstInc, stepRST, tol) && convergence(xyzInc, stepXYZ, tol)) {
					break;
				}
			}
		}
		stepRST.setSize(3);
		return (new IPoint3d(stepRST.getElement(0), stepRST.getElement(1), stepRST.getElement(2)));
	}

	/**
	 * {@inheritDoc}
	 */
	public void setDOFLabels() {

		ArrayList<ElementNode> parentIncidence = this.getParentIncidence();

		ArrayList<StringPointValues> parentNodalDOFlabels = this.getAnalysisModel().getDOFLabels(parentIncidence.size());
		ListIterator<ElementNode> parentNodes = parentIncidence.listIterator();
		int i = 0;
		StringPointValues oldDOFs = new StringPointValues();
		StringPointValues newDOFs = new StringPointValues();

		while (parentNodes.hasNext()) {
			ElementNode node = parentNodes.next();
			newDOFs = parentNodalDOFlabels.get(i);
			node.setDofLables(newDOFs);
			if (node.getNodeValues(Node.DOF_LABELS) == null) {
				this.getNode(i).init(newDOFs);
			} else {
				oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
				if (newDOFs.getSize() > oldDOFs.getSize()) {
					this.getNode(i).init(newDOFs);
				}
			}
			i++;
		}

		ArrayList<ElementNode> embeddeIncidence = this.getEmbeddedLayerIncidence();
		StringPointValues bondSpv = this.getBondAnalysisModel().getDOFLabels();
		StringPointValues embeddedLayerSpv = this.getEmbeddedlayerAnalysisModel().getDOFLabels();
		
		for (int j = 0; j < embeddedLayerSpv.getSize(); j++) {
			bondSpv.addPointValue(embeddedLayerSpv.getStringPointValue(j));
		}
		
		i = embeddeIncidence.size();
		ArrayList<StringPointValues> embeddedNodalDOFlabels = new ArrayList<StringPointValues>();
		for (int k = 0; k < i; k++) {
			embeddedNodalDOFlabels.add(k, bondSpv);
		}



		ListIterator<ElementNode> embeddedNodes = embeddeIncidence.listIterator();
		i = 0;

		while (embeddedNodes.hasNext()) {
			ElementNode node = embeddedNodes.next();
			newDOFs = embeddedNodalDOFlabels.get(i);
			node.setDofLables(newDOFs);
			if (node.getNodeValues(Node.DOF_LABELS) == null) {
				this.getNode(i).init(newDOFs);
			} else {
				oldDOFs = (StringPointValues) node.getNodeValues(Node.DOF_LABELS);
				if (newDOFs.getSize() > oldDOFs.getSize()) {
					this.getNode(i).init(newDOFs);
				}
			}
			i++;
		}
	}
	
	/**
	 * Sets the dof indexes in the element according with global analysis model.
	 * <p>
	 * Method must be called after the method init() of the element.
	 * 
	 */

	public void setElementGlobalIndexes() {
		
		ElementNode node;
		ListIterator<ElementNode> nodes = this.getParentIncidence().listIterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			StringPointValues dofLabels = node.getDofLables();
			int nDOF = dofLabels.getSize();
			IntPointValues indexes = new IntPointValues();
			for (int j = 0; j < nDOF; j++) {
				int index = this.getGlobalAnalysisModel().getDOFindex(dofLabels.getStringPointValue(j));
				indexes.addPointValue(index);
			}
			node.setGlobalDOFIndexes(indexes);
		}
		
		nodes = this.getEmbeddedLayerIncidence().listIterator();
		while (nodes.hasNext()) {
			node = nodes.next();
			StringPointValues dofLabels = node.getDofLables();
			int nDOF = dofLabels.getSize();
			IntPointValues indexes = new IntPointValues();
			for (int j = 0; j < nDOF - 1; j++) {
				int index = this.getEmbeddedlayerAnalysisModel().getDOFindex(dofLabels.getStringPointValue(j));
				indexes.addPointValue(index);
			}
			indexes.addPointValue(this.getBondAnalysisModel().getDOFindex(dofLabels.getStringPointValue(nDOF)));

			node.setGlobalDOFIndexes(indexes);
			
		}
	}
	
	/**
	 * Sets the Shape of the Embedded layer.
	 * @param a The Shape of the Embedded Element.
	 */
	public void setEmbeddedLayerShape(Shape a) {
		embeddedLayerShape = a;
	}

	/**
	 * Sets the  bond constitutiveModel.
	 * @param bondConstitutiveModel The constitutiveModel to set.
	 */
	public void setBondConstitutiveModel(ConstitutiveModel bondConstitutiveModel) {
		this.bondConstitutiveModel = bondConstitutiveModel;
	}

	/**
	 * Sets the constitutiveModel of this Element.
	 * @param embeddedConstitutiveModel The embeddedConstitutiveModel to set.
	 */
	public void setEmbeddedLayerConstitutiveModel(ConstitutiveModel embeddedConstitutiveModel) {
		this.embeddedLayerConstitutiveModel = embeddedConstitutiveModel;
	}
	
	/**
	 * Sets the integration order of embedded layer.
	 * @param io The IntegrationOrder to set.
	 */
	public void setEmbeddedLayerIntegrationOrder(int[] io) {
		this.embeddedLayerIntegrationOrder = io;
	}

	/**
	 * Sets the integration order of parent element.
	 * @param io The IntegrationOrder to set.
	 */
	public void setIntegrationOrder(int[] io) {
		this.parentIntegrationOrder = io;
	}
	
	 /** {@inheritDoc} */
	@Override
	public void setListOfSegments(List<Segment> listOfSegments) {
		
	}
	
	/**
	 * Sets the bond analysis.
	 * @param bondAnalModel bondAnalModel
	 */
	public void setBondAnalysisModel(EmbeddedBond bondAnalModel) {
		bondAnalysisModel = bondAnalModel;
	}

	/**
	 * Sets the bond analysis.
	 * @param f f;
	 */
	public void setEmbeddedlayerAnalysisModel(AnalysisModel f) {
		embeddedLayerAnalysisModel = f;
			
	}

     /** {@inheritDoc} */
	@Override
	public void init() {

		this.initParentIntegrationOrder();
		this.initEmbeddedLayerIntegrationOrder();
		
		int dgNumber = this.parentIntegrationOrder[0];
		if (this.parentIntegrationOrder[1] != 0) {
			dgNumber = dgNumber * this.parentIntegrationOrder[1];
		}
		if (this.parentIntegrationOrder[2] != 0) {
			dgNumber = dgNumber * this.parentIntegrationOrder[2];
		}
		for (int i = 1; i < dgNumber; i++) {
			this.addDegeneration(this.getDegenerations().get(0));
		}

		int embeddedDgNumber = this.embeddedLayerIntegrationOrder[0];
		if (this.embeddedLayerIntegrationOrder[1] != 0) {
			embeddedDgNumber = embeddedDgNumber * this.embeddedLayerIntegrationOrder[1];
		}
		if (this.embeddedLayerIntegrationOrder[2] != 0) {
			embeddedDgNumber = embeddedDgNumber * this.embeddedLayerIntegrationOrder[2];
		}
		for (int i = 1; i < embeddedDgNumber; i++) {
			this.addEmbeddedLayerDegeneration(this.getEmbeddedLayerDegenerations().get(0));
			this.addBondDegeneration(this.getBondDegenerations().get(0));
		}

		this.initDegenerations();
		ListIterator<Degeneration> dgs = this.getDegenerations().listIterator();
		
		while (dgs.hasNext()) {
			Degeneration dgn = dgs.next();
			dgn.init();
		}

		dgs = this.getBondDegenerations().listIterator();

		while (dgs.hasNext()) {
			Degeneration dgn = dgs.next();
			dgn.init();
		}

		dgs = this.embeddedLayerDegenerations.listIterator();

		while (dgs.hasNext()) {
			Degeneration dgn = dgs.next();
			dgn.init();
		}

		this.setDOFLabels();
		super.setElementGlobalIndexes();
		super.setProblemDriver();
	}

	 /** 
	  * {@inheritDoc} 
	 */
	public void initDegenerations() {

		int k = 1;
		IntegrationPoint ip = new GaussPoint();
		for (int i = 0; i < (this.getParentIntegrationOrder()[0]); i++) {
			for (int j = 0; j < (this.getParentIntegrationOrder()[1]); j++) {
				Representation representation = new Representation();
				INaturalCoords nc = new INaturalCoords();
				nc.setCsi1(ip.getCoord(this.getParentIntegrationOrder()[0] - 1, i));
				nc.setCsi2(ip.getCoord(this.getParentIntegrationOrder()[0] - 1, j));
				representation.setNaturalcoords(nc);
				representation.setWeight(ip.getWeight(this.getParentIntegrationOrder()[0] - 1, i) * ip.getWeight(this.getParentIntegrationOrder()[0] - 1, j));
				representation.setAnalysisModel(this.getAnalysisModel());
				representation.setCm(this.getConstitutiveModel());
				(this.getDegenerations().get(k - 1)).setRepresentation(representation);
				(this.getDegenerations().get(k - 1)).setLabel("IP-" + k);
				k++;
			}
		}

		k = 1;
		for (int i = 0; i < (this.getEmbeddedLayerIntegrationOrder()[0]); i++) {
			Representation representation = new Representation();
			INaturalCoords nc = new INaturalCoords();
			nc.setCsi1(ip.getCoord(this.getEmbeddedLayerIntegrationOrder()[0] - 1, i));
			representation.setNaturalcoords(nc);
			representation.setWeight(ip.getWeight(this.getEmbeddedLayerIntegrationOrder()[0] - 1, i));
			representation.setAnalysisModel(this.getEmbeddedlayerAnalysisModel());
			representation.setCm(this.getEmbeddedlayerConstitutiveModel());
			(this.getEmbeddedLayerDegenerations().get(k - 1)).setRepresentation(representation);
			(this.getEmbeddedLayerDegenerations().get(k - 1)).setLabel("IP-" + k);
			k++;
		}

		k = 1;
		for (int i = 0; i < (this.getEmbeddedLayerIntegrationOrder()[0]); i++) {
			Representation representation = new Representation();
			INaturalCoords nc = new INaturalCoords();
			nc.setCsi1(ip.getCoord(this.getEmbeddedLayerIntegrationOrder()[0] - 1, i));
			representation.setNaturalcoords(nc);
			representation.setWeight(ip.getWeight(this.getEmbeddedLayerIntegrationOrder()[0] - 1, i));
			representation.setAnalysisModel(this.getBondAnalysisModel());
			representation.setCm(this.getBondConstitutiveModel());
			(this.getBondDegenerations().get(k - 1)).setRepresentation(representation);
			(this.getBondDegenerations().get(k - 1)).setLabel("IP-" + k);
			k++;
		}
	}

	
	/**
	 * Inits the integration order of parent element with the default integration order informed by the shape. 
	 * If another integration order was previously informed, as to reduce it, this method does nothing.
	 */
	private void initParentIntegrationOrder() {

		if (parentIntegrationOrder == null) {
			parentIntegrationOrder = this.getShape().getDerivedIntegrationOrder();
		}
		if (parentIntegrationOrder[0] == 0) {
			int[] defaultIO = this.getShape().getDerivedIntegrationOrder();
			for (int i = 0; i < defaultIO.length; i++) {
				parentIntegrationOrder[i] = defaultIO[i];
			}
		}
	}
	

	/**
	 * Inits the integration order of Embedded layer with the default integration order informed by the shape. 
	 * If another integration order was previously informed, as to reduce it, this method does nothing.
	 */
	private void initEmbeddedLayerIntegrationOrder() {
		if (embeddedLayerIntegrationOrder == null) {
			embeddedLayerIntegrationOrder = this.getEmbeddedLayerShape().getDerivedIntegrationOrder();
		}
		if (embeddedLayerIntegrationOrder[0] == 0) {
			int[] defaultIO = this.getEmbeddedLayerShape().getDerivedIntegrationOrder();
			for (int i = 0; i < defaultIO.length; i++) {
				embeddedLayerIntegrationOrder[i] = defaultIO[i];
			}
		}
	}

	

	/**
	 * Add a degeneration to the Parent Element(cloned from model).
	 * @param dg The Degeneration to clone.
	 */
	public void addDegeneration(Degeneration dg) {
		if (dg instanceof PrescribedDegeneration) {
			try {
				this.getDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		} else if (dg instanceof UnifiedMicroplaneDegeneration) {
			UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
			try {
				dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationOzbolt) {
			MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
			try {
				dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
			MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
			try {
				dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicrostretch) {
			MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
			try {
				dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicropolar) {
			MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
			try {
				dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getDegenerations().add(dgn);
		} else {
			Degeneration dgn = new Thickness();
			dgn.setOriginalLabel(dg.getOriginalLabel());

			for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
				try {
					(dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
			this.getDegenerations().add(dgn);
		}
	}

	
	/**
	 * Add a degeneration to the Embedded Element(cloned from model).
	 * @param dg The Degeneration to clone.
	 */
	public void addEmbeddedLayerDegeneration(Degeneration dg) {

		if (dg instanceof PrescribedDegeneration) {
			try {
				this.getEmbeddedLayerDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		} else if (dg instanceof UnifiedMicroplaneDegeneration) {
			UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
			try {
				dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedLayerDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationOzbolt) {
			MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
			try {
				dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedLayerDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
			MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
			try {
				dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedLayerDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicrostretch) {
			MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
			try {
				dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedLayerDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicropolar) {
			MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
			try {
				dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getEmbeddedLayerDegenerations().add(dgn);
		} else {
			Degeneration dgn = new Thickness();
			dgn.setOriginalLabel(dg.getOriginalLabel());

			for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
				try {
					(dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
			this.getEmbeddedLayerDegenerations().add(dgn);
		}
	}

	
	/**
	 * Add a degeneration to the bond Interface (cloned from model).
	 * @param dg The Degeneration to clone.
	 */
	public void addBondDegeneration(Degeneration dg) {

		if (dg instanceof PrescribedDegeneration) {
			try {
				this.getBondDegenerations().add((PrescribedDegeneration) (((PrescribedDegeneration) dg).clone()));
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
		} else if (dg instanceof UnifiedMicroplaneDegeneration) {
			UnifiedMicroplaneDegeneration dgn = (UnifiedMicroplaneDegeneration) dg;
			try {
				dgn = (UnifiedMicroplaneDegeneration) ((UnifiedMicroplaneDegeneration) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationOzbolt) {
			MicroplaneDegenerationOzbolt dgn = (MicroplaneDegenerationOzbolt) dg;
			try {
				dgn = (MicroplaneDegenerationOzbolt) ((MicroplaneDegenerationOzbolt) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationLeukartVree || dg instanceof MicroplaneDegenerationLeukartSimo) {
			MicroplaneDegenerationLeukart dgn = (MicroplaneDegenerationLeukart) dg;
			try {
				dgn = (MicroplaneDegenerationLeukart) ((MicroplaneDegenerationLeukart) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicrostretch) {
			MicroplaneDegenerationMicrostretch dgn = (MicroplaneDegenerationMicrostretch) dg;
			try {
				dgn = (MicroplaneDegenerationMicrostretch) ((MicroplaneDegenerationMicrostretch) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else if (dg instanceof MicroplaneDegenerationMicropolar) {
			MicroplaneDegenerationMicropolar dgn = (MicroplaneDegenerationMicropolar) dg;
			try {
				dgn = (MicroplaneDegenerationMicropolar) ((MicroplaneDegenerationMicropolar) dg).clone();
				for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
					try {
						dgn.add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
					} catch (CloneNotSupportedException e) {
						e.printStackTrace();
					}
				}
			} catch (CloneNotSupportedException e1) {
				e1.printStackTrace();
			}
			this.getBondDegenerations().add(dgn);
		} else {
			Degeneration dgn = new Thickness();
			dgn.setOriginalLabel(dg.getOriginalLabel());

			for (int i = 0; i < dg.getMaterialPoints().size(); i++) {
				try {
					(dgn).add((MaterialPoint) (dg.getMaterialPoint(i)).clone());
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
			this.getBondDegenerations().add(dgn);

		}
	}


	
	/** {@inheritDoc} */
	public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
		LagrangeanExtrapolation1D extra = new LagrangeanExtrapolation1D(natCoords, value);
		IMatrix nodeNatCoords = this.getShape().getNaturalNodalCoords();
		IVector values = new IVector(nodeNatCoords.getNumCol());
		for (int i = 0; i < value.size(); i++) {
			IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), 0.0);
			values.setElement(i, extra.extrapolateTo(p));
		}
		return values;
	}

	/**
	 * Updates all variables of this element based on the nodal variables state.
	 */
	public void update() {

		ListIterator<Degeneration> parentMps = this.getDegenerations().listIterator();
		ListIterator<Degeneration> embeddedMps = this.getEmbeddedLayerDegenerations().listIterator();
		ListIterator<Degeneration> bondMps = this.getBondDegenerations().listIterator();
		while (parentMps.hasNext()) {
			Degeneration degeneration = parentMps.next();
			Degeneration embeddedDegeneration = embeddedMps.next();
			Degeneration bondDegeneration = bondMps.next();

			degeneration.update();
			embeddedDegeneration.update();
			bondDegeneration.update();

		}

	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Line || am instanceof TimoshenkoSpaceFrame || am instanceof ContactLinePlane || am instanceof ContactLineSolid) {

			return true;
		}
		return false;
	}

	/**
	 * @param dV dv
	 * @param v v
	 * @param tol tol
	 * @return convergence
	 */
	private boolean convergence(IVector dV, IVector v, double tol) {
		return dV.norm() / v.norm() < tol;
	}
}
