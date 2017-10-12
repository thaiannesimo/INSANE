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

package br.ufmg.dees.insane.model.xfemmodel.xfemproblemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.materialmedia.constitutivemodel.CohesiveCrackConstModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.Representation;
import br.ufmg.dees.insane.materialmedia.degeneration.XfemPrescribedDegeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.problemdriver.PhysicallyNonLinear;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentfunction.EnrichmentFunction;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.CrackTip;
import br.ufmg.dees.insane.model.xfemmodel.enrichmentitem.EnrichmentItem;
import br.ufmg.dees.insane.model.xfemmodel.xfemelement.XfemElement;
import br.ufmg.dees.insane.model.xfemmodel.xfemelementnode.XfemElementNode;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.ListIterator;

/**
 * @author Kelson Wolff
 * 
 */
public class CohesiveCrackProblemDriver extends PhysicallyNonLinear {
  private static final long serialVersionUID = 1L;

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.problemDriver.
   * ParametricPhysicallyNonLinearSolidMech
   * #getC(br.ufmg.dees.insane.model.femModel.element.Element)
   */
  @Override
  public IMatrix getC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return this.getIncrementalC(e);
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.problemDriver.
   * ParametricPhysicallyNonLinearSolidMech
   * #getE(br.ufmg.dees.insane.model.femModel.element.Element)
   */
  @Override
  public IVector getE(Element e) {
    // TODO Auto-generated method stub
    return super.getE(e);
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.problemDriver.
   * ParametricPhysicallyNonLinearSolidMech
   * #getF(br.ufmg.dees.insane.model.femModel.element.Element)
   */
  @Override
  public IVector getF(Element e) throws Exception {
    // TODO Auto-generated method stub
    if (((XfemElement) e).isEnriched()) {
      IVector f = this.getStandardF((XfemElement) e);
      f.followedByBottom(this.getEnrichedF((XfemElement) e));
      return f;
    } else if (((XfemElement) e).wasUpdated() && !((XfemElement) e).isEnriched()) {
      int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
      IVector internalForce = new IVector(numberOfDegreesOfFreedom);
      internalForce.zero();
      List<Degeneration> dgs = ((ParametricElement) e).getDegenerations();
      int lastPosition = ((ParametricElement) e).getDegenerations().size() - 1;
      List<Degeneration> dgns2D = new ArrayList<Degeneration>();
      for (int i = 0; i < lastPosition - 1; i++) {
        dgns2D.add(dgs.get(i));
      }
      ListIterator<Degeneration> gns = dgns2D.listIterator();
      AnalysisModel analysisModel = e.getAnalysisModel();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IVector f = new IVector(numberOfDegreesOfFreedom);
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
            degeneration.getGeometricProperties());
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction,
            shapeFunction, cartesianNodalCoordsMatrix);
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        matrixB.transpose();
        f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double weight = degeneration.getRepresentation().getWeight();
        double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
        f.scale(integrationCoef);
        IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
        matrixT.transpose();
        internalForce.add(matrixT.mul(f));
      }
      return internalForce;
    } else {
      return super.getF(e);
    }
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.problemDriver.
   * ParametricPhysicallyNonLinearSolidMech
   * #getIncrementalC(br.ufmg.dees.insane.model.femModel.element.Element)
   */
  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    if (((XfemElement) e).isEnriched()) {
      // Computes the enriched stiffness matrix
      return this.getEnrichedIncrementalC((XfemElement) e);
    } else {
      // Computes the standard stiffness matrix
      return this.getStandardIncrementalC((XfemElement) e);
    }
  }

  /*
   * (non-Javadoc)
   * 
   * @see br.ufmg.dees.insane.model.femModel.problemDriver.
   * ParametricPhysicallyNonLinearSolidMech
   * #getTotalC(br.ufmg.dees.insane.model.femModel.element.Element)
   */
  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return super.getTotalC(e);
  }

  /**
   * @param e element
   * @return matrix
   * @throws Exception e
   */
  public IMatrix getStandardIncrementalC(XfemElement e) throws Exception {
    if (e.wasUpdated() && !e.isEnriched()) {
      int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
      IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      List<Degeneration> dgs = ((ParametricElement) e).getDegenerations();
      int lastPosition = ((ParametricElement) e).getDegenerations().size() - 1;
      List<Degeneration> dgns2D = new ArrayList<Degeneration>();
      for (int i = 0; i < lastPosition - 1; i++) {
        dgns2D.add(dgs.get(i));
      }
      ListIterator<Degeneration> gns = dgns2D.listIterator();
      AnalysisModel analysisModel = e.getAnalysisModel();
      Shape shape = e.getShape();
      IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
            cartesianNodalCoordsMatrix);
        IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction,
            shapeFunction, cartesianNodalCoordsMatrix);
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        IMatrix matrixC = degeneration.mountCt();
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        k1.mulTransposeLeft(matrixB, matrixC);
        stiffnessMatrix.mul(k1, matrixB);
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
            degeneration.getGeometricProperties());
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
    } else {
      return super.getIncrementalC(e);
    }
  }

  /**
   * @param e element
   * @return matrix
   * @throws Exception e
   */
  public IMatrix getEnrichedIncrementalC(XfemElement e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfStandardDOFs() + e.getNumberOfEnrichedDOFs();
    IMatrix enrStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix enrFinalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    List<Degeneration> dgs = ((ParametricElement) e).getDegenerations();
    int lastPosition = ((ParametricElement) e).getDegenerations().size() - 1;
    List<Degeneration> dgns2D = new ArrayList<Degeneration>();
    List<Degeneration> dgns1D = new ArrayList<Degeneration>();
    for (int i = 0; i < lastPosition - 1; i++) {
      dgns2D.add(dgs.get(i));
    }
    for (int j = lastPosition - 1; j <= lastPosition; j++) {
      dgns1D.add(dgs.get(j));
    }
    ListIterator<Degeneration> gns;
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    if (!e.isCohesiveCrackSplited() && !e.isCohesiveCrackOnEdge() && !e.isCohesiveCrackOnNode()) {
      gns = dgs.listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = (Degeneration) gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix bu = this.getStandardBmatrixAt(degeneration, e);
        IMatrix ba = null;
        ba = this.getEnrichedBmatrixAt(degeneration, e);
        bu.followedByAtRight(ba);
        IMatrix matrixB = degeneration.internalVariableOperatorModifier(bu);
        IMatrix matrixC = degeneration.mountCt();
        IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
        k1.mulTransposeLeft(matrixB, matrixC);
        enrStiffnessMatrix.mul(k1, matrixB);
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
            degeneration.getGeometricProperties());
        double weight = degeneration.getRepresentation().getWeight();
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double coeff = e.getElmCoefficient();
        enrStiffnessMatrix.setScale(weight * jac * intFactor * coeff);
        enrFinalStiffnessMatrix.add(enrStiffnessMatrix);
      }
    } else if (e.isCohesiveCrackSplited() || e.isPartitioned() || e.isCohesiveCrackOnEdge()
        || e.isCohesiveCrackOnNode()) {
      gns = dgns2D.listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = (Degeneration) gns.next();
        if (((XfemPrescribedDegeneration) degeneration).getPosition() == -1) {
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
          IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
          IMatrix bu = this.getStandardBmatrixAt(degeneration, e);
          IMatrix ba = this.getEnrichedBmatrixAt(degeneration, e);
          bu.followedByAtRight(ba);
          IMatrix matrixB = degeneration.internalVariableOperatorModifier(bu);
          IMatrix matrixC = degeneration.mountCt();
          IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
          k1.mulTransposeLeft(matrixB, matrixC);
          enrStiffnessMatrix.mul(k1, matrixB);
          double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
              degeneration.getGeometricProperties());
          double weight = degeneration.getRepresentation().getWeight();
          double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
          double coeff = e.getElmCoefficient();
          enrStiffnessMatrix.setScale(weight * jac * intFactor * coeff);
          enrFinalStiffnessMatrix.add(enrStiffnessMatrix);
        }

      }
      gns = dgns2D.listIterator();
      while (gns.hasNext()) {
        Degeneration degeneration = (Degeneration) gns.next();
        if (((XfemPrescribedDegeneration) degeneration).getPosition() == 1) {
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
          IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
          IMatrix bu = this.getStandardBmatrixAt(degeneration, e);
          IMatrix ba = this.getEnrichedBmatrixAt(degeneration, e);
          bu.followedByAtRight(ba);
          IMatrix matrixB = degeneration.internalVariableOperatorModifier(bu);
          IMatrix matrixC = degeneration.mountCt();
          IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
          k1.mulTransposeLeft(matrixB, matrixC);
          enrStiffnessMatrix.mul(k1, matrixB);
          double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
              degeneration.getGeometricProperties());
          double weight = degeneration.getRepresentation().getWeight();
          double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
          double coeff = e.getElmCoefficient();
          enrStiffnessMatrix.setScale(weight * jac * intFactor * coeff);
          enrFinalStiffnessMatrix.add(enrStiffnessMatrix);
        }

      }
    }

    if (e.isCohesiveCrackSplited() || e.isPartitioned() || e.isCohesiveCrackOnEdge() || e.isCohesiveCrackOnNode()) {

      CrackTip crackTip = null;
      ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackTip) {
          crackTip = (CrackTip) enrItem;
        }
      }
      IVector normal = ((XfemElement) e).getMyCrackNormalVector();
      if (normal == null) {
        normal = crackTip.getNormalCrackVector();
      }
      IVector tangent = new IVector(3);
      tangent.setElement(0, normal.getElement(1));
      tangent.setElement(1, -normal.getElement(0));

      int nbOfEnrDOFs = e.getNumberOfEnrichedDOFs();
      IMatrix cohesiveCrackGlobalStiffnessMatrix = new IMatrix(nbOfEnrDOFs, nbOfEnrDOFs);
      ListIterator<Degeneration> gns1D = dgns1D.listIterator();
      while (gns1D.hasNext()) {
        Degeneration degeneration = (Degeneration) gns1D.next();
        IPoint3d p = new IPoint3d(degeneration.getRepresentation().getNaturalcoords().getCsi1(),
            degeneration.getRepresentation().getNaturalcoords().getCsi2());
        IVector unt = e.getCohesiveCrackDisplacementsAt(p);
        Representation repr = degeneration.getRepresentation();
        AnalysisModel am = repr.getAnalysisModel();
        IMatrix tLocal = ((CohesiveCrackConstModel) repr.getCm()).mountC(unt, am, degeneration.getMaterial(),
            repr.getConstitutiveVariables());
        IMatrix cohesiveCrackStiffnessMatrix = this.getCohesiveCrackIncrementalC(degeneration, e, normal, tLocal);
        cohesiveCrackGlobalStiffnessMatrix.add(cohesiveCrackStiffnessMatrix);
      }

      int initialPosition = e.getNumberOfStandardDOFs();
      int finalPosition = e.getNumberOfStandardDOFs() + e.getNumberOfEnrichedDOFs();
      for (int k = initialPosition; k < finalPosition; k++) {
        for (int l = initialPosition; l < finalPosition; l++) {
          double temp1 = enrFinalStiffnessMatrix.getElement(k, l);
          double temp2 = cohesiveCrackGlobalStiffnessMatrix.getElement(k - initialPosition, l - initialPosition);
          enrFinalStiffnessMatrix.setElement(k, l, temp1 + temp2);
        }
      }
    }
    return (enrFinalStiffnessMatrix);
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e element
   * @return matrix
   */
  public IMatrix getStandardBmatrixAt(Degeneration gaussPoint, XfemElement e) {
    // computes the standard part of B matrix --> Bu
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    IMatrix bu = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction,
        shapeFunction, cartesianNodalCoordsMatrix);
    return bu;
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e element
   * @return matrix
   */
  public IMatrix getEnrichedBmatrixAt(Degeneration gaussPoint, XfemElement e) {
    // computes the enriched part of B matrix --> Ba
    IMatrix ba = new IMatrix(1, 1);
    XfemPrescribedDegeneration dg = (XfemPrescribedDegeneration) gaussPoint;
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoordsAtX = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunctionAtX = shape.getShapeFunction(naturalCoordsAtX, cartesianNodalCoordsMatrix);
    IMatrix derivedShapeFunctionAtX = shape.getDerivedShapeFunction(naturalCoordsAtX, cartesianNodalCoordsMatrix);
    IMatrix secondDerivedShapeFunctionAtX = shape.getSecondDerivedShapeFunction(naturalCoordsAtX,
        cartesianNodalCoordsMatrix);
    IMatrix buAtX = analysisModel.getInternalVariablesOperator(derivedShapeFunctionAtX, secondDerivedShapeFunctionAtX,
        shapeFunctionAtX, cartesianNodalCoordsMatrix);
    IMatrix gradPhiGP = null; // gradient of enrichment function at gauss
    // point
    IMatrix temp = null;
    double nx, dNdX, dNdY, phiGP, dPhidXGP, dPhidYGP;
    ArrayList<ElementNode> nodes = e.getIncidence();
    for (int i = 0; i < nodes.size(); i++) {
      XfemElementNode node = (XfemElementNode) nodes.get(i);
      if (node.getIsEnriched()) {
        nx = shapeFunctionAtX.getElement(i);
        dNdX = buAtX.getElement(0, 2 * i);
        dNdY = buAtX.getElement(1, (2 * i) + 1);

        ListIterator<EnrichmentItem> enrItems = node.getEnrichmentItemListOfNode().listIterator();
        while (enrItems.hasNext()) {
          EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();

          ListIterator<EnrichmentFunction> enrFns = enrItem.getMyEnrichFns().listIterator();
          while (enrFns.hasNext()) {
            EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
            enrFn.findActiveEnrichmentItem(enrItem);

            if (e.isCohesiveCrackSplited() && e.isPartitioned() && dg.getPosition() == -1) {
              phiGP = 0.0;
            } else if (!e.isCohesiveCrackSplited() && e.isPartitioned() && dg.getPosition() == -1) {
              phiGP = 0.0;
            } else if (!e.isCohesiveCrackSplited() && !e.isPartitioned() && !e.belongsToPositiveOmega()) {
              phiGP = 0.0;
            } else {
              phiGP = 1.0;
            }

            gradPhiGP = enrFn.evaluateYourGradAt(gaussPoint);
            dPhidXGP = gradPhiGP.getElement(0, 0);
            dPhidYGP = gradPhiGP.getElement(1, 0);

            double a = dNdX * (phiGP) + nx * dPhidXGP;
            double b = dNdY * (phiGP) + nx * dPhidYGP;

            temp = new IMatrix(3, 2);
            temp.setElement(0, 0, a);
            temp.setElement(0, 1, 0.0);
            temp.setElement(1, 0, 0.0);
            temp.setElement(1, 1, b);
            temp.setElement(2, 0, b);
            temp.setElement(2, 1, a);

            ba.followedByAtRight(temp);
          }
        }
      }
    }
    return ba;
  }

  /**
   * @param a a
   * @param e element
   * @return matrix
   */
  public IMatrix getEnrichedBmatrixAt(double[] a, XfemElement e) {
    // computes the enriched part of B matrix --> Ba
    IVector cartesianNodePoint = e.getCartesianPointCoords(a);
    IPoint3d cartesianNdPoint = new IPoint3d(cartesianNodePoint.getElement(0), cartesianNodePoint.getElement(1),
        cartesianNodePoint.getElement(2));
    IMatrix ba = new IMatrix(1, 1);
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    IVector shapeFunctionAtX = shape.getShapeFunction(a, cartesianNodalCoordsMatrix);
    IMatrix derivedShapeFunctionAtX = shape.getDerivedShapeFunction(a, cartesianNodalCoordsMatrix);
    IMatrix secondDerivedShapeFunctionAtX = shape.getSecondDerivedShapeFunction(a, cartesianNodalCoordsMatrix);
    IMatrix buAtX = analysisModel.getInternalVariablesOperator(derivedShapeFunctionAtX, secondDerivedShapeFunctionAtX,
        shapeFunctionAtX, cartesianNodalCoordsMatrix);
    IMatrix gradPhiGP = null; // gradient of enrichment function at gauss
    // point
    IMatrix temp = null;
    double nx, dNdX, dNdY, phiGP, dPhidXGP, dPhidYGP;
    ArrayList<ElementNode> nodes = e.getIncidence();
    for (int i = 0; i < nodes.size(); i++) {
      XfemElementNode node = (XfemElementNode) nodes.get(i);
      if (node.getIsEnriched()) {
        nx = shapeFunctionAtX.getElement(i);
        dNdX = buAtX.getElement(0, 2 * i);
        dNdY = buAtX.getElement(1, (2 * i) + 1);
        int nodePosition = node.getPosition();

        ListIterator<EnrichmentItem> enrItems = node.getEnrichmentItemListOfNode().listIterator();
        while (enrItems.hasNext()) {
          EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();

          ListIterator<EnrichmentFunction> enrFns = enrItem.getMyEnrichFns().listIterator();
          while (enrFns.hasNext()) {
            EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
            enrFn.findActiveEnrichmentItem(enrItem);

            if (e.isCohesiveCrackSplited() && e.isPartitioned() && nodePosition == -1) {
              phiGP = 0.0;
            } else if (!e.isCohesiveCrackSplited() && e.isPartitioned() && nodePosition == -1) {
              phiGP = 0.0;
            } else if (!e.isCohesiveCrackSplited() && !e.isPartitioned() && !e.belongsToPositiveOmega()) {
              phiGP = 0.0;
            } else {
              phiGP = 1.0;
            }

            gradPhiGP = enrFn.evaluateYourGradAt(cartesianNdPoint);
            dPhidXGP = gradPhiGP.getElement(0, 0);
            dPhidYGP = gradPhiGP.getElement(1, 0);

            double valueA = dNdX * (phiGP) + nx * dPhidXGP;
            double valueB = dNdY * (phiGP) + nx * dPhidYGP;

            temp = new IMatrix(3, 2);
            temp.setElement(0, 0, valueA);
            temp.setElement(0, 1, 0.0);
            temp.setElement(1, 0, 0.0);
            temp.setElement(1, 1, valueB);
            temp.setElement(2, 0, valueB);
            temp.setElement(2, 1, valueA);

            ba.followedByAtRight(temp);
          }
        }
      }
    }
    return ba;
  }

  /**
   * @param e element
   * @return vector
   * @throws Exception e
   */
  public IVector getStandardF(XfemElement e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfStandardDOFs();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    List<Degeneration> dgs = ((ParametricElement) e).getDegenerations();
    int lastPosition = ((ParametricElement) e).getDegenerations().size() - 1;
    List<Degeneration> dgns = new ArrayList<Degeneration>();
    for (int i = 0; i < lastPosition - 1; i++) {
      dgns.add(dgs.get(i));
    }
    ListIterator<Degeneration> gns;
    if (e.isCohesiveCrackSplited() || e.isCohesiveCrackOnEdge() || e.isCohesiveCrackOnNode()) {
      gns = dgns.listIterator();
    } else {
      gns = dgs.listIterator();
    }
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = (Degeneration) gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector f = new IVector(numberOfDegreesOfFreedom);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
      IMatrix matrixB = this.getStandardBmatrixAt(degeneration, e);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.transpose();
      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      internalForce.add(f);
    }
    return internalForce;
  }

  /**
   * @param e element
   * @return vector
   * @throws Exception e
   */
  public IVector getEnrichedF(XfemElement e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfEnrichedDOFs();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    List<Degeneration> dgs = ((ParametricElement) e).getDegenerations();
    int lastPosition = ((ParametricElement) e).getDegenerations().size() - 1;
    List<Degeneration> dgns2D = new ArrayList<Degeneration>();
    List<Degeneration> dgns1D = new ArrayList<Degeneration>();
    for (int i = 0; i < lastPosition - 1; i++) {
      dgns2D.add(dgs.get(i));
    }
    for (int j = lastPosition - 1; j <= lastPosition; j++) {
      dgns1D.add(dgs.get(j));
    }
    ListIterator<Degeneration> gns;
    if (e.isCohesiveCrackSplited() || e.isCohesiveCrackOnEdge() || e.isCohesiveCrackOnNode()) {
      gns = dgns2D.listIterator();
    } else {
      gns = dgs.listIterator();
    }
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    if (!e.isCohesiveCrackSplited() && !e.isCohesiveCrackOnEdge() && !e.isCohesiveCrackOnNode()) {
      gns = dgs.listIterator(0);
      while (gns.hasNext()) {
        Degeneration degeneration = (Degeneration) gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
        IVector f = new IVector(numberOfDegreesOfFreedom);
        double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
            degeneration.getGeometricProperties());
        IMatrix matrixB = null;
        matrixB = this.getEnrichedBmatrixAt(degeneration, e);
        matrixB = degeneration.internalVariableOperatorModifier(matrixB);
        matrixB.transpose();
        f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
        double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
        double weight = degeneration.getRepresentation().getWeight();
        double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
        f.scale(integrationCoef);
        internalForce.add(f);
      }
    } else if (e.isCohesiveCrackSplited() || e.isPartitioned() || e.isCohesiveCrackOnEdge()
        || e.isCohesiveCrackOnNode()) {
      gns = dgns2D.listIterator(0);
      while (gns.hasNext()) {
        Degeneration degeneration = (Degeneration) gns.next();
        if (((XfemPrescribedDegeneration) degeneration).getPosition() == 1) {
          double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
          IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
          IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
          IVector f = new IVector(numberOfDegreesOfFreedom);
          double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
              degeneration.getGeometricProperties());
          IMatrix matrixB = this.getEnrichedBmatrixAt(degeneration, e);
          matrixB = degeneration.internalVariableOperatorModifier(matrixB);
          matrixB.transpose();
          f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
          double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
          double weight = degeneration.getRepresentation().getWeight();
          double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
          f.scale(integrationCoef);
          internalForce.add(f);
        }
      }
    }

    if (e.isCohesiveCrackSplited() || e.isPartitioned() || e.isCohesiveCrackOnEdge() || e.isCohesiveCrackOnNode()) {

      CrackTip crackTip = null;
      ListIterator<EnrichmentItem> enrItems = e.getEnrichmentItemList().listIterator();
      while (enrItems.hasNext()) {
        EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
        if (enrItem instanceof CrackTip) {
          crackTip = (CrackTip) enrItem;
        }
      }
      IVector normal = ((XfemElement) e).getMyCrackNormalVector();
      if (normal == null) {
        normal = crackTip.getNormalCrackVector();
      }
      IVector tangent = new IVector(3);
      tangent.setElement(0, normal.getElement(1));
      tangent.setElement(1, -normal.getElement(0));

      int nbOfEnrDOFs = e.getNumberOfEnrichedDOFs();
      IVector cohesiveCrackInternalForce = new IVector(nbOfEnrDOFs);
      cohesiveCrackInternalForce.zero();
      ListIterator<Degeneration> gns1D = dgns1D.listIterator();
      // ///////////////////////////////////////////////////////////////////////////////
      System.out.print(" " + e.getLabel());
      // ///////////////////////////////////////////////////////////////////////////////
      while (gns1D.hasNext()) {
        Degeneration degeneration = (Degeneration) gns1D.next();
        IPoint3d p = new IPoint3d(degeneration.getRepresentation().getNaturalcoords().getCsi1(),
            degeneration.getRepresentation().getNaturalcoords().getCsi2());
        IVector unt = e.getCohesiveCrackDisplacementsAt(p);
        AnalysisModel aModel = degeneration.getRepresentation().getAnalysisModel();
        Material mater = degeneration.getMaterial();
        HashMap<Object, Object> cv = degeneration.getRepresentation().getConstitutiveVariables();
        HashMap<Object, Object> pv = degeneration.getRepresentation().getPreviousVariables();
        // ////////////////////////////////////////////////////////////////////////////////////////
        System.out.print(" " + degeneration.getLabel() + "=");
        // ////////////////////////////////////////////////////////////////////////////////////////
        IVector tLocal = degeneration.getRepresentation().getCm().mountDualInternalVariableVector(unt, aModel, mater,
            cv, pv);
        IMatrix fInternal2 = this.getCohesiveCrackInternalForce(degeneration, e, normal, tLocal);
        IVector f2 = new IVector(e.getNumberOfEnrichedDOFs());
        for (int i = 0; i < f2.getSize(); i++) {
          f2.setElement(i, fInternal2.getElement(i, 0));
        }
        cohesiveCrackInternalForce.add(f2);
      }
      int initialPosition = 0;
      int finalPosition = e.getNumberOfEnrichedDOFs();
      for (int k = initialPosition; k < finalPosition; k++) {
        double temp1 = internalForce.getElement(k);
        double temp2 = cohesiveCrackInternalForce.getElement(k);
        internalForce.setElement(k, temp1 + temp2);
      }
    }
    return internalForce;
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e element
   * @return matrix
   */
  public IMatrix getEnrichedNmatrixAt1Ddomain(Degeneration gaussPoint, XfemElement e) {
    IMatrix nMatrix = new IMatrix(1, 1);
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    double n;
    ArrayList<ElementNode> nodes = e.getIncidence();
    for (int i = 0; i < nodes.size(); i++) {
      XfemElementNode node = (XfemElementNode) nodes.get(i);
      if (node.getIsEnriched()) {
        n = shapeFunction.getElement(i);

        IMatrix temp = new IMatrix(2, 2);
        temp.setElement(0, 0, n);
        temp.setElement(0, 1, 0.0);
        temp.setElement(1, 0, 0.0);
        temp.setElement(1, 1, n);
        nMatrix.followedByAtRight(temp);
      }
    }
    return nMatrix;
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e element
   * @param normalCrack normalCrack
   * @param tLocal local
   * @return matrix
   */
  public IMatrix getCohesiveCrackInternalForce(Degeneration gaussPoint, XfemElement e, IVector normalCrack,
      IVector tLocal) {
    double sigma = tLocal.getElement(0);
    double tau = tLocal.getElement(1);
    double nx = normalCrack.getElement(0);
    double ny = normalCrack.getElement(1);
    double tx = normalCrack.getElement(1);
    double ty = -1.0 * normalCrack.getElement(0);

    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    AnalysisModel analysisModel = e.getAnalysisModel();

    double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
        gaussPoint.getGeometricProperties());
    double weight = gaussPoint.getRepresentation().getWeight();
    double integrationCoef = (intFactor * weight);

    IMatrix f = new IMatrix(1, 1);
    double n = 0;
    double fx = 0;
    double fy = 0;
    int i = 0;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XfemElementNode node = (XfemElementNode) nodes.next();
      if (node.getIsEnriched()) {
        n = shapeFunction.getElement(i);
        fx = (n * (tau * tx + sigma * nx) * integrationCoef);
        fy = (n * (tau * ty + sigma * ny) * integrationCoef);

        IMatrix fAux = new IMatrix(2, 1);
        fAux.setElement(0, 0, fx);
        fAux.setElement(1, 0, fy);

        f.followedByBottom(fAux);
      }
      i++;
    }
    return f;
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e elenent
   * @param normalCrack normalCrack
   * @param tLocal tLocal
   * @return matrix
   */
  public IMatrix getCohesiveCrackIncrementalC(Degeneration gaussPoint, XfemElement e, IVector normalCrack,
      IMatrix tLocal) {
    double tn = tLocal.getElement(0, 0);
    double ts = tLocal.getElement(1, 1);
    double nx = normalCrack.getElement(0);
    double ny = normalCrack.getElement(1);
    double tx = normalCrack.getElement(1);
    double ty = -1.0 * normalCrack.getElement(0);

    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = gaussPoint.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    AnalysisModel analysisModel = e.getAnalysisModel();

    double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix,
        gaussPoint.getGeometricProperties());
    double weight = gaussPoint.getRepresentation().getWeight();
    double integrationCoef = (intFactor * weight);

    double tg11 = tx * ts * tx + nx * tn * nx;
    double tg12 = tx * ts * ty + nx * tn * ny;
    double tg21 = ty * ts * tx + ny * tn * nx;
    double tg22 = ty * ts * ty + ny * tn * ny;

    IMatrix tg = new IMatrix(2, 2);
    tg.setElement(0, 0, tg11);
    tg.setElement(0, 1, tg12);
    tg.setElement(1, 0, tg21);
    tg.setElement(1, 1, tg22);

    IMatrix normal = new IMatrix(1, 1);
    double n = 0;
    int i = 0;
    ListIterator<ElementNode> nodes = e.getIncidence().listIterator();
    while (nodes.hasNext()) {
      XfemElementNode node = (XfemElementNode) nodes.next();
      if (node.getIsEnriched()) {
        n = shapeFunction.getElement(i);
        IMatrix nAux = new IMatrix(2, 2);
        nAux.setElement(0, 0, n);
        nAux.setElement(0, 1, 0);
        nAux.setElement(1, 0, 0);
        nAux.setElement(1, 1, n);
        normal.followedByAtRight(nAux);
      }
      i++;
    }

    IMatrix k = new IMatrix(normal.getNumCol(), normal.getNumCol());
    IMatrix kAux = new IMatrix(k.getNumCol(), normal.getNumRow());
    kAux.mulTransposeLeft(normal, tg);
    k.mul(kAux, normal);
    k.scale(integrationCoef);

    return k;
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e element
   * @return matrix
   */
  public IMatrix getEnrichedNmatrixAboveCrack(Degeneration gaussPoint, XfemElement e) {
    IMatrix nMatrix = new IMatrix(1, 1);
    XfemPrescribedDegeneration dg = (XfemPrescribedDegeneration) gaussPoint;
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunction = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    double ni, phiGP;
    ArrayList<ElementNode> nodes = e.getIncidence();
    for (int i = 0; i < nodes.size(); i++) {
      XfemElementNode node = (XfemElementNode) nodes.get(i);
      if (node.getIsEnriched()) {
        ni = shapeFunction.getElement(i);
        ListIterator<EnrichmentItem> enrItems = node.getEnrichmentItemListOfNode().listIterator();
        while (enrItems.hasNext()) {
          EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
          ListIterator<EnrichmentFunction> enrFns = enrItem.getMyEnrichFns().listIterator();
          while (enrFns.hasNext()) {
            EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
            enrFn.findActiveEnrichmentItem(enrItem);
            phiGP = 1.0;
            double a = ni * (phiGP);
            IMatrix temp = new IMatrix(2, 2);
            temp.setElement(0, 0, a);
            temp.setElement(0, 1, 0.0);
            temp.setElement(1, 0, 0.0);
            temp.setElement(1, 1, a);
            nMatrix.followedByAtRight(temp);
          }
        }
      }
    }
    return nMatrix;
  }

  /**
   * @param gaussPoint gaussPoint
   * @param e element
   * @return matrix
   */
  public IMatrix getEnrichedNmatrixBelowCrack(Degeneration gaussPoint, XfemElement e) {
    IMatrix nMatrix = new IMatrix(1, 1);
    XfemPrescribedDegeneration dg = (XfemPrescribedDegeneration) gaussPoint;
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    double[] naturalCoords = dg.getRepresentation().getNaturalcoords().toDouble();
    IVector shapeFunction = e.getShape().getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
    double ni, phiGP;
    ArrayList<ElementNode> nodes = e.getIncidence();
    for (int i = 0; i < nodes.size(); i++) {
      XfemElementNode node = (XfemElementNode) nodes.get(i);
      if (node.getIsEnriched()) {
        ni = shapeFunction.getElement(i);
        ListIterator<EnrichmentItem> enrItems = node.getEnrichmentItemListOfNode().listIterator();
        while (enrItems.hasNext()) {
          EnrichmentItem enrItem = (EnrichmentItem) enrItems.next();
          ListIterator<EnrichmentFunction> enrFns = enrItem.getMyEnrichFns().listIterator();
          while (enrFns.hasNext()) {
            EnrichmentFunction enrFn = (EnrichmentFunction) enrFns.next();
            enrFn.findActiveEnrichmentItem(enrItem);
            phiGP = 0.0;
            double a = ni * (phiGP);
            IMatrix temp = new IMatrix(2, 2);
            temp.setElement(0, 0, a);
            temp.setElement(0, 1, 0.0);
            temp.setElement(1, 0, 0.0);
            temp.setElement(1, 1, a);
            nMatrix.followedByAtRight(temp);
          }
        }
      }
    }
    return nMatrix;
  }

}
