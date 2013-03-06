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

import br.ufmg.dees.insane.analysisModel.AnalysisModel;
import br.ufmg.dees.insane.analysisModel.EmbeddedBond;
import br.ufmg.dees.insane.analysisModel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysisModel.KirchhoffPlate;
import br.ufmg.dees.insane.analysisModel.Line;
import br.ufmg.dees.insane.analysisModel.Plane;
import br.ufmg.dees.insane.analysisModel.PolarPlane;
import br.ufmg.dees.insane.analysisModel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysisModel.Solid;
import br.ufmg.dees.insane.analysisModel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialMedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.model.femModel.element.CompositeElement;

/** 
 * A class defining a parametric physically non-linear embedded reinforcemente mech problem driver.
 * @author Saulo Silvestre de Castro
 * @since January 2013, last modified -,-.
 */
public class EmbeddedReinforcement extends Parametric {

	private static final long serialVersionUID = 1L;
	
	/** {@inheritDoc} */
	public String getLabel() {
		return "EmbeddedReinforcement";
	}
	
	/**
	* Method responsible for mounting the sub matrix kbb.
	* @param e Embedded element
	* @return kbb
	* @throws Exception 
	*/
	public IMatrix getIncrementalKbb(Element e) throws Exception {
		
		CompositeElement el = (CompositeElement) e;
		EmbeddedBond analysisModel = (EmbeddedBond) (el.getBondAnalysisModel());
		ListIterator<Degeneration> gnsBond = (ListIterator<Degeneration>) el.getBondDegenerations().listIterator();
		ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getEmbeddedLayerDegenerations().listIterator();
		IMatrix cN = el.getCartesianNodalCoordsEmbeddedLayerMatrix();
		Shape embeddedShape = el.getEmbeddedLayerShape();
		int bondNDF = el.getBondNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(bondNDF, bondNDF);
		IMatrix finalStiffnessMatrix = new IMatrix(bondNDF, bondNDF);

		while (gnsBond.hasNext()) {

			Degeneration bondDegeneration = gnsBond.next();
			Degeneration embeddedDegeneration = gnsEmbedded.next();
			double[] naturalCoords = bondDegeneration.getRepresentation().getNaturalcoords().toDouble();

			IVector shapeFunction = embeddedShape.getShapeFunction(naturalCoords, cN);
			IMatrix shapeFunctionColuna = new IMatrix(shapeFunction.getSize(), 1);
			IMatrix shapeFunctionLinha = new IMatrix(1, shapeFunction.getSize());
			shapeFunctionColuna.setColumn(0, shapeFunction);
			shapeFunctionLinha.setRow(0, shapeFunction);
			IMatrix d = embeddedShape.getDerivedShapeFunction(naturalCoords, cN);
			IMatrix bBLinha = analysisModel.getBondInternalVariablesOperator(d, cN);
			IMatrix bBColuna = bBLinha.transpose3();
			IMatrix eB = bondDegeneration.mountCt();
			IMatrix eS = embeddedDegeneration.mountCt();
			double j = 1 / el.getEmbeddedLayerTransformation(naturalCoords);
			double weight = bondDegeneration.getRepresentation().getWeight();
			double intFactor = 1;
			double oS = bondDegeneration.getGeometricProperties().getArea();
			
			shapeFunctionColuna.mul(eB);
			shapeFunctionColuna.mul(shapeFunctionLinha);
			stiffnessMatrix.add(shapeFunctionColuna);
			stiffnessMatrix.scale(oS);
			          
			bBColuna.mul(eS);
			bBColuna.mul(bBLinha);
			stiffnessMatrix.add(bBColuna);
			
			stiffnessMatrix.scale(j * weight * intFactor);
			finalStiffnessMatrix.add(stiffnessMatrix);
			stiffnessMatrix.setZero();
		}
		
		return finalStiffnessMatrix;
	}
	
	/**
	* Method responsible for mounting the sub matrix kbb(propriedades secantes).
	* @param e Embedded element
	* @return kbb
	* @throws Exception 
	*/
	public IMatrix getTotalKbb(Element e) throws Exception {
		
		CompositeElement el = (CompositeElement) e;
		EmbeddedBond analysisModel = (EmbeddedBond) (el.getBondAnalysisModel());
		ListIterator<Degeneration> gnsBond = (ListIterator<Degeneration>) el.getBondDegenerations().listIterator();
		ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getEmbeddedLayerDegenerations().listIterator();
		IMatrix cN = el.getCartesianNodalCoordsEmbeddedLayerMatrix();
		Shape embeddedShape = el.getEmbeddedLayerShape();
		int bondNDF = el.getBondNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(bondNDF, bondNDF);
		IMatrix finalStiffnessMatrix = new IMatrix(bondNDF, bondNDF);

		while (gnsBond.hasNext()) {

			Degeneration bondDegeneration = gnsBond.next();
			Degeneration embeddedDegeneration = gnsEmbedded.next();
			double[] naturalCoords = bondDegeneration.getRepresentation().getNaturalcoords().toDouble();

			IVector shapeFunction = embeddedShape.getShapeFunction(naturalCoords, cN);
			IMatrix shapeFunctionColuna = new IMatrix(shapeFunction.getSize(), 1);
			IMatrix shapeFunctionLinha = new IMatrix(1, shapeFunction.getSize());
			shapeFunctionColuna.setColumn(0, shapeFunction);
			shapeFunctionLinha.setRow(0, shapeFunction);
			IMatrix d = embeddedShape.getDerivedShapeFunction(naturalCoords, cN);
			IMatrix bBLinha = analysisModel.getBondInternalVariablesOperator(d, cN);
			IMatrix bBColuna = bBLinha.transpose3();
			IMatrix eB = bondDegeneration.mountCs();
			IMatrix eS = embeddedDegeneration.mountCs();
			double j = 1 / el.getEmbeddedLayerTransformation(naturalCoords);
			double weight = bondDegeneration.getRepresentation().getWeight();
			double intFactor = 1;
			double oS = bondDegeneration.getGeometricProperties().getArea();
			
			shapeFunctionColuna.mul(eB);
			shapeFunctionColuna.mul(shapeFunctionLinha);
			stiffnessMatrix.add(shapeFunctionColuna);
			stiffnessMatrix.scale(oS);
			          
			bBColuna.mul(eS);
			bBColuna.mul(bBLinha);
			stiffnessMatrix.add(bBColuna);
			
			stiffnessMatrix.scale(j * weight * intFactor);
			finalStiffnessMatrix.add(stiffnessMatrix);
			stiffnessMatrix.setZero();
		}
		
		return finalStiffnessMatrix;
	}

	/**
	 * Method responsible for mounting the sub matrix kss.
	 * @param e Embedded element
	 * @return kss
	 * @throws Exception 
	 */
	public IMatrix getIncrementalKss(Element e) throws Exception {

		CompositeElement el = (CompositeElement) e;
		int parentNDF = el.getParentNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(parentNDF, parentNDF);

		ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getEmbeddedLayerDegenerations().listIterator();
		EmbeddedBond analysisModel = (EmbeddedBond) (el.getBondAnalysisModel());
		IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();
		IPoint3d ePG = new IPoint3d();

		while (gnsEmbedded.hasNext()) {

			Degeneration embeddedDegeneration = gnsEmbedded.next();
			double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector coCar = el.getEmbeddedLayerCartesianPointCoords(embeddedNaturalCoords);
			ePG.setX(coCar.getElement(0));
			ePG.setY(coCar.getElement(1));
			IPoint3d pPG = el.getNaturalCoordsInParent(ePG);
			double[] parentNaturalCoords = pPG.getCoords();
			IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
			IVector cosDir = el.getDirectorsCosinesLayer(embeddedNaturalCoords);
			IMatrix bSLinha = analysisModel.getSteelInternalVariablesOperator(patentD, parentCn, cosDir);
			IMatrix bSColuna = bSLinha.transpose3();
			IMatrix eS = embeddedDegeneration.mountCt();
			double weight = embeddedDegeneration.getRepresentation().getWeight();
			double j = 1 / el.getEmbeddedLayerTransformation(embeddedNaturalCoords);
			bSColuna.mul(eS);
			bSColuna.mul(bSLinha);
			bSColuna.scale(weight * j);
			finalStiffnessMatrix.add(bSColuna);

		}

		return finalStiffnessMatrix;
	}

	/**
	 * Method responsible for mounting the sub matrix kss(propriedades secantes).
	 * @param e Embedded element
	 * @return kss
	 * @throws Exception 
	 */
	public IMatrix getTotalKss(Element e) throws Exception {

		CompositeElement el = (CompositeElement) e;
		int parentNDF = el.getParentNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(parentNDF, parentNDF);

		ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getEmbeddedLayerDegenerations().listIterator();
		EmbeddedBond analysisModel = (EmbeddedBond) (el.getBondAnalysisModel());
		IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();
		IPoint3d ePG = new IPoint3d();

		while (gnsEmbedded.hasNext()) {

			Degeneration embeddedDegeneration = gnsEmbedded.next();
			double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector coCar = el.getEmbeddedLayerCartesianPointCoords(embeddedNaturalCoords);
			ePG.setX(coCar.getElement(0));
			ePG.setY(coCar.getElement(1));
			IPoint3d pPG = el.getNaturalCoordsInParent(ePG);
			double[] parentNaturalCoords = pPG.getCoords();
			IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
			IVector cosDir = el.getDirectorsCosinesLayer(embeddedNaturalCoords);
			IMatrix bSLinha = analysisModel.getSteelInternalVariablesOperator(patentD, parentCn, cosDir);
			IMatrix bSColuna = bSLinha.transpose3();
			IMatrix eS = embeddedDegeneration.mountCs();
			double weight = embeddedDegeneration.getRepresentation().getWeight();
			double j = 1 / el.getEmbeddedLayerTransformation(embeddedNaturalCoords);
			bSColuna.mul(eS);
			bSColuna.mul(bSLinha);
			bSColuna.scale(weight * j);
			finalStiffnessMatrix.add(bSColuna);

		}

		return finalStiffnessMatrix;
	}

	/**
	 * Method responsible for mounting the sub matrix kbs.
	 * @param e Embedded element
	 * @return kbs
	 * @throws Exception 
	 */
	public IMatrix getIncrementalKbs(Element e) throws Exception {

		CompositeElement el = (CompositeElement) e;
		int parentNDF = el.getParentNumberOfDegreesOfFreedom();
		int emdeddedNDF = el.getBondNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(emdeddedNDF, parentNDF);

		ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getEmbeddedLayerDegenerations().listIterator();
		EmbeddedBond analysisModel = (EmbeddedBond) (el.getBondAnalysisModel());
		IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();
		IPoint3d ePG = new IPoint3d();
		IMatrix embeddedCn = el.getCartesianNodalCoordsEmbeddedLayerMatrix();

		while (gnsEmbedded.hasNext()) {

			Degeneration embeddedDegeneration = gnsEmbedded.next();
			double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector coCar = el.getEmbeddedLayerCartesianPointCoords(embeddedNaturalCoords);
			ePG.setX(coCar.getElement(0));
			ePG.setY(coCar.getElement(1));
			IPoint3d pPG = el.getNaturalCoordsInParent(ePG);
			double[] parentNaturalCoords = pPG.getCoords();
			IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
			IVector cosDir = el.getDirectorsCosinesLayer(embeddedNaturalCoords);
			IMatrix bS = analysisModel.getSteelInternalVariablesOperator(patentD, parentCn, cosDir);
			IMatrix eS = embeddedDegeneration.mountCt();
			IMatrix embeddedD = el.getEmbeddedLayerShape().getDerivedShapeFunction(embeddedNaturalCoords, embeddedCn);
			IMatrix bB = (analysisModel.getBondInternalVariablesOperator(embeddedD, embeddedCn)).transpose3();
			bB.mul(eS);
			bB.mul(bS);
			double weight = embeddedDegeneration.getRepresentation().getWeight();
			double j = 1 / el.getEmbeddedLayerTransformation(embeddedNaturalCoords);
			bB.scale(j * weight);
			finalStiffnessMatrix.add(bB);
		}

		return finalStiffnessMatrix;
	}
	
	/**
	 * Method responsible for mounting the sub matrix kbs.
	 * @param e Embedded element
	 * @return kbs
	 * @throws Exception 
	 */
	public IMatrix getTotalKbs(Element e) throws Exception {

		CompositeElement el = (CompositeElement) e;
		int parentNDF = el.getParentNumberOfDegreesOfFreedom();
		int emdeddedNDF = el.getBondNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(emdeddedNDF, parentNDF);

		ListIterator<Degeneration> gnsEmbedded = (ListIterator<Degeneration>) el.getEmbeddedLayerDegenerations().listIterator();
		EmbeddedBond analysisModel = (EmbeddedBond) (el.getBondAnalysisModel());
		IMatrix parentCn = el.getParentCartesianNodalCoordsMatrix();
		IPoint3d ePG = new IPoint3d();
		IMatrix embeddedCn = el.getCartesianNodalCoordsEmbeddedLayerMatrix();

		while (gnsEmbedded.hasNext()) {

			Degeneration embeddedDegeneration = gnsEmbedded.next();
			double[] embeddedNaturalCoords = embeddedDegeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector coCar = el.getEmbeddedLayerCartesianPointCoords(embeddedNaturalCoords);
			ePG.setX(coCar.getElement(0));
			ePG.setY(coCar.getElement(1));
			IPoint3d pPG = el.getNaturalCoordsInParent(ePG);
			double[] parentNaturalCoords = pPG.getCoords();
			IMatrix patentD = el.getShape().getDerivedShapeFunction(parentNaturalCoords, null);
			IVector cosDir = el.getDirectorsCosinesLayer(embeddedNaturalCoords);
			IMatrix bS = analysisModel.getSteelInternalVariablesOperator(patentD, parentCn, cosDir);
			IMatrix eS = embeddedDegeneration.mountCs();
			IMatrix embeddedD = el.getEmbeddedLayerShape().getDerivedShapeFunction(embeddedNaturalCoords, embeddedCn);
			IMatrix bB = (analysisModel.getBondInternalVariablesOperator(embeddedD, embeddedCn)).transpose3();
			bB.mul(eS);
			bB.mul(bS);
			double weight = embeddedDegeneration.getRepresentation().getWeight();
			double j = 1 / el.getEmbeddedLayerTransformation(embeddedNaturalCoords);
			bB.scale(j * weight);
			finalStiffnessMatrix.add(bB);
		}

		return finalStiffnessMatrix;
	}
	
	/**
	 * Method responsible for mounting the sub matrix kc.
	 * @param e Embedded element
	 * @return kc
	 * @throws Exception 
	 */
	public IMatrix getIncrementalKc(Element e) throws Exception {
		
		CompositeElement el = (CompositeElement) e;
		int numberOfDegreesOfFreedom = el.getParentNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		ListIterator<Degeneration> gns = el.getDegenerations().listIterator();
		AnalysisModel analysisModel = el.getAnalysisModel();
		Shape shape = el.getShape();
		IMatrix cartesianNodalCoordsMatrix = el.getParentCartesianNodalCoordsMatrix();
		
		while (gns.hasNext()) {
		
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			IMatrix matrixC = degeneration.mountCt();
			IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			stiffnessMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul(stiffnessMatrix);
			finalStiffnessMatrix.add(matrixT);
		}
		return (finalStiffnessMatrix);
		
	};
	
	/**
	 * Method responsible for mounting the sub matrix kc.
	 * @param e Embedded element
	 * @return kc
	 * @throws Exception 
	 */
	public IMatrix getTotalKc(Element e) throws Exception {
		
		CompositeElement el = (CompositeElement) e;
		int numberOfDegreesOfFreedom = el.getParentNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		ListIterator<Degeneration> gns = el.getDegenerations().listIterator();
		AnalysisModel analysisModel = el.getAnalysisModel();
		Shape shape = el.getShape();
		IMatrix cartesianNodalCoordsMatrix = el.getParentCartesianNodalCoordsMatrix();
		
		while (gns.hasNext()) {
		
			Degeneration degeneration = gns.next();
			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
			IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
			IMatrix matrixC = degeneration.mountCs();
			IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
			k1.mulTransposeLeft(matrixB, matrixC);
			stiffnessMatrix.mul(k1, matrixB);
			double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
			double weight = degeneration.getRepresentation().getWeight();
			double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
			double coeff = e.getElmCoefficient();
			stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
			stiffnessMatrix.mul(matrixT);
			matrixT.transpose();
			matrixT.mul(stiffnessMatrix);
			finalStiffnessMatrix.add(matrixT);
		}
		return (finalStiffnessMatrix);
		
	};
	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		
		CompositeElement el = (CompositeElement) e;
		int parentNDF = el.getParentNumberOfDegreesOfFreedom();
		int emdeddedNDF = el.getBondNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(parentNDF + emdeddedNDF, parentNDF + emdeddedNDF);

		stiffnessMatrix.add(this.getIncrementalKbb(e), 0, 0);
		stiffnessMatrix.add(this.getIncrementalKbs(e), 0, emdeddedNDF);
		stiffnessMatrix.add((this.getIncrementalKbs(e).transpose3()), emdeddedNDF, 0);
		stiffnessMatrix.add(this.getIncrementalKss(e), emdeddedNDF, emdeddedNDF);
		stiffnessMatrix.add(this.getIncrementalKc(e), emdeddedNDF, emdeddedNDF);

		return stiffnessMatrix;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		
		CompositeElement el = (CompositeElement) e;
		int parentNDF = el.getParentNumberOfDegreesOfFreedom();
		int emdeddedNDF = el.getBondNumberOfDegreesOfFreedom();
		IMatrix stiffnessMatrix = new IMatrix(parentNDF + emdeddedNDF, parentNDF + emdeddedNDF);

		stiffnessMatrix.add(this.getTotalKbb(e), 0, 0);
		stiffnessMatrix.add(this.getTotalKbs(e), 0, emdeddedNDF);
		stiffnessMatrix.add((this.getTotalKbs(e).transpose3()), emdeddedNDF, 0);
		stiffnessMatrix.add(this.getTotalKss(e), emdeddedNDF, emdeddedNDF);
		stiffnessMatrix.add(this.getTotalKc(e), emdeddedNDF, emdeddedNDF);

		return stiffnessMatrix;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Line
				|| am instanceof Plane
				|| am instanceof PolarPlane
				|| am instanceof TimoshenkoSpaceFrame
				|| am instanceof EulerSpaceFrame
				|| am instanceof ReissnerMindlinPlate
				|| am instanceof KirchhoffPlate
				|| am instanceof Solid) {
			return true;
		}
		return false;
	} 
	
}
