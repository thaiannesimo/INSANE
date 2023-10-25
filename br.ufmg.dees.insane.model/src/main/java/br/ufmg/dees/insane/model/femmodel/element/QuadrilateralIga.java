package br.ufmg.dees.insane.model.femmodel.element;

import java.util.ArrayList;

import br.ufmg.dees.insane.analysismodel.PlaneShell;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.shape.FlatShellShape;
import br.ufmg.dees.insane.model.femmodel.shape.Shape;
import br.ufmg.dees.insane.model.igamodel.node.IgaControlPoint;
import br.ufmg.dees.insane.model.xigamodel.shape.EnrichedShapeXiga;
import br.ufmg.dees.insane.util.extrapolation.LagrangeanExtrapolation2D;
import br.ufmg.dees.insane.util.geometry.INaturalCoords;
import br.ufmg.dees.insane.util.geometry.IPoint3d;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class QuadrilateralIga extends Quadrilateral {

  private IVector weightElement;

  private IMatrix cE;

  @Override
  public IVector getWeightElement() {
    return weightElement;
  }

  @Override
  public void setWeightElement(IVector weightElement) {
    this.weightElement = weightElement;
  }

  public void createWeightElementVector() {

    int incidenceSize = this.getIncidence().size();
    IVector weightElementVector = new IVector(incidenceSize);

    for (int i = 0; i < incidenceSize; i++) {
      double weight;

      weight = ((IgaControlPoint) this.getIncidence().get(i).getNode()).getControlPointWeight();

      weightElementVector.setElement(i, weight);

    }

    this.setWeightElement(weightElementVector);

  }

  @Override
  public IMatrix getcE() {
    return cE;
  }

  @Override
  public void setcE(IMatrix cE) {
    this.cE = cE;
  }

  @Override
  public IPoint3d getNaturalCoords(IPoint3d aPoint) {
    IMatrix cn = this.getCartesianNodalCoordsMatrix(); // Nodes Coordinates
    IMatrix cE = this.getcE();
    IVector wE = this.getWeightElement();
    
    IMatrix dl=null;

    if (this.getShape() instanceof EnrichedShapeXiga) {

      dl = this.getShape().getOriginalShape().getDerivedShapeFunction(new double[3], cn, cE, wE); // Local
                                                               // derivatives
    } else {

      dl = this.getShape().getDerivedShapeFunction(new double[3], cn, cE, wE); // Local
    }                                                            // derivatives
    int numberOfComponents = dl.getNumRow();
    IVector stepXyz = aPoint.toVector(); // Cartesian coordinates
    stepXyz.setSize(numberOfComponents);
    IVector stepRst = new IVector(numberOfComponents); // Natural coordinates
    IVector rstInc = new IVector(numberOfComponents); // Natural coordinates
                                                      // increment

    double tol = 1.0e-8; // Tolerance for convergence
    int numberOfIterations = 100;
    for (int j = 0; j < numberOfIterations; j++) {
      
      IMatrix tangent=null;
      
      if (this.getShape() instanceof EnrichedShapeXiga) {

        tangent = this.getShape().getOriginalShape().getDerivedShapeFunction(stepRst.toDoubleArray(), cn, cE, wE);
      } else {

        tangent = this.getShape().getDerivedShapeFunction(stepRst.toDoubleArray(), cn, cE, wE);
      }   
      
     
      tangent.mul(cn);
      double detOfTangent = tangent.determinantLu();
      if (Math.abs(detOfTangent) < 1.0e-8) {
        System.out.println("*** Warning @ getNaturalCoords(@Element # " + this.getLabel() + "): determinant of this matrix (" + tangent.getNumRow() + "x" + tangent.getNumCol() + ") = " + detOfTangent
            + " < 10^-8 at (" + aPoint.getX() + "," + aPoint.getY() + ")");
      }
      IMatrix inverseOfTangent = tangent.pseudoInverse();

      if (Math.abs(detOfTangent) <= tol) {
        rstInc.zero();
      } else {
        IVector iterationXyz = this.getCartesianPointCoords(stepRst.toDoubleArray());
        iterationXyz.setSize(numberOfComponents);
        IVector xyzInc = new IVector(numberOfComponents);
        xyzInc.sub(stepXyz, iterationXyz);
        inverseOfTangent.transpose();
        rstInc = inverseOfTangent.mul(xyzInc);
        stepRst.add(rstInc);
        if (convergence(rstInc, stepRst, tol) && convergence(xyzInc, stepXyz, tol)) {
          break;
        }
      }
    }
    stepRst.setSize(3);
    return (new IPoint3d(stepRst.getElement(0), stepRst.getElement(1), stepRst.getElement(2)));
  }

  /**
   * convergence.
   * 
   * @param dV dv
   * @param v v
   * @param tol tol
   * @return convergence
   */
  private boolean convergence(IVector dV, IVector v, double tol) {
    return dV.norm() / v.norm() < tol;
  }

  @Override
  public IVector getCartesianPointCoords(double[] point) {
    
    IMatrix matrixN=null;
    
    if (this.getShape() instanceof EnrichedShapeXiga) {

       matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getOriginalShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix(), this.getcE(), this.getWeightElement()));
    } else {

      matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix(), this.getcE(), this.getWeightElement()));
    }   
    
    
    //IMatrix matrixN = this.getAnalysisModel().getGeometricOperator(this.getShape().getShapeFunction(point, this.getCartesianNodalCoordsMatrix(), this.getcE(), this.getWeightElement()));
    IVector pointCoords = new IVector(matrixN.getNumRow());

    pointCoords.mul(matrixN, this.getCartesianNodalCoordsVector());
    return pointCoords;
  }

  @Override
  public IVector getPointInternalVariables(Degeneration dg) {
    double[] a = dg.getRepresentation().getNaturalcoords().toDouble();
    IMatrix b = this.getCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = this.getAnalysisModel().getTransformationMatrix(this.getShape().getDerivedShapeFunction(a, b, this.getcE(), this.getWeightElement()), b);
    IMatrix matrixB;
    if (this.getAnalysisModel() instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      matrixB = ((PlaneShell) this.getAnalysisModel()).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, b), ms.getSecondDerivedShapeFunction(a, b), ms.getShapeFunction(a, b),
          bs.getDerivedShapeFunction(a, b), bs.getSecondDerivedShapeFunction(a, b), bs.getShapeFunction(a, b), b);
    } else {
      matrixB = this.getAnalysisModel().getInternalVariablesOperator(this.getShape().getDerivedShapeFunction(a, b, this.getcE(), this.getWeightElement()),
          this.getShape().getSecondDerivedShapeFunction(a, b), this.getShape().getShapeFunction(a, b, this.getcE(), this.getWeightElement()), b);
    }
    matrixB = dg.internalVariableOperatorModifier(matrixB);
    IVector res = (matrixB.mul(t.mul(displ)));
    return res;
  }

  @Override
  public IVector getPointInternalVariables(double[] a) {
    IMatrix c = this.getCartesianNodalCoordsMatrix();
    IVector displ = new IVector(this.getStateVariables());
    IMatrix t = this.getAnalysisModel().getTransformationMatrix(this.getShape().getDerivedShapeFunction(a, c, this.getcE(), this.getWeightElement()), c);
    IMatrix matrixB;
    if (this.getAnalysisModel() instanceof PlaneShell) {
      Shape ms = ((FlatShellShape) this.getShape()).getMembraneShapeFunction();
      Shape bs = ((FlatShellShape) this.getShape()).getBendingShapeFunction();
      IMatrix cl = ((PlaneShell) this.getAnalysisModel()).getLocalCoords(this.getAnalysisModel().getRotationMatrix(null, c), c);
      matrixB = ((PlaneShell) this.getAnalysisModel()).getInternalVariablesOperator(ms.getDerivedShapeFunction(a, cl), ms.getSecondDerivedShapeFunction(a, cl), ms.getShapeFunction(a, cl),
          bs.getDerivedShapeFunction(a, cl), bs.getSecondDerivedShapeFunction(a, cl), bs.getShapeFunction(a, cl), c);
    } else {
      matrixB = this.getAnalysisModel().getInternalVariablesOperator(this.getShape().getDerivedShapeFunction(a, c, this.getcE(), this.getWeightElement()),
          this.getShape().getSecondDerivedShapeFunction(a, c), this.getShape().getShapeFunction(a, c, this.getcE(), this.getWeightElement()), c);
    }
    matrixB = this.getDegenerations().get(0).internalVariableOperatorModifier(matrixB);
    IVector res = (matrixB.mul(t.mul(displ)));
    return res;
  }
  
  @Override
  public IVector extrapolatesToNodes(ArrayList<INaturalCoords> natCoords, ArrayList<Double> value) {
    LagrangeanExtrapolation2D extra = new LagrangeanExtrapolation2D(natCoords, value);
    IMatrix nodeNatCoords = this.getShape().getOriginalShape().getNaturalNodalCoords();
    IVector values = new IVector(nodeNatCoords.getNumCol());
    for (int i = 0; i < nodeNatCoords.getNumCol(); i++) {
      IPoint3d p = new IPoint3d(nodeNatCoords.getElement(0, i), nodeNatCoords.getElement(1, i));
      values.setElement(i, extra.extrapolateTo(p));
    }
    return values;
  }
}
