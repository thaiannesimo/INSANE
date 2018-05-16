package br.ufmg.dees.insane.model.gfemmodel.problemdriver.globallocal;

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
import br.ufmg.dees.insane.materialmedia.degeneration.GlobalLocalDegeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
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
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.newgeneralvalue.NewEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.gfemmodel.newgeneralvalue.NewLineEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.gfemmodel.shape.NewEnrichedShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.values.PointValue;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

public class GfemParametricNotNestedIntegration extends SolidMech {

  private static final long serialVersionUID = 1L;

  // # BEGIN METHODS #

  @Override
  public String getLabel() {
    return "GFemParametricNotNestedIntegration";
  }

  @Override
  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    GFemAnalysisModel analysisModel = (GFemAnalysisModel) e.getAnalysisModel();
    NewEnrichedShape shape = (NewEnrichedShape) e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
      Element eSon = (Element) ((GlobalLocalDegeneration) degeneration)
          .getDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT);
      IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, e, eSon);
      final IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, e, eSon);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction,
          shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      IMatrix stiffnessMatrix = new IMatrix(matrixB.getNumCol(), matrixB.getNumCol());
      IMatrix matrixC = degeneration.mountC();
      IMatrix k1 = new IMatrix(matrixB.getNumCol(), matrixC.getNumCol());
      k1.mulTransposeLeft(matrixB, matrixC);
      stiffnessMatrix.mul(k1, matrixB);
      double integrationFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
      double weight = degeneration.getRepresentation().getWeight();
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      double coeff = e.getElmCoefficient();
      stiffnessMatrix.setScale(weight * jac * integrationFactor * coeff);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      stiffnessMatrix.mul(matrixT);
      matrixT.transpose();
      matrixT.mul(stiffnessMatrix);
      finalStiffnessMatrix.add(matrixT);
    }
    return (finalStiffnessMatrix);
  }

  @Override
  public IMatrix getCpm(Element e) throws Exception {

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

//    // add Point Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues()
//          .get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
//      Iterator<PointValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        PointValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }
//
//    // add Line Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }

    // add Line Equivalent Node Values for Global Local solution
    if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
      // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
      // e.getElementValues("BOUNDARY_INFORMATION");
      NewEquivalentNodalGeneralValue equivalenteNodalValues = new NewLineEquivalentNodalGeneralValue(e, null);
      finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPmFromElement());
    }

//    // add Area Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }
//
//    // add Volume Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }
    
    return finalStiffnessMatrixPm;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

//    // add Point Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues()
//          .get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
//      Iterator<PointValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        PointValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }
//
//    // add Line Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }

    // add Line Equivalent Node Values for Global Local solution
    if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
      // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
      // e.getElementValues("BOUNDARY_INFORMATION");
      NewEquivalentNodalGeneralValue equivalenteNodalValues = new NewLineEquivalentNodalGeneralValue(e, null);
      finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixCauchy());
    }

//    // add Area Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }
//
//    // add Volume Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
//        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
//      }
//    }

    return finalStiffnessMatrixPm;
  }

  @Override
  public IVector getRpm(Element e) {

    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());

//    // add Point Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues()
//          .get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
//      Iterator<PointValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        PointValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
//        // if (((GFemElement)
//        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
//        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
//        // }
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }
//
//    // add Line Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }

    // add Line Equivalent Node Values for Global Local solution
    if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
      // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
      // e.getElementValues("BOUNDARY_INFORMATION");
      NewEquivalentNodalGeneralValue equivalenteNodalValues = new NewLineEquivalentNodalGeneralValue(e, null);
      e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
    }

//    // add Area Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
//        // if (((GFemElement)
//        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
//        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
//        // }
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }
//
//    // add Volume Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
//        // if (((GFemElement)
//        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
//        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
//        // }
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }
    
    return e1;
  }

  @Override
  public IVector getRpmCauchy(Element e) {

    IVector e1 = new IVector(e.getNumberOfDegreesOfFreedom());

//    // add Point Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues()
//          .get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
//      Iterator<PointValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        PointValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
//        // if (((GFemElement)
//        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
//        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
//        // }
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }
//
//    // add Line Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new LineEquivalentNodalGeneralValue(e, el);
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }

    // add Line Equivalent Node Values for Global Local solution
    if (e.elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT) && !(((GFemElement) e).isStep3())) {
      // ArrayList<Integer> boundaryInformation = (ArrayList<Integer>)
      // e.getElementValues("BOUNDARY_INFORMATION");
      NewEquivalentNodalGeneralValue equivalenteNodalValues = new NewLineEquivalentNodalGeneralValue(e, null);
      e1.add(equivalenteNodalValues.getCauchyIntegral());
    }

//    // add Area Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.AREA_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new AreaEquivalentNodalGeneralValue(e, el);
//        // if (((GFemElement)
//        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
//        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
//        // }
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }
//
//    // add Volume Equivalent Node Values
//    if (e.elementValuesContainsKey(Element.VOLUME_DUAL_VARIABLE_RESTRAINT)) {
//      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues()
//          .get(Element.VOLUME_DUAL_VARIABLE_RESTRAINT);
//      Iterator<ElementValue> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementValue el = it.next();
//        EquivalentNodalGeneralValue equivalenteNodalValues = new VolumeEquivalentNodalGeneralValue(e, el);
//        // if (((GFemElement)
//        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
//        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
//        // }
//        e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
//      }
//    }
    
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
      Element eSon = (Element) ((GlobalLocalDegeneration) degeneration)
          .getDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT);
      IMatrix shapeFunction = ((NewEnrichedShape) shape).getShapeFunction(naturalCoords, e, eSon);
      final IMatrix originalDerivedShapeFunction = ((NewEnrichedShape) shape).getOriginalShape()
          .getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IMatrix derivedShapeFunction = ((NewEnrichedShape) shape).getDerivedShapeFunction(naturalCoords, e, eSon);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords,
          cartesianNodalCoordsMatrix);

      IVector f = new IVector(numberOfDegreesOfFreedom);
      final double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix,
          degeneration.getGeometricProperties());
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction,
          shapeFunction, cartesianNodalCoordsMatrix);
      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
      matrixB.transpose();
      IVector stress = new IVector(((GlobalLocalDegeneration) gns).mountDualInternalVariableVector(((GFemElement) e).getPointInternalVariables2(naturalCoords, eSon)));
      f.mul(matrixB, ((GlobalLocalDegeneration) gns)
          .mountDualInternalVariableVector(((GFemElement) e).getPointInternalVariables2(naturalCoords, eSon)));
      double jac = analysisModel.getJacobianTransformation(originalDerivedShapeFunction, cartesianNodalCoordsMatrix);
      double weight = degeneration.getRepresentation().getWeight();
      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
      f.scale(integrationCoef);
      IMatrix matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
      matrixT.transpose();
      internalForce.add(matrixT.mul(f));
    }
    // Updating the constitutive variables of the local degenerations
    // ListIterator<Degeneration> gnsAdditional = ((GFemElement)
    // e).getAdditionalDegenerations().listIterator();
    // while (gnsAdditional.hasNext()) {
    // Degeneration degeneration = gnsAdditional.next();
    // Element eSon = (Element)((GlobalLocalDegeneration)
    // degeneration).getDegenerationElements(GlobalLocalDegeneration.LOCAL_ELEMENT);
    // IVector stress = ((GlobalLocalDegeneration)
    // gnsAdditional).mountDualInternalVariableVectorAdditionalRepresentation(((GFemElement)
    // e).getPointInternalVariablesAdditionalRepresentation(naturalCoords, eSon)));
    // }

    return internalForce;
  }

  @Override
  @SuppressWarnings("unchecked")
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
        // if (((GFemElement)
        // e).elementValuesContainsKey(GFemElement.GLOBAL_ELEMENT)) {
        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValuesFromElement());
        // }
      }
    }

    // add Line Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues()
          .get(Element.LINE_DUAL_VARIABLE);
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
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues()
          .get(Element.AREA_DUAL_VARIABLE);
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
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues()
          .get(Element.VOLUME_DUAL_VARIABLE);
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

    return e1;
  }

  @Override
  public IMatrix getA(Element e) {
    return null;
  }

  @Override
  public IMatrix getB(Element e) {
    return null;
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
  public boolean isCombinable(AnalysisModel am) {
    if (am instanceof Line || am instanceof Plane || am instanceof PolarPlane || am instanceof KirchhoffPlate
        || am instanceof ReissnerMindlinPlate || am instanceof TimoshenkoSpaceFrame || am instanceof EulerSpaceFrame
        || am instanceof Solid) {
      return true;
    }
    return false;
  }

  // # END METHODS #

}
