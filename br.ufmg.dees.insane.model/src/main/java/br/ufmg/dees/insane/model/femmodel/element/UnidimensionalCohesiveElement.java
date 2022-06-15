package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.analysismodel.Line2DCohesive;
import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.model.femmodel.node.ElementNode;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class UnidimensionalCohesiveElement extends Bar{
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  
  private FemLoading[] cohesiveForce = new FemLoading[2];
  

  public IVector getPointInternalVariables(Degeneration dg) {
    IVector displ = new IVector(this.getStateVariables());
    
    double angle = this.getOrientation();
    IMatrix cartesianNodalCoordsMatrix = this.getLocalCartesianNodalCoordsMatrix();
    IMatrix matrixT = ((Line2DCohesive) this.getAnalysisModel()).getTransformationMatrix(angle, cartesianNodalCoordsMatrix);
    
    IVector localDisplcement = matrixT.mul(displ);
   //w abertura de trinca s deslizamento
    double w = localDisplcement.getElement(2)-localDisplcement.getElement(0);
    double s = localDisplcement.getElement(3)-localDisplcement.getElement(1);
    IVector res = new IVector(2);
    res.setElement(0, w);
    res.setElement(1, s);
    return res;
  }
  
  @Override
  public void update() {
    super.update();
    
    double[] desloc = this.getStateVariables();
    
    ElementNode ni = this.getIncidence().get(0);
    ElementNode nf = this.getIncidence().get(0);
    
    double xi =  ni.getNode().getX() + desloc[0];
    double yi =  ni.getNode().getY() + desloc[1];
    
    double xf =  nf.getNode().getX() + desloc[2];
    double yf =  nf.getNode().getY() + desloc[3];
    
    double hip = Math.sqrt(Math.pow(xf - xi, 2) + Math.pow(yf - yi, 2));
    
    //double sin = (yf - yi) / hip;
    double cos = (xf - xi) / hip;
    
    double angle = Math.acos(cos);
    
    //1quarter
    if (xf >= xi && yf >= yi) {
      angle = Math.toDegrees(angle);
    }
    
  //2quarter
    else if (xf < xi && yf > yi) {
      angle = Math.toDegrees(angle);
    }
    
  //3quarter
    else if (xf < xi && yf > yi) {
      angle = 180.0 + Math.toDegrees(angle);
    }
    
  //2quarter
    else if (xf < xi && yf > yi) {
      angle = 360.0 + Math.toDegrees(angle);
    }

    this.setOrientation(angle);

  }

}
