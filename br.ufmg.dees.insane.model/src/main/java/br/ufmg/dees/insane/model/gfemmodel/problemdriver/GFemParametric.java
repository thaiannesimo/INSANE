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
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CrackingConstModel;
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
import br.ufmg.dees.insane.model.femmodel.problemdriver.SolidMech;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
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
 * @author Felicio Barros, Phillipe Alves, Roque Pitangueira, Samuel Silva Penna
 * @since October 2010, last modified March 2021
 */
public class GFemParametric extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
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
      EnrichedShape shape = (EnrichedShape) aux.getShape();
      IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
        final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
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
        if (e instanceof GFemElementDiscreteCrack) {
          if (((GFemElementDiscreteCrack) e).isRedefined()) {
            jac = 1.0;
          }
        }
        double coeff = aux.getElmCoefficient();
        stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
        IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        stiffnessMatrix.mul(matrixT);
        matrixT.transpose();
        matrixT.mul(stiffnessMatrix);
        finalStiffnessMatrix.add(matrixT);
      }

      // Teste

      ArrayList<String> keys = new ArrayList<String>();
      keys.addAll(((GFemElementDiscreteCrack) e).getCracksIntegrationPoints().keySet());
      for (int i = 0; i < keys.size(); i++) {
        IPoint3d pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
        IPoint3d pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

        int dominion = e.getAnalysisModel().getDominion();

        IMatrix l = DiscontinuityByGfem.getLocalCrackMatrixTransformation(pIni, pFin, dominion);

        IMatrix lt = l.transpose3();

        gns = ((GFemElementDiscreteCrack) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
        while (gns.hasNext()) {
          Degeneration degeneration = gns.next();
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IVector crackOpening = ((GFemElementDiscreteCrack) e).getCrackOpening(naturalCoords, keys.get(i));
          Representation representation = degeneration.getRepresentation();
//          IMatrix tLocal = ((CohesiveCrackConstModel) representation.getCm()).mountC(crackOpening, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
          IMatrix tLocal = ((CrackingConstModel) representation.getCm()).mountC(crackOpening, e.getAnalysisModel(), degeneration.getMaterial(), representation.getConstitutiveVariables());
          IMatrix tGlobal = lt.mul2(tLocal).mul2(l);

          IVector shapeFunction = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

          IMatrix nCrack = ((GFemElementDiscreteCrack) e).getStatesVariablesOperatorOnCrack(naturalCoords, keys.get(i));

          IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
          IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, tGlobal.getNumCol());
          k1.mulTransposeLeft(nCrack, tGlobal);
          stiffnessMatrix.mul(k1, nCrack);
          double weight = degeneration.getRepresentation().getWeight(); // Computes
                                                                        // the
                                                                        // Jacobian
                                                                        // transformation
                                                                        // (detJ).
          double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
          stiffnessMatrix.setScale(weight * integrationFactor);
          finalStiffnessMatrix.add(stiffnessMatrix);
        }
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

  @Override
  @SuppressWarnings("unchecked")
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
      if (e instanceof GFemElementDiscreteCrack) {
        if (((GFemElementDiscreteCrack) e).isRedefined()) {
          jac = 1.0;
        }
      }
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixT.transpose();
      internalForce.add(matrixT.mul(f));
    }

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

}