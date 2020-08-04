package br.ufmg.dees.insane.analysismodel.nonlinear;

import br.ufmg.dees.insane.analysismodel.AnalysisModel;
import br.ufmg.dees.insane.analysismodel.NonLinearAnalysisModel;
import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;

import java.util.ArrayList;

public abstract class NonLinearPlaneShell extends AnalysisModel implements NonLinearAnalysisModel {
  private static final long serialVersionUID = 1L;

  private AnalysisModel planeAnalysisModel = new MembraneNonLinear();

  private AnalysisModel plateAnalysisModel = null;

  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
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

    IMatrix l = new IMatrix(5, 6);
    l.setElement(0, 0, lxx);
    l.setElement(0, 1, lxy);
    l.setElement(0, 2, lxz);
    l.setElement(1, 0, lyx);
    l.setElement(1, 1, lyy);
    l.setElement(1, 2, lyz);
    l.setElement(2, 0, lzx);
    l.setElement(2, 1, lzy);
    l.setElement(2, 2, lzz);
    l.setElement(3, 3, -lyx);
    l.setElement(3, 4, -lyy);
    //l.setElement(3, 5, -lyz);
    l.setElement(4, 3, lxx);
    l.setElement(4, 4, lxy);
    //l.setElement(4, 5, lxz);

    int nNos = dl.getNumCol();
    IMatrix transf = new IMatrix(dl.getNumCol() * 5, dl.getNumCol() * 5);
    // Inserting the l matrix at the node positions
    for (int k = 0; k < nNos; k++) {
      l.copySubMatrix(0, 0, 5, 5, 5 * k, 5 * k, transf);
    }
    return (transf);
  }

  /**
   * Gets the plane analysis model of this shell.
   * @return The plane analysis model of this shell
   */
  public AnalysisModel getPlaneAnalysisModel() {
    return planeAnalysisModel;
  }

  /**
   * Gets the plate analysis model of this shell.
   * @return The plate analysis model of this shell
   */
  public AnalysisModel getPlateAnalysisModel() {
    return plateAnalysisModel;
  }

  /**
   * Sets the plate analysis model to be included in this shell.
   * @param plateAnalysisModel The plate analysis model to be set.
   */
  public void setPlateAnalysisModel(AnalysisModel plateAnalysisModel) {
    this.plateAnalysisModel = plateAnalysisModel;
  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {

    IMatrix dm = this.getPlaneAnalysisModel().getDualInternalVariablesOperator(e);
    IMatrix df = this.getPlateAnalysisModel().getDualInternalVariablesOperator(e);

    IMatrix d = new IMatrix(dm.getNumRow() + df.getNumRow(), dm.getNumCol() + df.getNumCol());

    dm.copySubMatrix(0, 0, dm.getNumRow(), dm.getNumCol(), 0, 0, d);
    df.copySubMatrix(0, 0, df.getNumRow(), df.getNumCol(), dm.getNumRow(), dm.getNumCol(), d);

    return d;
  }

  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {

    int sizeOfDm = this.getPlaneAnalysisModel().getNumberOfDualInternalVariables();
    int sizeOfDf = this.getPlateAnalysisModel().getNumberOfDualInternalVariables();

    double t = gps.getThickness();
   // e.setScale(t);
    IMatrix df = new IMatrix(sizeOfDf, sizeOfDf);
    e.copySubMatrix(sizeOfDm, sizeOfDm, sizeOfDf, sizeOfDf, 0, 0, df);
    this.getPlateAnalysisModel().modifyDualInternalVariablesOperator(df, gps);

    df.copySubMatrix(0, 0, sizeOfDf, sizeOfDf, sizeOfDm, sizeOfDm, e);

    return e;
  }

  @Override
  public double getJacobianTransformation(IMatrix dl, IMatrix cN) {
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(cN), cN);
    IMatrix jacobian = new IMatrix(2, 2);
    jacobian.mul(dl, cl);
    double detJ = jacobian.determinantLu();
    return detJ;
  }
  
  /**
   * Returns the jacobian matrix.
   * @param dl The matrix of local derivates
   * @param cN The matrix of nodal coordinates.
   * @return dl * cN The jacobian matrix.
   */
  public IMatrix getJacobian(IMatrix dl, IMatrix cN) {
    IMatrix jacobian = new IMatrix(2, 2);
    IMatrix cl = this.getLocalCoords(this.getRotationMatrix(cN), cN);
    jacobian.mul(dl, cl);
    return jacobian;
  }

  /**
   * Returns the inverse of jacobian matrix.
   * @param a The jacobian matrix.
   * @return the inverse of jacobian matrix.
   */
  public IMatrix invertJacobian(IMatrix a) {
    IMatrix b = new IMatrix(2, 2);
    b.setElement(0, 0, a.getElement(1, 1));
    b.setElement(0, 1, -1.0 * a.getElement(1, 0));
    b.setElement(1, 0, -1.0 * a.getElement(0, 1));
    b.setElement(1, 1, a.getElement(0, 0));
    b.transpose();
    b.setScale(1.0 / a.determinantLu());
    return b;
  }

  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix bm = this.getPlaneAnalysisModel().getInternalVariablesOperator(d, d2, n, c);
    IMatrix bf = this.getPlateAnalysisModel().getInternalVariablesOperator(d, d2, n, c);
    int numberOfMembraneDof = this.getPlaneAnalysisModel().getDofLabels().getSize();
    int numberOfPlateDof = this.getPlateAnalysisModel().getDofLabels().getSize();

    IMatrix b = new IMatrix(bm.getNumRow() + bf.getNumRow(), bm.getNumCol() + bf.getNumCol() - c.getNumRow());

    int contM = 0;
    int contF = 0;
    for (int i = 0; i < c.getNumRow(); i++) {
      bm.copySubMatrix(0, contF, bm.getNumRow(), numberOfMembraneDof + 1, 0, contM + contF, b);
      bf.copySubMatrix(0, contF, bf.getNumRow(), numberOfPlateDof, bm.getNumRow(), numberOfMembraneDof + contM + contF, b);

      contM = contM + numberOfMembraneDof;
      contF = contF + numberOfPlateDof;
    }

    return b;
  }
  
  @Override
  public IMatrix getInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c, IMatrix u) {
    IMatrix bm = this.getPlaneAnalysisModel().getInternalVariablesOperator(d, d2, n, c, u);
    int numberOfMembraneDof = this.getPlaneAnalysisModel().getDofLabels().getSize();
    int numberOfPlateDof = this.getPlateAnalysisModel().getDofLabels().getSize();

    IMatrix b = new IMatrix(bm.getNumRow() + 5, bm.getNumCol() + 2 * c.getNumRow());

    int contM = 0;
    int contF = 0;
    for (int i = 0; i < c.getNumRow(); i++) {
      bm.copySubMatrix(0, contF, bm.getNumRow(), numberOfMembraneDof + 1, 0, contM + contF, b);
            
      contM = contM + numberOfMembraneDof;
      contF = contF + numberOfPlateDof;
    }

    return b;
  }
  
  @Override
  public IMatrix getNonLinearInternalVariablesOperator(IMatrix d, IMatrix d2, IVector n, IMatrix c) {
    IMatrix bm = ((NonLinearAnalysisModel) this.getPlaneAnalysisModel()).getNonLinearInternalVariablesOperator(d, d2, n, c);
    return bm;
  }  
  
  @Override
  public IMatrix modifyNonLinearInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }
  
  /**
   * Returns the internal variables operator.
   * @param dm dm
   * @param dm2 dm2
   * @param nm nm
   * @param db db
   * @param db2 db2
   * @param nb nb
   * @param c c
   * @return the internal variables operator.
   */
  public IMatrix getInternalVariablesOperator(IMatrix dm, IMatrix dm2, IVector nm, IMatrix db, IMatrix db2, IVector nb, IMatrix c) {
    IMatrix bm = this.getPlaneAnalysisModel().getInternalVariablesOperator(dm, dm2, nm, c);
    IMatrix bf = this.getPlateAnalysisModel().getInternalVariablesOperator(db, db2, nb, c);
    int numberOfMembraneDof = this.getPlaneAnalysisModel().getDofLabels().getSize();
    int numberOfPlateDof = this.getPlateAnalysisModel().getDofLabels().getSize();

    IMatrix b = new IMatrix(bm.getNumRow() + bf.getNumRow(), bm.getNumCol() + bf.getNumCol() - c.getNumRow());

    int contM = 0;
    int contF = 0;
    for (int i = 0; i < c.getNumRow(); i++) {
      bm.copySubMatrix(0, contF, bm.getNumRow(), numberOfMembraneDof + 1, 0, contM + contF, b);
      bf.copySubMatrix(0, contF, bf.getNumRow(), numberOfPlateDof, bm.getNumRow(), numberOfMembraneDof + contM + contF, b);

      contM = contM + numberOfMembraneDof;
      contF = contF + numberOfPlateDof;
    }

    return b;
  }

  @Override
  public boolean containsDofLabel(String s) {
    return (this.getPlaneAnalysisModel().containsDofLabel(s) || this.getPlateAnalysisModel().containsDofLabel(s));

  }

  @Override
  public StringPointValues getDofLabels() {
    StringPointValues spv = new StringPointValues();
    spv.addPointValue("Dx");
    spv.addPointValue("Dy");
    spv.addPointValue("Dz");
    spv.addPointValue("Rx");
    spv.addPointValue("Ry");
    
    return spv;
  }

  @Override
  public ArrayList<StringPointValues> getDofLabels(int n) {
    ArrayList<StringPointValues> al = new ArrayList<StringPointValues>();
    StringPointValues spv = this.getDofLabels();
    for (int i = 0; i < n; i++) {
      al.add(i, spv);
    }
    return al;
  }

  @Override
  public int getDofIndex(String s, int nDof) {
    if (s.trim().equals("Dx")) {
      return 0;
    } else if (s.trim().equals("Dy")) {
      return 1;
    } else if (s.trim().equals("Dz")) {
      return 2;
    } else if (s.trim().equals("Rx")) {
      return 3;
    } else if (s.trim().equals("Ry")) {
      return 4;
    } else {
      return -1;
    }
  }

  @Override
  public int getDominion() {
    return 3;
  }

  @Override
  public String[] getInternalVariablesLabels() {

    String[] planeLabels = this.getPlaneAnalysisModel().getInternalVariablesLabels();
    String[] plateLabels = this.getPlateAnalysisModel().getInternalVariablesLabels();

    String[] dLabels = new String[planeLabels.length + plateLabels.length];

    for (int i = 0; i < planeLabels.length; i++) {
      dLabels[i] = planeLabels[i];
    }

    for (int i = 0; i < plateLabels.length; i++) {
      dLabels[i + planeLabels.length] = plateLabels[i];
    }

    return dLabels;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return this.getPlaneAnalysisModel().getNumberOfDualInternalVariables() + this.getPlateAnalysisModel().getNumberOfDualInternalVariables();
  }

  @Override
  public int getNumberOfInternalVariables() {
    return this.getPlaneAnalysisModel().getNumberOfInternalVariables() + this.getPlateAnalysisModel().getNumberOfInternalVariables();
  }

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {

    IMatrix nm = this.getPlaneAnalysisModel().getStateVariablesOperator(d, n, c);
    IMatrix nf = this.getPlateAnalysisModel().getStateVariablesOperator(d, n, c);
    int numberOfMembraneDof = this.getPlaneAnalysisModel().getDofLabels().getSize();
    int numberOfPlateDof = this.getPlateAnalysisModel().getDofLabels().getSize();

    IMatrix matrixN = new IMatrix(nm.getNumRow() + nf.getNumRow(), nm.getNumCol() + nf.getNumCol());

    int contM = 0;
    int contF = 0;
    for (int i = 0; i < d.getNumCol(); i++) {
      nm.copySubMatrix(0, contM, nm.getNumRow(), numberOfMembraneDof, 0, contM + contF, matrixN);
      nf.copySubMatrix(0, contF, nf.getNumRow(), numberOfPlateDof, nm.getNumRow(), numberOfMembraneDof + contM + contF, matrixN);
      contM = contM + numberOfMembraneDof;
      contF = contF + numberOfPlateDof;
    }
    return matrixN;
  }

  @Override
  public IVector modifyDualInternalVariablesVector(IVector s, GeometricProperties gps) {
    double t = gps.getThickness();
    /*s.setElement(0, s.getElement(0) * t);
    s.setElement(1, s.getElement(1) * t);
    s.setElement(2, s.getElement(2) * t);
    s.setElement(6, s.getElement(6) * t);
    s.setElement(7, s.getElement(7) * t);*/

    double cf = t * t / 12;
    s.setElement(3, s.getElement(3) * cf);
    s.setElement(4, s.getElement(4) * cf);
    s.setElement(5, s.getElement(5) * cf);

    return s;
  }

  @Override
  public IMatrix modifyInternalVariablesOperator(IMatrix e, IMatrix p) {
    return e;
  }

  @Override
  public IMatrix getGeometricOperator(IVector n1) {
    return this.getPlateAnalysisModel().getGeometricOperator(n1);
  }

  @Override
  public double getIntegrationFactor(IVector n, IMatrix cn, GeometricProperties gps) {
    return gps.getThickness();
  }

  @Override
  public int getNumberOfDof(int n) {
    return 5 * n;
  }
  
  @Override
  public IMatrix getLocalCartesianNodalCoordsMatrix(IMatrix cn) {
    int nNos = cn.getNumRow();
    IMatrix r = this.getRotationMatrix(cn);
    IMatrix localCoords = new IMatrix(nNos, 2);
    for (int i = 0; i < nNos; i++) {
      IVector gc = new IVector(3);
      cn.getRow(i, gc);
      IVector lc = new IVector(3);
      lc.mul(r, gc);
      localCoords.setElement(i, 0, lc.getElement(0));
      localCoords.setElement(i, 1, lc.getElement(1));
    }
    return localCoords;
  }

  /**
   * Returns the rotation matrix for a frame in the space.
   * @param cN The matrix containing nodal coordinates in cartesian system.
   * @return The local stiffness matrix for the type of FrameAnalysisModel.
   */
  private IMatrix getRotationMatrix(IMatrix cN) {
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

}