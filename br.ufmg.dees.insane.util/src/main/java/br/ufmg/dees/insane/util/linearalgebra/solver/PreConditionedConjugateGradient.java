package br.ufmg.dees.insane.util.linearalgebra.solver;

import br.ufmg.dees.insane.util.linearalgebra.IMatrix;
import br.ufmg.dees.insane.util.linearalgebra.IVector;

public class PreConditionedConjugateGradient extends Solver {
  
  private final double gradTol = 1e-12;
  
  @Override
  public IVector solveX() {
    double alpha = 0;
    double beta = 0;
    int k = 0;
    this.x = new IVector(this.b);
    IVector x1 = new IVector(this.b.getSize());
    IVector r = (IVector) this.b.clone();
    IVector r1 = new IVector(this.b.getSize());
    IVector r2 =  (IVector) r.clone();
    IVector z0 = new IVector(this.b.getSize());
    IVector z1 = new IVector(this.b.getSize());
    IVector z2 = new IVector(this.b.getSize());
    IVector p = new IVector(this.b.getSize());
    IVector p1 = new IVector(this.b.getSize());
    IVector vDiag = new IVector(this.a.getNumCol());
    
    
    for (int i = 0; i < vDiag.getSize(); i++) {
      vDiag.setElement(i, 1 / this.a.getMatrix()[i][i]);
    }

    
    while (!r.isZero(gradTol)) {
      if (k == 0) {
        z0 = vDiag.vecDotVec(r);
        z1 = (IVector) z0.clone();
      } else {
        z1 = vDiag.vecDotVec(r);
      }
      k += 1;
      if (k == 1) {
        p = (IVector) z0.clone();
        r1 = (IVector) r.clone();
      } else {
        beta = (r1.dot(z1) / r2.dot(z2));
        p = new IVector(this.b.getSize());
        p.add(z1, p1.scaleVector(beta));
      }
      alpha = r1.dot(z1) / p.dot(a.mul(p));
      this.x.add(x1, p.scaleVector(alpha));
      r.sub(r1, this.a.mul(p).scaleVector(alpha));

      x1 = (IVector) this.x.clone();
      r2 = (IVector) r1.clone();
      r1 = (IVector) r.clone();
      p1 = (IVector) p.clone();
      z2 = (IVector) z1.clone();
    }
    System.out.println("Iterations in the Conjugate Gradients: " + k);
    
    return this.x;
  }

}
