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
import br.ufmg.dees.insane.analysismodel.GFemPlaneStrain;
import br.ufmg.dees.insane.analysismodel.KirchhoffPlate;
import br.ufmg.dees.insane.analysismodel.Line;
import br.ufmg.dees.insane.analysismodel.Plane;
import br.ufmg.dees.insane.analysismodel.PlaneStrain;
import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.analysismodel.PolarPlane;
import br.ufmg.dees.insane.analysismodel.ReissnerMindlinPlate;
import br.ufmg.dees.insane.analysismodel.Solid;
import br.ufmg.dees.insane.analysismodel.TimoshenkoSpaceFrame;
import br.ufmg.dees.insane.geometry.computationalgeometry.ComputationalGeometry;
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
import br.ufmg.dees.insane.model.femmodel.node.ElementLine;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.problemdriver.SolidMech;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.NewLefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.BranchFunctionsEnrichment;
import br.ufmg.dees.insane.model.gfemmodel.enrichmenttype.EnrichmentType;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.model.GFemModel;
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

  // @Override
  // @SuppressWarnings("unchecked")
  // public IMatrix getCpm(Element e) throws Exception {
  //
  // ListIterator<Element> le = ((ArrayList<Element>)
  // e.getElementValues("LOCAL_ELEMENTS")).listIterator();
  //
  // int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
  // IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom,
  // numberOfDegreesOfFreedom);
  //
  // while (le.hasNext()) {
  //
  // e = le.next();
  //
  // // add Point Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<PointValue> dualVariables = (ArrayList<PointValue>)
  // e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  // Iterator<PointValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // PointValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // PointEquivalentNodalGeneralValue(e, el);
  // finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
  // }
  // }
  //
  // // add Line Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // LineEquivalentNodalGeneralValue(e, el);
  // finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
  // }
  // }
  // // Removed in 01-2021 GMF
  // // add Line Equivalent Node Values for Global Local solution
  // if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) &&
  // !(((GFemElement) e).isStep3())) {
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // LineEquivalentNodalGeneralValue(e, null);
  // finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPmFromElement());
  // }
  //
  // // add Area Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // AreaEquivalentNodalGeneralValue(e, el);
  // finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
  // }
  // }
  //
  // // add Volume Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // VolumeEquivalentNodalGeneralValue(e, el);
  // finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
  // }
  // }
  // }
  // return finalStiffnessMatrixPm;
  // }

  /**
   * Returns the stiffness matrix related to the boundary conditions from the
   * global model in global-local analysis.
   * 
   * @author Gabriela Fonseca in 01/2021, based on the previous method by
   *         Phillipe Daniel Alves.
   * @param e The local element
   */
  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getCpmCauchy(Element e) throws Exception {

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
    finalStiffnessMatrixPm.add(equivalenteNodalValues.getCpmCauchy());

    return finalStiffnessMatrixPm;
  }

  @Override
  @SuppressWarnings("unchecked")
  public IVector getE(Element e) {
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());

    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();

    while (le.hasNext()) {

      e = le.next();

      if (e.elementValuesContainsKey("Teste")) {

        if ((Boolean) e.getElementValues("Teste") == true) {
          e1 = new IVector(1);

          if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
            ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
            Iterator<ElementLoad> it = dualVariables.iterator();
            while (it.hasNext()) {
              ElementLoad el = it.next();
              EquivalentNodalValue equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

              // Global enriquecido:
              e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues2DualEnriched());

              // GFEM:
              // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues2());
            }
          }
        }

        // teste = false
        else {
          // add Point Equivalent Node Values
          if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
            ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
            Iterator<PointLoad> it = dualVariables.iterator();
            while (it.hasNext()) {
              PointLoad el = it.next();
              EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
              e1.add(equivalenteNodalValues.getEquivalentNodalValues());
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
            }
          }

          // add Line Equivalent Node Values for Global Elements
          if (((GFemElement) e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
          }

          // add Area Equivalent Node Values
          if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
            ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
            Iterator<ElementLoad> it = dualVariables.iterator();
            while (it.hasNext()) {
              ElementLoad el = it.next();
              EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
              e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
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
            }
          }
        }

      } else {

        // sem a chave teste

        // add Point Equivalent Node Values
        if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
          ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
          Iterator<PointLoad> it = dualVariables.iterator();
          while (it.hasNext()) {
            PointLoad el = it.next();
            EquivalentNodalValue equivalenteNodalValues = new PointEquivalentNodalValue(e, el);
            e1.add(equivalenteNodalValues.getEquivalentNodalValues());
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
          }
        }

        // add Line Equivalent Node Values for Global Elements
        if (((GFemElement) e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
        }

        // add Area Equivalent Node Values
        if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
          ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
          Iterator<ElementLoad> it = dualVariables.iterator();
          while (it.hasNext()) {
            ElementLoad el = it.next();
            EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
            e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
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
          }
        }
      }
    }
    return e1;
  }

  // @Override
  // @SuppressWarnings("unchecked")
  // public IVector getRpm(Element elm) {
  //
  // ListIterator<Element> le = ((ArrayList<Element>)
  // elm.getElementValues("LOCAL_ELEMENTS")).listIterator();
  // IVector e1 = new IVector(elm.getNumberOfDegreesOfFreedom());
  //
  // while (le.hasNext()) {
  //
  // Element e = le.next();
  //
  // // add Point Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<PointValue> dualVariables = (ArrayList<PointValue>)
  // e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
  // Iterator<PointValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // PointValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // PointEquivalentNodalGeneralValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  //
  // // add Line Equivalent Node Values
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
  // // Removed in 01-2021 GMF
  //
  // // // add Line Equivalent Node Values for Global Local solution
  // // if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) &&
  // // !(((GFemElement) e).isStep3())) {
  // // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // // LineEquivalentNodalGeneralValue(e, null);
  // //
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
  // // }
  //
  // // add Area Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // AreaEquivalentNodalGeneralValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  //
  // // add Volume Equivalent Node Values
  // if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
  // ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>)
  // e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
  // Iterator<ElementValue> it = dualVariables.iterator();
  // while (it.hasNext()) {
  // ElementValue el = it.next();
  // EquivalentNodalGeneralValue equivalenteNodalValues = new
  // VolumeEquivalentNodalGeneralValue(e, el);
  // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
  // }
  // }
  // }
  // return e1;
  // }

  /**
   * Returns the Mt matrix for kappa calculation in global-local analysis
   * 
   * @author Lais Benevides, modified by Gabriela Fonseca
   */
  @SuppressWarnings("unchecked")
  public IMatrix getKappaCalculation(Element e) {

    EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
    IMatrix e1 = equivalenteNodalValues.getMtKappaCalculation();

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

  // /** Returns the matrix �d of the ZZ-BD error estimator. See "Efficient
  // and
  // * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for
  // the
  // * Stable Generalized/Extended Finite Element Method", by Lins et al. (2019)
  // *
  // * @author Gabriela Fonseca
  // * @param d
  // * @param element
  // * @param model
  // * @return matrix �d
  // */
  // public IMatrix getAd(int d, GFemElement element, Model model) {
  //
  // // Size of Ad: no separation in x and y
  // IMatrix finalMatrixAd = new
  // IMatrix(element.getNumberOfDegreesOfFreedomError(),
  // element.getNumberOfDegreesOfFreedomError());
  //
  // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
  // element.getAnalysisModel();
  //
  // IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
  //
  // // Getting the incidence:
  // ArrayList<ElementNode> incidence = element.getIncidence();
  //
  // int numberOfNodes = incidence.size();
  //
  // // Auxiliary variables for the block-diagonal matrix
  // int nodePositionInAd = 0;
  // int aux = 0;
  //
  // for (int contNode = 0; contNode < numberOfNodes; contNode++) {
  //
  // Node node = incidence.get(contNode).getNode(); // current
  // // node
  //
  // // The cloud of the current node
  // ArrayList<Element> cloud = this.getNodeCloud(node, model);
  //
  // for (Element cloudElement : cloud) { // integration over the cloud
  //
  // // Getting the local elements (for the 3rd step of global-local
  // // analysis)
  //
  // ListIterator<GFemElement> le = ((ArrayList<GFemElement>)
  // cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
  // while (le.hasNext()) {
  //
  // GFemElement localCloudElement = le.next();
  //
  // ListIterator<Degeneration> gns =
  // localCloudElement.getDegenerations().listIterator();
  //
  // while (gns.hasNext()) { // Loop over the integration points
  //
  // IMatrix auxAd = new IMatrix(element.getNumberOfDegreesOfFreedomError(),
  // element.getNumberOfDegreesOfFreedomError());
  //
  // Degeneration degeneration = gns.next();
  //
  // // Natural coordinates in localCloudElement (son):
  // double[] naturalCoordsSon =
  // degeneration.getRepresentation().getNaturalcoords().toDouble();
  //
  // // Cartesian coordinates:
  // IVector cartesianCoords =
  // localCloudElement.getCartesianPointCoords(naturalCoordsSon);
  //
  // // Natural coordinates in cloudElement (father):
  // double[] naturalCoordsFather = cloudElement.getNaturalCoords(new
  // IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1),
  // cartesianCoords.getElement(2))).getCoords();
  //
  // // Shape Functions (PU) of cloudElement
  // IVector shapePU =
  // cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather,
  // cN); // cN
  // // is
  // // not
  // // used
  //
  // // Position of Node "node" in the incidence of "cloudElement":
  // int positionInCloudElement = ((GFemElement)
  // cloudElement).getIncidencePosition(node);
  //
  // // PU of the current node in the current gauss point:
  // double pU = shapePU.getElement(positionInCloudElement);
  //
  // // Getting the branch functions:
  //
  // ArrayList<EnrichmentType> enrichmentArray =
  // node.getArrayNodeValues(Node.ENRICHMENT_ERROR);
  //
  // ArrayList<Double> g = new ArrayList<Double>();
  // double g0 = 1.0;
  // g.add(g0);
  //
  // double g1;
  // double g2;
  //
  // if (enrichmentArray != null) {
  // for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++)
  // {
  //
  // if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {
  //
  //
  // g1 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(d,
  // cartesianCoords);
  // g2 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(d,
  // cartesianCoords);
  //
  // g.add(g1);
  // g.add(g2);
  // }
  // }
  // }
  //
  // // Positioning in Ad:
  // for (int n = 0; n < g.size(); n++) {
  // for (int m = 0; m < g.size(); m++) {
  //
  // double a = pU * g.get(n) * g.get(m);
  //
  // double integrationFactor = analysisModel.getIntegrationFactor(null, cN,
  // degeneration.getGeometricProperties());
  // double weight = degeneration.getRepresentation().getWeight();
  // double jac = analysisModel.getJacobianTransformation(
  // localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon,
  // localCloudElement.getLocalCartesianNodalCoordsMatrix()),
  // localCloudElement.getLocalCartesianNodalCoordsMatrix());
  // if (element.isRedefined()) {
  // jac = 1.0;
  // }
  // double coeff = element.getElmCoefficient();
  //
  // a = a * weight * jac * integrationFactor * coeff;
  //
  // auxAd.setElement(nodePositionInAd + n, nodePositionInAd + m, a);
  //
  // }
  //
  // aux = n;
  // }
  //
  // finalMatrixAd.add(auxAd);
  // }
  // }
  // }
  //
  // nodePositionInAd += (1 + aux); // Moving to the next block
  //
  // }
  //
  // return (finalMatrixAd);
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
                // g1 = ((BranchFunctionsEnrichment)
                // enrichmentArray.get(contEnrich)).getG1(d, cartesianCoords,
                // node);
                // g2 = ((BranchFunctionsEnrichment)
                // enrichmentArray.get(contEnrich)).getG2(d, cartesianCoords,
                // node);

                // g.add(g1);
                // g.add(g2);
              }
            }
          }

          // Positioning in Ad:
          for (int n = 0; n < g.size(); n++) {
            for (int m = 0; m < g.size(); m++) {

              double a = pU * g.get(n) * g.get(m);

              // integration considering the localCloudElement:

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

              auxAd.setElement(n, m, a);

            }

          }

          finalBlockAd.add(auxAd);
        }
      }
    }

    return (finalBlockAd);
  }

  // /**
  // * Returns the matrix fd of the ZZ-BD error estimator. See "Efficient and
  // * Accurate Stress Recovery Procedure and A-Posteriori Error Estimator for
  // the
  // * Stable Generalized/Extended Finite Element Method", by Lins et al. (2019)
  // *
  // * @author Gabriela Fonseca
  // * @throws Exception
  // */
  // public IVector getFd(int d, GFemElement element, Model model) throws
  // Exception {
  //
  // // Size of Ad: no separation in x and y
  // IVector finalFdVector = new
  // IVector(element.getNumberOfDegreesOfFreedomError());
  //
  // GFemAnalysisModel analysisModel = (GFemAnalysisModel)
  // element.getAnalysisModel();
  //
  // IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();
  //
  // // Getting the incidence:
  // ArrayList<ElementNode> incidence = element.getIncidence();
  //
  // int numberOfNodes = incidence.size();
  //
  // // Auxiliary variables for the block-diagonal matrix
  // int nodePositionInAd = 0;
  // int aux = 0;
  //
  // for (int contNode = 0; contNode < numberOfNodes; contNode++) {
  //
  // Node node = incidence.get(contNode).getNode(); // current node
  //
  // ArrayList<Element> cloud = this.getNodeCloud(node, model);
  //
  // for (Element cloudElement : cloud) { // integration over the cloud
  //
  // // Getting the local elements (for the 3rd step of global-local
  // // analysis)
  //
  // ListIterator<GFemElement> le = ((ArrayList<GFemElement>)
  // cloudElement.getElementValues("LOCAL_ELEMENTS")).listIterator();
  // while (le.hasNext()) {
  //
  // GFemElement localCloudElement = le.next();
  //
  // ListIterator<Degeneration> gns =
  // localCloudElement.getDegenerations().listIterator();
  //
  // while (gns.hasNext()) { // Loop over the integration points
  //
  // IVector auxFd = new IVector(element.getNumberOfDegreesOfFreedomError());
  //
  // Degeneration degeneration = gns.next();
  //
  // // Natural coordinates in localCloudElement (son):
  // double[] naturalCoordsSon =
  // degeneration.getRepresentation().getNaturalcoords().toDouble();
  //
  // // Cartesian coordinates:
  // IVector cartesianCoords =
  // localCloudElement.getCartesianPointCoords(naturalCoordsSon);
  //
  // // Natural coordinates in cloudElement (father):
  // double[] naturalCoordsFather = cloudElement.getNaturalCoords(new
  // IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1),
  // cartesianCoords.getElement(2))).getCoords();
  //
  // // Shape Functions (PU) of cloudElement
  // IVector shapePU =
  // cloudElement.getShape().getOriginalShape().getShapeFunction(naturalCoordsFather,
  // cN); // cN
  // // is
  // // not
  // // used
  //
  // // Position of Node "node" in the incidence of "cloudElement":
  // int positionInCloudElement = ((GFemElement)
  // cloudElement).getIncidencePosition(node);
  //
  // // PU of the current node in the current gauss point:
  // double pU = shapePU.getElement(positionInCloudElement);
  //
  // // Stress component at the current gauss point: obtained in
  // // localCloudElement (the son)
  // IVector stresses =
  // localCloudElement.getPointDualInternalVariables(naturalCoordsSon);
  //
  // double sigma_d = stresses.getElement(d - 1);
  //
  // // Getting the branch functions:
  //
  // ArrayList<EnrichmentType> enrichmentArray =
  // node.getArrayNodeValues(Node.ENRICHMENT_ERROR);
  //
  // ArrayList<Double> g = new ArrayList<Double>();
  // double g0 = 1.0;
  // g.add(g0);
  //
  // double g1;
  // double g2;
  //
  // if (enrichmentArray != null) {
  // for (int contEnrich = 0; contEnrich < enrichmentArray.size(); contEnrich++)
  // {
  //
  // if (enrichmentArray.get(contEnrich) instanceof BranchFunctionsEnrichment) {
  //
  // g1 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG1(d,
  // cartesianCoords);
  // g2 = ((BranchFunctionsEnrichment) enrichmentArray.get(contEnrich)).getG2(d,
  // cartesianCoords);
  //
  // g.add(g1);
  // g.add(g2);
  // }
  // }
  // }
  // // Positioning in Fd:
  // for (int m = 0; m < g.size(); m++) {
  //
  // double f = pU * sigma_d * g.get(m);
  //
  // double integrationFactor = analysisModel.getIntegrationFactor(null, cN,
  // degeneration.getGeometricProperties());
  // double weight = degeneration.getRepresentation().getWeight();
  // double jac = analysisModel.getJacobianTransformation(
  // localCloudElement.getShape().getOriginalShape().getDerivedShapeFunction(naturalCoordsSon,
  // localCloudElement.getLocalCartesianNodalCoordsMatrix()),
  // localCloudElement.getLocalCartesianNodalCoordsMatrix());
  // if (element.isRedefined()) {
  // jac = 1.0;
  // }
  // double coeff = element.getElmCoefficient();
  //
  // f = f * weight * jac * integrationFactor * coeff;
  //
  // auxFd.setElement(nodePositionInAd + m, f);
  //
  // aux = m;
  // }
  //
  // finalFdVector.add(auxFd);
  // }
  // }
  // }
  //
  // nodePositionInAd += (1 + aux); // Moving to the next block
  //
  // }
  //
  // return (finalFdVector);
  // }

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

  /**
   * Returns the equivalent nodal forces related to the boundary conditions from
   * the global model in global-local analysis.
   * 
   * @author Gabriela Fonseca in 01/2021, based on the previous method by
   *         Phillipe Daniel Alves.
   * @parame e The local element
   * @return A Vector of equivalent nodal forces
   */
  @Override
  @SuppressWarnings("unchecked")

  public IVector getRpmCauchy(Element e) {

    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());

    EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
    e1.add(equivalenteNodalValues.getRpmCauchy());

    return e1;
  }

  public IVector getRpmCauchy2(Element e) {

    IVector e1 = new IVector(1);

    EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, null);
    e1 = equivalenteNodalValues.getRpmCauchy2();

    return e1;
  }

  @Override
  public IVector getRpm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  // GMF BEGIN
  /**
   * Returns the element's E vector used in the dual problem (goal oriented
   * error estimation).
   * 
   * @author Gabriela Fonseca
   */
  public IVector getEDualProblem(Element element, int fractureMode) {

    IVector feq = new IVector(element.getNumberOfDegreesOfFreedom());
    feq.zero();

    ListIterator<Element> le = ((ArrayList<Element>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {

      Element localElement = le.next();
      ListIterator<Degeneration> gns = localElement.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) localElement.getAnalysisModel();
      // EnrichedShape shape = (EnrichedShape) element.getShape();
      Shape shapeSon = localElement.getShape();

      IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();

      // Loop over integration points:
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) The terms from the auxiliary field:
        IVector auxEpslonState2 = this.getAuxEpslonState2(localElement, naturalCoords, fractureMode); // eps_11;
        // eps_22;
        // eps_12
        IVector auxStressState2 = this.getAuxStressState2(localElement, naturalCoords, fractureMode);// sig_11;
        // sig_22;
        // sig_12
        IMatrix auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(localElement, naturalCoords, fractureMode); // [u,x1
        // u,x2];
        // [v,x1
        // v,x2]

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(localElement, degeneration); // q,x1;
        // q,x2

        IVector aux1 = new IVector(3);

        aux1.setElement(0, auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(0));
        aux1.setElement(1, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(1));
        aux1.setElement(2, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(0) + auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(1));

        IVector aux2 = new IVector(3);

        aux2.setElement(0, -1.0 * auxEpslonState2.getElement(0) * dqCrackTipSystem.getElement(0));
        aux2.setElement(1, -1.0 * auxEpslonState2.getElement(1) * dqCrackTipSystem.getElement(0));
        aux2.setElement(2, -2.0 * auxEpslonState2.getElement(2) * dqCrackTipSystem.getElement(0));

        IVector eps_zero = aux1.add2(aux2);

        IVector b = new IVector(2);

        b.setElement(0, auxStressState2.getElement(0) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(2) * dqCrackTipSystem.getElement(1));
        b.setElement(1, auxStressState2.getElement(2) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(1) * dqCrackTipSystem.getElement(1));

        // 2) The terms from the shape functions:

        // 2-a) (DB)^T
        IMatrix dBTransposed = this.getDbTransposed(localElement, naturalCoords, degeneration);

        // 2-b) LN
        IMatrix lNtransp = this.getlN(localElement, degeneration);
        lNtransp.transpose();

        // 3) Multiplying the terms from the auxiliary field and the shape
        // functions:

        IVector e1 = dBTransposed.mul(eps_zero);

        IVector e2 = lNtransp.mul(b);

        IVector e = e1.add2(e2);

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cN);
        if (localElement.isRedefined()) {
          jac = 1.0;
        }
        double coeff = localElement.getElmCoefficient();

        // Computing vector e in the current integration point:
        e.scale(weight * jac * integrationFactor * coeff);

        // E*/2:

        double e_modified = this.getElasticModule(localElement);
        e.scale(e_modified / 2.0);

        feq.add(e);

      }
    }

    return feq;
  }

  public IMatrix getDbTransposed(Element localElement, double[] naturalCoords, Degeneration degeneration) {

    IMatrix cN = null;
    Element globalElement = null;

    if (((GFemElement) localElement).isStep3()) {
      globalElement = (Element) ((GFemElement) localElement).getElementValues(GFemElement.GLOBAL_ELEMENT);
      cN = localElement.getLocalCartesianNodalCoordsMatrix();
    } else {
      cN = localElement.getLocalCartesianNodalCoordsMatrix();
      globalElement = localElement;
    }

    IMatrix dG = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(naturalCoords, localElement);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) globalElement).getElementValues(GFemElement.CRACK);

    double theta = crack.getLastTheta0();

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    IMatrix rotatedDg = new IMatrix(dG.getNumRow(), dG.getNumCol());
    IMatrix rotatedMatrixB = new IMatrix(4, dG.getNumCol() * 2);
    for (int i = 0; i < dG.getNumCol(); i++) {

      double duDx = dG.getElement(0, i);
      double dvDx = dG.getElement(1, i);
      double duDy = dG.getElement(2, i);
      double dvDy = dG.getElement(3, i);

      IVector nU = new IVector(2);
      nU.setElement(0, duDx);
      nU.setElement(1, duDy);

      IVector nV = new IVector(2);
      nV.setElement(0, dvDx);
      nV.setElement(1, dvDy);

      IVector nUrot = rotationMatrix.mul(nU);
      IVector nVrot = rotationMatrix.mul(nV);

      rotatedDg.setElement(0, i, nUrot.getElement(0));
      rotatedDg.setElement(1, i, nVrot.getElement(0));
      rotatedDg.setElement(2, i, nUrot.getElement(1));
      rotatedDg.setElement(3, i, nVrot.getElement(1));

    }

    IMatrix secondDerivedShapeFunction = localElement.getShape().getSecondDerivedShapeFunction(naturalCoords, cN);
    IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(naturalCoords, localElement);
    // só usa dG e o número de colunas de cN:
    rotatedMatrixB = ((GFemAnalysisModel) localElement.getAnalysisModel()).getInternalVariablesOperator(rotatedDg, secondDerivedShapeFunction, shapeFunction, cN);
    rotatedMatrixB = localElement.getDegenerations().get(0).internalVariableOperatorModifier(rotatedMatrixB);

    // -------------------------------------------

    IMatrix matrixD = null;
    try {
      matrixD = degeneration.mountC();
    } catch (Exception e3) {
      // TODO Auto-generated catch block
      e3.printStackTrace();
    }
    IMatrix dB = new IMatrix(matrixD.getNumRow(), rotatedMatrixB.getNumCol());
    dB.mul(matrixD, rotatedMatrixB);

    IMatrix rotationMatrix2 = new IMatrix(2 * dG.getNumCol(), 2 * dG.getNumCol());
    for (int i = 0; i < dG.getNumCol(); i++) {
      rotationMatrix2.setElement(2 * i, 2 * i, Math.cos(theta));
      rotationMatrix2.setElement(2 * i, 2 * i + 1, Math.sin(theta));
      rotationMatrix2.setElement(2 * i + 1, 2 * i, -Math.sin(theta));
      rotationMatrix2.setElement(2 * i + 1, 2 * i + 1, Math.cos(theta));
    }

    dB.mul(rotationMatrix2);
    dB.transpose();

    return dB;
  }

  public double getKi(Element element, int fractureMode) {
    double kI = 0.0;

    ListIterator<Element> le = ((ArrayList<Element>) element.getElementValues("LOCAL_ELEMENTS")).listIterator();
    while (le.hasNext()) {
      Element localElement = le.next();
      ListIterator<Degeneration> gns = localElement.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) localElement.getAnalysisModel();
      // EnrichedShape shape = (EnrichedShape) element.getShape();
      EnrichedShape shapeSon = (EnrichedShape) localElement.getShape();

      IMatrix cN = localElement.getLocalCartesianNodalCoordsMatrix();

      // Loop over integration points:
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

        // 1) The terms from the auxiliary field:
        IVector auxEpslonState2 = this.getAuxEpslonState2(localElement, naturalCoords, fractureMode); // eps_11;
        // eps_22;
        // eps_12
        IVector auxStressState2 = this.getAuxStressState2(localElement, naturalCoords, fractureMode);// sig_11;
        // sig_22;
        // sig_12
        IMatrix auxGradDisplacementsState2 = this.getAuxGradDisplacementsState2(localElement, naturalCoords, fractureMode); // [u,x1
        // u,x2];
        // [v,x1
        // v,x2]

        // Derivatives of weight function q
        IVector dqCrackTipSystem = this.getdQ(localElement, degeneration); // q,x1;
        // q,x2

        IVector aux1 = new IVector(3);

        aux1.setElement(0, auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(0));
        aux1.setElement(1, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(1));
        aux1.setElement(2, auxGradDisplacementsState2.getElement(1, 0) * dqCrackTipSystem.getElement(0) + auxGradDisplacementsState2.getElement(0, 0) * dqCrackTipSystem.getElement(1));

        IVector aux2 = new IVector(3);

        aux2.setElement(0, -1.0 * auxEpslonState2.getElement(0) * dqCrackTipSystem.getElement(0));
        aux2.setElement(1, -1.0 * auxEpslonState2.getElement(1) * dqCrackTipSystem.getElement(0));
        aux2.setElement(2, -2.0 * auxEpslonState2.getElement(2) * dqCrackTipSystem.getElement(0));

        IVector eps_zero = aux1.add2(aux2);

        IVector b = new IVector(2);

        b.setElement(0, auxStressState2.getElement(0) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(2) * dqCrackTipSystem.getElement(1));
        b.setElement(1, auxStressState2.getElement(2) * dqCrackTipSystem.getElement(0) + auxStressState2.getElement(1) * dqCrackTipSystem.getElement(1));

        // 2) The terms from the shape functions:

        // 2-a) (DB)^T

        IMatrix matrixB;
        IMatrix derivedShapeFunction = ((EnrichedShape) localElement.getShape()).getDerivedShapeFunction(naturalCoords, localElement);
        IMatrix secondDerivedShapeFunction = localElement.getShape().getSecondDerivedShapeFunction(naturalCoords, cN);
        IMatrix shapeFunction = ((EnrichedShape) localElement.getShape()).getShapeFunction(naturalCoords, localElement);
        matrixB = ((GFemAnalysisModel) localElement.getAnalysisModel()).getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cN);
        matrixB = localElement.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);

        IMatrix matrixD = null;
        try {
          matrixD = degeneration.mountC();
        } catch (Exception e3) {
          // TODO Auto-generated catch block
          e3.printStackTrace();
        }
        IMatrix BTranspD = new IMatrix(matrixB.getNumCol(), matrixD.getNumCol());
        BTranspD.mulTransposeLeft(matrixB, matrixD);
        // dBTransp.mul(matrixC, matrixB);
        // dBTransp.transpose();

        // 2-b) LN

        // IMatrix lNtransp = this.getlN(matrixB);

        IMatrix lNtransp2 = this.getlN(localElement, degeneration);

        lNtransp2.transpose();

        // 3) Multiplying the terms from the auxiliary field and the shape
        // functions:

        IVector e1 = BTranspD.mul(eps_zero);

        IVector e2 = lNtransp2.mul(b);

        IVector e = e1.add2(e2);

        IVector displ = new IVector(element.getStateVariables());
        double k = e.dot(displ);

        double integrationFactor = analysisModel.getIntegrationFactor(null, cN, degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        IMatrix originalDerivedShapeFunction = shapeSon.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);
        double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cN);
        if (localElement.isRedefined()) {
          jac = 1.0;
        }
        double coeff = localElement.getElmCoefficient();

        // Computing vector e in the current integration point:
        k = k * weight * jac * integrationFactor * coeff;

        // E*/2:

        double e_modified = this.getElasticModule(localElement);
        k = k * (e_modified / 2.0);

        kI += k;

      }
    }

    return kI;

  }

  public double getElasticModule(Element localElement) {

    double e_modified = 0.0;

    double e = (double) ((GFemElement) localElement).getElementValues(GFemElement.MATERIAL_E);
    double poisson = (double) ((GFemElement) localElement).getElementValues(GFemElement.MATERIAL_POISSON);

    if (localElement.getAnalysisModel() instanceof GFemPlaneStrain) {

      e_modified = e / (1.0 - poisson * poisson);
    } else {
      e_modified = e;
    }

    return e_modified;
  }

  public IMatrix getlN(IMatrix matrixB) {

    IMatrix lN = new IMatrix(2, matrixB.getNumCol());
    lN.setZero();

    // Setting the first row:
    IVector firstRow = matrixB.getRowInVectorForm(0);
    double[] firstRowArray = firstRow.getVector();
    lN.setRow(0, firstRowArray);

    // Setting the second row

    for (int i = 0; i < matrixB.getNumCol() - 1; i++) {
      double aux = matrixB.getElement(0, i);
      lN.setElement(1, (i + 1), aux);

    }

    return lN;
  }

  public IMatrix getlN(Element element, Degeneration deg) {
    
    Element globalElement = null;

    if (((GFemElement) element).isStep3()) {
      globalElement = (Element) ((GFemElement) element).getElementValues(GFemElement.GLOBAL_ELEMENT);
    } else {
      globalElement = element;
    }

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) element.getShape()).getDerivedShapeFunction(naturalCoords, element);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) globalElement).getElementValues(GFemElement.CRACK);

    double theta = crack.getLastTheta0();

    IMatrix rotationMatrix = new IMatrix(2, 2);
    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    IMatrix dGrot = new IMatrix(dG.getNumRow(), dG.getNumCol());
    IMatrix matrixB = new IMatrix(4, dG.getNumCol() * 2);
    for (int i = 0; i < dG.getNumCol(); i++) {

      double duDx = dG.getElement(0, i);
      double dvDx = dG.getElement(1, i);
      double duDy = dG.getElement(2, i);
      double dvDy = dG.getElement(3, i);

      IVector nU = new IVector(2);
      nU.setElement(0, duDx);
      nU.setElement(1, duDy);

      IVector nV = new IVector(2);
      nV.setElement(0, dvDx);
      nV.setElement(1, dvDy);

      IVector nUrot = rotationMatrix.mul(nU);
      IVector nVrot = rotationMatrix.mul(nV);

      dGrot.setElement(0, i, nUrot.getElement(0));
      dGrot.setElement(1, i, nVrot.getElement(0));
      dGrot.setElement(2, i, nUrot.getElement(1));
      dGrot.setElement(3, i, nVrot.getElement(1));

      matrixB.setElement(0, (2 * i), dGrot.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dGrot.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dGrot.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dGrot.getElement(3, i)); // dy/dy

    }

    IMatrix r = new IMatrix(2 * dG.getNumCol(), 2 * dG.getNumCol());
    for (int i = 0; i < dG.getNumCol(); i++) {
      r.setElement(2 * i, 2 * i, Math.cos(theta));
      r.setElement(2 * i, 2 * i + 1, Math.sin(theta));
      r.setElement(2 * i + 1, 2 * i, -Math.sin(theta));
      r.setElement(2 * i + 1, 2 * i + 1, Math.cos(theta));
    }

    matrixB.mul(r);

    IMatrix lN = new IMatrix(2, matrixB.getNumCol());
    lN.setRow(0, matrixB.getRowInVectorForm(0));
    lN.setRow(1, matrixB.getRowInVectorForm(1));

    return lN;
  }

  public IMatrix getDisplacementsDerivativesState1(Element elm, Degeneration dg) {

    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();

    IVector displ = null;

    // Deslocamentos nodais do elemento global:
    if (((GFemElement) elm).isStep3()) {
      Element globalElement = (Element) ((GFemElement) elm).getElementValues(GFemElement.GLOBAL_ELEMENT);
      displ = new IVector(globalElement.getStateVariables());

    } else {
      displ = new IVector(elm.getStateVariables());
    }

    // dG: calcular chamando o elemento filho e as coordenadas naturais do filho
    IMatrix dG = ((EnrichedShape) elm.getShape()).getDerivedShapeFunction(naturalCoords, elm);

    IMatrix t = elm.getAnalysisModel().getTransformationMatrix(dG, elm.getCartesianNodalCoordsMatrix());

    // DG matrix (considering enrichment)

    int nGl = dG.getNumCol();

    IMatrix matrixB = new IMatrix(4, nGl * 2);

    for (int i = 0; i < nGl; i++) {
      matrixB.setElement(0, (2 * i), dG.getElement(0, i)); // du/dx
      matrixB.setElement(1, ((2 * i) + 1), dG.getElement(1, i)); // dv/dx
      matrixB.setElement(2, ((2 * i)), dG.getElement(2, i)); // du/dy
      matrixB.setElement(3, ((2 * i) + 1), dG.getElement(3, i)); // dy/dy
    }

    IVector dispDerivativesGlobalVector = matrixB.mul(t.mul(displ));

    // Transforming the displacements derivatives into a matrix

    double duDx = dispDerivativesGlobalVector.getElement(0);
    double dvDx = dispDerivativesGlobalVector.getElement(1);
    double duDy = dispDerivativesGlobalVector.getElement(2);
    double dvDy = dispDerivativesGlobalVector.getElement(3);

    IMatrix dispDerivativesGlobalMatrix = new IMatrix(2, 2);
    dispDerivativesGlobalMatrix.setElement(0, 0, duDx);
    dispDerivativesGlobalMatrix.setElement(0, 1, dvDx);
    dispDerivativesGlobalMatrix.setElement(1, 0, duDy);
    dispDerivativesGlobalMatrix.setElement(1, 1, dvDy);

    // Rotation to crack tip local coordinate system

    // The rotation matrix:
    IMatrix rotationMatrix = new IMatrix(2, 2);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) elm).getElementValues(GFemElement.CRACK);

    double theta = crack.getLastTheta0();

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    IMatrix aux = rotationMatrix.mul2(dispDerivativesGlobalMatrix);
    IMatrix dispDerivativesLocalMatrix = aux.mul2(rotationMatrix.transpose3());

    return dispDerivativesLocalMatrix;
  }

  // /**
  // * Returns the rotation matrix between the local crack tip system (x1, x2)
  // and
  // * the global coordinates system (X, Y).
  // *
  // * @author Gabriela Fonseca
  // * @return The rotation Matrix.
  // */
  // public IMatrix getRotationMatrix() {
  //
  // IMatrix rotationMatrix = new IMatrix(2, 2);
  //
  // Model globalModel =
  // this.simulationManager.getGlobalLocalDataManager().getGlobalModel();
  // NewLefmCrackGrowthByGfem crack = ((GFemModel)
  // globalModel).getDiscontinuitiesNewLefmCrack().get(0);
  //
  // double theta = crack.getLastTheta0();
  //
  // // Alterar para o angulo correto da trinca:
  //
  // rotationMatrix.setElement(0, 0, Math.cos(theta));
  // rotationMatrix.setElement(0, 1, Math.sin(theta));
  // rotationMatrix.setElement(1, 0, -Math.sin(theta));
  // rotationMatrix.setElement(1, 1, Math.cos(theta));
  //
  // return rotationMatrix;
  // }

  public IVector getAuxEpslonState2(Element element, double[] g, int n) {

    IVector auxEpslon = new IVector(3);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double poisson = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_POISSON);

    double[] crackTipCoords = crack.getLastPoint().getCoords();

    // Aqui usamos o elemento filho, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;
    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);

    // Derivatives of r and theta with respect to crack tip coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    // double e = this.getElasticModule();
    double e = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_E);

    // The Kolosov coefficient
    double k = 0.0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3.0 - poisson) / (1.0 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3.0 - 4.0 * poisson;
    }
    double mu = e / (2.0 * (1.0 + poisson));

    double constant = Math.sqrt(1.0 / (2.0 * Math.PI)) / (2.0 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 - 1.0);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4.0 * sinT2 * sinT2 - 2.0 * cosT2 * cosT2 + 1.0);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2.0 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4.0 * sinT2 * sinT2 + 2 * cosT2 * cosT2 + 1.0);

      du2dr = -constant * 0.5 * (1.0 / sqr) * cosT2 * (k - 2.0 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 + 1.0);

      // Compute strain vector of auxiliary field - state 2
      auxEpslon.setElement(0, du1dr * drdx + du1dt * dtdx); // epslon_xx
      auxEpslon.setElement(1, du2dr * drdy + du2dt * dtdy); // epslon_yy
      auxEpslon.setElement(2, (0.5) * ((du1dr * drdy + du1dt * dtdy) + (du2dr * drdx + du2dt * dtdx))); // epslon_xy

    }

    return auxEpslon;
  }

  /**
   * Returns the IMatrix containing the displacements derivatives from State 2.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * @param element The element for witch the displacements derivatives are
   *          evaluated.
   * @param g The natural coordinates of the gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * @return IMatrix
   */
  public IMatrix getAuxGradDisplacementsState2(Element element, double[] g, int n) {

    IMatrix auxGradDisplacements = new IMatrix(2, 2);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double poisson = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_POISSON);

    double[] crackTipCoords = { crack.getLastPoint().getX(), crack.getLastPoint().getY() };

    // Aqui usamos o elemento local, para transformar em coordenadas
    // cartesianas:

    double[] natCoordsInCartesian = element.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double sqr = Math.sqrt(r);
    double cosT = Math.cos(theta);
    double sinT = Math.sin(theta);
    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);

    // derivatives of r and theta w.r.t local coordinate system
    double drdx = cosT;
    double drdy = sinT;
    double dtdx = -sinT / r;
    double dtdy = cosT / r;

    double e = (Double) ((GFemElement) element).getElementValues(GFemElement.MATERIAL_E);

    // the Kolosov coefficient
    double k = 0.0;
    if (element.getAnalysisModel() instanceof PlaneStress) {
      k = (3.0 - poisson) / (1.0 + poisson);
    } else if (element.getAnalysisModel() instanceof PlaneStrain) {
      k = 3.0 - 4.0 * poisson;
    }
    double mu = e / (2.0 * (1.0 + poisson));

    double constant = Math.sqrt(1.0 / (2.0 * Math.PI)) / (2.0 * mu);

    double du1dr;
    double du1dt;
    double du2dr;
    double du2dt;

    if (n == 1) {
      // Mode I
      du1dr = constant * 0.5 / sqr * cosT2 * (k - cosT);
      du1dt = constant * sqr * -0.5 * sinT2 * (k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 - 1.0);

      du2dr = constant * 0.5 / sqr * sinT2 * (k - cosT);
      du2dt = constant * sqr * 0.5 * cosT2 * (k + 4.0 * sinT2 * sinT2 - 2.0 * cosT2 * cosT2 + 1.0);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);// du_dx
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);// du_dy
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);// dv_dx
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);// dv_dy

    } else if (n == 2) {
      // Mode II
      du1dr = constant * 0.5 / sqr * sinT2 * (k + 2.0 + cosT);
      du1dt = constant * sqr * 0.5 * cosT2 * (k - 4.0 * sinT2 * sinT2 + 2.0 * cosT2 * cosT2 + 1.0);

      du2dr = -constant * 0.5 * (1.0 / sqr) * cosT2 * (k - 2.0 + cosT);
      du2dt = -constant * sqr * 0.5 * sinT2 * (-k + 2.0 * sinT2 * sinT2 - 4.0 * cosT2 * cosT2 + 1.0);

      auxGradDisplacements.setElement(0, 0, du1dr * drdx + du1dt * dtdx);  // du_dx
      auxGradDisplacements.setElement(0, 1, du1dr * drdy + du1dt * dtdy);// du_dy
      auxGradDisplacements.setElement(1, 0, du2dr * drdx + du2dt * dtdx);// dv_dx
      auxGradDisplacements.setElement(1, 1, du2dr * drdy + du2dt * dtdy);// dv_dy

    }
    return auxGradDisplacements;
  }

  /**
   * Returns the IVector containing the stress field from State 2.
   * 
   * @author Mohammad Malekan - modified by Gabriela Fonseca
   * @see Table A.1 from
   *      "Crack Propagation Modeling in Plane Structures Using Two-Scale Generalized/Extended Finite Element Method"
   *      (Malekan, 2017 - PhD Thesis).
   * @param e The element for witch the stress field is evaluated.
   * @param g The natural coordinates of the Gauss point.
   * @param n Integer that represents the fracture mode (1 or 2).
   * @return IVector
   */
  public IVector getAuxStressState2(Element e, double[] g, int n) {

    IVector auxStress = new IVector(3);

    NewLefmCrackGrowthByGfem crack = (NewLefmCrackGrowthByGfem) ((GFemElement) e).getElementValues(GFemElement.CRACK);

    double thetaCrack = crack.getLastTheta0();

    double[] crackTipCoords = { crack.getLastPoint().getX(), crack.getLastPoint().getY() };

    double[] natCoordsInCartesian = e.getCartesianPointCoords(g).getVector();

    ArrayList<Double> geometricProperties = this.geometricProperties(crackTipCoords, natCoordsInCartesian);

    double r = geometricProperties.get(0);

    double theta = geometricProperties.get(1);

    theta = theta - thetaCrack;

    if (theta > Math.PI) {
      theta = theta - 2.0 * Math.PI;
    } else if (theta < -Math.PI) {
      theta = theta + 2.0 * Math.PI;
    }

    double cosT2 = Math.cos(theta / 2.0);
    double sinT2 = Math.sin(theta / 2.0);
    double cos3T2 = Math.cos(3.0 * theta / 2.0);
    double sin3T2 = Math.sin(3.0 * theta / 2.0);

    double constant = 1.0 / (Math.sqrt(2.0 * (Math.PI) * r));

    if (n == 1) {
      // Mode I

      // Compute stress vector - State 2
      auxStress.setElement(0, constant * cosT2 * (1.0 - sinT2 * sin3T2)); // sigma_xx
      auxStress.setElement(1, constant * cosT2 * (1.0 + sinT2 * sin3T2)); // sigma_yy
      auxStress.setElement(2, constant * sinT2 * cosT2 * cos3T2); // sigma_xy

    } else if (n == 2) {
      // Mode II

      // Compute stress vector - State 2
      auxStress.setElement(0, -constant * sinT2 * (2.0 + cosT2 * cos3T2)); // sigma_xx
      auxStress.setElement(1, constant * sinT2 * cosT2 * cos3T2); // sigma_yy
      auxStress.setElement(2, constant * cosT2 * (1.0 - sinT2 * sin3T2)); // sigma_xy

    }

    return auxStress;
  }

  /**
   * Return r & theta of a point in relation to the crack tip coordinate system.
   * 
   * @author Phillipe Alves - modified by Gabriela Fonseca
   * @param coordinates Cartesian coordinates of the point.
   * @return ArrayList<Double> (r is the first term and theta is the second).
   */
  public ArrayList<Double> geometricProperties(double[] crackTip, double[] coordinates) {

    double r;
    double theta;

    double a = coordinates[0];
    double b = coordinates[1];

    double lx;
    double ly;

    double x0 = crackTip[0];
    double y0 = crackTip[1];

    lx = a - x0;
    ly = b - y0;

    double temp = Math.pow(lx, 2.0) + Math.pow(ly, 2.0);
    r = Math.sqrt(temp);

    if (r == 0.0) {
      theta = 0.0;
    } else {
      lx = lx / r;
      ly = ly / r;

      theta = Math.acos(lx);

      if (lx > 0.0) {
        if (ly * lx < 0.0) {
          theta = 2.0 * Math.PI - theta; // fourth quadrant
        }
      } else if (lx < 0.0) {
        if (ly * lx > 0.0) {
          theta = 2.0 * Math.PI - theta; // third quadrant pi +theta? GMF
          // 15/10/2020
        }
      } else if (lx == 0.0) {
        if (ly < 0.0) {
          theta = 3.0 * Math.PI / 2.0; // third quadrant
        }
      }
    }

    // Storing r and theta at ArrayList

    ArrayList<Double> geoProp = new ArrayList<Double>();
    geoProp.add(r);
    geoProp.add(theta);

    return geoProp;
  }

  /**
   * Returns the IVector containing the local derivatives (with respect to crack
   * tip coordinate system) of the weight function q. This function is taken to
   * have a value of unity for all nodes within the circle defined by the radius
   * of the interaction integral and zero on the outer contour.
   * 
   * @author Gabriela Fonseca
   * @param element The element for witch the q function is calculated.
   * @return IVector
   */
  public IVector getdQ(Element element, Degeneration deg) {
    // System.out.println("get dQ ELEMENTO" + element.getLabel());

    Element localElement = element;

    double[] naturalCoords = deg.getRepresentation().getNaturalcoords().toDouble();

    if (((GFemElement) element).isStep3()) {
      Element globalElement = (Element) ((GFemElement) localElement).getElementValues(GFemElement.GLOBAL_ELEMENT);
      element = globalElement;

    }

    double radius = (double) ((GFemElement) element).getElementValues(GFemElement.RADIUS_SIFS);

    ArrayList<Double> q = new ArrayList<Double>();

    // Aqui, coordenadas nodais do elemento global: usar element
    for (int i = 0; i < element.getIncidence().size(); i++) {

      // Definition of the weight function q:

      double xp = element.getIncidence().get(i).getX();
      double yp = element.getIncidence().get(i).getY();

      IPoint3d crackTipPoint = ((NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK)).getLastPoint();

      double rad = Math.sqrt(Math.pow((crackTipPoint.getX() - xp), 2.0) + Math.pow((crackTipPoint.getY() - yp), 2.0));

      if (rad <= radius) {
        q.add(1.0);

      } else {
        q.add(0.0);
      }
    }

    IVector qNodalVector = new IVector(q.size());
    for (int i = 0; i < q.size(); i++) {
      qNodalVector.setElement(i, q.get(i));

    }

    // Aqui: monta dL e dG de original shape funcion - usar o global (element),
    // pois n�o
    // envolve enriquecimento.

    // Calculating the local derivatives:

    EnrichedShape shape = (EnrichedShape) element.getShape();

    IMatrix cN = element.getLocalCartesianNodalCoordsMatrix();

    // Cuidado apenas com as coordenadas do ponto de gauss: naturais do elemento
    // global
    if (((GFemElement) localElement).isStep3()) {
      IVector cartesianCoords = localElement.getCartesianPointCoords(naturalCoords);
      // Natural coords in the global element:
      naturalCoords = element.getNaturalCoords(new IPoint3d(cartesianCoords.getElement(0), cartesianCoords.getElement(1), cartesianCoords.getElement(2))).getCoords();
    }

    // Local Derivatives - DL Matrix
    IMatrix puLocalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords, cN);

    // Jacobian Matrix
    IMatrix jacobian = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN.getNumCol());
    jacobian.mul(puLocalDerivedShapeFunction, cN);

    // Inverse of Jacobian
    IMatrix j1 = new IMatrix(puLocalDerivedShapeFunction.getNumRow(), cN.getNumCol());
    j1.setElement(0, 0, jacobian.getElement(1, 1));
    j1.setElement(0, 1, -1.0 * jacobian.getElement(1, 0));
    j1.setElement(1, 0, -1.0 * jacobian.getElement(0, 1));
    j1.setElement(1, 1, jacobian.getElement(0, 0));
    j1.transpose();
    j1.setScale(1.0 / jacobian.determinantLu());

    // Global Derivatives - DG Matrix
    IMatrix puGlobalDerivedShapeFunc = new IMatrix(cN.getNumCol(), puLocalDerivedShapeFunction.getNumCol());
    puGlobalDerivedShapeFunc.mul(j1, puLocalDerivedShapeFunction);

    // Weight function derivatives
    IVector dq = puGlobalDerivedShapeFunc.mul(qNodalVector);

    // The rotation matrix:
    IMatrix rotationMatrix = new IMatrix(2, 2);

    double theta = ((NewLefmCrackGrowthByGfem) ((GFemElement) element).getElementValues(GFemElement.CRACK)).getLastTheta0();

    rotationMatrix.setElement(0, 0, Math.cos(theta));
    rotationMatrix.setElement(0, 1, Math.sin(theta));
    rotationMatrix.setElement(1, 0, -Math.sin(theta));
    rotationMatrix.setElement(1, 1, Math.cos(theta));

    // Rotation matrix - crack tip coordinate system:
    IVector dqCrackTipSystem = rotationMatrix.mul(dq);

    return dqCrackTipSystem;
  }

  // public double getRadius() {
  //
  // // Considerando malha regular - qualquer elemento tem o mesmo tamanho do
  // // elemento que cont�m a ponta
  //
  //// Element e = this.getCrackTipElement();
  // Element e =
  // this.getGlobalLocalDataManager().getGlobalModel().getElementsList().get(0);
  //
  //
  // ArrayList<ElementLine> elemEdges = e.getShape().getLines(e.getIncidence());
  //
  // IMatrix coordsVertices = new IMatrix(elemEdges.size() + 1, 2);
  //
  // for (int i = 0; i < elemEdges.size(); i++) {
  // coordsVertices.addElement(i, 0, elemEdges.get(i).getNodes().get(0).getX());
  // coordsVertices.addElement(i, 1, elemEdges.get(i).getNodes().get(0).getY());
  // }
  //
  // coordsVertices.addElement(elemEdges.size(), 0,
  // elemEdges.get(0).getNodes().get(0).getX());
  //
  // coordsVertices.addElement(elemEdges.size(), 1,
  // elemEdges.get(0).getNodes().get(0).getY());
  //
  // double principalDiagonal = 0.0;
  //
  // double secondaryDiagonal = 0.0;
  //
  // for (int i = 0; i < elemEdges.size(); i++) {
  // principalDiagonal += coordsVertices.getElement(i, 0) *
  // coordsVertices.getElement(i + 1, 1);
  // secondaryDiagonal += coordsVertices.getElement(i, 1) *
  // coordsVertices.getElement(i + 1, 0);
  // }
  //
  // double area = Math.abs(principalDiagonal - secondaryDiagonal) / 2;
  //
  // double diameter = Math.sqrt(area);
  //
  // double radiusMultiplier = (Double) ((GFemElement)
  // e).getElementValues(GFemElement.RADIUS_MULTIPLIER);
  //
  // double radius = diameter * radiusMultiplier;
  //
  // return radius;
  // }

  // GMF END
}