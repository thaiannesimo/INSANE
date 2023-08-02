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

import java.util.ArrayList;
import java.util.ListIterator;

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
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.Node;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.LefmCrackGrowthByGfem;
import br.ufmg.dees.insane.model.gfemmodel.discontinuity.DiscontinuityByGfem;
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElementDiscreteCrack;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.PointValues;

/**
 * A class defining a parametric physically non-linear solid mech problem
 * driver.
 * @author Samuel Silva Penna
 * @since March 2021
 */
public class GFemPhysicallyNonLinearDiscreteCrack extends GFemParametric {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return GFemPhysicallyNonLinearDiscreteCrack.class.getSimpleName();
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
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

      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCt();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      if (((GFemElementDiscreteCrack) e).isRedefined()) {
        jac = 1.0;
      }
      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient() * integrationFactor;
      stiffnessMatrix.setScale(weight * jac * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }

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
        // IMatrix tLocal = ((CohesiveCrackConstModel)
        // representation.getCm()).mountC(crackOpening, e.getAnalysisModel(),
        // degeneration.getMaterial(),
        // representation.getConstitutiveVariables());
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

    return (finalStiffnessMatrix);
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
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
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      if (((GFemElementDiscreteCrack) e).isRedefined()) {
        jac = 1.0;
      }
      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }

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
        // IMatrix tLocal = ((CohesiveCrackConstModel)
        // representation.getCm()).mountC(crackOpening, e.getAnalysisModel(),
        // degeneration.getMaterial(),
        // representation.getConstitutiveVariables());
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

    return (finalStiffnessMatrix);
  }

  /**
   * For considering stiffness provided by cohesive cracks
   */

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
          // IMatrix tLocal = ((CohesiveCrackConstModel)
          // representation.getCm()).mountC(crackOpening, e.getAnalysisModel(),
          // degeneration.getMaterial(),
          // representation.getConstitutiveVariables());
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
      IMatrix originalDerivedShapeFunction = ((EnrichedShape) shape).getOriginalShape().getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix derivedShapeFunction = ((EnrichedShape) shape).getDerivedShapeFunction(naturalCoords, e);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IVector f = new IVector(numberOfDegreesOfFreedom);
      double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.transpose();
      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      if (((GFemElementDiscreteCrack) e).isRedefined()) {
        jac = 1.0;
      }
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixT.transpose();
      internalForce.add(matrixT.mul(f));
    }

    ArrayList<String> keys = new ArrayList<String>();
    keys.addAll(((GFemElementDiscreteCrack) e).getCracksIntegrationPoints().keySet());
    for (int i = 0; i < keys.size(); i++) {
      IPoint3d pIni = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_FIRST_POINT);
      IPoint3d pFin = (IPoint3d) e.getElementValues(keys.get(i) + "-" + DiscontinuityByGfem.ELM_SECOND_POINT);

      int dominion = e.getAnalysisModel().getDominion();

      IMatrix l = DiscontinuityByGfem.getLocalCrackMatrixTransformation(pIni, pFin, dominion);

      IMatrix lt = l.transpose3();

      // ///////////////////////////////////////////////////////////////////////////////
      System.out.print(" " + e.getLabel());
      // ///////////////////////////////////////////////////////////////////////////////
      gns = ((GFemElementDiscreteCrack) e).getCracksIntegrationPoints().get(keys.get(i)).listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector crackOpening = ((GFemElementDiscreteCrack) e).getCrackOpening(naturalCoords, keys.get(i));

        Representation representation = degeneration.getRepresentation();
        // ////////////////////////////////////////////////////////////////////////////////////////
        System.out.print(" " + degeneration.getLabel() + "=");
        // ////////////////////////////////////////////////////////////////////////////////////////

        IVector cohesiveTractionsLocal = representation.getCm().mountDualInternalVariableVector(crackOpening, e.getAnalysisModel(), degeneration.getMaterial(),
            representation.getConstitutiveVariables(), representation.getPreviousVariables());
        IVector cohesiveTractionstGlobal = lt.mul(cohesiveTractionsLocal);

        IVector shapeFunction = ((EnrichedShape) e.getShape()).getOriginalShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

        IMatrix nCrack = ((GFemElementDiscreteCrack) e).getStatesVariablesOperatorOnCrack(naturalCoords, keys.get(i));

        IVector f = new IVector(numberOfDegreesOfFreedom);
        nCrack.transpose();
        f.mul(nCrack, cohesiveTractionstGlobal);
        double weight = degeneration.getRepresentation().getWeight(); // Computes
                                                                      // the
                                                                      // Jacobian
                                                                      // transformation
        // (detJ).
        double integrationFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
        f.scale(weight * integrationFactor);
        internalForce.add(f);
      }
    }

    return internalForce;
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame || am instanceof ReissnerMindlinPlate
        || am instanceof KirchhoffPlate || am instanceof Solid) {
      return true;
    }
    return false;
  }

}