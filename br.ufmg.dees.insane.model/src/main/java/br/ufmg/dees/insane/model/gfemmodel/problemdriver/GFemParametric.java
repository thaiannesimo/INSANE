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
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.Model;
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
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.SolidMech;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * A class defining a Gfem Parametric solid mech problem driver.
 * 
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira
 * @since October 2010
 */
public class GFemParametric extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "GFemParametric";
  }

  /* MODIFICADO PARA GLOBAL LOCAL */
  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getC(Element e) throws Exception {
    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    // ArrayList<Element> localElements = ((ArrayList<Element>)
    // e.getElementValues("LOCAL_ELEMENTS"));
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    while (le.hasNext()) {
      Element aux = le.next();
      ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
      // ArrayList<ElementNode> incidence = new ArrayList<ElementNode>();
      // incidence = e.getIncidence();
      EnrichedShape shape = (EnrichedShape) e.getShape();
      EnrichedShape shapeSon = (EnrichedShape) aux.getShape();

      IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
        final IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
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
        if (aux.isRedefined()) {
          jac = 1.0;
        }
        double coeff = aux.getElmCoefficient();
        stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
        IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        stiffnessMatrix.mul(matrixT);
        matrixT.transpose();
        matrixT.mul(stiffnessMatrix);
        finalStiffnessMatrix.add(matrixT);
      }
    }
    return (finalStiffnessMatrix);
  }

  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getCpm(Element e) throws Exception {

    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    while (le.hasNext()) {

      e = le.next();

      // add Point Equivalent Node Values
      if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
        Iterator<PointValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          PointValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }

      // add Line Equivalent Node Values
      if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }

      // add Line Equivalent Node Values for Global Local solution
      if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
        // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
        // e.getElementValues("BOUNDARY_INFORMATION");
        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPmFromElement());
      }

      // add Line Equivalent Node Values for Global Local solution
      // if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) &&
      // (((GFemElement) e).isStep3() == true)) {
      // //ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
      // e.getElementValues("BOUNDARY_INFORMATION");
      // EquivalentNodalGeneralValue equivalenteNodalValues = new
      // LineEquivalentNodalGeneralValue(e, null);
      // finalStiffnessMatrixPM.add(equivalenteNodalValues.getStiffnessMatrixPMFromElementStep3());
      // }

      // System.out.println("Imprime o do elemento");
      // System.out.println(finalStiffnessMatrixPM);

      // add Area Equivalent Node Values
      if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }

      // add Volume Equivalent Node Values
      if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }
    }
    return finalStiffnessMatrixPm;
  }

  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getCpmCauchy(Element e) throws Exception {

    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    while (le.hasNext()) {

      e = le.next();

      // add Point Equivalent Node Values
      if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
        Iterator<PointValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          PointValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }

      // add Line Equivalent Node Values
      if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }

      // add Line Equivalent Node Values for Global Local solution
      if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
        // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
        // e.getElementValues("BOUNDARY_INFORMATION");
        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixCauchy());
      }

      // System.out.println("Imprime o do elemento");
      // System.out.println(finalStiffnessMatrixPM);

      // add Area Equivalent Node Values
      if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }

      // add Volume Equivalent Node Values
      if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
          finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
        }
      }
    }
    // System.out.println("matriz PM");
    // System.out.println(finalStiffnessMatrixPM);
    return finalStiffnessMatrixPm;
  }

  // ANTES DE COLOCAR PARA ITERAR NOS ELEMENTOS FILHOS
  // @SuppressWarnings("unchecked")
  // @Override
  // public IVector getE(Element e) {
  // IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
  // //add Point Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
  // ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>)
  // e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
  // Iterator<PointLoad> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // PointLoad el = it.next();
  // EquivalentNodalValue equivalenteNodalValues = new
  // PointEquivalentNodalValue(e, el);
  // e1.add(equivalenteNodalValues.getEquivalentNodalValues());
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // }
  // }
  //
  // //add Line Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
  // ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)
  // e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
  // Iterator<ElementLoad> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementLoad el = it.next();
  // EquivalentNodalValue equivalenteNodalValues = new
  // LineEquivalentNodalValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // }
  // }
  //
  // //add Line Equivalent Node Values for Global Elements
  // if (((GFemElement) e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT))
  // {
  // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
  // e.getElementValues("BOUNDARY_INFORMATION");
  // // Iterator<ElementLoad> it = dualVariables.iterator();
  // // while (it.hasNext()) {
  // // ElementLoad el = it.next();
  // // EquivalentNodalValue equivalenteNodalValues = new
  // LineEquivalentNodalValue(e, el);
  // // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // // }
  // }
  //
  // //add Area Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
  // ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)
  // e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
  // Iterator<ElementLoad> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementLoad el = it.next();
  // EquivalentNodalValue equivalenteNodalValues = new
  // AreaEquivalentNodalValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // }
  // }
  //
  // //add Volume Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
  // ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>)
  // e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
  // Iterator<ElementLoad> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementLoad el = it.next();
  // EquivalentNodalValue equivalenteNodalValues = new
  // VolumeEquivalentNodalValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // } else {
  // // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // // }
  // }
  // }
  // return e1;
  //
  // }

  @Override
  @SuppressWarnings("unchecked")
  public IVector getE(Element e) {

    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());

    while (le.hasNext()) {

      e = le.next();

      // add Point Equivalent Node Values
      if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
        ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
        Iterator<PointLoad> it = dualVariables.iterator();
        while (it.hasNext()) {
          PointLoad el = it.next();
          EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
          e1.add(equivalenteNodalValues.getEquivalentNodalValues());
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
        }
      }

      // add Line Equivalent Node Values
      if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
        ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
        Iterator<ElementLoad> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementLoad el = it.next();
          EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
        }
      }

      // add Line Equivalent Node Values for Global Elements
      if (((GFemElement) e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
        // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
        // e.getElementValues("BOUNDARY_INFORMATION");
        // Iterator<ElementLoad> it = dualVariables.iterator();
        // while (it.hasNext()) {
        // ElementLoad el = it.next();
        // EquivalentNodalValue equivalenteNodalValues = new
        // LineEquivalentNodalValue(e, el);
        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        // if (((GFemElement)
        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
        // }
        // }
      }

      // add Area Equivalent Node Values
      if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
        ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
        Iterator<ElementLoad> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementLoad el = it.next();
          EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
          // System.out.println("forca");
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues());
          // System.out.println("soTermosNaoEnriquecidos");
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(0));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(1));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(2));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(51));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(52));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(53));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(102));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(103));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(104));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(153));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(154));
          // System.out.println(equivalenteNodalValues.getGFemEquivalentNodalValues().getElement(155));
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
        }
      }

      // add Volume Equivalent Node Values
      if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
        ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
        Iterator<ElementLoad> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementLoad el = it.next();
          EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(e, el);
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // } else {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
          // }
        }
      }

    }
    return e1;
  }

  // @SuppressWarnings("unchecked")
  // @Override
  // public IVector getRpm(Element e) {
  // IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
  // //add Point Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<PointValue> dualVariables = (ArrayList<PointValue>)
  // e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  // Iterator<PointValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // PointValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // PointEquivalentNodalGeneralValue(e, el);
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  //
  // //add Line Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // LineEquivalentNodalGeneralValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  //
  // //add Line Equivalent Node Values for Global Local solution
  // if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
  // e.getElementValues("BOUNDARY_INFORMATION");
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // LineEquivalentNodalGeneralValue(e, null);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // }
  //
  // //add Area Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // AreaEquivalentNodalGeneralValue(e, el);
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  //
  // //add Volume Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // VolumeEquivalentNodalGeneralValue(e, el);
  // // if (((GFemElement)
  // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  // return e1;
  // }

  @Override
  @SuppressWarnings("unchecked")
  public IVector getRpm(Element elm) {

    ListIterator<Element> le = ((ArrayList<Element>) elm.getElementValues("LOCAL_ELEMENTS")).listIterator();
    IVector e1 = new IVector(elm.getNumberOfDegreesOfFreedom());

    while (le.hasNext()) {

      Element e = le.next();

      // add Point Equivalent Node Values
      if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
        Iterator<PointValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          PointValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }

      // add Line Equivalent Node Values
      if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }

      // add Line Equivalent Node Values for Global Local solution
      if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
        // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
        // e.getElementValues("BOUNDARY_INFORMATION");
        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
      }

      // add Line Equivalent Node Values for Global Local solution
      // if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) &&
      // (((GFemElement) e).isStep3() == true)) {
      // //ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
      // e.getElementValues("BOUNDARY_INFORMATION");
      // EquivalentNodalGeneralValue equivalenteNodalValues = new
      // LineEquivalentNodalGeneralValue(e, null);
      // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement3());
      // }

      // add Area Equivalent Node Values
      if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }

      // add Volume Equivalent Node Values
      if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }
    }
    return e1;
  }

  @SuppressWarnings("unchecked")
  // Cauchy com kappa calculado - Lais Benevides /GMF
  public IMatrix getRpmCauchyKappaCalculation(Element e) {

    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();

    int nrow_matrix = 4;
    int ncolum_matrix = 0;

    int sizelocal = e.getNumberOfDegreesOfFreedom();
    GFemElement masterElement = ((GFemElement) e.getElementValues("GLOBAL_ELEMENT"));
    int sizeglobal = masterElement.getNumberOfDegreesOfFreedom();

    if (sizeglobal > sizelocal) {
      ncolum_matrix = sizeglobal;
    } else {
      ncolum_matrix = sizelocal;
    }
    IMatrix e1 = new IMatrix(nrow_matrix, ncolum_matrix);

    while (le.hasNext()) {

      e = le.next();

      // add Line Equivalent Node Values for Global Local solution
      if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
        e1.add(equivalenteNodalValues.getCauchyIntegralKappaCalculation());
      }

    }
    return e1;
  }

  @Override
  public IVector getF(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

      IMatrix shapeFunction = ((EnrichedShape) shape).getShapeFunction(naturalCoords, e);
      final IMatrix originalDerivedShapeFunction = ((EnrichedShape) shape).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix derivedShapeFunction = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, e);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IVector f = new IVector(numberOfDegreesOfFreedom);
      final double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.transpose();
      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixT.transpose();
      internalForce.add(matrixT.mul(f));
    }

    // ArrayList<String> keys = new ArrayList<String>();
    // keys.addAll(((GFemElement) e).getCracksIntegrationPoints().keySet());
    // for (int i = 0; i < keys.size(); i++) {
    // IPoint3d pIni = null;
    // IPoint3d pFin = null;
    // if (((GFemElement)
    // e).getDiscontinuityType().equals("DiscontinuityByGFEM")) {
    // pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" +
    // DiscontinuityByGfem.ELM_FIRST_POINT);
    // pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" +
    // DiscontinuityByGfem.ELM_SECOND_POINT);
    // }
    // else if (((GFemElement)
    // e).getDiscontinuityType().equals("crackgrowthByGFEM")) {
    // pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" +
    // CrackGrowthByGfem.ELM_FIRST_POINT);
    // pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" +
    // CrackGrowthByGfem.ELM_SECOND_POINT);
    // }
    //
    // IVector crackOrientation = new IVector(new IPoint3d(pFin.getX() -
    // pIni.getX(), pFin.getY() - pIni.getY(), pFin.getZ() - pIni.getZ()));
    // double scale = 1.0 / crackOrientation.norm();
    // crackOrientation.scale(scale);
    //
    // // The transformation matrix of the global system (XYZ) to the crack
    // local
    // // system (normal x tangential).
    // int dominion = e.getAnalysisModel().getDominion();
    // IMatrix l = new IMatrix(dominion, dominion);
    // if (dominion == 2) {
    // double cos = crackOrientation.getElement(1);
    // double sin = -crackOrientation.getElement(0);
    // l.setElement(0, 0, cos);
    // l.setElement(0, 1, sin);
    // l.setElement(1, 0, -sin);
    // l.setElement(1, 1, cos);
    // } else {
    // throw new UnsupportedOperationException("Operation not supported");
    // }
    //
    // IMatrix lt = l.transpose3();
    //
    // //
    // ///////////////////////////////////////////////////////////////////////////////
    // System.out.print(" " + e.getLabel());
    // //
    // ///////////////////////////////////////////////////////////////////////////////
    // gns = ((GFemElement)
    // e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
    // while (gns.hasNext()) {
    // Degeneration degeneration = gns.next();
    // double[] naturalCoords =
    // degeneration.getRepresentation().getNaturalcoords().toDouble();
    // IVector crackOpening = ((GFemElement) e).getCrackOpening(naturalCoords,
    // keys.get(i), ((GFemElement) e).getDiscontinuityType());
    // Representation representation = degeneration.getRepresentation();
    // //
    // ////////////////////////////////////////////////////////////////////////////////////////
    // System.out.print(" " + degeneration.getLabel() + "=");
    // //
    // ////////////////////////////////////////////////////////////////////////////////////////
    // IVector tLocal =
    // representation.getCm().mountDualInternalVariableVector(crackOpening,
    // e.getAnalysisModel(), degeneration.getMaterial(),
    // representation.getConstitutiveVariables(),
    // representation.getPreviousVariables());
    // IVector tGlobal = lt.mul(tLocal);
    //
    // IMatrix localDerivates = ((EnrichedShape)
    // e.getShape()).getOriginalShape().getDerivedShapeFunction(naturalCoords,
    // cartesianNodalCoordsMatrix);
    // IVector shapeFunction = ((EnrichedShape)
    // e.getShape()).getOriginalShape().getShapeFunction(naturalCoords,
    // cartesianNodalCoordsMatrix);
    // IMatrix n =
    // e.getAnalysisModel().getStateVariablesOperator(localDerivates,
    // shapeFunction, cartesianNodalCoordsMatrix);
    //
    // IMatrix nCrack = new IMatrix(n.getNumRow(), numberOfDegreesOfFreedom);
    //
    // PointValues dofLabels;
    // int column = 0;
    // for (int j = 0; j < e.getIncidence().size(); j++) {
    // dofLabels =
    // e.getIncidence().get(j).getNode().getNodeValues(Node.DOF_LABELS);
    // int m = 0;
    // for (int k = 0; k < dofLabels.getSize(); k++) {
    // if (dofLabels.getStringPointValue(k).contains("-" + keys.get(i) + "-")) {
    // nCrack.setColumn(column, n.getColumn(dominion * j + m));
    // m++;
    // }
    // column++;
    // }
    // }
    //
    // IVector f = new IVector(numberOfDegreesOfFreedom);
    // nCrack.transpose();
    // f.mul(nCrack, tGlobal);
    // double weight = degeneration.getRepresentation().getWeight(); // Computes
    // the Jacobian transformation (detJ).
    // double integrationFactor =
    // analysisModel.getIntegrationFactor(shapeFunction,
    // cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
    // f.scale(weight * integrationFactor);
    // internalForce.add(f);
    // }
    // //
    // ////////////////////////////////////////////////////////////////////////////////////////
    // System.out.print("\n");
    // //
    // ////////////////////////////////////////////////////////////////////////////////////////
    // }

    return internalForce;
  }

  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getA(Element e) {
    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    while (le.hasNext()) {
      e = le.next();
      ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
      EnrichedShape shape = (EnrichedShape) e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
        IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);

        IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
        IMatrix massMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
        massMatrix.mulTransposeLeft(matrixN, matrixN);

        double rho = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
        double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double coeff = e.getElmCoefficient() * integrationFactor;
        massMatrix.setScale(rho * weight * jac * coeff);

        IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        massMatrix.mul(matrixT);
        matrixT.transpose();
        matrixT.mul(massMatrix);

        finalMassMatrix.add(matrixT);
      }
    }
    return (finalMassMatrix);
  }

  // @Override
  // public IMatrix getA(Element e) {
  // int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
  // IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom,
  // numberOfDegreesOfFreedom);
  // AnalysisModel analysisModel = e.getAnalysisModel();
  // NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
  // IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
  // IMatrix points = shape.getIntegrationPointsNaturalCoords();
  // IVector weights = shape.getIntegrationPointsWeights();
  //
  // for (int i = 0; i < weights.getSize(); i++) {
  // double weight = weights.getElement(i);
  // double[] naturalCoords = new double[points.getNumRow()];
  // points.getColumn(i, naturalCoords);
  // IVector shapeFunction = shape.getShapeFunction(naturalCoords,
  // cartesianNodalCoordsMatrix);
  // IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords,
  // cartesianNodalCoordsMatrix);
  // IMatrix matrixN =
  // analysisModel.getStateVariablesOperator(derivedShapeFunction,
  // shapeFunction, cartesianNodalCoordsMatrix);
  // //calculating the {N.transpose() * N} product
  // IMatrix massMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
  // massMatrix.mulTransposeLeft(matrixN, matrixN);
  // //rotating from local axis to global axis
  // IMatrix matrixT =
  // analysisModel.getTransformationMatrix(derivedShapeFunction,
  // cartesianNodalCoordsMatrix);
  // massMatrix.mul(matrixT);
  // matrixT.transpose();
  // matrixT.mul(massMatrix);
  // //scaling by integration factor, jacobian, rho and weight
  // double intFactor = analysisModel.getIntegrationFactor(shapeFunction,
  // cartesianNodalCoordsMatrix,
  // e.getDegenerations().get(0).getGeometricProperties());
  // double jac = analysisModel.getJacobianTransformation(derivedShapeFunction,
  // cartesianNodalCoordsMatrix);
  // double rho =
  // e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
  // matrixT.scale(intFactor * jac * rho * weight);
  // //adding to element's matrix
  // finalMassMatrix.add(matrixT);
  // }
  // return (finalMassMatrix);
  // }

  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getB(Element e) {
    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalDampingMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    while (le.hasNext()) {
      e = le.next();
      ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
      EnrichedShape shape = (EnrichedShape) e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e);
        IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e);

        IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
        IMatrix dampingMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
        dampingMatrix.mulTransposeLeft(matrixN, matrixN);

        double dampFactor = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DAMPING_FACTOR);
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
        double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        double coeff = e.getElmCoefficient() * integrationFactor;
        dampingMatrix.setScale(dampFactor * weight * jac * coeff);

        IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        dampingMatrix.mul(matrixT);
        matrixT.transpose();
        matrixT.mul(dampingMatrix);

        finalDampingMatrix.add(matrixT);
      }
    }
    return (finalDampingMatrix);
  }

//  /** Returns the matrix �d of the ZZ-BD error estimator. See "Efficient and
//  * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the
//  * Stable Generalized/Extended Finite Element Method", by Lins et al. (2019)
//  * 
//  * @author Gabriela Fonseca
//  * @param d
//  * @param element
//  * @param model
//  * @return matrix �d
//  */
// public IMatrix getAd(int d, GFemElement element, Model model) {
//
//   // Size of Ad: no separation in x and y
//   IMatrix finalMatrixAd = new IMatrix(element.getNumberOfDegreesOfFreedomError(), element.getNumberOfDegreesOfFreedomError());
//
//   GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();
//
//   IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
//
//   // Getting the incidence:
//   ArrayList<ElementNode> incidence = element.getIncidence();
//
//   int numberOfNodes = incidence.size();
//
//   // Auxiliary variables for the block-diagonal matrix
//   int nodePositionInAd = 0;
//   int aux = 0;
//
//   for (int contNode = 0; contNode < numberOfNodes; contNode++) {
//
//     Node node = incidence.get(contNode).getNode(); // current
//                                                    // node
//
//     // The cloud of the current node
//     ArrayList<Element> cloud = this.getNodeCloud(node, model);
//
//     for (Element cloudElement : cloud) { // integration over the cloud
//
//       // Getting the local elements (for the 3rd step of global-local
//       // analysis)
//
//       ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
//       while (le.hasNext()) {
//
//         GFemElement localCloudElement = le.next();
//
//         ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();
//
//         while (gns.hasNext()) { // Loop over the integration points
//
//           IMatrix auxAd = new IMatrix(element.getNumberOfDegreesOfFreedomError(), element.getNumberOfDegreesOfFreedomError());
//
//           Degeneration degeneration = gns.next();
//
//           // Natural coordinates in localCloudElement (son):
//           double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();
//
//           // Cartesian coordinates:
//           IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);
//
//           // Natural coordinates in cloudElement (father):
//           double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
//
//           // Shape Functions (PU) of cloudElement
//           IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cN); // cN
//                                                                                                                   // is
//                                                                                                                   // not
//                                                                                                                   // used
//
//           // Position of Node "node" in the incidence of "cloudElement":
//           int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(node);
//
//           // PU of the current node in the current gauss point:
//           double pU = shapePU.getElement(positionInCloudElement);
//
//           // Getting the branch functions:
//
//           ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);
//
//           ArrayList<Double> g = new ArrayList<Double>();
//           double g0 = 1.0;
//           g.add(g0);
//
//           double g1;
//           double g2;
//
//           if (enrichmentArray != null) {
//             for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++) {
//
//               if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {
//
//                 
//                 g1 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(d, cartesianCoords);
//                 g2 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(d, cartesianCoords);
//
//                 g.add(g1);
//                 g.add(g2);
//               }
//             }
//           }
//
//           // Positioning in Ad:
//           for (int n = 0; n < g.size(); n++) {
//             for (int m = 0; m < g.size(); m++) {
//
//               double a = pU * g.get(n) * g.get(m);
//
//               double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
//               double weight = degeneration.getRepresentation().getWeight();
//               double jac = analysisModel.getJacobianTransformation(
//                   localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
//                   localCloudElement.getLocalCartesianNodalCoordsMatrix());
//               if (element.isRedefined()) {
//                 jac = 1.0;
//               }
//               double coeff = element.getElmCoefficient();
//
//               a = a * weight * jac * integrationFactor * coeff;
//
//               auxAd.setElement(nodePositionInAd + n, nodePositionInAd + m, a);
//
//             }
//
//             aux = n;
//           }
//
//           finalMatrixAd.add(auxAd);
//         }
//       }
//     }
//
//     nodePositionInAd += (1 + aux); // Moving to the next block
//
//   }
//
//   return (finalMatrixAd);
// }
  
  /**
   * Returns the matrix �d of the ZZ-BD error estimator. See "Efficient and
   * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the
   * Stable Generalized/Extended Finite Element Method", by Lins et al. (2019)
   * 
   * @author Gabriela Fonseca
   * @param d
   * @param element
   * @param model
   * @return matrix �d
   */
  public IMatrix getAd(int d, Node node, Model model) {

    int numberOfDOFsError = node.getNumberOfDegreesOfFreedomErrorZZBD();

    // Size of Ad: no separation in x and y
    IMatrix finalBlockAd = new IMatrix(numberOfDOFsError, numberOfDOFsError);

    // Auxiliary variables for the block-diagonal matrix
    int nodePositionInAd = 0;
    int aux = 0;

    // The cloud of the current node
    ArrayList<Element> cloud = this.getNodeCloud(node, model);

    for (Element cloudElement : cloud) { // integration over the cloud

      // Getting the local elements (for the 3rd step of global-local
      // analysis)

      ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
      while (le.hasNext()) {

        GFemElement localCloudElement = le.next();

        ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();

        while (gns.hasNext()) { // Loop over the integration points

          IMatrix auxAd = new IMatrix(numberOfDOFsError, numberOfDOFsError);

          Degeneration degeneration = gns.next();

          // Natural coordinates in localCloudElement (son):
          double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();

          // Cartesian coordinates:
          IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);

          // Natural coordinates in cloudElement (father):
          double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();

          // Shape Functions (PU) of cloudElement
          IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cloudElement.getCartesianNodalCoordsMatrix()); // cN
                                                                                                                  // is
                                                                                                                  // not
                                                                                                                  // used

          // Position of Node "node" in the incidence of "cloudElement":
          int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(node);

          // PU of the current node in the current gauss point:
          double pU = shapePU.getElement(positionInCloudElement);

          // Getting the branch functions:

          ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);

          ArrayList<Double> g = new ArrayList<Double>();
          double g0 = 1.0;
          g.add(g0);

          double g1;
          double g2;

          if (enrichmentArray != null) {
            for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++) {

              if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {

                // corrigir para o novo g que retorna vetor
//                g1 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(d, cartesianCoords, node);
//                g2 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(d, cartesianCoords, node);

//                g.add(g1);
//                g.add(g2);
              }
            }
          }

          // Positioning in Ad:
          for (int n = 0; n < g.size(); n++) {
            for (int m = 0; m < g.size(); m++) {

              double a = pU * g.get(n) * g.get(m);

              //integration considering the localCloudElement:
              
              double integrationFactor = localCloudElement.getAnalysisModel().getIntegrationFactor(null, localCloudElement.getCartesianNodalCoordsMatrix(), degeneration.getGeometricProperties());
              double weight = degeneration.getRepresentation().getWeight();
              double jac = localCloudElement.getAnalysisModel().getJacobianTransformation(
                  localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
                  localCloudElement.getLocalCartesianNodalCoordsMatrix());
              if (localCloudElement.isRedefined()) {
                jac = 1.0;
              }
              double coeff = localCloudElement.getElmCoefficient();

              a = a * weight * jac * integrationFactor * coeff;

              auxAd.setElement( n,  m, a);

            }

          }

          finalBlockAd.add(auxAd);
        }
      }
    }


    return (finalBlockAd);
  }

//  /**
//   * Returns the matrix fd of the ZZ-BD error estimator. See "Efficient and
//   * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for the
//   * Stable Generalized/Extended Finite Element Method", by Lins et al. (2019)
//   * 
//   * @author Gabriela Fonseca
//   * @throws Exception
//   */
//  public IVector getFd(int d, GFemElement element, Model model) throws Exception {
//
//    // Size of Ad: no separation in x and y
//    IVector finalFdVector = new IVector(element.getNumberOfDegreesOfFreedomError());
//
//    GFemAnalysisModel analysisModel = (GFemAnalysisModel) element.getAnalysisModel();
//
//    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
//
//    // Getting the incidence:
//    ArrayList<ElementNode> incidence = element.getIncidence();
//
//    int numberOfNodes = incidence.size();
//
//    // Auxiliary variables for the block-diagonal matrix
//    int nodePositionInAd = 0;
//    int aux = 0;
//
//    for (int contNode = 0; contNode < numberOfNodes; contNode++) {
//
//      Node node = incidence.get(contNode).getNode(); // current node
//
//      ArrayList<Element> cloud = this.getNodeCloud(node, model);
//
//      for (Element cloudElement : cloud) { // integration over the cloud
//
//        // Getting the local elements (for the 3rd step of global-local
//        // analysis)
//
//        ListIterator<GFemElement> le = ((ArrayList<GFemElement>) cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
//        while (le.hasNext()) {
//
//          GFemElement localCloudElement = le.next();
//
//          ListIterator<Degeneration> gns = localCloudElement.getDegenerations().listIterator();
//
//          while (gns.hasNext()) { // Loop over the integration points
//
//            IVector auxFd = new IVector(element.getNumberOfDegreesOfFreedomError());
//
//            Degeneration degeneration = gns.next();
//
//            // Natural coordinates in localCloudElement (son):
//            double[] naturalCoordsSon = degeneration.getRepresentation().getNaturalcoords().toDouble();
//
//            // Cartesian coordinates:
//            IVector cartesianCoords = localCloudElement.getCartesianPointCoords(naturalCoordsSon);
//
//            // Natural coordinates in cloudElement (father):
//            double[] naturalCoordsFather = cloudElement.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
//
//            // Shape Functions (PU) of cloudElement
//            IVector shapePU = cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather, cN); // cN
//                                                                                                                    // is
//                                                                                                                    // not
//                                                                                                                    // used
//
//            // Position of Node "node" in the incidence of "cloudElement":
//            int positionInCloudElement = ((GFemElement) cloudElement).getIncidencePosition(node);
//
//            // PU of the current node in the current gauss point:
//            double pU = shapePU.getElement(positionInCloudElement);
//
//            // Stress component at the current gauss point: obtained in
//            // localCloudElement (the son)
//            IVector stresses = localCloudElement.getPointDualInternalVariables(naturalCoordsSon);
//
//            double sigma_d = stresses.getElement(d - 1);
//
//            // Getting the branch functions:
//
//            ArrayList<EnrichmentType> enrichmentArray = node.getArrayNodeValues(Node.ENRICHMENT_ERROR);
//
//            ArrayList<Double> g = new ArrayList<Double>();
//            double g0 = 1.0;
//            g.add(g0);
//
//            double g1;
//            double g2;
//
//            if (enrichmentArray != null) {
//              for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++) {
//
//                if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {
//
//                  g1 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(d, cartesianCoords);
//                  g2 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(d, cartesianCoords);
//
//                  g.add(g1);
//                  g.add(g2);
//                }
//              }
//            }
//            // Positioning in Fd:
//            for (int m = 0; m < g.size(); m++) {
//
//              double f = pU * sigma_d * g.get(m);
//
//              double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
//              double weight = degeneration.getRepresentation().getWeight();
//              double jac = analysisModel.getJacobianTransformation(
//                  localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon, localCloudElement.getLocalCartesianNodalCoordsMatrix()),
//                  localCloudElement.getLocalCartesianNodalCoordsMatrix());
//              if (element.isRedefined()) {
//                jac = 1.0;
//              }
//              double coeff = element.getElmCoefficient();
//
//              f = f * weight * jac * integrationFactor * coeff;
//
//              auxFd.setElement(nodePositionInAd + m, f);
//
//              aux = m;
//            }
//
//            finalFdVector.add(auxFd);
//          }
//        }
//      }
//
//      nodePositionInAd += (1 + aux); // Moving to the next block
//
//    }
//
//    return (finalFdVector);
//  }

  /**
   * Given a model and a node, returns the node cloud (all the elements that
   * contain this node).
   * 
   * @author Humberto Monteiro
   * @param node Some node.
   * @param model A model.
   * @return A list with the cloud elements.
   */
  public ArrayList<Element> getNodeCloud(Node node, Model model) {
    ArrayList<Element> cloud = new ArrayList<Element>();

    for (Element element : model.getElementsList()) {
      for (ElementNode elementNode : element.getIncidence()) {
        // Comparing the node coordinates instead of the labels
        IPoint3d nodeCoords = elementNode.getNode().getPoint();
        if (node.getPoint().equals(nodeCoords)) {
          cloud.add(element);

        }
      }
    }
    return cloud;
  }

  @Override
  public IMatrix getIncrementalA(Element e) {
    return null;
  }

  @Override
  public IMatrix getIncrementalB(Element e) {
    return null;
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    return null;
  }

  @Override
  public IMatrix getTotalA(Element e) {
    return null;
  }

  @Override
  public IMatrix getTotalB(Element e) {
    return null;
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof KirchhoffPlate || am instanceof ReissnerMindlinPlate || am instanceof TimoshenkoSpaceFrame
        || am instanceof EulerSpaceFrame || am instanceof Solid) {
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

  @Override
  @SuppressWarnings("unchecked")
  // Cauchy com kappa definido pelo usuário /GMF
  public IVector getRpmCauchy(Element e) {

    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());

    while (le.hasNext()) {

      e = le.next();

      // add Point Equivalent Node Values
      if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
        Iterator<PointValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          PointValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }

      // add Line Equivalent Node Values
      if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }

      // add Line Equivalent Node Values for Global Local solution
      if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
        // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
        // e.getElementValues("BOUNDARY_INFORMATION");
        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
        e1.add(equivalenteNodalValues.getCauchyIntegral());
      }

      // add Area Equivalent Node Values
      if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }

      // add Volume Equivalent Node Values
      if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
        ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
        Iterator<ElementValue> it = dualVariables.iterator();
        while (it.hasNext()) {
          ElementValue el = it.next();
          EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
          // if (((GFemElement)
          // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
          // }
          e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
        }
      }
    }
    return e1;
  }

}