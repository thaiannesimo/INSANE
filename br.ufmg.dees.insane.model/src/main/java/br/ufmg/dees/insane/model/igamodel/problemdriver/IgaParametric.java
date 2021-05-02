package br.ufmg.dees.insane.model.igamodel.problemdriver;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.Axisymmetric;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.Hexahedral;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.element.Quadrilateral;
import br.ufmg.dees.insane.model.femmodel.element.QuadrilateralIga;
import br.ufmg.dees.insane.model.femmodel.element.Tetrahedral;
import br.ufmg.dees.insane.model.femmodel.element.Triangular;
import br.ufmg.dees.insane.model.femmodel.generalvalue.ElementValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.EquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.LineEquivalentNodalGeneralValue;
import br.ufmg.dees.insane.model.femmodel.generalvalue.PointEquivalentNodalGeneralValue;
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
import br.ufmg.dees.insane.model.gfemmodel.gfemelement.GFemElement;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.model.igamodel.generalvalue.EquivalentNodalGeneralValueIga;
import br.ufmg.dees.insane.model.igamodel.generalvalue.LineEquivalentNodalGeneralValueIga;
import br.ufmg.dees.insane.model.igamodel.load.EquivalentNodalValueIga;
import br.ufmg.dees.insane.model.igamodel.load.LineEquivalentNodalValueIga;
import br.ufmg.dees.insane.model.igamodel.node.IgaControlPoint;
import br.ufmg.dees.insane.model.igamodel.shape.NurbsBasis2D;
import br.ufmg.dees.insane.model.mfreemodel.node.MfreeNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.loads.PointLoad;
import br.ufmg.dees.insane.util.numericalintegration.AreaGaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.GaussPoint;
import br.ufmg.dees.insane.util.numericalintegration.IntegrationPoint;
import br.ufmg.dees.insane.util.numericalintegration.VolumeGaussPoint;
import br.ufmg.dees.insane.util.pointvalues.IntPointValues;
import br.ufmg.dees.insane.util.values.PointValue;

public class IgaParametric extends SolidMech {

  private static final long serialVersionUID = 1L;

  @Override
  public String getLabel() {
    return "IgaParametric";
  }

  public IMatrix getC(Element e) throws Exception {
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
    AnalysisModel analysisModel = e.getAnalysisModel();
    Shape shape = e.getShape();
    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();

    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

      // Talvez mudar isso
      IMatrix cE = e.getcE();
      IVector wE = e.getWeightElement();

      // Talvez mudar isso final

      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, cE, wE);
      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix, cE, wE);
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
      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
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
      }
    }

    // add Line Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
      Iterator<ElementLoad> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementLoad el = it.next();
        EquivalentNodalValueIga equivalenteNodalValues = new LineEquivalentNodalValueIga(e, el);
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
        // e1.add(equivalenteNodalValues.getGFemEquivalentNodalValues());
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
    IMatrix cartesianNodalCoordsMatrix = e.getCartesianNodalCoordsMatrix();
    while (gns.hasNext()) {
      Degeneration degeneration = gns.next();
      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();

      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      // final IMatrix derivedShapeFunction = ((EnrichedShape)
      // shape.getOriginalShape().getDerivedShapeFunction(naturalCoords,
      // cartesianNodalCoordsMatrix);

      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);

      IVector f = new IVector(numberOfDegreesOfFreedom);
      final double intFactor = analysisModel.getIntegrationFactor(null, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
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
  }

  @Override
  public IMatrix getA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getRpm(Element elm) {

    QuadrilateralIga e = (QuadrilateralIga) elm;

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
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
      Iterator<ElementValue> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementValue el = it.next();

        // EquivalentNodalValueIga equivalenteNodalValues = new
        // LineEquivalentNodalValueIga(e, el);
        LineEquivalentNodalGeneralValueIga equivalenteNodalValues = new LineEquivalentNodalGeneralValueIga(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValues());

      }
    }
    return e1;
  }

  @Override
  public IVector getRNm(Element e) {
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
  public IVector getRNmComplementary(Element elm) throws Exception {
    // TODO Auto-generated method stub
    QuadrilateralIga e = (QuadrilateralIga) elm;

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
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
      Iterator<ElementValue> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementValue el = it.next();

        // EquivalentNodalValueIga equivalenteNodalValues = new
        // LineEquivalentNodalValueIga(e, el);
        LineEquivalentNodalGeneralValueIga equivalenteNodalValues = new LineEquivalentNodalGeneralValueIga(e, el);
        e1.add(equivalenteNodalValues.getEquivalentNodalValuesNitsche());

      }
    }
    return e1;
  }

  @Override
  public IVector getRpmCauchy(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IVector getQlm(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getCpm(Element elm) throws Exception {

    QuadrilateralIga e = (QuadrilateralIga) elm;

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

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
        EquivalentNodalGeneralValueIga equivalenteNodalValues = new LineEquivalentNodalGeneralValueIga(e, el);
        finalStiffnessMatrixPm.add(equivalenteNodalValues.getStiffnessMatrixPm());
      }
    }

    return finalStiffnessMatrixPm;
  }

  @Override
  public IMatrix getCnm(Element elm) throws Exception {
    // TODO Auto-generated method stub
    QuadrilateralIga e = (QuadrilateralIga) elm;

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixNm = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    // add Point Equivalent Node Values
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
      ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
      Iterator<PointValue> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointValue el = it.next();
        EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
        finalStiffnessMatrixNm.add(equivalenteNodalValues.getStiffnessMatrixPm());
      }
    }

    // add Line Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
      Iterator<ElementValue> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementValue el = it.next();
        EquivalentNodalGeneralValueIga equivalenteNodalValues = new LineEquivalentNodalGeneralValueIga(e, el);
        finalStiffnessMatrixNm.add(equivalenteNodalValues.getStiffnessMatrixNm());
      }
    }

    return finalStiffnessMatrixNm;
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
  public IMatrix getCpn(Element elm) throws Exception {
    // TODO Auto-generated method stub
    QuadrilateralIga e = (QuadrilateralIga) elm;

    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrixPn = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);

    // add Point Equivalent Node Values
    if (e.elementValuesContainsKey(Element.POINT_DUAL_VARIABLE_RESTRAINT)) {
      ArrayList<PointValue> dualVariables = (ArrayList<PointValue>) e.getElementValues().get(Element.POINT_DUAL_VARIABLE_RESTRAINT);
      Iterator<PointValue> it = dualVariables.iterator();
      while (it.hasNext()) {
        PointValue el = it.next();
        EquivalentNodalGeneralValue equivalenteNodalValues = new PointEquivalentNodalGeneralValue(e, el);
        finalStiffnessMatrixPn.add(equivalenteNodalValues.getStiffnessMatrixPm());
      }
    }

    // add Line Equivalent Node Values
    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE_RESTRAINT)) {
      ArrayList<ElementValue> dualVariables = (ArrayList<ElementValue>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE_RESTRAINT);
      Iterator<ElementValue> it = dualVariables.iterator();
      while (it.hasNext()) {
        ElementValue el = it.next();
        EquivalentNodalGeneralValueIga equivalenteNodalValues = new LineEquivalentNodalGeneralValueIga(e, el);
        finalStiffnessMatrixPn.add(equivalenteNodalValues.getStiffnessMatrixPn());
      }
    }

    return finalStiffnessMatrixPn;
  }

  @Override
  public IMatrix getCpmCauchy(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getGlm(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getIncrementalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalA(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalB(Element e) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getTotalC(Element e) throws Exception {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isCombinable(AnalysisModel a) {
    // TODO Auto-generated method stub
    return false;
  }

}
