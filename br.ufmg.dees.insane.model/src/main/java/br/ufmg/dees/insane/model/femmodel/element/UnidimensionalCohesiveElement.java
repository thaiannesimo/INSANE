package br.ufmg.dees.insane.model.femmodel.element;

import br.ufmg.dees.insane.materialmedia.degeneration.Degeneration;
import br.ufmg.dees.insane.model.femmodel.load.FemLoading;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class UnidimensionalCohesiveElement extends Bar{
  
  /**
   * 
   */
  private static final long serialVersionUID = 1L;

  
  private FemLoading[] cohesiveForce = new FemLoading[2];
  

  public IVector getPointInternalVariables(Degeneration dg) {
    IVector displ = new IVector(this.getStateVariables());
    double w = displ.getElement(2)-displ.getElement(0);
    double s = displ.getElement(3)-displ.getElement(1);
    IVector res = new IVector(2);
    res.setElement(0, w);
    res.setElement(1, s);
    return res;
  }


  public FemLoading[] getCohesiveForce() {
    return cohesiveForce;
  }


  public void setCohesiveForce(FemLoading[] cohesiveForce) {
    this.cohesiveForce = cohesiveForce;
  }

}
