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
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
    // TODO Auto-generated method stub
    return null;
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
