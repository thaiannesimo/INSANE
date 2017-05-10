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
package br.ufmg.dees.insane.model.gfemmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.EulerSpaceFrame;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.generalvalue.AreaEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.EquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.LineEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.PointEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.VolumeEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.SolidMech;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LEFMcrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.pointvalues.PointValues;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class defining a Gfem Parametric solid mech problem driver.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira, Mohammad Malekan
 * @since October 2010, last modified April 2017
 */
public class GFemParametric extends SolidMech {

	private static final long serialVersionUID = 1L;
	
	@Override
	public String getLabel() {
		return "GFemParametric";
	}

	/** MODIFIED for GLOBAL-LOCAL AND THREE-SCALE GFEM ANALYSIS*/
	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public IMatrix getC(Element e) throws Exception {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		while (le.hasNext()) {
			Element locElem = le.next();
//			if (((GFemElement) locElem).isStep3() 
////			    || (Integer) locElem.getElementValues("STEP_GL") == 3
//			    ) {
//			  ListIterator<Degeneration> gns = locElem.getDegenerations().listIterator();
//        GFemAnalysisModel analysisModel = (GFemAnalysisModel) locElem.getAnalysisModel();
//        EnrichedShape shape = (EnrichedShape) locElem.getShape();
//        IMatrix cartesianNodalCoordsMatrix = locElem.getLocalCartesianNodalCoordsMatrix();
//        while (gns.hasNext()) {
//          Degeneration degeneration = gns.next();
//          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//          IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, locElem);
//          IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//          IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, locElem);
//          IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//          IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//          matrixB = degeneration.internalVariableOperatorModifier(matrixB);
//          IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
//          IMatrix matrixC = degeneration.mountC();
//          IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
//          k1.mulTransposeLeft(matrixB, matrixC);
//          stiffnessMatrix.mul(k1, matrixB);
//          double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
//          double weight = degeneration.getRepresentation().getWeight();
//          double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
//          double coeff = locElem.getElmCoefficient();
//          stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
//          IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
//          stiffnessMatrix.mul(matrixT);
//          matrixT.transpose();
//          matrixT.mul(stiffnessMatrix);
//          finalStiffnessMatrix.add(matrixT);
//        }
//			} else {
  			ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
  			while (subLE.hasNext()) {
  	      Element aux = subLE.next();
    			ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
    			GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
    			EnrichedShape shape = (EnrichedShape) aux.getShape();
    			IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
    			while (gns.hasNext()) {
    				Degeneration degeneration = gns.next();
    				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
    				IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
    				IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, aux);
    				IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    				IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
    				matrixB = degeneration.internalVariableOperatorModifier(matrixB);
    				IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
    				IMatrix matrixC = degeneration.mountC();
    				IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
    				k1.mulTransposeLeft(matrixB, matrixC);
    				stiffnessMatrix.mul(k1, matrixB);
    				double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
    				double weight = degeneration.getRepresentation().getWeight();
    				double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
    				double coeff = aux.getElmCoefficient();
    				stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
    				IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
    				stiffnessMatrix.mul(matrixT);
    				matrixT.transpose();
    				matrixT.mul(stiffnessMatrix);
    				finalStiffnessMatrix.add(matrixT);
    			}
  			}
//			}
		}
		return (finalStiffnessMatrix);
	}

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public IMatrix getCpm(Element e) throws Exception {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrixPM = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			// add Point Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) aux.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  				Iterator<PointValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					PointValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  
  			// add Line Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  
  			// add Line Equivalent Node Values for Global-Local and three-scale GFEM solution
  			if ((aux.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) aux).isStep3())) ||
  			    (aux.elementValuesContainsKey(GFemElement.SUB_GLOBAL_ELEMENT)  && !(((GFemElement) aux).isStep3SubLocal()))) {
  				EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, null);
  				finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPMFromElement());
  			}
  			if (aux.elementValuesContainsKey(GFemElement.SUB_GLOBAL_ELEMENT)  && ((GFemElement) aux).isStep3SubLocal()) {
  			  aux = ((GFemElement) aux.getElementValues("SUB_GLOBAL_ELEMENT"));
          EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, null);
          finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPMFromElement());
          break;
        }
  
  			// add Area Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  
  			// add Volume Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
      }
		}
		return finalStiffnessMatrixPM;
	}

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public IMatrix getCpmCauchy(Element e) throws Exception {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalStiffnessMatrixPM = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			// add Point Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) aux.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  				Iterator<PointValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					PointValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  
  			// add Line Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  
  		  // add Line Equivalent Node Values for Global-Local and three-scale GFEM solution
        if ((aux.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) aux).isStep3())) ||
            (aux.elementValuesContainsKey(GFemElement.SUB_GLOBAL_ELEMENT)  && !(((GFemElement) aux).isStep3SubLocal()))) {
  				EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, null);
  				finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixCauchy());
  			}
  
  			// add Area Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  
  			// add Volume Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(aux, el);
  					finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPM());
  				}
  			}
  		}
		}
		return finalStiffnessMatrixPM;
	}

	/** {@inheritDoc} */
	@SuppressWarnings({ "unchecked", "unused" })
	@Override
	public IVector getE(Element e) {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			// add Point Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
  				ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) aux.getElementValues().get(Element.POINT_DUAL_VARIABLE);
  				Iterator<PointLoad> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					PointLoad el = it.next();
  					EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(aux, el);
  					e1.add(equivalenteNodalValues.getEquivalentNodalValues());
  				}
  			}
  
  			// add Line Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
  				ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) aux.getElementValues().get(Element.LINE_DUAL_VARIABLE);
  				Iterator<ElementLoad> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementLoad el = it.next();
  					EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  
  			// add Line Equivalent Node Values for Global Elements
  			if (((GFemElement) aux).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) || ((GFemElement) aux).elementValuesContainsKey(GFemElement.SUB_GLOBAL_ELEMENT)) {
  				ArrayList<Integer> boundaryInformation = (ArrayList<Integer>) aux.getElementValues("BOUNDARY_INFORMATION");
  			}
  
  			// add Area Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
  				ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) aux.getElementValues().get(Element.AREA_DUAL_VARIABLE);
  				Iterator<ElementLoad> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementLoad el = it.next();
  					EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  
  			// add Volume Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
  				ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) aux.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
  				Iterator<ElementLoad> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementLoad el = it.next();
  					EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
      }
		}
		return e1;
	}

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	@Override
	public IVector getRpm(Element elm) {
		ListIterator<Element> le = ((ArrayList<Element>) elm.getElementValues("LOCAL_ELEMENTS")).listIterator();
		IVector e1 = new IVector(elm.getNumberOfDegreesOfFreedom());
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			// add Point Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) aux.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  				Iterator<PointValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					PointValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  
  			// add Line Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  		  
        // add Line Equivalent Node Values for Global-Local and three-scale GFEM solution
        if ((aux.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) aux).isStep3())) ||
            (aux.elementValuesContainsKey(GFemElement.SUB_GLOBAL_ELEMENT)  && !(((GFemElement) aux).isStep3SubLocal()))) {
  				EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, null);
  				e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  			}
  
  			// add Area Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  
  			// add Volume Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
      }
		}
		return e1;
	}

	/** {@inheritDoc} */
	@SuppressWarnings("unchecked")
	public IVector getRpmCauchy(Element e) {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			// add Point Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) aux.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  				Iterator<PointValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					PointValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  
  			// add Line Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  		  
        // add Line Equivalent Node Values for Global-Local and three-scale GFEM solution
        if ((aux.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) aux).isStep3())) ||
            (aux.elementValuesContainsKey(GFemElement.SUB_GLOBAL_ELEMENT)  && !(((GFemElement) aux).isStep3SubLocal()))) {
  				EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(aux, null);
  				e1.add(equivalenteNodalValues.getCauchyIntegral());
  			}
  
  			// add Area Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
  
  			// add Volume Equivalent Node Values
  			if (aux.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  				ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) aux.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  				Iterator<ElementValue> it = dualVariables.iterator();
  				while (it.hasNext()) {
  					ElementValue el = it.next();
  					EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(aux, el);
  					e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  				}
  			}
      }
		}
		return e1;
	}

	/** {@inheritDoc} */
	@Override
	public IVector getF(Element e) throws Exception {
	  ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
	  int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IVector internalForce = new IVector(numberOfDegreesOfFreedom);
		internalForce.zero();
		IMatrix cartesianNodalCoordsMatrix = null;
		GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
        ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
        EnrichedShape shape = (EnrichedShape) aux.getShape();
        cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
    		while (gns.hasNext()) {
    			Degeneration degeneration = gns.next();
    			double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
    			IMatrix shapeFunction = ((EnrichedShape) shape).getShapeFunction(naturalCoords, aux);
    			IMatrix originalDerivedShapeFunction = ((EnrichedShape) shape).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    			IMatrix derivedShapeFunction = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, aux);
    			IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    			IVector f = new IVector(numberOfDegreesOfFreedom);
    			double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
    			IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
    			matrixB = degeneration.internalVariableOperatorModifier(matrixB);
    			matrixB.transpose();
    			f.mul(matrixB, ((ParametricElement) aux).getDegenerationDualInternalVariables(degeneration));
    			double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
    			double weight = degeneration.getRepresentation().getWeight();
    			double integrationCoef = (weight * jac * intFactor * (aux.getElmCoefficient()));
    			f.scale(integrationCoef);
    			IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
    			matrixT.transpose();
    			internalForce.add(matrixT.mul(f));
    		}
  		}
		}
		
		ArrayList<String> keys = new ArrayList<String>();
		keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
		for (int i = 0; i < keys.size(); i++) {
			IPoint3d pIni = null;
			IPoint3d pFin = null;
			if (((GFemElement) e).getDiscontinuityType().equals(DiscontinuityByGfem.class.getSimpleName())) {
				pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
				pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);
			} else if (((GFemElement) e).getDiscontinuityType().equals(LEFMcrackGrowthByGfem.class.getSimpleName())) {
				pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + LEFMcrackGrowthByGfem.ELM_FIRST_POINT);
				pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + LEFMcrackGrowthByGfem.ELM_SECOND_POINT);
			}
			
			IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() - pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
			double scale = 1.0 / crackOrientation.norm();
			crackOrientation.scale(scale);

			// The transformation matrix of the global system (XYZ) to the crack local system (normal x tangential).
			int dominion = e.getAnalysisModel().getDominion();
			IMatrix l = new IMatrix(dominion, dominion);
			if (dominion == 2) {
				double cos = crackOrientation.getElement(1);
				double sin = -crackOrientation.getElement(0);
				l.setElement(0, 0, cos);
				l.setElement(0, 1, sin);
				l.setElement(1, 0, -sin);
				l.setElement(1, 1, cos);
			} else {
				throw new UnsupportedOperationException("Operation not supported");
			}
			
			IMatrix lt = l.transpose3();
			
			// ///////////////////////////////////////////////////////////////////////////////
			System.out.print(" " + e.getLabel());
			// ///////////////////////////////////////////////////////////////////////////////		
			ListIterator<Degeneration> gns = ((GFemElement) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
			while (gns.hasNext()) {
				Degeneration degeneration = gns.next();
				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
				IVector crackOpening = ((GFemElement) e).getCrackOpening(naturalCoords, keys.get(i), ((GFemElement) e).getDiscontinuityType());
				Representation representation = degeneration.getRepresentation();
				// ////////////////////////////////////////////////////////////////////////////////////////
				System.out.print(" " + degeneration.getLabel() + "=");
				// ////////////////////////////////////////////////////////////////////////////////////////
				IVector tLocal = representation.getCm().mountDualInternalVariableVector(crackOpening, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables(), representation.getPreviousVariables());
				IVector tGlobal = lt.mul(tLocal);
				
				IMatrix localDerivates = ((EnrichedShape) e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
				IVector origShape = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
				IMatrix shapeFunction = ((EnrichedShape) e.getShape()).getShapeFunction(naturalCoords, e);
				IMatrix n = e.getAnalysisModel().getStateVariablesOperator(localDerivates, shapeFunction, cartesianNodalCoordsMatrix);
				
				IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);
				
				PointValues dofLabels;
				int column = 0;
				for (int j = 0; j < e.getIncidence().size(); j++) {
					dofLabels = e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
					int m = 0;
					for (int k = 0; k < dofLabels.getSize(); k++) {
						if (((GFemElement) e).getDiscontinuityType().equals(DiscontinuityByGfem.class.getSimpleName())) {
							if (dofLabels.getStringPointValue(k).contains("-" + keys.get(i) + "-")) {							
								nCrack.setColumn(column, n.getColumn(dominion * j + m));
								m++;
							}
						} else if (((GFemElement) e).getDiscontinuityType().equals(LEFMcrackGrowthByGfem.class.getSimpleName())) {
							if (dofLabels.getStringPointValue(k).contains(keys.get(i) + "-")) {							
								nCrack.setColumn(column, n.getColumn(dominion * j + m));
								m++;
							}
						}
						column++;
					}	
				}				
				
				IVector f = new IVector(numberOfDegreesOfFreedom);
				nCrack.transpose();
				f.mul(nCrack, tGlobal);
				double weight = degeneration.getRepresentation().getWeight(); // Computes the Jacobian transformation (detJ).
				double integrationFactor = analysisModel.getIntegrationFactor(origShape, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
				f.scale(weight * integrationFactor);
				internalForce.add(f);
			}
			// ////////////////////////////////////////////////////////////////////////////////////////
			System.out.print("\n");
			// ////////////////////////////////////////////////////////////////////////////////////////			
		}
		
		return internalForce;
	}

	/** {@inheritDoc} */
	@Override
	@SuppressWarnings("unchecked")
	public IMatrix getA(Element e) {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
  			GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
  			EnrichedShape shape = (EnrichedShape) aux.getShape();
  			IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
  			while (gns.hasNext()) {
  				Degeneration degeneration = gns.next();
  				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
  				IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
  				IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
  				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, aux);
  				IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
  				IMatrix massMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
  				massMatrix.mulTransposeLeft(matrixN, matrixN);
  				double rho = aux.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
  				double weight = degeneration.getRepresentation().getWeight();
  				double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
  				double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
  				double coeff = aux.getElmCoefficient() * integrationFactor;
  				massMatrix.setScale(rho * weight * jac * coeff);
  				IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
  				massMatrix.mul(matrixT);
  				matrixT.transpose();
  				matrixT.mul(massMatrix);
  				finalMassMatrix.add(matrixT);
  			}
      }
		}
		return (finalMassMatrix);
	}


	/** {@inheritDoc} */
	@Override
	@SuppressWarnings("unchecked")
	public IMatrix getB(Element e) {
		ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
		int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
		IMatrix finalDampingMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
		while (le.hasNext()) {
		  Element locElem = le.next();
      ListIterator<Element> subLE = ((ArrayList<Element>) locElem.getElementValues("SUB_LOCAL_ELEMENTS")).listIterator();
      while (subLE.hasNext()) {
        Element aux = subLE.next();
  			ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
  			GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
  			EnrichedShape shape = (EnrichedShape) aux.getShape();
  			IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
  			while (gns.hasNext()) {
  				Degeneration degeneration = gns.next();
  				double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
  				IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
  				IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
  				IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, aux);
  				IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
  				IMatrix dampingMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
  				dampingMatrix.mulTransposeLeft(matrixN, matrixN);
  				double dampFactor = aux.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DAMPING_FACTOR);
  				double weight = degeneration.getRepresentation().getWeight();
  				double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
  				double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
  				double coeff = aux.getElmCoefficient() * integrationFactor;
  				dampingMatrix.setScale(dampFactor * weight * jac * coeff);
  				IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
  				dampingMatrix.mul(matrixT);
  				matrixT.transpose();
  				matrixT.mul(dampingMatrix);
  				finalDampingMatrix.add(matrixT);
  			}
      }
		}
		return (finalDampingMatrix);
	}


	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalA(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalB(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getIncrementalC(Element e) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalA(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalB(Element e) {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public IMatrix getTotalC(Element e) throws Exception {
		return null;
	}

	/** {@inheritDoc} */
	@Override
	public boolean isCombinable(AnalysisModel am) {
		if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof KirchhoffPlate ||
				am instanceof ReissnerMindlinPlate || am instanceof TimoshenkoSpaceFrame || 
				am instanceof EulerSpaceFrame || am instanceof Solid) {
			return true;
		}
		return false;
	}

	@Override
	public IMatrix getGlm(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getQlm(Element e) {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public IMatrix getCnm(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getCpn(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getRNm(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getRNmComplementary(Element e) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getIncrementalCnm(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IMatrix getTotalCnm(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getIncrementalRNmComplementary(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public IVector getTotalRNmComplementary(Element e) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

}