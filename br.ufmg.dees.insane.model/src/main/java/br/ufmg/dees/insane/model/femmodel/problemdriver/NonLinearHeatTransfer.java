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

package br.ufmg.dees.insane.model.femmodel.problemdriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.analysismodel.HeatTransfer;
import br.ufmg.dees.insane.analysismodel.HeatTransferAxisymmetric;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.TemperatureDependable;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

/**
 * A class defining a non-linear heat transfer problem driver.
 * @author Luciana Camara, Roque Pitangueira
 * @since May 2005
 */
public class NonLinearHeatTransfer extends HeatTransferPd {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "NonLinearHeatTransfer";
  } 
  
  /**
   * Verify the need to change the number of Gauss points and correct if necessary.
   * @param e
   * @param newIntegrationOrder
   */
  private void checkAndUpdateIntegrationOrder(ParametricElement e, int newIntegrationOrder) {
    boolean needUpdate = false;
    
    // Get the integration order vector
    int[] actualIntegrationOrder = e.getIntegrationOrder();
    
    // Modify the integration order vector
    for (int i=0; i < actualIntegrationOrder.length ; i++) {
      if(actualIntegrationOrder[i] != 0 && actualIntegrationOrder[i] < newIntegrationOrder){
        actualIntegrationOrder[i] = newIntegrationOrder;
        needUpdate = true;
      }      
    }
    //Init the degenerations to its correct coordinates.
    if(needUpdate == true) {
      e.init();
    }
  }
  
  
  /**
   * Calculates the minimum number of points integrate the stiffness matrix exactly.
   * @param e A parametric element.
   * @return The minimum number of Gauss points.
   */
  private int calculateIntegrationOrder(Shape shape, TemperatureDependable material) {    
    int shapeOrder = ((NaturalCoordsShape)shape).getMaxPolynomialOrder();    
    int constitutiveVariableOrder = material.getTemperatureDependenceIntegrationOrder();
    int integrandOrder = 2*shapeOrder + constitutiveVariableOrder * shapeOrder;
    int numberOfGaussPoints = (int) Math.ceil((integrandOrder + 1.0) / 2.0);
    return numberOfGaussPoints;
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix secantStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix tangentStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalSecantStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalTangentStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    TemperatureDependable material = (TemperatureDependable)(e.getDegenerations().get(0).getMaterial());
    int tempDepIntOrder = this.calculateIntegrationOrder(shape, material);
    this.checkAndUpdateIntegrationOrder((ParametricElement)e, tempDepIntOrder);
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();    
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector stateVariables = new IVector(e.getStateVariables());
      double tempAtGaussPoint = shapeFunction.dot(stateVariables);
      ((TemperatureDependable)(degeneration.getMaterial())).setTemperature(tempAtGaussPoint);      
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix transformationMatrix;
      transformationMatrix = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(transformationMatrix);
      IMatrix matrixCs = degeneration.mountCs();
      IMatrix matrixCt = degeneration.mountCt();
      IMatrix secantk1 = new IMatrix(numberOfDegreesOfFreedom, matrixCs.getNumCol());
      IMatrix tangentk1 = new IMatrix(numberOfDegreesOfFreedom, matrixCt.getNumCol());
      secantk1.mulTransposeLeft(matrixB, matrixCs);
      tangentk1.mulTransposeLeft(matrixB, matrixCt);
      secantStiffnessMatrix.mul(secantk1, matrixB);
      tangentStiffnessMatrix.mul(tangentk1, matrixB);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      secantStiffnessMatrix.setScale(weight * jac * intFactor * coeff);
      tangentStiffnessMatrix.setScale(weight * jac * intFactor * coeff);      
      IMatrix stateVarTimesN = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      stateVarTimesN.mul(stateVariables, shapeFunction);
      tangentStiffnessMatrix.mul(stateVarTimesN);
      finalSecantStiffnessMatrix.add(secantStiffnessMatrix);
      finalTangentStiffnessMatrix.add(tangentStiffnessMatrix);
    }
    
    EquivalentNodalValue equivalenteNodalValues = null;

    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad pl = it.next();
        if (pl.getLoads().getSize() > 1) {
          IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
          // point load natural coordinates in the parent element system
          double[] rst = e.getNaturalCoords(pl.getCoord()).getCoords();    
          IMatrix loadDerivedShapeFunc = shape.getDerivedShapeFunction(rst, cartesianNodalCoordsMatrix);
          IVector loadShapeFunction = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          IMatrix matrixN = analysisModel.getStateVariablesOperator(loadDerivedShapeFunc, loadShapeFunction, cartesianNodalCoordsMatrix);
          IMatrix Ntransp = new IMatrix (matrixN);
          Ntransp.transpose(matrixN);
          convStiff.mul(Ntransp, matrixN);
          convStiff.scale(pl.getLoad(1));
          finalSecantStiffnessMatrix.add(convStiff);
        }
      }
    }
    
    
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          double axisymmetricIntegrationFactor;
          if (analysisModel instanceof HeatTransferAxisymmetric) {
            axisymmetricIntegrationFactor = analysisModel.getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
          } else {
            axisymmetricIntegrationFactor = 1.0;
          }
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load naturalsystem
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);

          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalSecantStiffnessMatrix.add(convStiff);
    }

    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();

        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalSecantStiffnessMatrix.add(convStiff);
    }
    IMatrix iterativeMatrix = new IMatrix(finalSecantStiffnessMatrix);
    iterativeMatrix.add(finalTangentStiffnessMatrix);    
    return iterativeMatrix;
  }
  
  @Override
  public IVector getF(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
    internalForce.zero();
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector stateVariables = new IVector(e.getStateVariables());
      double tempAtGaussPoint = shapeFunction.dot(stateVariables);      
      ((TemperatureDependable)(degeneration.getMaterial())).setTemperature(tempAtGaussPoint); 
      IMatrix matrixT;
      if (analysisModel instanceof ContactPointPlane) {
        double angle = ((Bar) e).getOrientation();
        matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
      } else {
        matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      }
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      matrixB.transpose();
      IVector f = new IVector(numberOfDegreesOfFreedom);
      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      internalForce.add(f);
    }
    //Adding the contribution from convective loads to the stiffness:
    EquivalentNodalValue equivalenteNodalValues = null;
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad pl = it.next();
        if (pl.getLoads().getSize() > 1) {
          IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
          // point load natural coordinates in the parent element system
          double[] rst = e.getNaturalCoords(pl.getCoord()).getCoords();    
          IMatrix loadDerivedShapeFunc = shape.getDerivedShapeFunction(rst, cartesianNodalCoordsMatrix);
          IVector loadShapeFunction = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          IMatrix matrixN = analysisModel.getStateVariablesOperator(loadDerivedShapeFunc, loadShapeFunction, cartesianNodalCoordsMatrix);
          IMatrix Ntransp = new IMatrix (matrixN);
          Ntransp.transpose(matrixN);
          convStiff.mul(Ntransp, matrixN);
          convStiff.scale(pl.getLoad(1));
          internalForce.add(convStiff.mul(new IVector(e.getStateVariables())));
        }
      }
    }
    
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          double axisymmetricIntegrationFactor;
          if (analysisModel instanceof HeatTransferAxisymmetric) {
            axisymmetricIntegrationFactor = analysisModel.getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
          } else {
            axisymmetricIntegrationFactor = 1.0;
          }
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load naturalsystem
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);

          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      internalForce.add(convStiff.mul(new IVector(e.getStateVariables())));
      
    }

    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();

        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      internalForce.add(convStiff.mul(new IVector(e.getStateVariables())));
    }
    return internalForce;
  }
  
  @Override
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix secantStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);    
    IMatrix finalSecantStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);    
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector stateVariables = new IVector(e.getStateVariables());
      double tempAtGaussPoint = shapeFunction.dot(stateVariables);
      ((TemperatureDependable)(degeneration.getMaterial())).setTemperature(tempAtGaussPoint);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix transformationMatrix;
      transformationMatrix = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(transformationMatrix);
      IMatrix matrixCs = degeneration.mountCs();
      IMatrix secantk1 = new IMatrix(numberOfDegreesOfFreedom, matrixCs.getNumCol());
      secantk1.mulTransposeLeft(matrixB, matrixCs);
      secantStiffnessMatrix.mul(secantk1, matrixB);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      secantStiffnessMatrix.setScale(weight * jac * intFactor * coeff);     
      finalSecantStiffnessMatrix.add(secantStiffnessMatrix);      
    }
    EquivalentNodalValue equivalenteNodalValues = null;
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad pl = it.next();
        if (pl.getLoads().getSize() > 1) {
        IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
        // point load natural coordinates in the parent element system
        double[] rst = e.getNaturalCoords(pl.getCoord()).getCoords();    
        IMatrix loadDerivedShapeFunc = shape.getDerivedShapeFunction(rst, cartesianNodalCoordsMatrix);
        IVector loadShapeFunction = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
        IMatrix matrixN = analysisModel.getStateVariablesOperator(loadDerivedShapeFunc, loadShapeFunction, cartesianNodalCoordsMatrix);
        IMatrix Ntransp = new IMatrix (matrixN);
        Ntransp.transpose(matrixN);
        convStiff.mul(Ntransp, matrixN);
        convStiff.scale(pl.getLoad(1));
        finalSecantStiffnessMatrix.add(convStiff);
        }
      }
    }
    
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          double axisymmetricIntegrationFactor;
          if (analysisModel instanceof HeatTransferAxisymmetric) {
            axisymmetricIntegrationFactor = analysisModel.getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
          } else {
            axisymmetricIntegrationFactor = 1.0;
          }
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load naturalsystem
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);

          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalSecantStiffnessMatrix.add(convStiff);
    }

    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();

        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalSecantStiffnessMatrix.add(convStiff);
    }
    return finalSecantStiffnessMatrix;
  }

  @Override
  //TODO: check method
  public IMatrix getTotalC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IVector stateVariables = new IVector(e.getStateVariables());
      double tempAtGaussPoint = shapeFunction.dot(stateVariables);
      ((TemperatureDependable)(degeneration.getMaterial())).setTemperature(tempAtGaussPoint);
      IMatrix matrixT;
      if (analysisModel instanceof ContactPointPlane) {
        double angle = ((Bar) e).getOrientation();
        matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
      } else {
        matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      }
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.mul(matrixT);
      IMatrix matrixC = degeneration.mountCs();
      IMatrix k1 = new IMatrix(numberOfDegreesOfFreedom, matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * intFactor * coeff);
      finalStiffnessMatrix.add(stiffnessMatrix);
    }
    
    EquivalentNodalValue equivalenteNodalValues = null;
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE)) {      
      ArrayList<PointLoad> dualVariables = (ArrayList<PointLoad>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE);
      Iterator<PointLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointLoad pl = it.next();
        if (pl.getLoads().getSize() > 1) {
          IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
          // point load natural coordinates in the parent element system
          double[] rst = e.getNaturalCoords(pl.getCoord()).getCoords();    
          IMatrix loadDerivedShapeFunc = shape.getDerivedShapeFunction(rst, cartesianNodalCoordsMatrix);
          IVector loadShapeFunction = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          IMatrix matrixN = analysisModel.getStateVariablesOperator(loadDerivedShapeFunc, loadShapeFunction, cartesianNodalCoordsMatrix);
          IMatrix Ntransp = new IMatrix (matrixN);
          Ntransp.transpose(matrixN);
          convStiff.mul(Ntransp, matrixN);
          convStiff.scale(pl.getLoad(1));
          finalStiffnessMatrix.add(convStiff);
        }
      }
    }
    
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          double axisymmetricIntegrationFactor;
          if (analysisModel instanceof HeatTransferAxisymmetric) {
            axisymmetricIntegrationFactor = analysisModel.getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
          } else {
            axisymmetricIntegrationFactor = 1.0;
          }
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load naturalsystem
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);

          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalStiffnessMatrix.add(convStiff);
    }

    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();

        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);

        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();

        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system

          IMatrix convStiffI = new IMatrix(n);
          convStiffI.transpose();
          convStiffI.mul(n);
          convStiffI.scale(h);
          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
          convStiff.add(convStiffI); // adds the contribution of each Gauss point
        }
      }
      finalStiffnessMatrix.add(convStiff);
    }
    return (finalStiffnessMatrix);
  }

  @Override
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof HeatTransfer) {
      return true;
    }
    return false;
  }

}