package br.ufmg.dees.insane.model.femmodel.problemdriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.material.Material;
import br.ufmg.dees.insane.materialmedia.material.TemperatureDependable;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaTempDepIniStrainEquivNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.AreaTempDepTempVarEquivnodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementAreaTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLineTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeInitialStrainLoad;
import br.ufmg.dees.insane.model.femmodel.load.ElementVolumeTemperatureVariationLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineTempDepIniStrainEquivNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineTempDepTempVarEquivnodalValue;
import br.ufmg.dees.insane.model.femmodel.load.PointEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeTempDepIniStrainEquivNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.VolumeTempDepTempVarEquivnodalValue;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;

public class TempDepParametric extends Parametric {
  
  private static final long serialVersionUID = 1L;

  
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
    //Update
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
  public String getLabel() {
    return "TempDepParametric";
  }
  
  @Override
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix stiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    TemperatureDependable material = (TemperatureDependable)(e.getDegenerations().get(0).getMaterial());
    int tempDepIntOrder = this.calculateIntegrationOrder(shape, material);
    this.checkAndUpdateIntegrationOrder((ParametricElement)e, tempDepIntOrder);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      ArrayList<ElementNode> incidence = e.getIncidence();      
      IVector nodalTemperatures = new IVector(incidence.size());
      for (int i = 0; i < incidence.size(); i++) {
        ElementNode en = e.getNode(i);
        double temperature = en.getElementNodeValues(ElementNode.TEMPERATURE).getDoublePointValue(0);
        nodalTemperatures.setElement(i, temperature);
      }
      double tempAtGaussPoint = shapeFunction.dot(nodalTemperatures);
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
      IMatrix matrixC = degeneration.mountC();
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
    return (finalStiffnessMatrix);
  }

  @SuppressWarnings("unchecked")
  @Override
  public IVector getE(Element e) {
    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());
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
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Line Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_INITIAL_INTERNAL_VARIABLE)) {
      ArrayList<ElementLineInitialStrainLoad> initialVariables = (ArrayList<ElementLineInitialStrainLoad>) e.getElementValues().get(Element.LINE_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementLineInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineTempDepIniStrainEquivNodalValue equivalenteNodalValues = new LineTempDepIniStrainEquivNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_TEMPERATURE_VARIATION)) {
      ArrayList<ElementLineTemperatureVariationLoad> dualVariables = (ArrayList<ElementLineTemperatureVariationLoad>) e.getElementValues().get(Element.LINE_TEMPERATURE_VARIATION);
      Iterator<ElementLineTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        LineTempDepTempVarEquivnodalValue equivalenteNodalValues = new LineTempDepTempVarEquivnodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Area Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Area Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_INITIAL_INTERNAL_VARIABLE)) {
      ArrayList<ElementAreaInitialStrainLoad> initialVariables = (ArrayList<ElementAreaInitialStrainLoad>) e.getElementValues().get(Element.AREA_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementAreaInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaTempDepIniStrainEquivNodalValue equivalenteNodalValues = new AreaTempDepIniStrainEquivNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Area Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.AREA_TEMPERATURE_VARIATION)) {
      ArrayList<ElementAreaTemperatureVariationLoad> dualVariables = (ArrayList<ElementAreaTemperatureVariationLoad>) e.getElementValues().get(Element.AREA_TEMPERATURE_VARIATION);
      Iterator<ElementAreaTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        AreaTempDepTempVarEquivnodalValue equivalenteNodalValues = new AreaTempDepTempVarEquivnodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Volume Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.VOLUME_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValue equivalenteNodalValues = new VolumeEquivalentNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Volume Initial Strain Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_INITIAL_INTERNAL_VARIABLE)) {
      ArrayList<ElementVolumeInitialStrainLoad> initialVariables = (ArrayList<ElementVolumeInitialStrainLoad>) e.getElementValues().get(Element.VOLUME_INITIAL_INTERNAL_VARIABLE);
      Iterator<ElementVolumeInitialStrainLoad> it = initialVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeTempDepIniStrainEquivNodalValue equivalenteNodalValues = new VolumeTempDepIniStrainEquivNodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
      }
    }

    // add Volume Temperature Variation Equivalent Node Values
    if (e.elementValuesContainsKey(Element.VOLUME_TEMPERATURE_VARIATION)) {
      ArrayList<ElementVolumeTemperatureVariationLoad> dualVariables = (ArrayList<ElementVolumeTemperatureVariationLoad>) e.getElementValues().get(Element.VOLUME_TEMPERATURE_VARIATION);
      Iterator<ElementVolumeTemperatureVariationLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        VolumeTempDepTempVarEquivnodalValue equivalenteNodalValues = new VolumeTempDepTempVarEquivnodalValue(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());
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
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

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
    return internalForce;
  }

  @Override
  public IMatrix getA(Element e) {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalMassMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    AnalysisModel analysisModel = e.getAnalysisModel();
    NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    IMatrix points = shape.getIntegrationPointsNaturalCoords();
    IVector weights = shape.getIntegrationPointsWeights();

    for (int i = 0; i < weights.getSize(); i++) {
      double[] naturalCoords = new double[points.getNumRow()];
      points.getColumn(i, naturalCoords);
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      // calculating the {N.transpose() * N} product
      IMatrix massMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
      massMatrix.mulTransposeLeft(matrixN, matrixN);
      // rotating from local axis to global axis
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      massMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(massMatrix);
      // scaling by integration factor, jacobian, rho and weight
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties());
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double rho = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DENSITY);
      double weight = weights.getElement(i);
      matrixT.scale(intFactor * jac * rho * weight);
      // adding to element's matrix
      finalMassMatrix.add(matrixT);
    }
    return (finalMassMatrix);
  }

  @Override
  public IMatrix getB(Element e) {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalDampMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    AnalysisModel analysisModel = e.getAnalysisModel();
    NaturalCoordsShape shape = (NaturalCoordsShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    IMatrix points = shape.getIntegrationPointsNaturalCoords();
    IVector weights = shape.getIntegrationPointsWeights();

    for (int i = 0; i < weights.getSize(); i++) {
      double[] naturalCoords = new double[points.getNumRow()];
      points.getColumn(i, naturalCoords);
      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix matrixN = analysisModel.getStateVariablesOperator(derivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
      // calculating the {N.transpose() * N} product
      IMatrix dampMatrix = new IMatrix(matrixN.getNumCol(), matrixN.getNumCol());
      dampMatrix.mulTransposeLeft(matrixN, matrixN);
      // rotating from local axis to global axis
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      dampMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(dampMatrix);
      // scaling by integration factor, jacobian, damping factor and weight
      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, e.getDegenerations().get(0).getGeometricProperties());
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
      double dampFactor = e.getDegenerations().get(0).getMaterial().getMaterialValues(Material.DAMPING_FACTOR);
      double weight = weights.getElement(i);
      matrixT.scale(intFactor * jac * dampFactor * weight);
      // adding to element's matrix
      finalDampMatrix.add(matrixT);
    }
    return finalDampMatrix;
  }

}
