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
package br.ufmg.dees.insane.model.femModel.generalValue;

import java.util.ArrayList;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysisModel.Axisymmetric;
import br.ufmg.dees.insane.model.femModel.element.Element;
import br.ufmg.dees.insane.model.femModel.element.Hexahedral;
import br.ufmg.dees.insane.model.femModel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femModel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femModel.element.Triangular;
import br.ufmg.dees.insane.model.femModel.node.ElementNode;
import br.ufmg.dees.insane.model.femModel.node.Node;
import br.ufmg.dees.insane.model.femModel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femModel.shape.Shape;
import br.ufmg.dees.insane.model.gfemModel.gfemElement.GFemElement;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearAlgebra.IMatrix;
import br.ufmg.dees.insane.util.linearAlgebra.IVector;
import br.ufmg.dees.insane.util.numericalIntegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalIntegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalIntegration.VolumeGaussPoint;
import br.ufmg.dees.insane.util.values.PointValue;

/**
 * A class to obtain the equivalente nodal values associated with a dual value prescribed in an element.
 * @author Felício Barros, Phillipe Alves, Roque Pitangueira
 * @since May 2011
 * @see Element
 * @see ElementValue
 */
public abstract class EquivalentNodalGeneralValue {

	private Element element;
	private ElementValue elmValue;

	/**
	 * The Constructor.
	 * @param element The element that contains the prescribed dual value
	 * @param value The dual value prescribed in the element
	 */
	public EquivalentNodalGeneralValue(Element element, ElementValue value) {
		this.element = element;
		this.elmValue = value;
	}

	/**
	 * Obtains the equivalent nodal values based on the integration of the state variable
	 * shape function matrix times the prescribed dual value vector.
	 * @return A vector with the Equivalente Nodal value
	 */
	public IVector getEquivalentNodalValues() {

		IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
		feq.zero();

		IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsNaturalCoords(); 
		IVector integrationPointsWeights = ((NaturalCoordsShape) this.elmValue.getShape()).getIntegrationPointsWeights(); 

		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = getParentElementNaturalCoords(naturalCoords); //natural coordinates in the parent element system

			IMatrix n = this.getStateVariableFunctionMatrix(rst);

			IVector value = this.getValueVector(naturalCoords); //Value vector as an interpolation of the value function 

			double j = this.getTransformationFactor(naturalCoords); //The transformation factor between global and value natural system

			if (element.getAnalysisModel() instanceof Axisymmetric) {
				j *= this.getAxisymmetricFactor(naturalCoords);
			}
			n.transpose();
			IVector feqi =  n.mul(value);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));
			feq.add(feqi); //adds the contribution of each Gauss point
		}
		return feq;
	}

	
	/**
	 * Obtains the equivalente nodal values based on the integration of the state variable
	 * shape function matrix times the prescribed dual value vector.
	 * @return A vector with the Equivalente Nodal value
	 */
	public IVector getGFemEquivalentNodalValues() {

		IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
		feq.zero();
		//int problemDimension = element.getNode(0).getDofLables().getSize();
		int nrowns = 0;
		int ncol = 0;
		int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
		int iO = integrationOrder[0];
		
		if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
			nrowns = 1;
			ncol = iO;
		}
		
		if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && ((((GFemElement) this.element).getElement()) instanceof Quadrilateral)) || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral)))) {
			nrowns = 2;
			ncol = iO * iO;
		}
		if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Triangular)) {
		 	nrowns = 2;
		 	ncol = iO;
		}
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement()instanceof Hexahedral)) {
			nrowns = 3;
			ncol = iO * iO * iO;
		}
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Tetrahedral)) {
			nrowns = 3;
			ncol = iO;
		}
		
		
		IMatrix ipMatrix = new IMatrix(nrowns, ncol);
		IVector weight = new IVector(ncol);
		
		if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
			IntegrationPoint ip = new GaussPoint();
			for (int m = 0; m < (iO); m++) {
				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
			}
			
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}

		if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Quadrilateral)) || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral))) {
			IntegrationPoint ip = new GaussPoint();
			int cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
					ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
					cont++;
				}
			}
			ip = new GaussPoint();
			cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
					cont++;
				}
			}
		}

		if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Triangular)) {
		 	IntegrationPoint ip = new AreaGaussPoint();
		 	for (int m = 0; m < (iO); m++) {
		 		ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
		 		ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
		 	}
		 	ip = new AreaGaussPoint();
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}
		
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral)) {
			IntegrationPoint ip = new GaussPoint();
			int cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					for (int r = 0; r < (iO); r++) {
						ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
						ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
						ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
						cont++;
					}
						}
			}
			
			ip = new GaussPoint();
			cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					for (int r = 0; r < (iO); r++) {
						weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
						cont++;
					}
				}
			}			
		}
		
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Tetrahedral)) {
			IntegrationPoint ip = new VolumeGaussPoint();
			for (int m = 0; m < (iO); m++) {
				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
				ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
				ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
			}
			
			ip = new VolumeGaussPoint();
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}
				
		IMatrix integrationPointsNaturalCoords = ipMatrix;
		IVector integrationPointsWeights = weight;
		
		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = getParentElementNaturalCoords(naturalCoords); //natural coordinates in the parent element system

			IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
			
			IVector value = this.getValueVector(naturalCoords); //Value vector as an interpolation of the value function 
			
			double j = this.getTransformationFactor(naturalCoords); //The transformation factor between global and value natural system

			if (element.getAnalysisModel() instanceof Axisymmetric) {
				j *= this.getAxisymmetricFactor(naturalCoords);
			}
			
			//quick test
//			IMatrix cartesianNodalCoordsMatrix = element.getCartesianNodalCoordsMatrix();
//			IMatrix naturalCoordsInGlobalCoords = new IMatrix(1, cartesianNodalCoordsMatrix.getNumCol());
//			IVector vectorN = element.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//			IMatrix vectorNtransp = new IMatrix(1,4);
//			vectorNtransp.setElement(0,0,vectorN.getElement(0));
//			vectorNtransp.setElement(0,1,vectorN.getElement(1));
//			vectorNtransp.setElement(0,2,vectorN.getElement(2));
//			vectorNtransp.setElement(0,3,vectorN.getElement(3));
//			naturalCoordsInGlobalCoords=vectorNtransp.mul2(cartesianNodalCoordsMatrix);
//			
//			double coordX = naturalCoordsInGlobalCoords.getElement(0,0);
//			value.setElement(0, -1*coordX+1);
//value.setElement(0, 1);
			//end quick test
			
			
			if (this.element instanceof Tetrahedral) {
				j = j / 6;
			}	
			
			n.transpose();
			IVector feqi =  n.mul(value);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));
			feq.add(feqi); //adds the contribution of each Gauss point
		}
		return feq;
	}
	
	/**
	 * Obtains the equivalente nodal values based on the integration of the state variable
	 * shape function matrix times the prescribed dual value vector.
	 * @return A vector with the Equivalente Nodal value
	 */
	public IVector getGFemEquivalentNodalValuesFromElement() {

		IVector feq = new IVector(this.element.getNumberOfDegreesOfFreedom());
		feq.zero();
		//int problemDimension = element.getNode(0).getDofLables().getSize();
		int nrowns = 0;
		int ncol = 0;
		int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
		int iO = integrationOrder[0];
		
		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
			nrowns = 1;
			ncol = iO;
		}
		
		if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && ((((GFemElement) this.element).getElement()) instanceof Quadrilateral)) || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Hexahedral)))) {
			nrowns = 2;
			ncol = iO * iO;
		}
		if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Triangular)) {
		 	nrowns = 2;
		 	ncol = iO;
		}
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Hexahedral)) {
			nrowns = 3;
			ncol = iO * iO * iO;
		}
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Tetrahedral)) {
			nrowns = 3;
			ncol = iO;
		}
		
		
		IMatrix ipMatrix = new IMatrix(nrowns, ncol);
		IVector weight = new IVector(ncol);
		
		if (this.element.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
			IntegrationPoint ip = new GaussPoint();
			for (int m = 0; m < (iO); m++) {
				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
			}
			
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}

		if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Quadrilateral)) || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Hexahedral))) {
			IntegrationPoint ip = new GaussPoint();
			int cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
					ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
					cont++;
				}
			}
			ip = new GaussPoint();
			cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
					cont++;
				}
			}
		}

		if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Triangular)) {
		 	IntegrationPoint ip = new AreaGaussPoint();
		 	for (int m = 0; m < (iO); m++) {
		 		ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
		 		ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
		 	}
		 	ip = new AreaGaussPoint();
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}
		
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Hexahedral)) {
			IntegrationPoint ip = new GaussPoint();
			int cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					for (int r = 0; r < (iO); r++) {
						ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
						ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
						ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
						cont++;
					}
						}
			}
			
			ip = new GaussPoint();
			cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					for (int r = 0; r < (iO); r++) {
						weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
						cont++;
					}
				}
			}			
		}
		
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE) && (((GFemElement) this.element).getElement() instanceof Tetrahedral)) {
			IntegrationPoint ip = new VolumeGaussPoint();
			for (int m = 0; m < (iO); m++) {
				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
				ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
				ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
			}
			
			ip = new VolumeGaussPoint();
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}
				
		IMatrix integrationPointsNaturalCoords = ipMatrix;
		IVector integrationPointsWeights = weight;
		
		//first edge
		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = new double[2];
			rst[0] = naturalCoords[0];
			rst[1] = -1;
			
			IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
						
			//A-transforma coordenadas locais do elemento local em coordenadas globais
			
			//1-pega o shape original
			Shape localShape = this.element.getShape().getOriginalShape();
			
			//2-paga coordenadas nodais 
			IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
			
			//3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
			IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
			glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);
			
			IVector glCoordFromLocalElem = new IVector(3);
			for (int a = 0; a < 2; a++) {
				glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
			}
			glCoordFromLocalElem.setElement(2, 0);
			
			//B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
			IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));	
			GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
			double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
			
            //pega deslocamentos nodais do elemento mestre
			double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
				nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
			}
			
			//multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto encontrado acima
            Shape masterShape =  masterElement.getShape();
            //IVector natCoordsInGlobCoords = masterElement.getCartesianPointCoords(nodalDisplacementOnDouble);
            ArrayList<ElementNode> incidence = masterElement.getIncidence();
            IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
			IVector shapeFunction = masterShape.getShapeFunction(natCoordFromMasterElem, glCoordFromLocalElem, cartesianNodalCoordsMatrix, incidence);
			IVector displacementOnPoint = new IVector(nodalDisplacement.getNumCol());
			
			displacementOnPoint.mult(shapeFunction, nodalDisplacement);
						
			IVector value = displacementOnPoint;
						
//			double j = this.getTransformationFactor(naturalCoords); //The transformation factor between global and load natural system
//
//			if (element.getAnalysisModel() instanceof Axisymmetric) {
//				j *= this.getAxisymmetricFactor(naturalCoords);
//			}
//					
//			if (((GFemElement) this.element).getElement() instanceof Tetrahedral) {
//				j = j / 6;
//			}	
			
			double j = this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst, cN), cartesianNodalCoordsMatrix);
			
			n.transpose();
			IVector feqi =  n.mul(value);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));
			feq.add(feqi); //adds the contribution of each Gauss point for this edge	
		}	
		
		//second edge
		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = new double[2];
			rst[0] = 1;
			rst[1] = naturalCoords[0];
			
			IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
						
			//A-transforma coordenadas locais do elemento local em coordenadas globais
			
			//1-pega o shape original
			Shape localShape = this.element.getShape().getOriginalShape();
			
			//2-paga coordenadas nodais 
			IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
			
			//3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
			IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
			glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);
			
			IVector glCoordFromLocalElem = new IVector(3);
			for (int a = 0; a < 2; a++) {
				glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
			}
			glCoordFromLocalElem.setElement(2, 0);
			
			//B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
			IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));	
			GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
			double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
			
            //pega deslocamentos nodais do elemento mestre
			double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
				nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
			}
			
			//multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto encontrado acima
            Shape masterShape =  masterElement.getShape();
            //IVector natCoordsInGlobCoords = masterElement.getCartesianPointCoords(nodalDisplacementOnDouble);
            ArrayList<ElementNode> incidence = masterElement.getIncidence();
            IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
			IVector shapeFunction = masterShape.getShapeFunction(natCoordFromMasterElem, glCoordFromLocalElem, cartesianNodalCoordsMatrix, incidence);
			IVector displacementOnPoint = new IVector(nodalDisplacement.getNumCol());
			
			displacementOnPoint.mult(shapeFunction, nodalDisplacement);
						
			IVector value = displacementOnPoint;
									
			double j = this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst, cN), cartesianNodalCoordsMatrix);
			
			n.transpose();
			IVector feqi =  n.mul(value);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));
			feq.add(feqi); //adds the contribution of each Gauss point for this edge	
		}
		
		//third edge
		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = new double[2];
			rst[0] = naturalCoords[0];
			rst[1] = 1;
			
			IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
						
			//A-transforma coordenadas locais do elemento local em coordenadas globais
			
			//1-pega o shape original
			Shape localShape = this.element.getShape().getOriginalShape();
			
			//2-paga coordenadas nodais 
			IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
			
			//3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
			IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
			glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);
			
			IVector glCoordFromLocalElem = new IVector(3);
			for (int a = 0; a < 2; a++) {
				glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
			}
			glCoordFromLocalElem.setElement(2, 0);
			
			//B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
			IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));	
			GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
			double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
			
            //pega deslocamentos nodais do elemento mestre
			double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
				nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
			}
			
			//multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto encontrado acima
            Shape masterShape =  masterElement.getShape();
            //IVector natCoordsInGlobCoords = masterElement.getCartesianPointCoords(nodalDisplacementOnDouble);
            ArrayList<ElementNode> incidence = masterElement.getIncidence();
            IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
			IVector shapeFunction = masterShape.getShapeFunction(natCoordFromMasterElem, glCoordFromLocalElem, cartesianNodalCoordsMatrix, incidence);
			IVector displacementOnPoint = new IVector(nodalDisplacement.getNumCol());
			
			displacementOnPoint.mult(shapeFunction, nodalDisplacement);
						
			IVector value = displacementOnPoint;
			
			double j = this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst, cN), cartesianNodalCoordsMatrix);
			
			n.transpose();
			IVector feqi =  n.mul(value);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));
			feq.add(feqi); //adds the contribution of each Gauss point for this edge	
		}

		//forth edge
		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = new double[2];
			rst[0] = -1;
			rst[1] = naturalCoords[0];
			
			IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence());
						
			//A-transforma coordenadas locais do elemento local em coordenadas globais
			
			//1-pega o shape original
			Shape localShape = this.element.getShape().getOriginalShape();
			
			//2-paga coordenadas nodais 
			IMatrix cN = this.element.getCartesianNodalCoordsMatrix();
			
			//3-calcula o valor em coordenadas globais as coordenadas do ponto de gauss
			IVector glCoordFromLocalElemOld = new IVector(cN.getNumCol());
			glCoordFromLocalElemOld.mult(localShape.getShapeFunction(rst, cN), cN);
			
			IVector glCoordFromLocalElem = new IVector(3);
			for (int a = 0; a < 2; a++) {
				glCoordFromLocalElem.setElement(a, glCoordFromLocalElemOld.getElement(a));
			}
			glCoordFromLocalElem.setElement(2, 0);
			
			//B-pega essas coordenadas globais e transforma em coordenadas locais do elemento global
			IPoint3d point = new IPoint3d(glCoordFromLocalElem.getElement(0), glCoordFromLocalElem.getElement(1));	
			GFemElement masterElement = ((GFemElement) this.element.getElementValues("GLOBAL_ELEMENT"));
			double[] natCoordFromMasterElem = masterElement.getNaturalCoords(point).getCoords();
			
            //pega deslocamentos nodais do elemento mestre
			double[] nodalDisplacementOnDouble = masterElement.getStateVariables();
			IMatrix nodalDisplacement = new IMatrix(nodalDisplacementOnDouble.length / 2, 2);
			for (int a = 0; a < nodalDisplacement.getNumRow(); a++) {
				nodalDisplacement.setElement(a, 0, nodalDisplacementOnDouble[2 * a]);
				nodalDisplacement.setElement(a, 1, nodalDisplacementOnDouble[2 * a + 1]);
			}
			
			//multiplica o N do elemento pelo deslocamento nodal, utilizando variável no N o ponto encontrado acima
            Shape masterShape =  masterElement.getShape();
            //IVector natCoordsInGlobCoords = masterElement.getCartesianPointCoords(nodalDisplacementOnDouble);
            ArrayList<ElementNode> incidence = masterElement.getIncidence();
            IMatrix cartesianNodalCoordsMatrix = masterElement.getLocalCartesianNodalCoordsMatrix();
			IVector shapeFunction = masterShape.getShapeFunction(natCoordFromMasterElem, glCoordFromLocalElem, cartesianNodalCoordsMatrix, incidence);
			IVector displacementOnPoint = new IVector(nodalDisplacement.getNumCol());
			
			displacementOnPoint.mult(shapeFunction, nodalDisplacement);
						
			IVector value = displacementOnPoint;
									
			double j = this.element.getAnalysisModel().getJacobianTransformation(localShape.getDerivedShapeFunction(rst, cN), cartesianNodalCoordsMatrix);
			
			n.transpose();
			IVector feqi =  n.mul(value);
			feqi.scale(integrationPointsWeights.getElement(i) * (j));
			feq.add(feqi); //adds the contribution of each Gauss point for this edge	
		}
//		
		return feq;
	}
	
	/**
	 * Obtains the equivalente nodal values based on the integration of the state variable
	 * shape function matrix times the prescribed dual value vector.
	 * @return A vector with the Equivalente Nodal value
	 */
	public IMatrix getStiffnessMatrixPM() {
		IMatrix finalStiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
		finalStiffnessMatrixPM.setZero();
		//int problemDimension = element.getNode(0).getDofLables().getSize();
		int nrowns = 0;
		int ncol = 0;
		int[] integrationOrder = ((GFemElement) this.element).getIntegrationOrder();
		int iO = integrationOrder[0];
		
		if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
			nrowns = 1;
			ncol = iO;
		}
		
		if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && ((((GFemElement) this.element).getElement()) instanceof Quadrilateral)) || ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral)))) {
			nrowns = 2;
			ncol = iO * iO;
		}
		if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Triangular)) {
		 	nrowns = 2;
		 	ncol = iO;
		}
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral)) {
			nrowns = 3;
			ncol = iO * iO * iO;
		}
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Tetrahedral)) {
			nrowns = 3;
			ncol = iO;
		}
		
		
		IMatrix ipMatrix = new IMatrix(nrowns, ncol);
		IVector weight = new IVector(ncol);
		
		if (this.element.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
			IntegrationPoint ip = new GaussPoint();
			for (int m = 0; m < (iO); m++) {
				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, m));
			}
			
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}

		if ((this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Quadrilateral)) || (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral))) {
			IntegrationPoint ip = new GaussPoint();
			int cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
					ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
					cont++;
				}
			}
			ip = new GaussPoint();
			cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q));
					cont++;
				}
			}
		}

		if (this.element.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Triangular)) {
		 	IntegrationPoint ip = new AreaGaussPoint();
		 	for (int m = 0; m < (iO); m++) {
		 		ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 3 * m));
		 		ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 3 * m + 1));
		 	}
		 	ip = new AreaGaussPoint();
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}
		
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Hexahedral)) {
			IntegrationPoint ip = new GaussPoint();
			int cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					for (int r = 0; r < (iO); r++) {
						ipMatrix.setElement(0, cont, ip.getCoord(iO - 1, m));
						ipMatrix.setElement(1, cont, ip.getCoord(iO - 1, q));
						ipMatrix.setElement(2, cont, ip.getCoord(iO - 1, r));
						cont++;
					}
						}
			}
			
			ip = new GaussPoint();
			cont = 0;
			for (int m = 0; m < (iO); m++) {
				for (int q = 0; q < (iO); q++) {
					for (int r = 0; r < (iO); r++) {
						weight.setElement(cont, ip.getWeight(iO - 1, m) * ip.getWeight(iO - 1, q) * ip.getWeight(iO - 1, r));
						cont++;
					}
				}
			}			
		}
		
		if (this.element.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT) && (((GFemElement) this.element).getElement() instanceof Tetrahedral)) {
			IntegrationPoint ip = new VolumeGaussPoint();
			for (int m = 0; m < (iO); m++) {
				ipMatrix.setElement(0, m, ip.getCoord(iO - 1, 4 * m));
				ipMatrix.setElement(1, m, ip.getCoord(iO - 1, 4 * m + 1));
				ipMatrix.setElement(2, m, ip.getCoord(iO - 1, 4 * m + 2));
			}
			
			ip = new VolumeGaussPoint();
			for (int m = 0; m < (iO); m++) {
				weight.setElement(m, ip.getWeight(iO - 1, m));
			}
		}
				
		IMatrix integrationPointsNaturalCoords = ipMatrix;
		IVector integrationPointsWeights = weight;
		
		for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
			double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();

			double [] rst = getParentElementNaturalCoords(naturalCoords); //natural coordinates in the parent element system

			IMatrix n = this.getStateVariableFunctionMatrix(rst, element.getIncidence()); 
			
			double j = this.getTransformationFactor(naturalCoords); //The transformation factor between global and value natural system

			if (element.getAnalysisModel() instanceof Axisymmetric) {
				j *= this.getAxisymmetricFactor(naturalCoords);
			}
					
			if (this.element instanceof Tetrahedral) {
				j = j / 6;
			}	
			
			IMatrix stiffnessMatrixPM = new IMatrix(this.element.getNumberOfDegreesOfFreedom(), this.element.getNumberOfDegreesOfFreedom());
			stiffnessMatrixPM.mulTransposeLeft(n, n);	
			stiffnessMatrixPM.scale(integrationPointsWeights.getElement(i) * (j));
			finalStiffnessMatrixPM.add(stiffnessMatrixPM); //adds the contribution of each Gauss point
		}
		return finalStiffnessMatrixPM;
	}
	
	/**
	 * Returns the transformation factor to the natural system and cartesian system.
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the transformation factor to the natural system and cartesian system.
	 */
	public  double getTransformationFactor(double[] naturalCoords) {
		return 1.0;
	}
	
	/**
	 * Mounts the state variable function matrix.
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the state variable function matrix
	 */
	public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords) {
		IMatrix cN = null;
		IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, cN);
		IVector shape = this.element.getShape().getShapeFunction(naturalCoords, cN);
		IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
		return n;	
	}
	
	/**
	 * Mounts the state variable function matrix.
	 * @param naturalCoords The natural coordinates of the a point
	 * @param incidence The natural coordinates of the a point
	 * @return the state variable function matrix
	 */
	public IMatrix getStateVariableFunctionMatrix(double[] naturalCoords, ArrayList<ElementNode> incidence) {
		int numberOfNodes = incidence.size();
		int problemDimension = element.getNode(0).getDofLables().getSize(); //Attention!! Taking problem dimension from number of dof lables in the first node from element!!
		IMatrix cN = new IMatrix(numberOfNodes, problemDimension);
		for (int i = 0; i < numberOfNodes; i++) {
			if (problemDimension == 1) {
				cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
			} else if (problemDimension == 2) {
				cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
				cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
			} else if (problemDimension == 3) {
				cN.setElement(i, 0, incidence.get(i).getNode().getPoint().getX());
				cN.setElement(i, 1, incidence.get(i).getNode().getPoint().getY());
				cN.setElement(i, 2, incidence.get(i).getNode().getPoint().getZ());
			}
		}
		
		IVector naturalCoordsInGlobalCoords = this.element.getCartesianPointCoords(naturalCoords);
		IMatrix localDerivates = this.element.getShape().getDerivedShapeFunction(naturalCoords, naturalCoordsInGlobalCoords, cN, incidence);
		IVector shape = this.element.getShape().getShapeFunction(naturalCoords, naturalCoordsInGlobalCoords, cN, incidence);
		IMatrix n = this.element.getAnalysisModel().getStateVariablesOperator(localDerivates, shape, cN);
		return n;	
	}
	
	/**
	 * 
	 * @param naturalCoords natural coords
	 * @return axisymetric factor
	 */
	private double getAxisymmetricFactor(double[] naturalCoords) {
		int nValues = this.elmValue.getPointValuesList().size();
		IVector vectorX = new IVector(nValues);
		PointValue pf;
		ListIterator<PointValue> pointValues = this.elmValue.getPointValuesList().listIterator();
		int a = 0;
		while (pointValues.hasNext()) {
			pf = pointValues.next();
			vectorX.setElement(a, pf.getCoord().getX());
			a++;
		}
		
		IVector n = this.elmValue.getShape().getShapeFunction(naturalCoords, null);
		double x = n.dot(vectorX);
		return x;
	}

	/**
	 * Mounts the dual variable vector using an interpolation function. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the dual variable vector using an interpolation function
	 */ 
	private IVector getValueVector(double[] naturalCoords) {
		IVector valueFunction  = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
		int nvalues = valueFunction.getSize();

//		if ((Boolean) this.element.getElementValues("VALUES_INTERPOLATION_FROM_ELEMENT")) {
//		IMatrix cartesianNodalCoordsMatrix = this.element.getLocalCartesianNodalCoordsMatrix();
//		IVector natCoordsInGlobCoords = this.element.getCartesianPointCoords(naturalCoords);
//		ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
//		incidence = this.element.getIncidence();
//		loadFunction = ((GFemElement) this.element).getShape().getShapeFunction(naturalCoords, natCoordsInGlobCoords, cartesianNodalCoordsMatrix, incidence);
//		nloads = loadFunction.getSize();
//	}
			
		int ngdl = this.element.getIncidence().get(0).getDofLables().getSize();
		IVector t = new IVector(ngdl);
		for (int i = 0; i < ngdl; i++) { // for all degrees of freedom (DOF)
			IVector tnodal = new IVector(nvalues); //for each DOF, stores the values of  all point values
			ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
			int k = 0;
			while (pfs.hasNext()) {
				PointValue pf; pf = pfs.next();
				tnodal.setElement(k, ((pf.getValues()).getDoublePointValue(i))); // for all point values, puts in k position of tNi the values associated with DOF i
				k++;
			}
			double ti = valueFunction.dot(tnodal);
			t.setElement(i, ti);
		}
		return t;	
	}
	
	/**
	 * Obtains the natural coordinates of a point in the parent element system. 
	 * @param naturalCoords The natural coordinates of the a point
	 * @return the natural coordinates of a point in the parent element system
	 */
	public double[] getParentElementNaturalCoords(double[] naturalCoords) {
		double x, y, z;
		PointValue pf;
		IVector n = new IVector(this.elmValue.getPointValuesList().size());
		IVector xp = new IVector(this.elmValue.getPointValuesList().size());
		IVector yp = new IVector(this.elmValue.getPointValuesList().size());
		IVector zp = new IVector(this.elmValue.getPointValuesList().size());

		n.zero();
		n = (this.elmValue.getShape()).getShapeFunction(naturalCoords, null);
		ListIterator<PointValue> pfs = this.elmValue.getPointValuesList().listIterator();
		int i = 0;
		while (pfs.hasNext()) {
			pf = pfs.next();
			xp.setElement(i, ((pf.getCoord()).getX()));
			yp.setElement(i, ((pf.getCoord()).getY()));
			zp.setElement(i, ((pf.getCoord()).getZ()));
			i++;
		}
		x = n.dot(xp);
		y = n.dot(yp);
		z = n.dot(zp);

		return this.element.getNaturalCoords(new IPoint3d(x, y, z)).getCoords();
	}

	/**
	 * @return the element
	 */
	public Element getElement() {
		return element;
	}

	/**
	 * @param element the element to set
	 */
	public void setElement(Element element) {
		this.element = element;
	}

	/**
	 * @return the elmValue
	 */
	public ElementValue getElmValue() {
		return elmValue;
	}

	/**
	 * @param elmValue the elmValue to set
	 */
	public void setElmValue(ElementValue elmValue) {
		this.elmValue = elmValue;
	}

}
