package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

public class PlanePhaseField extends Plane {

  
  private static final long serialVersionUID = 1L;

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("PF");
    return spv;
  }
  
  @Override
  public int getNumberOfDof(int n) {
    return 3 * n;
  }
  
  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().contentEquals("PF")) {
      return 2;
    } else {
      return -1;
    }
  }

  @Override
  public boolean containsDofLabel(String s) {
    boolean b = false;
    if (s.trim().equals("Dx") || s.trim().equals("Dy") || s.trim().contentEquals("PF")) {
      b = true;
    }
    return b;
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(6, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, c));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (2 * i), dG.getElement(0, i));
      b.setElement(1, ((2 * i) + 1), dG.getElement(1, i));
      b.setElement(2, (2 * i), dG.getElement(1, i));
      b.setElement(2, ((2 * i) + 1), dG.getElement(0, i));
    }
    for (int i = 0; i < nNos; i++) {
      int column = 2 * nNos + i;
      b.setElement(3, column, n.getElement(i));
      b.setElement(4, column, dG.getElement(0, i));
      b.setElement(5, column, dG.getElement(1, i));
    }
    return b;

  }

  //####Verificar a implementacao desse metodo######
  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    IMatrix d = new IMatrix(6, 6);

    double ex = e.getElement(0, 0); // Material.ELASTICITY
    double vxy = e.getElement(0, 1); // Material.POISSON
    double vyx = e.getElement(1, 0); // Material.POISSON
    double ey = e.getElement(1, 1); // Material.ELASTICITY
    double gxy = e.getElement(3, 3); // this.getShearModulus

    double k = 1.0 / (1.0 - vxy * vyx);
    d.setElement(0, 0, k * ex);
    d.setElement(0, 1, k * vxy * ex);
    d.setElement(0, 2, 0.0);
    d.setElement(1, 0, k * vyx * ey);
    d.setElement(1, 1, k * ey);
    d.setElement(1, 2, 0.0);
    d.setElement(2, 0, 0.0);
    d.setElement(2, 1, 0.0);
    d.setElement(2, 2, k * (1.0 - vxy * vyx) * gxy);
    
    d.setElement(3, 0, e.getElement(6, 0));
    d.setElement(3, 1, e.getElement(6, 1));
    d.setElement(3, 2, e.getElement(6, 2));
    
    d.setElement(0, 3, e.getElement(0, 6));
    d.setElement(1, 3, e.getElement(1, 6));
    d.setElement(2, 3, e.getElement(2, 6));
    
    d.setElement(3, 3, e.getElement(6, 6));
    d.setElement(4, 4, e.getElement(7, 7));
    return d;
  }

  @Override
  public int getNumberOfInternalVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    // TODO Auto-generated method stub
    return 0;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public String getLabel() {
    return "PlanePhaseField";
  }

}
