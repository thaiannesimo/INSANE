package br.ufmg.dees.insane.model.gfemmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.GFemAnalysisModel;
import br.ufmg.dees.insane.analysismodel.HeatTransferAxisymmetric;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.load.AreaEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.ElementLoad;
import br.ufmg.dees.insane.model.femmodel.load.EquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.load.LineEquivalentNodalValue;
import br.ufmg.dees.insane.model.femmodel.problemdriver.HeatTransferPd;
import br.ufmg.dees.insane.model.femmodel.shape.NaturalCoordsShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.gfemmodel.shape.EnrichedShape;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

public class GFemHeatTransferPd extends GFemParametric {

  private static final long serialVersionUID = 1L;
  
  @Override
  @SuppressWarnings("unchecked")
  public IMatrix getC(Element e) throws Exception {
    ListIterator<Element> le = ((ArrayList<Element>) e.getElementValues("LOCAL_ELEMENTS")).listIterator();
    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
    IMatrix finalStiffnessMatrix = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
    while (le.hasNext()) {
      Element aux = le.next();
      ListIterator<Degeneration> gns = aux.getDegenerations().listIterator();
      GFemAnalysisModel analysisModel = (GFemAnalysisModel) aux.getAnalysisModel();
      EnrichedShape shape = (EnrichedShape) aux.getShape();
      IMatrix cartesianNodalCoordsMatrix = aux.getLocalCartesianNodalCoordsMatrix();
      while (gns.hasNext()) {
        Degeneration degeneration = gns.next();
        double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
        IMatrix shapeFunction = shape.getShapeFunction(naturalCoords, aux);
        IMatrix originalDerivedShapeFunction = shape.getOriginalShape().getGeometricDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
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

//    EquivalentNodalValue equivalenteNodalValues = null;
//    if (e.elementValuesContainsKey(Element.LINE_DUAL_VARIABLE)) {
//      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
//
//      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.LINE_DUAL_VARIABLE);
//      Iterator<ElementLoad> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementLoad el = it.next();
//        equivalenteNodalValues = new LineEquivalentNodalValue(e, el);
//
//        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
//        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();
//
//        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
//          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
//          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
//          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
//          IVector shapeFunctionAxisymmetric = shape.getShapeFunction(rst, cartesianNodalCoordsMatrix);
//          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
//
//          IMatrix convStiffI = new IMatrix(n);
//          convStiffI.transpose();
//          convStiffI.mul(n);
//          convStiffI.scale(h);
//          double axisymmetricIntegrationFactor;
//          if (analysisModel instanceof HeatTransferAxisymmetric) {
//            axisymmetricIntegrationFactor = analysisModel.getIntegrationFactor(shapeFunctionAxisymmetric, cartesianNodalCoordsMatrix, null);
//          } else {
//            axisymmetricIntegrationFactor = 1.0;
//          }
//          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load naturalsystem
//          convStiffI.scale(integrationPointsWeights.getElement(i) * (j) * axisymmetricIntegrationFactor);
//          convStiff.add(convStiffI); // adds the contribution of each Gauss point
//        }
//      }
//      finalStiffnessMatrix.add(convStiff);
//    }

//    if (e.elementValuesContainsKey(Element.AREA_DUAL_VARIABLE)) {
//      IMatrix convStiff = new IMatrix(numberOfDegreesOfFreedom, numberOfDegreesOfFreedom);
//      ArrayList<ElementLoad> dualVariables = (ArrayList<ElementLoad>) e.getElementValues().get(Element.AREA_DUAL_VARIABLE);
//      Iterator<ElementLoad> it = dualVariables.iterator();
//      while (it.hasNext()) {
//        ElementLoad el = it.next();
//
//        equivalenteNodalValues = new AreaEquivalentNodalValue(e, el);
//
//        IMatrix integrationPointsNaturalCoords = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsNaturalCoords();
//        IVector integrationPointsWeights = ((NaturalCoordsShape) el.getShape()).getIntegrationPointsWeights();
//
//        for (int i = 0; i < integrationPointsNaturalCoords.getNumCol(); i++) {
//          double[] naturalCoords = integrationPointsNaturalCoords.getColumn(i).toDoubleArray();
//          double[] rst = equivalenteNodalValues.getParentElementNaturalCoords(naturalCoords); // natural coordinates in the parent element system
//          IMatrix n = equivalenteNodalValues.getStateVariableFunctionMatrix(rst);
//          double h = this.getConvectionCoef(naturalCoords, el); // Load vector as an interpolation of the load function
//          double j = equivalenteNodalValues.getTransformationFactor(naturalCoords); // The transformation factor between global and load natural system
//
//          IMatrix convStiffI = new IMatrix(n);
//          convStiffI.transpose();
//          convStiffI.mul(n);
//          convStiffI.scale(h);
//          convStiffI.scale(integrationPointsWeights.getElement(i) * (j));
//          convStiff.add(convStiffI); // adds the contribution of each Gauss point
//        }
//      }
//      finalStiffnessMatrix.add(convStiff);
//    }

    return (finalStiffnessMatrix);
  }

}
