package br.ufmg.dees.insane.analysismodel;

import br.ufmg.dees.insane.util.geometricproperties.GeometricProperties;
import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.pointvalues.StringPointValues;
/**
 * This class represents a plane strain analysis model for a monolithic phase-field solver.
 * @author Hugo Mouro Leão
 * @since May, 2020
 *
 */
public class PlaneStrainPhaseFieldMonolithicSolver extends PlaneStrain {

  
  private static final long serialVersionUID = 1L;

  @Override
  public IMatrix getStateVariablesOperator(IMatrix d, IVector n, IMatrix c) {
    IMatrix matrixN = new IMatrix(3, (3 * (n.getSize())));
    for (int i = 0; i < (n.getSize()); i++) {
      for (int j = 0; j < 3; j++) {
        matrixN.setElement(j, (3 * i) + j, (n.getElement(i)));
      }
    }
    return matrixN;
  }
  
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
    // [ ni,x   0     0   ]
    // [ 0      ni,y  0   ]
    // [ Ni,y   ni,x  0   ]
    // [ 0      0     ni  ]
    // [ 0      0     ni,x]
    // [ 0      0     ni,y]
    for (int i = 0; i < nNos; i++) {
      b.setElement(0, (3 * i), dG.getElement(0, i));
      b.setElement(1, ((3 * i) + 1), dG.getElement(1, i));
      b.setElement(2, (3 * i), dG.getElement(1, i));
      b.setElement(2, ((3 * i) + 1), dG.getElement(0, i));
      b.setElement(3, ((3 * i) + 2), n.getElement(i));
      b.setElement(4, ((3 * i) + 2), dG.getElement(0, i));
      b.setElement(5, ((3 * i) + 2), dG.getElement(1, i));
    }
    return b;

  }

  @Override
  public IMatrix getDualInternalVariablesOperator(IMatrix e) {
	  IMatrix ds = new IMatrix(3, 3);

	    double ex = e.getElement(0, 0);
	    double vxy = e.getElement(0, 1);
	    double vxz = e.getElement(0, 2);

	    double vyx = e.getElement(1, 0);
	    double ey = e.getElement(1, 1);
	    double vyz = e.getElement(1, 2);

	    double vzx = e.getElement(2, 0);
	    double vzy = e.getElement(2, 1);

	    double gxy = e.getElement(3, 3);

	    double a = 1.0 - vyz * vzy;
	    double b = vxy + vxz * vzy;
	    double c = vyx + vyz * vzx;
	    double d = 1.0 - vxz * vzx;

	    double k = 1.0 / (a * d - b * c);

	    ds.setElement(0, 0, a * ex);
	    ds.setElement(0, 1, b * ex);
	    ds.setElement(0, 2, 0.0);

	    ds.setElement(1, 0, c * ey);
	    ds.setElement(1, 1, d * ey);
	    ds.setElement(1, 2, 0.0);

	    ds.setElement(2, 0, 0.0);
	    ds.setElement(2, 1, 0.0);
	    ds.setElement(2, 2, gxy / k);
	    
	    ds.setScale(k);

	    return ds;
  }
  
  @Override
  public IMatrix modifyDualInternalVariablesOperator(IMatrix e, GeometricProperties gps) {
    return e;
  }
  
  @Override
  public IMatrix getActiveInternalVariablesTensor(IVector a) {
    IMatrix tensor = new IMatrix(3, 3);
    tensor.setElement(0, 0, a.getElement(0));
    tensor.setElement(0, 1, a.getElement(2) / 2.0);
    tensor.setElement(1, 1, a.getElement(1));
    tensor.setElement(1, 0, a.getElement(2) / 2.0);
    return tensor;
  }
  
  @Override
  public IMatrix getTransformationMatrix(IMatrix dl, IMatrix cN) {
    IMatrix transf = new IMatrix(cN.getNumRow() * 3, cN.getNumRow() * 3);
    transf.setIdentity();
    return transf;
  }

  
  @Override
  public int getNumberOfInternalVariables() {
    return 6;
  }

  @Override
  public int getNumberOfDualInternalVariables() {
    return 6;
  }

  @Override
  public String[] getInternalVariablesLabels() {
    String[] dLabels = { "Strain_exx", "Strain_eyy", "Strain_exy", "Phi", "Phi,x", "Phi,y" };
    return dLabels;
  }

  @Override
  public String[] getDualInternalVariablesLabels() {
    String[] dLabels = { "Stress_Sxx", "Stress_Syy", "Stress_Sxy", "Sigma_Phi", "Sigma_Phi,x", "Sigma_Phi,y" };
    return dLabels;
  }

  @Override
  public String getLabel() {
    return this.getClass().getSimpleName();
  }

  /** This method returns the number of standard internal variables (strains).
   * @return number of standard internal variables.
   */
  public int getNumberOfStandardInternalVariables() {
    return 3;
  }

  /** This method returns the number of standard dual internal variables (stresses).
   * @return number of standard dual internal variables.
   */
  public int getNumberOfStandardDualInternalVariables() {
    return 3;
  }
  
  /** This method returns the number of phase field internal variables (phi and its derivatives).
   * @return number of phase field internal variables.
   */
  public int getNumberOfPhaseFieldInternalVariables() {
    return 3;
  }

  /** This method returns the number of phase field dual internal variables (?).
   * @return number of phase field dual internal variables.
   */
  public int getNumberOfPhaseFieldDualInternalVariables() {
    return 3;
  }
}
