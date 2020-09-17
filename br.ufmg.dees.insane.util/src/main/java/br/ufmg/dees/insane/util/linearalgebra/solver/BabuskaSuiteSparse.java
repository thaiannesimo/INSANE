package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IVector;
import br.ufmg.dees.insane.util.linearalgebra.SparseMatrix;

import insaneumfpack.UmfpackJni;

public class BabuskaSuiteSparse extends Solver {

  @Override
  public IVector solveX() {
    SparseMatrix a = (SparseMatrix) this.a;
    SparseMatrix ke = new SparseMatrix((SparseMatrix) this.a);
    int n = ke.getNumRow();
    double[] tij = new double[n];
    double[] fn = new double[n];
    int i = 0;
    double aii = 0;

    // Compute normalized terms
    try {
      for (i = 0; i < n; i++) {
        aii = ke.getElement(i, i);
        if (aii < 0) {
          throw new Exception();
        } else if (aii > 0) {
          tij[i] = 1.0 / Math.sqrt(aii);
        } else {
          tij[i] = 0;
        }
      }
    } catch (Exception e) {
      System.out.println("babuskaSparseSolver(): element(" + i + "," + i + ")= " + aii);
      System.exit(-1);
    }

    // Normalizes the right hand side vector
    for (i = 0; i < n; i++) {
      fn[i] = this.b.getElement(i) * tij[i];
    }

    // Normalizes this matrix, storing the result into the matrix ke
    for (int j = 0; j < n; j++) {
      for (int k = a.getAp()[j]; k < a.getAp()[j + 1]; k++) {
        i = a.getAi()[k];
        ke.getAx()[k] *= tij[i] * tij[j];
      }
    }
    
    // Perturbed matrix
    double babuskaPerturb = 1e-10;
    ke.addPerturbDiag(babuskaPerturb);

    // Setup
    double[] info = new double[90];
    double[] control = new double[20];
    double[] x = new double[this.b.getSize()];
    UmfpackJni.solver2(ke.getAp(), ke.getAi(), ke.getAx(), this.b.getVector(), x, info, control);  // x = ke^-1 fn
    a.setInfo(info);
    a.setControl(control);
    
    // Normalized matrix
    SparseMatrix kn = new SparseMatrix(ke);
    
    System.out.println("Condition Number by Spectra Lib is: " + kn.getConditionNumber());

    IVector ui = new IVector(x); // u0 = ke^-1 fn
    x = kn.vecMul(x); // x = kn u0
    IVector t = new IVector(x); // t = kn u0
    IVector ri = new IVector(fn); // r0 = fn
    ri.sub(t); // r0 = fn - kn u0
    double eps;
    eps = 1.0 / t.dot(ui); // eps = 1 / (kn u0).u0;

    UmfpackJni.solver2(ke.getAp(), ke.getAi(), ke.getAx(), ri.toDoubleArray(), x, info, control); // x = ke^-1 r0
    a.setInfo(info);
    a.setControl(control);
    
    IVector ei = new IVector(x); // e0 = ke^-1 r0
    x = kn.vecMul(x); // x = kn e0
    t = new IVector(x); // t = kn e0
    eps *= t.dot(ei); // eps = (kn e0).e0 / (kn u0).u0;

    // Iterative refinement
    double babuskaTol = 1e-10;
    while (Math.abs(eps) > babuskaTol) {
      x = kn.vecMul(ei.toDoubleArray()); // x = kn ei
      t = new IVector(x); // t = x
      ri.sub(t); // ri = ri - kn ei
      UmfpackJni.solver2(ke.getAp(), ke.getAi(), ke.getAx(), ri.toDoubleArray(), x, info, control); // x = ke^-1 ri
      a.setInfo(info);
      a.setControl(control);
      
      ei = new IVector(x); // ei = x
      ui.add(ei); // ui = ui + ei
      t = new IVector(kn.vecMul(x)); // t = kn ei
      eps = t.dot(ei); // eps = (kn ei).ei
      x = ui.toDoubleArray(); // x = ui
      t = new IVector(kn.vecMul(x)); // t = kn ui
      eps /= t.dot(ui); // eps = (kn ei).ei / (kn ui).ui;
      System.out.println(" Babuska= " + Math.abs(eps));
    }

    // Solution vector
    for (i = 0; i < n; i++) {
      x[i] = ui.getElement(i) * tij[i];
    }

    this.x = new IVector(x);
    return this.x;
  }

}
