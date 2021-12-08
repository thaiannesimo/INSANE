package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.PlaneStress;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class MembraneNonLinear extends PlaneStress {

  private static final long serialVersionUID = 1L;

  @Override
  public int getDominion() {
    return 2;
  }

  @Override
  public int getGeometricDominion() {
    return 3;
  }
  
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(dl.getNumCol() * 3, dl.getNumCol() * 3);
    transf.setIdentity();
    return transf;
  }
  
  @Override
  public int getNumberOfDof(int n) {
    return 3 * n;
  }
  
  @Override
  public IMatrix getRotationMatrix(IMatrix dl, IMatrix cN) {
    int i = 0;
    int j = 1;
    int m = cN.getNumRow() - 1;
    double xi = cN.getElement(i, 0);
    double yi = cN.getElement(i, 1);
    double zi = cN.getElement(i, 2);
    double xj = cN.getElement(j, 0);
    double yj = cN.getElement(j, 1);
    double zj = cN.getElement(j, 2);
    double xm = cN.getElement(m, 0);
    double ym = cN.getElement(m, 1);
    double zm = cN.getElement(m, 2);

    // Calculates the direction cosines of the z local axis
    double xim = xm - xi;
    double yim = ym - yi;
    double zim = zm - zi;
    double xij = xj - xi;
    double yij = yj - yi;
    double zij = zj - zi;
    double lzx = yij * zim - zij * yim;
    double lzy = xim * zij - zim * xij;
    double lzz = xij * yim - yij * xim;
    double dz = Math.sqrt(lzx * lzx + lzy * lzy + lzz * lzz);
    lzx = lzx / dz;
    lzy = lzy / dz;
    lzz = lzz / dz;

    double lxx = 0.0;
    double lxy = 0.0;
    double lxz = 0.0;
    double lyx = 0.0;
    double lyy = 0.0;
    double lyz = 0.0;

    // Calculates the direction cosines of the x local axis
    if (lzx == 0.0 && lzy == 0) {
      lxx = 1.0;
      lxy = 0.0;
      lxz = 0.0;
    } else {
      lxx = -1.0 / Math.sqrt(1.0 + (lzx / lzy) * (lzx / lzy));
      lxy = 1.0 / Math.sqrt(1.0 + (lzy / lzx) * (lzy / lzx));
      lxz = 0.0;
    }

    // Calculates the direction cosines of the y local axis
    if (lzx == 0.0 && lzy == 0) {
      lyx = 0.0;
      lyy = 1.0;
      lyz = 0.0;
    } else {
      lyx = -lxy * lzz;
      lyy = lzz * lxx;
      lyz = lzx * lxy - lzy * lxx;
      double dy = Math.sqrt(lyx * lyx + lyy * lyy + lyz * lyz);
      lyx = lyx / dy;
      lyy = lyy / dy;
      lyz = lyz / dy;
    }

    IMatrix l = new IMatrix(3, 3);
    l.setElement(0, 0, lxx);
    l.setElement(0, 1, lxy);
    l.setElement(0, 2, lxz);
    l.setElement(1, 0, lyx);
    l.setElement(1, 1, lyy);
    l.setElement(1, 2, lyz);
    l.setElement(2, 0, lzx);
    l.setElement(2, 1, lzy);
    l.setElement(2, 2, lzz);

    return l;
  }

  /**
   * Returns a matrix with the local coordinates.
   * @param r The rotation matrix
   * @param c The global coordinates matrix
   * @return A matrix with the local coordinates
   */
  public IMatrix getLocalCoords(IMatrix r, IMatrix c) {
    int nNos = c.getNumRow();
    IMatrix localCoords = new IMatrix(nNos, 2);
    for (int i = 0; i < nNos; i++) {
      IVector gc = new IVector(3);
      c.getRow(i, gc);
      IVector lc = new IVector(3);
      lc.mul(r, gc);
      localCoords.setElement(i, 0, lc.getElement(0));
      localCoords.setElement(i, 1, lc.getElement(1));
    }
    return localCoords;
  }
  
  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix c) {
    IMatrix jacobian = new IMatrix(2, 2);
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(dl, c), c);
    jacobian.mul(dl, cl);
    double detJ = jacobian.determinantLu();
    return detJ;
  }  

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix z = new IMatrix(d.getNumCol(), 1);
    for (int i = 0; i < nNos; i++) {
      z.setElement(i, 0, c.getElement(i, 2));  
    }
    IMatrix dz = new IMatrix(2, 1);
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(d, c), c);
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(3, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, cl));
    dG.mul(j1, d);
    dz.mul(dG, z);
    
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (3 * i),     dG.getElement(0, i));
      b.setElement(0, (3 * i) + 2, dG.getElement(0, i) * dz.getElement(0, 0));
      b.setElement(1, (3 * i) + 1, dG.getElement(1, i));
      b.setElement(1, (3 * i) + 2, dG.getElement(1, i) * dz.getElement(1, 0));
      b.setElement(2, (3 * i),     dG.getElement(1, i));
      b.setElement(2, (3 * i) + 1, dG.getElement(0, i));
      b.setElement(2, (3 * i) + 2, dG.getElement(0, i) * dz.getElement(1, 0) + dG.getElement(1, i)  * dz.getElement(0, 0));
    }
    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(d, c), c);
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(3, (3 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, cl));
    dG.mul(j1, d);
    
    IMatrix aux = new IMatrix(nNos, 1);
    if (u.getElement(3, 2) != 0) {
      aux = new IMatrix(nNos, 1); 
    }
    for (int i = 0; i < aux.getNumRow(); i++) {
      aux.setElement(i, 0, u.getElement(i, 2));
    }
    IMatrix l = new IMatrix(2, 5);
    l.mul(dG, u);
            
    for (int i = 0; i < nNos; i++) {
   /*   b.setElement(0, (3 * i) + 0, dG.getElement(0, i) * l.getElement(0, 0));
      b.setElement(0, (3 * i) + 1, dG.getElement(0, i) * l.getElement(0, 1));
      b.setElement(1, (3 * i) + 0, dG.getElement(1, i) * l.getElement(1, 0));
      b.setElement(1, (3 * i) + 1, dG.getElement(1, i) * l.getElement(1, 1));
      b.setElement(2, (3 * i) + 0, dG.getElement(0, i) * l.getElement(1, 0) + dG.getElement(1, i) * l.getElement(0, 0));
      b.setElement(2, (3 * i) + 1, dG.getElement(0, i) * l.getElement(1, 1) + dG.getElement(1, i) * l.getElement(0, 1));*/
      b.setElement(0, (3 * i) + 2, dG.getElement(0, i) * l.getElement(0, 2));
      b.setElement(1, (3 * i) + 2, dG.getElement(1, i) * l.getElement(1, 2));
      b.setElement(2, (3 * i) + 2, dG.getElement(0, i) * l.getElement(1, 2) + dG.getElement(1, i) * l.getElement(0, 2));
    }
       
    return b;
  }
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(d, c), c);
    int nNos = d.getNumCol();
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(2, 5 * nNos);
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, cl));
    dG.mul(j1, d);
    for (int i = 0; i < nNos; i++) {
      //b.setElement(0, 5 * i, dG.getElement(0, i));
     // b.setElement(1, 5 * i, dG.getElement(1, i));
     // b.setElement(0, 5 * i + 1, dG.getElement(0, i));
     // b.setElement(1, 5 * i + 1, dG.getElement(1, i));
      b.setElement(0, 5 * i + 2, dG.getElement(0, i));
      b.setElement(1, 5 * i + 2, dG.getElement(1, i));
    }
    return b;
  }
  
  public IMatrix getNonLinearInternalVariables(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    int nNos = d.getNumCol();
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(d, c), c);
    IMatrix dG = new IMatrix(2, d.getNumCol());
    IMatrix b = new IMatrix(12, (5 * nNos));
    IMatrix j1 = this.invertJacobian(this.getJacobian(d, cl));
    dG.mul(j1, d);
   
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (5 * i), dG.getElement(0, i));
      b.setElement(1, ((5 * i)), dG.getElement(1, i));
      b.setElement(2, (5 * i) + 1, dG.getElement(0, i));
      b.setElement(3, ((5 * i) + 1), dG.getElement(1, i));
      b.setElement(4, ((5 * i) + 3), - dG.getElement(0, i));
      b.setElement(5, ((5 * i) + 3), - dG.getElement(1, i));
      b.setElement(6, ((5 * i) + 4), - dG.getElement(0, i));
      b.setElement(7, ((5 * i) + 4), - dG.getElement(1, i));
      b.setElement(8, ((5 * i) + 2), dG.getElement(0, i));
      b.setElement(9, ((5 * i) + 2), dG.getElement(1, i));
      b.setElement(10, ((5 * i) + 3), - n.getElement(i));
      b.setElement(11, ((5 * i) + 4), - n.getElement(i));
    }
    return b;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    // EPSILONxx, EPSILONyy, GAMMAxy, EPSILONzz
    String[] dLabels = { "Generalized_Strain_Dxx", "Generalized_Strain_Dyy", "Generalized_Strain_Dxy" };
    // String[] dLabels = { "\u03b5xx", "\u03b5yy", "\u03b3xy", "\u03b5zz" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    // SIGMAxx, SIGMAyy, TAUxy, SIGMAzz
    String[] dLabels = { "Generalized_Stress_Sxx", "Generalized_Stress_Syy", "Generalized_Stress_Sxy" };
    // String[] dLabels = { "\u03c3xx", "\u03c3yy", "\u03c4xy", "\u03c3zz" };
    return dLabels;
  }
  
}
