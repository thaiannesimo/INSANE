package br.ufmg.dees.insane.model.femmodel.problemdriver;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.ContactPointPlane;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.materialmedia.degeneration.PrescribedDegeneration;
import br.ufmg.dees.insane.model.femmodel.element.Bar;
import br.ufmg.dees.insane.model.femmodel.element.Element;
import br.ufmg.dees.insane.model.femmodel.element.ParametricElement;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

import java.util.Iterator;
import java.util.ListIterator;

public class PhysicallyNonLinearDiscreteCrack extends PhysicallyNonLinear{
  
  private static final long serialVersionUID = 1L;
  
  public String getLabel() {
    return "PhysicallyNonLinearDiscreteCrack";
  }

  public IVector getF(Element e) throws Exception {
//    int numberOfDegreesOfFreedom = e.getNumberOfDegreesOfFreedom();
//    IVector internalForce = new IVector(numberOfDegreesOfFreedom);
//    internalForce.zero();
//    ListIterator<Degeneration> gns = e.getDegenerations().listIterator();
//    AnalysisModel analysisModel = e.getAnalysisModel();
//    Shape shape = e.getShape();
//    IMatrix cartesianNodalCoordsMatrix = e.getLocalCartesianNodalCoordsMatrix();
//  
//        
//    while (gns.hasNext()) {
//      Degeneration degeneration = gns.next();
//      double[] naturalCoords = degeneration.getRepresentation().getNaturalcoords().toDouble();
//      IVector shapeFunction = shape.getShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix derivedShapeFunction = shape.getDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//      IMatrix secondDerivedShapeFunction = shape.getSecondDerivedShapeFunction(naturalCoords, cartesianNodalCoordsMatrix);
//
//      IMatrix matrixT;
//      if (analysisModel instanceof ContactPointPlane) {
//        double angle = ((Bar) e).getOrientation();
//        matrixT = ((ContactPointPlane) analysisModel).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
//      } else {
//        matrixT = analysisModel.getTransformationMatrix(derivedShapeFunction, cartesianNodalCoordsMatrix);
//      }
//
//      IMatrix matrixB = analysisModel.getInternalVariablesOperator(derivedShapeFunction, secondDerivedShapeFunction, shapeFunction, cartesianNodalCoordsMatrix);
//      matrixB = degeneration.internalVariableOperatorModifier(matrixB);
//      matrixB.mul(matrixT);
//      matrixB.transpose();
//      IVector f = new IVector(numberOfDegreesOfFreedom);
//      f.mul(matrixB, ((ParametricElement) e).getDegenerationDualInternalVariables(degeneration));
//      double jac = analysisModel.getJacobianTransformation(derivedShapeFunction, cartesianNodalCoordsMatrix);
//      double weight = degeneration.getRepresentation().getWeight();
//      double intFactor = analysisModel.getIntegrationFactor(shapeFunction, cartesianNodalCoordsMatrix, degeneration.getGeometricProperties());
//      double integrationCoef = (weight * jac * intFactor * (e.getElmCoefficient()));
//      f.scale(integrationCoef);
//      internalForce.add(f);
//    }
    IVector internalForce = super.getF(e);
    
     Iterator<ElementNode> iterator = e.getIncidence().iterator();
    
    while (iterator.hasNext()) {
      ElementNode aPoint = iterator.next();
      IPoint3d naturalCoordsC = e.getNaturalCoords(aPoint);         
      double [] coords = naturalCoordsC.getCoords();
      IVector strain = e.getPointInternalVariables(coords);
      PrescribedDegeneration dgn = (PrescribedDegeneration)aPoint.getNodeValues().get(ElementNode.NODAL_DEGENERATION);
      dgn.setMaterial(e.getDegenerations().get(0).getMaterial());
      IVector stress = ((ParametricElement) e).getDegenerationDualInternalVariables(dgn);
    }
    
    return internalForce;

  }
  
}
